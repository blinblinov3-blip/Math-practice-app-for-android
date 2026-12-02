package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.math.ExactExpr
import com.example.domain.math.Rational
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.packs.GradePack
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

/**
 * Grade-agnostic accuracy audit shared by the tests. It never trusts a generator's stored answer:
 * every "a op b = c" written in the formula or solution steps is recomputed with exact rational
 * arithmetic, and any rounding has to be asked for in the question text.
 */
object MathAudit {

    data class Source(val key: String, val problem: MathProblem)

    /** Every problem every generator can make, across every registered grade pack (plus the test sample pack), levels and seeds. */
    fun allProblems(catalog: MasteryCurriculum, seeds: LongRange = 1L..40L): Sequence<Source> =
        allProblems(PackTestSupport.packsCovering(catalog), seeds)

    fun allProblems(packs: List<GradePack>, seeds: LongRange = 1L..40L): Sequence<Source> = sequence {
        packs.forEach { pack ->
            pack.standards.forEach { s ->
                s.subSkills.forEach { k ->
                    MasteryDifficulty.entries.forEach { d ->
                        MasteryItemKind.entries.forEach { kind ->
                            for (seed in seeds) {
                                yield(Source("${pack.id}:${k.id}/$d", pack.generate(s, k, d, kind, Random(seed * 17 + kind.ordinal), "a$seed")))
                            }
                        }
                    }
                }
            }
        }
        for (tier in MathTier.entries) {
            val tracks = if (tier.level in 4..6) HighSchoolTrack.entries else listOf(HighSchoolTrack.CCSSM_TRADITIONAL)
            for (track in tracks) {
                for (seed in seeds) {
                    for (v in 0..15) {
                        yield(Source("daily:${tier.name}/${track.name}/v${v % 16}", CurriculumRepository.generateProblemVariant(tier, v, seed, track)))
                        yield(Source("multi:${tier.name}/${track.name}/v$v", CurriculumRepository.generateMultiStepVariant(tier, v, seed, track)))
                        yield(Source("synth:${tier.name}/${track.name}/v$v", CurriculumRepository.generateCombinedConceptVariant(tier, v, seed, tier.level, track)))
                    }
                    for (slot in 0..1) for (level in 0..2) {
                        yield(Source("scenario:${tier.name}/${track.name}/s$slot/l$level", CurriculumRepository.generateScenarioVariant(tier, slot, level, seed, track)))
                    }
                }
            }
        }
    }

    val roundingWords = Regex("""(?i)\bround|nearest|decimal place|correct to|significant|approximate|estimate|≈|to the (tenth|hundredth|thousandth)""")
    val fractionWords = com.example.domain.math.AnswerGrader.fractionWords

    /** Decimal places the question asks for, or null when it asks for none. */
    fun askedPlaces(prompt: String): Int? {
        val p = prompt.lowercase()
        return when {
            Regex("""nearest tenth|one decimal place|1 decimal place""").containsMatchIn(p) -> 1
            Regex("""nearest hundredth|two decimal places|2 decimal places|nearest cent""").containsMatchIn(p) -> 2
            Regex("""nearest thousandth|three decimal places|3 decimal places""").containsMatchIn(p) -> 3
            Regex("""nearest whole|nearest integer|nearest dollar|whole number\.|zero decimal places""").containsMatchIn(p) -> 0
            else -> null
        }
    }

    private val allowed = Regex("""[0-9.+\-−–×*·÷/^()% ]""")
    private fun pct(expr: String) = expr.replace(Regex("""(\d+(?:\.\d+)?)\s*%"""), "($1/100)")

    /** The numeric value of a stored answer ("$3.20", "18 cm^2", "25%"), or null if it is not a plain number. */
    fun numericAnswer(answer: String): Rational? {
        val cleaned = answer.trim().removePrefix("$").replace(Regex("""\s*(%|[a-zA-Z°²³^0-9/ ]*[a-zA-Z°²³][a-zA-Z°²³^0-9/]*)$"""), "").trim()
        return Rational.parse(cleaned)
    }

    /** A decimal such as 3.3333 or 0.1667 whose tail looks like a cut-off repeating decimal. */
    fun looksRepeating(answer: String): Boolean =
        Regex("""\d\.\d*(\d)\1{2,}$""").containsMatchIn(answer.trim()) ||
            Regex("""\.\d*?(\d{2,3})\1+\d?$""").containsMatchIn(answer.trim()) ||
            Regex("""\.\d*1667$|\.\d*8333$|\.\d*(142857|285714|428571|571428|714285|857142)""").containsMatchIn(answer.trim())

