package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserProgressEntity
import com.example.data.repository.MathProblemRepository
import com.example.data.repository.MathProgressRepository
import com.example.data.repository.StreakStatus
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.model.DailyProblemState
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MathProblemUiState(
    val isLoading: Boolean = true,
    val todayEpochDay: Long = MathProgressRepository.currentLocalEpochDay(),
    val currentTier: MathTier = MathTier.GRADE_6_CCSSM,
    val highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
    val consecutiveCorrect: Int = 0,
    val dailyProblems: List<DailyProblemState> = emptyList(),
    val selectedProblemIndex: Int = 0,
    val dailyCompleted: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isStreakCompletedToday: Boolean = false,
    val streakJustIncremented: Boolean = false,
    val draftInput: String = "",
    val selectedChoice: String? = null,
    val showHintForCurrent: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val promotedBannerTier: MathTier? = null,
    val bonusProblem: MathProblem? = null,
    val bonusAnswer: String? = null,
    val bonusSubmitted: Boolean = false,
    val bonusCorrect: Boolean = false,
    val misconceptionExplanation: String? = null,
    val suggestedPrerequisiteCode: String? = null
) {
    val activeSlot: DailyProblemState?
        get() = dailyProblems.getOrNull(selectedProblemIndex)

    val activeProblem: MathProblem?
        get() = bonusProblem ?: activeSlot?.problem

    val isCurrentSubmitted: Boolean
        get() = if (bonusProblem != null) bonusSubmitted else (activeSlot?.isSubmitted == true)

    val isCurrentCorrect: Boolean
        get() = if (bonusProblem != null) bonusCorrect else (activeSlot?.isCorrect == true)

    val currentSubmittedAnswer: String?
        get() = if (bonusProblem != null) bonusAnswer else activeSlot?.userAnswer
}

