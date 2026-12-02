package com.example.domain.mastery

import com.example.domain.math.AnswerGrader
import com.example.domain.math.PreSubmitCopy
import com.example.domain.math.Rational
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType

/**
 * Last-line safety net applied to every generated mastery item (any grade, any level) in
 * [RpMasteryGenerators.generate]. Generators should already be correct (the property test suite
 * fails if they are not); this guard makes sure a learner never sees a duplicate option, a
 * missing correct option, or a "misconception" distractor that is actually the right answer.
 */
object GeneratorGuards {

    private fun norm(s: String): String = s.trim().lowercase().replace("−", "-").replace(" ", "")

    fun sanitize(problem: MathProblem): MathProblem {
        val correct = norm(problem.correctAnswer)
        val meta = problem.masteryMeta
        val cleanedTagged = meta?.taggedChoices
            ?.filterNot { it.misconceptionId != null && norm(it.answer) == correct }
            ?.distinctBy { norm(it.answer) }
        val options = if (problem.inputType == ProblemInputType.CHOICE) {
            val distinct = problem.options.distinctBy { norm(it) }
            if (distinct.none { norm(it) == correct }) distinct + problem.correctAnswer else distinct
        } else {
            problem.options
        }
        val prompt = withAnswerFormat(problem)
        val built = if (options == problem.options && cleanedTagged == meta?.taggedChoices && prompt == problem.prompt) problem else problem.copy(
            prompt = prompt,
            options = options,
            masteryMeta = meta?.copy(taggedChoices = cleanedTagged.orEmpty())
        )
        return PreSubmitCopy.sanitized(built)
    }

    /**
     * An exact answer that cannot be written as a finite decimal (2/3, 16/9, ...) must say how to enter it,
     * otherwise a learner who types 0.67 is marked wrong for a reason the question never gave. The suffix names
     * both accepted ways: the exact fraction, or a decimal rounded to the stated place.
     */
    fun withAnswerFormat(problem: MathProblem): String =
        if (problem.inputType != ProblemInputType.NUMERIC) problem.prompt else promptWithAnswerFormat(problem.prompt, problem.correctAnswer)

    fun promptWithAnswerFormat(prompt: String, correctAnswer: String): String {
        if (AnswerGrader.roundingWords.containsMatchIn(prompt) || AnswerGrader.fractionWords.containsMatchIn(prompt)) return prompt
        val value = Rational.parse(correctAnswer.trim().removePrefix("$")) ?: return prompt
        if (value.isTerminating) return prompt
        return prompt.trimEnd() + " Give an exact fraction (like ${value.toAnswerString()}) or round to the nearest hundredth."
    }
}
