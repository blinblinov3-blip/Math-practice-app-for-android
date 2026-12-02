package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.mastery.MasteryStage
import com.example.domain.stats.StatsSnapshot
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.StatsViewModel
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onBack: () -> Unit,
    onOpenPlacement: () -> Unit,
    modifier: Modifier = Modifier,
    practiceHistory: (@Composable () -> Unit)? = null
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    StatsContent(stats = stats, onBack = onBack, onOpenPlacement = onOpenPlacement, modifier = modifier, practiceHistory = practiceHistory)
}

@Composable
fun StatsContent(
    stats: StatsSnapshot?,
    onBack: () -> Unit,
    onOpenPlacement: () -> Unit,
    modifier: Modifier = Modifier,
    /** The older daily-practice (tier) trends, moved here from the Progress tab in 7.4. */
    practiceHistory: (@Composable () -> Unit)? = null
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("stats_screen")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("stats_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Progress & stats", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Everything here is computed on this device from your own practice. Nothing is sent anywhere.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            if (stats == null) {
                Text("Loading…")
                return@Column
            }

            EditorialCard(modifier = Modifier.testTag("stats_grade7")) {
                Text("Road to Grade 7", style = MaterialTheme.typography.titleMedium)
                val g = stats.grade7
                Text(
                    "${g.mastered} of ${g.required} Grade 6 standards mastered · ${g.retained} retained (need ${g.retainedNeeded})",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("stats_grade7_text")
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (g.required == 0) 0f else g.mastered.toFloat() / g.required },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (g.unlocked) "Grade 7 is unlocked." else "Grade 7 unlocks when every standard is mastered and enough are retained.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))

            EditorialCard(modifier = Modifier.testTag("stats_activity")) {
                Text("Last ${stats.days.size} days", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Streak ${stats.currentStreak} day${if (stats.currentStreak == 1) "" else "s"} · best ${stats.bestStreak}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("stats_streak")
                )
                Text(
                    "${stats.totalAnswered} answered · " +
                        (stats.overallAccuracy?.let { "${(it * 100).roundToInt()}% correct" } ?: "no answers yet"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("stats_totals")
                )
                Spacer(Modifier.height(10.dp))
                val maxAnswered = (stats.days.maxOfOrNull { it.answered } ?: 0).coerceAtLeast(1)
                Row(
                    modifier = Modifier.fillMaxWidth().height(90.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    stats.days.forEach { day ->
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            val fraction = day.answered.toFloat() / maxAnswered
                            val correctFraction = if (day.answered == 0) 0f else day.correct.toFloat() / day.answered
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(fraction.coerceAtLeast(0.02f))
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .fillMaxHeight(correctFraction)
                                        .background(LocalAxiomColors.current.mastery)
                                )
                            }
                        }
                    }
                }
                Text(
                    "Bar height = problems answered; green = correct.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))

            EditorialCard(modifier = Modifier.testTag("stats_units")) {
                Text("Grade 6 units", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                stats.units.forEach { u ->
                    Column(modifier = Modifier.padding(vertical = 4.dp).testTag("stats_unit_${u.unit}")) {
                        Text("Unit ${u.unit} · ${u.title}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            listOf(
                                MasteryStage.NOT_STARTED to "not started",
                                MasteryStage.LEARNED to "learned",
                                MasteryStage.PRACTICED to "practiced",
                                MasteryStage.MASTERED to "mastered",
                                MasteryStage.RETAINED to "retained"
                            ).filter { u.count(it.first) > 0 }
                                .joinToString(" · ") { "${u.count(it.first)} ${it.second}" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            UnderstandingSplitCard(stats.understanding)
            Spacer(Modifier.height(12.dp))

            EditorialCard(modifier = Modifier.testTag("stats_misconceptions")) {
                Text("Most-missed mix-ups (30 days)", style = MaterialTheme.typography.titleMedium)
                if (stats.topMisconceptions.isEmpty()) {
                    Text("None recorded yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    stats.topMisconceptions.forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(m.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text("×${m.count}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onOpenPlacement, modifier = Modifier.fillMaxWidth().testTag("stats_placement")) {
                Text("Take the Grade 6 placement test")
            }
            if (practiceHistory != null) {
                Spacer(Modifier.height(20.dp))
                Text("Daily-practice history", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                practiceHistory()
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/** Procedure vs understanding accuracy. Shared by the Stats and Progress screens. */
@Composable
fun UnderstandingSplitCard(split: com.example.domain.stats.UnderstandingSplit, modifier: Modifier = Modifier) {
    EditorialCard(modifier = modifier.testTag("stats_understanding")) {
        Text("Steps vs. understanding", style = MaterialTheme.typography.titleMedium)
        Text(
            "Procedure items ask you to compute. Understanding items ask why a rule works, whether a step is allowed, or where a solution went wrong.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        fun line(label: String, correct: Int, answered: Int, acc: Float?) =
            if (acc == null) "$label: none yet" else "$label: ${(acc * 100).toInt()}% ($correct/$answered)"
        Text(
            line("Procedure", split.proceduralCorrect, split.proceduralAnswered, split.proceduralAccuracy),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag("stats_procedural_accuracy")
        )
        Text(
            line("Understanding", split.conceptualCorrect, split.conceptualAnswered, split.conceptualAccuracy),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag("stats_conceptual_accuracy")
        )
        split.advice?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("stats_understanding_advice"))
        }
    }
}
