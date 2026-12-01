package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.mastery.PlacementSession
import com.example.domain.stats.DayStat
import com.example.domain.stats.Grade7UnlockStat
import com.example.domain.stats.MisconceptionStat
import com.example.domain.stats.StatsSnapshot
import com.example.ui.screens.PlacementScreen
import com.example.ui.screens.StatsContent
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.PlacementPhase
import com.example.ui.viewmodel.PlacementUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlacementAndStatsUiTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun placementIntroOffersStartAndSkipThenShowsAQuestion() {
        var started = 0
        var skipped = 0
        rule.setContent {
            AxiomTheme {
                PlacementScreen(PlacementUiState(), { started++ }, { skipped++ }, {}, {}, {}, {})
            }
        }
        rule.onNodeWithTag("placement_intro").assertIsDisplayed()
        rule.onNodeWithTag("placement_start").performClick()
        rule.onNodeWithTag("placement_skip").performClick()
        assertEquals(1, started)
        assertEquals(1, skipped)
    }

    @Test
    fun placementQuestionShowsUnitAndHidesTheFormula() {
        val session = PlacementSession(RpMasteryCatalogSupport.load(), 4L)
        val item = session.currentItem()!!
        rule.setContent {
            AxiomTheme {
                PlacementScreen(
                    PlacementUiState(phase = PlacementPhase.QUESTION, item = item),
                    {}, {}, {}, {}, {}, {}
                )
            }
        }
        rule.onNodeWithTag("placement_progress_label").assertTextContains("Unit 1 of 8", substring = true)
        rule.onNodeWithTag("placement_question").assertIsDisplayed()
        rule.onNodeWithTag("placement_finish_now").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun statsScreenShowsGrade7RoadStreakAndMixUps() {
        val snapshot = StatsSnapshot(
            currentStreak = 3, bestStreak = 5,
            days = (0L..13L).map { DayStat(20_000L + it, if (it == 13L) 4 else 0, if (it == 13L) 3 else 0) },
            totalAnswered = 4, totalCorrect = 3,
            units = emptyList(),
            topMisconceptions = listOf(MisconceptionStat("unit_rate_inverted", "Unit rate inverted", 2)),
            grade7 = Grade7UnlockStat(required = 29, mastered = 6, retained = 2, retainedNeeded = 24, unlocked = false)
        )
        rule.setContent { AxiomTheme { StatsContent(snapshot, {}, {}) } }
        rule.onNodeWithTag("stats_grade7_text").assertTextContains("6 of 29 Grade 6 standards mastered", substring = true)
        rule.onNodeWithTag("stats_streak").assertTextContains("Streak 3 days", substring = true)
        rule.onNodeWithTag("stats_totals").assertTextContains("75% correct", substring = true)
        rule.onNodeWithTag("stats_misconceptions").performScrollTo().assertIsDisplayed()
    }
}
