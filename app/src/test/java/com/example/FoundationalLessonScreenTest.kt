package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.ui.screens.FoundationalLessonScreen
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FoundationalLessonScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun displaysFoundationalAxiomsNctmPracticesAmteMisconceptionsAndCompletesReview() {
        val foundation = FoundationalLessonsCatalog.modules.first()
        var completed = false

        composeTestRule.setContent {
            AxiomTheme {
                FoundationalLessonScreen(
                    foundation = foundation,
                    onCompleteReview = { completed = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("foundation_pillar_badge")
            .assertIsDisplayed()
            .assertTextContains("PILLAR 1", substring = true)
        composeTestRule.onNodeWithTag("foundation_standard_badge")
            .assertIsDisplayed()
            .assertTextContains(foundation.standardTag)
        composeTestRule.onNodeWithTag("foundation_offline_badge")
            .assertIsDisplayed()
            .assertTextContains("Offline Ready")
        composeTestRule.onNodeWithText(foundation.title).assertIsDisplayed()
        composeTestRule.onNodeWithTag("foundation_formula_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("foundation_intuition_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_formal_theory_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("FORMAL THEORY & AXIOMS (AMTE C.1.1)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_nctm_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("NCTM PRINCIPLES & TEACHING PRACTICES").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_amte_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("AMTE SPTM · PROGRESSIONS & MISCONCEPTIONS (C.1.4, C.3.1)").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("foundation_worked_example_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(foundation.workedExample.conclusion).performScrollTo().assertIsDisplayed()

        // No quiz controls inside foundational theory lessons
        composeTestRule.onNodeWithTag("lesson_check_option_0").assertDoesNotExist()

        composeTestRule.onNodeWithTag("complete_foundation_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }
}
