package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.ui.components.AdaptiveMasteryBar
import com.example.ui.components.EditorialCard
import com.example.ui.components.PilotTierAdvanceCard
import com.example.ui.components.ProblemAnswerSection
import com.example.ui.components.ProblemFormulaBox
import com.example.ui.components.safeHintText
import com.example.ui.components.ProblemComplexityBadges
import com.example.ui.components.StreakBadgePill
import com.example.ui.components.TierBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun PracticeScreen(
    uiState: AxiomUiState,
    onSelectPracticeTier: (MathTier) -> Unit,
    onUpdateProgressionDraft: (String) -> Unit,
    onSelectProgressionChoice: (String?) -> Unit,
    onToggleProgressionHint: () -> Unit,
    onSubmitProgressionAnswer: (String) -> Unit,
    onNextProgressionProblem: () -> Unit,
    onGoToDailyProblems: () -> Unit,
    onOpenLesson: (MathTier?) -> Unit,
    onDismissPromotion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val track = uiState.highSchoolTrack
    val maxUnlockedLevel = maxOf(
        uiState.currentTier.level,
        uiState.highestTierReached.level,
        uiState.practiceTier.level
    )
    val visibleTiers = remember(uiState.tierProgressMap, maxUnlockedLevel, uiState.grade6Complete) {
        MathTier.entries.filter { tier ->
            tier.level <= 2 ||
                tier.level <= maxUnlockedLevel ||
                uiState.tierProgressMap[tier.level]?.unlocked == true
        }
    }
    fun isTierLocked(tier: MathTier): Boolean =
        tier.level > 1 && !uiState.grade6Complete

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
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Practice",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Climb the tier with problems at each skill’s current mastery step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StreakBadgePill(streakCount = uiState.currentStreak)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Promotion banner when tier progression unlocks a higher tier
            AnimatedVisibility(visible = uiState.promotedBannerTier != null) {
                uiState.promotedBannerTier?.let { newTier ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(axiomColors.masteryContainer)
                            .border(1.dp, axiomColors.mastery.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                            .padding(16.dp)
                            .testTag("practice_promotion_banner")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = axiomColors.mastery
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Difficulty Increased · Tier ${newTier.level}",
                                style = MaterialTheme.typography.titleMedium,
                                color = axiomColors.onMasteryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Consistent mastery unlocked ${newTier.displayTitle(track)} (${newTier.displayGradeBand(track)}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = axiomColors.onMasteryContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onDismissPromotion()
                                    onOpenLesson(newTier)
                                },
                                modifier = Modifier.testTag("practice_open_promoted_lesson")
                            ) {
                                Text("Open Lesson")
                            }
                            TextButton(onClick = onDismissPromotion) {
                                Text("Dismiss", color = axiomColors.onMasteryContainer)
                            }
                        }
                    }
                }
            }

            // Adaptive Mastery Status
            AdaptiveMasteryBar(
                currentTier = uiState.currentTier,
                consecutiveCorrect = uiState.consecutiveCorrect,
                track = track
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Progress Status Banner
            val completedDaily = uiState.dailyProblems.count { it.isSubmitted }
            val totalDaily = uiState.dailyProblems.size
            if (!uiState.dailyCompleted && totalDaily > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY PROBLEMS: $completedDaily/$totalDaily",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Finish your daily set or practice extra problems anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onGoToDailyProblems,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("practice_go_daily_button")
                    ) {
                        Text("Daily Set")
                    }
                }
            } else if (uiState.dailyCompleted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(axiomColors.masteryContainer.copy(alpha = 0.55f))
                        .border(1.dp, axiomColors.mastery.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("practice_daily_complete_banner"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = axiomColors.mastery,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Daily Set Complete · Keep progressing further below",
                        style = MaterialTheme.typography.labelMedium,
                        color = axiomColors.onMasteryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Unlocked Tier Selector Pills
            Text(
                text = "PRACTICE TIER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                visibleTiers.forEach { tier ->
                    val selected = tier == uiState.practiceTier
                    val locked = isTierLocked(tier)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    locked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    selected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            )
                            .border(
                                width = if (selected && !locked) 1.5.dp else 1.dp,
                                color = if (selected && !locked) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .then(
                                if (locked) Modifier
                                else Modifier.clickable { onSelectPracticeTier(tier) }
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("practice_tier_pill_${tier.level}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (locked) {
                                "${tier.gradeBand} · Locked"
                            } else {
                                tier.gradeBand
                            },
                            modifier = if (locked) Modifier.testTag("practice_tier_locked_${tier.level}") else Modifier,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant
                            else if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (!uiState.grade6Complete) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Master Grade 6 to unlock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("practice_grade6_lock_message")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            uiState.pilotTierAdvance?.takeIf { it.tierLevel == uiState.practiceTier.level }?.let { status ->
                PilotTierAdvanceCard(status = status)
                Spacer(modifier = Modifier.height(12.dp))
            }

            TierProgressionPracticeSection(
                uiState = uiState,
                onUpdateDraft = onUpdateProgressionDraft,
                onSelectChoice = onSelectProgressionChoice,
                onToggleHint = onToggleProgressionHint,
                onSubmitAnswer = onSubmitProgressionAnswer,
                onNextProblem = onNextProgressionProblem
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TierProgressionPracticeSection(
    uiState: AxiomUiState,
    onUpdateDraft: (String) -> Unit,
    onSelectChoice: (String?) -> Unit,
    onToggleHint: () -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onNextProblem: () -> Unit
) {
    val axiomColors = LocalAxiomColors.current
    val problem = uiState.practiceProgressionProblem ?: return
    val isSubmitted = uiState.practiceProgressionSubmitted
    val isCorrect = uiState.practiceProgressionCorrect

    EditorialCard(modifier = Modifier.testTag("practice_prog_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                TierBadge(tier = problem.tier, track = uiState.highSchoolTrack)
            }
            Text(
                text = problem.topicTag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        MasteryTargetedProblems.skillStepLabel(problem.masteryMeta)?.let { label ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("practice_prog_skill_label")
            )
        }

        if (problem.isScenarioExtraction ||
            problem.complexity != ProblemComplexity.STANDARD ||
            problem.combinedConcepts.isNotEmpty()
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            ProblemComplexityBadges(problem = problem)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = problem.prompt,
            style = if (problem.isScenarioExtraction) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineSmall
            },
            color = MaterialTheme.colorScheme.onSurface
        )

        if (!problem.isScenarioExtraction && com.example.domain.math.PreSubmitCopy.safeFormula(problem).isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            ProblemFormulaBox(problem = problem)
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }

        val preSubmitHint = safeHintText(problem)
        val preSubmitFormula = com.example.domain.math.PreSubmitCopy.safeFormula(problem)
        val canShowHint = preSubmitHint.isNotBlank() || (problem.isScenarioExtraction && preSubmitFormula.isNotBlank())
        if (!isSubmitted && canShowHint) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onToggleHint,
                    modifier = Modifier.testTag("practice_prog_hint_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (uiState.practiceProgressionShowHint) {
                            "Hide Hint"
                        } else if (problem.isScenarioExtraction) {
                            "Hint & Formula"
                        } else {
                            "Show Hint"
                        }
                    )
                }
            }

            AnimatedVisibility(visible = uiState.practiceProgressionShowHint) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(axiomColors.streakContainer.copy(alpha = 0.55f))
                        .padding(12.dp)
                ) {
                    if (preSubmitHint.isNotBlank()) {
                        com.example.ui.math.MathText(
                            text = preSubmitHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = axiomColors.onStreakContainer
                        )
                    }
                    if (problem.isScenarioExtraction && preSubmitFormula.isNotBlank()) {
                        if (preSubmitHint.isNotBlank()) Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "EXTRACTED MODEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = axiomColors.onStreakContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preSubmitFormula,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("hint_extracted_formula")
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        ProblemAnswerSection(
            problem = problem,
            draftInput = uiState.practiceProgressionDraft,
            onDraftChange = onUpdateDraft,
            selectedChoice = uiState.practiceProgressionSelectedChoice,
            onSelectChoice = onSelectChoice,
            isSubmitted = isSubmitted,
            submittedAnswer = uiState.practiceProgressionSubmittedAnswer,
            onSubmit = onSubmitAnswer
        )

        AnimatedVisibility(visible = isSubmitted) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCorrect) axiomColors.masteryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        tint = if (isCorrect) axiomColors.mastery else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isCorrect) "Correct · Tier Progress Updated" else "Incorrect",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!isCorrect) {
                            Text(
                                text = "Answer: ${problem.correctAnswer}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "DERIVATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                problem.solutionSteps.forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        com.example.ui.math.MathText(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onNextProblem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("practice_prog_next_button")
                ) {
                    Text("Next Progression Problem")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
