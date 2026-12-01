package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.MathTier
import com.example.ui.components.AdaptiveMasteryBar
import com.example.ui.components.CategoryMasteryOverviewCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.PerformanceTrendsCard
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState

@Composable
fun ProgressScreen(
    uiState: AxiomUiState,
    onPracticeTier: (MathTier) -> Unit = {},
    modifier: Modifier = Modifier,
    onOpenStats: () -> Unit = {},
    onOpenPlacement: () -> Unit = {},
    understanding: com.example.domain.stats.UnderstandingSplit? = null
) {
    val axiomColors = LocalAxiomColors.current
    val accuracyPct = if (uiState.totalAttempts > 0) {
        (uiState.totalCorrect * 100) / uiState.totalAttempts
    } else {
        0
    }
    val masteredCount = uiState.tierProgressMap.values.count { it.mastered }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Progress",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Consistency, accuracy, and tier mastery",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier.testTag("progress_open_stats")
                ) { Text("Detailed stats") }
                androidx.compose.material3.TextButton(
                    onClick = onOpenPlacement,
                    modifier = Modifier.testTag("progress_open_placement")
                ) { Text("Placement test") }
            }

            if (understanding != null && (understanding.proceduralAnswered + understanding.conceptualAnswered) > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                UnderstandingSplitCard(understanding)
            }

            Spacer(modifier = Modifier.height(14.dp))

            AdaptiveMasteryBar(
                currentTier = uiState.currentTier,
                consecutiveCorrect = uiState.consecutiveCorrect,
                track = uiState.highSchoolTrack
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    label = "CURRENT STREAK",
                    value = "${uiState.currentStreak} days",
                    accentColor = axiomColors.streak,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "BEST STREAK",
                    value = "${uiState.bestStreak} days",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    label = "PROBLEMS SOLVED",
                    value = "${uiState.totalAttempts}",
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "ACCURACY",
                    value = "$accuracyPct%",
                    accentColor = axiomColors.mastery,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Performance Trends Over Time Visualization
            PerformanceTrendsCard(
                sessions = uiState.allSessions,
                todayEpochDay = uiState.todayEpochDay,
                highSchoolTrack = uiState.highSchoolTrack
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Mastery & Practice Needs Visualization
            CategoryMasteryOverviewCard(
                tierProgressMap = uiState.tierProgressMap,
                recentAttempts = uiState.recentAttempts,
                onPracticeTier = onPracticeTier,
                highSchoolTrack = uiState.highSchoolTrack
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 28-Day Activity Heatmap
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "28-Day Activity",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$masteredCount / ${MathTier.entries.size} Tiers Mastered",
                        style = MaterialTheme.typography.labelMedium,
                        color = axiomColors.mastery
                    )
                }
                val totalModules = LessonCatalog.allModuleEntries().size
                val cachedCount = if (uiState.cachedLessonCount > 0) uiState.cachedLessonCount else uiState.offlineReadyModuleCount
                val cacheDetail = if (uiState.cachedStandardCount > 0) {
                    "$cachedCount/$totalModules Cached · ${uiState.cachedStandardCount} Standards Offline"
                } else {
                    "${uiState.offlineReadyModuleCount} Offline Ready"
                }
                Text(
                    text = "${uiState.completedModuleCount}/$totalModules Modules Completed · $cacheDetail",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                val sessionsByDay = uiState.allSessions.associateBy { it.epochDay }
                val startDay = uiState.todayEpochDay - 27L
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (week in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (day in 0 until 7) {
                                val epochDay = startDay + week * 7L + day
                                val session = sessionsByDay[epochDay]
                                val isToday = epochDay == uiState.todayEpochDay
                                val fill = when {
                                    session != null && session.completed -> axiomColors.mastery
                                    session != null && session.solvedCount > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.4f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(fill)
                                        .border(
                                            width = if (isToday) 1.5.dp else 0.dp,
                                            color = if (isToday) MaterialTheme.colorScheme.onSurface else fill,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Green: daily set completed · Blue: partial session · Outlined: today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Per-Tier Mastery Breakdown
            EditorialCard {
                Text(
                    text = "Tier Mastery Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MathTier.entries.forEach { tier ->
                        val prog = uiState.tierProgressMap[tier.level]
                        val correct = prog?.correctCount ?: 0
                        val ratio = (correct.toFloat() / tier.masteryTarget.toFloat()).coerceIn(0f, 1f)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "T${tier.level} · ${tier.displayTitle(uiState.highSchoolTrack)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$correct/${tier.masteryTarget}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (prog?.mastered == true) axiomColors.mastery else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = if (prog?.mastered == true) axiomColors.mastery else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Math Problem History (Room-persisted offline)
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Problem History",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${uiState.completedProblemCount} stored offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.recentAttempts.isEmpty()) {
                    Text(
                        text = "No solved problems yet. Complete today's problems to build your offline history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.recentAttempts.take(10).forEach { attempt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "T${attempt.tierLevel} · ${attempt.topicTag}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = attempt.formulaDisplay.replace("\n", "  "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (attempt.isCorrect) {
                                            "Answered: ${attempt.userAnswer}"
                                        } else {
                                            "Yours: ${attempt.userAnswer} · Key: ${attempt.correctAnswer}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (attempt.isCorrect) "PASS" else "MISS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (attempt.isCorrect) axiomColors.mastery else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    EditorialCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accentColor
        )
    }
}
