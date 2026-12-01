package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.ui.screens.PracticeScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PracticeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val curriculum: MasteryCurriculum by lazy { RpMasteryCatalogSupport.load() }

    @Test
    fun byStandardModeIsRemovedFromPracticeTab() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        composeTestRule.setContent {
            AxiomTheme {
                PracticeScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        practiceTier = MathTier.GRADE_6_CCSSM,
                        practiceLesson = lesson
                    ),
                    onSelectPracticeTier = {},
                    onUpdateProgressionDraft = {},
                    onSelectProgressionChoice = {},
                    onToggleProgressionHint = {},
                    onSubmitProgressionAnswer = {},
                    onNextProgressionProblem = {},
                    onGoToDailyProblems = {},
                    onOpenLesson = {},
                    onDismissPromotion = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_mode_by_standard").assertDoesNotExist()
        composeTestRule.onNodeWithText("By Standard").assertDoesNotExist()
        composeTestRule.onNodeWithTag("practice_tier_pill_1").assertIsDisplayed()
    }

    @Test
    fun tierProgressionShowsSkillStepLabelAndNextProblemAction() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val problem = MasteryTargetedProblems.generateProgression(
            tier = MathTier.GRADE_6_CCSSM,
            lesson = lesson,
            curriculum = curriculum,
            masteryProgress = emptyMap(),
            nonPilotProgress = emptyMap(),
            todayEpochDay = 42L,
            seed = 42L
        )!!
        val label = MasteryTargetedProblems.skillStepLabel(problem.masteryMeta)!!
        var submitted by mutableStateOf(false)
        var nextClicked = false

        composeTestRule.setContent {
            AxiomTheme {
                PracticeScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        practiceTier = MathTier.GRADE_6_CCSSM,
                        practiceLesson = lesson,
                        dailyCompleted = true,
                        practiceProgressionProblem = problem,
                        practiceProgressionSubmitted = submitted,
                        practiceProgressionSubmittedAnswer = if (submitted) problem.correctAnswer else null,
                        practiceProgressionCorrect = submitted
                    ),
                    onSelectPracticeTier = {},
                    onUpdateProgressionDraft = {},
                    onSelectProgressionChoice = {},
                    onToggleProgressionHint = {},
                    onSubmitProgressionAnswer = { submitted = true },
                    onNextProgressionProblem = { nextClicked = true },
                    onGoToDailyProblems = {},
                    onOpenLesson = {},
                    onDismissPromotion = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_daily_complete_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_prog_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_prog_skill_label").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(label, substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText(problem.prompt).performScrollTo().assertIsDisplayed()

        submitted = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_prog_next_button").performScrollTo().performClick()
        assertTrue(nextClicked)
    }

    @Test
    fun grade7StaysLockedUntilGrade6IsComplete() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        var selected: MathTier? = null
        composeTestRule.setContent {
            AxiomTheme {
                PracticeScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        practiceTier = MathTier.GRADE_6_CCSSM,
                        practiceLesson = lesson,
                        grade6Complete = false
                    ),
                    onSelectPracticeTier = { selected = it },
                    onUpdateProgressionDraft = {},
                    onSelectProgressionChoice = {},
                    onToggleProgressionHint = {},
                    onSubmitProgressionAnswer = {},
                    onNextProgressionProblem = {},
                    onGoToDailyProblems = {},
                    onOpenLesson = {},
                    onDismissPromotion = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_tier_pill_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Grade 7 · Locked").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_tier_locked_2", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_grade6_lock_message").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Master Grade 6 to unlock").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Grade 7 · Locked").performClick()
        assertTrue(selected == null)
    }

}
