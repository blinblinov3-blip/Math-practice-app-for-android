package com.example.domain.mastery

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.model.MathProblem
import kotlin.random.Random

/** One unit of the Grade 6 sequence as the placement test sees it. */
data class PlacementUnit(val unit: Int, val title: String, val standards: List<MasteryStandard>) {
    /** Base questions for the unit: about one per two standards, at least 2 and at most 4. */
    val baseItems: Int get() = ((standards.size + 1) / 2).coerceIn(2, 4)
}

data class PlacementItem(
    val number: Int,
    val unit: PlacementUnit,
    val standardCode: String,
    val problem: MathProblem
)

data class PlacementUnitResult(
    val unit: Int,
    val title: String,
    val asked: Int,
    val correct: Int,
    /** true = credited, false = not credited, null = not reached (test stopped first). */
    val passed: Boolean?
)

/**
 * Adaptive Grade 6 placement test.
 *
 * Walks the 8 units in teaching order. Each unit asks [PlacementUnit.baseItems] questions (the
 * first at medium difficulty, the rest hard). A unit passes at 75% or better; at exactly 50% one
 * hard tie-breaker decides. Two failed units in a row end the test, since the learner has reached
 * their frontier. Total length stays within [MAX_QUESTIONS] (19 to 25 when every unit is reached).
 *
 * Passing a unit credits its standards as PRACTICED only. The mixed mastery check and the spaced
 * reviews still have to happen before anything becomes MASTERED or RETAINED.
 */
class PlacementSession(
    curriculum: MasteryCurriculum,
    private val seed: Long
) {
    companion object {
        const val MAX_QUESTIONS = 25
        const val PASS_FRACTION = 0.75
        const val STOP_AFTER_FAILED_UNITS = 2

        fun unitsFor(curriculum: MasteryCurriculum): List<PlacementUnit> =
            curriculum.standardsForGrade(6)
                .sortedBy { it.teachingOrder }
                .groupBy { it.unit }
                .toSortedMap()
                .map { (unit, list) -> PlacementUnit(unit, list.first().unitTitle.ifBlank { "Unit $unit" }, list) }
    }

    val units: List<PlacementUnit> = unitsFor(curriculum)

    private var unitIndex = 0
    private var askedInUnit = 0
    private var correctInUnit = 0
    private var tieBreakerAsked = false
    private var failedInARow = 0
    private var asked = 0
    private val results = mutableListOf<PlacementUnitResult>()
    private var current: PlacementItem? = null
    private var lastAnswerCorrect = false

    var finished: Boolean = units.isEmpty()
        private set

    val questionsAnswered: Int get() = asked

    /** The question to show now, or null once the test is finished. */
    fun currentItem(): PlacementItem? {
        if (finished) return null
        current?.let { return it }
        val unit = units[unitIndex]
        val slot = askedInUnit
        val standard = if (slot < unit.baseItems) {
            unit.standards[(slot * unit.standards.size) / unit.baseItems]
        } else {
            unit.standards[(seed.toInt() and 0x7fffffff) % unit.standards.size]
        }
        val rng = Random(seed * 1_000_003L + asked * 7919L + unit.unit)
        // Probe the sub-skills that are open from the start; locked ones depend on later units.
        val skills = standard.subSkills.filter { it.requiresStandards.isEmpty() }.ifEmpty { standard.subSkills }
        val skill = skills[rng.nextInt(skills.size)]
        val difficulty = if (slot == 0) MasteryDifficulty.MEDIUM else MasteryDifficulty.HARD
        val problem = RpMasteryGenerators.generate(
            standard = standard,
            subSkill = skill,
            difficulty = difficulty,
            kind = MasteryItemKind.MIXED_CHECK, // no hints during placement
            rng = rng,
            id = "placement-${asked + 1}"
        )
        return PlacementItem(asked + 1, unit, standard.code, problem).also { current = it }
    }

    /** Grades [response] for the current question and advances. Returns whether it was correct. */
    fun answer(response: String): Boolean {
        val item = currentItem() ?: return false
        val correct = CurriculumRepository.isAnswerCorrect(item.problem, response)
        asked++
        askedInUnit++
        if (correct) correctInUnit++
        lastAnswerCorrect = correct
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
            results += PlacementUnitResult(u.unit, u.title, if (i == unitIndex) askedInUnit else 0, if (i == unitIndex) correctInUnit else 0, null)
        }
    }

    private fun advance() {
        val unit = units[unitIndex]
        if (askedInUnit < unit.baseItems) {
            if (asked >= MAX_QUESTIONS) finishNow()
            return
        }
        val fraction = correctInUnit.toDouble() / askedInUnit
        val passed: Boolean? = when {
            tieBreakerAsked -> lastAnswerCorrect
            fraction >= PASS_FRACTION -> true
            // At exactly 50%, one hard tie-breaker decides (when there is room for it).
            correctInUnit * 2 == askedInUnit && roomForTieBreaker() -> null
            else -> false
        }
        if (passed == null) {
            tieBreakerAsked = true
            return
        }
        results += PlacementUnitResult(unit.unit, unit.title, askedInUnit, correctInUnit, passed)
        failedInARow = if (passed) 0 else failedInARow + 1
        unitIndex++
        askedInUnit = 0
        correctInUnit = 0
        tieBreakerAsked = false
        if (unitIndex >= units.size || failedInARow >= STOP_AFTER_FAILED_UNITS || asked >= MAX_QUESTIONS) {
            finishNow()
        }
    }

    /** Keeps enough room for every remaining unit's base questions within [MAX_QUESTIONS]. */
    private fun roomForTieBreaker(): Boolean {
        val remainingBase = units.drop(unitIndex + 1).sumOf { it.baseItems }
        return asked + 1 + remainingBase <= MAX_QUESTIONS
    }

    fun unitResults(): List<PlacementUnitResult> = results.toList()

    /** Standards to credit as PRACTICED: every standard in a passed unit. */
    fun creditedStandardCodes(): List<String> {
        val passedUnits = results.filter { it.passed == true }.map { it.unit }.toSet()
        return units.filter { it.unit in passedUnits }.flatMap { u -> u.standards.map { it.code } }
    }
}
