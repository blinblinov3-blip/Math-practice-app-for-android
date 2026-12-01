package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.DailyBrief
import com.example.domain.curriculum.DailyLessonSupport
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.curriculum.RequiredLessonLink
import com.example.domain.model.MathTier
import com.example.ui.components.AdaptiveMasteryBar
import com.example.ui.components.EditorialCard
import com.example.ui.components.ProblemAnswerSection
import com.example.ui.components.ProblemComplexityBadges
import com.example.ui.components.StreakBadgePill
import com.example.ui.components.TierBadge
import com.example.ui.components.DueReviewCountChip
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState
import com.example.ui.viewmodel.MathProblemUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    uiState: AxiomUiState,
    problemUiState: MathProblemUiState,
    onSelectProblem: (Int) -> Unit,
    onDraftChange: (String) -> Unit,
    onSelectChoice: (String?) -> Unit,
    onToggleHint: () -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onNextProblem: () -> Unit,
    onOpenLesson: (MathTier?) -> Unit,
    onStartBonus: () -> Unit,
    onExitBonus: () -> Unit,
    onDismissPromotion: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPracticeMode: () -> Unit = {},
    onOpenLessonLink: (RequiredLessonLink) -> Unit = {},
    onToggleDailyBrief: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val bonusProblem = problemUiState.bonusProblem
    val activeProblem = problemUiState.activeProblem
    val isSubmitted = problemUiState.isCurrentSubmitted
    val isCorrect = problemUiState.isCurrentCorrect
    val submittedAnswer = problemUiState.currentSubmittedAnswer
    val curriculum = remember(uiState.allPilotStandards) {
        DailyLessonSupport.curriculumFrom(uiState.allPilotStandards)
    }
    val howToOpenedCodes = remember(uiState.standardProgressByModule) {
        uiState.standardProgressByModule.values.flatMap { rows ->
            rows.values.mapNotNull { row ->
                row.standardCode.takeIf { row.howToOpenedAtMillis != null }
            }
        }.toSet()
    }
    val dailyBrief = remember(
        problemUiState.todayEpochDay,
        problemUiState.dailyProblems,
        uiState.highSchoolTrack,
        uiState.allPilotStandards
    ) {
        DailyLessonSupport.buildDailyBrief(
            epochDay = problemUiState.todayEpochDay,
            problems = problemUiState.dailyProblems.map { it.problem },
            curriculum = curriculum,
            track = uiState.highSchoolTrack
        )
    }
    val briefExpanded = uiState.dailyBriefCollapsedEpochDay != problemUiState.todayEpochDay
    val activeLessonLinks = remember(
        activeProblem,
        uiState.highSchoolTrack,
        uiState.allPilotStandards
    ) {
        val problem = if (bonusProblem != null) null else activeProblem
        if (problem == null) emptyList()
        else DailyLessonSupport.linksForProblem(problem, curriculum, uiState.highSchoolTrack)
    }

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
            // Top Editorial Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Math Mastery",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your daily practice",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StreakBadgePill(streakCount = problemUiState.currentStreak)
                Spacer(modifier = Modifier.width(6.dp))
                DueReviewCountChip(count = uiState.dueReviewCount)
                if (uiState.dueReviewCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Open settings"
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Promotion celebration banner when difficulty increases
            AnimatedVisibility(visible = problemUiState.promotedBannerTier != null) {
                problemUiState.promotedBannerTier?.let { newTier ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(axiomColors.masteryContainer)
                            .border(1.dp, axiomColors.mastery.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                            .padding(16.dp)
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
                            text = "Consistent mastery unlocked ${newTier.displayTitle(uiState.highSchoolTrack)} (${newTier.displayGradeBand(uiState.highSchoolTrack)}).",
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
                                modifier = Modifier.testTag("open_promoted_lesson_button")
                            ) {
                                Text("Interactive Lesson")
                            }
                            TextButton(onClick = onDismissPromotion) {
                                Text("Dismiss", color = axiomColors.onMasteryContainer)
                            }
                        }
                    }
                }
            }

            // Real-time Proficiency & Difficulty Level Indicator
            AdaptiveMasteryBar(
                currentTier = problemUiState.currentTier,
                consecutiveCorrect = problemUiState.consecutiveCorrect,
                track = problemUiState.highSchoolTrack
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Daily Interactive Lesson Prompt Card
            val lesson = uiState.activeLesson
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        if (uiState.lessonNeedsAttention) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    )
                    .border(
                        1.dp,
                        if (uiState.lessonNeedsAttention) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        } else {
                            axiomColors.hairline
                        },
                        MaterialTheme.shapes.medium
                    )
                    .clickable { onOpenLesson(null) }
                    .padding(16.dp)
                    .testTag("open_daily_lesson_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Start interactive lesson",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (uiState.lessonNeedsAttention) "TODAY'S INTERACTIVE LESSON" else "REVIEW LESSON",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explore live graph, how-to & real-world uses",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (bonusProblem == null && dailyBrief.sections.isNotEmpty()) {
                DailyBriefCard(
                    brief = dailyBrief,
                    expanded = briefExpanded,
                    masteryProgress = uiState.masteryProgressByCode,
                    howToOpenedCodes = howToOpenedCodes,
                    onToggle = { onToggleDailyBrief(!briefExpanded) },
                    onOpenLessonLink = onOpenLessonLink
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Daily Problem Stepper Row (1..4 Core, 5..6 Scenario) or Bonus Header
            if (bonusProblem == null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "DAILY PROBLEMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "1–4 Core · 5–6 Real-World",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        problemUiState.dailyProblems.forEach { slot ->
                            val isSelected = slot.index == problemUiState.selectedProblemIndex
                            val isScenarioSlot = slot.problem.isScenarioExtraction
                            val bg = when {
                                slot.isSubmitted && slot.isCorrect -> axiomColors.masteryContainer
                                slot.isSubmitted && !slot.isCorrect -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primary
                                isScenarioSlot -> axiomColors.streakContainer.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val fg = when {
                                slot.isSubmitted && slot.isCorrect -> axiomColors.mastery
                                slot.isSubmitted && !slot.isCorrect -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isScenarioSlot -> axiomColors.onStreakContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else if (isScenarioSlot) {
                                            axiomColors.streak.copy(alpha = 0.45f)
                                        } else {
                                            axiomColors.hairline
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectProblem(slot.index) }
                                    .testTag("problem_step_${slot.index}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${slot.index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BONUS PRACTICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = onExitBonus) {
                        Text("Back to Daily Set")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Problem Workspace Card
            if (activeProblem != null) {
                EditorialCard(modifier = Modifier.testTag("active_problem_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TierBadge(
                            tier = activeProblem.tier,
                            track = problemUiState.highSchoolTrack
                        )
                        Text(
                            text = activeProblem.topicTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (activeProblem.isScenarioExtraction ||
                        activeProblem.complexity != com.example.domain.model.ProblemComplexity.STANDARD ||
                        activeProblem.combinedConcepts.isNotEmpty()
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        ProblemComplexityBadges(problem = activeProblem)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = activeProblem.prompt,
                        style = if (activeProblem.isScenarioExtraction) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.headlineSmall
                        },
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (activeLessonLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LearnLessonChips(
                            links = activeLessonLinks,
                            masteryProgress = uiState.masteryProgressByCode,
                            howToOpenedCodes = howToOpenedCodes,
                            onOpenLessonLink = onOpenLessonLink
                        )
                    }

                    if (!activeProblem.isScenarioExtraction) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Mathematical Formula Box (shown upfront only for non-scenario problems)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 18.dp)
                                .testTag("problem_formula_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeProblem.formulaDisplay,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (!isSubmitted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onToggleHint,
                                modifier = Modifier.testTag("toggle_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (problemUiState.showHintForCurrent) {
                                        "Hide Hint"
                                    } else if (activeProblem.isScenarioExtraction) {
                                        "Hint & Formula"
                                    } else {
                                        "Show Hint"
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(visible = problemUiState.showHintForCurrent) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(axiomColors.streakContainer.copy(alpha = 0.55f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = activeProblem.hint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = axiomColors.onStreakContainer
                                )
                                if (activeProblem.isScenarioExtraction) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "EXTRACTED MODEL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = axiomColors.onStreakContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = activeProblem.formulaDisplay,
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
                        problem = activeProblem,
                        draftInput = problemUiState.draftInput,
                        onDraftChange = onDraftChange,
                        selectedChoice = problemUiState.selectedChoice,
                        onSelectChoice = onSelectChoice,
                        isSubmitted = isSubmitted,
                        submittedAnswer = submittedAnswer,
                        onSubmit = onSubmitAnswer
                    )

                    // Solution Steps & Next Action after submission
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
                                        text = if (isCorrect) "Correct" else "Incorrect",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!isCorrect) {
                                        Text(
                                            text = "Answer: ${activeProblem.correctAnswer}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        val misconception = problemUiState.misconceptionExplanation
                                            ?: activeProblem.masteryMeta?.explanationFor(submittedAnswer.orEmpty())
                                        if (!misconception.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = misconception,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.testTag("misconception_explanation")
                                            )
                                        }
                                        problemUiState.suggestedPrerequisiteCode?.let { code ->
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Suggested step back: $code",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("daily_suggested_prerequisite")
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeProblem.isScenarioExtraction) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "EXTRACTED MODEL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                        .border(1.dp, axiomColors.hairline, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .semantics(mergeDescendants = true) {}
                                        .testTag("submitted_extracted_formula")
                                ) {
                                    Text(
                                        text = activeProblem.formulaDisplay,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "DERIVATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            activeProblem.solutionSteps.forEachIndexed { idx, step ->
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
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val hasMoreDaily = bonusProblem == null && problemUiState.dailyProblems.any { !it.isSubmitted }
                            if (hasMoreDaily || bonusProblem != null) {
                                Button(
                                    onClick = onNextProblem,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("next_problem_button")
                                ) {
                                    Text(if (bonusProblem != null) "Next Bonus Problem" else "Next Daily Problem")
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
            }

            // Daily Completion Summary Card
            if (problemUiState.dailyCompleted && bonusProblem == null) {
                Spacer(modifier = Modifier.height(16.dp))
                val correctCount = problemUiState.dailyProblems.count { it.isCorrect }
                EditorialCard {
                    Text(
                        text = if (problemUiState.streakJustIncremented) {
                            "DAILY SET COMPLETE · STREAK EXTENDED"
                        } else {
                            "DAILY SET COMPLETE"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = axiomColors.mastery
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You solved $correctCount of ${problemUiState.dailyProblems.size} correctly today.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your streak is ${problemUiState.currentStreak} day(s) (best: ${problemUiState.bestStreak}). Keep advancing your tier with bonus practice or return tomorrow for a fresh set.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenPracticeMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_practice_mode_button")
                    ) {
                        Text("Continue in Practice Mode")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = onStartBonus,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("practice_bonus_button")
                        ) {
                            Text("Bonus Problem")
                        }
                        OutlinedButton(
                            onClick = { onOpenLesson(null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Review Lesson")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LearnLessonChips(
    links: List<RequiredLessonLink>,
    masteryProgress: Map<String, com.example.domain.mastery.StandardMasteryProgress>,
    howToOpenedCodes: Set<String>,
    onOpenLessonLink: (RequiredLessonLink) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("learn_lesson_chips")
    ) {
        links.forEach { link ->
            val read = DailyLessonSupport.isLessonRead(link, masteryProgress, howToOpenedCodes)
            Column {
                androidx.compose.material3.AssistChip(
                    onClick = { onOpenLessonLink(link) },
                    label = { Text(link.chipLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("learn_link_${link.navigationKey}")
                )
                if (!read) {
                    Text(
                        text = "Recommended: review",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 4.dp, top = 2.dp)
                            .testTag("recommended_review_${link.navigationKey}")
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyBriefCard(
    brief: DailyBrief,
    expanded: Boolean,
    masteryProgress: Map<String, com.example.domain.mastery.StandardMasteryProgress>,
    howToOpenedCodes: Set<String>,
    onToggle: () -> Unit,
    onOpenLessonLink: (RequiredLessonLink) -> Unit
) {
    val axiomColors = LocalAxiomColors.current
    EditorialCard(modifier = Modifier.testTag("daily_brief_card")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .testTag("daily_brief_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Brief",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "A quick recap of today's skills. Recommended, not required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse daily brief" else "Expand daily brief"
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                brief.sections.forEach { section ->
                    val key = section.link.navigationKey
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                            .testTag("daily_brief_section_${key}")
                    ) {
                        Text(
                            text = "${section.link.title} (${section.link.codeLabel})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(section.refresher, style = MaterialTheme.typography.bodyMedium)
                        if (section.keyRule.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = section.keyRule,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            )
                        }
                        if (section.workedExample.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Example: ${section.workedExample}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (section.watchOut.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(section.watchOut, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(
                            onClick = { onOpenLessonLink(section.link) },
                            modifier = Modifier.testTag("daily_brief_full_lesson_${key}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Full lesson")
                        }
                        if (!DailyLessonSupport.isLessonRead(section.link, masteryProgress, howToOpenedCodes)) {
                            Text(
                                text = "Recommended: review",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
