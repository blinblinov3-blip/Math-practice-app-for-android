package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson

enum class LessonModuleStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED
}

enum class ModuleOfflineStatus {
    NOT_CACHED,
    OFFLINE_READY,
    PENDING_SYNC,
    SYNCED
}

@Entity(
    tableName = "lesson_progress",
    indices = [
        Index(value = ["tierLevel"]),
        Index(value = ["isCompleted"]),
        Index(value = ["isOfflineAvailable"]),
        Index(value = ["offlineStatus"]),
        Index(value = ["lastAccessedAtMillis"])
    ]
)
data class LessonProgressEntity(
    @PrimaryKey val moduleId: String,
    val tierLevel: Int,
    val highSchoolTrack: String = HighSchoolTrack.CCSSM_TRADITIONAL.name,
    val title: String,
    val standardBadge: String,
    val keyFormula: String,
    val status: String = LessonModuleStatus.NOT_STARTED.name,
    val isCompleted: Boolean = false,
    val checkpointAttempted: Boolean = false,
    val checkpointPassed: Boolean = false,
    val selectedCheckOptionIndex: Int? = null,
    val savedParam1: Float? = null,
    val savedParam2: Float? = null,
    val completionCount: Int = 0,
    val lastOpenedEpochDay: Long? = null,
    val completedEpochDay: Long? = null,
    val lastAccessedAtMillis: Long = 0L,
    val completedAtMillis: Long? = null,
    val isOfflineAvailable: Boolean = true,
    val offlineStatus: String = ModuleOfflineStatus.OFFLINE_READY.name,
    val offlineCachedAtMillis: Long = 0L,
    val needsSync: Boolean = false,
    val lastSyncedAtMillis: Long? = null
) {
    fun parsedStatus(): LessonModuleStatus =
        LessonModuleStatus.entries.firstOrNull { it.name == status } ?: LessonModuleStatus.NOT_STARTED

    fun parsedOfflineStatus(): ModuleOfflineStatus =
        ModuleOfflineStatus.entries.firstOrNull { it.name == offlineStatus } ?: ModuleOfflineStatus.OFFLINE_READY

    companion object {
        fun fromLesson(
            lesson: InteractiveLesson,
            track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
            cachedAtMillis: Long = System.currentTimeMillis()
        ): LessonProgressEntity = LessonProgressEntity(
            moduleId = lesson.id,
            tierLevel = lesson.tier.level,
            highSchoolTrack = track.name,
            title = lesson.title,
            standardBadge = lesson.standardBadge,
            keyFormula = lesson.keyFormula,
            status = LessonModuleStatus.NOT_STARTED.name,
            isCompleted = false,
            checkpointAttempted = false,
            checkpointPassed = false,
            selectedCheckOptionIndex = null,
            savedParam1 = null,
            savedParam2 = null,
            completionCount = 0,
            lastOpenedEpochDay = null,
            completedEpochDay = null,
            lastAccessedAtMillis = 0L,
            completedAtMillis = null,
            isOfflineAvailable = true,
            offlineStatus = ModuleOfflineStatus.OFFLINE_READY.name,
            offlineCachedAtMillis = cachedAtMillis,
            needsSync = false,
            lastSyncedAtMillis = null
        )
    }
}
