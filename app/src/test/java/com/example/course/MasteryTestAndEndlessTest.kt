package com.example.course

import com.example.course.domain.AnswerKind
import com.example.course.domain.Bkt
import com.example.course.domain.EndlessChange
import com.example.course.domain.EndlessConfig
import com.example.course.domain.EndlessLadder
import com.example.course.domain.EndlessLevel
import com.example.course.domain.EndlessState
import com.example.course.domain.LearnerModel
import com.example.course.domain.MasteryDisplay
import com.example.course.domain.MasteryLabel
import com.example.course.domain.MasteryTest
import com.example.course.domain.Planner
import com.example.course.domain.ScoredAnswer
import com.example.course.domain.SessionKind
import com.example.course.domain.SkillState
import com.example.course.domain.SkillVerdict
import com.example.course.domain.StepType
import com.example.course.domain.TestAnswer
import com.example.course.domain.TestConfig
import com.example.course.domain.TestRun
import com.example.course.domain.Track
import com.example.course.domain.fsrs.FsrsRating
import com.example.course.domain.fsrs.FsrsScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasteryTestAndEndlessTest {
    private val pack = CourseTestSupport.pack
    private val lesson = pack.lessons.getValue("6.1.1")
    private val skills = lesson.skills
    private val sched = FsrsScheduler.course()
    private val t0 = 1_800_000_000_000L

    private fun fresh() = skills.associateWith { SkillState.fresh(it) }

    /** Evidence after the lesson check answered perfectly (or with one wrong answer at [wrongAt]). */
    private fun afterLessonCheck(wrongAt: Int = -1): Map<String, SkillState> {
        val plan = Planner.lessonCheck(pack, lesson, emptyMap())
        val answers = plan.mapIndexed { i, p ->
            val st = pack.problems.getValue(p.problemId).steps.first { it.id == p.stepId }
            ScoredAnswer(st.skillId, st.track, st.tier, if (st.type == StepType.TEXT_BOX) AnswerKind.TYPED else AnswerKind.CHOICE, i != wrongAt, 0)
        }
        return fresh().mapValues { (sk, s) -> LearnerModel.apply(s, SessionKind.LESSON_CHECK, answers, t0, pack.bktFor(sk), sched) }
    }

    /** Runs a whole Test with a learner who answers by [policy] (question number, track) -> correct. */
    private fun run(kind: SessionKind, start: Map<String, SkillState>, testSkills: List<String> = skills, policy: (Int, Track) -> Boolean): TestRun {
        var r = TestRun(kind, lesson.id, testSkills, start.filterKeys { it in testSkills })
        val seen = mutableMapOf<String, Int>()
        var guard = 0
        while (!MasteryTest.isFinished(pack, r, seen)) {
            val p = MasteryTest.next(pack, r, seen)!!
            val st = pack.problems.getValue(p.problemId).steps.first { it.id == p.stepId }
            assertTrue("no repeated problem in one Test", r.answers.none { it.problemId == p.problemId })
            seen[st.id] = (seen[st.id] ?: 0) + 1
            r = r.record(TestAnswer(st.skillId, st.track, st.tier, if (st.type == StepType.TEXT_BOX) AnswerKind.TYPED else AnswerKind.CHOICE,
                p.problemId, st.id, policy(r.answers.size, st.track)))
            assertTrue(++guard <= 50)
        }
        return r
    }

    private fun describe(r: TestRun) = r.answers.joinToString { "${it.skillId.substringAfterLast('.')}/${it.track}/T${it.tier}/${if (it.correct) "ok" else "x"}" }

    @Test
    fun perfectLearnerMastersWithinTheLimitsAfterTheLesson() {
        val r = run(SessionKind.TEST, afterLessonCheck()) { _, _ -> true }
        println("perfect after lesson: ${r.answers.size} questions: ${describe(r)}")
        assertTrue(r.howAsked >= TestConfig.MIN_HOW && r.whyAsked >= TestConfig.MIN_WHY)
        assertTrue(r.answers.size <= TestConfig.MAX_QUESTIONS)
        assertTrue(MasteryTest.verdicts(pack, r).values.all { it == SkillVerdict.MASTERED })
    }

    @Test
    fun oneLessonCheckSlipThenAPerfectTestStillMasters() {
        for (w in 0 until 5) {
            val r = run(SessionKind.TEST, afterLessonCheck(wrongAt = w)) { _, _ -> true }
            println("check slip $w: ${r.answers.size}: ${MasteryTest.verdicts(pack, r)}")
            assertTrue(MasteryTest.verdicts(pack, r).values.all { it == SkillVerdict.MASTERED })
        }
    }

    @Test
    fun perfectLearnerFromScratchStaysWithinTheMaximum() {
        val r = run(SessionKind.TEST, fresh()) { _, _ -> true }
        println("perfect fresh: ${r.answers.size} questions: ${describe(r)} -> ${MasteryTest.verdicts(pack, r)}")
        assertTrue(r.answers.size <= TestConfig.MAX_QUESTIONS)
        assertTrue(r.howAsked >= TestConfig.MIN_HOW && r.whyAsked >= TestConfig.MIN_WHY)
        assertFalse(MasteryTest.verdicts(pack, r).values.any { it == SkillVerdict.UNDECIDED })
    }

    @Test
    fun wrongAnswersStopEarlyOnceMasteryIsOutOfReachButNotBeforeTheMinimums() {
        val r = run(SessionKind.TEST, afterLessonCheck()) { _, _ -> false }
        println("all wrong: ${r.answers.size} questions: ${describe(r)}")
        assertEquals(TestConfig.MIN_HOW + TestConfig.MIN_WHY, r.answers.size)
        assertTrue(MasteryTest.verdicts(pack, r).values.all { it == SkillVerdict.NOT_MASTERED })
    }

    @Test
    fun oneSlipStillAllowsMasteryOrEndsUndecidedAsNotMastered() {
        for (slip in 0 until 6) {
            val r = run(SessionKind.TEST, afterLessonCheck()) { i, _ -> i != slip }
            println("slip at $slip: ${r.answers.size}: ${describe(r)} -> ${MasteryTest.verdicts(pack, r)}")
            assertTrue(r.answers.size <= TestConfig.MAX_QUESTIONS)
            assertTrue(r.howAsked >= TestConfig.MIN_HOW && r.whyAsked >= TestConfig.MIN_WHY)
        }
    }

    @Test
    fun reviewTestUsesItsOwnMinimumsAndKeepsAMasteredLearnerMastered() {
        val mastered = run(SessionKind.TEST, afterLessonCheck()) { _, _ -> true }
        val ev = MasteryTest.evidence(pack, mastered)
        val r = run(SessionKind.REVIEW, ev) { _, _ -> true }
        println("review: ${r.answers.size}: ${describe(r)}")
        assertTrue(r.howAsked >= TestConfig.REVIEW_MIN_HOW && r.whyAsked >= TestConfig.REVIEW_MIN_WHY)
        assertTrue(r.answers.size <= TestConfig.REVIEW_MAX_QUESTIONS)
        assertTrue(MasteryTest.verdicts(pack, r).values.all { it == SkillVerdict.MASTERED })
    }

    @Test
    fun theTestRaisesAndLowersMasteryAndStartsFsrs() {
        val start = afterLessonCheck()
        val r = run(SessionKind.TEST, start) { _, _ -> true }
        val ok = MasteryTest.verdicts(pack, r)
        val after = skills.associateWith { sk ->
            LearnerModel.apply(start.getValue(sk), SessionKind.TEST, r.answers.map { it.scored() }, t0, pack.bktFor(sk), sched, ok[sk] == SkillVerdict.MASTERED)
        }
        assertTrue(after.values.all { it.mastered && it.card != null && it.card!!.dueMillis > t0 })
        // A failed review Test lowers mastery (FSRS Again, a lapse).
        val due = after.values.maxOf { it.card!!.dueMillis }
        val failed = run(SessionKind.REVIEW, after) { _, _ -> false }
        val v = MasteryTest.verdicts(pack, failed)
        skills.forEach { sk ->
            val s = after.getValue(sk)
            val d = LearnerModel.apply(s, SessionKind.REVIEW, failed.answers.map { it.scored() }, due, pack.bktFor(sk), sched, v[sk] == SkillVerdict.MASTERED)
            assertFalse(d.mastered)
            assertEquals(s.lapses + 1, d.lapses)
            assertEquals(sched.review(s.card!!, FsrsRating.AGAIN, due), d.card)
        }
    }

    @Test
    fun lessonChecksEndlessAndExploreNeverChangeMastery() {
        val sk = skills.first()
        val many = List(20) { ScoredAnswer(sk, if (it % 2 == 0) Track.HOW else Track.WHY, 1 + it % 3, AnswerKind.TYPED, true, 0) }
        var s = SkillState.fresh(sk)
        repeat(5) { s = LearnerModel.apply(s, SessionKind.LESSON_CHECK, many, t0, pack.bktFor(sk), sched) }
        assertFalse("the lesson check never masters", s.mastered)
        assertTrue(s.how.pLearned > Bkt.MASTERY_THRESHOLD)
        assertEquals(s, LearnerModel.apply(s, SessionKind.ENDLESS, many, t0, pack.bktFor(sk), sched))
        assertEquals(s, LearnerModel.apply(s, SessionKind.EXPLORE, many, t0, pack.bktFor(sk), sched))
        val m = s.copy(masteredAtMillis = t0)
        val wrong = many.map { it.copy(correct = false) }
        assertEquals(m, LearnerModel.apply(m, SessionKind.ENDLESS, wrong, t0, pack.bktFor(sk), sched))
        assertTrue(LearnerModel.apply(m, SessionKind.LESSON_CHECK, wrong, t0, pack.bktFor(sk), sched).mastered)
    }

    @Test
    fun testVerdictNeedsHowAndWhyAskedInTheTestItself() {
        val sk = skills.first()
        val strong = SkillState.fresh(sk).let { s ->
            var x = s
            repeat(6) { i -> x = LearnerModel.bkt(x, ScoredAnswer(sk, Track.HOW, 1 + i % 3, AnswerKind.TYPED, true, 0), pack.bktFor(sk)) }
            repeat(4) { x = LearnerModel.bkt(x, ScoredAnswer(sk, Track.WHY, 1, AnswerKind.TYPED, true, 0), pack.bktFor(sk)) }
            x
        }
        val r = TestRun(SessionKind.TEST, lesson.id, listOf(sk), mapOf(sk to strong))
        assertEquals(SkillVerdict.UNDECIDED, MasteryTest.verdicts(pack, r).getValue(sk))
        assertFalse(MasteryTest.isFinished(pack, r))
    }

    @Test
    fun masteryDisplayHasThreeLabelsAndNoNumbers() {
        val sk = skills.first()
        assertEquals(MasteryLabel.NOT_STARTED, MasteryDisplay.label(SkillState.fresh(sk), lessonDone = false))
        val learning = afterLessonCheck().getValue(sk)
        assertEquals(MasteryLabel.LEARNING, MasteryDisplay.label(learning, lessonDone = true))
        assertTrue(MasteryDisplay.progress(learning) in 0f..0.9f)
        val m = learning.copy(masteredAtMillis = t0)
        assertEquals(MasteryLabel.MASTERED, MasteryDisplay.label(m, true))
        assertEquals(1f, MasteryDisplay.progress(m))
        assertEquals(setOf("Not started", "Learning", "Mastered"), MasteryLabel.entries.map { it.label }.toSet())
    }

    // ---- Endless ----

    @Test
    fun endlessPromotesWithCorrectAnswersAndStopsBelowElite() {
        var s = EndlessState()
        assertEquals(EndlessLevel.BEGINNER, s.level)
        var ups = 0
        repeat(200) {
            val o = EndlessLadder.apply(s, s.level.targetTier, correct = true, hintsUsed = 0)
            if (o.change == EndlessChange.LEVEL_UP) ups++
            assertTrue(o.change != EndlessChange.LEVEL_DOWN)
            s = o.state
        }
        assertEquals(EndlessConfig.highestOpen(), s.level)
        assertFalse(EndlessConfig.ELITE_UNLOCKED)
        assertEquals(EndlessLevel.ADVANCED, s.level)
        assertEquals(3, ups)
        assertTrue(s.atTop)
    }

    @Test
    fun endlessDropsATierOnlyAfterThreeMissesInARow() {
        var s = EndlessState(level = EndlessLevel.INTERMEDIATE, points = 30)
        s = EndlessLadder.apply(s, 2, false, 0).state
        s = EndlessLadder.apply(s, 2, false, 0).state
        assertEquals(EndlessLevel.INTERMEDIATE, s.level)
        s = EndlessLadder.apply(s, 2, true, 0).state
        assertEquals(0, s.missStreak)
        repeat(EndlessConfig.DEMOTE_AFTER_MISSES - 1) { s = EndlessLadder.apply(s, 2, false, 0).state }
        assertEquals(EndlessLevel.INTERMEDIATE, s.level)
        val o = EndlessLadder.apply(s, 2, false, 0)
        assertEquals(EndlessChange.LEVEL_DOWN, o.change)
        assertEquals(EndlessLevel.NOVICE, o.state.level)
        assertEquals(EndlessConfig.POINTS_AFTER_DEMOTION, o.state.points)
        assertEquals(0, o.state.missStreak)
        // Beginner never drops below Beginner.
        var b = EndlessState()
        repeat(10) { b = EndlessLadder.apply(b, 1, false, 0).state }
        assertEquals(EndlessLevel.BEGINNER, b.level)
        assertEquals(0, b.points)
    }

    @Test
    fun endlessHintedAnswersEarnLessAndStateDecodesSafely() {
        val s = EndlessState()
        val clean = EndlessLadder.apply(s, 1, true, 0).pointsDelta
        val hinted = EndlessLadder.apply(s, 1, true, 1).pointsDelta
        assertTrue(hinted in 1 until clean)
        val x = EndlessState(EndlessLevel.ADVANCED, 42, 2, 10, 7)
        assertEquals(x, EndlessState.decode(x.encode()))
        assertEquals(EndlessState(), EndlessState.decode(null))
        assertEquals(EndlessState(), EndlessState.decode("garbage"))
        assertEquals("advanced|42|2|10|7", x.encode())
        assertEquals(EndlessLevel.ADVANCED, EndlessState.decode("elite|10|0|1|1").level)
    }

    @Test
    fun endlessServesOnlyCompletedLessonsAndFollowsTheTier() {
        val all = skills
        val seen = mutableMapOf<String, Int>()
        val recent = mutableListOf<String>()
        for (level in listOf(EndlessLevel.BEGINNER, EndlessLevel.ADVANCED)) {
            val tiers = mutableListOf<Int>()
            repeat(9) { n ->
                val p = EndlessLadder.next(pack, level, all, recent, n, seen)!!
                val st = pack.problems.getValue(p.problemId).steps.first { it.id == p.stepId }
                assertTrue(st.skillId in all)
                assertFalse("no repeat within the window", p.problemId in recent.takeLast(EndlessConfig.NO_REPEAT_WINDOW))
                recent += p.problemId
                seen[st.id] = (seen[st.id] ?: 0) + 1
                tiers += st.tier
            }
            if (level == EndlessLevel.BEGINNER) assertTrue(tiers.count { it == 3 } <= 1) else assertTrue(tiers.count { it == 3 } >= 3)
        }
        assertEquals(null, EndlessLadder.next(pack, EndlessLevel.BEGINNER, emptyList(), emptyList(), 0, emptyMap()))
    }
}
