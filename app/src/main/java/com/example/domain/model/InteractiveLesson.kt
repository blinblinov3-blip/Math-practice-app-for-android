package com.example.domain.model

enum class LessonVisualType {
    LINEAR_SLOPE,
    SYSTEM_INTERSECT,
    PARABOLA_VERTEX,
    TRIG_WAVE,
    LIMIT_SECANT,
    MATRIX_TRANSFORM,
    TANGENT_DERIVATIVE,
    RIEMANN_INTEGRAL,
    EIGEN_STRETCH,
    GRADIENT_CONTOUR,
    ODE_EQUILIBRIUM,
    ODE_OSCILLATOR,
    FOURIER_MODES,
    PDE_HEAT,
    GEOMETRY_CIRCLE,
    MECHANICS_PROJECTILE,
    DISTRIBUTION_CURVE,
    NUMERICAL_APPROX
}

data class ParameterSpec(
    val label: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float,
    val unit: String = ""
)

data class WorkedExample(
    val problem: String,
    val steps: List<String>,
    val conclusion: String
)

enum class StandardCheckDifficulty(val label: String, val stepNumber: Int) {
    REGULAR("Regular", 1),
    INCREASED("Increased", 2),
    MAXIMUM("Maximum", 3);

    companion object {
        fun forMasteryCount(masteryCount: Int): StandardCheckDifficulty = when (masteryCount.coerceIn(0, 2)) {
            0 -> REGULAR
            1 -> INCREASED
            else -> MAXIMUM
        }
    }
}

data class StandardQuickCheck(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: StandardCheckDifficulty
)

data class StandardMiniLesson(
    val standardCode: String,
    val title: String,
    val summary: String,
    val keyFormula: String,
    val miniExample: WorkedExample,
    val realWorldApplication: String = "",
    val regularChecks: List<StandardQuickCheck>,
    val increasedChecks: List<StandardQuickCheck>,
    val maximumChecks: List<StandardQuickCheck>
) {
    fun checksForDifficulty(difficulty: StandardCheckDifficulty): List<StandardQuickCheck> = when (difficulty) {
        StandardCheckDifficulty.REGULAR -> regularChecks
        StandardCheckDifficulty.INCREASED -> increasedChecks
        StandardCheckDifficulty.MAXIMUM -> maximumChecks
    }

    fun activeCheck(masteryCount: Int, variantOffset: Int): StandardQuickCheck {
        val difficulty = StandardCheckDifficulty.forMasteryCount(masteryCount)
        val pool = checksForDifficulty(difficulty)
        val idx = ((variantOffset % pool.size) + pool.size) % pool.size
        return pool[idx]
    }

    val quickCheckQuestion: String get() = regularChecks.first().question
    val quickCheckOptions: List<String> get() = regularChecks.first().options
    val quickCheckCorrectIndex: Int get() = regularChecks.first().correctIndex
    val quickCheckExplanation: String get() = regularChecks.first().explanation
}

data class MisconceptionNote(
    val misconception: String,
    val whyItHappens: String,
    val correctionStrategy: String
)

data class PedagogicalTheorySpec(
    val formalTheory: List<String> = emptyList(),
    val nctmConceptBridge: String = "",
    val nctmRepresentations: List<String> = emptyList(),
    val nctmInquiryPrompts: List<String> = emptyList(),
    val amteProgressionLink: String = "",
    val amteMisconceptions: List<MisconceptionNote> = emptyList()
)

data class FoundationalLesson(
    val id: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val standardTag: String,
    val coreFormulaBanner: String,
    val intuition: String,
    val axiomsAndTheorems: List<String>,
    val nctmConceptBridge: String,
    val nctmRepresentations: List<String>,
    val nctmInquiryPrompts: List<String>,
    val amteProgressionLink: String,
    val amteMisconceptions: List<MisconceptionNote>,
    val workedExample: WorkedExample,
    val realWorldConnection: String,
    val isReviewed: Boolean = false
)

data class InteractiveLesson(
    val id: String,
    val tier: MathTier,
    val title: String,
    val subtitle: String,
    val intuition: String,
    val keyFormula: String,
    val engineeringNote: String,
    val visualType: LessonVisualType,
    val param1: ParameterSpec,
    val param2: ParameterSpec,
    val workedExample: WorkedExample,
    val checkQuestion: String,
    val checkOptions: List<String>,
    val checkCorrectIndex: Int,
    val checkExplanation: String,
    val standardBadge: String = tier.standardBadge,
    val standardTopics: List<StandardTopic> = tier.topics,
    val standardLessons: List<StandardMiniLesson> = emptyList(),
    val theorySpec: PedagogicalTheorySpec = PedagogicalTheorySpec()
)
