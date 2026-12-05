package com.example.course.domain

import com.example.course.domain.fsrs.FsrsCard
import com.example.course.domain.fsrs.FsrsRating
import com.example.course.domain.fsrs.FsrsScheduler
import com.example.course.domain.fsrs.FsrsState

/**
 * Kinds of answering session, stored by [key] in `course_attempt.sessionKind`.
 *  - TEST: a lesson's mastery Test. REVIEW: the FSRS recheck of a mastered lesson (a shorter Test). These two are
 *    the only sessions that change mastery.
 *  - LESSON_CHECK: the check inside a lesson (learning evidence for BKT; never changes mastery).
 *  - ENDLESS: Endless mode; changes only the Endless tier, never BKT or mastery.
 *  - EXPLORE: guided lesson questions, never scored.
 *  - SKILL_CHECK and PRACTICE: 8.0 sessions, no longer started; kept so old rows still parse.
 */
enum class SessionKind(val key: String) {
    LESSON_CHECK("lesson_check"), SKILL_CHECK("skill_check"), REVIEW("review"), PRACTICE("practice"), EXPLORE("explore"),
    TEST("test"), ENDLESS("endless");

    val isTest: Boolean get() = this == TEST || this == REVIEW

    companion object {
        fun of(key: String) = entries.first { it.key == key }
    }
}

/**
 * Stage labels (redesign page):
 *  - LEARNED: the lesson is done and BKT is running on its skill;
 *  - PRACTICED: the learner has worked on the skill after the lesson but it is not mastered yet;
 *  - MASTERED: [MasteryRule] passed; FSRS reviews have started;
 *  - RETAINED: mastered, and FSRS shows long, stable memory: a review card with stability ≥ [RETAINED_STABILITY_DAYS]
 *    days after at least [RETAINED_MIN_REVIEWS] successful reviews.
 */
enum class Stage(val label: String) {
    NOT_STARTED("Not started"), LEARNED("Learned"), PRACTICED("Practiced"), MASTERED("Mastered"), RETAINED("Retained");

    companion object {
        const val RETAINED_STABILITY_DAYS = 30.0
        const val RETAINED_MIN_REVIEWS = 2
    }
}

data class SkillState(
    val skillId: String,
    val how: TrackEvidence,
    val why: TrackEvidence,
    val masteredAtMillis: Long? = null,
    val card: FsrsCard? = null,
    val successfulReviews: Int = 0,
    val lapses: Int = 0,
    val sessionsAfterLesson: Int = 0
) {
    val mastered: Boolean get() = masteredAtMillis != null

    fun track(t: Track): TrackEvidence = if (t == Track.HOW) how else why
    fun withTrack(t: Track, e: TrackEvidence): SkillState = if (t == Track.HOW) copy(how = e) else copy(why = e)

    fun stage(lessonDone: Boolean): Stage = when {
        !lessonDone && how.attempts + why.attempts == 0 -> Stage.NOT_STARTED
        mastered && card != null && card.state == FsrsState.REVIEW && (card.stability ?: 0.0) >= Stage.RETAINED_STABILITY_DAYS &&
            successfulReviews >= Stage.RETAINED_MIN_REVIEWS -> Stage.RETAINED
        mastered -> Stage.MASTERED
        sessionsAfterLesson > 0 -> Stage.PRACTICED
        else -> Stage.LEARNED
    }

    fun reviewDue(nowMillis: Long): Boolean = mastered && card != null && card.dueMillis <= nowMillis

    companion object {
        fun fresh(skillId: String, params: BktParams = BktParams()) =
            SkillState(skillId, TrackEvidence(params.probMastery), TrackEvidence(params.probMastery))
    }
}

/** One scored answer. [hintsUsed] counts hints and scaffolds opened before submitting. */
data class ScoredAnswer(
    val skillId: String,
    val track: Track,
    val tier: Int,
    val kind: AnswerKind,
    val correct: Boolean,
    val hintsUsed: Int
) {
    /** OATutor convention: an answer after asking for help is not evidence of knowing the skill. */
    val cleanCorrect: Boolean get() = correct && hintsUsed == 0
}

