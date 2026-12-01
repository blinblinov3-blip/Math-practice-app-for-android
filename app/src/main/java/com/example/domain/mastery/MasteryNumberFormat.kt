package com.example.domain.mastery

import com.example.domain.model.ProblemComplexity
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Shared number formatting for every generator (any grade): answers are exact and student friendly.
 * Use [exact] for any quotient so a repeating decimal (2.6667) can never become an answer;
 * it returns a terminating decimal when one exists, otherwise a reduced fraction.
 */
object MasteryNumberFormat {

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    /** num/den as a terminating decimal ("2.5") or a reduced fraction ("8/3"); whole numbers print bare. */
    fun exact(num: Int, den: Int): String {
        require(den != 0) { "division by zero in a generator" }
        val sign = if ((num < 0) xor (den < 0)) -1 else 1
        val g = gcd(num, den)
        val n = abs(num) / g
        val d = abs(den) / g
        var r = d
        while (r % 2 == 0) r /= 2
        while (r % 5 == 0) r /= 5
        val body = if (r == 1) trimNumber(n.toDouble() / d) else "$n/$d"
        return if (sign < 0 && n != 0) "-$body" else body
    }

    /** Reduced fraction text, "n" when the denominator reduces to 1. */
    fun fraction(num: Int, den: Int): String {
        require(den != 0) { "division by zero in a generator" }
        val g = gcd(num, den)
        val sign = if ((num < 0) xor (den < 0)) "-" else ""
        val n = abs(num) / g
        val d = abs(den) / g
        return if (d == 1) "$sign$n" else "$sign$n/$d"
    }

    /** Rounds to [decimals] places and drops trailing zeros ("2.50" → "2.5", "3.0" → "3"). */
    fun trimNumber(value: Double, decimals: Int = 4): String {
        require(!value.isNaN() && !value.isInfinite()) { "non-finite number in a generator" }
        val factor = Math.pow(10.0, decimals.toDouble())
        val rounded = (value * factor).roundToInt() / factor
        return if (abs(rounded - rounded.roundToInt()) < 1e-9) {
            rounded.roundToInt().toString()
        } else {
            rounded.toString().trimEnd('0').trimEnd('.')
        }
    }
}

/** Hints are shown only while learning; checks, reviews and placement items have none. */
internal val MasteryItemKind.hintsAllowed: Boolean
    get() = this == MasteryItemKind.GUIDED || this == MasteryItemKind.PRACTICE

internal val MasteryDifficulty.complexity: ProblemComplexity
    get() = when (this) {
        MasteryDifficulty.BASIC -> ProblemComplexity.STANDARD
        MasteryDifficulty.MEDIUM -> ProblemComplexity.MULTI_STEP
        MasteryDifficulty.HARD -> ProblemComplexity.SYNTHESIS
    }
