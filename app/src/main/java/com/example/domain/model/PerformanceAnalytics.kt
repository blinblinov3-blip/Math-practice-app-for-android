package com.example.domain.model

import com.example.data.local.DailySessionEntity
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.TierProgressEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class TrendWindow(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    FOURTEEN_DAYS(14, "14D"),
    THIRTY_DAYS(30, "30D")
}

enum class TrendDirection(val label: String) {
    IMPROVING("Improving"),
    STEADY("Steady"),
    DECLINING("Needs Boost"),
    INSUFFICIENT("Early Data")
}

enum class CategoryMasteryStatus(val label: String) {
    MASTERED("Mastered"),
    NEEDS_PRACTICE("Needs Practice"),
    IN_PROGRESS("In Progress"),
    NOT_STARTED("Upcoming")
}

data class DailyTrendPoint(
    val epochDay: Long,
    val dateLabel: String,
    val solvedCount: Int,
    val correctCount: Int,
    val totalProblems: Int,
    val accuracyPercent: Int?,
    val tierLevel: Int,
    val completed: Boolean
)

data class PerformanceTrendSummary(
    val window: TrendWindow,
    val points: List<DailyTrendPoint>,
    val activeDays: Int,
    val totalSolvedInWindow: Int,
    val totalCorrectInWindow: Int,
    val averageAccuracyPercent: Int,
    val deltaPercent: Int,
    val direction: TrendDirection
)

data class CategoryMasteryInsight(
    val tier: MathTier,
    val status: CategoryMasteryStatus,
    val solvedCount: Int,
    val correctCount: Int,
    val accuracyPercent: Int,
    val masteryRatio: Float,
    val unlocked: Boolean
)

data class StageAggregateSummary(
    val stage: MathStage,
    val totalTiers: Int,
    val masteredTiers: Int,
    val attemptedTiers: Int,
    val accuracyPercent: Int,
    val masteryPercent: Int
)

data class CategoryInsightsSummary(
    val categories: List<CategoryMasteryInsight>,
    val mastered: List<CategoryMasteryInsight>,
    val needsPractice: List<CategoryMasteryInsight>,
    val inProgress: List<CategoryMasteryInsight>,
    val stages: List<StageAggregateSummary>,
    val coreAccuracyPercent: Int?,
    val scenarioAccuracyPercent: Int?
)

object PerformanceAnalytics {

    const val PRACTICE_ACCURACY_THRESHOLD = 75

    fun formatEpochDayShort(epochDay: Long, todayEpochDay: Long): String {
        if (epochDay == todayEpochDay) return "Today"
        if (epochDay == todayEpochDay - 1L) return "Yesterday"
        val formatter = SimpleDateFormat("MMM d", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(epochDay * 86_400_000L))
    }

