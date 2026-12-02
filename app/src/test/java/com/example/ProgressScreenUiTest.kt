package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.packs.GradePackRegistry
import com.example.domain.stats.DayStat
import com.example.domain.stats.Grade7UnlockStat
import com.example.domain.stats.MisconceptionStat
import com.example.domain.stats.StatsSnapshot
import com.example.domain.stats.UnderstandingSplit
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The revamped Progress tab: grade selector from installed packs, Grade 6 overview, unit cards, secondary sections. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgressScreenUiTest {

    @get:Rule
    val compose = createComposeRule()

    private val today = 20_400L

    private fun render(registry: GradePackRegistry, onLesson: (String) -> Unit = {}) {
        val g6 = registry.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val unit1 = g6.units.first().standards
        val progress = mapOf(
            unit1[0].code to StandardMasteryProgress(unit1[0].code).copy(stage = MasteryStage.MASTERED, nextReviewEpochDay = today),
            unit1[1].code to StandardMasteryProgress(unit1[1].code).copy(stage = MasteryStage.RETAINED, nextReviewEpochDay = today + 7)
        )
        val stats = StatsSnapshot(
            currentStreak = 3, bestStreak = 9,
            days = (today - 13..today).map { DayStat(it, if (it == today) 6 else 0, if (it == today) 5 else 0) },
            totalAnswered = 6, totalCorrect = 5, units = emptyList(),
            topMisconceptions = listOf(MisconceptionStat("ratio_reversed", "Ratio reversed", 4)),
            grade7 = Grade7UnlockStat(29, 2, 1, 24, false),
            byStandard = mapOf(unit1[0].code to UnderstandingSplit(10, 8, 4, 2))
        )
        compose.setContent {
            AxiomTheme {
                ProgressScreen(
                    uiState = AxiomUiState(isLoading = false, todayEpochDay = today, masteryProgressByCode = progress, allPilotStandards = registry.mergedCurriculum().standards),
                    stats = stats,
                    registry = registry,
                    onOpenLesson = onLesson
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun showsGrade6UnitsOverviewAndSecondarySections() {
        var opened: String? = null
        render(PackTestSupport.shipped) { opened = it }

        // Grade selector comes from the installed packs: Grade 6 open, Grade 7 listed as coming soon.
        compose.onNodeWithTag("grade_chip_ccssm-grade-6").assertIsDisplayed()
        compose.onNodeWithTag("grade_chip_ccssm-grade-7-rp-preview").assertIsNotEnabled()
        compose.onNodeWithText("Coming soon").assertIsDisplayed()

        compose.onNodeWithTag("grade_overview_ring").assertIsDisplayed()
        compose.onNodeWithTag("unlock_meter_text").assertTextContains("2/29 mastered · 1 retained (need 24)", substring = true)
        compose.onNodeWithText("Grade 7 unlock").assertIsDisplayed()

        // All 8 units, in teaching order.
        assertEquals(8, (1..8).count { n -> compose.onAllNodesWithTag("unit_card_$n").fetchSemanticsNodes().isNotEmpty() })
        compose.onNodeWithTag("unit_accuracy_1", useUnmergedTree = true).assertTextContains("Procedure 80% · Understanding 50%", substring = true)
        compose.onNodeWithTag("unit_reviews_1", useUnmergedTree = true).assertTextContains("1 review due", substring = true)

        // Expanding a unit shows its standards and skills, with a lesson link.
        compose.onNodeWithTag("unit_expand_1").performScrollTo().performClick()
        compose.waitForIdle()
        val g6 = PackTestSupport.shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val first = g6.units.first().standards.first()
        compose.onNodeWithTag("standard_stage_${first.code}", useUnmergedTree = true).assertTextContains("Mastered", substring = true)
        compose.onNodeWithTag("standard_dates_${first.code}", useUnmergedTree = true).assertTextContains("Review due now", substring = true)
        compose.onNodeWithTag("go_to_lesson_${first.subSkills.first().id}").performScrollTo().performClick()
        assertEquals(first.subSkills.first().id, opened)

        // Streak, activity and mistakes stay, below the units.
        compose.onNodeWithTag("progress_streak").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("progress_activity_chart").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("progress_mistakes").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ratio reversed").assertExists()
        compose.onNodeWithTag("progress_open_stats").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aDataOnlyPackAppearsAndCanBeSelected() {
        render(PackTestSupport.all)
        compose.onNodeWithTag("grade_chip_test-sample-pack").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("SAMPLE GRADE 5").assertIsDisplayed()
        compose.onNodeWithTag("unit_card_1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Area basics").assertIsDisplayed()
        compose.onNodeWithTag("unit_card_2").assertDoesNotExist()
        compose.onNodeWithTag("unit_expand_1").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("standard_row_SAMPLE.5.A.2").performScrollTo().assertIsDisplayed()
    }
}
