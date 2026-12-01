package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.StandardCheckDifficulty
import com.example.ui.components.AdaptiveMasteryBar
import com.example.ui.components.EditorialCard
import com.example.ui.components.MasteryStageBadge
import com.example.ui.components.PilotStandardsSection
import com.example.ui.components.PilotTierAdvanceCard
import com.example.ui.components.ProblemAnswerSection
import com.example.ui.components.ProblemComplexityBadges
import com.example.ui.components.StreakBadgePill
import com.example.ui.components.TierBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState
import com.example.ui.viewmodel.PracticeModeType

@Composable
fun PracticeScreen(
    uiState: AxiomUiState,
    onSelectPracticeTier: (MathTier) -> Unit,
    onSelectModeType: (PracticeModeType) -> Unit,
    onSelectStandard: (String) -> Unit,
    onSubmitStandardOption: (standardCode: String, optionIndex: Int) -> Unit,
    onAdvanceStandardPractice: () -> Unit,
    onStartStandardReplay: (String) -> Unit,
    onUpdateProgressionDraft: (String) -> Unit,
    onSelectProgressionChoice: (String?) -> Unit,
    onToggleProgressionHint: () -> Unit,
    onSubmitProgressionAnswer: (String) -> Unit,
    onNextProgressionProblem: () -> Unit,
    onGoToDailyProblems: () -> Unit,
    onOpenLesson: (MathTier?) -> Unit,
    onDismissPromotion: () -> Unit,
    onOpenPilotStandard: (String) -> Unit = {},
    onSelectPilotStandard: (String) -> Unit = {},
    onPilotDraftChange: (String) -> Unit = {},
    onSelectPilotChoice: (String?) -> Unit = {},
    onSubmitPilotPractice: (String) -> Unit = {},
    onAdvancePilotPractice: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val track = uiState.highSchoolTrack
    val maxUnlockedLevel = maxOf(
        uiState.currentTier.level,
        uiState.highestTierReached.level,
        uiState.practiceTier.level
    )
    val unlockedTiers = remember(uiState.tierProgressMap, maxUnlockedLevel) {
        MathTier.entries.filter { tier ->
            tier.level <= maxUnlockedLevel || uiState.tierProgressMap[tier.level]?.unlocked == true
        }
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
                        text = "Master standards (3/3) & climb tiers",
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

            // Mode Segmented Toggle: By Standard vs Tier Progression
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PracticeModeType.entries.forEach { mode ->
                    val selected = uiState.practiceModeType == mode
                    val tag = if (mode == PracticeModeType.BY_STANDARD) {
                        "practice_mode_by_standard"
                    } else {
                        "practice_mode_tier_progression"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            )
                            .clickable { onSelectModeType(mode) }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Unlocked Tier Selector Pills
            Text(
                text = "PRACTICE TIER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(unlockedTiers, key = { it.level }) { tier ->
                    val selected = tier == uiState.practiceTier
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectPracticeTier(tier) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("practice_tier_pill_${tier.level}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "T${tier.level} · ${tier.displaySymbol(track)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (uiState.practiceModeType) {
                PracticeModeType.BY_STANDARD -> {
                    ByStandardPracticeSection(
                        uiState = uiState,
                        onSelectStandard = onSelectStandard,
                        onSubmitStandardOption = onSubmitStandardOption,
                        onAdvanceStandardPractice = onAdvanceStandardPractice,
                        onStartStandardReplay = onStartStandardReplay,
                        onOpenLesson = onOpenLesson,
                        onOpenPilotStandard = onOpenPilotStandard,
                        onSelectPilotStandard = onSelectPilotStandard,
                        onPilotDraftChange = onPilotDraftChange,
                        onSelectPilotChoice = onSelectPilotChoice,
                        onSubmitPilotPractice = onSubmitPilotPractice,
                        onAdvancePilotPractice = onAdvancePilotPractice
                    )
                }

                PracticeModeType.TIER_PROGRESSION -> {
                    TierProgressionPracticeSection(
                        uiState = uiState,
                        onUpdateDraft = onUpdateProgressionDraft,
                        onSelectChoice = onSelectProgressionChoice,
                        onToggleHint = onToggleProgressionHint,
                        onSubmitAnswer = onSubmitProgressionAnswer,
                        onNextProblem = onNextProgressionProblem
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ByStandardPracticeSection(
    uiState: AxiomUiState,
    onSelectStandard: (String) -> Unit,
    onSubmitStandardOption: (standardCode: String, optionIndex: Int) -> Unit,
    onAdvanceStandardPractice: () -> Unit,
    onStartStandardReplay: (String) -> Unit,
    onOpenLesson: (MathTier?) -> Unit,
    onOpenPilotStandard: (String) -> Unit = {},
    onSelectPilotStandard: (String) -> Unit = {},
    onPilotDraftChange: (String) -> Unit = {},
    onSelectPilotChoice: (String?) -> Unit = {},
    onSubmitPilotPractice: (String) -> Unit = {},
    onAdvancePilotPractice: () -> Unit = {}
) {
    val axiomColors = LocalAxiomColors.current
    val lesson = uiState.practiceLesson
    val moduleStdProgress = uiState.standardProgressByModule[lesson.id].orEmpty()
    val topics = lesson.standardTopics
    val selectedCode = uiState.selectedPracticeStandardCode
        ?.takeIf { code -> topics.any { it.code == code } }
        ?: topics.firstOrNull()?.code
    val selectedTopic = topics.firstOrNull { it.code == selectedCode }
    val selectedMiniLesson = lesson.standardLessons.firstOrNull { it.standardCode == selectedCode }

    // Standard Selector Chips
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(topics, key = { it.code }) { topic ->
            val prog = moduleStdProgress[topic.code]
            val done = prog?.isCompleted == true
            val count = if (done) 3 else (prog?.masteryCount ?: 0).coerceIn(0, 3)
            val isSelected = topic.code == selectedCode
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            done -> axiomColors.masteryContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            done -> axiomColors.mastery.copy(alpha = 0.45f)
                            else -> axiomColors.hairline
                        },
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectStandard(topic.code) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("practice_standard_chip_${topic.code}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = topic.code,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        done -> axiomColors.onMasteryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = if (done) "3/3 ✓" else "$count/3",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        done -> axiomColors.mastery
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val grade = when (uiState.practiceTier.level) {
        1 -> 6
        2 -> 7
        else -> -1
    }
    val pilotStandards = uiState.allPilotStandards.filter { it.grade == grade }
    if (pilotStandards.isNotEmpty()) {
        PilotStandardsSection(
            title = "RP mastery pilot · stages",
            standards = pilotStandards,
            progressByCode = uiState.masteryProgressByCode,
            onOpenStandard = { code ->
                onSelectPilotStandard(code)
                onOpenPilotStandard(code)
            }
        )
        uiState.pilotTierAdvance?.takeIf { it.tierLevel == uiState.practiceTier.level }?.let { status ->
            Spacer(modifier = Modifier.height(10.dp))
            PilotTierAdvanceCard(status = status)
        }
        val selectedPilot = uiState.activePilotStandardCode?.let { code ->
            pilotStandards.firstOrNull { it.code == code }
        }
        val pilotProblem = uiState.pilotPracticeProblem
        if (selectedPilot != null && pilotProblem != null) {
            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard(modifier = Modifier.testTag("pilot_practice_card")) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedPilot.code,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    MasteryStageBadge(uiState.masteryProgressByCode[selectedPilot.code]?.stage ?: com.example.domain.mastery.MasteryStage.NOT_STARTED)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(pilotProblem.prompt, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))
                ProblemAnswerSection(
                    problem = pilotProblem,
                    draftInput = uiState.pilotPracticeDraft,
                    onDraftChange = onPilotDraftChange,
                    selectedChoice = uiState.pilotPracticeChoice,
                    onSelectChoice = { onSelectPilotChoice(it) },
                    isSubmitted = uiState.pilotPracticeSubmitted,
                    submittedAnswer = if (uiState.pilotPracticeSubmitted) {
                        uiState.pilotPracticeChoice ?: uiState.pilotPracticeDraft
                    } else null,
                    onSubmit = onSubmitPilotPractice
                )
                if (uiState.pilotPracticeSubmitted) {
                    uiState.pilotPracticeExplanation?.let { expl ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(expl, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("pilot_practice_explanation"))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onAdvancePilotPractice,
                        modifier = Modifier.testTag("pilot_practice_next")
                    ) { Text("Next variant") }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (selectedCode != null && selectedTopic != null && selectedMiniLesson != null) {
        val persisted = moduleStdProgress[selectedCode]
        val isCompleted = persisted?.isCompleted == true
        val persistedMastery = if (isCompleted) 3 else (persisted?.masteryCount ?: 0).coerceIn(0, 3)
        val persistedOffset = persisted?.variantOffset ?: 0
        val activeReview = uiState.standardPracticeReview?.takeIf { it.standardCode == selectedCode }
        val isReplay = uiState.isPracticeReplayActive
        val showMasteredSummary = isCompleted && !isReplay && activeReview == null

        val currentStepMastery = when {
            activeReview != null -> activeReview.resultingMastery
            isReplay -> uiState.practiceReplayStep.coerceIn(0, 3)
            else -> persistedMastery
        }
        val activeDifficulty = when {
            activeReview != null -> activeReview.check.difficulty
            isReplay -> StandardCheckDifficulty.forMasteryCount(uiState.practiceReplayStep)
            else -> StandardCheckDifficulty.forMasteryCount(persistedMastery)
        }
        var showFormulaHelper by remember(selectedCode) { mutableStateOf(false) }

        EditorialCard(modifier = Modifier.testTag("practice_standard_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = selectedTopic.code,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(
                    onClick = { onOpenLesson(uiState.practiceTier) },
                    modifier = Modifier.testTag("practice_open_standard_lesson")
                ) {
                    Text("Review Lesson")
                }
            }

            Text(
                text = selectedTopic.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Expandable quick formula & real-world reminder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .clickable { showFormulaHelper = !showFormulaHelper }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Key Formula & Real-World Context",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (showFormulaHelper) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showFormulaHelper) "Hide formula reminder" else "Show formula reminder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = showFormulaHelper) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = selectedMiniLesson.keyFormula,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (selectedMiniLesson.realWorldApplication.isNotBlank()) {
                        Text(
                            text = selectedMiniLesson.realWorldApplication,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MASTERY CHALLENGE · ${currentStepMastery.coerceIn(0, 3)}/3",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("practice_std_mastery_label")
                )
                if (!showMasteredSummary) {
                    val (diffBg, diffFg) = when (activeDifficulty) {
                        StandardCheckDifficulty.REGULAR ->
                            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        StandardCheckDifficulty.INCREASED ->
                            axiomColors.streakContainer to axiomColors.onStreakContainer
                        StandardCheckDifficulty.MAXIMUM ->
                            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(diffBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .semantics(mergeDescendants = true) {}
                            .testTag("practice_std_difficulty_badge")
                    ) {
                        Text(
                            text = "${activeDifficulty.label} Difficulty",
                            style = MaterialTheme.typography.labelSmall,
                            color = diffFg
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-Step Segmented Mastery Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (stepIdx in 0 until 3) {
                    val filled = stepIdx < currentStepMastery
                    val active = !showMasteredSummary && stepIdx == currentStepMastery.coerceIn(0, 2)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                when {
                                    filled -> axiomColors.mastery
                                    active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    else -> axiomColors.hairline
                                }
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (showMasteredSummary) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(axiomColors.masteryContainer.copy(alpha = 0.45f))
                        .padding(14.dp)
                        .testTag("practice_std_mastered_banner"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Standard mastered",
                            tint = axiomColors.mastery,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Standard complete! (3/3 Mastered)",
                            style = MaterialTheme.typography.titleSmall,
                            color = axiomColors.onMasteryContainer
                        )
                    }
                    Text(
                        text = "All three difficulty tiers (Regular, Increased, Maximum) are mastered and checked off on your checklist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { onStartStandardReplay(selectedCode) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("practice_std_replay_button")
                    ) {
                        Text("Practice Fresh Variants")
                    }
                }
            } else {
                val displayedCheck = activeReview?.check ?: if (isReplay) {
                    selectedMiniLesson.activeCheck(uiState.practiceReplayStep, uiState.practiceReplayOffset)
                } else {
                    selectedMiniLesson.activeCheck(persistedMastery, persistedOffset)
                }

                Text(
                    text = displayedCheck.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("practice_std_question")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayedCheck.options.forEachIndexed { optIdx, option ->
                        val isSelected = activeReview?.selectedOptionIndex == optIdx
                        val isCorrectOpt = optIdx == displayedCheck.correctIndex
                        val showCorrectHighlight = activeReview != null && isCorrectOpt
                        val showWrongHighlight = isSelected && !isCorrectOpt

                        val borderColor = when {
                            showCorrectHighlight -> axiomColors.mastery
                            showWrongHighlight -> MaterialTheme.colorScheme.error
                            else -> axiomColors.hairline
                        }
                        val optionBg = when {
                            showCorrectHighlight -> axiomColors.masteryContainer.copy(alpha = 0.55f)
                            showWrongHighlight -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(optionBg)
                                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                .clickable(enabled = activeReview == null) {
                                    onSubmitStandardOption(selectedCode, optIdx)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("practice_std_option_$optIdx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = activeReview != null) {
                    val review = activeReview ?: return@AnimatedVisibility
                    val masteredNow = review.wasCorrect && review.resultingMastery >= 3
                    val feedbackTitle = when {
                        masteredNow -> "Standard complete! (3/3 Mastered)"
                        review.wasCorrect -> "+1 Mastery (${review.resultingMastery}/3)"
                        review.previousMastery > 0 ->
                            "-1 Mastery · Stepping back to ${review.resultingMastery}/3"
                        else -> "Review & try a fresh variant (0/3)"
                    }
                    val feedbackBg = if (review.wasCorrect) {
                        axiomColors.masteryContainer.copy(alpha = 0.45f)
                    } else {
                        axiomColors.streakContainer.copy(alpha = 0.45f)
                    }
                    val feedbackAccent = if (review.wasCorrect) {
                        axiomColors.mastery
                    } else {
                        axiomColors.streak
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(feedbackBg)
                            .padding(12.dp)
                            .testTag("practice_std_feedback"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = feedbackTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = feedbackAccent
                        )
                        Text(
                            text = review.check.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val nextDifficulty = StandardCheckDifficulty.forMasteryCount(review.resultingMastery)
                        val nextLabel = when {
                            masteredNow -> "Done · 3/3 Mastered"
                            review.wasCorrect -> "Next Challenge (${nextDifficulty.label})"
                            else -> "Try Fresh ${nextDifficulty.label} Variant"
                        }

                        Button(
                            onClick = onAdvanceStandardPractice,
                            colors = if (review.wasCorrect) {
                                ButtonDefaults.buttonColors()
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("practice_std_next_button")
                        ) {
                            Text(text = nextLabel)
                        }
                    }
                }
            }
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

        if (!problem.isScenarioExtraction) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = problem.formulaDisplay,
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
                    Text(
                        text = problem.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = axiomColors.onStreakContainer
                    )
                    if (problem.isScenarioExtraction) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "EXTRACTED MODEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = axiomColors.onStreakContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = problem.formulaDisplay,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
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
                        Text(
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
