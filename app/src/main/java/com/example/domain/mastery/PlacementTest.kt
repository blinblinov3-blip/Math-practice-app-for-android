package com.example.domain.mastery

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.model.MathProblem
import kotlin.random.Random

/** The two halves of every unit in the placement test. */
enum class PlacementPart { PROCEDURE, UNDERSTANDING }

/** One unit of the Grade 6 sequence as the placement test sees it. */
data class PlacementUnit(val unit: Int, val title: String, val standards: List<MasteryStandard>) {
    /** Procedure ("can you do it") questions: 2 for units of up to 4 standards, otherwise 4. */
    val procedureItems: Int get() = if (standards.size <= 4) 2 else 4

    /** Understanding ("do you know why") questions: 2 when the unit has conceptual items. */
    val understandingItems: Int get() = if (standards.any { ConceptualGenerators.hasConceptual(it.code) }) 2 else 0

    val baseItems: Int get() = procedureItems + understandingItems

    /** Base question order: procedure and understanding interleaved (P, U, P, U, then any extra P). */
    val basePlan: List<PlacementPart>
        get() = buildList {
            var p = 0
            var u = 0
            while (p < procedureItems || u < understandingItems) {
                if (p < procedureItems) { add(PlacementPart.PROCEDURE); p++ }
                if (u < understandingItems) { add(PlacementPart.UNDERSTANDING); u++ }
            }
        }
}

data class PlacementItem(
    val number: Int,
    val unit: PlacementUnit,
    val standardCode: String,
    val problem: MathProblem,
    val part: PlacementPart = PlacementPart.PROCEDURE
)

data class PlacementUnitResult(
    val unit: Int,
    val title: String,
    val asked: Int,
    val correct: Int,
    /** true = credited (both parts passed), false = not credited, null = not reached. */
    val passed: Boolean?,
    val procedureAsked: Int = asked,
    val procedureCorrect: Int = correct,
    val understandingAsked: Int = 0,
    val understandingCorrect: Int = 0,
    /** null when the part was not decided (not reached, or the unit has no such part). */
    val procedurePassed: Boolean? = passed,
    val understandingPassed: Boolean? = null
) {
    /** What the learner should do next for this unit. */
    val feedback: String
        get() = when {
            passed == null -> "Not reached"
            passed -> "Credited: you can do it and explain why"
            procedurePassed == true && understandingPassed == false -> "You can compute, but review why it works"
            procedurePassed == false && understandingPassed == true -> "You understand the idea; practice the steps"
            else -> "To learn"
        }
}

/**
 * Adaptive Grade 6 placement test that checks both procedure and understanding.
 *
 * Walks the 8 units in teaching order. Each unit has a procedure part (2 questions, 4 for the
 * larger units) and an understanding part (2 questions: why a rule works, which step is valid,
 * spot the error, always/sometimes/never, transfer). Questions are interleaved.
 *
 * Each part passes at 75% or better; at exactly 50% one hard tie-breaker for that part decides
 * (when the question budget allows). A unit is credited only when BOTH parts pass, and the result
 * says which part failed. Two units in a row with a failed procedure part end the test, since the
 * learner has reached their frontier; a failed understanding part alone does not stop the test.
 *
 * Passing a unit credits its standards as PRACTICED only. The mixed mastery check (which includes
 * an understanding item) and the spaced reviews still have to happen before MASTERED/RETAINED.
 */
