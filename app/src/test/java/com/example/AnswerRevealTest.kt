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
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.math.PreSubmitCopy
import com.example.domain.model.DailyProblemState
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import com.example.ui.viewmodel.MathProblemUiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AnswerRevealTest {

    private val catalog = RpMasteryCatalogSupport.load()

    private fun numeric(prompt: String, formula: String, answer: String, hint: String, vararg steps: String) = MathProblem(
        id = "t", tier = MathTier.GRADE_6_CCSSM, topicTag = "[6.G.A.1] Area", prompt = prompt,
        formulaDisplay = formula, inputType = ProblemInputType.NUMERIC, correctAnswer = answer,
        acceptedAliases = listOf("$answer m^2"), hint = hint, solutionSteps = steps.toList()
    )

    @Test
    fun parallelogramWorkedFormulaIsALeakAndSanitizeHidesIt() {
        val raw = numeric(
            "A parallelogram has base 11 m and perpendicular height 4 m. What is its area?",
            "11×4=44",
            "44",
            "A parallelogram has the same area as a rectangle with that base and height.",
            "Area = base × height.", "11 × 4 = 44.", "The area is 44 square meters."
        )
        assertTrue(PreSubmitCopy.leaks(raw).any { it.field == "formulaDisplay" && it.detail.contains("44") })
        assertTrue(PreSubmitCopy.safeFormula(raw).isEmpty())
        assertTrue(PreSubmitCopy.safeHint(raw).contains("base and height"))
        assertFalse(PreSubmitCopy.safeHint(raw).contains("44"))
        val clean = PreSubmitCopy.sanitized(raw)
        assertTrue(PreSubmitCopy.leaks(clean).isEmpty())
        assertTrue(clean.formulaDisplay.isEmpty())
        assertTrue(clean.solutionSteps.any { it.contains("11×4=44") })
    }

    @Test
    fun generalFormulaAndStrategyHintAreKept() {
        val p = numeric(
            "A parallelogram has base 11 m and perpendicular height 4 m. What is its area?",
            "A = b × h",
            "44",
            "Area = base × height.",
            "11 × 4 = 44."
        )
        assertTrue(PreSubmitCopy.leaks(p).isEmpty())
        assertTrue(PreSubmitCopy.safeFormula(p) == "A = b × h")
        assertTrue(PreSubmitCopy.safeHint(p) == "Area = base × height.")
    }

    @Test
    fun givenEquationIsNotALeakJustBecauseAConstantMatchesTheAnswer() {
        val p = numeric(
            "Solve the 2×2 system for (x, y), then compute 2x + y.",
            "2x + 3y = 9\n3x − 2y = 7",
            "7",
            "Scale the equations to eliminate a variable."
        )
        assertTrue("false positive: ${PreSubmitCopy.leaks(p)}", PreSubmitCopy.leaks(p).isEmpty())
        assertTrue(PreSubmitCopy.safeFormula(p).contains("3x"))
    }

    @Test
    fun hintSentencesThatStateTheResultAreDropped() {
        val p = numeric(
            "A sample of size n = 16 has mean 44 and std dev 8. What is the t statistic for μ = 40?",
            "t = (x̄ − μ) / (s / √n)",
            "2",
            "Compute standard error s / √16 = 8 / 4 = 2, then divide (x̄ − μ) by the standard error."
        )
        val hint = PreSubmitCopy.safeHint(p)
        assertFalse(hint.contains("= 2"))
        assertTrue(PreSubmitCopy.safeFormula(p).startsWith("t ="))
    }

    @Test
    fun everyGeneratorsPreSubmitCopyHidesTheAnswer() {
        val rawLeaking = linkedSetOf<String>()
        val still = linkedMapOf<String, String>()
        var checked = 0
        MathAudit.allProblems(catalog, 1L..12L).forEach { (key, p) ->
            checked++
            // p is already sanitized by the public generators; it must not leak.
            val leaks = PreSubmitCopy.leaks(p)
            if (leaks.isNotEmpty()) still[key] = leaks.first().let { "${it.field}: ${it.detail} | ${p.prompt.take(80)}" }
        }
        still.forEach { (k, v) -> println("REVEALFAIL $k :: $v") }
        println("REVEALAUDIT checked=$checked failing=${still.size}")
        assertTrue("$checked problems audited; ${still.size} still reveal the answer before submit", still.isEmpty())
    }

    @Test
    fun generatedSpecialQuadsDoesNotPutTheAreaInTheFormula() {
        val triangle = catalog.standards.flatMap { s -> s.subSkills.map { s to it } }.first { it.second.id.endsWith("special-quads") }
        val seen = mutableSetOf<String>()
        for (d in com.example.domain.mastery.MasteryDifficulty.entries) for (seed in 1L..80L) {
            val p = com.example.domain.mastery.RpMasteryGenerators.generate(
                triangle.first, triangle.second, d,
                com.example.domain.mastery.MasteryItemKind.entries.first(),
                kotlin.random.Random(seed), "t"
            )
            if (p.inputType != ProblemInputType.NUMERIC) continue
            val m = Regex("""base (\d+) m and perpendicular height (\d+) m""").find(p.prompt) ?: continue
            val (b, h) = m.destructured
            val area = (b.toInt() * h.toInt()).toString()
            seen += area
            assertFalse("formula ${p.formulaDisplay} leaked $area", p.formulaDisplay.contains(area))
            assertFalse("hint leaked $area", p.hint.contains(area))
            assertTrue(PreSubmitCopy.leaks(p).isEmpty())
            if (b == "11" && h == "4") {
                assertFalse(p.formulaDisplay.contains("11×4"))
            }
        }
        assertTrue(seen.isNotEmpty())
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AnswerRevealUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun parallelogram(): MathProblem = MathProblem(
        id = "quad",
        tier = MathTier.GRADE_6_CCSSM,
        topicTag = "[6.G.A.1] Area of special quadrilaterals",
        prompt = "A parallelogram has base 11 m and perpendicular height 4 m. What is its area?",
        formulaDisplay = "11×4=44",
        inputType = ProblemInputType.NUMERIC,
        correctAnswer = "44",
        acceptedAliases = listOf("44 m^2"),
        hint = "A parallelogram has the same area as a rectangle with that base and height.",
        solutionSteps = listOf("Area = base × height.", "11 × 4 = 44.", "The area is 44 square meters.")
    )

    @Test
    fun preSubmitScreenDoesNotShowTheWorkedSolution() {
        val problem = parallelogram()
        var submitted by mutableStateOf(false)
        var showHint by mutableStateOf(false)
        var draft by mutableStateOf("")

        composeTestRule.setContent {
            AxiomTheme {
                TodayScreen(
                    uiState = AxiomUiState(isLoading = false, currentTier = MathTier.GRADE_6_CCSSM),
                    problemUiState = MathProblemUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        dailyProblems = listOf(
                            DailyProblemState(index = 0, problem = problem, isSubmitted = submitted, userAnswer = if (submitted) "44" else null, isCorrect = submitted)
                        ),
                        selectedProblemIndex = 0,
                        draftInput = draft,
                        showHintForCurrent = showHint
                    ),
                    onSelectProblem = {},
                    onDraftChange = { draft = it },
                    onSelectChoice = {},
                    onToggleHint = { showHint = !showHint },
                    onSubmitAnswer = { submitted = true; showHint = false },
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

        composeTestRule.onNodeWithText("A parallelogram has base 11 m and perpendicular height 4 m. What is its area?").assertExists()
        composeTestRule.onNodeWithText("11×4=44", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("11 × 4 = 44.", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithTag("problem_formula_box").assertDoesNotExist()

        composeTestRule.onNodeWithTag("toggle_hint_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("A parallelogram has the same area as a rectangle with that base and height.").performScrollTo().assertExists()
        composeTestRule.onNodeWithText("11×4=44", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("The area is 44 square meters.", substring = true).assertDoesNotExist()

        draft = "44"
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("submit_answer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("DERIVATION").performScrollTo().assertExists()
        composeTestRule.onNodeWithText("11 × 4 = 44.", substring = true).assertExists()
    }
}
