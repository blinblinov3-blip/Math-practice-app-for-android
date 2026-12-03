package com.example.course.domain

import com.example.domain.math.AnswerGrader
import com.example.domain.math.Rational
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType

/** OATutor variabilization: `@{name}` is replaced with the variant's value; an unknown name is an error. */
object Variabilization {
    private val token = Regex("""@\{([A-Za-z_][A-Za-z0-9_]*)\}""")

    fun apply(text: String, values: Map<String, String>): String = token.replace(text) { m ->
        values[m.groupValues[1]] ?: throw CourseFormatException("Unknown variable @{${m.groupValues[1]}} in \"$text\"")
    }

    fun names(text: String): Set<String> = token.findAll(text).map { it.groupValues[1] }.toSet()

    fun valuesFor(problem: OatProblem, variant: Int): Map<String, String> =
        problem.variabilization.mapValues { (_, list) -> list[variant] }

    internal fun applyAny(v: Any?, values: Map<String, String>): Any? = when (v) {
        is String -> apply(v, values)
        is List<*> -> v.map { applyAny(it, values) }
        is Map<*, *> -> v.entries.associate { it.key to applyAny(it.value, values) }
        else -> v
    }
}

data class ResolvedHint(
    val id: String,
    val kind: PathwayEntry.Kind,
    val title: String,
    val text: String,
    val dependencies: List<String>,
    val bottomOut: Boolean,
    val scaffoldType: StepType?,
    val scaffoldAnswers: List<String>,
    val scaffoldChoices: List<String>
)

data class ResolvedMisconception(val rule: MisconceptionRule, val value: String?, val feedback: String)
data class ResolvedWorkedStep(val label: String, val expr: String)

/** What the learner gave. */
sealed interface CourseResponse {
    data class Typed(val raw: String) : CourseResponse
    data class Choice(val choice: String) : CourseResponse
    data class Multi(val choices: Set<String>) : CourseResponse
}

data class MisconceptionFeedback(val text: String, val source: String, val eedi: EediMisconception?)

data class GradeResult(val correct: Boolean, val feedback: List<MisconceptionFeedback>)

/**
 * One question as the learner sees it: a step of an OATutor problem with a chosen variant. Everything listed in
 * [preSubmitTexts] may be shown before Check; the bottom-out hint, misconception feedback, worked steps and
 * explanation are only shown after it (enforced by [HintGate] and the UI, and audited in tests).
 */
