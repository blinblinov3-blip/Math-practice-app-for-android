package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.StatsRepository
import com.example.domain.stats.StatsSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statsRepository: StatsRepository
) : ViewModel() {
    private val _stats = MutableStateFlow<StatsSnapshot?>(null)
    val stats: StateFlow<StatsSnapshot?> = _stats.asStateFlow()

    private val _ruleResults = MutableStateFlow<Map<String, com.example.domain.mastery.LessonPlanner.RuleResults>>(emptyMap())
    /** Recent understanding-item results per standard (drives "rules repeatedly missed" on Lessons). */
    val ruleResults: StateFlow<Map<String, com.example.domain.mastery.LessonPlanner.RuleResults>> = _ruleResults.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch { _stats.value = statsRepository.load() }
        viewModelScope.launch { _ruleResults.value = statsRepository.ruleResults() }
    }
}
