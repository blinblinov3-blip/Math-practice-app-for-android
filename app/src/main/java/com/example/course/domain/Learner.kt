package com.example.course.domain

import com.example.course.domain.fsrs.FsrsCard
import com.example.course.domain.fsrs.FsrsRating
import com.example.course.domain.fsrs.FsrsScheduler
import com.example.course.domain.fsrs.FsrsState

enum class SessionKind(val key: String) {
    LESSON_CHECK("lesson_check"), SKILL_CHECK("skill_check"), REVIEW("review"), PRACTICE("practice"), EXPLORE("explore");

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
 * How a finished session changes a skill (docs/COURSE_PILOT.md):
 *  - LESSON_CHECK / SKILL_CHECK: BKT update per answer (correct only if no hint was used); mastery is granted when
 *    [MasteryRule] passes, and the FSRS card is (re)started with a Good review. A wrong answer on a mastered skill
 *    demotes it.
 *  - REVIEW: BKT update per answer; the FSRS rating is Again if any answer was wrong, Hard if all were right but a
 *    hint was used, otherwise Good. A wrong answer demotes the skill (it must be re-mastered through skill checks).
 *  - PRACTICE: never promotes. On a mastered skill, a wrong answer demotes it (BKT wrong update, FSRS Again).
 *    On a skill that is not mastered, practice changes nothing.
 *  - EXPLORE: guided lesson questions; never scored.
 */
object LearnerModel {

    fun apply(
        state: SkillState,
        kind: SessionKind,
        answers: List<ScoredAnswer>,
        nowMillis: Long,
        params: BktParams,
        scheduler: FsrsScheduler
    ): SkillState {
        val mine = answers.filter { it.skillId == state.skillId }
        if (mine.isEmpty() || kind == SessionKind.EXPLORE) return state
        var s = state
        val anyWrong = mine.any { !it.correct }
        when (kind) {
            SessionKind.PRACTICE -> {
                if (!s.mastered || !anyWrong) return s
                for (a in mine.filter { !it.correct }) s = bkt(s, a, params)
                return demote(s, nowMillis, scheduler).copy(sessionsAfterLesson = s.sessionsAfterLesson + 1)
            }
            SessionKind.REVIEW -> {
                for (a in mine) s = bkt(s, a, params)
                val rating = when {
                    anyWrong -> FsrsRating.AGAIN
                    mine.any { it.hintsUsed > 0 } -> FsrsRating.HARD
                    else -> FsrsRating.GOOD
                }
                val card = s.card ?: FsrsCard(dueMillis = nowMillis)
                s = s.copy(card = scheduler.review(card, rating, nowMillis), sessionsAfterLesson = s.sessionsAfterLesson + 1)
                return if (rating == FsrsRating.AGAIN) s.copy(masteredAtMillis = null, lapses = s.lapses + 1)
                else s.copy(successfulReviews = s.successfulReviews + 1)
            }
            SessionKind.LESSON_CHECK, SessionKind.SKILL_CHECK -> {
                val wasMastered = s.mastered
                for (a in mine) s = bkt(s, a, params)
                if (kind == SessionKind.SKILL_CHECK) s = s.copy(sessionsAfterLesson = s.sessionsAfterLesson + 1)
                if (wasMastered) {
                    return if (anyWrong) demote(s, nowMillis, scheduler) else s
                }
                if (MasteryRule.isMastered(s.how, s.why)) {
                    val card = s.card ?: FsrsCard(dueMillis = nowMillis)
                    s = s.copy(masteredAtMillis = nowMillis, card = scheduler.review(card, FsrsRating.GOOD, nowMillis))
                }
                return s
            }
            SessionKind.EXPLORE -> return s
        }
    }

    private fun bkt(s: SkillState, a: ScoredAnswer, params: BktParams): SkillState {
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
