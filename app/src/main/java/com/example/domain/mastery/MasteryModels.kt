package com.example.domain.mastery

import com.example.domain.model.MathTier

enum class MasteryStage {
    NOT_STARTED,
    LEARNED,
    PRACTICED,
    MASTERED,
    RETAINED;

    fun isAtLeast(other: MasteryStage): Boolean = ordinal >= other.ordinal

    val badgeLabel: String
        get() = when (this) {
            NOT_STARTED -> "Not started"
            LEARNED -> "Learned"
            PRACTICED -> "Practiced"
            MASTERED -> "Mastered"
            RETAINED -> "Retained"
        }
}

enum class MasteryDifficulty {
    BASIC,
    MEDIUM,
    HARD;

    val ladderIndex: Int
        get() = ordinal

    companion object {
        fun fromLadderIndex(index: Int): MasteryDifficulty =
            entries[index.coerceIn(0, entries.lastIndex)]
    }
}

enum class MasteryItemKind {
    GUIDED,
    PRACTICE,
    MIXED_CHECK,
    REVIEW,
    INTERLEAVED
}

data class TaggedChoice(
    val answer: String,
    val misconceptionId: String? = null,
    val explanation: String? = null
)

data class MasteryProblemMeta(
    val standardCode: String,
    val subSkillId: String,
    val difficulty: MasteryDifficulty,
    val itemKind: MasteryItemKind,
    val hintsAllowed: Boolean,
    val taggedChoices: List<TaggedChoice> = emptyList(),
    val skillTitle: String? = null,
    val stepLabel: String? = null,
    /** True for "why / is this allowed / spot the error / always-sometimes-never" understanding items. */
    val conceptual: Boolean = false
) {
    fun explanationFor(userAnswer: String): String? {
        val trimmed = userAnswer.trim()
        return taggedChoices.firstOrNull { choice ->
            choice.misconceptionId != null &&
                choice.answer.trim().equals(trimmed, ignoreCase = true)
        }?.explanation
    }
}

/** One explicitly stated rule or property and why it is true. */
data class RuleAndWhy(
    val rule: String,
    val why: String
)

data class LessonWorkedExample(
    val problem: String,
    val steps: List<String>,
    val conclusion: String
)

data class SubSkillLesson(
    val explanation: String,
    val explanationChunks: List<String> = emptyList(),
    val whyItMatters: String = "",
    val watchOut: List<String> = emptyList(),
    val recap: String = "",
    val workedExample: LessonWorkedExample,
    val realWorldApplication: String,
    val visualTypeName: String? = "LINEAR_SLOPE"
) {
    val chunks: List<String>
        get() = explanationChunks.ifEmpty { listOf(explanation).filter { it.isNotBlank() } }

    val workedExampleText: String
        get() = workedExample.problem
}

data class MasterySubSkill(
    val id: String,
    val standardCode: String,
    val title: String,
    val description: String,
    val sortOrder: Int,
    val officialWording: String? = null,
    val lesson: SubSkillLesson,
    /** Standard codes that must reach [MasterySequence.READY_STAGE] before this sub-skill is practiced. */
    val requiresStandards: List<String> = emptyList()
)

data class MasteryStandard(
    val code: String,
    val grade: Int,
    val clusterCode: String,
    val clusterTitle: String,
    val officialWording: String,
    val officialExamples: List<String>,
    val officialFootnote: String? = null,
    val prerequisites: List<String>,
    val subSkills: List<MasterySubSkill>,
    /** Position in the Grade 6 teaching sequence (lower comes first); 0 means unspecified. */
    val teachingOrder: Int = 0,
    val unit: Int = 0,
    val unitTitle: String = "",
    /** The rules/properties of this standard, each with the reason it works (“Rules & why”). */
    val rulesAndWhy: List<RuleAndWhy> = emptyList()
) {
    val tier: MathTier
        get() = if (grade <= 6) MathTier.GRADE_6_CCSSM else MathTier.GRADE_7_CCSSM

    val officialStatement: String
        get() = buildString {
            append(officialWording)
            if (officialExamples.isNotEmpty()) {
                append(" For example, ")
                append(officialExamples.joinToString(" "))
            }
            if (!officialFootnote.isNullOrBlank()) {
                append(" (")
                append(officialFootnote)
                append(")")
            }
        }
}

data class MasteryCurriculum(
    val schemaVersion: Int,
    val pilotId: String,
    val sourceTitle: String,
    val sourceUrl: String,
    val sourceRetrieved: String,
    val standards: List<MasteryStandard>
) {
    val standardsByCode: Map<String, MasteryStandard> = standards.associateBy { it.code }
    val subSkillsById: Map<String, MasterySubSkill> =
        standards.flatMap { it.subSkills }.associateBy { it.id }

    fun standardsForGrade(grade: Int): List<MasteryStandard> =
        standards.filter { it.grade == grade }

    fun prerequisitesOf(code: String): List<MasteryStandard> =
        standardsByCode[code]?.prerequisites?.mapNotNull { standardsByCode[it] }.orEmpty()
}

data class SubSkillProgress(
    val subSkillId: String,
    val standardCode: String,
    val attemptCount: Int = 0,
    val correctCount: Int = 0,
    val consecutiveCorrect: Int = 0,
    val lastCorrectAtMillis: Long? = null,
    val lastMissMisconception: String? = null,
    val mixedCheckPassed: Boolean = false,
    val lessonOpenedAtMillis: Long? = null,
    val updatedAtMillis: Long = 0L
) {
    val lessonOpened: Boolean get() = lessonOpenedAtMillis != null
}

data class StandardMasteryProgress(
    val standardCode: String,
    val stage: MasteryStage = MasteryStage.NOT_STARTED,
    val lessonOpenedAtMillis: Long? = null,
    val learnedAtMillis: Long? = null,
    val practicedAtMillis: Long? = null,
    val masteredAtMillis: Long? = null,
    val retainedAtMillis: Long? = null,
    val practiceLadderIndex: Int = 0,
    val consecutiveMisses: Int = 0,
    val reviewIndex: Int = 0,
    val nextReviewEpochDay: Long? = null,
    val suggestedPrerequisiteCode: String? = null,
    val subSkillProgress: Map<String, SubSkillProgress> = emptyMap(),
    val updatedAtMillis: Long = 0L
) {
    val lessonOpened: Boolean get() = lessonOpenedAtMillis != null
}

data class PilotTierAdvanceStatus(
    val tierLevel: Int,
    val requiredCodes: List<String>,
    val allMastered: Boolean,
    val retainedCount: Int,
    val retainedFraction: Float,
    val meetsRetentionThreshold: Boolean,
    val eligible: Boolean
)

object MasterySchedule {
    val REVIEW_OFFSETS_DAYS: List<Int> = listOf(1, 3, 7, 21, 60)
    const val RETENTION_THRESHOLD = 0.80f
    const val CONSECUTIVE_MISSES_FOR_REMEDIATION = 2
}
