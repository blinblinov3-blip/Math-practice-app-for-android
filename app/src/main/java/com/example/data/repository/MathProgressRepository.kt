package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.DailySessionDao
import com.example.data.local.DailySessionEntity
import com.example.data.local.Lesson
import com.example.data.local.LessonModuleStatus
import com.example.data.local.LessonProgressDao
import com.example.data.local.LessonProgressEntity
import com.example.data.local.ModuleOfflineStatus
import com.example.data.local.ProblemAttemptDao
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StandardLessonProgressDao
import com.example.data.local.StandardLessonProgressEntity
import com.example.data.local.StreakDao
import com.example.data.local.StreakEntity
import com.example.data.local.TierProgressDao
import com.example.data.local.TierProgressEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPreferencesState
import com.example.data.local.UserProgressDao
import com.example.data.local.UserProgressEntity
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.mastery.NonPilotStandardProgress
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.mastery.SystemEpochClock
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.DailyProblemState
import com.example.domain.model.FoundationalLesson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.MathProblem
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import com.example.domain.model.StandardChecklistTracker
import com.example.domain.model.StandardQuickCheck
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

data class SubmissionOutcome(
    val isCorrect: Boolean,
    val promotedToTier: MathTier?,
    val completedDailySet: Boolean,
    val streakIncremented: Boolean = false,
    val currentStreak: Int = 0,
    val updatedStandardCodes: List<String> = emptyList(),
    val unreadHowToStandardCodes: List<String> = emptyList(),
    val misconceptionExplanation: String? = null,
    val suggestedPrerequisiteCode: String? = null
)

