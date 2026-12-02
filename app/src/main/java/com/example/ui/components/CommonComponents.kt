package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.math.PreSubmitCopy
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import kotlin.math.roundToInt

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val hairline = LocalAxiomColors.current.hairline
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, hairline, MaterialTheme.shapes.medium)
            .padding(18.dp),
        content = content
    )
}

@Composable
fun StreakBadgePill(
    streakCount: Int,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(axiomColors.streakContainer)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = "Daily streak",
            tint = axiomColors.streak,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$streakCount d",
            style = MaterialTheme.typography.labelMedium,
            color = axiomColors.onStreakContainer
        )
    }
}

@Composable
fun TierBadge(
    tier: MathTier,
    modifier: Modifier = Modifier,
    track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "TIER ${tier.level} · ${tier.displayGradeBand(track).uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProblemComplexityBadges(
    problem: MathProblem,
    modifier: Modifier = Modifier
) {
    val hasScenario = problem.isScenarioExtraction
    val hasComplexity = problem.complexity != ProblemComplexity.STANDARD
    val hasCombined = problem.combinedConcepts.isNotEmpty()
    if (!hasScenario && !hasComplexity && !hasCombined) return

    val axiomColors = LocalAxiomColors.current
    val isSynthesis = problem.complexity == ProblemComplexity.SYNTHESIS
    val badgeBg = if (isSynthesis) {
        axiomColors.masteryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeFg = if (isSynthesis) {
        axiomColors.onMasteryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (hasScenario) {
            val domainLabel = problem.scenarioDomain?.takeIf { it.isNotBlank() } ?: "Real-World"
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(axiomColors.streakContainer.copy(alpha = 0.72f))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("scenario_domain_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Applied Scenario · $domainLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = axiomColors.onStreakContainer
                )
            }
        }
        if (hasComplexity) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("complexity_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSynthesis) Icons.Rounded.AutoAwesome else Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${problem.solutionSteps.size}-Step · ${problem.complexity.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg
                )
            }
        }
        if (hasCombined) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, axiomColors.hairline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("combined_concepts_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Combines: ${problem.combinedConcepts.joinToString(" + ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun computeOverallProficiency(currentTier: MathTier, consecutiveCorrect: Int): Float {
    val totalTiers = MathTier.entries.size.toFloat()
    val withinTier = (consecutiveCorrect.toFloat() / currentTier.masteryTarget.toFloat()).coerceIn(0f, 1f)
    return (((currentTier.level - 1) + withinTier) / totalTiers).coerceIn(0f, 1f)
}

@Composable
fun AdaptiveMasteryBar(
    currentTier: MathTier,
    consecutiveCorrect: Int,
    modifier: Modifier = Modifier,
    track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
) {
    val axiomColors = LocalAxiomColors.current
    val nextTier = currentTier.nextTier()
    val target = currentTier.masteryTarget
    val rawTierProgress = if (nextTier == null && consecutiveCorrect >= target) {
        1f
    } else {
        (consecutiveCorrect.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }
    val rawOverall = computeOverallProficiency(currentTier, consecutiveCorrect)

    val animatedOverall by animateFloatAsState(
        targetValue = rawOverall,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioNoBouncy
        ),
        label = "overall_proficiency"
    )
    val animatedTierProgress by animateFloatAsState(
        targetValue = rawTierProgress,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioNoBouncy
        ),
        label = "tier_progress"
    )

    val phase = when {
        consecutiveCorrect <= 1 -> "Foundations · Core Steps"
        consecutiveCorrect <= 3 -> "Fluency · Multi-Step Escalation"
        else -> "Mastery · Combined Concepts"
    }
    val proficiencyPct = (animatedOverall * 100f).roundToInt()

    EditorialCard(modifier = modifier.testTag("proficiency_spectrum_card")) {
        // Real-Time Difficulty Level & Overall Spectrum Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("proficiency_level_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LEVEL ${currentTier.level}/${MathTier.entries.size} · ${currentTier.displayStandardBadge(track).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = "$proficiencyPct% Proficiency",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("proficiency_percent_label")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${currentTier.displayGradeBand(track)} · ${currentTier.displayTitle(track)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (nextTier != null) {
                        "$phase ($consecutiveCorrect/$target) toward ${nextTier.displayTitle(track)}"
                    } else {
                        "$phase · ABET Fourier PDEs"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = currentTier.displaySymbol(track),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Full-Spectrum Proficiency Bar: CCSSM 6-8 -> Grades 9-11 -> A-Level 9231 -> ABET/NCEES
        val primaryColor = MaterialTheme.colorScheme.primary
        val masteryColor = axiomColors.mastery
        val trackColor = MaterialTheme.colorScheme.surfaceVariant
        val surfaceColor = MaterialTheme.colorScheme.surface
        val totalTiers = MathTier.entries.size.toFloat()
        val stageBoundaries = listOf(0f, 3f / totalTiers, 6f / totalTiers, 10f / totalTiers, 1f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = rawOverall,
                        range = 0f..1f
                    )
                }
                .testTag("proficiency_spectrum_bar")
        ) {
            val trackHeight = 8.dp.toPx()
            val centerY = size.height / 2f
            val topY = centerY - trackHeight / 2f
            val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

            // Background track
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, topY),
                size = Size(size.width, trackHeight),
                cornerRadius = corner
            )

            // Active gradient proficiency fill
            val fillWidth = (size.width * animatedOverall).coerceIn(trackHeight * 0.6f, size.width)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(primaryColor, masteryColor)
                ),
                topLeft = Offset(0f, topY),
                size = Size(fillWidth, trackHeight),
                cornerRadius = corner
            )

            // Stage milestone nodes along spectrum
            stageBoundaries.forEach { fraction ->
                val x = (size.width * fraction).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                val reached = animatedOverall >= fraction - 0.005f
                drawCircle(
                    color = if (reached) masteryColor else trackColor,
                    radius = 4.dp.toPx(),
                    center = Offset(x, centerY)
                )
                drawCircle(
                    color = surfaceColor,
                    radius = 1.8.dp.toPx(),
                    center = Offset(x, centerY)
                )
            }

            // Active glowing thumb indicator at current proficiency
            val thumbX = (size.width * animatedOverall).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
            drawCircle(
                color = primaryColor.copy(alpha = 0.25f),
                radius = 9.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = primaryColor,
                radius = 5.5.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = surfaceColor,
                radius = 2.2.dp.toPx(),
                center = Offset(thumbX, centerY)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("proficiency_stage_labels"),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val stageLabels = listOf(
                MathStage.MIDDLE_SCHOOL to "CCSSM 6–8",
                MathStage.HIGH_SCHOOL to "Grades 9–11",
                MathStage.A_LEVEL_FURTHER to "A-Level 9231",
                MathStage.UNIVERSITY to "ABET / NCEES"
            )
            stageLabels.forEach { (stage, shortLabel) ->
                val isCurrentStage = currentTier.stage == stage
                val isCompletedStage = currentTier.stage.ordinal > stage.ordinal
                Text(
                    text = shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isCurrentStage -> MaterialTheme.colorScheme.primary
                        isCompletedStage -> axiomColors.mastery
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Within-tier mastery progress bar toward next difficulty level
        LinearProgressIndicator(
            progress = { if (nextTier == null) 1f else animatedTierProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .testTag("within_tier_mastery_bar"),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
    }
}

/**
 * Pre-submit formula box. Hidden when the stored formula is the worked solution
 * (for example "11×4=44"); a general relationship such as "A = b × h" is shown.
 */
@Composable
fun ProblemFormulaBox(
    problem: MathProblem,
    modifier: Modifier = Modifier,
    testTag: String = "problem_formula_box"
) {
    val text = PreSubmitCopy.safeFormula(problem)
    if (text.isBlank()) return
    val axiomColors = LocalAxiomColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, axiomColors.hairline, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 18.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        com.example.ui.math.MathText(
            text = text,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            formula = true,
            center = true
        )
    }
}

/** Hint text with any result-revealing sentence removed. */
fun safeHintText(problem: MathProblem): String = PreSubmitCopy.safeHint(problem)
