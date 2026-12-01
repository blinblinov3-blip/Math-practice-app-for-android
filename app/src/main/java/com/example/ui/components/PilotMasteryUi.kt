package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.PilotTierAdvanceStatus
import com.example.domain.mastery.StandardMasteryProgress
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors

@Composable
fun MasteryStageBadge(
    stage: MasteryStage,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val (bg, fg) = when (stage) {
        MasteryStage.NOT_STARTED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        MasteryStage.LEARNED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        MasteryStage.PRACTICED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        MasteryStage.MASTERED -> axiomColors.masteryContainer to axiomColors.onMasteryContainer
        MasteryStage.RETAINED -> axiomColors.masteryContainer to axiomColors.mastery
    }
    Text(
        text = stage.badgeLabel,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("mastery_stage_badge_${stage.name}")
    )
}

@Composable
fun DueReviewCountChip(count: Int, modifier: Modifier = Modifier) {
    if (count <= 0) return
    val axiomColors = LocalAxiomColors.current
    Text(
        text = if (count == 1) "1 due for review" else "$count due for review",
        style = MaterialTheme.typography.labelMedium,
        color = axiomColors.onMasteryContainer,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(axiomColors.masteryContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("due_review_count")
    )
}

@Composable
fun PilotTierAdvanceCard(
    status: PilotTierAdvanceStatus,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val retainedPercent = (status.retainedFraction * 100).toInt()
    EditorialCard(modifier = modifier.testTag("pilot_tier_advance_card")) {
        Text(
            text = "RP PILOT TIER-ADVANCE CHECK",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (status.eligible) {
                "Ready: every required RP standard is Mastered and $retainedPercent% are Retained."
            } else {
                "Not yet eligible. All required RP standards must be Mastered and at least 80% Retained " +
                    "(${status.retainedCount}/${status.requiredCodes.size} retained; mastered=${status.allMastered}). " +
                    "A placement test can wait as a follow-up."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (status.eligible) axiomColors.onMasteryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PilotStandardsSection(
    title: String,
    standards: List<MasteryStandard>,
    progressByCode: Map<String, StandardMasteryProgress>,
    onOpenStandard: (String) -> Unit,
    onOpenSubSkill: (String) -> Unit = {},
    recommendedLaterCodes: Set<String> = emptySet(),
    /** When true the section starts collapsed to its title row (the All Units map). */
    collapsible: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (standards.isEmpty()) return
    var expanded by androidx.compose.runtime.saveable.rememberSaveable(title) { androidx.compose.runtime.mutableStateOf(!collapsible) }
    Column(modifier = modifier.testTag("pilot_standards_section"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val stageCounts = standards.count { (progressByCode[it.code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.MASTERED) }
        Text(
            text = if (collapsible) "${if (expanded) "▾" else "▸"} $title  ·  $stageCounts/${standards.size} mastered" else title,
            style = MaterialTheme.typography.titleSmall,
            color = if (collapsible) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = if (collapsible) {
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { expanded = !expanded }
                    .padding(vertical = 6.dp).testTag("unit_toggle_${standards.first().unit}")
            } else Modifier
        )
        if (expanded) standards.forEach { standard ->
            val stage = progressByCode[standard.code]?.stage ?: MasteryStage.NOT_STARTED
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, LocalAxiomColors.current.hairline, RoundedCornerShape(12.dp))
                    .clickable { onOpenStandard(standard.code) }
                    .padding(12.dp)
                    .testTag("pilot_standard_row_${standard.code}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = standard.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = standard.officialWording,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (standard.code in recommendedLaterCodes) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Recommended later",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("recommended_later_${standard.code}")
                        )
                    }
                }
                MasteryStageBadge(stage)
            }
            standard.subSkills.forEach { skill ->
                val opened = progressByCode[standard.code]?.subSkillProgress?.get(skill.id)?.lessonOpened == true
                val waitingOn = MasterySequence.buildsOn(skill, progressByCode)
                val label = if (opened) "  ✓ ${skill.title}" else "  • ${skill.title}"
                Text(
                    text = if (waitingOn.isEmpty()) label else "$label · builds on ${waitingOn.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (waitingOn.isEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenSubSkill(skill.id) }
                        .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("pilot_subskill_row_${skill.id}")
                )
            }
        }
    }
}

@Composable
fun PilotStandardLessonDialog(
    standard: MasteryStandard,
    progress: StandardMasteryProgress?,
    sourceAttribution: String,
    onDismiss: () -> Unit,
    onOpened: (String) -> Unit,
    onTryGuided: (() -> Unit)? = null
) {
    LaunchedEffect(standard.code) { onOpened(standard.code) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("pilot_lesson_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = standard.code,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.weight(1f)
                    )
                    MasteryStageBadge(progress?.stage ?: MasteryStage.NOT_STARTED)
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_pilot_lesson")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close lesson")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = standard.clusterTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Official wording: ${standard.officialStatement}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (progress?.suggestedPrerequisiteCode != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Suggested step back: ${progress.suggestedPrerequisiteCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("suggested_prerequisite")
                    )
                }
                standard.subSkills.forEach { skill ->
                    var expanded by remember(skill.id) { mutableStateOf(false) }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .clickable { expanded = !expanded }
                            .padding(12.dp)
                            .testTag("pilot_subskill_${skill.id}")
                    ) {
                        Text(skill.title, style = MaterialTheme.typography.titleSmall)
                        if (!skill.officialWording.isNullOrBlank()) {
                            Text(
                                text = skill.officialWording,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Explanation", style = MaterialTheme.typography.labelSmall)
                            Text(skill.lesson.explanation, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Worked example", style = MaterialTheme.typography.labelSmall)
                            Text(skill.lesson.workedExample.problem, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Real-world application", style = MaterialTheme.typography.labelSmall)
                            Text(skill.lesson.realWorldApplication, style = MaterialTheme.typography.bodySmall)
                        } else {
                            Text(
                                "Tap to read the how-to for this sub-skill",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (onTryGuided != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onTryGuided,
                        modifier = Modifier.fillMaxWidth().testTag("try_guided_example_button")
                    ) {
                        Text("Try a guided example")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = sourceAttribution,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun MasteryCurriculum.sourceAttribution(): String =
    "Official standard wording from $sourceTitle ($sourceUrl, retrieved $sourceRetrieved). Lesson explanations are original."