@Singleton
class MathProgressRepository @Inject constructor(
    private val mathProblemRepository: MathProblemRepository,
    private val userProgressDao: UserProgressDao,
    private val streakDao: StreakDao,
    private val sessionDao: DailySessionDao,
    private val attemptDao: ProblemAttemptDao,
    private val tierDao: TierProgressDao,
    private val lessonProgressDao: LessonProgressDao,
    private val standardLessonProgressDao: StandardLessonProgressDao,
    private val lessonRepository: LessonRepository,
    private val preferences: UserPreferencesRepository,
    val masteryRepository: MasteryRepository
) {
    constructor(
        database: AppDatabase,
        preferences: UserPreferencesRepository
    ) : this(
        mathProblemRepository = MathProblemRepository(
            mathProblemDao = database.mathProblemDao(),
            streakDao = database.streakDao(),
            dailySessionDao = database.dailySessionDao()
        ),
        userProgressDao = database.userProgressDao(),
        streakDao = database.streakDao(),
        sessionDao = database.dailySessionDao(),
        attemptDao = database.problemAttemptDao(),
        tierDao = database.tierProgressDao(),
        lessonProgressDao = database.lessonProgressDao(),
        standardLessonProgressDao = database.standardLessonProgressDao(),
        lessonRepository = LessonRepository(database.lessonDao(), database.lessonCacheDao()),
        preferences = preferences,
        masteryRepository = MasteryRepository(
            masteryDao = database.masteryDao(),
            clock = SystemEpochClock(),
            curriculum = RpMasteryJson.loadFromClasspath(),
            statsDao = database.statsDao()
        )
    )

    val preferencesFlow: Flow<UserPreferencesState> = preferences.preferencesFlow
    val userProgressFlow: Flow<UserProgressEntity?> = userProgressDao.observeUserProgress()
    val streakFlow: Flow<StreakEntity?> = streakDao.observeStreak()
    val allSessionsFlow: Flow<List<DailySessionEntity>> = sessionDao.observeAllSessions()
    val allTierProgressFlow: Flow<List<TierProgressEntity>> = tierDao.observeAllTierProgress()
    val allLessonProgressFlow: Flow<List<LessonProgressEntity>> = lessonProgressDao.observeAllModules()
    val allStandardLessonProgressFlow: Flow<List<StandardLessonProgressEntity>> =
        standardLessonProgressDao.observeAllStandardProgress()
    val allLessonsFlow: Flow<List<Lesson>> = lessonRepository.allLessonsFlow
    val cachedFoundationsFlow: Flow<List<FoundationalLesson>> = lessonRepository.cachedFoundationsFlow
    val completedModuleCountFlow: Flow<Int> = lessonProgressDao.observeCompletedModuleCount()
    val offlineAvailableModuleCountFlow: Flow<Int> = lessonProgressDao.observeOfflineAvailableCount()
    val pendingSyncModuleCountFlow: Flow<Int> = lessonProgressDao.observePendingSyncCount()
    val recentAttemptsFlow: Flow<List<ProblemAttemptEntity>> = attemptDao.observeRecentAttempts(120)
    val completedProblemsFlow: Flow<List<MathProblem>> = mathProblemRepository.observeCompletedProblems()
    val completedProblemCountFlow: Flow<Int> = mathProblemRepository.observeCompletedProblemCount()

    fun observeLessonProgress(moduleId: String): Flow<LessonProgressEntity?> =
        lessonProgressDao.observeModule(moduleId)

    fun observeLessonsByCategory(category: String): Flow<List<Lesson>> =
        lessonRepository.observeLessonsByCategory(category)

    fun observeDailyProblems(epochDay: Long): Flow<List<DailyProblemState>> =
        mathProblemRepository.observeDailyProblems(epochDay)

    fun observeAttemptsForDay(epochDay: Long): Flow<List<ProblemAttemptEntity>> =
        attemptDao.observeDailyAttemptsForDay(epochDay)

    fun observeSession(epochDay: Long): Flow<DailySessionEntity?> =
        sessionDao.observeSession(epochDay)

    suspend fun ensureInitialized(todayEpochDay: Long) {
        val now = System.currentTimeMillis()
        val currentProgress = userProgressDao.getUserProgress() ?: UserProgressEntity(
            id = UserProgressEntity.SINGLETON_ID,
            currentTierLevel = 1,
            consecutiveCorrect = 0,
            totalSolved = 0,
            totalCorrect = 0,
            lastActiveEpochDay = todayEpochDay,
            updatedAtMillis = now
        ).also { userProgressDao.upsertUserProgress(it) }

        mathProblemRepository.ensureStreakInitialized(todayEpochDay, now)

        MathTier.entries.forEach { tier ->
            if (tierDao.getTierProgress(tier.level) == null) {
                tierDao.upsertTierProgress(
                    TierProgressEntity(
                        tierLevel = tier.level,
                        solvedCount = 0,
                        correctCount = 0,
                        unlocked = tier.level <= currentProgress.currentTierLevel,
                        mastered = false
                    )
                )
            }
        }

        val bundledModules = LessonCatalog.allModuleEntries().map { (track, lesson) ->
            LessonProgressEntity.fromLesson(
                lesson = lesson,
                track = track,
                cachedAtMillis = now
            )
        }
        lessonProgressDao.insertModulesIfAbsent(bundledModules)
        lessonRepository.ensureBundledLessonsSeeded(now)
        lessonRepository.ensureLessonsAndStandardsCached(nowMillis = now)
        masteryRepository.ensureSeeded()

        val existingSession = sessionDao.getSession(todayEpochDay)
        if (existingSession == null) {
            sessionDao.upsertSession(
                DailySessionEntity(
                    epochDay = todayEpochDay,
                    tierLevel = currentProgress.currentTierLevel,
                    solvedCount = 0,
                    correctCount = 0,
                    totalProblems = CurriculumRepository.DAILY_PROBLEM_COUNT,
                    completed = false,
                    lessonCompleted = false,
                    updatedAtMillis = now
                )
            )
        } else if (existingSession.totalProblems < CurriculumRepository.DAILY_PROBLEM_COUNT) {
            sessionDao.upsertSession(
                existingSession.copy(
                    totalProblems = CurriculumRepository.DAILY_PROBLEM_COUNT,
                    completed = existingSession.solvedCount >= CurriculumRepository.DAILY_PROBLEM_COUNT,
                    updatedAtMillis = now
                )
            )
        }

        val existingDaily = mathProblemRepository.getDailyProblems(todayEpochDay)
        if (existingDaily.size < CurriculumRepository.DAILY_PROBLEM_COUNT) {
            val activeTier = MathTier.fromLevel(currentProgress.currentTierLevel)
            val generated = generateMasteryTargetedDailyProblems(
                tier = activeTier,
                epochDay = todayEpochDay,
                slotCount = CurriculumRepository.DAILY_PROBLEM_COUNT
            )
            if (existingDaily.isEmpty()) {
                mathProblemRepository.saveDailyProblems(todayEpochDay, generated)
            } else {
                mathProblemRepository.replaceIncompleteDailyProblems(todayEpochDay, generated)
            }
        }
    }

    suspend fun submitProblemAnswer(
        epochDay: Long,
        problemIndex: Int,
        problem: MathProblem,
        userAnswer: String,
        isBonus: Boolean = false
    ): SubmissionOutcome {
        val now = System.currentTimeMillis()
        val trimmedAnswer = userAnswer.trim()
        val currentTrack = preferences.getSnapshot().highSchoolTrack

        val submissionResult = mathProblemRepository.submitProblemAttempt(
            problem = problem,
            epochDay = epochDay,
            problemIndex = problemIndex,
            userAnswer = trimmedAnswer,
            isBonus = isBonus,
            nowMillis = now
        )
        val isCorrect = submissionResult.isCorrect

        val attemptKey = if (isBonus) {
            "bonus_${now}_${problem.id}"
        } else {
            "${epochDay}_${problemIndex}"
        }

        attemptDao.upsertAttempt(
            ProblemAttemptEntity(
                attemptKey = attemptKey,
                epochDay = epochDay,
                problemIndex = problemIndex,
                problemId = problem.id,
                tierLevel = problem.tier.level,
                topicTag = problem.topicTag,
                prompt = problem.prompt,
                formulaDisplay = problem.formulaDisplay,
                userAnswer = trimmedAnswer,
                correctAnswer = problem.correctAnswer,
                isCorrect = isCorrect,
                isBonus = isBonus,
                timestampMillis = now
            )
        )

        val tierLevel = problem.tier.level
        val existingTier = tierDao.getTierProgress(tierLevel) ?: TierProgressEntity(
            tierLevel = tierLevel,
            solvedCount = 0,
            correctCount = 0,
            unlocked = true,
            mastered = false
        )
        val newTierSolved = existingTier.solvedCount + 1
        val newTierCorrect = existingTier.correctCount + if (isCorrect) 1 else 0
        val newMastered = existingTier.mastered || newTierCorrect >= problem.tier.masteryTarget
        tierDao.upsertTierProgress(
            existingTier.copy(
                solvedCount = newTierSolved,
                correctCount = newTierCorrect,
                unlocked = true,
                mastered = newMastered
            )
        )

        val userProgress = userProgressDao.getUserProgress() ?: UserProgressEntity()
        var nextTierLevel = userProgress.currentTierLevel
        var nextConsecutive = userProgress.consecutiveCorrect
        var promotedTier: MathTier? = null

        if (problem.tier.level == userProgress.currentTierLevel) {
            if (isCorrect) {
                val candidateConsecutive = userProgress.consecutiveCorrect + 1
                val nextTier = problem.tier.nextTier()
                if (candidateConsecutive >= problem.tier.masteryTarget &&
                    nextTier != null &&
                    canAdvanceFromTier(problem.tier)
                ) {
                    nextTierLevel = nextTier.level
                    nextConsecutive = 0
                    promotedTier = nextTier
                    val targetTierRow = tierDao.getTierProgress(nextTier.level) ?: TierProgressEntity(
                        tierLevel = nextTier.level,
                        solvedCount = 0,
                        correctCount = 0,
                        unlocked = true,
                        mastered = false
                    )
                    tierDao.upsertTierProgress(targetTierRow.copy(unlocked = true))
                    refreshIncompleteDailyProblemsForTier(
                        epochDay = epochDay,
                        tier = nextTier,
                        consecutiveCorrect = 0,
                        maxLearnedTierLevel = nextTier.level
                    )
                } else {
                    nextConsecutive = candidateConsecutive
                }
            } else {
                nextConsecutive = (userProgress.consecutiveCorrect - 1).coerceAtLeast(0)
            }
        }

        val masteredTiersIncrement = if (!existingTier.mastered && newMastered) 1 else 0
        userProgressDao.upsertUserProgress(
            userProgress.copy(
                currentTierLevel = nextTierLevel,
                highestTierReached = maxOf(userProgress.highestTierReached, nextTierLevel),
                totalMasteredTiers = userProgress.totalMasteredTiers + masteredTiersIncrement,
                consecutiveCorrect = nextConsecutive,
                totalSolved = userProgress.totalSolved + 1,
                totalCorrect = userProgress.totalCorrect + if (isCorrect) 1 else 0,
                lastActiveEpochDay = epochDay,
                updatedAtMillis = now
            )
        )

        val masteryMeta = problem.masteryMeta
        val isPilotMeta = masteryMeta != null &&
            masteryRepository.curriculum.standardsByCode.containsKey(masteryMeta.standardCode)

        val matchedStandards = StandardChecklistTracker.matchingStandardsForProblem(problem, currentTrack)
        if (!isPilotMeta && matchedStandards.isNotEmpty()) {
            val targetLesson = lessonRepository.getCachedLessonForTier(problem.tier, currentTrack)
            matchedStandards.forEach { topic ->
                applyStandardMasteryUpdate(
                    epochDay = epochDay,
                    lesson = targetLesson,
                    track = currentTrack,
                    standardCode = topic.code,
                    selectedOptionIndex = null,
                    isCorrect = isCorrect,
                    now = now
                )
            }
        }

        var misconception: String? = null
        var suggestedPrerequisite: String? = null
        if (isPilotMeta && masteryMeta != null) {
            val masteryResult = masteryRepository.recordAnswer(masteryMeta, isCorrect, trimmedAnswer)
            misconception = masteryResult.misconceptionExplanation
            suggestedPrerequisite = masteryResult.suggestedPrerequisiteCode
        }

        return SubmissionOutcome(
            isCorrect = isCorrect,
            promotedToTier = promotedTier,
            completedDailySet = submissionResult.completedDailySet,
            streakIncremented = submissionResult.streakIncremented,
            currentStreak = submissionResult.updatedStreak.currentStreak,
            updatedStandardCodes = matchedStandards.map { it.code } + listOfNotNull(masteryMeta?.standardCode),
            misconceptionExplanation = misconception,
            suggestedPrerequisiteCode = suggestedPrerequisite
        )
    }

    private suspend fun refreshIncompleteDailyProblemsForTier(
        epochDay: Long,
        tier: MathTier,
        consecutiveCorrect: Int = 0,
        maxLearnedTierLevel: Int = tier.level
    ) {
        val regenerated = generateMasteryTargetedDailyProblems(
            tier = tier,
            epochDay = epochDay,
            slotCount = CurriculumRepository.DAILY_PROBLEM_COUNT
        )
        mathProblemRepository.replaceIncompleteDailyProblems(epochDay, regenerated)
    }

    suspend fun markLessonOpened(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ) {
        val now = System.currentTimeMillis()
        ensureLessonModuleSeeded(lesson, track, now)
        lessonProgressDao.markModuleOpened(
            moduleId = lesson.id,
            epochDay = epochDay,
            accessedAtMillis = now
        )
        lessonRepository.markLessonOpened(lesson, track, now)
    }

    suspend fun updateLessonInteraction(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        param1: Float?,
        param2: Float?,
        selectedCheckOptionIndex: Int?,
        checkpointPassed: Boolean
    ) {
        val now = System.currentTimeMillis()
        ensureLessonModuleSeeded(lesson, track, now)
        lessonProgressDao.updateInteractiveProgress(
            moduleId = lesson.id,
            param1 = param1,
            param2 = param2,
            selectedCheckOptionIndex = selectedCheckOptionIndex,
            checkpointAttempted = selectedCheckOptionIndex != null,
            checkpointPassed = checkpointPassed,
            offlineStatus = ModuleOfflineStatus.PENDING_SYNC.name,
            accessedAtMillis = now
        )
        val standards = standardLessonProgressDao.getStandardsForModule(lesson.id)
        val completedStandardCount = standards.count { it.isCompleted }
        val totalMasterySteps = standards.sumOf { if (it.isCompleted) 3 else it.masteryCount.coerceIn(0, 3) }
        val maxMasterySteps = lesson.standardTopics.size * 3
        if (completedStandardCount > 0 || totalMasterySteps > 0) {
            lessonRepository.recordStandardQuickCheckProgress(
                lesson = lesson,
                track = track,
                completedStandardCount = completedStandardCount,
                totalStandardCount = lesson.standardTopics.size,
                totalMasterySteps = totalMasterySteps,
                maxMasterySteps = maxMasterySteps,
                mainCheckpointPassed = checkpointPassed,
                nowMillis = now
            )
            maybeCompleteModuleIfStandardsMastered(
                epochDay = currentLocalEpochDay(),
                lesson = lesson,
                track = track,
                now = now
            )
        } else {
            lessonRepository.recordLessonInteraction(
                lesson = lesson,
                track = track,
                param1 = param1,
                param2 = param2,
                selectedCheckOptionIndex = selectedCheckOptionIndex,
                checkpointPassed = checkpointPassed,
                nowMillis = now
            )
        }
    }

    suspend fun recordStandardQuickCheck(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        standardCode: String,
        selectedOptionIndex: Int,
        isCorrect: Boolean
    ) {
        applyStandardMasteryUpdate(
            epochDay = epochDay,
            lesson = lesson,
            track = track,
            standardCode = standardCode,
            selectedOptionIndex = selectedOptionIndex,
            isCorrect = isCorrect,
            now = System.currentTimeMillis()
        )
    }

    suspend fun submitStandardPracticeCheck(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        standardCode: String,
        check: StandardQuickCheck,
        selectedOptionIndex: Int
    ): Boolean {
        val now = System.currentTimeMillis()
        val isCorrect = selectedOptionIndex == check.correctIndex
        applyStandardMasteryUpdate(
            epochDay = epochDay,
            lesson = lesson,
            track = track,
            standardCode = standardCode,
            selectedOptionIndex = selectedOptionIndex,
            isCorrect = isCorrect,
            now = now
        )
        val selectedAnswer = check.options.getOrNull(selectedOptionIndex).orEmpty()
        val correctAnswer = check.options.getOrNull(check.correctIndex).orEmpty()
        attemptDao.upsertAttempt(
            ProblemAttemptEntity(
                attemptKey = "std_practice_${now}_${standardCode}_${selectedOptionIndex}",
                epochDay = epochDay,
                problemIndex = 98,
                problemId = "std_${lesson.id}_${standardCode}_${check.difficulty.name}_$now",
                tierLevel = lesson.tier.level,
                topicTag = "[$standardCode] Practice · ${check.difficulty.label}",
                prompt = check.question,
                formulaDisplay = lesson.keyFormula,
                userAnswer = selectedAnswer,
                correctAnswer = correctAnswer,
                isCorrect = isCorrect,
                isBonus = true,
                timestampMillis = now
            )
        )
        val userProgress = userProgressDao.getUserProgress() ?: UserProgressEntity()
        userProgressDao.upsertUserProgress(
            userProgress.copy(
                totalSolved = userProgress.totalSolved + 1,
                totalCorrect = userProgress.totalCorrect + if (isCorrect) 1 else 0,
                lastActiveEpochDay = epochDay,
                updatedAtMillis = now
            )
        )
        return isCorrect
    }


    suspend fun focusedPracticeTier(requested: MathTier): MathTier {
        if (requested.level <= MathTier.GRADE_6_CCSSM.level) return MathTier.GRADE_6_CCSSM
        return if (canAdvanceFromTier(MathTier.GRADE_6_CCSSM)) requested else MathTier.GRADE_6_CCSSM
    }

    suspend fun generateMasteryTargetedDailyProblems(
        tier: MathTier,
        epochDay: Long,
        slotCount: Int = CurriculumRepository.DAILY_PROBLEM_COUNT
    ): List<MathProblem> {
        val focused = focusedPracticeTier(tier)
        val track = preferences.getSnapshot().highSchoolTrack
        val lesson = lessonRepository.getCachedLessonForTier(focused, track)
            ?: LessonCatalog.lessonForTier(focused, track)
        val progressRows = standardLessonProgressDao.getStandardsForModule(lesson.id)
            .associateBy { it.standardCode }
        return MasteryTargetedProblems.generateDaily(
            tier = focused,
            lesson = lesson,
            curriculum = masteryRepository.curriculum,
            masteryProgress = masteryRepository.snapshot(),
            nonPilotProgress = progressRows.mapValues { (_, row) -> row.toNonPilotProgress() },
            todayEpochDay = epochDay,
            seed = epochDay * 17L + focused.level,
            slotCount = slotCount
        )
    }

    suspend fun generateMasteryProgressionProblem(
        tier: MathTier,
        epochDay: Long,
        seed: Long
    ): MathProblem? {
        val focused = focusedPracticeTier(tier)
        val track = preferences.getSnapshot().highSchoolTrack
        val lesson = lessonRepository.getCachedLessonForTier(focused, track)
            ?: LessonCatalog.lessonForTier(focused, track)
        val progressRows = standardLessonProgressDao.getStandardsForModule(lesson.id)
            .associateBy { it.standardCode }
        return MasteryTargetedProblems.generateProgression(
            tier = focused,
            lesson = lesson,
            curriculum = masteryRepository.curriculum,
            masteryProgress = masteryRepository.snapshot(),
            nonPilotProgress = progressRows.mapValues { (_, row) -> row.toNonPilotProgress() },
            todayEpochDay = epochDay,
            seed = seed
        )
    }

    suspend fun canAdvanceFromTier(tier: MathTier): Boolean {
        val required = masteryRepository.requiredCodesForTier(tier.level)
        if (required.isNotEmpty()) {
            val status = masteryRepository.tierAdvanceStatus(tier.level, masteryRepository.snapshot())
            return status?.eligible == true
        }
        val track = preferences.getSnapshot().highSchoolTrack
        val lesson = lessonRepository.getCachedLessonForTier(tier, track)
            ?: LessonCatalog.lessonForTier(tier, track)
        if (lesson.standardTopics.isEmpty()) return true
        val progress = standardLessonProgressDao.getStandardsForModule(lesson.id)
            .associateBy { it.standardCode }
        return lesson.standardTopics.all { topic -> progress[topic.code]?.isCompleted == true }
    }

    private fun StandardLessonProgressEntity.toNonPilotProgress(): NonPilotStandardProgress =
        NonPilotStandardProgress(
            code = standardCode,
            masteryCount = masteryCount,
            isCompleted = isCompleted,
            variantOffset = variantOffset
        )

    private suspend fun applyStandardMasteryUpdate(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack,
        standardCode: String,
        selectedOptionIndex: Int?,
        isCorrect: Boolean,
        now: Long
    ) {
        ensureLessonModuleSeeded(lesson, track, now)

        val existing = standardLessonProgressDao.getStandardProgress(lesson.id, standardCode)
        val wasCompleted = existing?.isCompleted == true
        val currentMastery = if (wasCompleted) 3 else (existing?.masteryCount ?: 0).coerceIn(0, 3)
        val currentVariantOffset = existing?.variantOffset ?: 0
        val currentAttempts = existing?.attemptCount ?: 0

        val nextMastery = when {
            wasCompleted -> 3
            isCorrect -> (currentMastery + 1).coerceAtMost(3)
            else -> (currentMastery - 1).coerceAtLeast(0)
        }
        val nextVariantOffset = if (isCorrect) currentVariantOffset else currentVariantOffset + 1
        val nowCompleted = wasCompleted || nextMastery >= 3

        standardLessonProgressDao.upsertStandardProgress(
            StandardLessonProgressEntity(
                moduleId = lesson.id,
                standardCode = standardCode,
                tierLevel = lesson.tier.level,
                highSchoolTrack = track.name,
                selectedOptionIndex = selectedOptionIndex ?: existing?.selectedOptionIndex,
                masteryCount = nextMastery,
                variantOffset = nextVariantOffset,
                attemptCount = currentAttempts + 1,
                lastAttemptCorrect = isCorrect,
                isCompleted = nowCompleted,
                completedAtMillis = existing?.completedAtMillis ?: if (nowCompleted) now else null,
                howToOpenedAtMillis = existing?.howToOpenedAtMillis,
                updatedAtMillis = now
            )
        )

        lessonProgressDao.markModuleOpened(
            moduleId = lesson.id,
            epochDay = epochDay,
            accessedAtMillis = now
        )
        val moduleRow = lessonProgressDao.getModule(lesson.id)
        val standards = standardLessonProgressDao.getStandardsForModule(lesson.id)
        val completedStandards = standards.count { it.isCompleted }
        val totalMasterySteps = standards.sumOf { if (it.isCompleted) 3 else it.masteryCount.coerceIn(0, 3) }
        val totalStandards = lesson.standardTopics.size
        val mainCheckpointPassed = moduleRow?.checkpointPassed == true

        lessonRepository.recordStandardQuickCheckProgress(
            lesson = lesson,
            track = track,
            completedStandardCount = completedStandards,
            totalStandardCount = totalStandards,
            totalMasterySteps = totalMasterySteps,
            maxMasterySteps = totalStandards * 3,
            mainCheckpointPassed = mainCheckpointPassed,
            nowMillis = now
        )

        maybeCompleteModuleIfStandardsMastered(
            epochDay = epochDay,
            lesson = lesson,
            track = track,
            now = now
        )
    }

    suspend fun markLessonCompleted(epochDay: Long, tier: MathTier) {
        val track = preferences.getSnapshot().highSchoolTrack
        val lesson = lessonRepository.getCachedLessonForTier(tier, track)
        markLessonCompleted(epochDay, lesson, track, markDailySession = true)
    }

    suspend fun markLessonCompleted(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        markDailySession: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        ensureLessonModuleSeeded(lesson, track, now)
        lessonProgressDao.markModuleCompleted(
            moduleId = lesson.id,
            epochDay = epochDay,
            completedAtMillis = now,
            offlineStatus = ModuleOfflineStatus.PENDING_SYNC.name
        )
        lessonRepository.markLessonCompleted(lesson, track, now)
        if (markDailySession) {
            preferences.markLessonShown("${epochDay}_${lesson.tier.level}")
            val session = sessionDao.getSession(epochDay)
            if (session != null && !session.lessonCompleted) {
                sessionDao.upsertSession(
                    session.copy(
                        lessonCompleted = true,
                        updatedAtMillis = now
                    )
                )
            }
        }
    }

    suspend fun setModuleOfflineAvailability(moduleId: String, available: Boolean) {
        val now = System.currentTimeMillis()
        val existing = lessonProgressDao.getModule(moduleId)
        if (existing != null) {
            val nextOfflineStatus = when {
                !available -> ModuleOfflineStatus.NOT_CACHED.name
                existing.needsSync -> ModuleOfflineStatus.PENDING_SYNC.name
                else -> ModuleOfflineStatus.OFFLINE_READY.name
            }
            lessonProgressDao.updateOfflineState(
                moduleId = moduleId,
                isOfflineAvailable = available,
                offlineStatus = nextOfflineStatus,
                cachedAtMillis = if (available) now else existing.offlineCachedAtMillis
            )
        }
        lessonRepository.setOfflineCacheStatus(
            lessonId = moduleId,
            isOfflineCached = available,
            nowMillis = now
        )
    }

    suspend fun markPendingModuleChangesSynced() {
        lessonProgressDao.markAllSynced(System.currentTimeMillis())
    }

    suspend fun refreshOfflineLessonCache(forceRefresh: Boolean = true) {
        val now = System.currentTimeMillis()
        lessonRepository.ensureBundledLessonsSeeded(now)
        lessonRepository.ensureLessonsAndStandardsCached(
            forceRefresh = forceRefresh,
            nowMillis = now
        )
    }

    suspend fun setDailyBriefCollapsedEpochDay(epochDay: Long) {
        preferences.setDailyBriefCollapsedEpochDay(epochDay)
    }

    suspend fun markFoundationReviewed(foundationId: String) {
        lessonRepository.markFoundationReviewed(foundationId = foundationId, isReviewed = true)
    }


    suspend fun markStandardHowToOpened(
        lesson: InteractiveLesson,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
        standardCode: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureLessonModuleSeeded(lesson, track, nowMillis)
        val existing = standardLessonProgressDao.getStandardProgress(lesson.id, standardCode)
        val row = (existing ?: StandardLessonProgressEntity(
            moduleId = lesson.id,
            standardCode = standardCode,
            tierLevel = lesson.tier.level,
            highSchoolTrack = track.name,
            updatedAtMillis = nowMillis
        )).copy(
            howToOpenedAtMillis = existing?.howToOpenedAtMillis ?: nowMillis,
            updatedAtMillis = nowMillis
        )
        standardLessonProgressDao.upsertStandardProgress(row)
        if (masteryRepository.isPilotStandard(standardCode)) {
            masteryRepository.markLessonOpened(standardCode)
        }
    }

    private suspend fun maybeCompleteModuleIfStandardsMastered(
        epochDay: Long,
        lesson: InteractiveLesson,
        track: HighSchoolTrack,
        now: Long
    ) {
        val totalStandards = lesson.standardTopics.size
        if (totalStandards == 0) return
        val standards = standardLessonProgressDao.getStandardsForModule(lesson.id)
        val completedStandards = standards.count { it.isCompleted }
        if (completedStandards < totalStandards) return
        val moduleRow = lessonProgressDao.getModule(lesson.id)
        if (moduleRow?.isCompleted != true) {
            lessonProgressDao.markModuleCompleted(
                moduleId = lesson.id,
                epochDay = epochDay,
                completedAtMillis = now,
                offlineStatus = ModuleOfflineStatus.PENDING_SYNC.name
            )
        }
        val lessonRow = lessonRepository.getLessonById(lesson.id)
        if (lessonRow?.isCompleted != true) {
            lessonRepository.markLessonCompleted(lesson, track, nowMillis = now)
        }
    }

    private suspend fun ensureLessonModuleSeeded(
        lesson: InteractiveLesson,
        track: HighSchoolTrack,
        nowMillis: Long
    ) {
        if (lessonProgressDao.getModule(lesson.id) == null) {
            lessonProgressDao.upsertModule(
                LessonProgressEntity.fromLesson(
                    lesson = lesson,
                    track = track,
                    cachedAtMillis = nowMillis
                )
            )
        }
        lessonRepository.ensureLessonSeeded(lesson, track, nowMillis)
    }

    suspend fun selectActiveTier(epochDay: Long, tier: MathTier) {
        val focused = focusedPracticeTier(tier)
        val now = System.currentTimeMillis()
        val userProgress = userProgressDao.getUserProgress() ?: UserProgressEntity()
        userProgressDao.upsertUserProgress(
            userProgress.copy(
                currentTierLevel = focused.level,
                highestTierReached = maxOf(userProgress.highestTierReached, focused.level),
                consecutiveCorrect = 0,
                updatedAtMillis = now
            )
        )
        val existing = tierDao.getTierProgress(focused.level)
        if (existing != null && !existing.unlocked) {
            tierDao.upsertTierProgress(existing.copy(unlocked = true))
        }
        refreshIncompleteDailyProblemsForTier(
            epochDay = epochDay,
            tier = focused,
            consecutiveCorrect = 0,
            maxLearnedTierLevel = focused.level
        )
        val session = sessionDao.getSession(epochDay)
        if (session != null && session.solvedCount == 0) {
            sessionDao.upsertSession(
                session.copy(
                    tierLevel = focused.level,
                    lessonCompleted = false,
                    updatedAtMillis = now
                )
            )
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

    suspend fun setHighSchoolTrack(epochDay: Long, track: HighSchoolTrack) {
        preferences.setHighSchoolTrack(track)
        val userProgress = userProgressDao.getUserProgress() ?: return
        val currentTier = MathTier.fromLevel(userProgress.currentTierLevel)
        if (currentTier.stage == MathStage.HIGH_SCHOOL || currentTier.nextTier()?.stage == MathStage.HIGH_SCHOOL) {
            refreshIncompleteDailyProblemsForTier(
                epochDay = epochDay,
                tier = currentTier,
                consecutiveCorrect = userProgress.consecutiveCorrect,
                maxLearnedTierLevel = maxOf(userProgress.highestTierReached, currentTier.level)
            )
        }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) =
        preferences.setReminderSettings(enabled, hour, minute)

    /**
     * Complete restart, as if freshly installed: every learner table and preference is wiped
     * (only the theme is kept), then the empty starting state is re-created.
     */
    suspend fun resetAllProgress(todayEpochDay: Long) {
        masteryRepository.clearLearnerData()
        mathProblemRepository.clearAllProblems()
        attemptDao.clearAll()
        sessionDao.clearAll()
        tierDao.clearAll()
        lessonProgressDao.clearAll()
        standardLessonProgressDao.clearAll()
        lessonRepository.clearAllLessons()
        lessonRepository.resetFoundationReviews()
        userProgressDao.clearAll()
        streakDao.clearAll()
        preferences.resetAllLearnerData()
        ensureInitialized(todayEpochDay)
    }

    companion object {
        fun currentLocalEpochDay(): Long {
            val cal = Calendar.getInstance()
            val offsetMillis = cal.timeZone.getOffset(cal.timeInMillis)
            return (cal.timeInMillis + offsetMillis) / 86_400_000L
        }
    }
}
