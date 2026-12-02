package com.example.domain.math.engine

import com.example.domain.math.Rational
import java.math.BigInteger

/**
 * A small exact-math expression language shared by grade packs and the answer checker.
 *
 * Numbers are exact rationals. Supported: `+ - * / ^ %`, parentheses, unary minus, variables
 * (`a`, `base`, `w_2`), comparisons (`== != < <= > >=`), `&&`, `||`, `!`, and the functions
 * `gcd lcm abs min max floor ceil round(x, places) sqrt` (sqrt only of perfect squares).
 * Comparisons and logic return 1 (true) or 0 (false), so constraints are plain expressions.
 * Nothing here is approximate: an expression that has no exact rational value evaluates to null.
 */
sealed class MathExpr {
    abstract fun eval(vars: Map<String, Rational>): Rational?

    /** Variable names used anywhere in the expression. */
    abstract fun variables(): Set<String>

    data class Num(val value: Rational) : MathExpr() {
        override fun eval(vars: Map<String, Rational>) = value
        override fun variables() = emptySet<String>()
    }

    data class Var(val name: String) : MathExpr() {
        override fun eval(vars: Map<String, Rational>) = vars[name]
        override fun variables() = setOf(name)
    }

    data class Unary(val op: String, val arg: MathExpr) : MathExpr() {
        override fun eval(vars: Map<String, Rational>): Rational? {
            val v = arg.eval(vars) ?: return null
            return when (op) {
                "-" -> -v
                "!" -> bool(v == ZERO)
                else -> null
            }
        }
        override fun variables() = arg.variables()
    }

    data class Binary(val op: String, val left: MathExpr, val right: MathExpr) : MathExpr() {
        override fun eval(vars: Map<String, Rational>): Rational? {
            if (op == "&&") { val l = left.eval(vars) ?: return null; if (l == ZERO) return ZERO; return right.eval(vars)?.let { bool(it != ZERO) } }
            if (op == "||") { val l = left.eval(vars) ?: return null; if (l != ZERO) return ONE; return right.eval(vars)?.let { bool(it != ZERO) } }
            val l = left.eval(vars) ?: return null
            val r = right.eval(vars) ?: return null
            return when (op) {
                "+" -> l + r
                "-" -> l - r
                "*" -> l * r
                "/" -> if (r == ZERO) null else l / r
                "%" -> if (!l.isInteger || !r.isInteger || r == ZERO) null else Rational.of(l.num.mod(r.num.abs()))
                "^" -> {
                    if (!r.isInteger || r.num.abs() > BigInteger.valueOf(64)) return null
                    val n = r.num.toInt()
                    if (n < 0) { if (l == ZERO) null else ONE / l.pow(-n) } else l.pow(n)
                }
                "==" -> bool(l == r)
                "!=" -> bool(l != r)
                "<" -> bool(l < r)
                "<=" -> bool(l <= r)
                ">" -> bool(l > r)
                ">=" -> bool(l >= r)
                else -> null
            }
        }
        override fun variables() = left.variables() + right.variables()
    }

    data class Call(val name: String, val args: List<MathExpr>) : MathExpr() {
        override fun eval(vars: Map<String, Rational>): Rational? {
            val v = args.map { it.eval(vars) ?: return null }
            fun int(i: Int) = v.getOrNull(i)?.takeIf { it.isInteger }?.num
            return when (name) {
                "abs" -> v.singleOrNull()?.let { if (it < ZERO) -it else it }
                "min" -> v.minOrNull()
                "max" -> v.maxOrNull()
                "gcd" -> if (v.size >= 2 && v.all { it.isInteger }) Rational.of(v.map { it.num }.reduce(BigInteger::gcd)) else null
                "lcm" -> if (v.size >= 2 && v.all { it.isInteger && it != ZERO }) Rational.of(v.map { it.num.abs() }.reduce { a, b -> a.divide(a.gcd(b)).multiply(b) }) else null
                "floor" -> v.singleOrNull()?.let { Rational.of(floorDiv(it.num, it.den)) }
                "ceil" -> v.singleOrNull()?.let { Rational.of(floorDiv(it.num, it.den).let { f -> if (Rational.of(f) == it) f else f + BigInteger.ONE }) }
                "round" -> if (v.size == 2 && int(1) != null) v[0].roundTo(int(1)!!.toInt()) else v.singleOrNull()?.roundTo(0)
                "sqrt" -> v.singleOrNull()?.let(::exactSqrt)
                else -> null
            }
        }
        override fun variables() = args.flatMap { it.variables() }.toSet()
    }

