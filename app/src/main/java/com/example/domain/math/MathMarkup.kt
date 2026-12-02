package com.example.domain.math

/**
 * Math markup shared by packs, the KaTeX renderer and the answer-leak checks.
 *
 * Packs write math between `$...$` (or `\(...\)`) in LaTeX, e.g. `$A = \frac{1}{2}bh$`. Text with
 * no delimiters is plain text and is shown unchanged. [plain] turns markup back into the plain
 * math the rest of the app understands, so the leak checks and the plain-text fallback see the
 * same numbers the learner sees. [spoken] is the screen-reader text.
 */
object MathMarkup {

    sealed class Segment {
        data class Text(val text: String) : Segment()
        data class Math(val latex: String) : Segment()
    }

    private val delimited = Regex("""\$([^$]+)\$|\\\((.+?)\\\)""")

    fun hasMath(text: String): Boolean = delimited.containsMatchIn(text)

    fun segments(text: String): List<Segment> {
        val out = mutableListOf<Segment>()
        var at = 0
        delimited.findAll(text).forEach { m ->
            if (m.range.first > at) out += Segment.Text(text.substring(at, m.range.first))
            out += Segment.Math((m.groups[1] ?: m.groups[2])!!.value.trim())
            at = m.range.last + 1
        }
        if (at < text.length) out += Segment.Text(text.substring(at))
        return out
    }

    /** Markup as plain text: `$\frac{1}{2}bh$` -> `(1/2)bh`. Text without math is returned unchanged. */
    fun plain(text: String): String {
        if (!hasMath(text)) return text
        return segments(text).joinToString("") { s ->
            when (s) {
                is Segment.Text -> s.text
                is Segment.Math -> latexToPlain(s.latex)
            }
        }
    }

    /** Screen-reader text for markup ("1 over 2 b h"). */
    fun spoken(text: String): String = segments(text).joinToString("") { s ->
        when (s) {
            is Segment.Text -> s.text
            is Segment.Math -> latexToSpoken(s.latex)
        }
    }.replace(Regex("""\s+"""), " ").trim()

    fun latexToPlain(latex: String): String {
        var s = latex
        repeat(6) {
            s = s.replace(Regex("""\\[dt]?frac\s*\{([^{}]*)\}\s*\{([^{}]*)\}""")) { m ->
                val n = m.groupValues[1]; val d = m.groupValues[2]
                val wrap = { x: String -> if (x.length == 1 || x.matches(Regex("""-?[0-9.]+"""))) x else "($x)" }
                "${wrap(n)}/${wrap(d)}"
            }
            s = s.replace(Regex("""\\sqrt\s*\{([^{}]*)\}""")) { "√(${it.groupValues[1]})" }
            s = s.replace(Regex("""\\text\s*\{([^{}]*)\}""")) { it.groupValues[1] }
            s = s.replace(Regex("""\\(?:mathrm|mathbf|operatorname)\s*\{([^{}]*)\}""")) { it.groupValues[1] }
            s = s.replace(Regex("""\^\{([^{}]*)\}""")) { "^" + it.groupValues[1].let { e -> if (e.length == 1) e else "($e)" } }
            s = s.replace(Regex("""_\{([^{}]*)\}""")) { it.groupValues[1] }
        }
        val symbols = linkedMapOf(
            "\\times" to "×", "\\cdot" to "·", "\\div" to "÷", "\\pi" to "π", "\\le" to "≤", "\\ge" to "≥",
            "\\leq" to "≤", "\\geq" to "≥", "\\neq" to "≠", "\\approx" to "≈", "\\pm" to "±", "\\%" to "%",
            "\\left" to "", "\\right" to "", "\\," to " ", "\\;" to " ", "\\!" to "", "\\quad" to " ", "\\degree" to "°",
            "\\bar" to "", "\\overline" to "", "\\{" to "{", "\\}" to "}"
        )
        // Longest names first so \leq is not read as \le + q.
        symbols.keys.sortedByDescending { it.length }.forEach { s = s.replace(it, symbols.getValue(it)) }
        return s.replace("{", "").replace("}", "").replace(Regex("""\s+"""), " ").trim()
    }

