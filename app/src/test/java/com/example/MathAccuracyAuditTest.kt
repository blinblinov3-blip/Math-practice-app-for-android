package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.math.Rational
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Exact-math audit of every generator in every grade (mastery catalogs and the older daily/scenario sets). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MathAccuracyAuditTest {

    private val catalog = RpMasteryCatalogSupport.load()

    @Test
    fun everyGeneratorsWrittenArithmeticAndRoundingIsExact() {
        val byKey = linkedMapOf<String, MutableSet<String>>()
        var checked = 0
        MathAudit.allProblems(catalog).forEach { (key, p) ->
            checked++
            MathAudit.problemsIn(p).forEach { byKey.getOrPut(key) { linkedSetOf() }.add(it + "  | " + p.prompt.take(110)) }
        }
        byKey.forEach { (k, v) -> println("MATHFAIL $k :: ${v.first().replace("\n", " ")} (+${v.size - 1} more)") }
        println("MATHAUDIT checked=$checked failingGenerators=${byKey.size}")
        assertTrue("$checked problems audited; ${byKey.size} generators have math problems (see MATHFAIL)", byKey.isEmpty())
    }

    @Test
    fun everyAnswerIsGradedExactlyAndEquivalentFormsAreAccepted() {
        val failures = linkedMapOf<String, String>()
        var checked = 0
        MathAudit.allProblems(catalog, 1L..15L).filter { it.problem.inputType == com.example.domain.model.ProblemInputType.NUMERIC }.forEach { (key, p) ->
            val value = MathAudit.numericAnswer(p.correctAnswer) ?: return@forEach
            val asked = com.example.domain.math.AnswerGrader.askedPlaces(p.prompt)
            val vague = asked == null && com.example.domain.math.AnswerGrader.roundingWords.containsMatchIn(p.prompt)
            checked++
            fun check(input: String, expected: Boolean, why: String) {
                if (CurriculumRepository.isAnswerCorrect(p, input) != expected) failures.getOrPut(key) { "$why: '$input' for '${p.prompt.take(90)}' (answer ${p.correctAnswer})" }
            }
            check(p.correctAnswer, true, "stored answer rejected")
            p.acceptedAliases.forEach { check(it, true, "alias rejected") }
            check(value.toAnswerString(), true, "exact form rejected")
            check(value.toString(), true, "fraction form rejected")
            val places = value.decimalPlaces
            if (places != null) {
                check(value.toBigDecimal().setScale(places + 2).toPlainString(), true, "trailing zeros rejected")
                if (!p.correctAnswer.trim().startsWith("\$")) check(p.correctAnswer.trim() + " cm", p.correctAnswer.any { it.isDigit() }, "unit suffix")
            }
            if (!vague && p.correctAnswer.trim().endsWith("%").not()) {
                val step = if (asked != null) Rational.of(1, Math.pow(10.0, asked.toDouble()).toLong()) else Rational.of(1, 100)
                check((value + step).toAnswerString(), false, "wrong answer accepted")
                check((value - step).toAnswerString(), false, "wrong answer accepted")
            }
        }
        failures.forEach { (k, v) -> println("GRADEFAIL $k :: $v") }
        assertTrue("$checked numeric problems graded; ${failures.size} generators mis-graded", failures.isEmpty())
    }

    @Test
    fun rightTriangleWithLegsSevenAndFiveIsSeventeenPointFive() {
        val triangle = catalog.standards.flatMap { s -> s.subSkills.map { s to it } }.first { it.second.id.endsWith("triangle-area") }
        val seen = mutableSetOf<Pair<Int, Int>>()
        for (d in com.example.domain.mastery.MasteryDifficulty.entries) for (seed in 1L..400L) {
            val p = com.example.domain.mastery.RpMasteryGenerators.generate(triangle.first, triangle.second, d, com.example.domain.mastery.MasteryItemKind.entries.first(), kotlin.random.Random(seed), "t")
            if (p.inputType != com.example.domain.model.ProblemInputType.NUMERIC) continue
            val m = Regex("""legs (\d+) cm and (\d+) cm""").find(p.prompt) ?: continue
            val (a, b) = m.destructured
            val exact = Rational.of(a.toLong() * b.toLong(), 2)
            assertTrue("area of legs $a and $b must be ${exact.toAnswerString()}, was ${p.correctAnswer}", MathAudit.numericAnswer(p.correctAnswer) == exact)
            assertTrue(CurriculumRepository.isAnswerCorrect(p, exact.toAnswerString()))
            assertTrue(CurriculumRepository.isAnswerCorrect(p, "${exact.toAnswerString()} cm²"))
            if (a.toLong() * b.toLong() % 2 == 1L) { seen += a.toInt() to b.toInt(); assertTrue("fraction form", CurriculumRepository.isAnswerCorrect(p, "${a.toLong() * b.toLong()}/2")) }
        }
        assertTrue("odd-product triangles (like 7 and 5) were generated and graded: $seen", seen.isNotEmpty())
    }

    @Test
    fun theAuditCatchesTheOldTruncationBug() {
        val buggy = MathProblemFixtures.triangle(7, 5, answer = "17", formula = "(1/2)×7×5=17")
        assertTrue(MathAudit.problemsIn(buggy).any { it.contains("arithmetic wrong") })
        val fixed = MathProblemFixtures.triangle(7, 5, answer = "17.5", formula = "(1/2)×7×5=17.5")
        assertTrue(MathAudit.problemsIn(fixed).isEmpty())
        val unrounded = MathProblemFixtures.triangle(7, 5, answer = "3.33", formula = "10 ÷ 3 = 3.33").copy(prompt = "What is 10 ÷ 3?")
        assertTrue(MathAudit.problemsIn(unrounded).any { it.contains("does not say how to round") })
        val rounded = unrounded.copy(prompt = "What is 10 ÷ 3? Round to the nearest hundredth.")
        assertTrue(MathAudit.problemsIn(rounded).isEmpty())
    }
}

object MathProblemFixtures {
    fun triangle(a: Int, b: Int, answer: String, formula: String) = com.example.domain.model.MathProblem(
        id = "t", tier = com.example.domain.model.MathTier.GRADE_6_CCSSM, topicTag = "t",
        prompt = "A right triangle has legs $a cm and $b cm. What is its area?", formulaDisplay = formula,
        inputType = com.example.domain.model.ProblemInputType.NUMERIC, correctAnswer = answer, hint = "",
        solutionSteps = listOf(formula)
    )
}
