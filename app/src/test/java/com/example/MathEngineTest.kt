package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.math.Rational
import com.example.domain.math.engine.DefaultAnswerChecker
import com.example.domain.math.engine.ExactRationalEngine
import com.example.domain.math.engine.MathExpr
import com.example.domain.math.engine.MathEngine
import com.example.domain.math.engine.SymbolicInput
import com.example.domain.math.engine.SymjaEngine
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** The pluggable math engines: the exact DSL, the exact fallback, and Symja behind the same interface. */
class MathEngineTest {

    companion object {
        private val symja = SymjaEngine()

        @BeforeClass @JvmStatic
        fun startSymja() {
            assertTrue("Symja should start: ${symja.startupError}", symja.awaitReady(60_000))
        }
    }

    private fun problem(prompt: String, answer: String, aliases: List<String> = emptyList()) = MathProblem(
        id = "e", tier = MathTier.entries.first(), topicTag = "t", prompt = prompt, formulaDisplay = "",
        inputType = ProblemInputType.NUMERIC, correctAnswer = answer, acceptedAliases = aliases, hint = "", solutionSteps = emptyList()
    )

    private val withSymja = DefaultAnswerChecker(symbolic = { symja })
    private val exactOnly = DefaultAnswerChecker(symbolic = { null })
    private val checkers = listOf("symja" to withSymja, "exact" to exactOnly)

    @Test
    fun dslEvaluatesExactly() {
        assertEquals(Rational.of(35, 2), MathExpr.eval("1/2 * b * h", mapOf("b" to Rational.of(7), "h" to Rational.of(5))))
        assertEquals(Rational.of(1), MathExpr.eval("a % 3 == 1 && gcd(a, 6) == 1", mapOf("a" to Rational.of(7))))
        assertEquals(Rational.of(6), MathExpr.eval("lcm(2, 3)"))
        assertEquals(Rational.of(314, 100), MathExpr.eval("round(3.14159, 2)"))
        assertEquals(Rational.of(4, 3), MathExpr.eval("sqrt(16/9)"))
        assertNull(MathExpr.eval("sqrt(2)"))
        assertNull(MathExpr.eval("1/0"))
        assertEquals(Rational.of(1, 8), MathExpr.eval("2^-3"))
    }

    @Test
    fun equivalentExpressionsAreAcceptedByEveryEngine() {
        checkers.forEach { (name, c) ->
            assertTrue("$name x(x+2)", c.isCorrect(problem("Write an equivalent expression for x² + 2x.", "x^2+2x"), "x(x+2)"))
            assertTrue("$name 2x+3", c.isCorrect(problem("Write an expression.", "2x+3"), "3 + 2x"))
            assertTrue("$name 3(n+2)", c.isCorrect(problem("Write an equivalent expression.", "3(n+2)"), "3n + 6"))
            assertTrue("$name y=3x", c.isCorrect(problem("Write an equation for the table.", "y = 3x"), "3x = y"))
            assertTrue("$name 2y=6x", c.isCorrect(problem("Write an equation for the table.", "y = 3x"), "2y = 6x"))
        }
    }

    @Test
    fun differentExpressionsAreRejectedByEveryEngine() {
        checkers.forEach { (name, c) ->
            assertFalse("$name 2x+4", c.isCorrect(problem("Write an expression.", "2x+3"), "2x+4"))
            assertFalse("$name x^2+x", c.isCorrect(problem("Write an equivalent expression.", "x^2+2x"), "x^2+x"))
            assertFalse("$name y=3x+1", c.isCorrect(problem("Write an equation.", "y = 3x"), "y = 3x + 1"))
            assertFalse("$name expression vs equation", c.isCorrect(problem("Write an equation.", "y = 3x"), "3x"))
            assertFalse("$name garbage", c.isCorrect(problem("Write an expression.", "2x+3"), "Quit()"))
            assertFalse("$name function names never reach the engine", c.isCorrect(problem("Write an expression.", "2x+3"), "Sin(x)"))
        }
    }

    @Test
    fun formRulesStillApply() {
        checkers.forEach { (name, c) ->
            val expand = problem("Expand 3(x + 2).", "3x+6")
            assertTrue("$name expanded", c.isCorrect(expand, "6 + 3x"))
            assertFalse("$name the unexpanded form is not an answer to 'expand'", c.isCorrect(expand, "3(x+2)"))
            val factor = problem("Factor 3x + 6.", "3(x+2)")
            assertTrue("$name factored", c.isCorrect(factor, "3(2+x)"))
            assertFalse("$name expanded is not factored", c.isCorrect(factor, "3x+6"))
        }
    }

    @Test
    fun numericAnswersAreUnchanged() {
        val p = problem("Find the area of a triangle with base 7 and height 5.", "17.5")
        listOf("17.5", "35/2", "17 1/2", "17.50").forEach { assertTrue(it, withSymja.isCorrect(p, it)) }
        listOf("17", "18", "x", "17.5x").forEach { assertFalse(it, withSymja.isCorrect(p, it)) }
        assertFalse(SymbolicInput.looksSymbolic("17.5"))
        assertFalse(SymbolicInput.looksSymbolic("18 cm"))
        assertFalse(SymbolicInput.looksSymbolic("5 m"))
        assertTrue(SymbolicInput.looksSymbolic("2x+3"))
        // The app's own entry point keeps grading numbers exactly whether or not the CAS is up.
        assertTrue(CurriculumRepository.isAnswerCorrect(p, "35/2"))
        assertFalse(CurriculumRepository.isAnswerCorrect(p, "17.4"))
    }

    @Test
    fun aSlowOrMissingEngineFallsBackToExact() {
        val notReady = object : MathEngine {
            override val id = "never"
            override val isReady = false
            override fun equivalent(a: SymbolicInput.Normalized, b: SymbolicInput.Normalized): Boolean? = error("not called")
        }
        val c = DefaultAnswerChecker(symbolic = { notReady })
        assertTrue(c.isCorrect(problem("Write an expression.", "x^2+2x"), "x(x+2)"))
        assertEquals("exact-rational", ExactRationalEngine.id)
    }
}
