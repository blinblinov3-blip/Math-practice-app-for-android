package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.example.domain.math.MathMarkup
import com.example.domain.math.PreSubmitCopy
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import com.example.domain.packs.GradePackRegistry
import com.example.domain.packs.GradePacks
import com.example.ui.screens.SubSkillLessonScreen
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Math markup (KaTeX source), its plain/spoken forms, answer-leak checks on it, and lesson applets. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MathMarkupTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun markupHasPlainAndSpokenForms() {
        val s = "The area is \$A = \\frac{1}{2}bh\$ square units."
        assertTrue(MathMarkup.hasMath(s))
        assertEquals("The area is A = 1/2bh square units.", MathMarkup.plain(s))
        assertTrue(MathMarkup.spoken(s).contains("1 over 2"))
        assertEquals("x^2 + √(16)", MathMarkup.latexToPlain("x^{2} + \\sqrt{16}"))
        assertEquals("No math here 3/4", MathMarkup.plain("No math here 3/4"))
        assertTrue(MathMarkup.spoken("\$x^2\$").contains("squared"))
    }

    @Test
    fun plainFormulasBecomeLatexButProseDoesNot() {
        assertEquals("A = \\frac{1}{2} \\times b \\times h", MathMarkup.formulaToLatex("A = ½ × b × h"))
        assertEquals("V = l \\times w \\times h", MathMarkup.formulaToLatex("V = l × w × h"))
        assertEquals("\\frac{a}{b} \\div \\frac{c}{d}", MathMarkup.formulaToLatex("a/b ÷ c/d"))
        assertEquals("x^{2} + 3", MathMarkup.formulaToLatex("x^2 + 3"))
        assertNull(MathMarkup.formulaToLatex("Keep the named order: first quantity to second quantity."))
        assertNull(MathMarkup.formulaToLatex("a:b"))
    }

    private fun problem(formula: String, hint: String = "") = MathProblem(
        id = "m", tier = MathTier.entries.first(), topicTag = "t",
        prompt = "A triangle has base 7 cm and height 5 cm. Find its area.", formulaDisplay = formula,
        inputType = ProblemInputType.NUMERIC, correctAnswer = "17.5", hint = hint, solutionSteps = emptyList()
    )

    @Test
    fun leakChecksReadTheRenderedMath() {
        // The worked result written in LaTeX is still caught...
        val leaking = problem("\$A = \\frac{1}{2} \\times 7 \\times 5 = 17.5\$")
        assertTrue(PreSubmitCopy.leaks(leaking).isNotEmpty())
        assertFalse(PreSubmitCopy.safeFormula(leaking).contains("17.5"))
        assertTrue(PreSubmitCopy.leaks(problem("\$A = \\frac{35}{2}\$")).isNotEmpty())
        assertTrue(PreSubmitCopy.leaks(problem("", hint = "The area is \$\\frac{35}{2}\$.")).isNotEmpty())
        // ...and the general formula is kept.
        val general = problem("\$A = \\frac{1}{2}bh\$")
        assertTrue(PreSubmitCopy.leaks(general).isEmpty())
        assertEquals(general.formulaDisplay, PreSubmitCopy.safeFormula(general))
    }

    @Test
    fun lessonsShowTheirPacksGeoGebraAppletWithAnOfflineDescription() {
        val before = GradePacks.registry
        try {
            GradePacks.registry = PackTestSupport.shipped
            val g6 = PackTestSupport.shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
            val standard = g6.standards.first { it.code == "6.G.A.1" }
            val skill = standard.subSkills.first { it.id == "6.G.A.1.triangle-area" }
            compose.setContent { AxiomTheme { SubSkillLessonScreen(standard = standard, subSkill = skill, onBack = {}, onLessonOpened = {}) } }
            compose.waitForIdle()
            compose.onNodeWithTag("geogebra_g6-triangle-area").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("geogebra_fallback_g6-triangle-area", useUnmergedTree = true).assertTextContains("half of the rectangle", substring = true)
        } finally {
            GradePacks.registry = before
        }
    }

    @Test
    fun everyGrade6AppletPointsAtARealSkillAndNeverAtAPracticeItem() {
        val g6 = PackTestSupport.shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val skills = g6.standards.flatMap { s -> s.subSkills.map { it.id } }.toSet()
        assertTrue(g6.applets.size >= 6)
        g6.applets.forEach { a ->
            assertTrue(a.id, a.subSkills.isNotEmpty() && skills.containsAll(a.subSkills))
            assertTrue(a.id, a.fallbackText.isNotBlank())
        }
        listOf("6.G.A.1.triangle-area", "6.G.A.1.special-quads", "6.G.A.1.compose-decompose", "6.G.A.4.surface-area-from-net", "6.NS.C.8.graph-all-quadrants", "6.G.A.3.plot-polygon")
            .forEach { assertTrue("applet for $it", g6.appletsFor(it).isNotEmpty()) }
    }
}
