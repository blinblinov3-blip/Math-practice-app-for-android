package com.example.data.repository

import com.example.data.local.StatsDao
import com.example.data.local.StreakDao
import com.example.domain.mastery.EpochClock
import com.example.domain.stats.MisconceptionStat
import com.example.domain.stats.StatsAggregator
import com.example.domain.stats.StatsSnapshot
import com.example.domain.stats.UnderstandingSplit
import javax.inject.Inject
import javax.inject.Singleton

/** Reads the Stats screen's numbers from local Room data only. */
@Singleton
class StatsRepository @Inject constructor(
    private val statsDao: StatsDao,
    private val streakDao: StreakDao,
    private val masteryRepository: MasteryRepository,
    private val clock: EpochClock
) {
    suspend fun load(days: Int = 14, misconceptionDays: Int = 30, topTags: Int = 5): StatsSnapshot {
        masteryRepository.ensureSeeded()
        val today = clock.todayEpochDay()
        val from = today - (days - 1)
        val rows = statsDao.dailyTotals(from).map { Triple(it.epochDay, it.answered, it.correct) }
        val dayStats = StatsAggregator.fillDays(rows, from, today)
        val progress = masteryRepository.snapshot()
        val streak = streakDao.getStreak()
        val tags = statsDao.topMisconceptions(today - (misconceptionDays - 1), topTags).map {
            MisconceptionStat(it.misconceptionId, StatsAggregator.misconceptionLabel(it.misconceptionId), it.count)
        }
        return StatsSnapshot(
            currentStreak = streak?.currentStreak ?: 0,
            bestStreak = streak?.bestStreak ?: 0,
            days = dayStats,
            totalAnswered = dayStats.sumOf { it.answered },
            totalCorrect = dayStats.sumOf { it.correct },
            units = StatsAggregator.unitStageCounts(masteryRepository.curriculum, progress),
            topMisconceptions = tags,
            grade7 = StatsAggregator.grade7Unlock(masteryRepository.requiredCodesForTier(1), progress),
            understanding = understandingSplit(),
            byStandard = statsDao.splitByStandard(0L).groupBy { it.standardCode }.mapValues { (_, rows) ->
                UnderstandingSplit.of(rows.map { Triple(it.conceptual, it.answered, it.correct) })
            }
        )
    }

    /** All-time accuracy on procedure vs understanding items (practice and placement). */
    suspend fun understandingSplit(): UnderstandingSplit =
        UnderstandingSplit.of(statsDao.kindAccuracy(0L).map { Triple(it.conceptual, it.answered, it.correct) })

    /** Recent understanding-item results per standard code, for the Lessons tab's next pick. */
    suspend fun ruleResults(days: Int = 14): Map<String, com.example.domain.mastery.LessonPlanner.RuleResults> =
        statsDao.conceptualByStandard(clock.todayEpochDay() - (days - 1))
            .associate { it.standardCode to com.example.domain.mastery.LessonPlanner.RuleResults(it.answered, it.correct) }
}
