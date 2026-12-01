package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.MasteryRepository
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.PlacementPart
import com.example.domain.mastery.PlacementSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlacementTestTest {

    private val catalog: MasteryCurriculum by lazy { RpMasteryCatalogSupport.load() }

    private fun wrongAnswer(correct: String) = if (correct == "999999") "1" else "999999"

    /** Runs a session; [answerCorrectly] gets the unit, the part, and the 1-based index within that part. */
    private fun run(seed: Long, answerCorrectly: (unit: Int, part: PlacementPart, indexInPart: Int) -> Boolean): PlacementSession {
        val s = PlacementSession(catalog, seed)
        var guard = 0
        val counts = mutableMapOf<Pair<Int, PlacementPart>, Int>()
        while (!s.finished && guard++ < 200) {
            val item = s.currentItem()!!
            val key = item.unit.unit to item.part
            val n = (counts[key] ?: 0) + 1
            counts[key] = n
            val ok = answerCorrectly(item.unit.unit, item.part, n)
            s.answer(if (ok) item.problem.correctAnswer else wrongAnswer(item.problem.correctAnswer))
        }
        return s
    }

    @Test
    fun everyUnitAsksProcedureAndUnderstandingInterleavedWithNoHints() {
        val s = PlacementSession(catalog, 7L)
        assertEquals((1..8).toList(), s.units.map { it.unit })
        assertEquals(29, s.units.sumOf { it.standards.size })
        s.units.forEach { u ->
            assertEquals(2, u.understandingItems)
            assertTrue(u.procedureItems in setOf(2, 4))
            assertEquals(listOf(PlacementPart.PROCEDURE, PlacementPart.UNDERSTANDING, PlacementPart.PROCEDURE, PlacementPart.UNDERSTANDING), u.basePlan.take(4))
        }
        var lastUnit = 0
        val seenParts = mutableMapOf<Int, MutableList<PlacementPart>>()
        while (!s.finished) {
            val item = s.currentItem()!!
            assertTrue(item.unit.unit >= lastUnit)
            lastUnit = item.unit.unit
            assertEquals("", item.problem.hint)
            assertTrue(item.standardCode in item.unit.standards.map { it.code })
            assertEquals(item.part == PlacementPart.UNDERSTANDING, item.problem.masteryMeta!!.conceptual)
            seenParts.getOrPut(item.unit.unit) { mutableListOf() } += item.part
            s.answer(item.problem.correctAnswer)
        }
        seenParts.values.forEach { parts ->
            assertTrue(PlacementPart.PROCEDURE in parts)
            assertEquals(2, parts.count { it == PlacementPart.UNDERSTANDING })
        }
    }

    @Test
    fun understandingItemsInAUnitAreDifferentQuestions() {
        for (seed in 1L..10L) {
            val s = PlacementSession(catalog, seed)
            val prompts = mutableMapOf<Int, MutableList<String>>()
            while (!s.finished) {
                val item = s.currentItem()!!
                if (item.part == PlacementPart.UNDERSTANDING) prompts.getOrPut(item.unit.unit) { mutableListOf() } += item.problem.prompt
                s.answer(item.problem.correctAnswer)
            }
            prompts.forEach { (unit, list) -> assertEquals("seed $seed unit $unit: $list", list.size, list.toSet().size) }
        }
    }

    @Test
    fun strongLearnerPassesEveryUnitWithinTheQuestionBudget() {
        for (seed in 1L..20L) {
            val s = run(seed) { _, _, _ -> true }
            assertEquals(s.units.sumOf { it.baseItems }, s.questionsAnswered)
            assertTrue(s.questionsAnswered <= PlacementSession.MAX_QUESTIONS)
            assertEquals(8, s.unitResults().count { it.passed == true })
            assertTrue(s.unitResults().all { it.procedurePassed == true && it.understandingPassed == true })
            assertEquals(catalog.standardsForGrade(6).map { it.code }.toSet(), s.creditedStandardCodes().toSet())
        }
    }

    @Test
    fun computingWithoutUnderstandingEarnsNoCreditAndSaysWhy() {
        val s = run(4L) { _, part, _ -> part == PlacementPart.PROCEDURE }
        // A failed understanding part alone does not end the test: every unit is decided.
        assertEquals(8, s.unitResults().count { it.passed != null })
        assertTrue(s.unitResults().all { it.passed == false && it.procedurePassed == true && it.understandingPassed == false })
        assertTrue(s.unitResults().all { it.feedback == "You can compute, but review why it works" })
        assertTrue(s.creditedStandardCodes().isEmpty())
    }

    @Test
    fun understandingWithoutProcedureEarnsNoCreditAndStopsAtTheFrontier() {
        val s = run(6L) { _, part, _ -> part == PlacementPart.UNDERSTANDING }
        val decided = s.unitResults().filter { it.passed != null }
        assertEquals(2, decided.size)
        assertTrue(decided.all { it.feedback == "You understand the idea; practice the steps" })
        assertTrue(s.creditedStandardCodes().isEmpty())
    }

    @Test
    fun newLearnerStopsAfterTwoFailedUnitsAndGetsNoCredit() {
        val s = run(3L) { _, _, _ -> false }
        assertEquals(s.units[0].baseItems + s.units[1].baseItems, s.questionsAnswered)
        assertEquals(listOf(false, false), s.unitResults().filter { it.passed != null }.map { it.passed })
        assertTrue(s.unitResults().drop(2).all { it.passed == null && it.feedback == "Not reached" })
        assertTrue(s.creditedStandardCodes().isEmpty())
    }

    @Test
    fun adaptiveStopCreditsOnlyTheUnitsShown() {
        val s = run(5L) { unit, _, _ -> unit <= 3 }
        val passed = s.unitResults().filter { it.passed == true }.map { it.unit }
        assertEquals(listOf(1, 2, 3), passed)
        assertEquals(listOf(4, 5), s.unitResults().filter { it.passed == false }.map { it.unit })
        val expected = catalog.standardsForGrade(6).filter { it.unit <= 3 }.map { it.code }.toSet()
        assertEquals(expected, s.creditedStandardCodes().toSet())
    }

    @Test
    fun halfRightOnOnePartTriggersOneTieBreakerForThatPart() {
        // Unit 1: miss the first procedure question, get the second; understanding all right.
        val pass = run(11L) { unit, part, n -> if (unit == 1) !(part == PlacementPart.PROCEDURE && n == 1) else false }
        val unit1 = pass.unitResults().first { it.unit == 1 }
        assertEquals(3, unit1.procedureAsked)
        assertEquals(2, unit1.understandingAsked)
        assertEquals(true, unit1.passed)

        val fail = run(11L) { unit, part, n -> if (unit == 1) !(part == PlacementPart.PROCEDURE && n != 2) else false }
        val unit1Fail = fail.unitResults().first { it.unit == 1 }
        assertEquals(3, unit1Fail.procedureAsked)
        assertEquals(false, unit1Fail.passed)
        assertEquals("You understand the idea; practice the steps", unit1Fail.feedback)

        // Same for the understanding part.
        val u = run(12L) { unit, part, n -> if (unit == 1) !(part == PlacementPart.UNDERSTANDING && n == 1) else false }
        val unit1U = u.unitResults().first { it.unit == 1 }
        assertEquals(3, unit1U.understandingAsked)
        assertEquals(2, unit1U.procedureAsked)
        assertEquals(true, unit1U.passed)
    }

    @Test
    fun finishingEarlyKeepsDecidedUnitsAndMarksTheRestNotReached() {
        val s = PlacementSession(catalog, 9L)
        val unit1Size = s.units[0].baseItems
        repeat(unit1Size + 1) { s.answer(s.currentItem()!!.problem.correctAnswer) } // unit 1 passes, unit 2 starts
        s.finishNow()
        assertTrue(s.finished)
        assertNull(s.currentItem())
        assertEquals(true, s.unitResults().first { it.unit == 1 }.passed)
        assertTrue(s.unitResults().filter { it.unit >= 2 }.all { it.passed == null })
        assertEquals(catalog.standardsForGrade(6).filter { it.unit == 1 }.map { it.code }.toSet(), s.creditedStandardCodes().toSet())
    }

    @Test
    fun creditSetsPracticedOnlyAndNeverDowngradesOrSkipsTheMasteryCheck() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = MasteryRepository(db.masteryDao(), FakeEpochClock(1_700_000_000_000L, 20_000L), catalog)
            repo.ensureSeeded()
            // Pretend 6.G.A.1 was already mastered through normal practice.
            val mastered = repo.progressFor("6.G.A.1").copy(stage = MasteryStage.MASTERED, practiceLadderIndex = 3)
            db.masteryDao().upsertStandardProgress(com.example.data.local.MasteryStandardProgressEntity.fromDomain(mastered))

            val changed = repo.applyPlacementCredit(listOf("6.G.A.1", "6.G.A.4", "6.G.A.3", "6.G.A.2", "not-a-code"))
            assertEquals(listOf("6.G.A.4", "6.G.A.3", "6.G.A.2"), changed)
            val snap = repo.snapshot()
            assertEquals(MasteryStage.MASTERED, snap.getValue("6.G.A.1").stage)
            listOf("6.G.A.4", "6.G.A.3", "6.G.A.2").forEach { code ->
                val p = snap.getValue(code)
                assertEquals(MasteryStage.PRACTICED, p.stage)
                assertEquals(3, p.practiceLadderIndex)
                assertNull(p.masteredAtMillis)
                assertNull(p.nextReviewEpochDay)
                assertTrue(MasterySequence.isReady(code, snap))
            }
            assertFalse(snap.values.any { it.stage == MasteryStage.RETAINED })
            // Idempotent.
            assertTrue(repo.applyPlacementCredit(listOf("6.G.A.4")).isEmpty())
        } finally {
            db.close()
        }
    }
}
