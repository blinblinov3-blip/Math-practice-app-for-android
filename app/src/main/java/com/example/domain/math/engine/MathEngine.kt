package com.example.domain.math.engine

import com.example.domain.math.AnswerGrader
import com.example.domain.math.Rational
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

/**
 * A math engine decides whether two algebraic answers mean the same thing.
 *
 * Implementations: [ExactRationalEngine] (always available, exact, no dependencies) and
 * [SymjaEngine] (a computer-algebra system, loaded lazily off the main thread). Grade packs never
 * talk to an engine directly; they go through [AnswerChecker].
 */
interface MathEngine {
    val id: String

    /** True when the engine can answer right now without blocking on start-up. */
    val isReady: Boolean get() = true

    /**
     * Whether [a] and [b] are equivalent. Both are already normalized by [SymbolicInput]
     * (explicit `*`, single-letter variables, optional one `=`). Returns null when the engine
     * cannot decide (unsupported syntax, not started, timed out).
     */
    fun equivalent(a: SymbolicInput.Normalized, b: SymbolicInput.Normalized): Boolean?
}

/** Grades a learner's raw input for one problem. */
fun interface AnswerChecker {
    fun isCorrect(problem: MathProblem, rawInput: String): Boolean
}

/**
 * Exact equivalence without a CAS: both sides are evaluated with exact rationals at several random
 * points (polynomial identity testing). Two different polynomials or rational functions of degree
 * below ~10^6 cannot agree at 12 random points from a large range, so a "true" is reliable for
 * school algebra; anything the evaluator cannot handle returns null.
 */
object ExactRationalEngine : MathEngine {
    override val id = "exact-rational"

    override fun equivalent(a: SymbolicInput.Normalized, b: SymbolicInput.Normalized): Boolean? {
        if (a.isEquation != b.isEquation) return false
        val ea = MathExpr.parseOrNull(a.zeroForm) ?: return null
        val eb = MathExpr.parseOrNull(b.zeroForm) ?: return null
        val vars = (ea.variables() + eb.variables()).sorted()
        val rng = Random(vars.joinToString().hashCode().toLong() xor 0x5EED)
        var ratio: Rational? = null
        var tested = 0
        repeat(40) {
            if (tested >= 12) return@repeat
            val point = vars.associateWith { Rational.of(rng.nextLong(-997, 997), rng.nextLong(1, 29)) }
            val va = ea.eval(point) ?: return@repeat
            val vb = eb.eval(point) ?: return@repeat
            tested++
            if (!a.isEquation) {
                if (va != vb) return false
            } else {
                // Equations are equivalent when one zero-form is a non-zero constant multiple of the other.
                if ((va == MathExpr.ZERO) != (vb == MathExpr.ZERO)) return false
                if (vb != MathExpr.ZERO) {
                    val r = va / vb
                    if (ratio == null) ratio = r else if (ratio != r) return false
                }
            }
        }
        return if (tested >= 6) true else null
    }
}

/**
 * The app's answer checker. Numbers go through the exact-rational [AnswerGrader] first (the fast
 * path, unchanged from before). Only when that rejects the input AND the key is an algebraic
 * expression or equation is a symbolic engine asked; the CAS (when ready) is preferred, with the
 * exact-rational engine as the fallback so grading never waits on start-up.
 */
class DefaultAnswerChecker(
    private val symbolic: () -> MathEngine?,
    private val fallback: MathEngine = ExactRationalEngine
) : AnswerChecker {

    override fun isCorrect(problem: MathProblem, rawInput: String): Boolean {
        val keys = if (problem.inputType == ProblemInputType.NUMERIC) {
            (listOf(problem.correctAnswer) + problem.acceptedAliases).filter(SymbolicInput::looksSymbolic)
        } else {
            emptyList()
        }
        // Plain numbers (and choices) keep the exact-rational grader, unchanged.
        if (keys.isEmpty()) return AnswerGrader.isCorrect(problem, rawInput)
        // Algebra keys never go through the number parser: it would read "2x+4" as the number 2.
        if (keys.any { it.replace(" ", "").equals(rawInput.trim().replace(" ", ""), ignoreCase = true) }) return true
        val user = SymbolicInput.normalize(rawInput) ?: return false
        if (!FormRules.allows(problem.prompt, rawInput, keys.first())) return false
        return keys.any { k ->
            val key = SymbolicInput.normalize(k) ?: return@any false
            val engine = symbolic()?.takeIf { it.isReady }
            engine?.equivalent(user, key) ?: fallback.equivalent(user, key) ?: false
        }
    }
}

