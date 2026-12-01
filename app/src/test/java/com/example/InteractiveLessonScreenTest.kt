package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.LessonProgressEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.domain.model.StandardChecklistTracker
import com.example.ui.screens.InteractiveLessonScreen
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InteractiveLessonScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun displaysHowToExplanationVisualExampleAndHasNoQuizzes() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val coverage = StandardChecklistTracker.computeTierCoverage(
            tier = MathTier.GRADE_6_CCSSM,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            attempts = emptyList(),
            tierProgress = null,
            requireThreeStepMastery = true
        )
        val saved = LessonProgressEntity.fromLesson(lesson, HighSchoolTrack.CCSSM_TRADITIONAL)
        var completed = false

        composeTestRule.setContent {
            AxiomTheme {
                InteractiveLessonScreen(
                    lesson = lesson,
                    isPreProblemBriefing = true,
                    onCompleteLesson = { completed = true },
                    onDismiss = {},
                    highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
                    coverage = coverage,
                    savedProgress = saved
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("lesson_standard_badge")
            .assertIsDisplayed()
            .assertTextContains(lesson.standardBadge)
        composeTestRule.onNodeWithTag("lesson_offline_badge")
            .assertIsDisplayed()
            .assertTextContains("Offline Ready")
        composeTestRule.onNodeWithText("PRE-PROBLEM BRIEFING · INTERACTIVE LESSON").assertIsDisplayed()
        composeTestRule.onNodeWithText(lesson.title).assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_formula_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_explanation_card").assertIsDisplayed()
        composeTestRule.onNodeWithText(lesson.intuition).assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_formal_theory_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("FORMAL THEORY & AXIOMS (AMTE C.1.1)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_nctm_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("NCTM PRINCIPLES & TEACHING PRACTICES").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_amte_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("AMTE SPTM · PROGRESSIONS & MISCONCEPTIONS (C.1.4, C.3.1)").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_visual_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("reset_visual_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_worked_example_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(lesson.workedExample.problem).assertIsDisplayed()
        composeTestRule.onNodeWithText(lesson.workedExample.conclusion).assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_standards_checklist_card").performScrollTo().assertIsDisplayed()

        // No practice problems or concept checkpoint quizzes remain inside the lesson
        composeTestRule.onNodeWithTag("lesson_check_option_0").assertDoesNotExist()
        composeTestRule.onNodeWithText("CONCEPT CHECKPOINT").assertDoesNotExist()

        composeTestRule.onNodeWithTag("complete_lesson_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun expandingStandardCardShowsHowToRealWorldApplicationAndReadOnlyChecklistStatus() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val saved = LessonProgressEntity.fromLesson(lesson, HighSchoolTrack.CCSSM_TRADITIONAL)
        val firstMini = lesson.standardLessons.first()
        val secondMini = lesson.standardLessons[1]
        val code1 = firstMini.standardCode
        val code2 = secondMini.standardCode

        val standardProgress = mapOf(
            code1 to StandardLessonProgressEntity(
                moduleId = lesson.id,
                standardCode = code1,
                tierLevel = lesson.tier.level,
                highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL.name,
                masteryCount = 3,
                isCompleted = true
            ),
            code2 to StandardLessonProgressEntity(
                moduleId = lesson.id,
                standardCode = code2,
                tierLevel = lesson.tier.level,
                highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL.name,
                masteryCount = 1,
                isCompleted = false
            )
        )
        val coverage = StandardChecklistTracker.computeTierCoverage(
            tier = MathTier.GRADE_6_CCSSM,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            attempts = emptyList(),
            tierProgress = null,
            completedStandardCodes = setOf(code1),
            standardProgressMap = standardProgress,
            requireThreeStepMastery = true
        )

        composeTestRule.setContent {
            AxiomTheme {
                InteractiveLessonScreen(
                    lesson = lesson,
                    isPreProblemBriefing = false,
                    onCompleteLesson = {},
                    onDismiss = {},
                    highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
                    coverage = coverage,
                    savedProgress = saved,
                    standardProgress = standardProgress
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_standards_progress_summary")
            .performScrollTo()
            .assertTextContains("1/${lesson.standardTopics.size} covered")
        composeTestRule.onNodeWithTag("standard_status_$code1")
            .performScrollTo()
            .assertTextContains("Checked · 3/3")
        composeTestRule.onNodeWithTag("standard_status_$code2")
            .performScrollTo()
            .assertTextContains("1/3")

        // Expand second standard card (6.NS) and verify how-to, real-world application, and no quiz UI
        composeTestRule.onNodeWithTag("standard_card_$code2")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("standard_content_$code2")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(secondMini.summary).assertIsDisplayed()
        composeTestRule.onNodeWithText(secondMini.keyFormula).assertIsDisplayed()
        composeTestRule.onNodeWithText("HOW TO COMPLETE IT SUCCESSFULLY").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(secondMini.miniExample.conclusion).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("standard_real_world_$code2")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(secondMini.realWorldApplication).assertIsDisplayed()
        composeTestRule.onNodeWithTag("standard_mastery_label_$code2")
            .performScrollTo()
            .assertTextContains("CHECKLIST MASTERY · 1/3")

        // Quiz controls are removed from lesson standard cards
        composeTestRule.onNodeWithTag("standard_check_${code2}_option_0").assertDoesNotExist()
        composeTestRule.onNodeWithTag("standard_difficulty_badge_$code2").assertDoesNotExist()
    }
}
