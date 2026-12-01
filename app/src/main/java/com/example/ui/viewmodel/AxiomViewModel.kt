package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailySessionEntity
import com.example.data.local.Lesson
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.data.local.StreakEntity
import com.example.data.local.TierProgressEntity
import com.example.data.local.UserProgressEntity
import com.example.data.repository.LessonRepository
import com.example.data.repository.MathProblemRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.mastery.NonPilotStandardProgress
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.PilotTierAdvanceStatus
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.DailyProblemState
import com.example.domain.model.FoundationalLesson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.StandardQuickCheck
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PracticeModeType(val label: String) {
    TIER_PROGRESSION("Tier Progression")
}

data class StandardPracticeReview(
    val standardCode: String,
    val check: StandardQuickCheck,
    val selectedOptionIndex: Int,
    val wasCorrect: Boolean,
    val previousMastery: Int,
    val resultingMastery: Int,
    val isReplay: Boolean
)

data class AxiomUiState(
    val isLoading: Boolean = true,
    val todayEpochDay: Long = MathProgressRepository.currentLocalEpochDay(),
    val currentTier: MathTier = MathTier.GRADE_6_CCSSM,
    val highestTierReached: MathTier = MathTier.GRADE_6_CCSSM,
    val highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
    val consecutiveCorrect: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val completedProblemCount: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val dailyProblems: List<DailyProblemState> = emptyList(),
    val selectedProblemIndex: Int = 0,
    val dailyCompleted: Boolean = false,
    val lessonNeedsAttention: Boolean = true,
    val activeLesson: InteractiveLesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM),
    val showLessonModal: Boolean = false,
    val promotedBannerTier: MathTier? = null,
    val bonusProblem: MathProblem? = null,
    val bonusAnswer: String? = null,
    val bonusSubmitted: Boolean = false,
    val bonusCorrect: Boolean = false,
    val showHintForCurrent: Boolean = false,
    val practiceTier: MathTier = MathTier.GRADE_6_CCSSM,
    val practiceLesson: InteractiveLesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM),
    val practiceModeType: PracticeModeType = PracticeModeType.TIER_PROGRESSION,
    val selectedPracticeStandardCode: String? = null,
    val standardPracticeReview: StandardPracticeReview? = null,
    val isPracticeReplayActive: Boolean = false,
    val practiceReplayStep: Int = 0,
    val practiceReplayOffset: Int = 0,
    val practiceProgressionProblem: MathProblem? = null,
    val practiceProgressionDraft: String = "",
    val practiceProgressionSelectedChoice: String? = null,
    val practiceProgressionShowHint: Boolean = false,
    val practiceProgressionSubmitted: Boolean = false,
    val practiceProgressionSubmittedAnswer: String? = null,
    val practiceProgressionCorrect: Boolean = false,
    val tierProgressMap: Map<Int, TierProgressEntity> = emptyMap(),
    val lessonProgressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val standardProgressByModule: Map<String, Map<String, StandardLessonProgressEntity>> = emptyMap(),
    val lessonsById: Map<String, Lesson> = emptyMap(),
    val cachedLessonsById: Map<String, InteractiveLesson> = emptyMap(),
    val cachedFoundations: List<FoundationalLesson> = FoundationalLessonsCatalog.modules,
    val activeFoundation: FoundationalLesson? = null,
    val showFoundationModal: Boolean = false,
    val cachedLessonCount: Int = 0,
    val cachedStandardCount: Int = 0,
    val completedModuleCount: Int = 0,
    val offlineReadyModuleCount: Int = 0,
    val pendingSyncModuleCount: Int = 0,
    val allSessions: List<DailySessionEntity> = emptyList(),
    val recentAttempts: List<ProblemAttemptEntity> = emptyList(),
    val lessonFocusStandardCodes: Set<String> = emptySet(),
    val masteryProgressByCode: Map<String, StandardMasteryProgress> = emptyMap(),
    val dueReviewCount: Int = 0,
    val pilotTierAdvance: PilotTierAdvanceStatus? = null,
    val grade6Complete: Boolean = false,
    val allPilotStandards: List<MasteryStandard> = emptyList(),
    val masterySourceAttribution: String = "",
    val showPilotLesson: Boolean = false,
    val activePilotStandardCode: String? = null,
    val pilotPracticeProblem: MathProblem? = null,
    val pilotPracticeDraft: String = "",
    val pilotPracticeChoice: String? = null,
    val pilotPracticeSubmitted: Boolean = false,
    val pilotPracticeCorrect: Boolean = false,
    val pilotPracticeExplanation: String? = null,
    val dailyBriefCollapsedEpochDay: Long = -1L
)