    /** Problems found in one problem's written arithmetic and rounding rules. */
    fun problemsIn(p: MathProblem): List<String> {
        val issues = mutableListOf<String>()
        val prompt = p.prompt
        val texts = (listOf(p.formulaDisplay) + p.solutionSteps).map { it.replace(Regex("""(?<=\d),(?=\d{3}(\D|$))"""), "") }
        var roundedLine: String? = null
        texts.forEach { text ->
            var from = 0
            while (true) {
                val eq = text.indexOf('=', from)
                if (eq < 0) break
                from = eq + 1
                if (eq > 0 && text[eq - 1] in "<>!≤≥") continue
                var l = eq - 1
                while (l >= 0 && allowed.matches(text[l].toString())) l--
                var r = eq + 1
                while (r < text.length && allowed.matches(text[r].toString())) r++
                val left = text.substring(l + 1, eq).trimEnd('.'); val right = text.substring(eq + 1, r).trimEnd('.').trim()
                if (left.isBlank() || right.isBlank()) continue
                // Skip fragments of a bigger expression: letters, %, $, ², √ touching either side.
                val before = text.substring(0, l + 1).trimEnd().lastOrNull()
                val after = text.getOrNull(r)
                if (before != null && (before.isLetterOrDigit() || before in "$²³√π.,")) continue
                if (after != null && (after.isLetter() || after in "²³√π")) continue
                val lf = left.trim().firstOrNull(); val rl = right.trim().lastOrNull()
                if ((lf != null && lf in "+*×÷/^·") || (rl != null && rl in "+-−–*×÷/^·(")) continue
                if (!Regex("""[+\-−–×*·÷/^]""").containsMatchIn(left.trim().drop(1))) continue // only check real arithmetic
                val lv = ExactExpr.eval(pct(left)) ?: continue
                val rv = ExactExpr.eval(pct(right)) ?: continue
                if (lv == rv) continue
                if (right.trim().endsWith("%") && ExactExpr.eval(right.replace("%", "")) == lv) continue // "= 7.5%" for 7.5
                val places = right.trim().substringAfter('.', "").length
                if (right.contains('.') && lv.roundTo(places) == rv) { roundedLine = "${left.trim()} = ${right.trim()}"; continue }
                issues += "arithmetic wrong: '${left.trim()} = ${right.trim()}' is really ${lv.toAnswerString()}"
            }
        }
        val answerValue = if (p.inputType == ProblemInputType.NUMERIC) numericAnswer(p.correctAnswer) else null
        if (p.inputType == ProblemInputType.NUMERIC) {
            val asked = askedPlaces(prompt)
            val said = roundingWords.containsMatchIn(prompt) || fractionWords.containsMatchIn(prompt)
            if (roundedLine != null && !said) issues += "answer is rounded ('$roundedLine') but the question does not say how to round"
            if (answerValue != null) {
                val places = answerValue.decimalPlaces
                if (answerValue.decimalPlaces == null && !said) issues += "non-terminating answer ${p.correctAnswer} without a rounding or fraction instruction"
                if (looksRepeating(p.correctAnswer) && !said) issues += "repeating-looking decimal ${p.correctAnswer} without a rounding instruction"
                if (asked != null && places != null && places > asked) issues += "question asks ${asked} decimal places but the answer is ${p.correctAnswer}"
            } else if (looksRepeating(p.correctAnswer) && !said) {
                issues += "repeating-looking decimal ${p.correctAnswer} without a rounding instruction"
            }
            // Every accepted form must be the same number as the answer (or a unit-decorated copy).
            if (answerValue != null) p.acceptedAliases.forEach { a ->
                val av = numericAnswer(a)?.let { v -> if (a.trim().endsWith("%") && !p.correctAnswer.trim().endsWith("%")) v / Rational.of(100) else v }
                if (av != null && av != answerValue && !(a.trim().endsWith("%") && av * Rational.of(100) == answerValue) && !(asked != null)) issues += "alias '$a' is a different number than ${p.correctAnswer}"
            }
        }
        return issues
    }
}
