package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val currentTierLevel: Int = 1,
    val highestTierReached: Int = 1,
    val totalMasteredTiers: Int = 0,
    val consecutiveCorrect: Int = 0,
    val totalSolved: Int = 0,
    val totalCorrect: Int = 0,
    val lastActiveEpochDay: Long = -1L,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

@Entity(tableName = "streak_data")
data class StreakEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedEpochDay: Long = -1L,
    val totalDaysCompleted: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

@Entity(
    tableName = "daily_sessions",
    indices = [Index(value = ["tierLevel"])]
)
data class DailySessionEntity(
    @PrimaryKey val epochDay: Long,
    val tierLevel: Int,
    val solvedCount: Int,
    val correctCount: Int,
    val totalProblems: Int,
    val completed: Boolean,
    val lessonCompleted: Boolean,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "problem_attempts",
    indices = [
        Index(value = ["epochDay"]),
        Index(value = ["tierLevel"]),
        Index(value = ["problemId"]),
        Index(value = ["timestampMillis"])
    ]
)
data class ProblemAttemptEntity(
    @PrimaryKey val attemptKey: String,
    val epochDay: Long,
    val problemIndex: Int,
    val problemId: String,
    val tierLevel: Int,
    val topicTag: String,
    val prompt: String,
    val formulaDisplay: String,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val isBonus: Boolean,
    val timestampMillis: Long
)

@Entity(tableName = "tier_progress")
data class TierProgressEntity(
    @PrimaryKey val tierLevel: Int,
    val solvedCount: Int,
    val correctCount: Int,
    val unlocked: Boolean,
    val mastered: Boolean
)
