package com.example.course.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** One row per lesson: path chosen last, when started and completed, how many times each path was finished. */
@Entity(tableName = "course_lesson_progress")
data class CourseLessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val lastPath: String?,
    val startedAtMillis: Long?,
    val completedAtMillis: Long?,
    val shortCompletions: Int,
    val fullCompletions: Int
)

/** BKT state for one skill and one track (how / why). */
@Entity(tableName = "course_skill_state", primaryKeys = ["skillId", "track"])
data class CourseSkillTrackEntity(
    val skillId: String,
    val track: String,
    val pLearned: Double,
    val attempts: Int,
    val correct: Int,
    /** Comma-separated difficulty tiers with a correct, no-hint answer. */
    val correctTiers: String,
    val updatedAtMillis: Long
)

/** Skill-level mastery and the FSRS review card (null fields until the skill is first mastered). */
@Entity(tableName = "course_review_card")
data class CourseReviewCardEntity(
    @PrimaryKey val skillId: String,
    val masteredAtMillis: Long?,
    val fsrsState: Int?,
    val fsrsStep: Int?,
    val stability: Double?,
    val difficulty: Double?,
    val dueMillis: Long?,
    val lastReviewMillis: Long?,
    val successfulReviews: Int,
    val lapses: Int,
    val sessionsAfterLesson: Int
)

/** Every answered course question (scored or not), for history, variant rotation and the Progress tab. */
@Entity(tableName = "course_attempt", indices = [Index("stepId"), Index("skillId")])
data class CourseAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionKind: String,
    val lessonId: String,
    val problemId: String,
    val stepId: String,
    val variant: Int,
    val skillId: String,
    val track: String,
    val tier: Int,
    val correct: Boolean,
    val hintsUsed: Int,
    val response: String,
    val eediMisconception: String?,
    val answeredAtMillis: Long
)

@Dao
interface CourseDao {
    @Query("SELECT * FROM course_lesson_progress")
    fun observeLessons(): Flow<List<CourseLessonProgressEntity>>

    @Query("SELECT * FROM course_lesson_progress WHERE lessonId = :id")
    suspend fun lesson(id: String): CourseLessonProgressEntity?

    @Upsert
    suspend fun upsertLesson(row: CourseLessonProgressEntity)

    @Query("SELECT * FROM course_skill_state")
    fun observeTracks(): Flow<List<CourseSkillTrackEntity>>

    @Query("SELECT * FROM course_skill_state")
    suspend fun tracks(): List<CourseSkillTrackEntity>

    @Upsert
    suspend fun upsertTrack(row: CourseSkillTrackEntity)

    @Query("SELECT * FROM course_review_card")
    fun observeCards(): Flow<List<CourseReviewCardEntity>>

    @Query("SELECT * FROM course_review_card")
    suspend fun cards(): List<CourseReviewCardEntity>

    @Upsert
    suspend fun upsertCard(row: CourseReviewCardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttempts(rows: List<CourseAttemptEntity>)

    @Query("SELECT stepId, COUNT(*) AS n FROM course_attempt GROUP BY stepId")
    suspend fun seenCounts(): List<StepCount>

    @Query("SELECT * FROM course_attempt ORDER BY answeredAtMillis DESC LIMIT :limit")
    fun observeRecentAttempts(limit: Int): Flow<List<CourseAttemptEntity>>

    @Query("SELECT problemId FROM course_attempt WHERE sessionKind = :kind ORDER BY answeredAtMillis DESC, id DESC LIMIT :limit")
    suspend fun recentProblems(kind: String, limit: Int): List<String>

    @Query("SELECT COUNT(*) FROM course_attempt")
    suspend fun attemptCount(): Int

    @Query("DELETE FROM course_lesson_progress") suspend fun clearLessons()
    @Query("DELETE FROM course_skill_state") suspend fun clearTracks()
    @Query("DELETE FROM course_review_card") suspend fun clearCards()
    @Query("DELETE FROM course_attempt") suspend fun clearAttempts()

    @Transaction
    suspend fun clearAll() {
        clearLessons(); clearTracks(); clearCards(); clearAttempts()
    }
}

data class StepCount(val stepId: String, val n: Int)