private data class LocalEphemeralState(
    val selectedProblemIndex: Int? = null,
    val showLessonModal: Boolean = false,
    val lessonTierOverride: MathTier? = null,
    val showFoundationModal: Boolean = false,
    val activeFoundationId: String? = null,
    val dismissedLessonKeys: Set<String> = emptySet(),
    val promotedBannerTier: MathTier? = null,
    val bonusProblem: MathProblem? = null,
    val bonusAnswer: String? = null,
    val bonusSubmitted: Boolean = false,
    val bonusCorrect: Boolean = false,
    val showHint: Boolean = false,
    val practiceTierOverride: MathTier? = null,
    val practiceModeType: PracticeModeType = PracticeModeType.TIER_PROGRESSION,
    val selectedPracticeStandardCode: String? = null,
    val standardPracticeReview: StandardPracticeReview? = null,
    val isPracticeReplayActive: Boolean = false,
    val practiceReplayStep: Int = 0,
    val practiceReplayOffset: Int = 0,
    val practiceProgressionProblem: MathProblem? = null,
    val practiceProgressionDraft: String = "",
    val practiceProgressionSelectedChoice: String? = null,
    val practiceProgressionShowHint: Boolean = false,
    val practiceProgressionSubmitted: Boolean = false,
    val practiceProgressionSubmittedAnswer: String? = null,
    val practiceProgressionCorrect: Boolean = false,
    val lessonFocusStandardCodes: Set<String> = emptySet(),
    val showPilotLesson: Boolean = false,
    val activePilotStandardCode: String? = null,
    val pilotPracticeProblem: MathProblem? = null,
    val pilotPracticeDraft: String = "",
    val pilotPracticeChoice: String? = null,
    val pilotPracticeSubmitted: Boolean = false,
    val pilotPracticeCorrect: Boolean = false,
    val pilotPracticeExplanation: String? = null
)