class PlacementSession(
    curriculum: MasteryCurriculum,
    private val seed: Long
) {
    companion object {
        const val MAX_QUESTIONS = 40
        const val PASS_FRACTION = 0.75
        const val STOP_AFTER_FAILED_UNITS = 2

        fun unitsFor(curriculum: MasteryCurriculum): List<PlacementUnit> =
            curriculum.standardsForGrade(6)
                .sortedBy { it.teachingOrder }
                .groupBy { it.unit }
                .toSortedMap()
                .map { (unit, list) -> PlacementUnit(unit, list.first().unitTitle.ifBlank { "Unit $unit" }, list) }
    }

    private class PartState {
        var asked = 0
        var correct = 0
        var tieAsked = false
        var tieCorrect = false

        /** true pass, false fail, null = exactly 50% (tie-breaker candidate), or nothing asked. */
        fun decision(): Boolean? = when {
            asked == 0 -> null
            tieAsked -> tieCorrect
            correct.toDouble() / asked >= PASS_FRACTION -> true
            correct * 2 == asked -> null
            else -> false
        }
    }

    val units: List<PlacementUnit> = unitsFor(curriculum)

    private var unitIndex = 0
    private var procedure = PartState()
    private var understanding = PartState()
    private val queue = ArrayDeque<Pair<PlacementPart, Boolean>>() // part, isTieBreaker
    private var askedInUnit = 0
    private var failedProcedureInARow = 0
    private var asked = 0
    private val results = mutableListOf<PlacementUnitResult>()
    private var current: PlacementItem? = null
    private var currentIsTie = false

    var finished: Boolean = units.isEmpty()
        private set

    val questionsAnswered: Int get() = asked

    init {
        if (!finished) startUnit()
    }

    private fun startUnit() {
        procedure = PartState()
        understanding = PartState()
        askedInUnit = 0
        queue.clear()
        units[unitIndex].basePlan.forEach { queue.addLast(it to false) }
    }

    /** The question to show now, or null once the test is finished. */
    fun currentItem(): PlacementItem? {
        if (finished) return null
        current?.let { return it }
        val unit = units[unitIndex]
        val (part, isTie) = queue.first()
        val state = if (part == PlacementPart.PROCEDURE) procedure else understanding
        val rng = Random(seed * 1_000_003L + asked * 7919L + unit.unit)
        val difficulty = if (state.asked == 0) MasteryDifficulty.MEDIUM else MasteryDifficulty.HARD
        val id = "placement-${asked + 1}"
        val item = when (part) {
            PlacementPart.PROCEDURE -> {
                val standard = if (!isTie) {
                    unit.standards[(state.asked * unit.standards.size) / unit.procedureItems]
                } else {
                    unit.standards[(seed.toInt() and 0x7fffffff) % unit.standards.size]
                }
                // Probe the sub-skills open from the start; locked ones depend on later units.
                val skills = standard.subSkills.filter { it.requiresStandards.isEmpty() }.ifEmpty { standard.subSkills }
                val skill = skills[rng.nextInt(skills.size)]
                val problem = RpMasteryGenerators.generateProcedural(
                    standard = standard,
                    subSkill = skill,
                    difficulty = difficulty,
                    kind = MasteryItemKind.REVIEW, // no hints during placement
                    rng = rng,
                    id = id
                ).let(GeneratorGuards::sanitize)
                PlacementItem(asked + 1, unit, standard.code, problem, part)
            }
            PlacementPart.UNDERSTANDING -> {
                val withConcepts = unit.standards.filter { ConceptualGenerators.hasConceptual(it.code) }
                // Spread the understanding questions across the unit, offset from the procedure picks.
                val index = if (!isTie) {
                    ((2 * state.asked + 1) * withConcepts.size) / (2 * unit.understandingItems)
                } else {
                    rng.nextInt(withConcepts.size)
                }
                val standard = withConcepts[index.coerceIn(0, withConcepts.size - 1)]
                val template = ((seed.toInt() and 0x7fffffff) + state.asked) % ConceptualGenerators.templateCount(standard.code)
                val problem = ConceptualGenerators.generate(
                    standard = standard,
                    difficulty = difficulty,
                    kind = MasteryItemKind.MIXED_CHECK, // no hints during placement
                    rng = rng,
                    id = id,
                    templateIndex = template
                )!!.let(GeneratorGuards::sanitize)
                PlacementItem(asked + 1, unit, standard.code, problem, part)
            }
        }
        currentIsTie = isTie
        return item.also { current = it }
    }

    /** Grades [response] for the current question and advances. Returns whether it was correct. */
    fun answer(response: String): Boolean {
        val item = currentItem() ?: return false
        val correct = CurriculumRepository.isAnswerCorrect(item.problem, response)
        val state = if (item.part == PlacementPart.PROCEDURE) procedure else understanding
        state.asked++
        if (correct) state.correct++
        if (currentIsTie) {
            state.tieAsked = true
            state.tieCorrect = correct
        }
        asked++
        askedInUnit++
        queue.removeFirst()
        current = null
        advance()
        return correct
    }

    /** Ends the test now; units not finished are reported as not reached. */
    fun finishNow() {
        if (finished) return
        finished = true
        current = null
        for (i in unitIndex until units.size) {
            val u = units[i]
            val here = i == unitIndex
            results += PlacementUnitResult(
                unit = u.unit,
                title = u.title,
                asked = if (here) askedInUnit else 0,
                correct = if (here) procedure.correct + understanding.correct else 0,
                passed = null,
                procedureAsked = if (here) procedure.asked else 0,
                procedureCorrect = if (here) procedure.correct else 0,
                understandingAsked = if (here) understanding.asked else 0,
                understandingCorrect = if (here) understanding.correct else 0,
                procedurePassed = null,
                understandingPassed = null
            )
        }
    }

    private fun advance() {
        if (queue.isNotEmpty()) {
            if (asked >= MAX_QUESTIONS) finishNow()
            return
        }
        val unit = units[unitIndex]
        // Base questions done: at exactly 50%, one hard tie-breaker per part decides, if there is room.
        val pending = buildList {
            if (procedure.decision() == null && procedure.asked > 0 && !procedure.tieAsked) add(PlacementPart.PROCEDURE)
            if (understanding.decision() == null && understanding.asked > 0 && !understanding.tieAsked) add(PlacementPart.UNDERSTANDING)
        }
        if (pending.isNotEmpty() && roomFor(pending.size)) {
            pending.forEach { queue.addLast(it to true) }
            return
        }
        val procedurePassed = procedure.decision() ?: false
        val understandingPassed: Boolean? = if (unit.understandingItems == 0) null else (understanding.decision() ?: false)
        val passed = procedurePassed && understandingPassed != false
        results += PlacementUnitResult(
            unit = unit.unit,
            title = unit.title,
            asked = askedInUnit,
            correct = procedure.correct + understanding.correct,
            passed = passed,
            procedureAsked = procedure.asked,
            procedureCorrect = procedure.correct,
            understandingAsked = understanding.asked,
            understandingCorrect = understanding.correct,
            procedurePassed = procedurePassed,
            understandingPassed = understandingPassed
        )
        failedProcedureInARow = if (procedurePassed) 0 else failedProcedureInARow + 1
        unitIndex++
        if (unitIndex >= units.size || failedProcedureInARow >= STOP_AFTER_FAILED_UNITS || asked >= MAX_QUESTIONS) {
            finishNow()
        } else {
            startUnit()
        }
    }

    /** Keeps enough room for every remaining unit's base questions within [MAX_QUESTIONS]. */
    private fun roomFor(extra: Int): Boolean {
        val remainingBase = units.drop(unitIndex + 1).sumOf { it.baseItems }
        return asked + extra + remainingBase <= MAX_QUESTIONS
    }

    fun unitResults(): List<PlacementUnitResult> = results.toList()

    /** Standards to credit as PRACTICED: every standard in a unit where both parts passed. */
    fun creditedStandardCodes(): List<String> {
        val passedUnits = results.filter { it.passed == true }.map { it.unit }.toSet()
        return units.filter { it.unit in passedUnits }.flatMap { u -> u.standards.map { it.code } }
    }
}
