package com.example.domain.model

import com.example.domain.mastery.MasteryProblemMeta

enum class ProblemInputType {
    NUMERIC,
    CHOICE
}

enum class ProblemComplexity(val label: String) {
    STANDARD("Standard"),
    MULTI_STEP("Multi-Step"),
    SYNTHESIS("Combined Concepts")
}

data class MathProblem(
    val id: String,
    val tier: MathTier,
    val topicTag: String,
    val prompt: String,
    val formulaDisplay: String,
    val inputType: ProblemInputType,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val acceptedAliases: List<String> = emptyList(),
    val hint: String,
    val solutionSteps: List<String>,
    val complexity: ProblemComplexity = ProblemComplexity.STANDARD,
    val combinedConcepts: List<String> = emptyList(),
    val isScenarioExtraction: Boolean = false,
    val scenarioDomain: String? = null,
    val masteryMeta: MasteryProblemMeta? = null
)

data class DailyProblemState(
    val index: Int,
    val problem: MathProblem,
    val userAnswer: String? = null,
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false
)
