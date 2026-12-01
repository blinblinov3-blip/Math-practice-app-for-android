package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.DailyProblemState
import com.example.domain.model.MathTier
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import com.example.ui.viewmodel.MathProblemUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScenarioProblemUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun scenarioProblemsHideFormulaUntilHintOrSubmissionAndRenderSixStepNavigation() {
        val tier = MathTier.GRADE_7_CCSSM
        val dailyProblems = CurriculumRepository.generateDailyProblems(
            tier = tier,
            epochDay = 20480L,
            consecutiveCorrect = 2
        )
        var slots by mutableStateOf(
            dailyProblems.mapIndexed { idx, problem ->
                DailyProblemState(index = idx, problem = problem)
            }
        )
        var selectedIndex by mutableIntStateOf(4) // 5th problem (real-world scenario)
        var showHint by mutableStateOf(false)
        var draft by mutableStateOf("")

        composeTestRule.setContent {
            AxiomTheme {
                TodayScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = tier,
                        activeLesson = LessonCatalog.lessonForTier(tier),
                        lessonNeedsAttention = false
                    ),
                    problemUiState = MathProblemUiState(
                        isLoading = false,
                        currentTier = tier,
                        consecutiveCorrect = 2,
                        dailyProblems = slots,
                        selectedProblemIndex = selectedIndex,
                        draftInput = draft,
                        showHintForCurrent = showHint
                    ),
                    onSelectProblem = { selectedIndex = it },
                    onDraftChange = { draft = it },
                    onSelectChoice = {},
                    onToggleHint = { showHint = !showHint },
                    onSubmitAnswer = { answer ->
                        slots = slots.map { slot ->
                            if (slot.index == selectedIndex) {
                                slot.copy(
                                    userAnswer = answer,
                                    isSubmitted = true,
                                    isCorrect = CurriculumRepository.isAnswerCorrect(slot.problem, answer)
                                )
                            } else {
                                slot
                            }
                        }
                        showHint = false
                    },
                    onNextProblem = {},
                    onOpenLesson = {},
                    onStartBonus = {},
                    onExitBonus = {},
                    onDismissPromotion = {},
                    onOpenSettings = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // All 6 daily step indicators render
        for (idx in 0..5) {
            composeTestRule.onNodeWithTag("problem_step_$idx").assertExists()
        }

        // Scenario problem displays domain badge and pure text without pre-extracted formula box
        composeTestRule.onNodeWithTag("scenario_domain_badge").assertExists()
        composeTestRule.onNodeWithTag("complexity_badge").assertExists()
        composeTestRule.onNodeWithTag("problem_formula_box").assertDoesNotExist()
        composeTestRule.onNodeWithTag("hint_extracted_formula").assertDoesNotExist()

        // Toggling optional hint reveals the extracted model formula
        composeTestRule.onNodeWithTag("toggle_hint_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hint_extracted_formula")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(slots[4].problem.formulaDisplay)

        // Submitting correct answer reveals the extracted model and derivation steps
        composeTestRule.onNodeWithTag("numeric_answer_input")
            .performScrollTo()
        draft = slots[4].problem.correctAnswer
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("submit_answer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("submitted_extracted_formula")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(slots[4].problem.formulaDisplay)
        composeTestRule.onNodeWithText("DERIVATION").assertExists()
    }
}
