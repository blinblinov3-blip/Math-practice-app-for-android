package com.example.course.domain

import com.example.domain.math.ExactExpr
import com.example.domain.math.Rational

/** One worked computation shown after submit: a label and its lines ("3 × 4 = 12", …). */
data class WorkedComputation(val label: String, val lines: List<String>, val value: String?, val engine: String)

/** Something that can turn an arithmetic expression into Symja `Trace` output, e.g. `{{3*4,12},12+12,24}`. */
fun interface TraceSource {
    fun trace(expr: String): String?
}

/**
 * Worked steps for the post-submit explanation (requirement 8). With Symja ready, `Trace(expr)` lists every
 * rewrite Symja made; each sub-list becomes one "a = b" line and the top-level chain the last line. Symja puts
 * terms in its canonical order (it may write 4×3 as 3 × 4). Without Symja, an exact-rational fallback shows each
 * product or quotient term, then the sum. Either way the final value is checked against exact arithmetic, and
 * a trace that disagrees is discarded.
 */
object StepTracer {
    private val safe = Regex("""^[0-9+\-*/^(). ]+$""")

    fun worked(steps: List<ResolvedWorkedStep>, symja: TraceSource?): List<WorkedComputation> = steps.mapNotNull { s ->
        val expr = s.expr.trim()
        if (!safe.matches(expr)) return@mapNotNull null
        val exact = ExactExpr.eval(expr) ?: return@mapNotNull null
        val fromSymja = symja?.trace(expr)?.let { parseTrace(it) }?.takeIf { it.isNotEmpty() }
        val lines = if (fromSymja != null && finalValue(fromSymja) == exact) fromSymja else null
        if (lines != null) WorkedComputation(s.label, lines.map(::pretty), exact.toString(), "Symja")
        else WorkedComputation(s.label, fallback(expr, exact).map(::pretty), exact.toString(), "exact")
    }

    /** `{{3*4,12},{2*6,12},12+12,24}` -> ["3*4 = 12", "2*6 = 12", "12+12 = 24"]. */
    fun parseTrace(raw: String): List<String> {
        val tree = Parser(raw.trim()).parse() ?: return emptyList()
        val out = mutableListOf<String>()
        fun walk(node: Node) {
            if (node !is Node.ListNode) return
            val leaves = mutableListOf<String>()
            for (child in node.children) when (child) {
                is Node.ListNode -> walk(child)
                is Node.Leaf -> leaves += child.text
            }
            if (leaves.size >= 2) out += leaves.joinToString(" = ")
        }
        walk(tree)
        return out
    }

    private fun finalValue(lines: List<String>): Rational? = lines.lastOrNull()?.substringAfterLast("=")?.trim()?.let { ExactExpr.eval(it) }

    /** Exact fallback: each top-level term with an operator, then the whole sum. */
    fun fallback(expr: String, value: Rational): List<String> {
        val terms = splitTopLevel(expr)
        val lines = mutableListOf<String>()
        val shown = terms.map { (sign, t) ->
            val v = ExactExpr.eval(t)
            if (v != null && Regex("""[*/^()]""").containsMatchIn(t) && terms.size > 1) {
                lines += "$t = $v"
                sign to v.toString()
            } else sign to t
        }
        val combined = shown.mapIndexed { i, (sign, t) -> if (i == 0) (if (sign == '-') "-$t" else t) else "$sign$t" }.joinToString("")
        lines += if (terms.size > 1) "$combined = $value" else "$expr = $value"
        return lines
    }

    private fun splitTopLevel(expr: String): List<Pair<Char, String>> {
        val out = mutableListOf<Pair<Char, String>>()
        var depth = 0
        var sign = '+'
        val cur = StringBuilder()
        for ((i, ch) in expr.withIndex()) {
            when {
                ch == '(' -> { depth++; cur.append(ch) }
                ch == ')' -> { depth--; cur.append(ch) }
                (ch == '+' || ch == '-') && depth == 0 && i > 0 -> { out += sign to cur.toString().trim(); cur.clear(); sign = ch }
                else -> cur.append(ch)
            }
        }
        out += sign to cur.toString().trim()
        return out
    }

    fun pretty(line: String): String = line
        .replace(Regex("""\^2(?![0-9])"""), "²")
        .replace(Regex("""\^3(?![0-9])"""), "³")
        .replace("*", " × ")
        .replace(Regex("""(?<=[0-9)²])\+(?=[0-9(])"""), " + ")
        .replace(Regex("""(?<=[0-9)²])-(?=[0-9(])"""), " − ")
        .replace(Regex("""\s+"""), " ")
        .trim()

    private sealed interface Node {
        data class Leaf(val text: String) : Node
        data class ListNode(val children: List<Node>) : Node
    }

    private class Parser(val s: String) {
        var i = 0
        fun parse(): Node? = try { node().also { if (i != s.length) return null } } catch (_: Exception) { null }
        private fun node(): Node {
            skip()
            if (s[i] == '{') {
                i++
                val kids = mutableListOf<Node>()
                skip()
                if (s[i] == '}') { i++; return Node.ListNode(kids) }
                while (true) {
                    kids += node()
                    skip()
                    when (s[i]) {
                        ',' -> i++
                        '}' -> { i++; return Node.ListNode(kids) }
                        else -> error("unexpected ${s[i]}")
                    }
                }
            }
            val start = i
            var depth = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '(' || c == '[') depth++
                if (c == ')' || c == ']') depth--
                if (depth == 0 && (c == ',' || c == '}')) break
                if (c == '{') error("nested brace in leaf")
                i++
            }
            return Node.Leaf(s.substring(start, i).trim())
        }
        private fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
    }
}
