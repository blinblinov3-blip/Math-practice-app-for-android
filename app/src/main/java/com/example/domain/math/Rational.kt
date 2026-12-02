package com.example.domain.math

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

/**
 * Exact rational arithmetic for generators, grading and the audit tests. Nothing here ever uses a
 * binary Double, so 7 × 5 ÷ 2 is exactly 35/2 = 17.5 and 1/3 is never "0.3333".
 */
class Rational private constructor(val num: BigInteger, val den: BigInteger) : Comparable<Rational> {

    operator fun plus(o: Rational) = of(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Rational) = of(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Rational) = of(num * o.num, den * o.den)
    operator fun div(o: Rational): Rational {
        require(o.num.signum() != 0) { "division by zero" }
        return of(num * o.den, den * o.num)
    }
    operator fun unaryMinus() = of(num.negate(), den)
    fun pow(n: Int): Rational {
        if (n < 0) return Rational(BigInteger.ONE, BigInteger.ONE) / pow(-n)
        return of(num.pow(n), den.pow(n))
    }

    val isInteger: Boolean get() = den == BigInteger.ONE
    val signum: Int get() = num.signum()

    /** True when the decimal expansion ends (denominator has only the prime factors 2 and 5). */
    val isTerminating: Boolean
        get() {
            var d = den
            val two = BigInteger.TWO; val five = BigInteger.valueOf(5)
            while (d.mod(two).signum() == 0) d = d.divide(two)
            while (d.mod(five).signum() == 0) d = d.divide(five)
            return d == BigInteger.ONE
        }

    /** Number of digits after the decimal point of the exact decimal form, or null when it repeats. */
    val decimalPlaces: Int?
        get() = if (isTerminating) toBigDecimal().stripTrailingZeros().scale().coerceAtLeast(0) else null

    fun toBigDecimal(): BigDecimal = BigDecimal(num).divide(BigDecimal(den))

    /** Rounds half up (away from zero on ties) to [places] decimal places. */
    fun roundTo(places: Int): Rational {
        val scaled = BigDecimal(num).divide(BigDecimal(den), places + 4, RoundingMode.HALF_UP)
        if (isTerminating) return fromBigDecimal(toBigDecimal().setScale(places, RoundingMode.HALF_UP))
        return fromBigDecimal(scaled.setScale(places, RoundingMode.HALF_UP))
    }

    fun toDouble(): Double = BigDecimal(num).divide(BigDecimal(den), 20, RoundingMode.HALF_UP).toDouble()

    /** "17.5", "-3", "8/3" (a reduced fraction when the decimal would repeat). */
    fun toAnswerString(): String =
        if (isInteger) num.toString() else if (isTerminating) toBigDecimal().stripTrailingZeros().toPlainString() else "$num/$den"

    override fun compareTo(other: Rational): Int = (num * other.den).compareTo(other.num * den)
    override fun equals(other: Any?) = other is Rational && num == other.num && den == other.den
    override fun hashCode() = num.hashCode() * 31 + den.hashCode()
    override fun toString() = if (isInteger) num.toString() else "$num/$den"

    companion object {
        val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)
        val ONE = Rational(BigInteger.ONE, BigInteger.ONE)

        fun of(n: BigInteger, d: BigInteger = BigInteger.ONE): Rational {
            require(d.signum() != 0) { "zero denominator" }
            val g = n.gcd(d).let { if (it.signum() == 0) BigInteger.ONE else it }
            val s = if (d.signum() < 0) BigInteger.ONE.negate() else BigInteger.ONE
            return Rational(n.divide(g) * s, d.divide(g) * s)
        }

        fun of(n: Long, d: Long = 1L): Rational = of(BigInteger.valueOf(n), BigInteger.valueOf(d))

        fun fromBigDecimal(b: BigDecimal): Rational =
            if (b.scale() <= 0) of(b.toBigIntegerExact()) else of(b.unscaledValue(), BigInteger.TEN.pow(b.scale()))

        /** "17.5", "-3", "3/4", "1.5/2", "1,200", "17 1/2" (mixed number) and "−5" (unicode minus). Null if not a plain number. */
        fun parse(raw: String): Rational? {
            var s = raw.trim().replace("−", "-").replace("–", "-")
            if (s.isEmpty()) return null
            s = s.replace(Regex("""(?<=\d),(?=\d{3}(\D|$))"""), "")
            Regex("""^(-?)(\d+)\s+(\d+)/(\d+)$""").matchEntire(s)?.let { m ->
                val whole = BigInteger(m.groupValues[2]); val n = BigInteger(m.groupValues[3]); val d = BigInteger(m.groupValues[4])
                if (d.signum() == 0 || n >= d) return null
                val v = of(whole * d + n, d)
                return if (m.groupValues[1] == "-") -v else v
            }
            s = s.replace(" ", "")
            val dec = """\d+(\.\d+)?|\.\d+"""
            Regex("""^(-?)($dec)/($dec)$""").matchEntire(s)?.let { m ->
                val n = fromBigDecimal(BigDecimal(m.groupValues[2])); val d = fromBigDecimal(BigDecimal(m.groupValues[4]))
                if (d.signum == 0) return null
                val v = n / d
                return if (m.groupValues[1] == "-") -v else v
            }
            if (Regex("""^-?($dec)$""").matches(s)) return fromBigDecimal(BigDecimal(s))
            return null
        }
    }
}

/** A tiny exact evaluator for the arithmetic written in lessons and solution steps: + − × ÷ / ^ and brackets. */
object ExactExpr {

    fun eval(text: String): Rational? = try {
        val p = Parser(text.replace("−", "-").replace("–", "-").replace("×", "*").replace("·", "*").replace("÷", " / "))
        p.parseAll()
    } catch (e: Exception) {
        null
    }

    private class Parser(val s: String) {
        var i = 0
        fun skip() { while (i < s.length && s[i] == ' ') i++ }
        fun parseAll(): Rational? { val v = expr(); skip(); return if (i == s.length) v else null }

        fun expr(): Rational {
            var v = term()
            while (true) {
                skip()
                v = when {
                    i < s.length && s[i] == '+' -> { i++; v + term() }
                    i < s.length && s[i] == '-' -> { i++; v - term() }
                    else -> return v
                }
            }
        }

        fun term(): Rational {
            var v = power()
            while (true) {
                skip()
                if (i < s.length && s[i] == '*') { i++; v *= power() }
                else if (i < s.length && s[i] == '/') { i++; v /= power() }
                else if (i < s.length && s[i] == '(') { v *= power() } // 2(3 + 4)
                else return v
            }
        }

        fun power(): Rational {
            val b = unary()
            skip()
            if (i < s.length && s[i] == '^') {
                i++
                val e = unary()
                require(e.isInteger && e.num.bitLength() < 8)
                return b.pow(e.num.toInt())
            }
            return b
        }

        fun unary(): Rational {
            skip()
            if (i < s.length && s[i] == '-') { i++; return -unary() }
            return atom()
        }

        fun atom(): Rational {
            skip()
            if (i < s.length && s[i] == '(') {
                i++
                val v = expr()
                skip()
                require(i < s.length && s[i] == ')')
                i++
                return v
            }
            val st = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            require(i > st)
            val first = Rational.parse(s.substring(st, i)) ?: error("bad number")
            // "1/3" written with no spaces is one fraction, so "1/3 ÷ 1/6" is (1/3) ÷ (1/6).
            if (i + 1 < s.length && s[i] == '/' && s[i + 1].isDigit()) {
                i++
                val ds = i
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                return first / (Rational.parse(s.substring(ds, i)) ?: error("bad number"))
            }
            return first
        }
    }
}
