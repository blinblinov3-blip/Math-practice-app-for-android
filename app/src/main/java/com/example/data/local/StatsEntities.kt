package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query

/** One wrong answer that matched a tagged misconception (local only; feeds the Stats screen). */
@Entity(tableName = "misconception_events")
data class MisconceptionEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val standardCode: String,
    val subSkillId: String,
    val misconceptionId: String,
    val epochDay: Long,
    val timestampMillis: Long
)

/** One answered mastery item, tagged as understanding (conceptual) or procedure. Local only. */
@Entity(tableName = "answer_kind_events")
data class AnswerKindEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val standardCode: String,
    val conceptual: Boolean,
    val isCorrect: Boolean,
    /** "practice" for daily work, "placement" for the placement test. */
    val source: String,
    val epochDay: Long,
    val timestampMillis: Long
)

data class KindAccuracyRow(val conceptual: Boolean, val answered: Int, val correct: Int)

data class StandardKindRow(val standardCode: String, val answered: Int, val correct: Int)

data class StandardSplitRow(val standardCode: String, val conceptual: Boolean, val answered: Int, val correct: Int)

data class DayTotalRow(val epochDay: Long, val answered: Int, val correct: Int)

data class TagCountRow(val misconceptionId: String, val count: Int)

@Dao
interface StatsDao {
    @Insert
    suspend fun insertMisconceptionEvent(event: MisconceptionEventEntity)

    /** Problems answered and answered correctly per day, from [fromEpochDay] on. */
    @Query(
        "SELECT epochDay AS epochDay, COUNT(*) AS answered, " +
            "SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) AS correct " +
            "FROM problem_attempts WHERE epochDay >= :fromEpochDay GROUP BY epochDay ORDER BY epochDay ASC"
    )
    suspend fun dailyTotals(fromEpochDay: Long): List<DayTotalRow>

    @Query(
        "SELECT misconceptionId AS misconceptionId, COUNT(*) AS count FROM misconception_events " +
            "WHERE epochDay >= :fromEpochDay GROUP BY misconceptionId ORDER BY count DESC, misconceptionId ASC LIMIT :limit"
    )
    suspend fun topMisconceptions(fromEpochDay: Long, limit: Int): List<TagCountRow>

    @Query("DELETE FROM misconception_events")
    suspend fun clearMisconceptionEvents()

    @Insert
    suspend fun insertAnswerKindEvent(event: AnswerKindEventEntity)

    /** Accuracy split into understanding (conceptual = 1) and procedure (conceptual = 0) items. */
    @Query(
        "SELECT conceptual AS conceptual, COUNT(*) AS answered, " +
            "SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) AS correct " +
            "FROM answer_kind_events WHERE epochDay >= :fromEpochDay GROUP BY conceptual"
    )
    suspend fun kindAccuracy(fromEpochDay: Long): List<KindAccuracyRow>

    /** Understanding-item results per standard since [fromEpochDay] (for "rules repeatedly missed"). */
    @Query(
        "SELECT standardCode AS standardCode, COUNT(*) AS answered, " +
            "SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) AS correct " +
            "FROM answer_kind_events WHERE conceptual = 1 AND epochDay >= :fromEpochDay GROUP BY standardCode"
    )
    suspend fun conceptualByStandard(fromEpochDay: Long): List<StandardKindRow>

    /** All-time procedure/understanding results per standard (the Progress tab's unit accuracy). */
    @Query(
        "SELECT standardCode AS standardCode, conceptual AS conceptual, COUNT(*) AS answered, " +
            "SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) AS correct " +
            "FROM answer_kind_events WHERE epochDay >= :fromEpochDay GROUP BY standardCode, conceptual"
    )
    suspend fun splitByStandard(fromEpochDay: Long): List<StandardSplitRow>

    @Query("DELETE FROM answer_kind_events")
    suspend fun clearAnswerKindEvents()
}