    fun latexToSpoken(latex: String): String {
        var s = latex
        repeat(6) {
            s = s.replace(Regex("""\\[dt]?frac\s*\{([^{}]*)\}\s*\{([^{}]*)\}""")) { " ${it.groupValues[1]} over ${it.groupValues[2]} " }
            s = s.replace(Regex("""\\sqrt\s*\{([^{}]*)\}""")) { " the square root of ${it.groupValues[1]} " }
            s = s.replace(Regex("""\^\{?2\}?""")) { " squared " }
            s = s.replace(Regex("""\^\{?3\}?""")) { " cubed " }
            s = s.replace(Regex("""\^\{([^{}]*)\}""")) { " to the power ${it.groupValues[1]} " }
            s = s.replace(Regex("""\\text\s*\{([^{}]*)\}""")) { " ${it.groupValues[1]} " }
            s = s.replace(Regex("""_\{([^{}]*)\}""")) { " sub ${it.groupValues[1]} " }
        }
        s = s.replace("\\times", " times ").replace("\\cdot", " times ").replace("\\div", " divided by ")
            .replace("=", " equals ").replace("+", " plus ").replace("\\pi", " pi ").replace("-", " minus ")
            .replace("\\le", " is at most ").replace("\\ge", " is at least ").replace("<", " is less than ").replace(">", " is greater than ")
        return s.replace(Regex("""\\[a-zA-Z]+"""), " ").replace("{", "").replace("}", "").replace(Regex("""\s+"""), " ").trim()
    }

    /**
     * A plain formula line ("A = ½ × b × h", "V = l × w × h", "x^2 + 3", "a/b ÷ c/d") as LaTeX,
     * or null when it is prose rather than a formula. Used for the formula box of built-in items,
     * which predate markup.
     */
    fun formulaToLatex(plainFormula: String): String? {
        val t = plainFormula.trim()
        if (t.isEmpty() || t.length > 80 || hasMath(t)) return null
        if (!Regex("""[=×÷^√½¼¾/]""").containsMatchIn(t)) return null
        // Prose: three or more words of 4+ letters means a sentence, not a formula.
        if (Regex("""[A-Za-z]{4,}""").findAll(t).count() >= 3) return null
        var s = t
            .replace("½", "\\frac{1}{2}").replace("¼", "\\frac{1}{4}").replace("¾", "\\frac{3}{4}")
            .replace("×", "\\times ").replace("÷", "\\div ").replace("·", "\\cdot ").replace("−", "-")
            .replace("≤", "\\le ").replace("≥", "\\ge ").replace("≠", "\\neq ").replace("π", "\\pi ")
        s = s.replace(Regex("""√\(([^()]*)\)""")) { "\\sqrt{${it.groupValues[1]}}" }
        s = s.replace(Regex("""√([0-9a-zA-Z]+)""")) { "\\sqrt{${it.groupValues[1]}}" }
        s = s.replace(Regex("""\^\(([^()]*)\)""")) { "^{${it.groupValues[1]}}" }
        s = s.replace(Regex("""\^(-?[0-9a-zA-Z]+)""")) { "^{${it.groupValues[1]}}" }
        s = s.replace(Regex("""(?<![\w}])(\d+|[a-zA-Z])\s*/\s*(\d+|[a-zA-Z])(?![\w{])""")) { "\\frac{${it.groupValues[1]}}{${it.groupValues[2]}}" }
        s = s.replace(Regex("""\b([A-Za-z]{2,})\b""")) { m -> if (m.value.startsWith("\\")) m.value else "\\text{${m.value}}" }
        // Undo \text{} wrapping on LaTeX command names we just produced.
        s = s.replace(Regex("""\\\\text\{(frac|times|div|cdot|sqrt|le|ge|neq|pi)\}""")) { "\\" + it.groupValues[1] }
        s = s.replace(Regex("""\\text\{(frac|times|div|cdot|sqrt|le|ge|neq|pi)\}""")) { it.groupValues[1] }
        return s.replace(Regex("""\s+"""), " ").trim()
    }
}
