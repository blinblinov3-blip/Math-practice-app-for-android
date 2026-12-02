package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.mastery.SubSkillProgress

@Entity(tableName = "mastery_standards")
data class MasteryStandardEntity(
    @PrimaryKey val code: String,
    val grade: Int,
    val clusterCode: String,
    val clusterTitle: String,
    val officialWording: String,
    val officialExamplesJson: String,
    val officialFootnote: String? = null,
    val sortOrder: Int
)

@Entity(
    tableName = "mastery_sub_skills",
    primaryKeys = ["id"],
    indices = [Index(value = ["standardCode"])]
)
data class MasterySubSkillEntity(
    val id: String,
    val standardCode: String,
    val title: String,
    val description: String,
    val sortOrder: Int,
    val officialWording: String? = null,
    val explanation: String,
    val workedExample: String,
    val realWorldApplication: String
)

@Entity(
    tableName = "mastery_prerequisites",
    primaryKeys = ["standardCode", "prerequisiteCode"],
    indices = [Index(value = ["prerequisiteCode"])]
)
data class MasteryPrerequisiteEntity(
    val standardCode: String,
    val prerequisiteCode: String
)

@Entity(
    tableName = "mastery_standard_progress",
    primaryKeys = ["standardCode"],
    indices = [
        Index(value = ["stage"]),
        Index(value = ["nextReviewEpochDay"])
    ]
)
data class MasteryStandardProgressEntity(
    val standardCode: String,
    val stage: String = MasteryStage.NOT_STARTED.name,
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
    val updatedAtMillis: Long = 0L,
    /** The grade pack this standard belongs to (added in DB v20; progress stays keyed by code). */
    @ColumnInfo(defaultValue = DEFAULT_PACK_ID) val packId: String = DEFAULT_PACK_ID
) {
    fun toDomain(subSkills: Map<String, SubSkillProgress> = emptyMap()): StandardMasteryProgress =
        StandardMasteryProgress(
            standardCode = standardCode,
            stage = MasteryStage.entries.firstOrNull { it.name == stage } ?: MasteryStage.NOT_STARTED,
            lessonOpenedAtMillis = lessonOpenedAtMillis,
            learnedAtMillis = learnedAtMillis,
            practicedAtMillis = practicedAtMillis,
            masteredAtMillis = masteredAtMillis,
            retainedAtMillis = retainedAtMillis,
            practiceLadderIndex = practiceLadderIndex,
            consecutiveMisses = consecutiveMisses,
            reviewIndex = reviewIndex,
            nextReviewEpochDay = nextReviewEpochDay,
            suggestedPrerequisiteCode = suggestedPrerequisiteCode,
            subSkillProgress = subSkills,
            updatedAtMillis = updatedAtMillis
        )

    companion object {
        fun fromDomain(progress: StandardMasteryProgress): MasteryStandardProgressEntity =
            MasteryStandardProgressEntity(
                standardCode = progress.standardCode,
                stage = progress.stage.name,
                lessonOpenedAtMillis = progress.lessonOpenedAtMillis,
                learnedAtMillis = progress.learnedAtMillis,
                practicedAtMillis = progress.practicedAtMillis,
                masteredAtMillis = progress.masteredAtMillis,
                retainedAtMillis = progress.retainedAtMillis,
                practiceLadderIndex = progress.practiceLadderIndex,
                consecutiveMisses = progress.consecutiveMisses,
                reviewIndex = progress.reviewIndex,
                nextReviewEpochDay = progress.nextReviewEpochDay,
                suggestedPrerequisiteCode = progress.suggestedPrerequisiteCode,
                updatedAtMillis = progress.updatedAtMillis,
                packId = packIdFor(progress.standardCode)
            )
    }
}

@Entity(
    tableName = "mastery_sub_skill_progress",
    primaryKeys = ["subSkillId"],
    indices = [Index(value = ["standardCode"])]
)
data class MasterySubSkillProgressEntity(
    val subSkillId: String,
    val standardCode: String,
    val attemptCount: Int = 0,
    val correctCount: Int = 0,
    val consecutiveCorrect: Int = 0,
    val lastCorrectAtMillis: Long? = null,
    val lastMissMisconception: String? = null,
    val mixedCheckPassed: Boolean = false,
    val lessonOpenedAtMillis: Long? = null,
    val updatedAtMillis: Long = 0L,
    @ColumnInfo(defaultValue = DEFAULT_PACK_ID) val packId: String = DEFAULT_PACK_ID
) {
    fun toDomain(): SubSkillProgress = SubSkillProgress(
        subSkillId = subSkillId,
        standardCode = standardCode,
        attemptCount = attemptCount,
        correctCount = correctCount,
        consecutiveCorrect = consecutiveCorrect,
        lastCorrectAtMillis = lastCorrectAtMillis,
        lastMissMisconception = lastMissMisconception,
        mixedCheckPassed = mixedCheckPassed,
        lessonOpenedAtMillis = lessonOpenedAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    companion object {
        fun fromDomain(progress: SubSkillProgress): MasterySubSkillProgressEntity =
            MasterySubSkillProgressEntity(
                subSkillId = progress.subSkillId,
                standardCode = progress.standardCode,
                attemptCount = progress.attemptCount,
                correctCount = progress.correctCount,
                consecutiveCorrect = progress.consecutiveCorrect,
                lastCorrectAtMillis = progress.lastCorrectAtMillis,
                lastMissMisconception = progress.lastMissMisconception,
                mixedCheckPassed = progress.mixedCheckPassed,
                lessonOpenedAtMillis = progress.lessonOpenedAtMillis,
                updatedAtMillis = progress.updatedAtMillis,
                packId = packIdFor(progress.standardCode)
            )
    }
}

/** Progress rows written before grade packs existed belong to the built-in Grade 6 pack. */
const val DEFAULT_PACK_ID = "ccssm-grade-6"

internal fun packIdFor(code: String): String = com.example.domain.packs.GradePacks.registry.packIdFor(code)
