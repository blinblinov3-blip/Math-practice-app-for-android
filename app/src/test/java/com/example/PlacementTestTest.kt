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

    /** Runs a session, answering correctly when [answerCorrectly] says so for the item's unit. */
    private fun run(seed: Long, answerCorrectly: (unit: Int, number: Int) -> Boolean): PlacementSession {
        val s = PlacementSession(catalog, seed)
        var guard = 0
        while (!s.finished && guard++ < 100) {
            val item = s.currentItem()!!
            val ok = answerCorrectly(item.unit.unit, item.number)
            s.answer(if (ok) item.problem.correctAnswer else wrongAnswer(item.problem.correctAnswer))
        }
        return s
    }

    @Test
    fun walksTheEightUnitsInTeachingOrderWithNoHints() {
        val s = PlacementSession(catalog, 7L)
        assertEquals((1..8).toList(), s.units.map { it.unit })
        assertEquals(29, s.units.sumOf { it.standards.size })
        var lastUnit = 0
        while (!s.finished) {
            val item = s.currentItem()!!
            assertTrue(item.unit.unit >= lastUnit)
            lastUnit = item.unit.unit
            assertEquals("", item.problem.hint)
            assertTrue(item.standardCode in item.unit.standards.map { it.code })
            s.answer(item.problem.correctAnswer)
        }
    }

    @Test
    fun strongLearnerPassesEveryUnitWithinTheQuestionBudget() {
        for (seed in 1L..20L) {
            val s = run(seed) { _, _ -> true }
            assertTrue("seed $seed asked ${s.questionsAnswered}", s.questionsAnswered in 15..PlacementSession.MAX_QUESTIONS)
            assertEquals(8, s.unitResults().count { it.passed == true })
            assertEquals(catalog.standardsForGrade(6).map { it.code }.toSet(), s.creditedStandardCodes().toSet())
        }
    }

    @Test
    fun newLearnerStopsAfterTwoFailedUnitsAndGetsNoCredit() {
        val s = run(3L) { _, _ -> false }
        assertEquals(4, s.questionsAnswered)
        assertEquals(listOf(false, false), s.unitResults().filter { it.passed != null }.map { it.passed })
        assertTrue(s.unitResults().drop(2).all { it.passed == null })
        assertTrue(s.creditedStandardCodes().isEmpty())
    }

    @Test
    fun adaptiveStopCreditsOnlyTheUnitsShown() {
        val s = run(5L) { unit, _ -> unit <= 3 }
        val passed = s.unitResults().filter { it.passed == true }.map { it.unit }
        assertEquals(listOf(1, 2, 3), passed)
        assertEquals(listOf(4, 5), s.unitResults().filter { it.passed == false }.map { it.unit })
        val expected = catalog.standardsForGrade(6).filter { it.unit <= 3 }.map { it.code }.toSet()
        assertEquals(expected, s.creditedStandardCodes().toSet())
    }

    @Test
    fun halfRightTriggersOneTieBreaker() {
        // Unit 1 has 2 base questions: miss the first, get the second; the tie-breaker decides.
        val pass = run(11L) { unit, number -> if (unit == 1) number != 1 else false }
        val unit1 = pass.unitResults().first { it.unit == 1 }
        assertEquals(3, unit1.asked)
        assertEquals(true, unit1.passed)

        val fail = run(11L) { unit, number -> if (unit == 1) number == 2 else false }
        val unit1Fail = fail.unitResults().first { it.unit == 1 }
        assertEquals(3, unit1Fail.asked)
        assertEquals(false, unit1Fail.passed)
    }

    @Test
    fun finishingEarlyKeepsDecidedUnitsAndMarksTheRestNotReached() {
        val s = PlacementSession(catalog, 9L)
        repeat(3) { s.answer(s.currentItem()!!.problem.correctAnswer) } // unit 1 passes (2), unit 2 starts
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
