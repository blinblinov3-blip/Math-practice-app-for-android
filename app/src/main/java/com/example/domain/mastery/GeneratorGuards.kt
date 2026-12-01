package com.example.domain.mastery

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
        if (options == problem.options && cleanedTagged == meta?.taggedChoices) return problem
        return problem.copy(
            options = options,
            masteryMeta = meta?.copy(taggedChoices = cleanedTagged.orEmpty())
        )
    }
}
