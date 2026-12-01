package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LessonCompletionStatus
import com.example.data.local.LessonModuleStatus
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.FoundationalLesson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import com.example.domain.model.StandardChecklistTracker
import com.example.ui.components.EditorialCard
import com.example.ui.components.PilotStandardsSection
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.LessonPlanner
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.ui.components.PilotTierAdvanceCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumScreen(
    uiState: AxiomUiState,
    onSelectTier: (MathTier) -> Unit,
    onOpenTierLesson: (MathTier) -> Unit,
    onSelectHighSchoolTrack: (HighSchoolTrack) -> Unit = {},
    onOpenFoundation: (String) -> Unit = {},
    onOpenPilotStandard: (String) -> Unit = {},
    onOpenSubSkill: (String) -> Unit = {},
    onOpenStandard: (String) -> Unit = {},
    /** Sub-skill ids (or standard codes) behind today's unfinished problems whose lesson is unread. */
    todayNeeds: List<String> = emptyList(),
    /** Recent understanding-item results per standard. */
    ruleResults: Map<String, LessonPlanner.RuleResults> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    // "Not now" skips, oldest first; they go to the back of the line (kept for this app session).
    val notNow = rememberSaveable(saver = androidx.compose.runtime.saveable.listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<String>, String>(
        save = { it.toList() }, restore = { androidx.compose.runtime.mutableStateListOf<String>().apply { addAll(it) } }
    )) { androidx.compose.runtime.mutableStateListOf<String>() }
    val track = uiState.highSchoolTrack
    var expandedChecklistTiers by remember { mutableStateOf(setOf(uiState.currentTier.level)) }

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
                text = "Lessons",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("lessons_header")
            )
            Text(
                text = "Start with Up Next. Everything else is one tap away.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            val planGrade = when (uiState.currentTier.level) { 1 -> 6; 2 -> 7; else -> -1 }
            val gradeStandards = remember(uiState.allPilotStandards, planGrade) {
                uiState.allPilotStandards.filter { it.grade == planGrade }
            }
            val plan = remember(gradeStandards, uiState.masteryProgressByCode, uiState.todayEpochDay, todayNeeds, ruleResults, notNow.toList()) {
                LessonPlanner.plan(gradeStandards, uiState.masteryProgressByCode, uiState.todayEpochDay, todayNeeds, ruleResults, notNow.toList())
            }
            val hasPlan = gradeStandards.isNotEmpty()
            var tab by rememberSaveable { mutableStateOf(if (hasPlan) LessonsTab.THIS_UNIT else LessonsTab.ALL_UNITS) }
            if (hasPlan) {
                LessonsHomeTop(
                    plan = plan,
                    onOpenSubSkill = onOpenSubSkill,
                    onNotNow = { id -> notNow.remove(id); notNow.add(id) }
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
            LessonsTabRow(selected = tab, onSelect = { tab = it })
            Spacer(modifier = Modifier.height(12.dp))
            when (tab) {
                LessonsTab.THIS_UNIT -> ThisUnitTab(
                    rows = remember(gradeStandards, plan.currentUnit, uiState.masteryProgressByCode) {
                        LessonPlanner.unitSkills(gradeStandards, plan.currentUnit, uiState.masteryProgressByCode)
                    },
                    stepsDone = { s, k -> LessonPlanner.stepsDone(s, k, uiState.masteryProgressByCode) },
                    onOpenSubSkill = onOpenSubSkill
                )
                LessonsTab.REVIEW -> ReviewTab(review = plan.review, onOpenSubSkill = onOpenSubSkill)
                LessonsTab.ALL_UNITS -> Unit
            }
            if (tab == LessonsTab.ALL_UNITS) {
            Text(
                text = "YOUR GRADE LEVELS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            MathStage.entries.forEach { stage ->
                Text(
                    text = stage.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                if (stage == MathStage.HIGH_SCHOOL) {
                    HighSchoolTrackToggleRow(
                        selectedTrack = track,
                        onSelectTrack = onSelectHighSchoolTrack
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val tiersInStage = MathTier.entries.filter { it.stage == stage }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    tiersInStage.forEach { tier ->
                        val progress = uiState.tierProgressMap[tier.level]
                        val fallbackLesson = LessonCatalog.lessonForTier(tier, track)
                        val lesson = uiState.cachedLessonsById[fallbackLesson.id] ?: fallbackLesson
                        val moduleProgress = uiState.lessonProgressMap[lesson.id]
                        val lessonEntity = uiState.lessonsById[lesson.id]
                        val isActive = uiState.currentTier == tier
                        val isTierLocked = tier.level > 1 && !uiState.grade6Complete
                        val isMastered = progress?.mastered == true
                        val solvedCount = progress?.solvedCount ?: 0
                        val moduleStandardProgress = uiState.standardProgressByModule[lesson.id].orEmpty()
                        val completedStandardCodes = moduleStandardProgress
                            .filterValues { it.isCompleted }
                            .keys
                        val coverage = remember(tier, track, uiState.recentAttempts, progress, moduleStandardProgress) {
                            StandardChecklistTracker.computeTierCoverage(
                                tier = tier,
                                track = track,
                                attempts = uiState.recentAttempts,
                                tierProgress = progress,
                                completedStandardCodes = completedStandardCodes,
                                standardProgressMap = moduleStandardProgress,
                                requireThreeStepMastery = true
                            )
                        }
                        val isChecklistExpanded = tier.level in expandedChecklistTiers

                        EditorialCard(
                            modifier = Modifier
                                .border(
                                    width = if (isActive) 1.5.dp else 0.dp,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .testTag("curriculum_tier_${tier.level}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "TIER ${tier.level} · ${tier.displayGradeBand(track).uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isMastered) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Mastered",
                                            tint = axiomColors.mastery,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = tier.displaySymbol(track),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .semantics(mergeDescendants = true) {}
                                        .testTag("standard_badge_tier_${tier.level}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = tier.displayStandardBadge(track),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (coverage.coveredCount == coverage.totalCount && coverage.totalCount > 0) {
                                                axiomColors.masteryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        )
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .semantics(mergeDescendants = true) {}
                                        .testTag("topic_coverage_tier_${tier.level}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${coverage.coveredCount}/${coverage.totalCount} Topics Covered",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (coverage.coveredCount == coverage.totalCount && coverage.totalCount > 0) {
                                            axiomColors.onMasteryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                if (lessonEntity != null || moduleProgress != null) {
                                    val isCompleted = lessonEntity?.isCompleted == true ||
                                        moduleProgress?.parsedStatus() == LessonModuleStatus.COMPLETED
                                    val isInProgress = !isCompleted && (
                                        lessonEntity?.parsedCompletionStatus() == LessonCompletionStatus.IN_PROGRESS ||
                                            moduleProgress?.parsedStatus() == LessonModuleStatus.IN_PROGRESS
                                        )
                                    val isOffline = lessonEntity?.isOfflineCached ?: moduleProgress?.isOfflineAvailable ?: true
                                    val pct = lessonEntity?.progressPercent ?: if (isCompleted) 100 else 0
                                    val modLabel = when {
                                        isCompleted && isOffline -> "Module Done · Offline"
                                        isCompleted -> "Module Done"
                                        isInProgress && isOffline -> "${pct}% · In Progress · Offline"
                                        isInProgress -> "${pct}% · In Progress"
                                        isOffline -> "Offline Ready"
                                        else -> "Not Cached"
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isCompleted) {
                                                    axiomColors.masteryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                }
                                            )
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                            .testTag("module_status_tier_${tier.level}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = modLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCompleted) {
                                                axiomColors.onMasteryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = tier.displayTitle(track),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tier.displaySubtitle(track),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Expandable Topic Coverage Checklist
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable {
                                        expandedChecklistTiers = if (isChecklistExpanded) {
                                            expandedChecklistTiers - tier.level
                                        } else {
                                            expandedChecklistTiers + tier.level
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("checklist_toggle_tier_${tier.level}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Standards Coverage Checklist (${coverage.coveredCount}/${coverage.totalCount})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = if (isChecklistExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isChecklistExpanded) "Collapse checklist" else "Expand checklist",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            AnimatedVisibility(visible = isChecklistExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                        .border(1.dp, axiomColors.hairline, RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                        .testTag("checklist_content_tier_${tier.level}"),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    coverage.topics.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenStandard(item.topic.code) }
                                                .testTag("standard_row_${item.topic.code}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (item.isCovered) {
                                                    Icons.Rounded.CheckCircle
                                                } else {
                                                    Icons.Rounded.RadioButtonUnchecked
                                                },
                                                contentDescription = if (item.isCovered) "Covered" else "Pending",
                                                tint = if (item.isCovered) axiomColors.mastery else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = item.topic.code,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = item.topic.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!item.isCovered && item.masteryCount > 0) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                        .semantics(mergeDescendants = true) {}
                                                        .testTag("checklist_mastery_${item.topic.code}")
                                                ) {
                                                    Text(
                                                        text = "${item.masteryCount}/3",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (!isTierLocked) {
                                            expandedChecklistTiers = expandedChecklistTiers + tier.level
                                            onOpenTierLesson(tier)
                                        }
                                    },
                                    enabled = !isTierLocked,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("lesson_tier_${tier.level}")
                                ) {
                                    Text("View skills")
                                }
                                Button(
                                    onClick = { if (!isTierLocked) onSelectTier(tier) },
                                    enabled = !isActive && !isTierLocked,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("activate_tier_${tier.level}")
                                ) {
                                    Text(
                                        if (isTierLocked) "Locked"
                                        else if (isActive) "Active ($solvedCount)"
                                        else "Set Tier"
                                    )
                                }
                            }

                            if (isTierLocked) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Master Grade 6 to unlock",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("curriculum_grade6_lock_${tier.level}")
                                )
                            }

                            val catalogForTier = uiState.allPilotStandards.filter { it.grade == if (tier.level == 1) 6 else if (tier.level == 2) 7 else -1 }
                            val recommendedLater = remember(catalogForTier, uiState.masteryProgressByCode) {
                                MasterySequence.recommendedLater(catalogForTier, uiState.masteryProgressByCode)
                            }
                            if (catalogForTier.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                catalogForTier
                                    .sortedBy { it.teachingOrder }
                                    .groupBy { it.unit to it.unitTitle.ifBlank { it.clusterTitle.ifBlank { it.clusterCode } } }
                                    .forEach { (unitKey, standards) ->
                                    val unitHeading = if (unitKey.first in 1..8) "Unit ${unitKey.first} · ${unitKey.second}" else unitKey.second
                                    PilotStandardsSection(
                                        title = unitHeading,
                                        standards = standards,
                                        progressByCode = uiState.masteryProgressByCode,
                                        onOpenStandard = if (isTierLocked) { _ -> } else onOpenPilotStandard,
                                        onOpenSubSkill = if (isTierLocked) { _ -> } else onOpenSubSkill,
                                        recommendedLaterCodes = if (isTierLocked) emptySet() else recommendedLater,
                                        collapsible = true
                                    )
                                }
                                if (isActive) {
                                    uiState.pilotTierAdvance?.let { status ->
                                        Spacer(modifier = Modifier.height(10.dp))
                                        PilotTierAdvanceCard(status = status)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun HighSchoolTrackToggleRow(
    selectedTrack: HighSchoolTrack,
    onSelectTrack: (HighSchoolTrack) -> Unit
) {
    val axiomColors = LocalAxiomColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, axiomColors.hairline, RoundedCornerShape(14.dp))
            .padding(10.dp)
            .testTag("hs_track_selector")
    ) {
        Text(
            text = "GRADES 9–11 CURRICULUM TRACK",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tracks = listOf(
                HighSchoolTrack.CCSSM_TRADITIONAL to "track_toggle_ccssm",
                HighSchoolTrack.IB_MATHEMATICS to "track_toggle_ib"
            )
            tracks.forEach { (itemTrack, tag) ->
                val selected = selectedTrack == itemTrack
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectTrack(itemTrack) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag(tag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemTrack.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundationsSection(
    foundations: List<FoundationalLesson>,
    reviewedCount: Int,
    onOpenFoundation: (String) -> Unit
) {
    val axiomColors = LocalAxiomColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("foundations_section")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FOUNDATIONAL PRINCIPLES & THEORIES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$reviewedCount/${foundations.size} Reviewed",
                style = MaterialTheme.typography.labelSmall,
                color = if (reviewedCount == foundations.size && foundations.isNotEmpty()) {
                    axiomColors.mastery
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.testTag("foundations_reviewed_summary")
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Start here: axioms, equivalence, covariation, geometry, and deductive proof aligned with NCTM & AMTE SPTM standards.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            foundations.forEach { item ->
                EditorialCard(
                    modifier = Modifier.testTag("foundation_card_${item.id}")
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PILLAR ${item.orderIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.standardTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (item.isReviewed) axiomColors.masteryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("foundation_status_${item.id}")
                        ) {
                            Text(
                                text = if (item.isReviewed) "Reviewed · Offline" else "Essential Theory",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isReviewed) axiomColors.onMasteryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item.coreFormulaBanner,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onOpenFoundation(item.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_foundation_${item.id}")
                    ) {
                        Text(if (item.isReviewed) "Review Theory & Pedagogy" else "Open Theory Lesson")
                    }
                }
            }
        }
    }
}
