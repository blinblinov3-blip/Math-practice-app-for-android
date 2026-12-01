package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MathProblemDao {
    @Query("SELECT * FROM math_problems WHERE epochDay = :epochDay ORDER BY problemIndex ASC")
    fun observeProblemsForDay(epochDay: Long): Flow<List<MathProblem>>

    @Query("SELECT * FROM math_problems WHERE epochDay = :epochDay ORDER BY problemIndex ASC")
    suspend fun getProblemsForDay(epochDay: Long): List<MathProblem>

    @Query("SELECT * FROM math_problems WHERE difficultyLevel = :difficultyLevel ORDER BY epochDay DESC, problemIndex ASC")
    fun observeProblemsByDifficulty(difficultyLevel: Int): Flow<List<MathProblem>>

    @Query("SELECT * FROM math_problems WHERE isCompleted = 1 ORDER BY completedAtMillis DESC")
    fun observeCompletedProblems(): Flow<List<MathProblem>>

    @Query("SELECT COUNT(*) FROM math_problems WHERE isCompleted = 1")
    fun observeCompletedProblemCount(): Flow<Int>

    @Query("SELECT * FROM math_problems WHERE isCompleted = 1 AND difficultyLevel = :difficultyLevel ORDER BY completedAtMillis DESC")
    suspend fun getCompletedProblemsForTier(difficultyLevel: Int): List<MathProblem>

    @Query("SELECT * FROM math_problems WHERE id = :id LIMIT 1")
    suspend fun getProblemById(id: String): MathProblem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProblem(problem: MathProblem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProblems(problems: List<MathProblem>)

    @Query(
        "UPDATE math_problems SET isCompleted = 1, completionStatus = :completionStatus, isCorrect = :isCorrect, userAnswer = :userAnswer, completedAtMillis = :completedAtMillis WHERE id = :id"
    )
    suspend fun markProblemCompleted(
        id: String,
        completionStatus: String,
        isCorrect: Boolean,
        userAnswer: String,
        completedAtMillis: Long
    ): Int

    @Query("DELETE FROM math_problems WHERE epochDay = :epochDay AND isCompleted = 0")
    suspend fun deleteIncompleteForDay(epochDay: Long)

    @Transaction
    suspend fun replaceIncompleteForDay(epochDay: Long, replacements: List<MathProblem>) {
        deleteIncompleteForDay(epochDay)
        if (replacements.isNotEmpty()) {
            upsertProblems(replacements)
        }
    }

    @Query("DELETE FROM math_problems WHERE epochDay = :epochDay AND problemIndex = :problemIndex AND isCompleted = 0 AND id != :keepId")
    suspend fun deleteIncompleteAtSlot(epochDay: Long, problemIndex: Int, keepId: String)

    @Query("DELETE FROM math_problems")
    suspend fun clearAll()
}

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgress(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(progress: UserProgressEntity)

    @Query("DELETE FROM user_progress")
    suspend fun clearAll()
}

@Dao
interface StreakDao {
    @Query("SELECT * FROM streak_data WHERE id = 1 LIMIT 1")
    fun observeStreak(): Flow<StreakEntity?>

    @Query("SELECT * FROM streak_data WHERE id = 1 LIMIT 1")
    suspend fun getStreak(): StreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreak(streak: StreakEntity)

    @Query("DELETE FROM streak_data")
    suspend fun clearAll()
}

@Dao
interface DailySessionDao {
    @Query("SELECT * FROM daily_sessions ORDER BY epochDay DESC")
    fun observeAllSessions(): Flow<List<DailySessionEntity>>

    @Query("SELECT * FROM daily_sessions WHERE epochDay = :epochDay LIMIT 1")
    fun observeSession(epochDay: Long): Flow<DailySessionEntity?>

    @Query("SELECT * FROM daily_sessions WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getSession(epochDay: Long): DailySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: DailySessionEntity)

    @Query("DELETE FROM daily_sessions")
    suspend fun clearAll()
}

@Dao
interface ProblemAttemptDao {
    @Query("SELECT * FROM problem_attempts WHERE epochDay = :epochDay AND isBonus = 0 ORDER BY problemIndex ASC")
    fun observeDailyAttemptsForDay(epochDay: Long): Flow<List<ProblemAttemptEntity>>

    @Query("SELECT * FROM problem_attempts ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeRecentAttempts(limit: Int = 30): Flow<List<ProblemAttemptEntity>>

    @Query("SELECT * FROM problem_attempts WHERE tierLevel = :tierLevel ORDER BY timestampMillis DESC")
    fun observeAttemptsByTier(tierLevel: Int): Flow<List<ProblemAttemptEntity>>

    @Query("SELECT COUNT(*) FROM problem_attempts")
    fun observeTotalAttemptCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM problem_attempts WHERE isCorrect = 1")
    fun observeTotalCorrectCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttempt(attempt: ProblemAttemptEntity)

    @Query("DELETE FROM problem_attempts")
    suspend fun clearAll()
}

@Dao
interface TierProgressDao {
    @Query("SELECT * FROM tier_progress ORDER BY tierLevel ASC")
    fun observeAllTierProgress(): Flow<List<TierProgressEntity>>

    @Query("SELECT * FROM tier_progress WHERE tierLevel = :tierLevel LIMIT 1")
    suspend fun getTierProgress(tierLevel: Int): TierProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTierProgress(progress: TierProgressEntity)

    @Query("DELETE FROM tier_progress")
    suspend fun clearAll()
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress ORDER BY tierLevel ASC, moduleId ASC")
    fun observeAllModules(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE tierLevel = :tierLevel ORDER BY moduleId ASC")
    fun observeModulesForTier(tierLevel: Int): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE moduleId = :moduleId LIMIT 1")
    fun observeModule(moduleId: String): Flow<LessonProgressEntity?>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE isCompleted = 1")
    fun observeCompletedModuleCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE isOfflineAvailable = 1")
    fun observeOfflineAvailableCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE needsSync = 1")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT * FROM lesson_progress WHERE moduleId = :moduleId LIMIT 1")
    suspend fun getModule(moduleId: String): LessonProgressEntity?

    @Query("SELECT * FROM lesson_progress ORDER BY tierLevel ASC, moduleId ASC")
    suspend fun getAllModules(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE isOfflineAvailable = 1 ORDER BY tierLevel ASC, moduleId ASC")
    suspend fun getOfflineAvailableModules(): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE needsSync = 1 ORDER BY lastAccessedAtMillis DESC")
    suspend fun getModulesPendingSync(): List<LessonProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModule(module: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModules(modules: List<LessonProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertModulesIfAbsent(modules: List<LessonProgressEntity>)

    @Query(
        "UPDATE lesson_progress SET status = CASE WHEN isCompleted = 1 THEN 'COMPLETED' ELSE 'IN_PROGRESS' END, lastOpenedEpochDay = :epochDay, lastAccessedAtMillis = :accessedAtMillis WHERE moduleId = :moduleId"
    )
    suspend fun markModuleOpened(
        moduleId: String,
        epochDay: Long,
        accessedAtMillis: Long
    ): Int

    @Query(
        "UPDATE lesson_progress SET status = CASE WHEN isCompleted = 1 THEN 'COMPLETED' ELSE 'IN_PROGRESS' END, savedParam1 = :param1, savedParam2 = :param2, selectedCheckOptionIndex = :selectedCheckOptionIndex, checkpointAttempted = :checkpointAttempted, checkpointPassed = :checkpointPassed, needsSync = 1, offlineStatus = :offlineStatus, lastAccessedAtMillis = :accessedAtMillis WHERE moduleId = :moduleId"
    )
    suspend fun updateInteractiveProgress(
        moduleId: String,
        param1: Float?,
        param2: Float?,
        selectedCheckOptionIndex: Int?,
        checkpointAttempted: Boolean,
        checkpointPassed: Boolean,
        offlineStatus: String = ModuleOfflineStatus.PENDING_SYNC.name,
        accessedAtMillis: Long
    ): Int

    @Query(
        "UPDATE lesson_progress SET status = 'COMPLETED', isCompleted = 1, completionCount = completionCount + 1, completedEpochDay = :epochDay, completedAtMillis = :completedAtMillis, lastAccessedAtMillis = :completedAtMillis, needsSync = 1, offlineStatus = :offlineStatus WHERE moduleId = :moduleId"
    )
    suspend fun markModuleCompleted(
        moduleId: String,
        epochDay: Long,
        completedAtMillis: Long,
        offlineStatus: String = ModuleOfflineStatus.PENDING_SYNC.name
    ): Int

    @Query(
        "UPDATE lesson_progress SET isOfflineAvailable = :isOfflineAvailable, offlineStatus = :offlineStatus, offlineCachedAtMillis = :cachedAtMillis WHERE moduleId = :moduleId"
    )
    suspend fun updateOfflineState(
        moduleId: String,
        isOfflineAvailable: Boolean,
        offlineStatus: String,
        cachedAtMillis: Long
    ): Int

    @Query(
        "UPDATE lesson_progress SET needsSync = 0, offlineStatus = CASE WHEN isOfflineAvailable = 1 THEN 'SYNCED' ELSE offlineStatus END, lastSyncedAtMillis = :syncedAtMillis WHERE needsSync = 1"
    )
    suspend fun markAllSynced(syncedAtMillis: Long): Int

    @Query("DELETE FROM lesson_progress WHERE moduleId = :moduleId")
    suspend fun deleteModule(moduleId: String)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY tierLevel ASC, id ASC")
    fun observeAllLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE category = :category ORDER BY tierLevel ASC, id ASC")
    fun observeLessonsByCategory(category: String): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE completionStatus = :completionStatus ORDER BY tierLevel ASC, id ASC")
    fun observeLessonsByCompletionStatus(completionStatus: String): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE isOfflineCached = 1 ORDER BY tierLevel ASC, id ASC")
    fun observeOfflineLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    fun observeLessonById(id: String): Flow<Lesson?>

    @Query("SELECT COUNT(*) FROM lessons WHERE isCompleted = 1")
    fun observeCompletedLessonCount(): Flow<Int>

    @Query("SELECT AVG(progress) FROM lessons")
    fun observeAverageProgress(): Flow<Float?>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    suspend fun getLessonById(id: String): Lesson?

    @Query("SELECT * FROM lessons ORDER BY tierLevel ASC, id ASC")
    suspend fun getAllLessons(): List<Lesson>

    @Query("SELECT * FROM lessons WHERE category = :category ORDER BY tierLevel ASC, id ASC")
    suspend fun getLessonsByCategory(category: String): List<Lesson>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(lesson: Lesson)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessons(lessons: List<Lesson>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLessonsIfAbsent(lessons: List<Lesson>)

    @Query(
        "UPDATE lessons SET progress = :progress, progressPercent = :progressPercent, completionStatus = :completionStatus, isCompleted = :isCompleted, lastUpdatedAtMillis = :lastUpdatedAtMillis, completedAtMillis = COALESCE(:completedAtMillis, completedAtMillis) WHERE id = :id"
    )
    suspend fun updateLessonProgress(
        id: String,
        progress: Float,
        progressPercent: Int,
        completionStatus: String,
        isCompleted: Boolean,
        lastUpdatedAtMillis: Long,
        completedAtMillis: Long?
    ): Int

    @Query(
        "UPDATE lessons SET isOfflineCached = :isOfflineCached, offlineCachedAtMillis = :cachedAtMillis, lastUpdatedAtMillis = :cachedAtMillis WHERE id = :id"
    )
    suspend fun updateOfflineCacheStatus(
        id: String,
        isOfflineCached: Boolean,
        cachedAtMillis: Long
    ): Int

    @Query("DELETE FROM lessons WHERE id = :id")
    suspend fun deleteLessonById(id: String)

    @Query("DELETE FROM lessons")
    suspend fun clearAll()
}

@Dao
interface StandardLessonProgressDao {
    @Query("SELECT * FROM standard_lesson_progress ORDER BY tierLevel ASC, moduleId ASC, standardCode ASC")
    fun observeAllStandardProgress(): Flow<List<StandardLessonProgressEntity>>

    @Query("SELECT * FROM standard_lesson_progress WHERE moduleId = :moduleId ORDER BY standardCode ASC")
    fun observeStandardsForModule(moduleId: String): Flow<List<StandardLessonProgressEntity>>

    @Query("SELECT * FROM standard_lesson_progress WHERE moduleId = :moduleId ORDER BY standardCode ASC")
    suspend fun getStandardsForModule(moduleId: String): List<StandardLessonProgressEntity>

    @Query("SELECT * FROM standard_lesson_progress WHERE moduleId = :moduleId AND standardCode = :standardCode LIMIT 1")
    suspend fun getStandardProgress(moduleId: String, standardCode: String): StandardLessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStandardProgress(entry: StandardLessonProgressEntity)

    @Query("DELETE FROM standard_lesson_progress")
    suspend fun clearAll()
}

@Dao
interface LessonCacheDao {
    @Transaction
    @Query("SELECT * FROM cached_lessons ORDER BY tierLevel ASC, id ASC")
    fun observeAllCachedLessonsWithStandards(): Flow<List<CachedLessonWithStandards>>

    @Transaction
    @Query("SELECT * FROM cached_lessons WHERE id = :lessonId LIMIT 1")
    fun observeCachedLessonWithStandards(lessonId: String): Flow<CachedLessonWithStandards?>

    @Transaction
    @Query("SELECT * FROM cached_lessons WHERE tierLevel = :tierLevel AND highSchoolTrack = :highSchoolTrack LIMIT 1")
    fun observeCachedLessonForTierAndTrack(
        tierLevel: Int,
        highSchoolTrack: String
    ): Flow<CachedLessonWithStandards?>

    @Query("SELECT * FROM cached_standards WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    fun observeCachedStandardsForLesson(lessonId: String): Flow<List<CachedStandardEntity>>

    @Query("SELECT * FROM cached_standards WHERE tierLevel = :tierLevel AND highSchoolTrack = :highSchoolTrack ORDER BY orderIndex ASC")
    fun observeCachedStandardsForTierAndTrack(
        tierLevel: Int,
        highSchoolTrack: String
    ): Flow<List<CachedStandardEntity>>

    @Query("SELECT COUNT(*) FROM cached_lessons WHERE isCachedOffline = 1")
    fun observeCachedLessonCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cached_standards WHERE isCachedOffline = 1")
    fun observeCachedStandardCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM cached_lessons ORDER BY tierLevel ASC, id ASC")
    suspend fun getAllCachedLessonsWithStandards(): List<CachedLessonWithStandards>

    @Transaction
    @Query("SELECT * FROM cached_lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getCachedLessonWithStandards(lessonId: String): CachedLessonWithStandards?

    @Transaction
    @Query("SELECT * FROM cached_lessons WHERE tierLevel = :tierLevel AND highSchoolTrack = :highSchoolTrack LIMIT 1")
    suspend fun getCachedLessonForTierAndTrack(
        tierLevel: Int,
        highSchoolTrack: String
    ): CachedLessonWithStandards?

    @Query("SELECT * FROM cached_standards WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    suspend fun getCachedStandardsForLesson(lessonId: String): List<CachedStandardEntity>

    @Query("SELECT * FROM cached_standards WHERE lessonId = :lessonId AND standardCode = :standardCode LIMIT 1")
    suspend fun getCachedStandard(lessonId: String, standardCode: String): CachedStandardEntity?

    @Query("SELECT * FROM cached_lessons")
    suspend fun getAllCachedLessonRows(): List<CachedLessonEntity>

    @Query("SELECT COUNT(*) FROM cached_lessons")
    suspend fun getTotalCachedLessonCount(): Int

    @Query("SELECT COUNT(*) FROM cached_standards")
    suspend fun getTotalCachedStandardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedLessons(lessons: List<CachedLessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedStandards(standards: List<CachedStandardEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCachedLessonsIfAbsent(lessons: List<CachedLessonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCachedStandardsIfAbsent(standards: List<CachedStandardEntity>)

    @Transaction
    suspend fun upsertLessonsWithStandards(
        lessons: List<CachedLessonEntity>,
        standards: List<CachedStandardEntity>
    ) {
        if (lessons.isNotEmpty()) {
            upsertCachedLessons(lessons)
        }
        if (standards.isNotEmpty()) {
            upsertCachedStandards(standards)
        }
    }

    @Transaction
    suspend fun insertLessonsWithStandardsIfAbsent(
        lessons: List<CachedLessonEntity>,
        standards: List<CachedStandardEntity>
    ) {
        if (lessons.isNotEmpty()) {
            insertCachedLessonsIfAbsent(lessons)
        }
        if (standards.isNotEmpty()) {
            insertCachedStandardsIfAbsent(standards)
        }
    }

    @Query("UPDATE cached_lessons SET isCachedOffline = :isCachedOffline, lastVerifiedAtMillis = :verifiedAtMillis WHERE id = :lessonId")
    suspend fun updateLessonCacheAvailability(
        lessonId: String,
        isCachedOffline: Boolean,
        verifiedAtMillis: Long
    ): Int

    @Query("UPDATE cached_standards SET isCachedOffline = :isCachedOffline WHERE lessonId = :lessonId")
    suspend fun updateStandardsCacheAvailability(
        lessonId: String,
        isCachedOffline: Boolean
    ): Int

    @Transaction
    suspend fun setLessonAndStandardsOfflineFlag(
        lessonId: String,
        isCachedOffline: Boolean,
        verifiedAtMillis: Long
    ): Int {
        val updated = updateLessonCacheAvailability(lessonId, isCachedOffline, verifiedAtMillis)
        updateStandardsCacheAvailability(lessonId, isCachedOffline)
        return updated
    }

    @Query("DELETE FROM cached_lessons")
    suspend fun clearAllCachedLessons()

    @Query("SELECT * FROM cached_foundations ORDER BY orderIndex ASC")
    fun observeAllCachedFoundations(): Flow<List<CachedFoundationEntity>>

    @Query("SELECT * FROM cached_foundations ORDER BY orderIndex ASC")
    suspend fun getAllCachedFoundations(): List<CachedFoundationEntity>

    @Query("SELECT * FROM cached_foundations WHERE id = :id LIMIT 1")
    suspend fun getCachedFoundation(id: String): CachedFoundationEntity?

    @Query("SELECT COUNT(*) FROM cached_foundations")
    suspend fun getTotalCachedFoundationCount(): Int

    @Query("SELECT COUNT(*) FROM cached_foundations")
    fun observeCachedFoundationCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cached_foundations WHERE isReviewed = 1")
    fun observeReviewedFoundationCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedFoundations(foundations: List<CachedFoundationEntity>)

    @Query("UPDATE cached_foundations SET isReviewed = :isReviewed, reviewedAtMillis = :reviewedAtMillis WHERE id = :id")
    suspend fun markFoundationReviewed(
        id: String,
        isReviewed: Boolean = true,
        reviewedAtMillis: Long?
    ): Int

    @Query("UPDATE cached_foundations SET isReviewed = 0, reviewedAtMillis = NULL")
    suspend fun resetAllFoundationReviews()
}


