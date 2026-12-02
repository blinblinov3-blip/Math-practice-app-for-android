package com.example.domain.math

import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType

/**
 * Exact answer grading.
 *
 * Numbers are compared as exact rationals, so 17.5, 17.50, 35/2, 17 1/2, "17.5 cm²" and "$17.50" are all the
 * same answer and 17 is not. A tolerance is applied only when the question itself asks for rounding without
 * naming a place ("approximately", "≈"): then the answer may differ from the stored one by half a unit in its
 * last decimal place. When the question names a place ("nearest tenth"), the answer must be that rounded value.
 */
object AnswerGrader {

    val roundingWords = Regex("""(?i)\bround|nearest|decimal place|correct to|significant|approximate|estimate|≈""")

    /** The decimal places a question asks for ("nearest tenth" = 1), or null if it names none. */
    fun askedPlaces(prompt: String): Int? {
        val p = prompt.lowercase()
        return when {
            Regex("""nearest tenth|one decimal place|1 decimal place""").containsMatchIn(p) -> 1
            Regex("""nearest hundredth|two decimal places|2 decimal places|nearest cent""").containsMatchIn(p) -> 2
            Regex("""nearest thousandth|three decimal places|3 decimal places""").containsMatchIn(p) -> 3
            Regex("""nearest whole|nearest integer|nearest dollar|zero decimal places|0 decimal places""").containsMatchIn(p) -> 0
            else -> null
        }
    }

    val fractionWords = Regex("""(?i)fraction|simplest form|lowest terms|\bexact|in terms of|mixed number""")

    private val simplestForm = Regex("""(?i)simplest form|lowest terms|simplif|reduced""")

    private val units = setOf(
        "mm", "cm", "m", "km", "in", "inch", "inches", "ft", "foot", "feet", "yd", "yard", "yards", "mi", "mile", "miles",
        "unit", "units", "square", "sq", "cubic", "squared", "cubed", "sqft", "sqm",
        "mg", "g", "kg", "gram", "grams", "lb", "lbs", "pound", "pounds", "oz", "ounce", "ounces", "ton", "tons",
        "ml", "l", "liter", "liters", "litre", "litres", "gal", "gallon", "gallons", "cup", "cups", "qt", "pt",
        "s", "sec", "secs", "second", "seconds", "min", "mins", "minute", "minutes", "h", "hr", "hrs", "hour", "hours",
        "day", "days", "week", "weeks", "month", "months", "year", "years",
        "mph", "kph", "per", "of", "a", "the", "dollar", "dollars", "cent", "cents", "degree", "degrees", "deg",
        "point", "points", "people", "person", "students", "items", "item", "bags", "bag", "pages", "page", "total",
        "n", "j", "w", "v", "a", "pa", "hz", "c", "f", "k", "percent", "pct", "mol"
    )

    /** The numeric value of an answer like "17.5 cm²", "$19.80", or "7.5%", or null if it is not a number. */
    fun parseNumber(raw: String): Rational? = Parsed.of(raw, units)?.value

    fun isCorrect(problem: MathProblem, rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return false
        if (problem.inputType == ProblemInputType.CHOICE) {
            return trimmed.equals(problem.correctAnswer.trim(), ignoreCase = true)
        }
        val candidates = (listOf(problem.correctAnswer) + problem.acceptedAliases).distinct()
        val askedPlaces = askedPlaces(problem.prompt)
        val vague = askedPlaces == null && roundingWords.containsMatchIn(problem.prompt)
        val extraWords = candidates.flatMap { c -> Regex("""[a-zA-Z]+""").findAll(c).map { it.value.lowercase() }.toList() }.toSet()
        val user = Parsed.of(trimmed, units + extraWords)
        for (candidate in candidates) {
            if (normalizeText(trimmed) == normalizeText(candidate)) return true
            val want = Parsed.of(candidate, units + extraWords)
            if (user != null && want != null && sameNumber(user, want, askedPlaces, vague, problem.prompt)) return true
        }
        return false
    }

    private class Parsed(val value: Rational, val percent: Boolean, val text: String) {
        companion object {
            fun of(raw: String, allowedWords: Set<String>): Parsed? {
                var s = raw.trim().lowercase().replace("−", "-").replace("–", "-").replace("\u00a0", " ")
                s = s.replace(Regex("""^[a-z]\s*=\s*"""), "")            // "x = 5"
                s = s.replace("$", "").replace("£", "").replace("€", "").replace("+", "").trim()
                val percent = s.endsWith("%") || Regex("""\bpercent\b|\bpct\b""").containsMatchIn(s)
                s = s.replace("%", " ").replace(Regex("""\bpercent\b|\bpct\b"""), " ").trim()
                // optional trailing unit such as "cm²", "cm^2", "m/s", "square units"
                val m = Regex("""^(-?(?:[0-9][0-9.,/ ]*|\.[0-9]+))\s*([a-z°][a-z°²³^0-9/·*. ]*)?$""").matchEntire(s)
                var numberPart = s
                if (m != null) {
                    val unit = m.groupValues[2]
                    if (unit.isNotBlank()) {
                        val words = Regex("""[a-z]+""").findAll(unit).map { it.value }.toList()
                        if (words.isNotEmpty() && !words.all { it in allowedWords }) return null
                    }
                    numberPart = m.groupValues[1].trim()
                }
                numberPart = numberPart.removeSuffix("°").trim().removeSuffix(".").trim()
                val v = Rational.parse(numberPart) ?: return null
                return Parsed(v, percent, numberPart)
            }
        }
    }

    private fun sameNumber(user: Parsed, want: Parsed, askedPlaces: Int?, vague: Boolean, prompt: String): Boolean {
        // Percent sign is optional: "25" and "25%" are both fine for a percent answer; "25%" also equals 0.25.
        val userValues = if (user.percent && !want.percent) listOf(user.value, user.value / Rational.of(100)) else listOf(user.value)
        if (simplestForm.containsMatchIn(prompt) && '/' in user.text && !isReduced(user.text)) return false
        for (u in userValues) {
            if (u == want.value) return true
            // "Round to the nearest tenth": the rounded value of the exact answer is right too.
            if (askedPlaces != null && u == want.value.roundTo(askedPlaces)) return true
            if (vague) {
                val places = want.value.decimalPlaces ?: continue
                val half = Rational.of(1, 2) / Rational.of(10).pow(places)
                val diff = if (u > want.value) u - want.value else want.value - u
                if (diff <= half) return true
            }
        }
        return false
    }

    private fun isReduced(fraction: String): Boolean {
        val parts = fraction.replace(" ", "").split('/')
        if (parts.size != 2) return true
        val n = parts[0].removePrefix("-").toBigIntegerOrNull() ?: return true
        val d = parts[1].toBigIntegerOrNull() ?: return true
        return d.signum() != 0 && n.gcd(d) == java.math.BigInteger.ONE
    }

    private fun normalizeText(raw: String): String =
        raw.trim().replace(" ", "").replace("−", "-").replace("π", "pi").lowercase()
}