    fun computePerformanceTrends(
        sessions: List<DailySessionEntity>,
        todayEpochDay: Long,
        window: TrendWindow
    ): PerformanceTrendSummary {
        val byDay = sessions.associateBy { it.epochDay }
        val startDay = todayEpochDay - (window.days - 1).toLong()
        val points = (0 until window.days).map { offset ->
            val day = startDay + offset
            val session = byDay[day]
            val solved = session?.solvedCount ?: 0
            val correct = session?.correctCount ?: 0
            val total = session?.totalProblems?.coerceAtLeast(1) ?: 6
            val accuracy = if (solved > 0) {
                ((correct.toFloat() / solved.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                null
            }
            DailyTrendPoint(
                epochDay = day,
                dateLabel = formatEpochDayShort(day, todayEpochDay),
                solvedCount = solved,
                correctCount = correct,
                totalProblems = total,
                accuracyPercent = accuracy,
                tierLevel = session?.tierLevel ?: 1,
                completed = session?.completed == true
            )
        }

        val activePoints = points.filter { it.accuracyPercent != null }
        val totalSolved = activePoints.sumOf { it.solvedCount }
        val totalCorrect = activePoints.sumOf { it.correctCount }
        val avgAccuracy = if (totalSolved > 0) {
            ((totalCorrect.toFloat() / totalSolved.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val (delta, direction) = if (activePoints.size >= 2) {
            val splitIndex = activePoints.size / 2
            val earlier = activePoints.take(splitIndex)
            val recent = activePoints.drop(splitIndex)
            val earlierSolved = earlier.sumOf { it.solvedCount }.coerceAtLeast(1)
            val recentSolved = recent.sumOf { it.solvedCount }.coerceAtLeast(1)
            val earlierAcc = (earlier.sumOf { it.correctCount }.toFloat() / earlierSolved) * 100f
            val recentAcc = (recent.sumOf { it.correctCount }.toFloat() / recentSolved) * 100f
            val diff = (recentAcc - earlierAcc).roundToInt()
            val dir = when {
                diff >= 4 -> TrendDirection.IMPROVING
                diff <= -4 -> TrendDirection.DECLINING
                else -> TrendDirection.STEADY
            }
            diff to dir
        } else if (activePoints.size == 1) {
            0 to TrendDirection.INSUFFICIENT
        } else {
            0 to TrendDirection.INSUFFICIENT
        }

        return PerformanceTrendSummary(
            window = window,
            points = points,
            activeDays = activePoints.size,
            totalSolvedInWindow = totalSolved,
            totalCorrectInWindow = totalCorrect,
            averageAccuracyPercent = avgAccuracy,
            deltaPercent = delta,
            direction = direction
        )
    }

    fun computeCategoryInsights(
        tierProgressMap: Map<Int, TierProgressEntity>,
        recentAttempts: List<ProblemAttemptEntity> = emptyList()
    ): CategoryInsightsSummary {
        val categories = MathTier.entries.map { tier ->
            val prog = tierProgressMap[tier.level]
            val solved = prog?.solvedCount ?: 0
            val correct = prog?.correctCount ?: 0
            val accuracy = if (solved > 0) {
                ((correct.toFloat() / solved.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                0
            }
            val ratio = (correct.toFloat() / tier.masteryTarget.toFloat()).coerceIn(0f, 1f)
            val status = when {
                prog?.mastered == true -> CategoryMasteryStatus.MASTERED
                solved > 0 && accuracy < PRACTICE_ACCURACY_THRESHOLD -> CategoryMasteryStatus.NEEDS_PRACTICE
                solved > 0 -> CategoryMasteryStatus.IN_PROGRESS
                else -> CategoryMasteryStatus.NOT_STARTED
            }
            CategoryMasteryInsight(
                tier = tier,
                status = status,
                solvedCount = solved,
                correctCount = correct,
                accuracyPercent = accuracy,
                masteryRatio = ratio,
                unlocked = prog?.unlocked == true || tier.level == 1
            )
        }

        val mastered = categories.filter { it.status == CategoryMasteryStatus.MASTERED }
        val needsPractice = categories
            .filter { it.status == CategoryMasteryStatus.NEEDS_PRACTICE }
            .sortedWith(compareBy<CategoryMasteryInsight> { it.accuracyPercent }.thenByDescending { it.solvedCount - it.correctCount })
        val inProgress = categories.filter { it.status == CategoryMasteryStatus.IN_PROGRESS }

        val stages = MathStage.entries.map { stage ->
            val stageCats = categories.filter { it.tier.stage == stage }
            val stageSolved = stageCats.sumOf { it.solvedCount }
            val stageCorrect = stageCats.sumOf { it.correctCount }
            val stageAcc = if (stageSolved > 0) {
                ((stageCorrect.toFloat() / stageSolved.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                0
            }
            val stageMastery = if (stageCats.isNotEmpty()) {
                ((stageCats.sumOf { it.masteryRatio.toDouble() } / stageCats.size) * 100.0).roundToInt().coerceIn(0, 100)
            } else {
                0
            }
            StageAggregateSummary(
                stage = stage,
                totalTiers = stageCats.size,
                masteredTiers = stageCats.count { it.status == CategoryMasteryStatus.MASTERED },
                attemptedTiers = stageCats.count { it.solvedCount > 0 },
                accuracyPercent = stageAcc,
                masteryPercent = stageMastery
            )
        }

        val scenarioAttempts = recentAttempts.filter { it.topicTag.contains("Scenario") }
        val coreAttempts = recentAttempts.filterNot { it.topicTag.contains("Scenario") }
        val scenarioAcc = if (scenarioAttempts.isNotEmpty()) {
            ((scenarioAttempts.count { it.isCorrect }.toFloat() / scenarioAttempts.size) * 100f).roundToInt()
        } else null
        val coreAcc = if (coreAttempts.isNotEmpty()) {
            ((coreAttempts.count { it.isCorrect }.toFloat() / coreAttempts.size) * 100f).roundToInt()
        } else null

        return CategoryInsightsSummary(
            categories = categories,
            mastered = mastered,
            needsPractice = needsPractice,
            inProgress = inProgress,
            stages = stages,
            coreAccuracyPercent = coreAcc,
            scenarioAccuracyPercent = scenarioAcc
        )
    }
}
