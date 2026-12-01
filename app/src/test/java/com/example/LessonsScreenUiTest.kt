package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.semantics.SemanticsProperties
import com.example.domain.mastery.LessonPlanner
import com.example.domain.model.MathTier
import com.example.ui.screens.CurriculumScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LessonsScreenUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val catalog = RpMasteryCatalogSupport.load()
    private val opened = mutableListOf<String>()

    private fun show() {
        rule.setContent {
            AxiomTheme {
                CurriculumScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        allPilotStandards = catalog.standards,
                        todayEpochDay = 20_000L
                    ),
                    onSelectTier = {},
                    onOpenTierLesson = {},
                    onOpenSubSkill = { opened += it }
                )
            }
        }
        rule.waitForIdle()
    }

    private fun upNextTitle(): String =
        rule.onNodeWithTag("up_next_title").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    @Test
    fun upNextStartOpensTheExactLessonAndNotNowSkipsWithoutLosingIt() {
        show()
        val plan = LessonPlanner.plan(catalog.standardsForGrade(6), emptyMap(), 20_000L)
        assertEquals(plan.upNext!!.skill.title, upNextTitle())
        rule.onNodeWithTag("up_next_why").assertExists()
        rule.onNodeWithTag("up_next_steps").assertExists()
        rule.onNodeWithTag("up_next_minutes").assertTextContains("min", substring = true)
        rule.onNodeWithTag("up_next_start").performClick()
        assertEquals(listOf(plan.upNext!!.skill.id), opened)

        rule.onNodeWithTag("up_next_not_now").performClick()
        rule.waitForIdle()
        assertEquals(plan.queue.first().skill.title, upNextTitle())
        // Skip through the rest of the line: the first skill comes back rather than disappearing.
        repeat(plan.ordered.size - 1) {
            rule.onNodeWithTag("up_next_not_now").performClick()
            rule.waitForIdle()
        }
        assertEquals(plan.upNext!!.skill.title, upNextTitle())
    }

    @Test
    fun tabsShowThisUnitReviewAndAllUnits() {
        show()
        rule.onNodeWithTag("this_unit_list").assertExists()
        rule.onNodeWithTag("lessons_tab_review").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("review_empty").assertExists()
        rule.onNodeWithTag("lessons_tab_all_units").performScrollTo().performClick()
        rule.waitForIdle()
        // Units start collapsed; opening one shows its standards.
        rule.onNodeWithTag("pilot_standard_row_6.RP.A.1").assertDoesNotExist()
        val unit = catalog.standardsByCode.getValue("6.RP.A.1").unit
        rule.onNodeWithTag("unit_toggle_$unit").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("pilot_standard_row_6.RP.A.1").assertExists()
    }
}
