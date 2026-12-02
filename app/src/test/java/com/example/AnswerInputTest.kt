package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import com.example.ui.components.AnswerPadHost
import com.example.ui.components.AnswerPadKeys
import com.example.ui.components.ProblemAnswerSection
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** The shared number pad / keyboard answer input. Small phone: 360 x 640 dp. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
class AnswerInputTest {

    @get:Rule
    val rule = createComposeRule()

    private val catalog = RpMasteryCatalogSupport.load()

    private val question = "A rectangle is 12 cm long and 7 cm wide. What is its area in square centimeters? Show your work on paper first, then type only the number."
    private val numeric = MathProblem(
        id = "t1", tier = com.example.domain.model.MathTier.GRADE_6_CCSSM, topicTag = "[6.G.A.1] Area", prompt = question,
        formulaDisplay = "", inputType = ProblemInputType.NUMERIC, options = emptyList(), correctAnswer = "84",
        acceptedAliases = listOf("84.0"), hint = "", solutionSteps = emptyList(),
        complexity = com.example.domain.model.ProblemComplexity.STANDARD
    )

    private var draft by mutableStateOf("")
    private var submitted by mutableStateOf(false)
    private var submittedWith: String? = null

    private fun show(fontScale: Float = 1f, problem: MathProblem = numeric) {
        draft = ""; submitted = false; submittedWith = null
        rule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                AxiomTheme {
                    AnswerPadHost(Modifier.fillMaxSize()) {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            Text("Screen title", modifier = Modifier.testTag("screen_title"))
                            Text(problem.prompt, modifier = Modifier.testTag("page_question"))
                            Spacer(Modifier.height(260.dp)) // hint, formula box, step dots ... push the answer box down
                            ProblemAnswerSection(
                                problem = problem, draftInput = draft, onDraftChange = { draft = it },
                                selectedChoice = null, onSelectChoice = {}, isSubmitted = submitted,
                                submittedAnswer = submittedWith, onSubmit = { submittedWith = it; submitted = true }
                            )
                            Text(if (submitted) "FEEDBACK: ${if (CurriculumRepository.isAnswerCorrect(problem, submittedWith.orEmpty())) "right" else "wrong"}" else "", modifier = Modifier.testTag("feedback"))
                            Spacer(Modifier.height(400.dp))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun key(tag: String) = rule.onNodeWithTag(tag).performClick()
    private fun openPad() { rule.onNodeWithTag("numeric_answer_input").performScrollTo().performClick(); rule.waitForIdle() }
    private fun typeOnPad(text: String) = text.forEach {
        key(when (it) { '.' -> "pad_dot"; '/' -> "pad_slash"; '%' -> "pad_percent"; '-' -> "pad_minus"; else -> "pad_key_$it" })
    }

    // ------------------------------------------------------------------ key rules (pure)

    @Test
    fun keyRules() {
        assertEquals("12", AnswerPadKeys.digit(AnswerPadKeys.digit("", '1'), '2'))
        assertEquals("1", AnswerPadKeys.backspace("12"))
        assertEquals("", AnswerPadKeys.backspace(""))
        assertEquals("-5", AnswerPadKeys.negate("5"))
        assertEquals("5", AnswerPadKeys.negate("-5"))
        assertEquals("-", AnswerPadKeys.negate(""))
        assertEquals("3/", AnswerPadKeys.fraction("3"))
        assertEquals("3/", AnswerPadKeys.fraction("3/"))
        assertEquals("", AnswerPadKeys.fraction(""))
        assertEquals("-3/", AnswerPadKeys.fraction("-3"))
        assertEquals("2.", AnswerPadKeys.decimal("2"))
        assertEquals("2.5", AnswerPadKeys.decimal("2.5"))
        assertEquals("0.", AnswerPadKeys.decimal(""))
        assertEquals("1/0.", AnswerPadKeys.decimal("1/"))
        assertEquals("1.5/2.", AnswerPadKeys.decimal("1.5/2"))
        assertEquals("25%", AnswerPadKeys.percent("25"))
        assertEquals("25%", AnswerPadKeys.percent("25%"))
        assertEquals("1".repeat(AnswerPadKeys.MAX_LENGTH), "1".repeat(40).fold("") { acc, c -> AnswerPadKeys.digit(acc, c) })
    }

    // ------------------------------------------------------------------ typing on the pad

    @Test
    fun tappingTheAnswerBoxOpensThePadNotTheKeyboard() {
        show()
        rule.onNodeWithTag("answer_dock").assertDoesNotExist()
        openPad()
        rule.onNodeWithTag("answer_dock").assertIsDisplayed()
        rule.onNodeWithTag("number_pad").assertIsDisplayed()
        rule.onNodeWithTag("kb_answer_field").assertDoesNotExist() // no text field, so no system keyboard
        rule.onNodeWithTag("answer_caret").assertExists()
    }

    @Test
    fun padTypesBacksUpClearsAndHandlesNegativesFractionsAndDecimals() {
        show()
        openPad()
        typeOnPad("84")
        assertEquals("84", draft)
        rule.onNodeWithTag("pad_answer_value", useUnmergedTree = true).assertTextEquals("84")
        rule.onNodeWithTag("numeric_answer_input_value", useUnmergedTree = true).assertTextEquals("84")
        key("pad_back"); assertEquals("8", draft)
        key("pad_clear"); assertEquals("", draft)
        typeOnPad("5"); key("pad_minus"); assertEquals("-5", draft)
        key("pad_minus"); assertEquals("5", draft)
        key("pad_clear"); typeOnPad("3/4"); assertEquals("3/4", draft)
        key("pad_slash"); assertEquals("3/4", draft) // a second slash is ignored
        key("pad_clear"); typeOnPad("2.5"); assertEquals("2.5", draft)
        key("pad_dot"); assertEquals("2.5", draft)
        key("pad_clear"); typeOnPad("-3/4"); assertEquals("-3/4", draft)
        key("pad_clear"); typeOnPad("25%"); assertEquals("25%", draft)
    }

    @Test
    fun checkIsDisabledUntilThereIsAnAnswerAndSubmitsFromThePadWithFeedbackVisible() {
        show()
        openPad()
        rule.onNodeWithTag("pad_check").assertIsNotEnabled()
        typeOnPad("84")
        rule.onNodeWithTag("pad_check").assertIsEnabled().performClick()
        rule.waitForIdle()
        assertEquals("84", submittedWith)
        // The pad steps aside so the feedback is on screen.
        rule.onNodeWithTag("answer_dock").assertDoesNotExist()
        rule.onNodeWithTag("feedback").performScrollTo().assertIsDisplayed().assertTextEquals("FEEDBACK: right")
    }

    // ------------------------------------------------------------------ keyboard switch

    @Test
    fun abcSwitchesToTheKeyboardAnd123SwitchesBackKeepingTheText() {
        show()
        openPad()
        typeOnPad("7")
        key("pad_abc"); rule.waitForIdle()
        rule.onNodeWithTag("number_pad").assertDoesNotExist()
        rule.onNodeWithTag("kb_answer_field").assertIsDisplayed()
        rule.onNodeWithTag("pad_question").assertIsDisplayed()
        rule.onNodeWithTag("kb_answer_field").performTextInput("2x")
        assertEquals("72x", draft)
        rule.onNodeWithTag("pad_123").assertIsDisplayed().performClick(); rule.waitForIdle()
        rule.onNodeWithTag("kb_answer_field").assertDoesNotExist()
        rule.onNodeWithTag("number_pad").assertIsDisplayed()
        rule.onNodeWithTag("pad_answer_value", useUnmergedTree = true).assertTextEquals("72x")
        // Keyboard mode can submit too.
        key("pad_abc"); rule.waitForIdle()
        rule.onNodeWithTag("pad_check").assertIsEnabled().performClick(); rule.waitForIdle()
        assertEquals("72x", submittedWith)
    }

    @Test
    fun theChoiceIsRememberedPerQuestionOnly() {
        // A problem whose answer cannot be typed on the pad opens on the keyboard; others default to the pad.
        val letters = numeric.copy(id = "t2", correctAnswer = "2x + 1", acceptedAliases = emptyList())
        assertTrue(AnswerPadKeys.needsKeyboard(letters))
        assertFalse(AnswerPadKeys.needsKeyboard(numeric))
        show(problem = letters)
        openPad()
        rule.onNodeWithTag("kb_answer_field").assertExists()
        rule.onNodeWithTag("pad_123").performClick()
        rule.onNodeWithTag("number_pad").assertExists()
    }

    @Test
    fun hideClosesThePad() {
        show()
        openPad()
        key("pad_hide"); rule.waitForIdle()
        rule.onNodeWithTag("answer_dock").assertDoesNotExist()
        openPad()
        rule.onNodeWithTag("answer_dock").assertExists()
    }

    // ------------------------------------------------------------------ the question stays on screen

    private fun assertDisplayed(tag: String) {
        try { rule.onNodeWithTag(tag).assertIsDisplayed() } catch (e: AssertionError) {
            val b = rule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            val root = rule.onRoot().fetchSemanticsNode().boundsInRoot
            throw AssertionError("'$tag' not displayed: bounds=$b root=$root", e)
        }
    }

    private fun assertEverythingNeededIsVisible() {
        listOf("answer_dock", "pad_question", "pad_answer_line", "pad_check", "pad_key_0").forEach(::assertDisplayed)
    }

    @Test
    fun theQuestionAndAnswerStayVisibleWhileThePadIsOpenOnASmallScreen() {
        show()
        // Even though the page's own question has scrolled off, the pinned header shows it.
        openPad()
        assertEverythingNeededIsVisible()
        assertDisplayed("numeric_answer_input") // the box is scrolled into view too
        typeOnPad("84")
        assertEverythingNeededIsVisible()
    }

    @Test
    fun theQuestionAndAnswerStayVisibleAtLargeFontScale() {
        show(fontScale = 2f)
        openPad()
        assertEverythingNeededIsVisible()
        key("pad_abc"); rule.waitForIdle()
        rule.onNodeWithTag("pad_question").assertIsDisplayed()
        rule.onNodeWithTag("kb_answer_field").assertIsDisplayed()
        rule.onNodeWithTag("pad_check").assertIsDisplayed()
    }

    // ------------------------------------------------------------------ pad answers are graded like typed ones

    @Test
    fun padEnteredAnswersAreGradedExactlyLikeTypedOnes() {
        fun padSequence(answer: String): String =
            answer.fold("") { acc, c ->
                when (c) {
                    in '0'..'9' -> AnswerPadKeys.digit(acc, c)
                    '.' -> AnswerPadKeys.decimal(acc)
                    '/' -> AnswerPadKeys.fraction(acc)
                    '%' -> AnswerPadKeys.percent(acc)
                    '-' -> AnswerPadKeys.negate(acc)
                    else -> acc
                }
            }
        var checked = 0
        val needKeyboard = mutableListOf<String>()
        catalog.standards.forEach { s ->
            s.subSkills.forEach { k ->
                MasteryDifficulty.entries.forEach { d ->
                    MasteryItemKind.entries.forEach { kind ->
                        for (seed in 1L..6L) {
                            val p = RpMasteryGenerators.generate(s, k, d, kind, Random(seed), "g")
                            if (p.inputType != ProblemInputType.NUMERIC) continue
                            if (AnswerPadKeys.needsKeyboard(p)) { needKeyboard += "${k.id}: ${p.correctAnswer}"; continue }
                            val typeable = (listOf(p.correctAnswer) + p.acceptedAliases).first { a ->
                                !AnswerPadKeys.needsKeyboard(p.copy(correctAnswer = a, acceptedAliases = emptyList()))
                            }
                            val viaPad = padSequence(typeable)
                            assertEquals("pad cannot reproduce $typeable", typeable, viaPad)
                            assertEquals(
                                "${k.id}: pad '$viaPad' vs typed '$typeable'",
                                CurriculumRepository.isAnswerCorrect(p, typeable),
                                CurriculumRepository.isAnswerCorrect(p, viaPad)
                            )
                            assertTrue("${k.id}: '$viaPad' should be accepted", CurriculumRepository.isAnswerCorrect(p, viaPad))
                            checked++
                        }
                    }
                }
            }
        }
        assertTrue("checked $checked numeric problems", checked > 500)
        assertTrue("every shipped numeric answer can be typed on the pad, but not: $needKeyboard", needKeyboard.isEmpty())
    }
}