/**
 * How a session changes a skill (docs/COURSE_PILOT.md, 8.1):
 *  - TEST / REVIEW (a review Test): applied once, when the Test finishes, with all its answers (no hints exist in a
 *    Test). BKT update per answer; then the skill is mastered exactly when [MasteryRule] passes. A pass on a skill
 *    that was not mastered starts its FSRS card (Good); a pass on a mastered skill is a successful recheck (Good);
 *    a fail on a mastered skill demotes it (FSRS Again, a lapse). The Test is the only thing that moves mastery.
 *  - LESSON_CHECK (and the retired SKILL_CHECK): BKT evidence only (a hinted answer counts as wrong). Never grants or
 *    removes mastery.
 *  - ENDLESS, EXPLORE, and the retired PRACTICE: no change at all.
 */
object LearnerModel {

    fun apply(
        state: SkillState,
        kind: SessionKind,
        answers: List<ScoredAnswer>,
        nowMillis: Long,
        params: BktParams,
        scheduler: FsrsScheduler,
        /** For a Test: the Test's own verdict (it also requires How and Why to be asked in this Test). Null = use [MasteryRule] alone. */
        testVerdict: Boolean? = null
    ): SkillState {
        val mine = answers.filter { it.skillId == state.skillId }
        if (mine.isEmpty()) return state
        var s = state
        return when (kind) {
            SessionKind.EXPLORE, SessionKind.ENDLESS, SessionKind.PRACTICE -> state
            SessionKind.LESSON_CHECK, SessionKind.SKILL_CHECK -> {
                for (a in mine) s = bkt(s, a, params)
                s
            }
            SessionKind.TEST, SessionKind.REVIEW -> {
                val wasMastered = s.mastered
                s = testStart(s)
                for (a in mine) s = bkt(s, a, params)
                s = s.copy(sessionsAfterLesson = s.sessionsAfterLesson + 1)
                val passed = testVerdict ?: MasteryRule.isMastered(s.how, s.why)
                when {
                    passed && !wasMastered -> {
                        val card = s.card ?: FsrsCard(dueMillis = nowMillis)
                        s.copy(masteredAtMillis = nowMillis, card = scheduler.review(card, FsrsRating.GOOD, nowMillis))
                    }
                    passed -> {
                        val card = s.card ?: FsrsCard(dueMillis = nowMillis)
                        s.copy(card = scheduler.review(card, FsrsRating.GOOD, nowMillis), successfulReviews = s.successfulReviews + 1)
                    }
                    wasMastered -> demote(s, nowMillis, scheduler)
                    else -> s
                }
            }
        }
    }

    /** The evidence a Test starts from: the stored evidence with each track capped at [TestConfig.START_CAP]. */
    fun testStart(s: SkillState): SkillState = s.copy(
        how = s.how.copy(pLearned = minOf(s.how.pLearned, TestConfig.START_CAP)),
        why = s.why.copy(pLearned = minOf(s.why.pLearned, TestConfig.START_CAP))
    )

    /** One BKT observation on the answer's track (shared with [MasteryTest] so the live verdict equals what is saved). */
    fun bkt(s: SkillState, a: ScoredAnswer, params: BktParams): SkillState {
        val e = s.track(a.track)
        val updated = e.copy(
            pLearned = Bkt.update(e.pLearned, a.cleanCorrect, a.kind, params),
            attempts = e.attempts + 1,
            correct = e.correct + if (a.cleanCorrect) 1 else 0,
            correctTiers = if (a.cleanCorrect) e.correctTiers + a.tier else e.correctTiers
        )
        return s.withTrack(a.track, updated)
    }

    private fun demote(s: SkillState, nowMillis: Long, scheduler: FsrsScheduler): SkillState {
        val card = s.card?.let { scheduler.review(it, FsrsRating.AGAIN, nowMillis) }
        return s.copy(masteredAtMillis = null, card = card, lapses = s.lapses + 1)
    }
}
