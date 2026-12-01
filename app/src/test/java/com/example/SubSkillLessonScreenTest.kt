package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.mastery.RpMasteryJson
import com.example.ui.screens.StandardLessonHubScreen
import com.example.ui.screens.SubSkillLessonScreen
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SubSkillLessonScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val catalog = RpMasteryJson.loadFromClasspath()

    @Test
    fun hubNavigatesToDedicatedSubSkillLesson() {
        val standard = catalog.standardsByCode.getValue("6.RP.A.1")
        val skill = standard.subSkills.first()
        var openedId: String? = null

        composeTestRule.setContent {
            AxiomTheme {
                StandardLessonHubScreen(
                    standard = standard,
                    progress = null,
                    onBack = {},
                    onOpenSubSkill = { openedId = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("standard_lesson_hub").assertIsDisplayed()
        composeTestRule.onNodeWithTag("standard_code_label").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hub_subskill_row_${skill.id}").performClick()
        composeTestRule.waitForIdle()
        assertEquals(skill.id, openedId)
    }

    @Test
    fun subSkillLessonShowsStudentSectionsExampleAndUngradedPractice() {
        val standard = catalog.standardsByCode.getValue("6.RP.A.1")
        val skill = standard.subSkills.first { it.id == "6.RP.A.1.ratio-language" }
        var opened = false

        composeTestRule.setContent {
            AxiomTheme {
                SubSkillLessonScreen(
                    standard = standard,
                    subSkill = skill,
                    onBack = {},
                    onLessonOpened = { opened = true }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("subskill_lesson_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_explanation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("why_it_matters").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("watch_out").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_visual_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("worked_example").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("reveal_next_step").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("recap").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_sets_header").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_set_basic").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_set_medium").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_set_hard").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("try_new_set").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Practice (does not change your mastery score)", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.waitForIdle()
        assertEquals(true, opened)
    }

    @Test
    fun lockedSubSkillLessonShowsBuildsOnLinks() {
        val standard = catalog.standardsByCode.getValue("6.RP.A.3")
        val skill = standard.subSkills.first { it.id == "6.RP.A.3d.convert-units" }
        var opened: String? = null
        composeTestRule.setContent {
            AxiomTheme {
                SubSkillLessonScreen(
                    standard = standard,
                    subSkill = skill,
                    onBack = {},
                    onLessonOpened = {},
                    allProgress = emptyMap(),
                    onOpenStandard = { opened = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("builds_on_note").assertIsDisplayed()
        composeTestRule.onNodeWithTag("builds_on_link_6.NS.A.1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("builds_on_link_6.NS.B.3").performClick()
        composeTestRule.waitForIdle()
        assertEquals("6.NS.B.3", opened)
    }

    @Test
    fun openSubSkillLessonHasNoBuildsOnNoteAndNoOffTopicGraph() {
        val standard = catalog.standardsByCode.getValue("6.SP.A.1")
        val skill = standard.subSkills.first()
        composeTestRule.setContent {
            AxiomTheme {
                SubSkillLessonScreen(standard = standard, subSkill = skill, onBack = {}, onLessonOpened = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_explanation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("builds_on_note").assertDoesNotExist()
        composeTestRule.onNodeWithTag("lesson_visual_canvas").assertDoesNotExist()
    }
}