data class CourseItem(
    val problem: OatProblem,
    val step: OatStep,
    val variant: Int,
    val prompt: String,
    val answers: List<String>,
    val choices: List<String>,
    val figure: FigureSpec?,
    val hints: List<ResolvedHint>,
    val misconceptions: List<ResolvedMisconception>,
    val workedSteps: List<ResolvedWorkedStep>,
    val explanation: String
) {
    val key: String get() = "${step.id}#v$variant"
    val skillId: String get() = step.skillId
    val track: Track get() = step.track
    val tier: Int get() = step.tier
    val type: StepType get() = step.type
    val answerKind: AnswerKind get() = if (type == StepType.TEXT_BOX) AnswerKind.TYPED else AnswerKind.CHOICE

    /** Hints that may be opened before submitting (never a bottom-out hint). */
    val preSubmitHints: List<ResolvedHint> get() = hints.filterNot { it.bottomOut }

    /** The answer, as shown after submitting. */
    val answerDisplay: String
        get() = when (type) {
            StepType.TEXT_BOX -> answers.first() + (step.unit?.let { " $it" } ?: "")
            StepType.MULTIPLE_CHOICE -> answers.first()
            StepType.MULTIPLE_SELECT -> answers.joinToString("\n")
        }

    /** Every string visible before submit, labelled, for the no-leak audit. */
    fun preSubmitTexts(): List<Pair<String, String>> {
        val out = mutableListOf("problem.title" to problem.title, "prompt" to prompt)
        if (problem.body.isNotBlank()) out += "problem.body" to problem.body
        figure?.let { f ->
            out += "figure.alt" to f.alt
            f.props.forEach { (k, v) -> if (v is String && k != "rows") out += "figure.$k" to v }
            (f.props["labels"] as? List<*>)?.forEach { l -> (l as? Map<*, *>)?.get("text")?.let { out += "figure.label" to it.toString() } }
        }
        choices.forEachIndexed { i, c -> out += "choice[$i]" to c }
        preSubmitHints.forEach { h ->
            out += "hint:${h.id}.title" to h.title
            out += "hint:${h.id}" to h.text
            h.scaffoldChoices.forEach { out += "hint:${h.id}.choice" to it }
        }
        return out
    }

    fun asMathProblem(): MathProblem = MathProblem(
        id = key, tier = MathTier.GRADE_6_CCSSM, topicTag = "", prompt = prompt, formulaDisplay = "",
        inputType = if (type == StepType.TEXT_BOX) ProblemInputType.NUMERIC else ProblemInputType.CHOICE,
        options = choices, correctAnswer = answers.first(), acceptedAliases = answers.drop(1),
        hint = preSubmitHints.joinToString(" ") { it.text }, solutionSteps = emptyList()
    )

    fun grade(response: CourseResponse, eedi: EediSubset): GradeResult {
        val correct = isCorrect(response)
        if (correct) return GradeResult(true, emptyList())
        val matched = misconceptions.filter { matches(it, response) }
        val ordered = when (type) {
            StepType.MULTIPLE_SELECT -> matched.sortedBy { it.rule.whenKind.ordinal }.take(3)
            else -> matched.take(1)
        }
        return GradeResult(false, ordered.map { m ->
            MisconceptionFeedback(m.feedback, m.rule.source, m.rule.eediId?.let { eedi.misconceptions[it] })
        })
    }

    fun isCorrect(response: CourseResponse): Boolean = when (type) {
        StepType.TEXT_BOX -> response is CourseResponse.Typed && AnswerGrader.isCorrect(asMathProblem(), response.raw)
        StepType.MULTIPLE_CHOICE -> response is CourseResponse.Choice && answers.any { it == response.choice }
        StepType.MULTIPLE_SELECT -> response is CourseResponse.Multi && response.choices == answers.toSet()
    }

    private fun matches(m: ResolvedMisconception, response: CourseResponse): Boolean = when (m.rule.whenKind) {
        MisconceptionRule.When.ANSWER -> when (response) {
            is CourseResponse.Typed -> {
                val user = AnswerGrader.parseNumber(response.raw)
                val want = m.value?.let { Rational.parse(it) }
                user != null && want != null && user == want
            }
            is CourseResponse.Choice -> response.choice == m.value
            is CourseResponse.Multi -> false
        }
        MisconceptionRule.When.SELECTED -> response is CourseResponse.Multi && m.value in response.choices
        MisconceptionRule.When.MISSED -> response is CourseResponse.Multi && m.value != null && m.value in answers && m.value !in response.choices
        MisconceptionRule.When.ONLY_ONE -> response is CourseResponse.Multi && response.choices.size == 1 && answers.size > 1
    }

    companion object {
        /**
         * Resolves a step for one variant. MultipleChoice choices are shuffled with a seed so the correct choice
         * is not always in the same place; select-all choices keep the source order (IM lists them A–E).
         */
        fun resolve(problem: OatProblem, step: OatStep, variant: Int, shuffleSeed: Long? = null): CourseItem {
            require(variant in 0 until problem.variantCount) { "variant $variant out of range for ${problem.id}" }
            val values = Variabilization.valuesFor(problem, variant)
            fun v(s: String) = Variabilization.apply(s, values)
            val choices = step.choices.map(::v).let { c ->
                if (shuffleSeed != null && step.type == StepType.MULTIPLE_CHOICE) c.shuffled(java.util.Random(shuffleSeed)) else c
            }
            val figure = step.figure?.let { f ->
                @Suppress("UNCHECKED_CAST")
                FigureSpec(f.type, Variabilization.applyAny(f.props, values) as Map<String, Any?>, v(f.alt))
            }
            return CourseItem(
                problem = problem, step = step, variant = variant,
                prompt = v(listOf(problem.body, step.body).filter { it.isNotBlank() }.joinToString("\n\n")),
                answers = step.answers.map(::v), choices = choices, figure = figure,
                hints = step.pathway.map { h ->
                    ResolvedHint(h.id, h.kind, v(h.title), v(h.text), h.dependencies, h.bottomOut, h.scaffoldType,
                        h.scaffoldAnswers.map(::v), h.scaffoldChoices.map(::v))
                },
                misconceptions = step.misconceptions.map { m -> ResolvedMisconception(m, m.value?.let(::v), v(m.feedback)) },
                workedSteps = step.workedSteps.map { ResolvedWorkedStep(v(it.label), v(it.expr)) },
                explanation = v(step.explanation)
            )
        }
    }
}

/**
 * OATutor-style hint pathway with the course's no-leak rule: hints open one at a time in pathway order (an entry
 * also waits for its listed dependencies), and a bottom-out hint can never be opened before the answer is
 * submitted. After submitting, every hint is visible.
 */
class HintGate(private val hints: List<ResolvedHint>) {

    fun visible(opened: Set<String>, submitted: Boolean): List<ResolvedHint> =
        if (submitted) hints else hints.filter { it.id in opened && !it.bottomOut }

    /** The next hint the learner may open, or null when none remain before submit. */
    fun next(opened: Set<String>, submitted: Boolean): ResolvedHint? {
        if (submitted) return null
        return hints.firstOrNull { h ->
            h.id !in opened && !h.bottomOut && h.dependencies.all { it in opened } &&
                hints.takeWhile { it.id != h.id }.filterNot { it.bottomOut }.all { it.id in opened }
        }
    }

    fun canOpen(id: String, opened: Set<String>, submitted: Boolean): Boolean = next(opened, submitted)?.id == id

    fun hasLockedAnswerHint(): Boolean = hints.any { it.bottomOut }
}

/** Scaffold checks reuse the exact grader. */
object ScaffoldGrader {
    fun isCorrect(hint: ResolvedHint, raw: String): Boolean {
        if (hint.kind != PathwayEntry.Kind.SCAFFOLD) return false
        return when (hint.scaffoldType) {
            StepType.TEXT_BOX -> AnswerGrader.isCorrect(
                MathProblem(id = hint.id, tier = MathTier.GRADE_6_CCSSM, topicTag = "", prompt = hint.text, formulaDisplay = "",
                    inputType = ProblemInputType.NUMERIC, correctAnswer = hint.scaffoldAnswers.first(),
                    acceptedAliases = hint.scaffoldAnswers.drop(1), hint = "", solutionSteps = emptyList()), raw)
            else -> hint.scaffoldAnswers.any { it == raw }
        }
    }
}
