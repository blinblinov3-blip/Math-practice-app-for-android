package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.DailySessionEntity
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.TierProgressEntity
import com.example.domain.model.CategoryMasteryStatus
import com.example.domain.model.MathTier
import com.example.domain.model.PerformanceAnalytics
import com.example.domain.model.TrendDirection
import com.example.domain.model.TrendWindow
import com.example.ui.components.PracticeHistorySection
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PerformanceTrendsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun analyticsComputesImprovingTrendsAndCategoryMasteryVsNeedsPractice() {
        val today = 20500L
        val sessions = listOf(
            DailySessionEntity(today - 6, 1, 6, 3, 6, true, true, 1L), // 50%
            DailySessionEntity(today - 4, 1, 6, 4, 6, true, true, 2L), // 67%
            DailySessionEntity(today - 1, 2, 6, 5, 6, true, true, 3L), // 83%
            DailySessionEntity(today, 2, 6, 6, 6, true, true, 4L)      // 100%
        )

        val trend7d = PerformanceAnalytics.computePerformanceTrends(sessions, today, TrendWindow.SEVEN_DAYS)
        assertEquals(7, trend7d.points.size)
        assertEquals(4, trend7d.activeDays)
        assertEquals(24, trend7d.totalSolvedInWindow)
        assertEquals(18, trend7d.totalCorrectInWindow)
        assertEquals(75, trend7d.averageAccuracyPercent)
        assertEquals(TrendDirection.IMPROVING, trend7d.direction)
        assertTrue(trend7d.deltaPercent > 0)

        val tierProgress = mapOf(
            MathTier.GRADE_6_CCSSM.level to TierProgressEntity(1, solvedCount = 8, correctCount = 7, unlocked = true, mastered = true),
            MathTier.GRADE_7_CCSSM.level to TierProgressEntity(2, solvedCount = 6, correctCount = 3, unlocked = true, mastered = false),
            MathTier.GRADE_8_CCSSM.level to TierProgressEntity(3, solvedCount = 4, correctCount = 4, unlocked = true, mastered = false)
        )
        val attempts = listOf(
            ProblemAttemptEntity("a1", today, 0, "p1", 1, "[6.EE] Two-Step Equation", "", "", "4", "4", true, false, 1L),
            ProblemAttemptEntity("a2", today, 4, "p2", 2, "[7.RP] Scenario · Portfolio Mix", "", "", "5", "5", true, false, 2L),
            ProblemAttemptEntity("a3", today, 5, "p3", 2, "[7.NS] Scenario · Cooling Rate", "", "", "1", "7", false, false, 3L)
        )

        val insights = PerformanceAnalytics.computeCategoryInsights(tierProgress, attempts)
        assertEquals(1, insights.mastered.size)
        assertEquals(MathTier.GRADE_6_CCSSM, insights.mastered.first().tier)
        assertEquals(1, insights.needsPractice.size)
        assertEquals(MathTier.GRADE_7_CCSSM, insights.needsPractice.first().tier)
        assertEquals(CategoryMasteryStatus.NEEDS_PRACTICE, insights.needsPractice.first().status)
        assertEquals(1, insights.inProgress.size)
        assertEquals(MathTier.GRADE_8_CCSSM, insights.inProgress.first().tier)
        assertEquals(100, insights.coreAccuracyPercent)
        assertEquals(50, insights.scenarioAccuracyPercent)
    }

    @Test
    fun progressScreenVisualizesTrendsTimeframeSwitchingAndMasteredVsWeakCategories() {
        val today = 20500L
        val sessions = listOf(
            DailySessionEntity(today - 10, 1, 6, 3, 6, true, true, 1L),
            DailySessionEntity(today - 5, 2, 6, 4, 6, true, true, 2L),
            DailySessionEntity(today - 2, 2, 6, 5, 6, true, true, 3L),
            DailySessionEntity(today, 3, 6, 6, 6, true, true, 4L)
        )
        val tierProgress = mapOf(
            MathTier.GRADE_6_CCSSM.level to TierProgressEntity(1, solvedCount = 7, correctCount = 6, unlocked = true, mastered = true),
            MathTier.GRADE_7_CCSSM.level to TierProgressEntity(2, solvedCount = 8, correctCount = 4, unlocked = true, mastered = false),
            MathTier.GRADE_8_CCSSM.level to TierProgressEntity(3, solvedCount = 3, correctCount = 3, unlocked = true, mastered = false)
        )
        var practicedTier: MathTier? = null

        composeTestRule.setContent {
            AxiomTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) { PracticeHistorySection(
                    uiState = AxiomUiState(
                        isLoading = false,
                        todayEpochDay = today,
                        currentTier = MathTier.GRADE_8_CCSSM,
                        consecutiveCorrect = 3,
                        totalAttempts = 18,
                        totalCorrect = 13,
                        allSessions = sessions,
                        tierProgressMap = tierProgress
                    ),
                    onPracticeTier = { practicedTier = it }
                ) }
            }
        }

        composeTestRule.waitForIdle()

        // Trend chart card and canvas render with improving indicator
        composeTestRule.onNodeWithTag("performance_trends_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("performance_trend_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("trend_direction_badge")
            .assertTextContains("Improving", substring = true)

        // Switch timeframe to 7D and verify only the 7D subset (3 active days: -5, -2, today) updates average
        composeTestRule.onNodeWithTag("trend_window_7d").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trend_avg_accuracy_pill").assertTextContains("83% Avg Accuracy")

        // Category Mastery & Focus card shows mastered vs needs-practice counts
        composeTestRule.onNodeWithTag("category_mastery_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("mastered_categories_count").assertTextContains("1 Mastered")
        composeTestRule.onNodeWithTag("needs_practice_categories_count").assertTextContains("1 Focus")

        // Filter to Mastered and verify Tier 1 appears
        composeTestRule.onNodeWithTag("category_filter_mastered").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_insight_tier_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("category_insight_tier_2").assertDoesNotExist()

        // Filter to Needs Practice and tap Practice on Tier 2
        composeTestRule.onNodeWithTag("category_filter_needs_practice").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_insight_tier_2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_tier_2").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(MathTier.GRADE_7_CCSSM, practicedTier)
    }

    @Test
    fun performanceTrendsDisplaysFriendlyEmptyStateWhenNoSessionsRecorded() {
        composeTestRule.setContent {
            AxiomTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) { PracticeHistorySection(
                    uiState = AxiomUiState(
                        isLoading = false,
                        todayEpochDay = 20500L,
                        allSessions = emptyList(),
                        tierProgressMap = emptyMap()
                    )
                ) }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("performance_trend_empty").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Category Mastery & Focus").performScrollTo().assertIsDisplayed()
    }
}
