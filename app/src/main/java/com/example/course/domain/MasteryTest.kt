package com.example.course.domain

import kotlin.math.max

/**
 * Settings for the Test tab (docs/COURSE_PILOT.md, "Test"). Kept in one place so they are easy to change.
 */
object TestConfig {
    /** A lesson's Test: at least this many How (solving) and Why (rules) questions, at most [MAX_QUESTIONS]. */
    const val MIN_HOW = 5
    const val MIN_WHY = 2
    const val MAX_QUESTIONS = 12

    /** A review Test (the FSRS mastery recheck shown on Today). */
    const val REVIEW_MIN_HOW = 3
    const val REVIEW_MIN_WHY = 2
    const val REVIEW_MAX_QUESTIONS = 10

    /** After the end-of-Test review, a retake can start straight away (with fresh questions). */
    const val RETAKE_IMMEDIATELY = true

    /** No hints in a Test; hints stay in lessons and Endless. */
    const val HINTS_IN_TEST = false

    /**
     * Each Test starts from the stored evidence, capped here, so its own answers have to confirm mastery: from the cap
     * one clean correct answer passes 0.95 and one wrong answer drops well below it. Without the cap, months of
     * correct answers would make BKT nearly certain and a forgotten skill could survive a failed review Test.
     */
    const val START_CAP = 0.90

    fun limits(kind: SessionKind): Limits = if (kind == SessionKind.REVIEW) Limits(REVIEW_MIN_HOW, REVIEW_MIN_WHY, REVIEW_MAX_QUESTIONS)
    else Limits(MIN_HOW, MIN_WHY, MAX_QUESTIONS)

    data class Limits(val minHow: Int, val minWhy: Int, val maxQuestions: Int)
}

/** One question already answered in a running Test. */
data class TestAnswer(
    val skillId: String,
    val track: Track,
    val tier: Int,
    val kind: AnswerKind,
    val problemId: String,
    val stepId: String,
    val correct: Boolean
) {
    fun scored(): ScoredAnswer = ScoredAnswer(skillId, track, tier, kind, correct, hintsUsed = 0)
}

/** Where a skill stands during a Test. */
enum class SkillVerdict { MASTERED, NOT_MASTERED, UNDECIDED }

/**
 * A running Test (immutable; every answer gives a new value). [start] is each skill's evidence when the Test began;
 * the Test's own answers are applied on top with the same BKT update the repository uses, so the verdict shown
 * at the end is exactly what gets saved.
 */
data class TestRun(
    val kind: SessionKind,
    val lessonId: String,
    val skills: List<String>,
    val start: Map<String, SkillState>,
    val answers: List<TestAnswer> = emptyList()
) {
    init { require(kind == SessionKind.TEST || kind == SessionKind.REVIEW) { "Not a Test kind: $kind" } }

    val limits: TestConfig.Limits get() = TestConfig.limits(kind)
    val howAsked: Int get() = answers.count { it.track == Track.HOW }
    val whyAsked: Int get() = answers.count { it.track == Track.WHY }
    fun asked(skillId: String, track: Track): Int = answers.count { it.skillId == skillId && it.track == track }

    fun record(a: TestAnswer): TestRun = copy(answers = answers + a)
}

/**
 * The adaptive mastery Test: picks the next question, decides when to stop, and gives each skill's verdict.
 *
 * Stops when the minimum number of How and Why questions has been asked AND every skill is decided:
 *  - MASTERED: [MasteryRule] passes on the evidence (BKT ≥ 0.95 on How and Why, How correct on ≥ 2 tiers,
 *    ≥ 2 correct Why answers, ≥ 5 answers), and the skill had at least one How and one Why question in this Test;
 *  - NOT_MASTERED ("clearly below"): even if every remaining question allowed in this Test were answered correctly,
 *    the rule could not pass (BKT can't reach 0.95 in time, or the content pool has too few unused questions).
 * It also stops at the question limit, or when no eligible question is left. Undecided at the end = not mastered.
 */
object MasteryTest {

    fun evidence(pack: CoursePack, run: TestRun): Map<String, SkillState> = run.skills.associateWith { sk ->
        var s = LearnerModel.testStart(run.start.getValue(sk))
        for (a in run.answers.filter { it.skillId == sk }) s = LearnerModel.bkt(s, a.scored(), pack.bktFor(sk))
        s
    }

    fun verdicts(pack: CoursePack, run: TestRun): Map<String, SkillVerdict> {
        val ev = evidence(pack, run)
        val remaining = run.limits.maxQuestions - run.answers.size
        return run.skills.associateWith { sk -> verdict(pack, run, sk, ev.getValue(sk), remaining) }
    }

    private fun verdict(pack: CoursePack, run: TestRun, sk: String, s: SkillState, remaining: Int): SkillVerdict {
        val tested = run.asked(sk, Track.HOW) > 0 && run.asked(sk, Track.WHY) > 0
        if (tested && MasteryRule.isMastered(s.how, s.why)) return SkillVerdict.MASTERED
        val need = questionsNeeded(pack, run, sk, s) ?: return SkillVerdict.NOT_MASTERED
        return if (need > remaining) SkillVerdict.NOT_MASTERED else SkillVerdict.UNDECIDED
    }

