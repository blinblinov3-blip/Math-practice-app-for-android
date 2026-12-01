package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PlacementStatus
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MasteryRepository
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.PlacementItem
import com.example.domain.mastery.PlacementSession
import com.example.domain.mastery.PlacementUnitResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PlacementPhase { INTRO, QUESTION, RESULTS }

data class PlacementUiState(
    val phase: PlacementPhase = PlacementPhase.INTRO,
    val item: PlacementItem? = null,
    val draft: String = "",
    val answered: Int = 0,
    val maxQuestions: Int = PlacementSession.MAX_QUESTIONS,
    val unitCount: Int = 8,
    val results: List<PlacementUnitResult> = emptyList(),
    val creditedCodes: List<String> = emptyList(),
    /** null while loading; true when this is a fresh learner who has never been offered the test. */
    val offerOnLaunch: Boolean? = null
)

@HiltViewModel
class PlacementViewModel @Inject constructor(
    private val masteryRepository: MasteryRepository,
    private val preferences: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PlacementUiState())
    val state: StateFlow<PlacementUiState> = _state.asStateFlow()
    private var session: PlacementSession? = null

    init {
        viewModelScope.launch {
            val status = preferences.getSnapshot().placementStatus
            masteryRepository.ensureSeeded()
            val progress = masteryRepository.snapshot()
            val fresh = progress.values.none { it.lessonOpened || MasterySequence.hasBegunPractice(it.standardCode, progress) }
            _state.update { it.copy(offerOnLaunch = status == PlacementStatus.NONE && fresh) }
        }
    }

    /** Marks the first-launch offer as handled so it is not shown again. */
    fun skip() {
        viewModelScope.launch {
            if (preferences.getSnapshot().placementStatus == PlacementStatus.NONE) {
                preferences.setPlacementStatus(PlacementStatus.SKIPPED)
            }
            _state.update { it.copy(offerOnLaunch = false) }
        }
    }

    fun start(seed: Long = System.currentTimeMillis()) {
        val s = PlacementSession(masteryRepository.curriculum, seed)
        session = s
        _state.update {
            it.copy(
                phase = PlacementPhase.QUESTION,
                item = s.currentItem(),
                draft = "",
                answered = 0,
                unitCount = s.units.size,
                results = emptyList(),
                creditedCodes = emptyList(),
                offerOnLaunch = false
            )
        }
    }

    fun updateDraft(value: String) = _state.update { it.copy(draft = value) }

    fun submit() {
        val s = session ?: return
        val response = _state.value.draft
        if (response.isBlank()) return
        s.answer(response)
        if (s.finished) finish(s) else _state.update { it.copy(item = s.currentItem(), draft = "", answered = s.questionsAnswered) }
    }

    /** Stop early: units already decided are credited; the rest are left for normal practice. */
    fun finishNow() {
        val s = session ?: return
        s.finishNow()
        finish(s)
    }

    private fun finish(s: PlacementSession) {
        viewModelScope.launch {
            val credited = masteryRepository.applyPlacementCredit(s.creditedStandardCodes())
            preferences.setPlacementStatus(PlacementStatus.COMPLETED)
            _state.update {
                it.copy(
                    phase = PlacementPhase.RESULTS,
                    item = null,
                    draft = "",
                    answered = s.questionsAnswered,
                    results = s.unitResults(),
                    creditedCodes = credited
                )
            }
        }
    }

    fun reset() {
        session = null
        _state.update { PlacementUiState(offerOnLaunch = false) }
    }
}
