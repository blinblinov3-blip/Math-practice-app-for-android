package com.example.domain.math

import com.example.domain.model.MathProblem

/**
 * Pre-submission copy must never give the answer away.
 *
 * The prompt may state the givens. A formula box may show a general relationship
 * ("A = b × h", "4x = 16"). A hint may name a strategy. None of them may show the
 * worked computation or the numeric result. Worked steps belong after Check Answer.
 */
object PreSubmitCopy {

    data class Leak(val field: String, val detail: String)

    /** Every string a learner can see before submitting, including the hint once they open it. */
    fun preSubmitFields(problem: MathProblem): List<Pair<String, String>> {
        val fields = mutableListOf(
            "prompt" to problem.prompt,
            "formulaDisplay" to problem.formulaDisplay,
            "hint" to problem.hint,
            "topicTag" to problem.topicTag
        )
        problem.masteryMeta?.skillTitle?.let { fields += "skillTitle" to it }
        problem.masteryMeta?.stepLabel?.let { fields += "stepLabel" to it }
        // Math markup ($\frac{35}{2}$) is checked as the plain math it renders to.
        return fields.filter { it.second.isNotBlank() }.map { it.first to MathMarkup.plain(it.second) }
    }

    fun leaks(problem: MathProblem): List<Leak> {
        val answers = answerValues(problem)
        if (answers.isEmpty()) return emptyList()
        val givens = givenNumbers(problem.prompt)
        val found = mutableListOf<Leak>()
        for ((field, text) in preSubmitFields(problem)) {
            if (field == "prompt") {
                // The prompt may mention a given that happens to equal the answer (e.g. "4x = 16"
                // when the answer is 4). It may not announce the result ("the area is 44").
                resultPhraseLeaks(text, answers, givens).forEach { found += Leak(field, it) }
            } else {
                computedLeaks(text, answers, givens).forEach { found += Leak(field, it) }
            }
        }
        return found
    }

    /** Formula safe to show before submit; empty if the stored formula is the worked solution. */
    fun safeFormula(problem: MathProblem): String {
        val answers = answerValues(problem)
        val givens = givenNumbers(problem.prompt)
        val text = problem.formulaDisplay.trim()
        if (text.isEmpty() || answers.isEmpty()) return text
        if (computedLeaks(text, answers, givens).isEmpty()) return text
        val stripped = stripAnswerEquals(text, answers).trim().trimEnd('=', ' ').trim()
        return if (stripped.isNotEmpty() && computedLeaks(stripped, answers, givens).isEmpty()) stripped else ""
    }

    /** Hint copy with any sentence that states the result removed. */
    fun safeHint(problem: MathProblem): String {
        val answers = answerValues(problem)
        val givens = givenNumbers(problem.prompt)
        val text = problem.hint.trim()
        if (text.isEmpty() || answers.isEmpty()) return text
        if (computedLeaks(text, answers, givens).isEmpty()) return text
        val kept = splitSentences(text).filter { computedLeaks(it, answers, givens).isEmpty() }
        return kept.joinToString(" ").trim()
    }

    /**
     * Cleans formula and hint for pre-submit use, and moves a worked formula into
     * [MathProblem.solutionSteps] so it still appears after Check Answer.
     */
    fun sanitized(problem: MathProblem): MathProblem {
        val formula = safeFormula(problem)
        val hint = safeHint(problem)
        var steps = problem.solutionSteps
        val original = problem.formulaDisplay.trim()
        if (original.isNotEmpty() && formula != original && steps.none { it.contains(original) }) {
            steps = listOf(original) + steps
        }
        if (formula == problem.formulaDisplay && hint == problem.hint && steps === problem.solutionSteps) {
            return problem
        }
        return problem.copy(formulaDisplay = formula, hint = hint, solutionSteps = steps)
    }

    // --- detection -----------------------------------------------------------

    internal fun answerValues(problem: MathProblem): List<Rational> {
        val raw = (listOf(problem.correctAnswer) + problem.acceptedAliases)
        return raw.mapNotNull { AnswerGrader.parseNumber(it) }.distinct()
    }

    internal fun givenNumbers(rawPrompt: String): Set<Rational> {
        val prompt = MathMarkup.plain(rawPrompt)
        val found = linkedSetOf<Rational>()
        numberRegex.findAll(prompt.replace("−", "-").replace("–", "-")).forEach { m ->
            Rational.parse(m.value.replace(",", ""))?.let { found += it }
        }
        return found
    }

    private fun computedLeaks(rawText: String, answers: List<Rational>, givens: Set<Rational>): List<String> {
        val text = MathMarkup.plain(rawText)
        val issues = mutableListOf<String>()
        issues += resultPhraseLeaks(text, answers, givens)
        issues += equationLeaks(text, answers, givens)
        val compact = text.replace("−", "-").replace("–", "-").trim()
        val evalText = compact.replace(Regex("""\s*=\s*$"""), "")
        val value = ExactExpr.eval(evalText)
        if (value != null && answers.any { it == value } && value !in givens && hasOperator(evalText)) {
            issues += "expression '$compact' evaluates to the answer $value"
        }
        return issues.distinct()
    }

    private fun resultPhraseLeaks(text: String, answers: List<Rational>, givens: Set<Rational>): List<String> {
        val issues = mutableListOf<String>()
        val t = text.replace("−", "-").replace("–", "-")
        val phrases = Regex(
            """(?i)(?:is|equals|equal to|area is|volume is|answer is|result is|total is|value is)\s+([+\-]?[0-9]+\/[0-9]+(?![0-9]|\.[0-9])|[+\-]?[0-9][0-9,]*(?:\.[0-9]+)?(?:\s+[0-9]+\/[0-9]+)?)"""
        )
        phrases.findAll(t).forEach { m ->
            val n = Rational.parse(m.groupValues[1].replace(",", "")) ?: return@forEach
            if (answers.any { it == n } && n !in givens) issues += "states the answer in '${m.value}'"
        }
        return issues
    }

