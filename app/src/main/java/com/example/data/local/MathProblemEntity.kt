package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import com.example.domain.mastery.MasteryMetaJson
import com.example.domain.model.MathProblem as DomainMathProblem

enum class ProblemCompletionStatus {
    PENDING,
    CORRECT,
    INCORRECT
}

@Entity(
    tableName = "math_problems",
    indices = [
        Index(value = ["epochDay"]),
        Index(value = ["isCompleted"]),
        Index(value = ["difficultyLevel"]),
        Index(value = ["epochDay", "problemIndex"])
    ]
)
data class MathProblem(
    @PrimaryKey val id: String,
    val content: String,
    val difficultyLevel: Int,
    val solution: String,
    val isCompleted: Boolean = false,
    val completionStatus: String = ProblemCompletionStatus.PENDING.name,
    val epochDay: Long,
    val problemIndex: Int,
    val gradeBand: String,
    val topicTag: String,
    val prompt: String,
    val formulaDisplay: String,
    val inputType: String,
    val options: List<String>,
    val acceptedAliases: List<String>,
    val hint: String,
    val solutionSteps: List<String>,
    val complexity: String = ProblemComplexity.STANDARD.name,
    val combinedConcepts: List<String> = emptyList(),
    val isScenarioExtraction: Boolean = false,
    val scenarioDomain: String? = null,
    val masteryMetaJson: String? = null,
    val isCorrect: Boolean = false,
    val userAnswer: String? = null,
    val completedAtMillis: Long? = null
) {
    fun toDomain(): DomainMathProblem {
        val tier = MathTier.fromLevel(difficultyLevel)
        val parsedInputType = ProblemInputType.entries.firstOrNull { it.name == inputType }
            ?: ProblemInputType.NUMERIC
        val parsedComplexity = ProblemComplexity.entries.firstOrNull { it.name == complexity }
            ?: ProblemComplexity.STANDARD
        return DomainMathProblem(
            id = id,
            tier = tier,
            topicTag = topicTag,
            prompt = prompt,
            formulaDisplay = formulaDisplay,
            inputType = parsedInputType,
            options = options,
            correctAnswer = solution,
            acceptedAliases = acceptedAliases,
            hint = hint,
            solutionSteps = solutionSteps,
            complexity = parsedComplexity,
            combinedConcepts = combinedConcepts,
            isScenarioExtraction = isScenarioExtraction,
            scenarioDomain = scenarioDomain,
            masteryMeta = MasteryMetaJson.parse(masteryMetaJson)
        )
    }

    companion object {
        fun fromDomain(
            problem: DomainMathProblem,
            epochDay: Long,
            problemIndex: Int,
            isCompleted: Boolean = false,
            isCorrect: Boolean = false,
            userAnswer: String? = null,
            completedAtMillis: Long? = null
        ): MathProblem {
            val status = when {
                !isCompleted -> ProblemCompletionStatus.PENDING.name
                isCorrect -> ProblemCompletionStatus.CORRECT.name
                else -> ProblemCompletionStatus.INCORRECT.name
            }
            return MathProblem(
                id = problem.id,
                content = "${problem.prompt}\n${problem.formulaDisplay}",
                difficultyLevel = problem.tier.level,
                solution = problem.correctAnswer,
                isCompleted = isCompleted,
                completionStatus = status,
                epochDay = epochDay,
                problemIndex = problemIndex,
                gradeBand = problem.tier.gradeBand,
                topicTag = problem.topicTag,
                prompt = problem.prompt,
                formulaDisplay = problem.formulaDisplay,
                inputType = problem.inputType.name,
                options = problem.options,
                acceptedAliases = problem.acceptedAliases,
                hint = problem.hint,
                solutionSteps = problem.solutionSteps,
                complexity = problem.complexity.name,
                combinedConcepts = problem.combinedConcepts,
                isScenarioExtraction = problem.isScenarioExtraction,
                scenarioDomain = problem.scenarioDomain,
                masteryMetaJson = MasteryMetaJson.stringify(problem.masteryMeta),
                isCorrect = isCorrect,
                userAnswer = userAnswer,
                completedAtMillis = completedAtMillis
            )
        }
    }
}
