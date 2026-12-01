package com.example.data.repository

import com.example.data.local.CachedFoundationEntity
import com.example.data.local.CachedLessonEntity
import com.example.data.local.CachedStandardEntity
import com.example.data.local.Lesson
import com.example.data.local.LessonCacheDao
import com.example.data.local.LessonCompletionStatus
import com.example.data.local.LessonDao
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.FoundationalLesson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.MathTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for offline [Lesson] progress and cached [InteractiveLesson] + standards
 * content stored in Room, abstracting [LessonDao] and [LessonCacheDao] for ViewModels and
 * domain repositories.
 */
@Singleton
class LessonRepository @Inject constructor(
    private val lessonDao: LessonDao,
    private val lessonCacheDao: LessonCacheDao?
) {
    constructor(lessonDao: LessonDao) : this(lessonDao, null)

    val allLessonsFlow: Flow<List<Lesson>> = lessonDao.observeAllLessons()

    val offlineLessonsFlow: Flow<List<Lesson>> = lessonDao.observeOfflineLessons()

    val completedLessonCountFlow: Flow<Int> = lessonDao.observeCompletedLessonCount()

    val averageProgressFlow: Flow<Float> = lessonDao.observeAverageProgress().map { it ?: 0f }

    val cachedLessonsWithStandardsFlow: Flow<List<InteractiveLesson>> =
        lessonCacheDao?.observeAllCachedLessonsWithStandards()
            ?.map { list -> list.map { it.toDomain() } }
            ?: flowOf(emptyList())

    val cachedLessonCountFlow: Flow<Int> =
        lessonCacheDao?.observeCachedLessonCount() ?: flowOf(0)

    val cachedStandardCountFlow: Flow<Int> =
        lessonCacheDao?.observeCachedStandardCount() ?: flowOf(0)

    val cachedFoundationsFlow: Flow<List<FoundationalLesson>> =
        lessonCacheDao?.observeAllCachedFoundations()
            ?.map { list -> list.map { it.toDomain() } }
            ?: flowOf(FoundationalLessonsCatalog.modules)

    val reviewedFoundationCountFlow: Flow<Int> =
        lessonCacheDao?.observeReviewedFoundationCount() ?: flowOf(0)

    fun observeLessonById(id: String): Flow<Lesson?> = lessonDao.observeLessonById(id)

    fun observeLessonForTier(
        tier: MathTier,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): Flow<Lesson?> {
        val lessonId = LessonCatalog.lessonForTier(tier, track).id
        return lessonDao.observeLessonById(lessonId)
    }

    fun observeLessonsByCategory(category: String): Flow<List<Lesson>> =
        lessonDao.observeLessonsByCategory(category)

    fun observeLessonsByCompletionStatus(status: LessonCompletionStatus): Flow<List<Lesson>> =
        lessonDao.observeLessonsByCompletionStatus(status.name)

    fun observeCachedLesson(lessonId: String): Flow<InteractiveLesson?> =
        lessonCacheDao?.observeCachedLessonWithStandards(lessonId)?.map { it?.toDomain() }
            ?: flowOf(null)

    fun observeCachedLessonForTier(
        tier: MathTier,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): Flow<InteractiveLesson?> {
        val resolvedTrack = if (tier.ibTopics != null) track else HighSchoolTrack.CCSSM_TRADITIONAL
        return lessonCacheDao
            ?.observeCachedLessonForTierAndTrack(tier.level, resolvedTrack.name)
            ?.map { it?.toDomain() }
            ?: flowOf(null)
    }

    fun observeCachedStandardsForLesson(lessonId: String): Flow<List<CachedStandardEntity>> =
        lessonCacheDao?.observeCachedStandardsForLesson(lessonId) ?: flowOf(emptyList())

    suspend fun getAllLessons(): List<Lesson> = lessonDao.getAllLessons()

    suspend fun getLessonById(id: String): Lesson? = lessonDao.getLessonById(id)

    suspend fun getLessonsByCategory(category: String): List<Lesson> =
        lessonDao.getLessonsByCategory(category)

    suspend fun ensureBundledLessonsSeeded(nowMillis: Long = System.currentTimeMillis()) {
        val bundledLessons = LessonCatalog.allModuleEntries().map { (track, lesson) ->
            Lesson.fromInteractiveLesson(
                lesson = lesson,
                track = track,
                nowMillis = nowMillis
            )
        }
        lessonDao.insertLessonsIfAbsent(bundledLessons)
    }

    /**
     * Populates Room's `cached_lessons` and `cached_standards` tables with all bundled math
     * lessons, worked examples, standard mini-lessons, and 3-tier escalating checks so the entire
     * curriculum renders and operates offline directly from local storage.
     */
    suspend fun ensureLessonsAndStandardsCached(
        forceRefresh: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val cacheDao = lessonCacheDao ?: return
        val entries = LessonCatalog.allModuleEntries()
        val expectedLessons = entries.size
        val expectedStandards = entries.sumOf { (_, lesson) -> lesson.standardTopics.size }

        val existingRows = cacheDao.getAllCachedLessonRows()
        val existingStandardCount = cacheDao.getTotalCachedStandardCount()
        val needsLessonPopulation = forceRefresh ||
            existingRows.size < expectedLessons ||
            existingStandardCount < expectedStandards ||
            existingRows.any { it.cacheVersion < CachedLessonEntity.CURRENT_CACHE_VERSION }

        if (needsLessonPopulation) {
            val existingOfflineFlags = existingRows.associate { it.id to it.isCachedOffline }
            val lessonEntities = entries.map { (track, lesson) ->
                val offlineFlag = if (forceRefresh) {
                    true
                } else {
                    existingOfflineFlags[lesson.id] ?: true
                }
                CachedLessonEntity.fromDomain(
                    lesson = lesson,
                    track = track,
                    isCachedOffline = offlineFlag,
                    nowMillis = nowMillis
                )
            }
            val standardEntities = entries.flatMap { (track, lesson) ->
                val offlineFlag = if (forceRefresh) {
                    true
                } else {
                    existingOfflineFlags[lesson.id] ?: true
                }
                CachedStandardEntity.fromLesson(
                    lesson = lesson,
                    track = track,
                    isCachedOffline = offlineFlag,
                    nowMillis = nowMillis
                )
            }
            cacheDao.upsertLessonsWithStandards(
                lessons = lessonEntities,
                standards = standardEntities
            )
        }

        val bundledFoundations = FoundationalLessonsCatalog.modules
        val existingFoundations = cacheDao.getAllCachedFoundations()
        val needsFoundationPopulation = forceRefresh ||
            existingFoundations.size < bundledFoundations.size ||
            existingFoundations.any { it.cacheVersion < CachedLessonEntity.CURRENT_CACHE_VERSION }

        if (needsFoundationPopulation) {
            val existingReviewedById = existingFoundations.associateBy { it.id }
            val foundationEntities = bundledFoundations.map { item ->
                val prev = existingReviewedById[item.id]
                CachedFoundationEntity.fromDomain(
                    lesson = item,
                    isReviewed = prev?.isReviewed ?: false,
                    reviewedAtMillis = prev?.reviewedAtMillis,
                    nowMillis = nowMillis
                )
            }
            cacheDao.upsertCachedFoundations(foundationEntities)
        }
    }

    suspend fun getAllCachedFoundations(): List<FoundationalLesson> {
        val cacheDao = lessonCacheDao ?: return FoundationalLessonsCatalog.modules
        val rows = cacheDao.getAllCachedFoundations()
        return if (rows.isEmpty()) FoundationalLessonsCatalog.modules else rows.map { it.toDomain() }
    }

    suspend fun getCachedFoundation(foundationId: String): FoundationalLesson? {
        val cached = lessonCacheDao?.getCachedFoundation(foundationId)?.toDomain()
        return cached ?: FoundationalLessonsCatalog.modules.firstOrNull { it.id == foundationId }
    }

    suspend fun markFoundationReviewed(
        foundationId: String,
        isReviewed: Boolean = true,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val cacheDao = lessonCacheDao ?: return
        if (cacheDao.getCachedFoundation(foundationId) == null) {
            ensureLessonsAndStandardsCached(forceRefresh = false, nowMillis = nowMillis)
        }
        cacheDao.markFoundationReviewed(
            id = foundationId,
            isReviewed = isReviewed,
            reviewedAtMillis = if (isReviewed) nowMillis else null
        )
    }

    suspend fun resetFoundationReviews() {
        lessonCacheDao?.resetAllFoundationReviews()
    }

    suspend fun cacheLesson(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        isCachedOffline: Boolean = true,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val cacheDao = lessonCacheDao ?: return
        val lessonEntity = CachedLessonEntity.fromDomain(
            lesson = lesson,
            track = track,
            isCachedOffline = isCachedOffline,
            nowMillis = nowMillis
        )
        val standardEntities = CachedStandardEntity.fromLesson(
            lesson = lesson,
            track = track,
            isCachedOffline = isCachedOffline,
            nowMillis = nowMillis
        )
        cacheDao.upsertLessonsWithStandards(
            lessons = listOf(lessonEntity),
            standards = standardEntities
        )
    }

    suspend fun getCachedLesson(lessonId: String): InteractiveLesson? =
        lessonCacheDao?.getCachedLessonWithStandards(lessonId)?.toDomain()

    suspend fun getCachedLessonForTier(
        tier: MathTier,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): InteractiveLesson {
        val resolvedTrack = if (tier.ibTopics != null) track else HighSchoolTrack.CCSSM_TRADITIONAL
        val cached = lessonCacheDao
            ?.getCachedLessonForTierAndTrack(tier.level, resolvedTrack.name)
            ?.toDomain()
        if (cached != null) return cached

        val bundled = LessonCatalog.lessonForTier(tier, track)
        cacheLesson(bundled, resolvedTrack)
        return bundled
    }

    suspend fun getAllCachedLessons(): List<InteractiveLesson> =
        lessonCacheDao?.getAllCachedLessonsWithStandards()?.map { it.toDomain() } ?: emptyList()

    suspend fun getCachedStandardsForLesson(lessonId: String): List<CachedStandardEntity> =
        lessonCacheDao?.getCachedStandardsForLesson(lessonId) ?: emptyList()

    suspend fun getCachedStandard(lessonId: String, standardCode: String): CachedStandardEntity? =
        lessonCacheDao?.getCachedStandard(lessonId, standardCode)

    suspend fun ensureLessonSeeded(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (lessonDao.getLessonById(lesson.id) == null) {
            lessonDao.upsertLesson(
                Lesson.fromInteractiveLesson(
                    lesson = lesson,
                    track = track,
                    nowMillis = nowMillis
                )
            )
        }
        val cacheDao = lessonCacheDao
        if (cacheDao != null && cacheDao.getCachedLessonWithStandards(lesson.id) == null) {
            cacheLesson(lesson, track, isCachedOffline = true, nowMillis = nowMillis)
        }
    }

    suspend fun upsertLesson(lesson: Lesson) {
        lessonDao.upsertLesson(lesson)
    }

    suspend fun markLessonOpened(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureLessonSeeded(lesson, track, nowMillis)
        val existing = lessonDao.getLessonById(lesson.id) ?: return
        if (!existing.isCompleted) {
            val nextProgress = maxOf(existing.progress, 0.25f)
            lessonDao.updateLessonProgress(
                id = lesson.id,
                progress = nextProgress,
                progressPercent = (nextProgress * 100f).toInt(),
                completionStatus = LessonCompletionStatus.IN_PROGRESS.name,
                isCompleted = false,
                lastUpdatedAtMillis = nowMillis,
                completedAtMillis = null
            )
        }
    }

    suspend fun updateLessonProgress(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        progress: Float,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureLessonSeeded(lesson, track, nowMillis)
        val existing = lessonDao.getLessonById(lesson.id) ?: return
        val clamped = progress.coerceIn(0f, 1f)
        val nextProgress = if (existing.isCompleted) 1.0f else maxOf(existing.progress, clamped)
        val isNowCompleted = existing.isCompleted || nextProgress >= 1.0f
        val status = when {
            isNowCompleted -> LessonCompletionStatus.COMPLETED
            nextProgress > 0f -> LessonCompletionStatus.IN_PROGRESS
            else -> LessonCompletionStatus.NOT_STARTED
        }
        lessonDao.updateLessonProgress(
            id = lesson.id,
            progress = nextProgress,
            progressPercent = if (isNowCompleted) 100 else (nextProgress * 100f).toInt(),
            completionStatus = status.name,
            isCompleted = isNowCompleted,
            lastUpdatedAtMillis = nowMillis,
            completedAtMillis = if (isNowCompleted) existing.completedAtMillis ?: nowMillis else null
        )
    }

    suspend fun recordLessonInteraction(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        param1: Float?,
        param2: Float?,
        selectedCheckOptionIndex: Int?,
        checkpointPassed: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val interactionProgress = when {
            checkpointPassed -> 0.75f
            selectedCheckOptionIndex != null || param1 != null || param2 != null -> 0.50f
            else -> 0.25f
        }
        updateLessonProgress(
            lesson = lesson,
            track = track,
            progress = interactionProgress,
            nowMillis = nowMillis
        )
    }

    suspend fun recordStandardQuickCheckProgress(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        completedStandardCount: Int,
        totalStandardCount: Int,
        totalMasterySteps: Int = completedStandardCount * 3,
        maxMasterySteps: Int = totalStandardCount * 3,
        mainCheckpointPassed: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val masteryRatio = when {
            maxMasterySteps > 0 -> totalMasterySteps.coerceIn(0, maxMasterySteps).toFloat() / maxMasterySteps.toFloat()
            totalStandardCount > 0 -> completedStandardCount.coerceIn(0, totalStandardCount).toFloat() / totalStandardCount.toFloat()
            else -> 0f
        }
        // Theory open is 25%; remaining 75% is per-standard 3/3 mastery.
        // The removed lesson checkpoint quiz no longer gates module completion.
        val computedProgress = 0.25f + (0.75f * masteryRatio)
        updateLessonProgress(
            lesson = lesson,
            track = track,
            progress = computedProgress,
            nowMillis = nowMillis
        )
    }

    suspend fun markLessonCompleted(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureLessonSeeded(lesson, track, nowMillis)
        lessonDao.updateLessonProgress(
            id = lesson.id,
            progress = 1.0f,
            progressPercent = 100,
            completionStatus = LessonCompletionStatus.COMPLETED.name,
            isCompleted = true,
            lastUpdatedAtMillis = nowMillis,
            completedAtMillis = nowMillis
        )
    }

    suspend fun setOfflineCacheStatus(
        lessonId: String,
        isOfflineCached: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val updatedRows = lessonDao.updateOfflineCacheStatus(
            id = lessonId,
            isOfflineCached = isOfflineCached,
            cachedAtMillis = if (isOfflineCached) nowMillis else 0L
        )
        lessonCacheDao?.setLessonAndStandardsOfflineFlag(
            lessonId = lessonId,
            isCachedOffline = isOfflineCached,
            verifiedAtMillis = nowMillis
        )
        return updatedRows > 0
    }

    suspend fun deleteLessonById(id: String) {
        lessonDao.deleteLessonById(id)
    }

    suspend fun clearAllLessons() {
        lessonDao.clearAll()
    }

    suspend fun clearOfflineContentCache() {
        lessonCacheDao?.clearAllCachedLessons()
    }
}
