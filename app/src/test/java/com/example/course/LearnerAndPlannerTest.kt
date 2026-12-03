package com.example.course

import com.example.course.domain.AnswerKind
import com.example.course.domain.Bkt
import com.example.course.domain.LearnerModel
import com.example.course.domain.Planner
import com.example.course.domain.ScoredAnswer
import com.example.course.domain.SessionKind
import com.example.course.domain.SkillState
import com.example.course.domain.Stage
import com.example.course.domain.Track
import com.example.course.domain.fsrs.FsrsRating
import com.example.course.domain.fsrs.FsrsScheduler
import com.example.course.domain.fsrs.FsrsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearnerAndPlannerTest {
    private val pack = CourseTestSupport.pack
    private val sched = FsrsScheduler.course()
    private val skill = "g6.1.1.tile-compare"
    private val day = FsrsScheduler.DAY
    private val t0 = 1_800_000_000_000L

    private fun a(track: Track, tier: Int, correct: Boolean = true, hints: Int = 0) =
        ScoredAnswer(skill, track, tier, if (track == Track.HOW) AnswerKind.TYPED else AnswerKind.CHOICE, correct, hints)

    private fun masteredState(): SkillState {
        var s = SkillState.fresh(skill)
        val p = pack.bktFor(skill)
        s = LearnerModel.apply(s, SessionKind.LESSON_CHECK, listOf(a(Track.HOW, 1), a(Track.HOW, 2), a(Track.WHY, 1)), t0, p, sched)
        repeat(3) { s = LearnerModel.apply(s, SessionKind.SKILL_CHECK, listOf(a(Track.HOW, 2), a(Track.HOW, 3), a(Track.WHY, 1), a(Track.WHY, 2)), t0 + 60_000, p, sched) }
        return s
    }

    @Test
    fun lessonCheckAloneNeverMastersAndGivesLearned() {
        var s = SkillState.fresh(skill)
        assertEquals(Stage.NOT_STARTED, s.stage(lessonDone = false))
        s = LearnerModel.apply(s, SessionKind.LESSON_CHECK, listOf(a(Track.HOW, 1), a(Track.HOW, 2), a(Track.WHY, 1)), t0, pack.bktFor(skill), sched)
        assertFalse(s.mastered)
        assertEquals(Stage.LEARNED, s.stage(lessonDone = true))
    }

    @Test
    fun skillChecksMasterAndStartFsrs() {
        val s = masteredState()
        assertTrue(s.mastered)
        assertTrue(s.how.pLearned >= Bkt.MASTERY_THRESHOLD && s.why.pLearned >= Bkt.MASTERY_THRESHOLD)
        assertNotNull(s.card)
        assertEquals(FsrsState.REVIEW, s.card!!.state)
        assertEquals(Stage.MASTERED, s.stage(true))
        assertFalse(s.reviewDue(t0 + 60_000))
        assertTrue(s.reviewDue(s.card!!.dueMillis))
    }

    @Test
    fun hintedCorrectAnswersDoNotCountTowardMastery() {
        var s = SkillState.fresh(skill)
        repeat(6) { s = LearnerModel.apply(s, SessionKind.SKILL_CHECK, listOf(a(Track.HOW, 1, hints = 1), a(Track.HOW, 2, hints = 2), a(Track.WHY, 1, hints = 1), a(Track.WHY, 2, hints = 1)), t0, pack.bktFor(skill), sched) }
        assertFalse(s.mastered)
        assertEquals(0, s.why.correct)
        assertTrue(s.how.correctTiers.isEmpty())
        assertEquals(Stage.PRACTICED, s.stage(true))
    }

    @Test
    fun practiceNeverPromotesButDemotesAMasteredSkill() {
        var s = SkillState.fresh(skill)
        repeat(10) { s = LearnerModel.apply(s, SessionKind.PRACTICE, listOf(a(Track.HOW, 1), a(Track.WHY, 2)), t0, pack.bktFor(skill), sched) }
        assertEquals(SkillState.fresh(skill), s)
        val m = masteredState()
        val after = LearnerModel.apply(m, SessionKind.PRACTICE, listOf(a(Track.HOW, 2, correct = true)), t0 + day, pack.bktFor(skill), sched)
        assertEquals(m, after)
        val demoted = LearnerModel.apply(m, SessionKind.PRACTICE, listOf(a(Track.HOW, 2, correct = false)), t0 + day, pack.bktFor(skill), sched)
        assertFalse(demoted.mastered)
        assertEquals(m.lapses + 1, demoted.lapses)
        assertTrue(demoted.how.pLearned < m.how.pLearned)
        assertEquals(Stage.PRACTICED, demoted.stage(true))
    }

    @Test
    fun reviewRatingsAgainHardGood() {
        val m = masteredState()
        val due = m.card!!.dueMillis
        val good = LearnerModel.apply(m, SessionKind.REVIEW, listOf(a(Track.HOW, 2), a(Track.WHY, 1)), due, pack.bktFor(skill), sched)
        val hard = LearnerModel.apply(m, SessionKind.REVIEW, listOf(a(Track.HOW, 2, hints = 1), a(Track.WHY, 1)), due, pack.bktFor(skill), sched)
        val again = LearnerModel.apply(m, SessionKind.REVIEW, listOf(a(Track.HOW, 2, correct = false), a(Track.WHY, 1)), due, pack.bktFor(skill), sched)
        assertEquals(sched.review(m.card!!, FsrsRating.GOOD, due), good.card)
        assertEquals(sched.review(m.card!!, FsrsRating.HARD, due), hard.card)
        assertEquals(sched.review(m.card!!, FsrsRating.AGAIN, due), again.card)
        assertTrue(good.card!!.dueMillis > hard.card!!.dueMillis)
        assertTrue(good.mastered && hard.mastered)
        assertFalse(again.mastered)
        assertEquals(1, good.successfulReviews)
    }

    @Test
    fun retainedNeedsLongStabilityAfterSuccessfulReviews() {
        var s = masteredState()
        var now = s.card!!.dueMillis
        var reviews = 0
        while (s.stage(true) != Stage.RETAINED && reviews < 20) {
            s = LearnerModel.apply(s, SessionKind.REVIEW, listOf(a(Track.HOW, 2), a(Track.WHY, 1)), now, pack.bktFor(skill), sched)
            now = s.card!!.dueMillis
            reviews++
        }
        assertEquals(Stage.RETAINED, s.stage(true))
        assertTrue(s.card!!.stability!! >= Stage.RETAINED_STABILITY_DAYS)
        assertTrue(reviews >= Stage.RETAINED_MIN_REVIEWS)
    }

    @Test
    fun lessonCheckHasThreeHowOnTwoTiersAndTwoWhyCoveringBothSkills() {
        val lesson = pack.lessons.getValue("6.1.1")
        val plan = Planner.lessonCheck(pack, lesson, emptyMap())
        assertEquals(5, plan.size)
        val steps = plan.map { p -> pack.problems.getValue(p.problemId).steps.first { it.id == p.stepId } }
        assertEquals(3, steps.count { it.track == Track.HOW })
        assertEquals(2, steps.count { it.track == Track.WHY })
        assertTrue(steps.filter { it.track == Track.HOW }.map { it.tier }.toSet().size >= 2)
        assertEquals(lesson.skills.toSet(), steps.map { it.skillId }.toSet())
        assertEquals(plan.map { it.problemId }.toSet().size, plan.size)
        // How first, then Why; no conflicting pair
        assertEquals(steps.sortedBy { if (it.track == Track.HOW) 0 else 1 }, steps)
        Planner.conflicts.forEach { c -> assertFalse(plan.map { it.problemId }.containsAll(c)) }
    }

    @Test
    fun repeatsRotateItemsAndVariants() {
        val lesson = pack.lessons.getValue("6.1.1")
        val seen = mutableMapOf<String, Int>()
        val first = Planner.lessonCheck(pack, lesson, seen)
        first.forEach { seen[it.stepId] = (seen[it.stepId] ?: 0) + 1 }
        val second = Planner.lessonCheck(pack, lesson, seen)
        assertTrue("second check should mostly use new questions", second.count { s -> first.any { it.stepId == s.stepId } } <= 1)
        val skillPlan = Planner.skillCheck(pack, SkillState.fresh(skill), seen)
        assertEquals(4, skillPlan.size)
        val tiers = skillPlan.map { p -> pack.problems.getValue(p.problemId).steps.first { it.id == p.stepId } }.filter { it.track == Track.HOW }.map { it.tier }
        assertEquals(2, tiers.toSet().size)
        val review = Planner.review(pack, skill, seen)
        assertEquals(2, review.size)
        val v = Planner.explore(pack, "im611e3", mapOf("im611e3a" to 1))
        assertEquals(0, v.variant)
        assertNull(pack.problems["nope"])
    }

    @Test
    fun practicePlanCoversBothSkillsWithoutDuplicates() {
        val plan = Planner.practice(pack, pack.lessons.getValue("6.1.1").skills, emptyMap())
        assertEquals(5, plan.size)
        assertEquals(plan.size, plan.map { it.problemId }.toSet().size)
        assertEquals(2, plan.map { p -> pack.problems.getValue(p.problemId).steps.first().skillId }.toSet().size)
    }
}