/**
 * Form rules for algebra prompts: "expand", "simplify" and "combine like terms" want the result
 * without brackets and with no more terms than the key; "factor" wants brackets.
 */
object FormRules {
    private val wantsExpanded = Regex("""(?i)\bexpand|distributive property to write|without parentheses|simplify|combine like terms""")
    private val wantsFactored = Regex("""(?i)\bfactor\b|factor out|as a product""")

    fun allows(prompt: String, input: String, key: String): Boolean {
        val hasBrackets = '(' in input
        return when {
            wantsFactored.containsMatchIn(prompt) -> hasBrackets
            wantsExpanded.containsMatchIn(prompt) -> !hasBrackets && termCount(input) <= termCount(key)
            else -> true
        }
    }

    private fun termCount(s: String): Int =
        s.replace(" ", "").replace('−', '-').split('=').last().trimStart('+', '-').split(Regex("""(?<=[^*/^(])[+-]""")).size
}

/** Turns typed algebra into a safe, explicit form shared by every engine. */
object SymbolicInput {
    data class Normalized(
        /** Explicit expression, e.g. `2*x+3` or `y-(3*x)` for an equation `y = 3x`. */
        val zeroForm: String,
        val isEquation: Boolean,
        val variables: Set<String>
    )

    private val allowed = Regex("""^[0-9a-zA-Z+\-*/^(). =×÷·−–]+$""")

    /** A key like `2x+3`, `x^2 + 2x`, `y = 3x` or `3(n+2)`, not a plain number or a number with a unit. */
    fun looksSymbolic(answer: String): Boolean {
        val s = answer.trim()
        if (s.isEmpty() || s.length > 80 || !allowed.matches(s)) return false
        if (AnswerGrader.parseNumber(s) != null) return false
        if (Regex("""[a-zA-Z]{2,}""").containsMatchIn(s)) return false
        val hasVar = Regex("""[a-zA-Z]""").containsMatchIn(s)
        val algebraic = Regex("""\d[a-zA-Z]|[a-zA-Z]\s*[+\-*/^=)(−–×÷·]|[+\-*/^=(−–×÷·]\s*[a-zA-Z]""").containsMatchIn(s)
        return hasVar && algebraic
    }

    /**
     * Normalizes [raw] into explicit syntax: inserts `*` for implicit products (`2x`, `3(x+1)`,
     * `xy`, `(a)(b)`), allows single-letter variables only (no function names reach an engine),
     * and folds `l = r` into `l-(r)`. Returns null for anything else.
     */
    fun normalize(raw: String): Normalized? {
        val s = raw.trim().replace('−', '-').replace('–', '-').replace('×', '*').replace('·', '*').replace('÷', '/')
        if (s.isEmpty() || s.length > 80 || !allowed.matches(s)) return null
        val sides = s.split('=')
        if (sides.size > 2 || sides.any { it.isBlank() }) return null
        val parts = sides.map { explicit(it) ?: return null }
        val vars = parts.flatMap { p -> Regex("""[a-zA-Z]""").findAll(p).map { it.value.lowercase() }.toList() }.toSet()
        val zero = if (parts.size == 2) "(${parts[0]})-(${parts[1]})" else parts[0]
        if (MathExpr.parseOrNull(zero) == null) return null
        return Normalized(zero.lowercase(), parts.size == 2, vars)
    }

    private fun explicit(side: String): String? {
        val t = side.replace(" ", "")
        if (t.isEmpty()) return null
        val out = StringBuilder()
        var prev: Char? = null
        for (c in t) {
            val implicit = prev != null && (
                (prev.isDigit() || prev == '.') && (c.isLetter() || c == '(') ||
                    prev.isLetter() && (c.isLetter() || c.isDigit() || c == '(') ||
                    prev == ')' && (c.isLetterOrDigit() || c == '(')
                )
            if (implicit) {
                // "x2" is not a product a student means; reject it rather than guess.
                if (prev!!.isLetter() && c.isDigit()) return null
                out.append('*')
            }
            out.append(c)
            prev = c
        }
        return out.toString()
    }
}

/** The process-wide engines. The CAS is started lazily in the background (see [SymjaEngine]). */
object MathEngines {
    @Volatile
    var symbolic: MathEngine? = null

    val checker: AnswerChecker = DefaultAnswerChecker(symbolic = { symbolic })
}
