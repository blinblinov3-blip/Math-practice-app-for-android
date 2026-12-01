package com.example

import com.example.domain.mastery.ConceptualGenerators
import com.example.domain.mastery.LessonPlanner
import com.example.domain.mastery.LessonPlanner.PickReason
import com.example.domain.mastery.LessonPlanner.RuleResults
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.mastery.SubSkillProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Next-pick priority and "Not now" for the Lessons tab. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LessonPlannerTest {

    private val catalog = RpMasteryCatalogSupport.load()
    private val grade6 = catalog.standardsForGrade(6)
    private val ordered = grade6.sortedBy { it.teachingOrder }
    private val today = 20_000L

    private fun practiced(vararg codes: String) = codes.associateWith {
        StandardMasteryProgress(it).copy(stage = MasteryStage.PRACTICED, practiceLadderIndex = 3, practicedAtMillis = 1L)
    }

    @Test
    fun aNewLearnerStartsWithTheFirstSkillInTeachingOrder() {
        val plan = LessonPlanner.plan(grade6, emptyMap(), today)
        val first = ordered.first()
        assertEquals(first.subSkills.minBy { it.sortOrder }.id, plan.upNext!!.skill.id)
        assertEquals(PickReason.NEW, plan.upNext!!.reason)
        assertEquals(LessonPlanner.QUEUE_SIZE, plan.queue.size)
        assertEquals(0, plan.upNext!!.stepsDone)
        assertTrue(plan.upNext!!.minutes in 5..15)
        assertEquals(first.unit, plan.currentUnit)
    }

    @Test
    fun newPicksRespectPrerequisitesAndTeachingOrder() {
        val plan = LessonPlanner.plan(grade6, emptyMap(), today)
        plan.ordered.forEach { p ->
            assertTrue("${p.skill.id} is locked", MasterySequence.isSubSkillUnlocked(p.skill, emptyMap()))
            assertTrue("${p.standard.code} prerequisites not ready", MasterySequence.isIntroducible(p.standard, emptyMap()))
        }
        val orders = plan.ordered.map { it.standard.teachingOrder }
        assertEquals(orders.sorted(), orders)
    }

    @Test
    fun aSkillNeededForTodaysSetComesFirst() {
        val baseline = LessonPlanner.plan(grade6, emptyMap(), today)
        val later = baseline.ordered.last()
        val plan = LessonPlanner.plan(grade6, emptyMap(), today, todayNeeds = listOf(later.skill.id))
        assertEquals(later.skill.id, plan.upNext!!.skill.id)
        assertEquals(PickReason.TODAY, plan.upNext!!.reason)
        // A standard code (no sub-skill) also resolves to a lesson.
        val byCode = LessonPlanner.plan(grade6, emptyMap(), today, todayNeeds = listOf(later.standard.code))
        assertEquals(PickReason.TODAY, byCode.upNext!!.reason)
        assertEquals(later.standard.code, byCode.upNext!!.standard.code)
    }

    @Test
    fun repeatedlyMissedRulesBeatNewSkillsButNotToday() {
        val first = ordered.first()
        val progress = practiced(first.code)
        val anchor = ConceptualGenerators.anchorFor(first)!!
        val misses = mapOf(first.code to RuleResults(answered = 3, correct = 0))
        val plan = LessonPlanner.plan(grade6, progress, today, ruleResults = misses)
        assertEquals(PickReason.RULES, plan.upNext!!.reason)
        assertEquals(anchor.id, plan.upNext!!.skill.id)
        assertTrue(plan.upNext!!.why.contains("3"))

        val todaySkill = plan.ordered.first { it.reason == PickReason.NEW }
        val withToday = LessonPlanner.plan(grade6, progress, today, todayNeeds = listOf(todaySkill.skill.id), ruleResults = misses)
        assertEquals(listOf(PickReason.TODAY, PickReason.RULES), withToday.ordered.take(2).map { it.reason })
    }

    @Test
    fun oneMissOrMissesOnAnUntaughtStandardAreNotRepeatedMisses() {
        val first = ordered.first()
        val progress = practiced(first.code)
        assertFalse(RuleResults(answered = 4, correct = 3).repeatedlyMissed)
        assertFalse(RuleResults(answered = 1, correct = 0).repeatedlyMissed)
        assertTrue(RuleResults(answered = 4, correct = 2).repeatedlyMissed)
        val single = LessonPlanner.plan(grade6, progress, today, ruleResults = mapOf(first.code to RuleResults(1, 0)))
        assertNotEquals(PickReason.RULES, single.upNext!!.reason)
        // Placement misses on a standard never started do not jump the teaching order.
        val untaught = ordered.last()
        val plan = LessonPlanner.plan(grade6, emptyMap(), today, ruleResults = mapOf(untaught.code to RuleResults(5, 0)))
        assertTrue(plan.ordered.none { it.reason == PickReason.RULES })
    }

    @Test
    fun notNowMovesTheSuggestionToTheBackWithoutLosingIt() {
        val base = LessonPlanner.plan(grade6, emptyMap(), today)
        val skipped = base.upNext!!.skill.id
        val after = LessonPlanner.plan(grade6, emptyMap(), today, notNow = listOf(skipped))
        assertEquals(base.queue.first().skill.id, after.upNext!!.skill.id)
        assertEquals(skipped, after.ordered.last().skill.id)
        assertEquals(base.ordered.map { it.id }.toSet(), after.ordered.map { it.id }.toSet())
        // Skipping twice keeps the skip order; skipping everything brings the first skip back to the front.
        val second = after.upNext!!.skill.id
        val twice = LessonPlanner.plan(grade6, emptyMap(), today, notNow = listOf(skipped, second))
        assertEquals(listOf(skipped, second), twice.ordered.takeLast(2).map { it.id })
        val all = LessonPlanner.plan(grade6, emptyMap(), today, notNow = base.ordered.map { it.id })
        assertEquals(skipped, all.upNext!!.skill.id)
        // A skipped id that is no longer suggested is ignored.
        val stale = LessonPlanner.plan(grade6, emptyMap(), today, notNow = listOf("not-a-skill"))
        assertEquals(base.ordered.map { it.id }, stale.ordered.map { it.id })
    }

    @Test
    fun notNowCannotHideATodayNeedForever() {
        val base = LessonPlanner.plan(grade6, emptyMap(), today)
        val need = base.ordered.last().skill.id
        val plan = LessonPlanner.plan(grade6, emptyMap(), today, todayNeeds = listOf(need), notNow = listOf(need))
        assertEquals(need, plan.ordered.last().skill.id)
        assertTrue(plan.ordered.any { it.id == need && it.reason == PickReason.TODAY })
    }

    @Test
    fun finishedSkillsLeaveTheLineAndProgressStepsAreCounted() {
        val first = ordered.first()
        val skill = first.subSkills.minBy { it.sortOrder }
        val opened = mapOf(first.code to StandardMasteryProgress(first.code).copy(
            stage = MasteryStage.LEARNED,
            subSkillProgress = mapOf(skill.id to SubSkillProgress(skill.id, first.code, lessonOpenedAtMillis = 1L))
        ))
        assertEquals(1, LessonPlanner.plan(grade6, opened, today).ordered.first { it.id == skill.id }.stepsDone)
        val tried = mapOf(first.code to opened.getValue(first.code).copy(
            subSkillProgress = mapOf(skill.id to SubSkillProgress(skill.id, first.code, attemptCount = 2, correctCount = 1, lessonOpenedAtMillis = 1L))
        ))
        assertEquals(2, LessonPlanner.plan(grade6, tried, today).ordered.first { it.id == skill.id }.stepsDone)
        val done = practiced(first.code)
        assertTrue(LessonPlanner.plan(grade6, done, today).ordered.none { it.standard.code == first.code })
    }

    @Test
    fun reviewListsDueReviewsRuleMissesAndRepeatedSkillMisses() {
        val (a, b, c) = ordered.take(3)
        val skillC = c.subSkills.first()
        val progress = mapOf(
            a.code to StandardMasteryProgress(a.code).copy(stage = MasteryStage.MASTERED, nextReviewEpochDay = today),
            b.code to StandardMasteryProgress(b.code).copy(stage = MasteryStage.PRACTICED),
            c.code to StandardMasteryProgress(c.code).copy(
                stage = MasteryStage.LEARNED,
                subSkillProgress = mapOf(skillC.id to SubSkillProgress(skillC.id, c.code, attemptCount = 3, consecutiveCorrect = 0, lastMissMisconception = "m"))
            )
        )
        val review = LessonPlanner.review(grade6, progress, today, mapOf(b.code to RuleResults(2, 1)))
        assertTrue(review.any { it.standard.code == a.code && it.reason == PickReason.REVIEW })
        assertTrue(review.any { it.standard.code == b.code && it.reason == PickReason.RULES })
        assertTrue(review.any { it.skill.id == skillC.id })
        assertTrue(LessonPlanner.review(grade6, emptyMap(), today).isEmpty())
    }

    @Test
    fun thisUnitShowsWhatLockedSkillsBuildOn() {
        val locked = grade6.flatMap { s -> s.subSkills.map { s to it } }.first { (_, k) -> k.requiresStandards.isNotEmpty() }
        val rows = LessonPlanner.unitSkills(grade6, locked.first.unit, emptyMap())
        assertTrue(rows.all { it.first.unit == locked.first.unit })
        val row = rows.first { it.second.id == locked.second.id }
        assertTrue(row.third.containsAll(locked.second.requiresStandards))
        val ready = practiced(*grade6.map { it.code }.toTypedArray())
        assertTrue(LessonPlanner.unitSkills(grade6, locked.first.unit, ready).all { it.third.isEmpty() })
    }
}
