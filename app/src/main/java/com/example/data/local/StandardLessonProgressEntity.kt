package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import com.example.domain.model.HighSchoolTrack

@Entity(
    tableName = "standard_lesson_progress",
    primaryKeys = ["moduleId", "standardCode"],
    indices = [
        Index(value = ["moduleId"]),
        Index(value = ["tierLevel"]),
        Index(value = ["isCompleted"])
    ]
)
data class StandardLessonProgressEntity(
    val moduleId: String,
    val standardCode: String,
    val tierLevel: Int,
    val highSchoolTrack: String = HighSchoolTrack.CCSSM_TRADITIONAL.name,
    val selectedOptionIndex: Int? = null,
    val masteryCount: Int = 0,
    val variantOffset: Int = 0,
    val attemptCount: Int = 0,
    val lastAttemptCorrect: Boolean? = null,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val howToOpenedAtMillis: Long? = null,
    val updatedAtMillis: Long = 0L
)
