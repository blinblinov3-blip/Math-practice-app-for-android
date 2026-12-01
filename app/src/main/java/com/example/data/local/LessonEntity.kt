package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier

enum class LessonCompletionStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED
}

@Entity(
    tableName = "lessons",
    indices = [
        Index(value = ["category"]),
        Index(value = ["tierLevel"]),
        Index(value = ["completionStatus"]),
        Index(value = ["isCompleted"]),
        Index(value = ["isOfflineCached"])
    ]
)
data class Lesson(
    @PrimaryKey val id: String,
    val lessonTitle: String,
    val category: String,
    val tierLevel: Int,
    val highSchoolTrack: String = HighSchoolTrack.CCSSM_TRADITIONAL.name,
    val standardBadge: String = "",
    val progress: Float = 0f,
    val progressPercent: Int = 0,
    val completionStatus: String = LessonCompletionStatus.NOT_STARTED.name,
    val isCompleted: Boolean = false,
    val isOfflineCached: Boolean = true,
    val offlineCachedAtMillis: Long = 0L,
    val lastUpdatedAtMillis: Long = 0L,
    val completedAtMillis: Long? = null
) {
    fun parsedCompletionStatus(): LessonCompletionStatus =
        LessonCompletionStatus.entries.firstOrNull { it.name == completionStatus }
            ?: LessonCompletionStatus.NOT_STARTED

    companion object {
        fun categoryFor(tier: MathTier, track: HighSchoolTrack): String = when (tier.stage) {
            MathStage.MIDDLE_SCHOOL -> "CCSSM Grades 6–8"
            MathStage.HIGH_SCHOOL -> when (track) {
                HighSchoolTrack.CCSSM_TRADITIONAL -> "CCSSM Traditional (9–11)"
                HighSchoolTrack.IB_MATHEMATICS -> "IB Mathematics (9–11)"
            }
            MathStage.A_LEVEL_FURTHER -> "Cambridge A-Level Further Math"
            MathStage.UNIVERSITY -> "University (ABET & NCEES)"
        }

        fun fromInteractiveLesson(
            lesson: InteractiveLesson,
            track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
            progress: Float = 0f,
            completionStatus: LessonCompletionStatus = LessonCompletionStatus.NOT_STARTED,
            isOfflineCached: Boolean = true,
            nowMillis: Long = System.currentTimeMillis()
        ): Lesson {
            val clampedProgress = progress.coerceIn(0f, 1f)
            val completed = completionStatus == LessonCompletionStatus.COMPLETED || clampedProgress >= 1f
            val resolvedStatus = if (completed) LessonCompletionStatus.COMPLETED else completionStatus
            return Lesson(
                id = lesson.id,
                lessonTitle = lesson.title,
                category = categoryFor(lesson.tier, track),
                tierLevel = lesson.tier.level,
                highSchoolTrack = track.name,
                standardBadge = lesson.standardBadge,
                progress = if (completed) 1f else clampedProgress,
                progressPercent = if (completed) 100 else (clampedProgress * 100f).toInt(),
                completionStatus = resolvedStatus.name,
                isCompleted = completed,
                isOfflineCached = isOfflineCached,
                offlineCachedAtMillis = if (isOfflineCached) nowMillis else 0L,
                lastUpdatedAtMillis = nowMillis,
                completedAtMillis = if (completed) nowMillis else null
            )
        }
    }
}