private data class AttemptLocalState(
    val selectedProblemIndex: Int? = null,
    val draftInput: String = "",
    val selectedChoice: String? = null,
    val showHint: Boolean = false,
    val isFetching: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val promotedBannerTier: MathTier? = null,
    val streakJustIncremented: Boolean = false,
    val bonusProblem: MathProblem? = null,
    val bonusAnswer: String? = null,
    val bonusSubmitted: Boolean = false,
    val bonusCorrect: Boolean = false,
    val misconceptionExplanation: String? = null,
    val suggestedPrerequisiteCode: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MathProblemViewModel @Inject constructor(
    private val mathProblemRepository: MathProblemRepository,
    private val progressRepository: MathProgressRepository
) : ViewModel() {

    private val activeEpochDay = MutableStateFlow(MathProgressRepository.currentLocalEpochDay())
    private val attemptState = MutableStateFlow(AttemptLocalState())
    private var fetchJob: kotlinx.coroutines.Job? = null

    init {
        fetchDailyProblems(activeEpochDay.value)
    }

    private val dailyProblemsFlow = activeEpochDay.flatMapLatest { epochDay ->
        mathProblemRepository.observeDailyProblems(epochDay)
    }

    private val streakStatusFlow = activeEpochDay.flatMapLatest { epochDay ->
        mathProblemRepository.observeStreakStatus(epochDay)
    }

    val uiState: StateFlow<MathProblemUiState> = combine(
        activeEpochDay,
        progressRepository.userProgressFlow,
        progressRepository.preferencesFlow,
        dailyProblemsFlow,
        streakStatusFlow,
        attemptState
    ) { values ->
        val epochDay = values[0] as Long
        val userProgress = values[1] as UserProgressEntity?
        val prefs = values[2] as com.example.data.local.UserPreferencesState
        @Suppress("UNCHECKED_CAST")
        val storedDaily = values[3] as List<DailyProblemState>
        val streakStatus = values[4] as StreakStatus
        val local = values[5] as AttemptLocalState
        val progress = userProgress ?: UserProgressEntity()
        val currentTier = MathTier.fromLevel(progress.currentTierLevel)
        val dailyProblems = if (storedDaily.isNotEmpty()) {
            storedDaily
        } else {
            CurriculumRepository.generateDailyProblems(
                tier = currentTier,
                epochDay = epochDay,
                consecutiveCorrect = progress.consecutiveCorrect,
                maxLearnedTierLevel = currentTier.level,
                highSchoolTrack = prefs.highSchoolTrack
            ).mapIndexed { idx, problem ->
                DailyProblemState(index = idx, problem = problem)
            }
        }
        val firstUnsolved = dailyProblems.indexOfFirst { !it.isSubmitted }.let { if (it == -1) 0 else it }
        val selectedIndex = (local.selectedProblemIndex ?: firstUnsolved)
            .coerceIn(0, (dailyProblems.size - 1).coerceAtLeast(0))
        val dailyCompleted = dailyProblems.isNotEmpty() && dailyProblems.all { it.isSubmitted }
        val stillLoading = local.isFetching && storedDaily.isEmpty()

        MathProblemUiState(
            isLoading = stillLoading,
            todayEpochDay = epochDay,
            currentTier = currentTier,
            highSchoolTrack = prefs.highSchoolTrack,
            consecutiveCorrect = progress.consecutiveCorrect,
            dailyProblems = dailyProblems,
            selectedProblemIndex = selectedIndex,
            dailyCompleted = dailyCompleted,
            currentStreak = streakStatus.currentStreak,
            bestStreak = streakStatus.bestStreak,
            isStreakCompletedToday = streakStatus.isCompletedToday,
            streakJustIncremented = local.streakJustIncremented,
            draftInput = local.draftInput,
            selectedChoice = local.selectedChoice,
            showHintForCurrent = local.showHint,
            isSubmitting = local.isSubmitting,
            errorMessage = local.errorMessage,
            promotedBannerTier = local.promotedBannerTier,
            bonusProblem = local.bonusProblem,
            bonusAnswer = local.bonusAnswer,
            bonusSubmitted = local.bonusSubmitted,
            bonusCorrect = local.bonusCorrect,
            misconceptionExplanation = local.misconceptionExplanation,
            suggestedPrerequisiteCode = local.suggestedPrerequisiteCode
        )
    }.catch { throwable ->
        emit(
            MathProblemUiState(
                isLoading = false,
                todayEpochDay = activeEpochDay.value,
                errorMessage = throwable.message ?: "Unable to load daily problems"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MathProblemUiState()
    )

    fun fetchDailyProblems(epochDay: Long = activeEpochDay.value) {
        fetchJob?.cancel()
        activeEpochDay.value = epochDay
        attemptState.update { it.copy(isFetching = true, errorMessage = null) }
        fetchJob = viewModelScope.launch {
            runCatching {
                progressRepository.ensureInitialized(epochDay)
                mathProblemRepository.ensureStreakInitialized(epochDay)
                if (!mathProblemRepository.hasProblemsForDay(epochDay)) {
                    val stateSnap = uiState.value
                    val generated = CurriculumRepository.generateDailyProblems(
                        tier = stateSnap.currentTier,
                        epochDay = epochDay,
                        consecutiveCorrect = stateSnap.consecutiveCorrect,
                        maxLearnedTierLevel = stateSnap.currentTier.level,
                        highSchoolTrack = stateSnap.highSchoolTrack
                    )
                    mathProblemRepository.saveDailyProblems(epochDay, generated)
                }
            }.onSuccess {
                attemptState.update { it.copy(isFetching = false) }
            }.onFailure { throwable ->
                if (throwable is kotlinx.coroutines.CancellationException) throw throwable
                attemptState.update {
                    it.copy(
                        isFetching = false,
                        errorMessage = throwable.message ?: "Failed to load daily problems"
                    )
                }
            }
        }
    }

    fun selectProblemIndex(index: Int) {
        attemptState.update {
            it.copy(
                selectedProblemIndex = index,
                draftInput = "",
                selectedChoice = null,
                showHint = false,
                errorMessage = null,
                bonusProblem = null,
                bonusSubmitted = false,
                bonusAnswer = null,
                bonusCorrect = false
            )
        }
    }

    fun updateDraftInput(input: String) {
        attemptState.update { it.copy(draftInput = input, errorMessage = null) }
    }

    fun selectChoice(choice: String?) {
        attemptState.update { it.copy(selectedChoice = choice, errorMessage = null) }
    }

    fun toggleHint() {
        attemptState.update { it.copy(showHint = !it.showHint) }
    }

    fun dismissPromotionBanner() {
        attemptState.update { it.copy(promotedBannerTier = null) }
    }

    fun dismissStreakCelebration() {
        attemptState.update { it.copy(streakJustIncremented = false) }
    }

    fun submitAnswer(rawAnswer: String) {
        val state = uiState.value
        if (state.isSubmitting) return

        val activeBonus = state.bonusProblem
        if (activeBonus != null) {
            if (state.bonusSubmitted) return
            attemptState.update { it.copy(isSubmitting = true, errorMessage = null) }
            viewModelScope.launch {
                runCatching {
                    progressRepository.submitProblemAnswer(
                        epochDay = state.todayEpochDay,
                        problemIndex = 99,
                        problem = activeBonus,
                        userAnswer = rawAnswer,
                        isBonus = true
                    )
                }.onSuccess { outcome ->
                    attemptState.update {
                        it.copy(
                            isSubmitting = false,
                            bonusAnswer = rawAnswer.trim(),
                            bonusSubmitted = true,
                            bonusCorrect = outcome.isCorrect,
                            showHint = false,
                            promotedBannerTier = outcome.promotedToTier ?: it.promotedBannerTier
                        )
                    }
                }.onFailure { throwable ->
                    attemptState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = throwable.message ?: "Could not submit bonus answer"
                        )
                    }
                }
            }
            return
        }

        val slot = state.dailyProblems.getOrNull(state.selectedProblemIndex) ?: return
        if (slot.isSubmitted) return

        val submittedIndex = state.selectedProblemIndex
        attemptState.update {
            it.copy(
                selectedProblemIndex = submittedIndex,
                isSubmitting = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            runCatching {
                progressRepository.submitProblemAnswer(
                    epochDay = state.todayEpochDay,
                    problemIndex = slot.index,
                    problem = slot.problem,
                    userAnswer = rawAnswer,
                    isBonus = false
                )
            }.onSuccess { outcome ->
                if (outcome.unreadHowToStandardCodes.isNotEmpty()) {
                    attemptState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Read the how-to lesson first"
                        )
                    }
                    return@onSuccess
                }
                attemptState.update {
                    it.copy(
                        isSubmitting = false,
                        promotedBannerTier = outcome.promotedToTier ?: it.promotedBannerTier,
                        streakJustIncremented = it.streakJustIncremented || outcome.streakIncremented,
                        showHint = false,
                        misconceptionExplanation = outcome.misconceptionExplanation,
                        suggestedPrerequisiteCode = outcome.suggestedPrerequisiteCode
                    )
                }
            }.onFailure { throwable ->
                attemptState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = throwable.message ?: "Could not submit answer"
                    )
                }
            }
        }
    }

    fun advanceToNextProblem() {
        val state = uiState.value
        if (state.bonusProblem != null) {
            startBonusProblem()
            return
        }
        val nextUnsolved = state.dailyProblems.indexOfFirst { !it.isSubmitted }
        if (nextUnsolved != -1) {
            attemptState.update {
                it.copy(
                    selectedProblemIndex = nextUnsolved,
                    draftInput = "",
                    selectedChoice = null,
                    showHint = false,
                    errorMessage = null
                )
            }
        } else if (state.selectedProblemIndex < state.dailyProblems.lastIndex) {
            attemptState.update {
                it.copy(
                    selectedProblemIndex = state.selectedProblemIndex + 1,
                    draftInput = "",
                    selectedChoice = null,
                    showHint = false,
                    errorMessage = null
                )
            }
        }
    }

    fun startBonusProblem() {
        val stateSnap = uiState.value
        val tier = stateSnap.currentTier
        val seed = System.currentTimeMillis()
        val problem = CurriculumRepository.generateBonusProblem(
            tier = tier,
            seed = seed,
            consecutiveCorrect = stateSnap.consecutiveCorrect,
            maxLearnedTierLevel = tier.level,
            highSchoolTrack = stateSnap.highSchoolTrack
        )
        attemptState.update {
            it.copy(
                bonusProblem = problem,
                bonusAnswer = null,
                bonusSubmitted = false,
                bonusCorrect = false,
                draftInput = "",
                selectedChoice = null,
                showHint = false,
                errorMessage = null
            )
        }
    }

    fun exitBonusMode() {
        attemptState.update {
            it.copy(
                bonusProblem = null,
                bonusAnswer = null,
                bonusSubmitted = false,
                bonusCorrect = false,
                draftInput = "",
                selectedChoice = null,
                showHint = false,
                errorMessage = null
            )
        }
    }

    fun clearTransientAttemptState() {
        attemptState.value = AttemptLocalState()
    }
}