@HiltViewModel
class AxiomViewModel @Inject constructor(
    private val application: Application,
    private val mathProblemRepository: MathProblemRepository,
    private val lessonRepository: LessonRepository,
    private val repository: MathProgressRepository
) : ViewModel() {

    private val todayEpochDay: Long = MathProgressRepository.currentLocalEpochDay()
    private val ephemeral = MutableStateFlow(LocalEphemeralState())

    init {
        viewModelScope.launch {
            repository.ensureInitialized(todayEpochDay)
        }
    }

    private val lessonCacheSnapshotFlow = combine(
        lessonRepository.cachedLessonsWithStandardsFlow,
        lessonRepository.cachedLessonCountFlow,
        lessonRepository.cachedStandardCountFlow,
        lessonRepository.cachedFoundationsFlow
    ) { cachedLessons, cachedLessonCount, cachedStandardCount, cachedFoundations ->
        LessonCacheSnapshot(
            cachedLessonsById = cachedLessons.associateBy { it.id },
            cachedFoundations = cachedFoundations,
            cachedLessonCount = cachedLessonCount,
            cachedStandardCount = cachedStandardCount
        )
    }

    private val roomProgressFlow = combine(
        repository.userProgressFlow,
        repository.streakFlow,
        mathProblemRepository.observeDailyProblems(todayEpochDay),
        repository.allTierProgressFlow,
        repository.allSessionsFlow,
        repository.recentAttemptsFlow,
        repository.completedProblemCountFlow,
        repository.allLessonProgressFlow,
        lessonRepository.allLessonsFlow,
        repository.allStandardLessonProgressFlow,
        lessonCacheSnapshotFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        RoomSnapshot(
            userProgress = (values[0] as UserProgressEntity?) ?: UserProgressEntity(),
            streak = (values[1] as StreakEntity?) ?: StreakEntity(),
            storedDailyProblems = values[2] as List<DailyProblemState>,
            tierProgress = values[3] as List<TierProgressEntity>,
            sessions = values[4] as List<DailySessionEntity>,
            recentAttempts = values[5] as List<ProblemAttemptEntity>,
            completedProblemCount = values[6] as Int,
            lessonProgress = values[7] as List<LessonProgressEntity>,
            lessons = values[8] as List<Lesson>,
            standardProgress = values[9] as List<StandardLessonProgressEntity>,
            lessonCache = values[10] as LessonCacheSnapshot
        )
    }

    val uiState: StateFlow<AxiomUiState> = combine(
        repository.preferencesFlow,
        roomProgressFlow,
        ephemeral,
        repository.masteryRepository.progressFlow
    ) { prefs, snapshot, local, masteryProgress ->
        val userProgress = snapshot.userProgress
        val streak = snapshot.streak
        val currentTier = MathTier.fromLevel(userProgress.currentTierLevel)

        val dailyProblems = if (snapshot.storedDailyProblems.isNotEmpty()) {
            snapshot.storedDailyProblems
        } else {
            val fallbackLesson = LessonCatalog.lessonForTier(currentTier, prefs.highSchoolTrack)
            val lesson = snapshot.lessonCache.cachedLessonsById[fallbackLesson.id] ?: fallbackLesson
            val nonPilot = snapshot.standardProgress
                .filter { it.moduleId == lesson.id }
                .associate { row ->
                    row.standardCode to NonPilotStandardProgress(
                        code = row.standardCode,
                        masteryCount = row.masteryCount,
                        isCompleted = row.isCompleted,
                        variantOffset = row.variantOffset
                    )
                }
            MasteryTargetedProblems.generateDaily(
                tier = currentTier,
                lesson = lesson,
                curriculum = repository.masteryRepository.curriculum,
                masteryProgress = masteryProgress,
                nonPilotProgress = nonPilot,
                todayEpochDay = todayEpochDay,
                seed = todayEpochDay * 17L + currentTier.level,
                slotCount = CurriculumRepository.DAILY_PROBLEM_COUNT
            ).mapIndexed { idx, problem ->
                DailyProblemState(index = idx, problem = problem)
            }
        }

        val firstUnsolved = dailyProblems.indexOfFirst { !it.isSubmitted }.let { if (it == -1) 0 else it }
        val selectedIndex = (local.selectedProblemIndex ?: firstUnsolved)
            .coerceIn(0, (dailyProblems.size - 1).coerceAtLeast(0))
        val dailyCompleted = dailyProblems.isNotEmpty() && dailyProblems.all { it.isSubmitted }
        val expectedLessonKey = "${todayEpochDay}_${currentTier.level}"
        val lessonNeedsAttention = prefs.lastLessonKey != expectedLessonKey
        val activeLessonTier = local.lessonTierOverride ?: currentTier
        val shouldAutoShowLesson = lessonNeedsAttention &&
            dailyProblems.none { it.isSubmitted } &&
            expectedLessonKey !in local.dismissedLessonKeys
        val isLessonVisible = local.showLessonModal || shouldAutoShowLesson

        val fallbackActiveLesson = LessonCatalog.lessonForTier(activeLessonTier, prefs.highSchoolTrack)
        val resolvedActiveLesson = snapshot.lessonCache.cachedLessonsById[fallbackActiveLesson.id]
            ?: fallbackActiveLesson

        val standardProgressByModule = snapshot.standardProgress
            .groupBy { it.moduleId }
            .mapValues { (_, items) -> items.associateBy { it.standardCode } }

        val resolvedPracticeTier = local.practiceTierOverride ?: currentTier
        val fallbackPracticeLesson = LessonCatalog.lessonForTier(resolvedPracticeTier, prefs.highSchoolTrack)
        val resolvedPracticeLesson = snapshot.lessonCache.cachedLessonsById[fallbackPracticeLesson.id]
            ?: fallbackPracticeLesson
        val practiceModuleStdProgress = standardProgressByModule[resolvedPracticeLesson.id].orEmpty()
        val resolvedPracticeStandardCode = local.selectedPracticeStandardCode
            ?.takeIf { code -> resolvedPracticeLesson.standardTopics.any { it.code == code } }
            ?: resolvedPracticeLesson.standardTopics.firstOrNull { topic ->
                practiceModuleStdProgress[topic.code]?.isCompleted != true
            }?.code
            ?: resolvedPracticeLesson.standardTopics.firstOrNull()?.code
        val resolvedFoundations = snapshot.lessonCache.cachedFoundations
            .ifEmpty { FoundationalLessonsCatalog.modules }
        val resolvedActiveFoundation = local.activeFoundationId?.let { id ->
            resolvedFoundations.firstOrNull { it.id == id }
        }
        val resolvedProgressionProblem = local.practiceProgressionProblem
            ?: MasteryTargetedProblems.generateProgression(
                tier = resolvedPracticeTier,
                lesson = resolvedPracticeLesson,
                curriculum = repository.masteryRepository.curriculum,
                masteryProgress = masteryProgress,
                nonPilotProgress = practiceModuleStdProgress.toNonPilotProgress(),
                todayEpochDay = todayEpochDay,
                seed = todayEpochDay * 31L + resolvedPracticeTier.level
            )

        AxiomUiState(
            isLoading = false,
            todayEpochDay = todayEpochDay,
            currentTier = currentTier,
            highestTierReached = MathTier.fromLevel(userProgress.highestTierReached),
            highSchoolTrack = prefs.highSchoolTrack,
            consecutiveCorrect = userProgress.consecutiveCorrect,
            currentStreak = streak.currentStreak,
            bestStreak = streak.bestStreak,
            totalAttempts = userProgress.totalSolved,
            totalCorrect = userProgress.totalCorrect,
            completedProblemCount = snapshot.completedProblemCount,
            themeMode = prefs.themeMode,
            remindersEnabled = prefs.remindersEnabled,
            reminderHour = prefs.reminderHour,
            reminderMinute = prefs.reminderMinute,
            dailyProblems = dailyProblems,
            selectedProblemIndex = selectedIndex,
            dailyCompleted = dailyCompleted,
            lessonNeedsAttention = lessonNeedsAttention,
            activeLesson = resolvedActiveLesson,
            showLessonModal = isLessonVisible,
            promotedBannerTier = local.promotedBannerTier,
            bonusProblem = local.bonusProblem,
            bonusAnswer = local.bonusAnswer,
            bonusSubmitted = local.bonusSubmitted,
            bonusCorrect = local.bonusCorrect,
            showHintForCurrent = local.showHint,
            practiceTier = resolvedPracticeTier,
            practiceLesson = resolvedPracticeLesson,
            practiceModeType = local.practiceModeType,
            selectedPracticeStandardCode = resolvedPracticeStandardCode,
            standardPracticeReview = local.standardPracticeReview,
            isPracticeReplayActive = local.isPracticeReplayActive,
            practiceReplayStep = local.practiceReplayStep,
            practiceReplayOffset = local.practiceReplayOffset,
            practiceProgressionProblem = resolvedProgressionProblem,
            practiceProgressionDraft = local.practiceProgressionDraft,
            practiceProgressionSelectedChoice = local.practiceProgressionSelectedChoice,
            practiceProgressionShowHint = local.practiceProgressionShowHint,
            practiceProgressionSubmitted = local.practiceProgressionSubmitted,
            practiceProgressionSubmittedAnswer = local.practiceProgressionSubmittedAnswer,
            practiceProgressionCorrect = local.practiceProgressionCorrect,
            tierProgressMap = snapshot.tierProgress.associateBy { it.tierLevel },
            lessonProgressMap = snapshot.lessonProgress.associateBy { it.moduleId },
            standardProgressByModule = standardProgressByModule,
            lessonsById = snapshot.lessons.associateBy { it.id },
            cachedLessonsById = snapshot.lessonCache.cachedLessonsById,
            cachedFoundations = resolvedFoundations,
            activeFoundation = resolvedActiveFoundation,
            showFoundationModal = local.showFoundationModal && resolvedActiveFoundation != null,
            cachedLessonCount = snapshot.lessonCache.cachedLessonCount,
            cachedStandardCount = snapshot.lessonCache.cachedStandardCount,
            completedModuleCount = snapshot.lessonProgress.count { it.isCompleted },
            offlineReadyModuleCount = snapshot.lessonProgress.count { it.isOfflineAvailable },
            pendingSyncModuleCount = snapshot.lessonProgress.count { it.needsSync },
            allSessions = snapshot.sessions,
            recentAttempts = snapshot.recentAttempts,
            lessonFocusStandardCodes = local.lessonFocusStandardCodes,
            masteryProgressByCode = masteryProgress,
            dueReviewCount = MasteryEngine.dueReviews(masteryProgress.values, todayEpochDay).size,
            pilotTierAdvance = repository.masteryRepository.tierAdvanceStatus(currentTier.level, masteryProgress),
            grade6Complete = repository.masteryRepository.tierAdvanceStatus(1, masteryProgress)?.eligible == true,
            allPilotStandards = repository.masteryRepository.curriculum.standards,
            masterySourceAttribution = "Official standard wording from ${repository.masteryRepository.curriculum.sourceTitle} (${repository.masteryRepository.curriculum.sourceUrl}, retrieved ${repository.masteryRepository.curriculum.sourceRetrieved}). Lesson explanations are original.",
            showPilotLesson = local.showPilotLesson,
            activePilotStandardCode = local.activePilotStandardCode,
            pilotPracticeProblem = local.pilotPracticeProblem,
            pilotPracticeDraft = local.pilotPracticeDraft,
            pilotPracticeChoice = local.pilotPracticeChoice,
            pilotPracticeSubmitted = local.pilotPracticeSubmitted,
            pilotPracticeCorrect = local.pilotPracticeCorrect,
            pilotPracticeExplanation = local.pilotPracticeExplanation,
            dailyBriefCollapsedEpochDay = prefs.dailyBriefCollapsedEpochDay
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AxiomUiState()
    )

    fun selectProblemIndex(index: Int) {
        ephemeral.update {
            it.copy(
                selectedProblemIndex = index,
                bonusProblem = null,
                bonusSubmitted = false,
                bonusAnswer = null,
                showHint = false
            )
        }
    }

    fun toggleHint() {
        ephemeral.update { it.copy(showHint = !it.showHint) }
    }

    fun openLesson(tier: MathTier? = null, focusStandardCodes: Set<String> = emptySet()) {
        val currentState = uiState.value
        val targetTier = tier ?: currentState.currentTier
        val fallbackLesson = LessonCatalog.lessonForTier(targetTier, currentState.highSchoolTrack)
        val cachedLesson = currentState.cachedLessonsById[fallbackLesson.id] ?: fallbackLesson
        ephemeral.update {
            it.copy(
                showLessonModal = true,
                lessonTierOverride = tier,
                lessonFocusStandardCodes = focusStandardCodes
            )
        }
        viewModelScope.launch {
            val lesson = lessonRepository.getCachedLessonForTier(targetTier, currentState.highSchoolTrack)
                .takeIf { it.id == cachedLesson.id } ?: cachedLesson
            repository.markLessonOpened(todayEpochDay, lesson, currentState.highSchoolTrack)
        }
    }

    fun openLessonForStandards(standardCodes: Collection<String>, tier: MathTier? = null) {
        val pilotCode = standardCodes.firstOrNull { repository.masteryRepository.isPilotStandard(it) }
        if (pilotCode != null) {
            openPilotLesson(pilotCode)
            return
        }
        openLesson(tier = tier, focusStandardCodes = standardCodes.toSet())
    }

    fun openPilotLesson(standardCode: String) {
        ephemeral.update {
            it.copy(showPilotLesson = true, activePilotStandardCode = standardCode)
        }
        viewModelScope.launch {
            repository.masteryRepository.markLessonOpened(standardCode)
        }
    }

    fun closePilotLesson() {
        ephemeral.update { it.copy(showPilotLesson = false) }
    }

    fun selectPilotStandard(standardCode: String) {
        val progress = uiState.value.masteryProgressByCode[standardCode]
            ?: StandardMasteryProgress(standardCode)
        val problem = repository.masteryRepository.generatePracticeProblem(
            standardCode = standardCode,
            progress = progress,
            seed = System.currentTimeMillis()
        )
        ephemeral.update {
            it.copy(
                selectedPracticeStandardCode = standardCode,
                activePilotStandardCode = standardCode,
                pilotPracticeProblem = problem,
                pilotPracticeDraft = "",
                pilotPracticeChoice = null,
                pilotPracticeSubmitted = false,
                pilotPracticeCorrect = false,
                pilotPracticeExplanation = null
            )
        }
    }

    fun updatePilotPracticeDraft(value: String) {
        ephemeral.update { it.copy(pilotPracticeDraft = value) }
    }

    fun selectPilotPracticeChoice(value: String?) {
        ephemeral.update { it.copy(pilotPracticeChoice = value) }
    }

    fun startPilotGuided(standardCode: String) {
        val problem = repository.masteryRepository.generateGuidedProblem(standardCode, todayEpochDay)
        ephemeral.update {
            it.copy(
                showPilotLesson = false,
                selectedPracticeStandardCode = standardCode,
                activePilotStandardCode = standardCode,
                pilotPracticeProblem = problem,
                pilotPracticeDraft = "",
                pilotPracticeChoice = null,
                pilotPracticeSubmitted = false,
                pilotPracticeCorrect = false,
                pilotPracticeExplanation = null
            )
        }
    }

    fun submitPilotPractice(answer: String) {
        val problem = ephemeral.value.pilotPracticeProblem ?: return
        val meta = problem.masteryMeta ?: return
        viewModelScope.launch {
            val unread = repository.masteryRepository.unreadHowToStandardCodes(problem)
            if (unread.isNotEmpty()) {
                ephemeral.update {
                    it.copy(pilotPracticeExplanation = "Read the how-to lesson first")
                }
                return@launch
            }
            val isCorrect = CurriculumRepository.isAnswerCorrect(problem, answer)
            val result = repository.masteryRepository.recordAnswer(meta, isCorrect, answer.trim())
            ephemeral.update {
                it.copy(
                    pilotPracticeSubmitted = true,
                    pilotPracticeCorrect = isCorrect,
                    pilotPracticeExplanation = result.misconceptionExplanation
                        ?: result.suggestedPrerequisiteCode?.let { code -> "Suggested step back: $code" }
                )
            }
        }
    }

    fun advancePilotPractice() {
        val code = ephemeral.value.activePilotStandardCode ?: return
        selectPilotStandard(code)
    }

    fun setDailyBriefExpanded(expanded: Boolean) {
        viewModelScope.launch {
            val day = todayEpochDay
            repository.setDailyBriefCollapsedEpochDay(if (expanded) -1L else day)
        }
    }

    fun markSubSkillLessonOpened(subSkillId: String) {
        viewModelScope.launch {
            repository.masteryRepository.markSubSkillLessonOpened(subSkillId)
        }
    }

    fun markStandardHowToOpened(standardCode: String) {
        val state = uiState.value
        viewModelScope.launch {
            repository.markStandardHowToOpened(
                lesson = state.activeLesson,
                track = state.highSchoolTrack,
                standardCode = standardCode
            )
        }
    }

    fun saveLessonInteraction(
        lesson: InteractiveLesson,
        param1: Float?,
        param2: Float?,
        selectedCheckIndex: Int?,
        checkpointPassed: Boolean
    ) {
        val track = uiState.value.highSchoolTrack
        viewModelScope.launch {
            repository.updateLessonInteraction(
                lesson = lesson,
                track = track,
                param1 = param1,
                param2 = param2,
                selectedCheckOptionIndex = selectedCheckIndex,
                checkpointPassed = checkpointPassed
            )
        }
    }

    fun saveStandardQuickCheck(
        lesson: InteractiveLesson,
        standardCode: String,
        selectedOptionIndex: Int,
        isCorrect: Boolean
    ) {
        val track = uiState.value.highSchoolTrack
        viewModelScope.launch {
            repository.recordStandardQuickCheck(
                epochDay = todayEpochDay,
                lesson = lesson,
                track = track,
                standardCode = standardCode,
                selectedOptionIndex = selectedOptionIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun closeLesson(markCompleted: Boolean) {
        val currentState = uiState.value
        val activeKey = "${todayEpochDay}_${currentState.activeLesson.tier.level}"
        ephemeral.update {
            it.copy(
                showLessonModal = false,
                lessonTierOverride = null,
                lessonFocusStandardCodes = emptySet(),
                dismissedLessonKeys = it.dismissedLessonKeys + activeKey
            )
        }
        if (markCompleted) {
            viewModelScope.launch {
                repository.markLessonCompleted(
                    epochDay = todayEpochDay,
                    lesson = currentState.activeLesson,
                    track = currentState.highSchoolTrack,
                    markDailySession = currentState.activeLesson.tier == currentState.currentTier
                )
            }
        }
    }

    fun openFoundation(foundationId: String) {
        ephemeral.update {
            it.copy(
                showFoundationModal = true,
                activeFoundationId = foundationId
            )
        }
    }

    fun closeFoundation(markReviewed: Boolean) {
        val targetId = ephemeral.value.activeFoundationId
        ephemeral.update {
            it.copy(
                showFoundationModal = false,
                activeFoundationId = null
            )
        }
        if (markReviewed && targetId != null) {
            viewModelScope.launch {
                repository.markFoundationReviewed(targetId)
            }
        }
    }

    fun dismissPromotionBanner() {
        ephemeral.update { it.copy(promotedBannerTier = null) }
    }

    fun submitAnswer(rawAnswer: String) {
        val state = uiState.value
        val activeBonus = state.bonusProblem
        if (activeBonus != null) {
            if (state.bonusSubmitted) return
            viewModelScope.launch {
                val outcome = repository.submitProblemAnswer(
                    epochDay = todayEpochDay,
                    problemIndex = 99,
                    problem = activeBonus,
                    userAnswer = rawAnswer,
                    isBonus = true
                )
                ephemeral.update {
                    it.copy(
                        bonusAnswer = rawAnswer.trim(),
                        bonusSubmitted = true,
                        bonusCorrect = outcome.isCorrect,
                        promotedBannerTier = outcome.promotedToTier ?: it.promotedBannerTier
                    )
                }
            }
            return
        }

        val slot = state.dailyProblems.getOrNull(state.selectedProblemIndex) ?: return
        if (slot.isSubmitted) return

        viewModelScope.launch {
            val outcome = repository.submitProblemAnswer(
                epochDay = todayEpochDay,
                problemIndex = slot.index,
                problem = slot.problem,
                userAnswer = rawAnswer,
                isBonus = false
            )
            ephemeral.update {
                it.copy(
                    promotedBannerTier = outcome.promotedToTier ?: it.promotedBannerTier,
                    showHint = false
                )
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
            ephemeral.update {
                it.copy(selectedProblemIndex = nextUnsolved, showHint = false)
            }
        } else if (state.selectedProblemIndex < state.dailyProblems.lastIndex) {
            ephemeral.update {
                it.copy(selectedProblemIndex = state.selectedProblemIndex + 1, showHint = false)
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
        ephemeral.update {
            it.copy(
                bonusProblem = problem,
                bonusAnswer = null,
                bonusSubmitted = false,
                bonusCorrect = false,
                showHint = false
            )
        }
    }

    fun exitBonusMode() {
        ephemeral.update {
            it.copy(
                bonusProblem = null,
                bonusAnswer = null,
                bonusSubmitted = false,
                bonusCorrect = false,
                showHint = false
            )
        }
    }

    fun selectActiveTier(tier: MathTier, openLessonAfter: Boolean = true) {
        viewModelScope.launch {
            if (tier.level > 1 && !uiState.value.grade6Complete) return@launch
            repository.selectActiveTier(todayEpochDay, tier)
            ephemeral.update {
                it.copy(
                    bonusProblem = null,
                    bonusSubmitted = false,
                    showHint = false,
                    promotedBannerTier = null,
                    showLessonModal = openLessonAfter,
                    lessonTierOverride = if (openLessonAfter) tier else null
                )
            }
        }
    }

    fun setHighSchoolTrack(track: HighSchoolTrack) {
        viewModelScope.launch {
            repository.setHighSchoolTrack(todayEpochDay, track)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderSettings(enabled, hour, minute)
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(application, hour, minute)
            } else {
                ReminderScheduler.cancelDailyReminder(application)
            }
        }
    }

    fun sendTestReminderNotification() {
        NotificationHelper.showDailyReminderNotification(application, isTest = true)
    }

    fun refreshOfflineCache() {
        viewModelScope.launch {
            repository.refreshOfflineLessonCache(forceRefresh = true)
        }
    }

    fun selectPracticeTier(tier: MathTier) {
        val stateSnap = uiState.value
        if (tier.level > 1 && !stateSnap.grade6Complete) return
        val nextProblem = progressionProblemFor(
            tier = tier,
            lesson = LessonCatalog.lessonForTier(tier, stateSnap.highSchoolTrack).let { fallback ->
                stateSnap.cachedLessonsById[fallback.id] ?: fallback
            },
            masteryProgress = stateSnap.masteryProgressByCode,
            standardProgress = stateSnap.standardProgressByModule,
            todayEpochDay = todayEpochDay,
            seed = System.currentTimeMillis()
        )
        ephemeral.update {
            it.copy(
                practiceTierOverride = tier,
                selectedPracticeStandardCode = null,
                standardPracticeReview = null,
                isPracticeReplayActive = false,
                practiceReplayStep = 0,
                practiceReplayOffset = 0,
                practiceProgressionProblem = nextProblem,
                practiceProgressionDraft = "",
                practiceProgressionSelectedChoice = null,
                practiceProgressionShowHint = false,
                practiceProgressionSubmitted = false,
                practiceProgressionSubmittedAnswer = null,
                practiceProgressionCorrect = false
            )
        }
    }

    fun selectPracticeStandard(standardCode: String) {
        ephemeral.update {
            it.copy(
                selectedPracticeStandardCode = standardCode,
                standardPracticeReview = null,
                isPracticeReplayActive = false,
                practiceReplayStep = 0,
                practiceReplayOffset = 0
            )
        }
    }

    fun submitStandardPracticeOption(standardCode: String, optionIndex: Int) {
        val state = uiState.value
        if (state.standardPracticeReview != null) return
        val lesson = state.practiceLesson
        val miniLesson = lesson.standardLessons.firstOrNull { it.standardCode == standardCode } ?: return
        val persisted = state.standardProgressByModule[lesson.id]?.get(standardCode)
        val isReplay = state.isPracticeReplayActive
        val prevMastery = if (isReplay) {
            state.practiceReplayStep.coerceIn(0, 3)
        } else {
            if (persisted?.isCompleted == true) 3 else (persisted?.masteryCount ?: 0).coerceIn(0, 3)
        }
        val variantOffset = if (isReplay) state.practiceReplayOffset else (persisted?.variantOffset ?: 0)
        val check = miniLesson.activeCheck(prevMastery, variantOffset)
        val isCorrect = optionIndex == check.correctIndex
        val nextMastery = if (isCorrect) {
            (prevMastery + 1).coerceAtMost(3)
        } else {
            (prevMastery - 1).coerceAtLeast(0)
        }
        val nextReplayOffset = if (isCorrect) variantOffset else variantOffset + 1

        ephemeral.update {
            it.copy(
                practiceReplayStep = if (isReplay) nextMastery else it.practiceReplayStep,
                practiceReplayOffset = if (isReplay) nextReplayOffset else it.practiceReplayOffset,
                standardPracticeReview = StandardPracticeReview(
                    standardCode = standardCode,
                    check = check,
                    selectedOptionIndex = optionIndex,
                    wasCorrect = isCorrect,
                    previousMastery = prevMastery,
                    resultingMastery = nextMastery,
                    isReplay = isReplay
                )
            )
        }

        if (!isReplay) {
            viewModelScope.launch {
                repository.submitStandardPracticeCheck(
                    epochDay = todayEpochDay,
                    lesson = lesson,
                    track = state.highSchoolTrack,
                    standardCode = standardCode,
                    check = check,
                    selectedOptionIndex = optionIndex
                )
            }
        }
    }

    fun advanceStandardPractice() {
        val review = ephemeral.value.standardPracticeReview
        val completedReplay = review?.isReplay == true && review.wasCorrect && review.resultingMastery >= 3
        ephemeral.update {
            it.copy(
                standardPracticeReview = null,
                isPracticeReplayActive = if (completedReplay) false else it.isPracticeReplayActive,
                practiceReplayStep = if (completedReplay) 0 else it.practiceReplayStep
            )
        }
    }

    fun startStandardPracticeReplay(standardCode: String) {
        val state = uiState.value
        val persistedOffset = state.standardProgressByModule[state.practiceLesson.id]
            ?.get(standardCode)?.variantOffset ?: 0
        ephemeral.update {
            it.copy(
                selectedPracticeStandardCode = standardCode,
                isPracticeReplayActive = true,
                practiceReplayStep = 0,
                practiceReplayOffset = persistedOffset + 1,
                standardPracticeReview = null
            )
        }
    }

    fun updatePracticeProgressionDraft(input: String) {
        ephemeral.update { it.copy(practiceProgressionDraft = input) }
    }

    fun selectPracticeProgressionChoice(choice: String?) {
        ephemeral.update { it.copy(practiceProgressionSelectedChoice = choice) }
    }

    fun togglePracticeProgressionHint() {
        ephemeral.update { it.copy(practiceProgressionShowHint = !it.practiceProgressionShowHint) }
    }

    fun submitPracticeProgressionAnswer(rawAnswer: String) {
        val state = uiState.value
        val problem = state.practiceProgressionProblem ?: return
        if (state.practiceProgressionSubmitted) return
        viewModelScope.launch {
            val outcome = repository.submitProblemAnswer(
                epochDay = todayEpochDay,
                problemIndex = 99,
                problem = problem,
                userAnswer = rawAnswer,
                isBonus = true
            )
            ephemeral.update {
                it.copy(
                    practiceProgressionSubmitted = true,
                    practiceProgressionSubmittedAnswer = rawAnswer.trim(),
                    practiceProgressionCorrect = outcome.isCorrect,
                    practiceProgressionShowHint = false,
                    promotedBannerTier = outcome.promotedToTier ?: it.promotedBannerTier,
                    practiceTierOverride = outcome.promotedToTier ?: it.practiceTierOverride
                )
            }
        }
    }

    fun nextPracticeProgressionProblem() {
        val stateSnap = uiState.value
        val nextProblem = progressionProblemFor(
            tier = stateSnap.practiceTier,
            lesson = stateSnap.practiceLesson,
            masteryProgress = stateSnap.masteryProgressByCode,
            standardProgress = stateSnap.standardProgressByModule,
            todayEpochDay = todayEpochDay,
            seed = System.currentTimeMillis()
        )
        ephemeral.update {
            it.copy(
                practiceProgressionProblem = nextProblem,
                practiceProgressionDraft = "",
                practiceProgressionSelectedChoice = null,
                practiceProgressionShowHint = false,
                practiceProgressionSubmitted = false,
                practiceProgressionSubmittedAnswer = null,
                practiceProgressionCorrect = false
            )
        }
    }


    private fun progressionProblemFor(
        tier: MathTier,
        lesson: InteractiveLesson,
        masteryProgress: Map<String, StandardMasteryProgress>,
        standardProgress: Map<String, Map<String, StandardLessonProgressEntity>>,
        todayEpochDay: Long,
        seed: Long
    ) = MasteryTargetedProblems.generateProgression(
        tier = tier,
        lesson = lesson,
        curriculum = repository.masteryRepository.curriculum,
        masteryProgress = masteryProgress,
        nonPilotProgress = standardProgress[lesson.id].orEmpty().toNonPilotProgress(),
        todayEpochDay = todayEpochDay,
        seed = seed
    )

    private fun Map<String, StandardLessonProgressEntity>.toNonPilotProgress(): Map<String, NonPilotStandardProgress> =
        mapValues { (_, row) ->
            NonPilotStandardProgress(
                code = row.standardCode,
                masteryCount = row.masteryCount,
                isCompleted = row.isCompleted,
                variantOffset = row.variantOffset
            )
        }

    /** Complete restart (only reachable through the guarded reset flow). */
    fun resetProgress(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.resetAllProgress(todayEpochDay)
            ReminderScheduler.cancelDailyReminder(application)
            ephemeral.value = LocalEphemeralState()
            onDone()
        }
    }

    private data class LessonCacheSnapshot(
        val cachedLessonsById: Map<String, InteractiveLesson>,
        val cachedFoundations: List<FoundationalLesson>,
        val cachedLessonCount: Int,
        val cachedStandardCount: Int
    )

    private data class RoomSnapshot(
        val userProgress: UserProgressEntity,
        val streak: StreakEntity,
        val storedDailyProblems: List<DailyProblemState>,
        val tierProgress: List<TierProgressEntity>,
        val sessions: List<DailySessionEntity>,
        val recentAttempts: List<ProblemAttemptEntity>,
        val completedProblemCount: Int,
        val lessonProgress: List<LessonProgressEntity>,
        val lessons: List<Lesson>,
        val standardProgress: List<StandardLessonProgressEntity>,
        val lessonCache: LessonCacheSnapshot
    )
}
