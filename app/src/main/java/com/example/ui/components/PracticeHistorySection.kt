package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.model.MathTier
import com.example.ui.viewmodel.AxiomUiState

/** Daily-practice trends and per-tier focus, shown under Detailed stats (formerly on Progress). */
@Composable
fun PracticeHistorySection(uiState: AxiomUiState, onPracticeTier: (MathTier) -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
        PerformanceTrendsCard(
            sessions = uiState.allSessions,
            todayEpochDay = uiState.todayEpochDay,
            highSchoolTrack = uiState.highSchoolTrack
        )
        CategoryMasteryOverviewCard(
            tierProgressMap = uiState.tierProgressMap,
            recentAttempts = uiState.recentAttempts,
            onPracticeTier = onPracticeTier,
            highSchoolTrack = uiState.highSchoolTrack
        )
    }
}