    companion object {
        val ZERO: Rational = Rational.of(0)
        val ONE: Rational = Rational.of(1)
        val FUNCTIONS = setOf("abs", "min", "max", "gcd", "lcm", "floor", "ceil", "round", "sqrt")

        private fun bool(b: Boolean) = if (b) ONE else ZERO
        private fun floorDiv(a: BigInteger, b: BigInteger): BigInteger {
            val qr = a.divideAndRemainder(b)
            return if (qr[1].signum() != 0 && (qr[1].signum() != b.signum())) qr[0] - BigInteger.ONE else qr[0]
        }
        /** Integer square root (BigInteger.sqrt needs a newer Android than minSdk 24). */
        private fun isqrt(n: BigInteger): BigInteger {
            if (n.signum() <= 0) return BigInteger.ZERO
            var x = BigInteger.ONE.shiftLeft(n.bitLength() / 2 + 1)
            while (true) {
                val y = (x + n / x).shiftRight(1)
                if (y >= x) return x
                x = y
            }
        }
        private fun exactSqrt(r: Rational): Rational? {
            if (r < ZERO) return null
            val n = isqrt(r.num); val d = isqrt(r.den)
            return if (n * n == r.num && d * d == r.den) Rational.of(n, d) else null
        }

        /** Parses [text]; throws [IllegalArgumentException] with a readable message when it is malformed. */
        fun parse(text: String): MathExpr = Parser(text).parseAll()

        fun parseOrNull(text: String): MathExpr? = try { parse(text) } catch (e: IllegalArgumentException) { null }

        fun eval(text: String, vars: Map<String, Rational> = emptyMap()): Rational? = parseOrNull(text)?.eval(vars)
    }

    private class Parser(raw: String) {
        private val s = raw.replace('−', '-').replace('–', '-').replace('×', '*').replace('·', '*').replace('÷', '/')
        private var i = 0

        fun parseAll(): MathExpr {
            val e = or()
            skip()
            require(i == s.length) { "unexpected '${s.substring(i)}' in '$s'" }
            return e
        }

        private fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        private fun peek(tok: String): Boolean { skip(); return s.startsWith(tok, i) }
        private fun take(tok: String): Boolean = if (peek(tok)) { i += tok.length; true } else false

        private fun or(): MathExpr { var l = and(); while (take("||")) l = Binary("||", l, and()); return l }
        private fun and(): MathExpr { var l = cmp(); while (take("&&")) l = Binary("&&", l, cmp()); return l }
        private fun cmp(): MathExpr {
            val l = sum()
            for (op in listOf("==", "!=", "<=", ">=", "<", ">")) if (take(op)) return Binary(op, l, sum())
            return l
        }
        private fun sum(): MathExpr {
            var l = product()
            while (true) {
                l = when {
                    take("+") -> Binary("+", l, product())
                    peek("-") -> { i++; Binary("-", l, product()) }
                    else -> return l
                }
            }
        }
        private fun product(): MathExpr {
            var l = unary()
            while (true) {
                l = when {
                    take("*") -> Binary("*", l, unary())
                    take("/") -> Binary("/", l, unary())
                    take("%") -> Binary("%", l, unary())
                    else -> return l
                }
            }
        }
        private fun unary(): MathExpr = when {
            take("-") -> Unary("-", unary())
            take("+") -> unary()
            peek("!") && !peek("!=") -> { i++; Unary("!", unary()) }
            else -> power()
        }
        private fun power(): MathExpr {
            val base = atom()
            return if (take("^")) Binary("^", base, unary()) else base
        }
        private fun atom(): MathExpr {
            skip()
            require(i < s.length) { "expression ends early: '$s'" }
            val c = s[i]
            if (c == '(') { i++; val e = or(); require(take(")")) { "missing ')' in '$s'" }; return e }
            if (c.isDigit() || c == '.') {
                val start = i
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                val n = Rational.parse(s.substring(start, i)) ?: throw IllegalArgumentException("bad number in '$s'")
                return Num(n)
            }
            if (c.isLetter() || c == '_') {
                val start = i
                while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '_')) i++
                val name = s.substring(start, i)
                if (take("(")) {
                    require(name in FUNCTIONS) { "unknown function '$name' in '$s'" }
                    val args = mutableListOf<MathExpr>()
                    if (!take(")")) {
                        do { args += or() } while (take(","))
                        require(take(")")) { "missing ')' after $name( in '$s'" }
                    }
                    return Call(name, args)
                }
                return Var(name)
            }
            throw IllegalArgumentException("unexpected '$c' in '$s'")
        }
    }
}
