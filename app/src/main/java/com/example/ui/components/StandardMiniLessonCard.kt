package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.model.StandardMiniLesson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors

@Composable
fun StandardMiniLessonCard(
    standardCode: String,
    title: String,
    miniLesson: StandardMiniLesson?,
    isExpanded: Boolean,
    masteryCount: Int,
    isCompleted: Boolean,
    isCoveredViaPractice: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val clampedMastery = if (isCompleted) 3 else masteryCount.coerceIn(0, 3)
    val isDone = isCompleted || isCoveredViaPractice

    val cardBorderColor = when {
        isDone -> axiomColors.mastery.copy(alpha = 0.55f)
        isExpanded -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> axiomColors.hairline
    }
    val headerBg = when {
        isDone -> axiomColors.masteryContainer.copy(alpha = 0.35f)
        isExpanded -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(headerBg)
            .border(1.dp, cardBorderColor, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(enabled = miniLesson != null, onClick = onToggleExpand)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("standard_card_$standardCode"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (isDone) "Standard completed" else "Standard pending",
                tint = if (isDone) axiomColors.mastery else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = standardCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isCompleted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(axiomColors.masteryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("standard_status_$standardCode")
                        ) {
                            Text(
                                text = "Checked · 3/3",
                                style = MaterialTheme.typography.labelSmall,
                                color = axiomColors.onMasteryContainer
                            )
                        }
                    } else if (clampedMastery > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("standard_status_$standardCode")
                        ) {
                            Text(
                                text = "$clampedMastery/3",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    } else if (isCoveredViaPractice) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(axiomColors.masteryContainer.copy(alpha = 0.7f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("standard_status_$standardCode")
                        ) {
                            Text(
                                text = "Tier Mastered",
                                style = MaterialTheme.typography.labelSmall,
                                color = axiomColors.onMasteryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (miniLesson != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse standard lesson" else "Expand standard lesson",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (miniLesson != null) {
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp)
                        .testTag("standard_content_$standardCode"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Concept Summary
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CONCEPT SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = miniLesson.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Key Formula Chip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = miniLesson.keyFormula,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    // How to Complete It Successfully
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "HOW TO COMPLETE IT SUCCESSFULLY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = miniLesson.miniExample.problem,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        miniLesson.miniExample.steps.forEachIndexed { idx, step ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(axiomColors.masteryContainer.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = miniLesson.miniExample.conclusion,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = axiomColors.onMasteryContainer
                            )
                        }
                    }

                    // Real-World Application
                    if (miniLesson.realWorldApplication.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(axiomColors.streakContainer.copy(alpha = 0.4f))
                                .border(
                                    1.dp,
                                    axiomColors.streak.copy(alpha = 0.25f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(10.dp)
                                .testTag("standard_real_world_$standardCode"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = axiomColors.streak,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "REAL-WORLD APPLICATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = axiomColors.onStreakContainer
                                )
                            }
                            Text(
                                text = miniLesson.realWorldApplication,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Read-Only 3-Step Checklist Mastery Status
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CHECKLIST MASTERY · $clampedMastery/3",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDone) axiomColors.mastery else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("standard_mastery_label_$standardCode")
                            )
                            Text(
                                text = if (isDone) "Complete" else "Earned in Daily & Practice",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDone) axiomColors.mastery else MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (stepIdx in 0 until 3) {
                                val filled = stepIdx < clampedMastery || isCoveredViaPractice
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            if (filled) axiomColors.mastery else axiomColors.hairline
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
