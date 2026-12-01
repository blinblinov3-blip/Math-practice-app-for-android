package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.MasteryRepository
import com.example.data.repository.StatsRepository
import com.example.domain.mastery.ConceptualGenerators
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasterySetTarget
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.mastery.PilotSlotKind
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.stats.UnderstandingSplit
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Conceptual items in mastery checks, the understanding log, and the daily mastery-check cap. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UnderstandingAndChecksTest {

    private val catalog = RpMasteryCatalogSupport.load()
    private lateinit var db: AppDatabase
    private lateinit var clock: FakeEpochClock
    private lateinit var mastery: MasteryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        clock = FakeEpochClock(nowMillis = 1_700_000_000_000L, epochDay = 20_000L)
        mastery = MasteryRepository(db.masteryDao(), clock, catalog, db.statsDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun theAnchorSubSkillsMixedCheckIsAnUnderstandingItem() {
        catalog.standardsForGrade(6).forEach { standard ->
            val anchor = ConceptualGenerators.anchorFor(standard)!!
            assertTrue(anchor.requiresStandards.isEmpty())
            val check = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(3), "c")
            assertTrue("${standard.code} anchor check should be conceptual", check.masteryMeta!!.conceptual)
            assertEquals(anchor.id, check.masteryMeta!!.subSkillId)
            assertEquals("", check.hint)
            // Practice on the same sub-skill stays procedural.
            val practice = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.PRACTICE, Random(3), "p")
            assertFalse(practice.masteryMeta!!.conceptual)
        }
    }

    @Test
    fun masteredRequiresPassingTheUnderstandingCheck() = runBlocking {
        val standard = catalog.standardsForGrade(6).first { s -> s.subSkills.all { it.requiresStandards.isEmpty() } && s.subSkills.size >= 2 }
        mastery.applyPlacementCredit(listOf(standard.code))
        val anchor = ConceptualGenerators.anchorFor(standard)!!
        // Pass every procedural sub-skill check, then miss the understanding check.
        standard.subSkills.filter { it.id != anchor.id }.forEach { skill ->
            val p = RpMasteryGenerators.generate(standard, skill, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(1), "m")
            assertFalse(p.masteryMeta!!.conceptual)
            mastery.recordAnswer(p.masteryMeta!!, true, p.correctAnswer)
        }
        val concept = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(2), "c1")
        val wrong = concept.options.first { it != concept.correctAnswer }
        mastery.recordAnswer(concept.masteryMeta!!, false, wrong)
        assertEquals(MasteryStage.PRACTICED, mastery.progressFor(standard.code).stage)
        // Passing it completes mastery.
        val concept2 = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(5), "c2")
        mastery.recordAnswer(concept2.masteryMeta!!, true, concept2.correctAnswer)
        assertEquals(MasteryStage.MASTERED, mastery.progressFor(standard.code).stage)
    }

    @Test
    fun answersAreLoggedAsProcedureOrUnderstandingAndSplitOnStats() = runBlocking {
        val standard = catalog.standardsByCode.getValue("6.EE.A.3")
        val anchor = ConceptualGenerators.anchorFor(standard)!!
        val c = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(1), "c")
        val p = RpMasteryGenerators.generate(standard, anchor, MasteryDifficulty.MEDIUM, MasteryItemKind.PRACTICE, Random(1), "p")
        mastery.recordAnswer(c.masteryMeta!!, false, "x")
        mastery.recordAnswer(p.masteryMeta!!, true, p.correctAnswer)
        mastery.recordAnswer(p.masteryMeta!!, true, p.correctAnswer)
        mastery.logAnswerKind(c.masteryMeta!!, true, source = "placement")
        val split = StatsRepository(db.statsDao(), db.streakDao(), mastery, clock).understandingSplit()
        assertEquals(UnderstandingSplit(proceduralAnswered = 2, proceduralCorrect = 2, conceptualAnswered = 2, conceptualCorrect = 1), split)
        assertNull(split.advice) // fewer than 5 answers on each side
        val lagging = UnderstandingSplit(10, 9, 10, 5)
        assertTrue(lagging.advice!!.contains("Rules & why"))
        assertTrue(UnderstandingSplit(10, 5, 10, 9).advice!!.contains("practice"))
        assertNull(UnderstandingSplit(10, 8, 10, 8).advice)
    }

    @Test
    fun migration18To19CreatesTheSameTableRoomExpects() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        fun columns(db: androidx.sqlite.db.SupportSQLiteDatabase): List<String> =
            db.query("PRAGMA table_info(`answer_kind_events`)").use { c ->
                buildList { while (c.moveToNext()) add("${c.getString(1)}:${c.getString(2)}:${c.getInt(3)}:${c.getInt(5)}") }
            }
        val roomColumns = columns(db.openHelper.writableDatabase)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context).name(null).callback(object : SupportSQLiteOpenHelper.Callback(18) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }).build()
        )
        val raw = helper.writableDatabase
        AppDatabase.MIGRATION_18_19.migrate(raw)
        assertEquals(roomColumns, columns(raw))
        assertTrue(roomColumns.isNotEmpty())
        helper.close()
    }

    // ---------------------------------------------------------------- daily mastery-check cap

    private fun practicedAfterPlacement(units: Int): Map<String, StandardMasteryProgress> =
        catalog.standardsForGrade(6).filter { it.unit <= units }.associate { s ->
            s.code to StandardMasteryProgress(s.code).copy(stage = MasteryStage.PRACTICED, practiceLadderIndex = 3)
        }

    @Test
    fun afterPlacementOnlyTwoStandardsAwaitTheirCheckAndNewLearningContinues() {
        val progress = practicedAfterPlacement(units = 6) // 24 standards credited at once
        val active = MasterySequence.activeStandards(catalog.standardsForGrade(6), progress)
        val checks = active.filter { progress[it.code]?.stage == MasteryStage.PRACTICED }
        assertEquals(MasterySequence.MAX_CHECK_STANDARDS, checks.size)
        // The queued checks come in teaching order.
        val expectedFirst = MasterySequence.awaitingCheck(catalog.standardsForGrade(6), progress).take(2).map { it.code }
        assertEquals(expectedFirst, checks.map { it.code })
        // At least one new (unit 7+) standard is being learned alongside the checks.
        assertTrue(active.any { progress[it.code] == null })
        assertTrue(active.filter { progress[it.code] == null }.all { it.unit >= 7 })
    }

    @Test
    fun checksQueueUpAndAdvanceAsEachOneIsPassed() {
        var progress = practicedAfterPlacement(units = 3)
        val grade6 = catalog.standardsForGrade(6)
        val passedOrder = mutableListOf<String>()
        repeat(4) {
            val active = MasterySequence.activeStandards(grade6, progress)
            val next = active.first { progress[it.code]?.stage == MasteryStage.PRACTICED }
            passedOrder += next.code
            progress = progress + (next.code to progress.getValue(next.code).copy(stage = MasteryStage.MASTERED))
        }
        assertEquals(MasterySequence.awaitingCheck(grade6, practicedAfterPlacement(3)).take(4).map { it.code }, passedOrder)
    }

    @Test
    fun aDailySetHasAtMostThreeMasteryCheckItems() {
        val progress = practicedAfterPlacement(units = 6)
        val codes = progress.keys.toList()
        val learning = catalog.standardsForGrade(6).filter { it.unit == 7 }.map { it.code }
        val plan = (codes.take(6) + learning.take(2)).map { MasterySetTarget(PilotSlotKind.ACTIVE, it, true) } +
            codes.take(3).map { MasterySetTarget(PilotSlotKind.INTERLEAVED, it, true) } +
            listOf(MasterySetTarget(PilotSlotKind.REVIEW, codes.first(), true))
        val capped = MasteryTargetedProblems.capMasteryChecks(plan, progress, codes.take(2) + learning, catalog.standards.map { it.code }.toSet())
        assertEquals(plan.size, capped.size)
        val checkSlots = capped.count { (t, allow) -> allow && MasteryTargetedProblems.isCheckSlot(t, progress) }
        assertEquals(MasteryTargetedProblems.MAX_CHECK_ITEMS_PER_SET, checkSlots)
        // Extra check slots were moved to standards being learned, keeping the mix balanced.
        assertTrue(capped.count { (t, _) -> t.standardCode in learning } >= 2 + 3)
        // Reviews are untouched.
        assertEquals(PilotSlotKind.REVIEW, capped.last().first.kind)
    }

    @Test
    fun overTheCapWithNothingToLearnTheItemIsNotACheck() {
        val progress = practicedAfterPlacement(units = 8)
        val code = progress.keys.first()
        val p = MasteryTargetedProblems.generatePilotProblem(
            code = code, kind = PilotSlotKind.ACTIVE, curriculum = catalog, progress = progress[code],
            rng = Random(1), id = "x", allProgress = progress, allowMixedCheck = false
        )
        assertNotEquals(MasteryItemKind.MIXED_CHECK, p.masteryMeta!!.itemKind)
        val capped = MasteryTargetedProblems.capMasteryChecks(
            List(6) { MasterySetTarget(PilotSlotKind.ACTIVE, code, true) }, progress, listOf(code), setOf(code)
        )
        assertEquals(listOf(true, true, true, false, false, false), capped.map { it.second })
    }
}
