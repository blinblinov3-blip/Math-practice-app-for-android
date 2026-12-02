package com.example.domain.stats

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasterySchedule
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import kotlin.math.ceil

data class DayStat(val epochDay: Long, val answered: Int, val correct: Int) {
    val accuracy: Float? get() = if (answered == 0) null else correct.toFloat() / answered
}

data class UnitStageCounts(
    val unit: Int,
    val title: String,
    val total: Int,
    val countsByStage: Map<MasteryStage, Int>
) {
    fun count(stage: MasteryStage): Int = countsByStage[stage] ?: 0
}

data class MisconceptionStat(val id: String, val label: String, val count: Int)

data class Grade7UnlockStat(
    val required: Int,
    val mastered: Int,
    val retained: Int,
    /** Retained standards needed to meet the retention threshold. */
    val retainedNeeded: Int,
    val unlocked: Boolean
)

/** Accuracy on "can you do it" (procedure) vs "do you know why" (understanding) items. */
data class UnderstandingSplit(
    val proceduralAnswered: Int = 0,
    val proceduralCorrect: Int = 0,
    val conceptualAnswered: Int = 0,
    val conceptualCorrect: Int = 0
) {
    val proceduralAccuracy: Float? get() = if (proceduralAnswered == 0) null else proceduralCorrect.toFloat() / proceduralAnswered
    val conceptualAccuracy: Float? get() = if (conceptualAnswered == 0) null else conceptualCorrect.toFloat() / conceptualAnswered

    /** A short coaching line when one side clearly lags (at least 5 answers each, 15+ points apart). */
    val advice: String?
        get() {
            val p = proceduralAccuracy ?: return null
            val c = conceptualAccuracy ?: return null
            if (proceduralAnswered < 5 || conceptualAnswered < 5) return null
            return when {
                p - c >= 0.15f -> "You can compute well. Spend time on the Rules & why in each lesson so new variations don't stop you."
                c - p >= 0.15f -> "You understand the ideas. More step-by-step practice will make the procedures reliable."
                else -> null
            }
        }

    companion object {
        fun of(rows: List<Triple<Boolean, Int, Int>>): UnderstandingSplit {
            val proc = rows.filter { !it.first }
            val concept = rows.filter { it.first }
            return UnderstandingSplit(
                proceduralAnswered = proc.sumOf { it.second },
                proceduralCorrect = proc.sumOf { it.third },
                conceptualAnswered = concept.sumOf { it.second },
                conceptualCorrect = concept.sumOf { it.third }
            )
        }
    }
}

data class StatsSnapshot(
    val currentStreak: Int,
    val bestStreak: Int,
    val days: List<DayStat>,
    val totalAnswered: Int,
    val totalCorrect: Int,
    val units: List<UnitStageCounts>,
    val topMisconceptions: List<MisconceptionStat>,
    val grade7: Grade7UnlockStat,
    val understanding: UnderstandingSplit = UnderstandingSplit(),
    /** Procedure vs understanding results per standard code (all time). */
    val byStandard: Map<String, UnderstandingSplit> = emptyMap()
) {
    val overallAccuracy: Float? get() = if (totalAnswered == 0) null else totalCorrect.toFloat() / totalAnswered
}

/** Pure aggregation for the on-device Stats screen. Nothing here touches the network. */
object StatsAggregator {

    /** One entry per day in [fromEpochDay, toEpochDay], zero-filled where nothing was answered. */
    fun fillDays(rows: List<Triple<Long, Int, Int>>, fromEpochDay: Long, toEpochDay: Long): List<DayStat> {
        val byDay = rows.associateBy({ it.first }, { it })
        return (fromEpochDay..toEpochDay).map { day ->
            val r = byDay[day]
            DayStat(day, r?.second ?: 0, r?.third ?: 0)
        }
    }

    fun unitStageCounts(
        curriculum: MasteryCurriculum,
        progress: Map<String, StandardMasteryProgress>,
        grade: Int = 6
    ): List<UnitStageCounts> =
        curriculum.standardsForGrade(grade)
            .sortedBy { it.teachingOrder }
            .groupBy { it.unit }
            .toSortedMap()
            .map { (unit, standards) ->
                val counts = standards
                    .groupingBy { progress[it.code]?.stage ?: MasteryStage.NOT_STARTED }
                    .eachCount()
                UnitStageCounts(unit, standards.first().unitTitle.ifBlank { "Unit $unit" }, standards.size, counts)
            }

    fun grade7Unlock(requiredCodes: List<String>, progress: Map<String, StandardMasteryProgress>): Grade7UnlockStat {
        val stages = requiredCodes.map { progress[it]?.stage ?: MasteryStage.NOT_STARTED }
        val mastered = stages.count { it.isAtLeast(MasteryStage.MASTERED) }
        val retained = stages.count { it == MasteryStage.RETAINED }
        val needed = ceil(requiredCodes.size * MasterySchedule.RETENTION_THRESHOLD.toDouble() - 1e-9).toInt()
        return Grade7UnlockStat(
            required = requiredCodes.size,
            mastered = mastered,
            retained = retained,
            retainedNeeded = needed,
            unlocked = MasteryEngine.evaluateTierAdvance(1, requiredCodes, progress).eligible
        )
    }

    /** "unit_rate_inverted" / "flipped-order" -> "Unit rate inverted" / "Flipped order". */
    fun misconceptionLabel(id: String): String =
        id.replace('_', ' ').replace('-', ' ').trim().replaceFirstChar { it.uppercase() }
}
