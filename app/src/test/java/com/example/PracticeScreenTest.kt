package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.StandardLessonProgressEntity
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.ui.screens.PracticeScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import com.example.ui.viewmodel.PracticeModeType
import com.example.ui.viewmodel.StandardPracticeReview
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

    @Test
    fun byStandardModeEscalatesThreeStepsWithStepBackAndFreshVariants() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val firstMini = lesson.standardLessons.first()
        val code = firstMini.standardCode

        var mastery by mutableStateOf(0)
        var offset by mutableStateOf(0)
        var completed by mutableStateOf(false)
        var review by mutableStateOf<StandardPracticeReview?>(null)

        composeTestRule.setContent {
            val stdMap = mapOf(
                lesson.id to mapOf(
                    code to StandardLessonProgressEntity(
                        moduleId = lesson.id,
                        standardCode = code,
                        tierLevel = lesson.tier.level,
                        highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL.name,
                        masteryCount = mastery,
                        variantOffset = offset,
                        isCompleted = completed
                    )
                )
            )
            AxiomTheme {
                PracticeScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        practiceTier = MathTier.GRADE_6_CCSSM,
                        practiceLesson = lesson,
                        practiceModeType = PracticeModeType.BY_STANDARD,
                        selectedPracticeStandardCode = code,
                        standardPracticeReview = review,
                        standardProgressByModule = stdMap
                    ),
                    onSelectPracticeTier = {},
                    onSelectModeType = {},
                    onSelectStandard = {},
                    onSubmitStandardOption = { _, optIdx ->
                        val check = firstMini.activeCheck(mastery, offset)
                        val isCorrect = optIdx == check.correctIndex
                        val prev = mastery
                        val next = if (isCorrect) (prev + 1).coerceAtMost(3) else (prev - 1).coerceAtLeast(0)
                        mastery = next
                        if (!isCorrect) offset += 1
                        if (next >= 3) completed = true
                        review = StandardPracticeReview(
                            standardCode = code,
                            check = check,
                            selectedOptionIndex = optIdx,
                            wasCorrect = isCorrect,
                            previousMastery = prev,
                            resultingMastery = next,
                            isReplay = false
                        )
                    },
                    onAdvanceStandardPractice = { review = null },
                    onStartStandardReplay = {},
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

        // Step 1/3: Regular difficulty variant 0
        composeTestRule.onNodeWithTag("practice_std_difficulty_badge")
            .performScrollTo()
            .assertTextContains("Regular Difficulty")
        composeTestRule.onNodeWithText(firstMini.regularChecks[0].question).performScrollTo().assertIsDisplayed()

        val reg0Ans = firstMini.regularChecks[0].correctIndex
        composeTestRule.onNodeWithTag("practice_std_option_$reg0Ans").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+1 Mastery (1/3)").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("practice_std_next_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Step 2/3: Increased difficulty variant 0
        composeTestRule.onNodeWithTag("practice_std_difficulty_badge")
            .performScrollTo()
            .assertTextContains("Increased Difficulty")
        composeTestRule.onNodeWithText(firstMini.increasedChecks[0].question).performScrollTo().assertIsDisplayed()

        // Wrong answer steps back to 0/3 and rotates to variant 1
        val inc0Wrong = (firstMini.increasedChecks[0].correctIndex + 1) % firstMini.increasedChecks[0].options.size
        composeTestRule.onNodeWithTag("practice_std_option_$inc0Wrong").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("-1 Mastery · Stepping back to 0/3").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("practice_std_next_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Retry Regular variant 1
        composeTestRule.onNodeWithTag("practice_std_difficulty_badge")
            .performScrollTo()
            .assertTextContains("Regular Difficulty")
        composeTestRule.onNodeWithText(firstMini.regularChecks[1].question).performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("practice_std_option_${firstMini.regularChecks[1].correctIndex}")
            .performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_std_next_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Increased variant 1
        composeTestRule.onNodeWithTag("practice_std_difficulty_badge")
            .performScrollTo()
            .assertTextContains("Increased Difficulty")
        composeTestRule.onNodeWithTag("practice_std_option_${firstMini.increasedChecks[1].correctIndex}")
            .performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_std_next_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Maximum variant 1 -> 3/3 mastered
        composeTestRule.onNodeWithTag("practice_std_difficulty_badge")
            .performScrollTo()
            .assertTextContains("Maximum Difficulty")
        composeTestRule.onNodeWithTag("practice_std_option_${firstMini.maximumChecks[1].correctIndex}")
            .performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Standard complete! (3/3 Mastered)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_std_next_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("practice_std_mastered_banner").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_std_replay_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tierProgressionModeShowsDailyCompleteBannerAndNextProblemAction() {
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val bonusProblem = CurriculumRepository.generateBonusProblem(
            tier = MathTier.GRADE_6_CCSSM,
            seed = 42L,
            consecutiveCorrect = 2,
            maxLearnedTierLevel = 1
        )
        var mode by mutableStateOf(PracticeModeType.BY_STANDARD)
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
                        practiceModeType = mode,
                        practiceProgressionProblem = bonusProblem,
                        practiceProgressionSubmitted = submitted,
                        practiceProgressionSubmittedAnswer = if (submitted) bonusProblem.correctAnswer else null,
                        practiceProgressionCorrect = submitted
                    ),
                    onSelectPracticeTier = {},
                    onSelectModeType = { mode = it },
                    onSelectStandard = {},
                    onSubmitStandardOption = { _, _ -> },
                    onAdvanceStandardPractice = {},
                    onStartStandardReplay = {},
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

        composeTestRule.onNodeWithTag("practice_mode_tier_progression").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_prog_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(bonusProblem.prompt).performScrollTo().assertIsDisplayed()

        submitted = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_prog_next_button").performScrollTo().performClick()
        assertTrue(nextClicked)
    }
}