    /**
     * The fewest further questions (all answered correctly) that could make the skill pass, or null if the unused
     * questions in the pool can't do it at all.
     */
    fun questionsNeeded(pack: CoursePack, run: TestRun, sk: String, s: SkillState): Int? {
        val p = pack.bktFor(sk)
        val used = run.answers.map { it.problemId }.toSet()
        fun unused(track: Track) = pack.checkProblems(sk).flatMap { it.steps }
            .filter { it.skillId == sk && it.track == track && it.problemId !in used && !conflictsWith(it.problemId, used) }
        var total = 0
        for (track in Track.entries) {
            val e = s.track(track)
            val pool = unused(track)
            // Typed answers move BKT further (lower guess rate), so the optimistic count uses them first.
            val kinds = pool.map { if (it.type == StepType.TEXT_BOX) AnswerKind.TYPED else AnswerKind.CHOICE }.sortedBy { if (it == AnswerKind.TYPED) 0 else 1 }
            var pl = e.pLearned
            var n = 0
            while (pl < Bkt.MASTERY_THRESHOLD) {
                if (n >= kinds.size) return null
                pl = Bkt.update(pl, true, kinds[n], p); n++
            }
            var needed = n
            if (track == Track.HOW) {
                val missingTiers = (1..3).filter { it !in e.correctTiers }
                val tiersNeeded = max(0, MasteryRule.MIN_TIERS - e.correctTiers.size)
                if (tiersNeeded > 0 && pool.map { it.tier }.distinct().count { it in missingTiers } < tiersNeeded) return null
                needed = max(needed, tiersNeeded)
            } else {
                needed = max(needed, MasteryRule.MIN_CORRECT_WHY - e.correct)
            }
            if (run.asked(sk, track) == 0) needed = max(needed, 1)
            if (needed > pool.size) return null
            total += needed
        }
        total = max(total, MasteryRule.MIN_ANSWERS - (s.how.attempts + s.why.attempts))
        return total
    }

    fun isFinished(pack: CoursePack, run: TestRun, seen: Map<String, Int> = emptyMap()): Boolean {
        val l = run.limits
        if (run.answers.size >= l.maxQuestions) return true
        if (next(pack, run, seen) == null) return true
        if (run.howAsked < l.minHow || run.whyAsked < l.minWhy) return false
        return verdicts(pack, run).values.none { it == SkillVerdict.UNDECIDED }
    }

    /** The next question, or null if no eligible question is left. */
    fun next(pack: CoursePack, run: TestRun, seen: Map<String, Int>): Planner.Planned? {
        val l = run.limits
        if (run.answers.size >= l.maxQuestions) return null
        val ev = evidence(pack, run)
        val verdicts = verdicts(pack, run)
        val howShort = run.howAsked < l.minHow
        val whyShort = run.whyAsked < l.minWhy
        data class Need(val skill: String, val track: Track, val blocking: Boolean)
        val needs = run.skills.flatMap { sk -> Track.entries.map { t -> Need(sk, t, blocks(ev.getValue(sk), sk, t, run) && verdicts[sk] == SkillVerdict.UNDECIDED) } }
        val ordered = needs.sortedWith(
            compareBy<Need>(
                { !it.blocking },
                // Fill whichever minimum is still short; once both are met, How before Why.
                { !((it.track == Track.HOW && howShort) || (it.track == Track.WHY && whyShort)) },
                { run.asked(it.skill, it.track) },
                { run.answers.count { a -> a.skillId == it.skill } },
                { it.track.ordinal },
                { run.skills.indexOf(it.skill) }
            )
        )
        // After the minimums are met, only blocking needs are worth a question.
        val useful = if (howShort || whyShort) ordered.filter { it.blocking || (it.track == Track.HOW && howShort) || (it.track == Track.WHY && whyShort) } else ordered.filter { it.blocking }
        // Never run out of room for the minimums: when the slots left only just cover them, ask only those.
        val howDef = max(0, l.minHow - run.howAsked)
        val whyDef = max(0, l.minWhy - run.whyAsked)
        val tight = howDef + whyDef >= l.maxQuestions - run.answers.size
        val pickFrom = if (tight) ordered.filter { (it.track == Track.HOW && howDef > 0) || (it.track == Track.WHY && whyDef > 0) } else useful
        for (n in pickFrom) pickFor(pack, run, ev.getValue(n.skill), n.skill, n.track, seen)?.let { return it }
        return null
    }

    /** Two problems that give each other away are never in the same Test. */
    private fun conflictsWith(problemId: String, used: Set<String>): Boolean =
        Planner.conflicts.any { c -> problemId in c && (c - problemId).any { it in used } }

    private fun blocks(s: SkillState, sk: String, t: Track, run: TestRun): Boolean {
        val e = s.track(t)
        if (run.asked(sk, t) == 0) return true
        if (e.pLearned < Bkt.MASTERY_THRESHOLD) return true
        return if (t == Track.HOW) e.correctTiers.size < MasteryRule.MIN_TIERS else e.correct < MasteryRule.MIN_CORRECT_WHY
    }

    private fun pickFor(pack: CoursePack, run: TestRun, s: SkillState, sk: String, t: Track, seen: Map<String, Int>): Planner.Planned? {
        val used = run.answers.map { it.problemId }.toSet()
        val missingTiers = (1..3).filter { it !in s.how.correctTiers }
        val candidate = pack.checkProblems(sk).flatMap { it.steps }
            .filter { it.skillId == sk && it.track == t && it.problemId !in used && !conflictsWith(it.problemId, used) }
            .minWithOrNull(
                compareBy<OatStep>(
                    { if (t == Track.HOW && it.tier !in missingTiers) 1 else 0 },
                    { seen[it.id] ?: 0 },
                    { it.tier },
                    { it.id }
                )
            ) ?: return null
        return Planner.plannedFor(pack, candidate, seen)
    }
}
