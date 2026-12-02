package com.example.domain.packs

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.stats.UnderstandingSplit
import kotlin.math.ceil

/** What the Progress tab shows for one grade pack. Pure data, built from progress and stats. */
data class GradeOverview(
    val pack: GradePack,
    val units: List<UnitOverview>,
    val counts: Map<MasteryStage, Int>,
    val total: Int,
    val unlock: UnlockMeter?
) {
    fun count(stage: MasteryStage) = counts[stage] ?: 0
}

data class UnitOverview(
    val number: Int,
    val title: String,
    val standards: List<StandardOverview>,
    val counts: Map<MasteryStage, Int>,
    val procedureAccuracy: Float?,
    val understandingAccuracy: Float?,
    val reviewsDue: Int
) {
    fun count(stage: MasteryStage) = counts[stage] ?: 0
}

data class StandardOverview(
    val standard: MasteryStandard,
    val stage: MasteryStage,
    val lastPracticedMillis: Long?,
    val nextReviewEpochDay: Long?,
    val reviewDue: Boolean,
    val split: UnderstandingSplit?,
    val subSkills: List<SubSkillOverview>
)

data class SubSkillOverview(
    val skill: MasterySubSkill,
    val attempts: Int,
    val correct: Int,
    val lastPracticedMillis: Long?
)

/** The "Grade N+1 unlock" meter: X of N mastered, Y retained, need Z retained. */
data class UnlockMeter(
    val nextTitle: String,
    val required: Int,
    val mastered: Int,
    val retained: Int,
    val retainedNeeded: Int,
    val unlocked: Boolean
)

enum class GradeChoiceState { OPEN, LOCKED, COMING_SOON }

data class GradeChoice(val pack: GradePack, val state: GradeChoiceState) {
    val label: String get() = pack.manifest.title
    val note: String
        get() = when (state) {
            GradeChoiceState.OPEN -> ""
            GradeChoiceState.LOCKED -> "Locked"
            GradeChoiceState.COMING_SOON -> "Coming soon"
        }
}

object ProgressOverviewBuilder {

    /** Every installed pack for the grade selector, in grade order. Only open packs can be selected. */
    fun choices(registry: GradePackRegistry, progress: Map<String, StandardMasteryProgress>): List<GradeChoice> =
        registry.packs.sortedWith(compareBy({ it.manifest.grade }, { it.manifest.order })).map { p ->
            GradeChoice(
                p,
                when {
                    p.manifest.status == PackStatus.PREVIEW -> GradeChoiceState.COMING_SOON
                    registry.isUnlocked(p, progress) -> GradeChoiceState.OPEN
                    else -> GradeChoiceState.LOCKED
                }
            )
        }

    /** The pack the tab opens on: the highest open pack on the main track, else the first open pack. */
    fun defaultChoice(choices: List<GradeChoice>): GradeChoice? =
        choices.filter { it.state == GradeChoiceState.OPEN && it.pack.manifest.track == "ccssm" }.maxByOrNull { it.pack.manifest.order }
            ?: choices.firstOrNull { it.state == GradeChoiceState.OPEN }

    fun build(
        registry: GradePackRegistry,
        pack: GradePack,
        progress: Map<String, StandardMasteryProgress>,
        splits: Map<String, UnderstandingSplit>,
        todayEpochDay: Long
    ): GradeOverview {
        val units = pack.units.map { u ->
            val rows = u.standards.map { s -> standardRow(s, progress[s.code], splits[s.code], todayEpochDay) }
            val unitSplit = rows.mapNotNull { it.split }.fold(UnderstandingSplit()) { a, b ->
                UnderstandingSplit(
                    a.proceduralAnswered + b.proceduralAnswered, a.proceduralCorrect + b.proceduralCorrect,
                    a.conceptualAnswered + b.conceptualAnswered, a.conceptualCorrect + b.conceptualCorrect
                )
            }
            UnitOverview(
                number = u.number,
                title = u.title,
                standards = rows,
                counts = rows.groupingBy { it.stage }.eachCount(),
                procedureAccuracy = unitSplit.proceduralAccuracy,
                understandingAccuracy = unitSplit.conceptualAccuracy,
                reviewsDue = rows.count { it.reviewDue }
            )
        }
        val all = units.flatMap { it.standards }
        val gate = registry.gateStatus(pack, progress)
        val codes = pack.gateCodes
        val unlock = UnlockMeter(
            nextTitle = registry.next(pack)?.manifest?.title ?: "the next grade",
            required = codes.size,
            mastered = codes.count { (progress[it]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.MASTERED) },
            retained = gate.retainedCount,
            retainedNeeded = ceil(codes.size * pack.manifest.gate.retainedFraction.toDouble() - 1e-9).toInt(),
            unlocked = gate.eligible
        )
        return GradeOverview(pack, units, all.groupingBy { it.stage }.eachCount(), all.size, unlock)
    }

    private fun standardRow(s: MasteryStandard, p: StandardMasteryProgress?, split: UnderstandingSplit?, today: Long): StandardOverview {
        val skills = s.subSkills.sortedBy { it.sortOrder }.map { k ->
            val sp = p?.subSkillProgress?.get(k.id)
            SubSkillOverview(k, sp?.attemptCount ?: 0, sp?.correctCount ?: 0, sp?.takeIf { it.attemptCount > 0 }?.updatedAtMillis?.takeIf { it > 0 })
        }
        val last = (skills.mapNotNull { it.lastPracticedMillis } + listOfNotNull(p?.practicedAtMillis, p?.masteredAtMillis, p?.retainedAtMillis)).maxOrNull()
        val stage = p?.stage ?: MasteryStage.NOT_STARTED
        val next = p?.nextReviewEpochDay
        return StandardOverview(
            standard = s,
            stage = stage,
            lastPracticedMillis = last,
            nextReviewEpochDay = next,
            reviewDue = next != null && next <= today && stage.isAtLeast(MasteryStage.MASTERED),
            split = split,
            subSkills = skills
        )
    }
}

/** A registry for a bare curriculum (screens rendered without the asset loader, e.g. previews and tests). */
fun GradePackRegistry.Companion.fromCurriculum(curriculum: MasteryCurriculum): GradePackRegistry {
    val packs = curriculum.standards.groupBy { it.grade }.toSortedMap().map { (grade, standards) ->
        val id = if (grade <= 6) GRADE_6_PACK_ID else if (grade == 7) GRADE_7_PREVIEW_PACK_ID else "ccssm-grade-$grade"
        GradePack(
            manifest = GradePackManifest(
                id = id, grade = grade, title = "Grade $grade", version = "built-in", schemaVersion = PackFormat.SCHEMA_VERSION,
                minAppVersionCode = 1, order = grade, status = if (grade <= 6) PackStatus.AVAILABLE else PackStatus.PREVIEW,
                plugin = CcssmBuiltInPlugin.id
            ),
            curriculum = curriculum.copy(pilotId = id, standards = standards),
            plugin = CcssmBuiltInPlugin,
            builtIn = true
        )
    }
    return GradePackRegistry(packs)
}