    private val exprChars = setOf('0','1','2','3','4','5','6','7','8','9','.','+','-','×','*','·','÷','/','^','(',')',' ')

    private fun equationLeaks(text: String, answers: List<Rational>, givens: Set<Rational>): List<String> {
        val issues = mutableListOf<String>()
        val t = text.replace("−", "-").replace("–", "-").replace(Regex("""(?<=\d),(?=\d{3}(\D|$))"""), "")
        var from = 0
        while (true) {
            val eq = t.indexOf('=', from)
            if (eq < 0) break
            from = eq + 1
            if (eq > 0 && t[eq - 1] in "<>!≤≥") continue
            var l = eq - 1
            while (l >= 0 && (t[l] in exprChars || t[l] in "√|[]_{}∞λμσ̄")) l--
            // A bare name before "=" ("A = 35/2", "n = 6") is the left side when no expression precedes it.
            val exprLeft = t.substring(l + 1, eq).trim()
            var rEnd = eq + 1
            while (rEnd < t.length && (t[rEnd] == ' ' || t[rEnd] in exprChars || t[rEnd] in "√|[]²³^")) rEnd++
            val rhsIsWholeTerm = rEnd >= t.length || !(t[rEnd].isLetterOrDigit() || t[rEnd] == '(')
            val left = if (exprLeft.isNotBlank() || !rhsIsWholeTerm) exprLeft else exprLeft.ifBlank {
                Regex("""(?:^|[^A-Za-z0-9_])([A-Za-z][A-Za-z0-9_]{0,2})\s*$""").find(t.substring(0, eq))?.groupValues?.get(1).orEmpty()
            }
            var r = eq + 1
            while (r < t.length && t[r] == ' ') r++
            val rhsStart = r
            while (r < t.length && (t[r] in exprChars || t[r] in "√|[]²³^")) r++
            // Don't treat a prefix of a larger term as the whole RHS: "2(6)/3" must not become "2".
            val rhsRaw = t.substring(rhsStart, r).trim().trimEnd('=', ' ')
            if (left.isBlank() || rhsRaw.isBlank()) continue
            val rhs = ExactExpr.eval(rhsRaw) ?: Rational.parse(rhsRaw.replace(" ", "")) ?: continue
            if (answers.none { it == rhs }) continue
            val leftVal = ExactExpr.eval(left)
            val leftIsGivenEquation = leftVal == null && hasLetter(left) && hasOperator(left) && !isNumericFunction(left)
            if (leftIsGivenEquation) continue // e.g. "3x − 2y = 7" when the answer happens to be 7
            if (leftVal != null && leftVal == rhs) {
                issues += "equation '$left = $rhsRaw' shows the answer"
            } else if (isIdentifier(left) || isNumericFunction(left) || leftVal == null) {
                // "n = 6", "GCF(24,30) = 6", "y_∞ = 10/5"
                if (rhs !in givens || isIdentifier(left) && !hasOperator(rhsRaw) && rhs in answers) {
                    // identifier = bare answer is always a reveal ("n = 6"), even if 6 also appears as a given
                    if (isIdentifier(left) && ExactExpr.eval(rhsRaw) == rhs && !hasOperator(rhsRaw) && answers.any { it == rhs }) {
                        issues += "equation '$left = $rhsRaw' shows the answer"
                    } else if (rhs !in givens) {
                        issues += "equation '$left = $rhsRaw' shows the answer"
                    }
                }
            }
        }
        return issues
    }

    private fun stripAnswerEquals(text: String, answers: List<Rational>): String {
        val t = text.replace("−", "-").replace("–", "-")
        val idx = t.lastIndexOf('=')
        if (idx < 0) return text
        val rhs = t.substring(idx + 1).trim().trimEnd('.')
        val v = ExactExpr.eval(rhs) ?: Rational.parse(rhs.replace(" ", ""))
        return if (v != null && answers.any { it == v }) text.substring(0, text.lastIndexOf('=')) else text
    }

    private fun hasOperator(text: String): Boolean =
        Regex("""[+\-×*·÷/^]|\b(?:times|over)\b""").containsMatchIn(text.trim().let { if (it.startsWith("-")) it.drop(1) else it })

    private fun hasLetter(text: String): Boolean = text.any { it.isLetter() }

    private fun isIdentifier(text: String): Boolean =
        Regex("""^[A-Za-z][A-Za-z0-9_∞λμσ₀¹²³]*$""").matches(text.replace(" ", "").replace("_", "").replace("∞", "a").replace("̄", ""))

    private fun isNumericFunction(text: String): Boolean {
        val s = text.replace(" ", "")
        // GCF(24,30), |10-(-4)|, √16, LCM(6,8)
        return Regex("""^[A-Za-z]+\([0-9,.\-+\-×*÷/^]+\)$""").matches(s) ||
            Regex("""^\|[^|]+\|$""").matches(s) ||
            s.startsWith("√")
    }

    private fun splitSentences(text: String): List<String> =
        text.split(Regex("""(?<=[.!?])\s+""")).map { it.trim() }.filter { it.isNotEmpty() }

    private val numberRegex = Regex(
        """[+\-]?(?:\d{1,3}(?:,\d{3})+|\d+)(?:\.\d+)?(?:\s+\d+/\d+)?|[+\-]?\d+/\d+|[+\-]?\.\d+"""
    )
}
