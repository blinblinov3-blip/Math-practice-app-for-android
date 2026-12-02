package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.math.AnswerGrader
import com.example.domain.math.ExactExpr
import com.example.domain.math.Rational
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerGraderTest {

    private fun numeric(prompt: String, answer: String, vararg aliases: String) = MathProblem(
        id = "t", tier = MathTier.GRADE_6_CCSSM, topicTag = "t", prompt = prompt, formulaDisplay = "",
        inputType = ProblemInputType.NUMERIC, correctAnswer = answer, acceptedAliases = aliases.toList(),
        hint = "", solutionSteps = emptyList()
    )

    private fun ok(p: MathProblem, vararg inputs: String) = inputs.forEach { assertTrue("'$it' should be correct for ${p.prompt}", AnswerGrader.isCorrect(p, it)) }
    private fun bad(p: MathProblem, vararg inputs: String) = inputs.forEach { assertFalse("'$it' should be wrong for ${p.prompt}", AnswerGrader.isCorrect(p, it)) }

    @Test
    fun legsSevenAndFiveGiveSeventeenPointFive() {
        val p = numeric("A right triangle has legs 7 cm and 5 cm. What is its area in square centimeters?", "17.5")
        ok(p, "17.5", "17.50", "17.500", "35/2", "17 1/2", "17.5 cm²", "17.5 cm^2", "17.5cm2".replace("cm2", " cm"), "17.5 square cm", " 17.5 ", "+17.5", "035/2".replace("035", "35"))
        bad(p, "17", "18", "17.4", "17.51", "35", "17.5x", "")
    }

    @Test
    fun equivalentFormsOfFractionsDecimalsAndNegatives() {
        val p = numeric("Compute 3/4 + 1/2.", "5/4")
        ok(p, "5/4", "1.25", "1 1/4", "10/8", "1.250", "125/100")
        bad(p, "1.24", "1.3", "5/3", "1 1/2")
        val n = numeric("Compute 2 − 7.", "-5")
        ok(n, "-5", "−5", "-5.0", "-10/2")
        bad(n, "5", "-4.99")
        val money = numeric("What is the total in dollars?", "19.8", "19.80", "\$19.80")
        ok(money, "19.8", "19.80", "\$19.8", "\$19.80", "19.8 dollars")
        bad(money, "19.79", "19.9")
        val pct = numeric("What is the percent error?", "7.5")
        ok(pct, "7.5", "7.5%", "7.50 %")
    }

    @Test
    fun nonTerminatingAnswersAreExactUnlessTheQuestionAsksToRound() {
        val third = numeric("What is the unit rate? Give an exact fraction or round to the nearest hundredth.", "2/3")
        ok(third, "2/3", "4/6", "0.67")
        bad(third, "0.6", "0.667", "0.66", "0.7")
        val tenth = numeric("Round to the nearest tenth. What is 10 ÷ 3?", "3.3")
        ok(tenth, "3.3", "3.30", "33/10")
        bad(tenth, "3.33", "3", "3.4")
        val exactOnly = numeric("What is 1 ÷ 3 as a fraction?", "1/3")
        ok(exactOnly, "1/3", "2/6")
        bad(exactOnly, "0.33", "0.3333", "0.333333")
    }

    @Test
    fun approximateQuestionsAllowHalfAUnitInTheLastPlace() {
        val p = numeric("Approximately how many metres is that?", "3.14")
        ok(p, "3.14", "3.141", "3.145")
        bad(p, "3.2", "3.1", "3.15")
    }

    @Test
    fun simplestFormQuestionsRejectUnreducedFractions() {
        val p = numeric("Write 6/8 in simplest form.", "3/4")
        ok(p, "3/4", "0.75")
        bad(p, "6/8", "12/16", "0.7")
    }

    @Test
    fun wordsAreNotMistakenForUnits() {
        val p = numeric("Solve 2x = 10.", "5")
        ok(p, "5", "x = 5", "x=5", "5.0")
        bad(p, "5x", "5y", "five")
    }

    @Test
    fun exactEvaluatorHandlesFractionsAndPrecedence() {
        assertEquals(Rational.of(1, 18), ExactExpr.eval("1/3 ÷ 1/6")?.let { Rational.ONE / it }?.let { Rational.ONE / it }?.let { it / Rational.of(36) })
        assertEquals(Rational.of(2), ExactExpr.eval("1/3 ÷ 1/6"))
        assertEquals(Rational.of(35, 2), ExactExpr.eval("(1/2)×7×5"))
        assertEquals(Rational.of(42), ExactExpr.eval("4 × 3^2 + 6"))
        assertEquals(Rational.of(1, 8), ExactExpr.eval("(1/2)^3"))
        assertEquals("17.5", Rational.of(35, 2).toAnswerString())
        assertEquals("2/3", Rational.of(2, 3).toAnswerString())
        assertEquals(Rational.of(333, 100), Rational.of(10, 3).roundTo(2))
    }

    @Test
    fun theLessonPracticeGraderIsTheExactOne() {
        val p = numeric("What is 7 × 5 ÷ 2?", "17.5")
        assertTrue(CurriculumRepository.isAnswerCorrect(p, "17.5"))
        assertTrue(CurriculumRepository.isAnswerCorrect(p, "35/2"))
        assertFalse(CurriculumRepository.isAnswerCorrect(p, "17"))
    }
}
