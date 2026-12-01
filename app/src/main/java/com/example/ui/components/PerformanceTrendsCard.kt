package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DailySessionEntity
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.TierProgressEntity
import com.example.domain.model.CategoryInsightsSummary
import com.example.domain.model.CategoryMasteryInsight
import com.example.domain.model.CategoryMasteryStatus
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.domain.model.PerformanceAnalytics
import com.example.domain.model.TrendDirection
import com.example.domain.model.TrendWindow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import kotlin.math.abs
import kotlin.math.roundToInt

enum class CategoryFilter(val label: String) {
    ALL("All"),
    MASTERED("Mastered"),
    NEEDS_PRACTICE("Needs Practice"),
    IN_PROGRESS("In Progress")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceTrendsCard(
    sessions: List<DailySessionEntity>,
    todayEpochDay: Long,
    modifier: Modifier = Modifier,
    highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
) {
    val axiomColors = LocalAxiomColors.current
    var selectedWindow by remember { mutableStateOf(TrendWindow.FOURTEEN_DAYS) }
    val summary = remember(sessions, todayEpochDay, selectedWindow) {
        PerformanceAnalytics.computePerformanceTrends(sessions, todayEpochDay, selectedWindow)
    }

    val activeIndices = remember(summary.points) {
        summary.points.mapIndexedNotNull { index, point ->
            if (point.accuracyPercent != null) index else null
        }
    }
    var selectedPointIndex by remember(summary.points) {
        mutableStateOf(activeIndices.lastOrNull())
    }

    EditorialCard(modifier = modifier.testTag("performance_trends_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Performance Trends",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Accuracy curve & daily solved volume",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TrendWindow.entries.forEach { window ->
                    val isSelected = window == selectedWindow
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { selectedWindow = window }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("trend_window_${window.label.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = window.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (summary.activeDays == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(16.dp)
                    .testTag("performance_trend_empty"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Solve problems in Today to chart your daily accuracy and volume trends over time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@EditorialCard
        }

        // Window KPI & Directional Trend Row
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("trend_avg_accuracy_pill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${summary.averageAccuracyPercent}% Avg Accuracy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${summary.totalCorrectInWindow}/${summary.totalSolvedInWindow} Solved · ${summary.activeDays}d active",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val (deltaBg, deltaFg, deltaIcon) = when (summary.direction) {
                TrendDirection.IMPROVING -> Triple(
                    axiomColors.masteryContainer,
                    axiomColors.mastery,
                    Icons.AutoMirrored.Rounded.TrendingUp
                )
                TrendDirection.DECLINING -> Triple(
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.error,
                    Icons.AutoMirrored.Rounded.TrendingDown
                )
                TrendDirection.STEADY, TrendDirection.INSUFFICIENT -> Triple(
                    axiomColors.streakContainer.copy(alpha = 0.7f),
                    axiomColors.onStreakContainer,
                    Icons.AutoMirrored.Rounded.TrendingFlat
                )
            }
            val deltaText = when (summary.direction) {
                TrendDirection.IMPROVING -> "+${summary.deltaPercent}% ${summary.direction.label}"
                TrendDirection.DECLINING -> "${summary.deltaPercent}% ${summary.direction.label}"
                TrendDirection.STEADY -> summary.direction.label
                TrendDirection.INSUFFICIENT -> summary.direction.label
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(deltaBg)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("trend_direction_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = deltaIcon,
                    contentDescription = null,
                    tint = deltaFg,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.labelSmall,
                    color = deltaFg
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Accuracy Curve & Daily Volume Canvas
        val primaryColor = MaterialTheme.colorScheme.primary
        val masteryColor = axiomColors.mastery
        val streakColor = axiomColors.streak
        val errorColor = MaterialTheme.colorScheme.error
        val trackColor = MaterialTheme.colorScheme.surfaceVariant
        val gridColor = axiomColors.hairline
        val surfaceColor = MaterialTheme.colorScheme.surface

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.height(140.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "100%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "50%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "0%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp)
                    .pointerInput(summary.points) {
                        detectTapGestures { offset ->
                            if (activeIndices.isEmpty()) return@detectTapGestures
                            val count = summary.points.size.coerceAtLeast(1)
                            val slotWidth = size.width / count.toFloat()
                            val nearest = activeIndices.minByOrNull { idx ->
                                val centerX = (idx + 0.5f) * slotWidth
                                abs(centerX - offset.x)
                            }
                            if (nearest != null) {
                                selectedPointIndex = nearest
                            }
                        }
                    }
                    .testTag("performance_trend_canvas")
            ) {
                val padV = 10.dp.toPx()
                val plotH = (size.height - padV * 2f).coerceAtLeast(1f)
                val count = summary.points.size.coerceAtLeast(1)
                val slotWidth = size.width / count.toFloat()

                // Horizontal reference lines (100%, 75% mastery line, 50%, 0%)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                listOf(0f, 0.25f, 0.5f, 1f).forEach { normFromTop ->
                    val y = padV + plotH * normFromTop
                    drawLine(
                        color = if (normFromTop == 0.25f) masteryColor.copy(alpha = 0.35f) else gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (normFromTop == 0.25f) dashEffect else null
                    )
                }

                // Background daily volume bars
                val maxBarW = (slotWidth * 0.44f).coerceIn(3.dp.toPx(), 14.dp.toPx())
                summary.points.forEachIndexed { idx, pt ->
                    val centerX = (idx + 0.5f) * slotWidth
                    val volumeRatio = (pt.solvedCount.toFloat() / pt.totalProblems.toFloat()).coerceIn(0f, 1f)
                    val barHeight = if (pt.solvedCount > 0) (plotH * 0.45f * volumeRatio).coerceAtLeast(4.dp.toPx()) else 2.dp.toPx()
                    drawRoundRect(
                        color = if (pt.completed) masteryColor.copy(alpha = 0.16f)
                        else if (pt.solvedCount > 0) primaryColor.copy(alpha = 0.14f)
                        else trackColor.copy(alpha = 0.45f),
                        topLeft = Offset(centerX - maxBarW / 2f, padV + plotH - barHeight),
                        size = Size(maxBarW, barHeight),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }

                // Compute active coordinates for line + gradient area
                val coords = activeIndices.map { idx ->
                    val pt = summary.points[idx]
                    val acc = (pt.accuracyPercent ?: 0) / 100f
                    val x = (idx + 0.5f) * slotWidth
                    val y = padV + plotH * (1f - acc)
                    Triple(idx, pt, Offset(x, y))
                }

                if (coords.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(coords.first().third.x, coords.first().third.y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1].third
                            val curr = coords[i].third
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().third.x, padV + plotH)
                        lineTo(coords.first().third.x, padV + plotH)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            startY = padV,
                            endY = padV + plotH
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Draw data nodes
                coords.forEach { (idx, pt, center) ->
                    val acc = pt.accuracyPercent ?: 0
                    val nodeColor = when {
                        acc >= 80 -> masteryColor
                        acc >= 60 -> primaryColor
                        acc >= 40 -> streakColor
                        else -> errorColor
                    }
                    val isSelected = idx == selectedPointIndex
                    if (isSelected) {
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.25f),
                            radius = 9.dp.toPx(),
                            center = center
                        )
                    }
                    drawCircle(
                        color = nodeColor,
                        radius = if (isSelected) 5.dp.toPx() else 3.8.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = if (isSelected) 2.dp.toPx() else 1.5.dp.toPx(),
                        center = center
                    )
                }
            }
        }

        // X-axis edge labels
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = summary.points.firstOrNull()?.dateLabel ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "75% mastery target",
                style = MaterialTheme.typography.labelSmall,
                color = axiomColors.mastery
            )
            Text(
                text = summary.points.lastOrNull()?.dateLabel ?: "Today",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val inspectedPoint = selectedPointIndex?.let { summary.points.getOrNull(it) }
        if (inspectedPoint != null && inspectedPoint.accuracyPercent != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val tierName = MathTier.fromLevel(inspectedPoint.tierLevel).displayTitle(highSchoolTrack)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("trend_inspected_detail"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${inspectedPoint.dateLabel} · T${inspectedPoint.tierLevel} $tierName",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${inspectedPoint.correctCount}/${inspectedPoint.solvedCount} correct (${inspectedPoint.accuracyPercent}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (inspectedPoint.completed) "SET COMPLETE" else "PARTIAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (inspectedPoint.completed) axiomColors.mastery else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryMasteryOverviewCard(
    tierProgressMap: Map<Int, TierProgressEntity>,
    recentAttempts: List<ProblemAttemptEntity>,
    onPracticeTier: (MathTier) -> Unit = {},
    modifier: Modifier = Modifier,
    highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
) {
    val axiomColors = LocalAxiomColors.current
    var selectedFilter by remember { mutableStateOf(CategoryFilter.ALL) }
    val insights = remember(tierProgressMap, recentAttempts) {
        PerformanceAnalytics.computeCategoryInsights(tierProgressMap, recentAttempts)
    }

    EditorialCard(modifier = modifier.testTag("category_mastery_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Category Mastery & Focus",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Mastered topics vs. categories needing practice",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(axiomColors.masteryContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .semantics(mergeDescendants = true) {}
                        .testTag("mastered_categories_count")
                ) {
                    Text(
                        text = "${insights.mastered.size} Mastered",
                        style = MaterialTheme.typography.labelSmall,
                        color = axiomColors.onMasteryContainer
                    )
                }
                if (insights.needsPractice.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .semantics(mergeDescendants = true) {}
                            .testTag("needs_practice_categories_count")
                    ) {
                        Text(
                            text = "${insights.needsPractice.size} Focus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stage Comparison Visual Bar Chart (Middle School -> High School -> College -> University)
        StageComparisonCanvas(insights = insights)

        if (insights.coreAccuracyPercent != null && insights.scenarioAccuracyPercent != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeStatPill(
                    label = "Core Concepts",
                    accuracyPercent = insights.coreAccuracyPercent,
                    modifier = Modifier.weight(1f)
                )
                ModeStatPill(
                    label = "Real-World Scenarios",
                    accuracyPercent = insights.scenarioAccuracyPercent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CategoryFilter.entries.forEach { filter ->
                val active = filter == selectedFilter
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("category_filter_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val visibleCategories = when (selectedFilter) {
            CategoryFilter.ALL -> {
                val attemptedOrMastered = insights.categories.filter { it.solvedCount > 0 || it.status == CategoryMasteryStatus.MASTERED }
                if (attemptedOrMastered.isNotEmpty()) attemptedOrMastered else insights.categories.take(4)
            }
            CategoryFilter.MASTERED -> insights.mastered
            CategoryFilter.NEEDS_PRACTICE -> insights.needsPractice
            CategoryFilter.IN_PROGRESS -> insights.inProgress
        }

        if (visibleCategories.isEmpty()) {
            val emptyMessage = when (selectedFilter) {
                CategoryFilter.MASTERED -> "Reach the mastery target in any math category to unlock a Mastered badge here."
                CategoryFilter.NEEDS_PRACTICE -> "All attempted categories are currently at or above the 75% accuracy benchmark."
                CategoryFilter.IN_PROGRESS -> "No categories currently in progress."
                CategoryFilter.ALL -> "Start today's problems to track mastery across all ${MathTier.entries.size} math categories."
            }
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(12.dp)
                    .testTag("category_filter_empty")
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleCategories.forEach { cat ->
                    CategoryInsightRow(
                        insight = cat,
                        highSchoolTrack = highSchoolTrack,
                        onPractice = { onPracticeTier(cat.tier) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StageComparisonCanvas(insights: CategoryInsightsSummary) {
    val axiomColors = LocalAxiomColors.current
    val masteryColor = axiomColors.mastery
    val primaryColor = MaterialTheme.colorScheme.primary
    val warnColor = axiomColors.streak
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(12.dp)
    ) {
        Text(
            text = "MASTERY VS. ACCURACY BY STAGE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        insights.stages.forEach { stageSummary ->
            val shortName = when (stageSummary.stage) {
                com.example.domain.model.MathStage.MIDDLE_SCHOOL -> "CCSSM 6–8"
                com.example.domain.model.MathStage.HIGH_SCHOOL -> "Grades 9–11"
                com.example.domain.model.MathStage.A_LEVEL_FURTHER -> "A-Level 9231"
                com.example.domain.model.MathStage.UNIVERSITY -> "ABET / NCEES"
            }
            val barColor = when {
                stageSummary.attemptedTiers == 0 -> trackColor
                stageSummary.masteryPercent >= 80 -> masteryColor
                stageSummary.accuracyPercent < PerformanceAnalytics.PRACTICE_ACCURACY_THRESHOLD -> warnColor
                else -> primaryColor
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = shortName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(82.dp)
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .testTag("stage_bar_${stageSummary.stage.name.lowercase()}")
                ) {
                    val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    drawRoundRect(
                        color = trackColor,
                        size = size,
                        cornerRadius = corner
                    )
                    val masteryWidth = (size.width * (stageSummary.masteryPercent / 100f))
                        .coerceIn(if (stageSummary.masteryPercent > 0) 6.dp.toPx() else 0f, size.width)
                    if (masteryWidth > 0f) {
                        drawRoundRect(
                            color = barColor,
                            size = Size(masteryWidth, size.height),
                            cornerRadius = corner
                        )
                    }
                    // Accuracy marker dot
                    if (stageSummary.attemptedTiers > 0) {
                        val accX = (size.width * (stageSummary.accuracyPercent / 100f))
                            .coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(accX, size.height / 2f)
                        )
                        drawCircle(
                            color = barColor,
                            radius = 2.5.dp.toPx(),
                            center = Offset(accX, size.height / 2f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (stageSummary.attemptedTiers > 0) "${stageSummary.accuracyPercent}% acc" else "—",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(58.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Bar: stage mastery % · Dot marker: stage accuracy %",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModeStatPill(
    label: String,
    accuracyPercent: Int,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current
    val strong = accuracyPercent >= PerformanceAnalytics.PRACTICE_ACCURACY_THRESHOLD
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (strong) axiomColors.masteryContainer.copy(alpha = 0.5f)
                else axiomColors.streakContainer.copy(alpha = 0.6f)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$accuracyPercent%",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = if (strong) axiomColors.mastery else axiomColors.streak
        )
    }
}

@Composable
private fun CategoryInsightRow(
    insight: CategoryMasteryInsight,
    highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
    onPractice: () -> Unit
) {
    val axiomColors = LocalAxiomColors.current
    val (bg, accent, statusIcon) = when (insight.status) {
        CategoryMasteryStatus.MASTERED -> Triple(
            axiomColors.masteryContainer.copy(alpha = 0.45f),
            axiomColors.mastery,
            Icons.Rounded.CheckCircle
        )
        CategoryMasteryStatus.NEEDS_PRACTICE -> Triple(
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.error,
            Icons.Rounded.FitnessCenter
        )
        CategoryMasteryStatus.IN_PROGRESS -> Triple(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.primary,
            Icons.AutoMirrored.Rounded.TrendingUp
        )
        CategoryMasteryStatus.NOT_STARTED -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.PlayArrow
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("category_insight_tier_${insight.tier.level}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = insight.status.label,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "T${insight.tier.level} · ${insight.tier.displayTitle(highSchoolTrack)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val detailText = when (insight.status) {
                        CategoryMasteryStatus.MASTERED ->
                            "Mastered · ${insight.correctCount}/${insight.tier.masteryTarget} target met · ${insight.accuracyPercent}% accuracy"
                        CategoryMasteryStatus.NEEDS_PRACTICE ->
                            "Needs practice · ${insight.accuracyPercent}% accuracy (${insight.correctCount}/${insight.solvedCount})"
                        CategoryMasteryStatus.IN_PROGRESS ->
                            "On track · ${insight.accuracyPercent}% accuracy · ${insight.correctCount}/${insight.tier.masteryTarget} toward mastery"
                        CategoryMasteryStatus.NOT_STARTED ->
                            "${insight.tier.displayGradeBand(highSchoolTrack)} · Not practiced yet"
                    }
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (insight.status == CategoryMasteryStatus.NEEDS_PRACTICE ||
                (insight.status == CategoryMasteryStatus.IN_PROGRESS && insight.unlocked)
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onPractice,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("practice_tier_${insight.tier.level}")
                ) {
                    Text("Practice")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        ) {
            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            drawRoundRect(color = trackColor, size = size, cornerRadius = corner)
            val fillRatio = if (insight.status == CategoryMasteryStatus.NEEDS_PRACTICE && insight.masteryRatio == 0f) {
                0.08f
            } else {
                insight.masteryRatio
            }
            if (fillRatio > 0f) {
                drawRoundRect(
                    color = accent,
                    size = Size((size.width * fillRatio).coerceAtMost(size.width), size.height),
                    cornerRadius = corner
                )
            }
        }
    }
}
