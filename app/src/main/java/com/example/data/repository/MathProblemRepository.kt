package com.example.data.repository

import com.example.data.local.DailySessionDao
import com.example.data.local.DailySessionEntity
import com.example.data.local.MathProblem as MathProblemEntity
import com.example.data.local.MathProblemDao
import com.example.data.local.ProblemCompletionStatus
import com.example.data.local.StreakDao
import com.example.data.local.StreakEntity
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.model.DailyProblemState
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class StreakStatus(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedEpochDay: Long = -1L,
    val totalDaysCompleted: Int = 0,
    val isCompletedToday: Boolean = false
)

data class ProblemSubmissionResult(
    val problemId: String,
    val isCorrect: Boolean,
    val status: ProblemCompletionStatus,
    val updatedStreak: StreakStatus,
    val streakIncremented: Boolean,
    val completedDailySet: Boolean
)

/**
 * Repository abstracting [MathProblemDao] along with daily streak and session
 * completion tracking for ViewModels and domain services.
 */
@Singleton
class MathProblemRepository @Inject constructor(
    private val mathProblemDao: MathProblemDao,
    private val streakDao: StreakDao,
    private val dailySessionDao: DailySessionDao
) {
    fun observeDailyProblems(epochDay: Long): Flow<List<DailyProblemState>> =
        mathProblemDao.observeProblemsForDay(epochDay).map { entities ->
            entities
                .filter { it.problemIndex in 0 until CurriculumRepository.DAILY_PROBLEM_COUNT }
                .sortedBy { it.problemIndex }
                .map { entity ->
                    DailyProblemState(
                        index = entity.problemIndex,
                        problem = entity.toDomain(),
                        userAnswer = entity.userAnswer,
                        isSubmitted = entity.isCompleted,
                        isCorrect = entity.isCorrect
                    )
                }
        }

    fun observeProblemsByDifficulty(tier: MathTier): Flow<List<MathProblem>> =
        mathProblemDao.observeProblemsByDifficulty(tier.level).map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeCompletedProblems(): Flow<List<MathProblem>> =
        mathProblemDao.observeCompletedProblems().map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeCompletedProblemCount(): Flow<Int> =
        mathProblemDao.observeCompletedProblemCount()

    suspend fun getCompletedProblemsForTier(tier: MathTier): List<MathProblem> =
        mathProblemDao.getCompletedProblemsForTier(tier.level).map { it.toDomain() }

    fun observeStreakStatus(todayEpochDay: Long): Flow<StreakStatus> =
        combine(
            streakDao.observeStreak(),
            dailySessionDao.observeSession(todayEpochDay)
        ) { streakEntity, todaySession ->
            computeEffectiveStreakStatus(
                streak = streakEntity,
                todaySession = todaySession,
                todayEpochDay = todayEpochDay
            )
        }

    suspend fun getStreakStatus(todayEpochDay: Long): StreakStatus {
        val streak = streakDao.getStreak()
        val session = dailySessionDao.getSession(todayEpochDay)
        return computeEffectiveStreakStatus(streak, session, todayEpochDay)
    }

    suspend fun ensureStreakInitialized(todayEpochDay: Long, nowMillis: Long = System.currentTimeMillis()) {
        val existing = streakDao.getStreak()
        if (existing == null) {
            streakDao.upsertStreak(
                StreakEntity(
                    id = StreakEntity.SINGLETON_ID,
                    currentStreak = 0,
                    bestStreak = 0,
                    lastCompletedEpochDay = -1L,
                    totalDaysCompleted = 0,
                    updatedAtMillis = nowMillis
                )
            )
        } else if (
            existing.lastCompletedEpochDay >= 0L &&
            existing.lastCompletedEpochDay < todayEpochDay - 1L &&
            existing.currentStreak != 0
        ) {
            // Missed at least one full day: reset active currentStreak while keeping bestStreak intact
            streakDao.upsertStreak(
                existing.copy(
                    currentStreak = 0,
                    updatedAtMillis = nowMillis
                )
            )
        }
    }

    suspend fun getDailyProblems(epochDay: Long): List<DailyProblemState> =
        mathProblemDao.getProblemsForDay(epochDay)
            .filter { it.problemIndex in 0 until CurriculumRepository.DAILY_PROBLEM_COUNT }
            .sortedBy { it.problemIndex }
            .map { entity ->
                DailyProblemState(
                    index = entity.problemIndex,
                    problem = entity.toDomain(),
                    userAnswer = entity.userAnswer,
                    isSubmitted = entity.isCompleted,
                    isCorrect = entity.isCorrect
                )
            }

    suspend fun hasProblemsForDay(epochDay: Long): Boolean =
        mathProblemDao.getProblemsForDay(epochDay).isNotEmpty()

    suspend fun getProblemById(id: String): MathProblem? =
        mathProblemDao.getProblemById(id)?.toDomain()

    suspend fun saveProblem(
        problem: MathProblem,
        epochDay: Long,
        problemIndex: Int,
        isCompleted: Boolean = false,
        isCorrect: Boolean = false,
        userAnswer: String? = null,
        completedAtMillis: Long? = null
    ) {
        mathProblemDao.upsertProblem(
            MathProblemEntity.fromDomain(
                problem = problem,
                epochDay = epochDay,
                problemIndex = problemIndex,
                isCompleted = isCompleted,
                isCorrect = isCorrect,
                userAnswer = userAnswer,
                completedAtMillis = completedAtMillis
            )
        )
    }

    suspend fun saveDailyProblems(epochDay: Long, problems: List<MathProblem>) {
        mathProblemDao.upsertProblems(
            problems.mapIndexed { idx, problem ->
                MathProblemEntity.fromDomain(
                    problem = problem,
                    epochDay = epochDay,
                    problemIndex = idx
                )
            }
        )
    }

    suspend fun markProblemCompleted(
        id: String,
        isCorrect: Boolean,
        userAnswer: String,
        completedAtMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val status = if (isCorrect) {
            ProblemCompletionStatus.CORRECT.name
        } else {
            ProblemCompletionStatus.INCORRECT.name
        }
        val updatedRows = mathProblemDao.markProblemCompleted(
            id = id,
            completionStatus = status,
            isCorrect = isCorrect,
            userAnswer = userAnswer.trim(),
            completedAtMillis = completedAtMillis
        )
        return updatedRows > 0
    }

    suspend fun markOrSaveCompletedProblem(
        problem: MathProblem,
        epochDay: Long,
        problemIndex: Int,
        isCorrect: Boolean,
        userAnswer: String,
        completedAtMillis: Long = System.currentTimeMillis()
    ) {
        val updated = markProblemCompleted(
            id = problem.id,
            isCorrect = isCorrect,
            userAnswer = userAnswer,
            completedAtMillis = completedAtMillis
        )
        if (!updated) {
            if (problemIndex in 0 until CurriculumRepository.DAILY_PROBLEM_COUNT) {
                mathProblemDao.deleteIncompleteAtSlot(epochDay, problemIndex, problem.id)
            }
            saveProblem(
                problem = problem,
                epochDay = epochDay,
                problemIndex = problemIndex,
                isCompleted = true,
                isCorrect = isCorrect,
                userAnswer = userAnswer.trim(),
                completedAtMillis = completedAtMillis
            )
        }
    }

    /**
     * Evaluates a user's submission, updates the [MathProblem] completion status
     * (marking [ProblemCompletionStatus.CORRECT] on a correct answer or
     * [ProblemCompletionStatus.INCORRECT] otherwise), updates the daily session progress,
     * and advances the daily streak once the daily set is completed with correct answers.
     */
    suspend fun submitProblemAttempt(
        problem: MathProblem,
        epochDay: Long,
        problemIndex: Int,
        userAnswer: String,
        isBonus: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): ProblemSubmissionResult {
        val isCorrect = CurriculumRepository.isAnswerCorrect(problem, userAnswer)
        val trimmedAnswer = userAnswer.trim()
        val status = if (isCorrect) {
            ProblemCompletionStatus.CORRECT
        } else {
            ProblemCompletionStatus.INCORRECT
        }

        if (isBonus) {
            saveProblem(
                problem = problem,
                epochDay = epochDay,
                problemIndex = 100 + (nowMillis % 1000).toInt(),
                isCompleted = true,
                isCorrect = isCorrect,
                userAnswer = trimmedAnswer,
                completedAtMillis = nowMillis
            )
            val currentStreakStatus = getStreakStatus(epochDay)
            return ProblemSubmissionResult(
                problemId = problem.id,
                isCorrect = isCorrect,
                status = status,
                updatedStreak = currentStreakStatus,
                streakIncremented = false,
                completedDailySet = false
            )
        }

        markOrSaveCompletedProblem(
            problem = problem,
            epochDay = epochDay,
            problemIndex = problemIndex,
            isCorrect = isCorrect,
            userAnswer = trimmedAnswer,
            completedAtMillis = nowMillis
        )

        val currentSession = dailySessionDao.getSession(epochDay) ?: DailySessionEntity(
            epochDay = epochDay,
            tierLevel = problem.tier.level,
            solvedCount = 0,
            correctCount = 0,
            totalProblems = CurriculumRepository.DAILY_PROBLEM_COUNT,
            completed = false,
            lessonCompleted = false,
            updatedAtMillis = nowMillis
        )
        val updatedSolved = (currentSession.solvedCount + 1).coerceAtMost(currentSession.totalProblems)
        val updatedCorrect = (currentSession.correctCount + if (isCorrect) 1 else 0)
            .coerceAtMost(currentSession.totalProblems)
        val isNowCompleted = updatedSolved >= currentSession.totalProblems

        var completedDailySet = false
        var streakIncremented = false

        if (isNowCompleted && !currentSession.completed) {
            completedDailySet = true
            if (updatedCorrect > 0) {
                streakIncremented = updateStreakForCompletedDay(epochDay, nowMillis)
            }
        }

        val updatedSession = currentSession.copy(
            solvedCount = updatedSolved,
            correctCount = updatedCorrect,
            completed = isNowCompleted,
            updatedAtMillis = nowMillis
        )
        dailySessionDao.upsertSession(updatedSession)

        val streakStatus = computeEffectiveStreakStatus(
            streak = streakDao.getStreak(),
            todaySession = updatedSession,
            todayEpochDay = epochDay
        )

        return ProblemSubmissionResult(
            problemId = problem.id,
            isCorrect = isCorrect,
            status = status,
            updatedStreak = streakStatus,
            streakIncremented = streakIncremented,
            completedDailySet = completedDailySet
        )
    }

    suspend fun updateStreakForCompletedDay(
        epochDay: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val streak = streakDao.getStreak() ?: StreakEntity()
        if (streak.lastCompletedEpochDay == epochDay) {
            return false
        }
        val newStreak = when (streak.lastCompletedEpochDay) {
            epochDay - 1L -> streak.currentStreak + 1
            else -> 1
        }
        val newBest = maxOf(streak.bestStreak, newStreak)
        streakDao.upsertStreak(
            streak.copy(
                currentStreak = newStreak,
                bestStreak = newBest,
                lastCompletedEpochDay = epochDay,
                totalDaysCompleted = streak.totalDaysCompleted + 1,
                updatedAtMillis = nowMillis
            )
        )
        return true
    }

    suspend fun replaceIncompleteDailyProblems(epochDay: Long, problems: List<MathProblem>) {
        val existingDaily = mathProblemDao.getProblemsForDay(epochDay)
            .filter { it.problemIndex in 0 until CurriculumRepository.DAILY_PROBLEM_COUNT }
        val completedIndices = existingDaily.filter { it.isCompleted }.map { it.problemIndex }.toSet()
        val toInsert = problems.mapIndexedNotNull { idx, domainProblem ->
            if (idx in completedIndices) null
            else MathProblemEntity.fromDomain(
                problem = domainProblem,
                epochDay = epochDay,
                problemIndex = idx
            )
        }
        mathProblemDao.replaceIncompleteForDay(epochDay, toInsert)
    }

    suspend fun deleteIncompleteForDay(epochDay: Long) {
        mathProblemDao.deleteIncompleteForDay(epochDay)
    }

    suspend fun clearAllProblems() {
        mathProblemDao.clearAll()
    }

    private fun computeEffectiveStreakStatus(
        streak: StreakEntity?,
        todaySession: DailySessionEntity?,
        todayEpochDay: Long
    ): StreakStatus {
        val entity = streak ?: return StreakStatus()
        val isCompletedToday = todaySession?.completed == true || entity.lastCompletedEpochDay == todayEpochDay
        val isStillActive = entity.lastCompletedEpochDay == todayEpochDay ||
            entity.lastCompletedEpochDay == todayEpochDay - 1L
        val effectiveCurrent = if (isStillActive) entity.currentStreak else 0
        return StreakStatus(
            currentStreak = effectiveCurrent,
            bestStreak = maxOf(entity.bestStreak, effectiveCurrent),
            lastCompletedEpochDay = entity.lastCompletedEpochDay,
            totalDaysCompleted = entity.totalDaysCompleted,
            isCompletedToday = isCompletedToday
        )
    }
}
