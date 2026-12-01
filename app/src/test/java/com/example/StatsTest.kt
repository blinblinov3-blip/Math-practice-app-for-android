package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.MisconceptionEventEntity
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StreakEntity
import com.example.data.repository.MasteryRepository
import com.example.data.repository.StatsRepository
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.stats.StatsAggregator
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StatsTest {

    private lateinit var db: AppDatabase
    private lateinit var clock: FakeEpochClock
    private lateinit var mastery: MasteryRepository
    private lateinit var stats: StatsRepository
    private val today = 20_000L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        clock = FakeEpochClock(nowMillis = 1_700_000_000_000L, epochDay = today)
        mastery = MasteryRepository(db.masteryDao(), clock, RpMasteryCatalogSupport.load(), db.statsDao())
        stats = StatsRepository(db.statsDao(), db.streakDao(), mastery, clock)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun attempt(day: Long, n: Int, correct: Boolean) {
        db.problemAttemptDao().upsertAttempt(
            ProblemAttemptEntity(
                attemptKey = "a-$day-$n", epochDay = day, problemIndex = n, problemId = "p$n", tierLevel = 1,
                topicTag = "t", prompt = "q", formulaDisplay = "", userAnswer = "x", correctAnswer = "y",
                isCorrect = correct, isBonus = false, timestampMillis = day * 86_400_000L + n
            )
        )
    }

    @Test
    fun dailyTotalsGroupByDayAndCountCorrect() = runBlocking {
        attempt(today, 1, true); attempt(today, 2, false); attempt(today, 3, true)
        attempt(today - 2, 1, false)
        attempt(today - 40, 1, true) // outside the window
        val rows = db.statsDao().dailyTotals(today - 13)
        assertEquals(listOf(today - 2, today), rows.map { it.epochDay })
        assertEquals(listOf(1, 3), rows.map { it.answered })
        assertEquals(listOf(0, 2), rows.map { it.correct })
    }

    @Test
    fun topMisconceptionsRankByCountWithinTheWindow() = runBlocking {
        fun ev(tag: String, day: Long) = MisconceptionEventEntity(standardCode = "6.RP.A.1", subSkillId = "s", misconceptionId = tag, epochDay = day, timestampMillis = 0)
        repeat(3) { db.statsDao().insertMisconceptionEvent(ev("unit_rate_inverted", today)) }
        repeat(2) { db.statsDao().insertMisconceptionEvent(ev("additive_not_multiplicative", today - 1)) }
        db.statsDao().insertMisconceptionEvent(ev("flipped-order", today))
        repeat(5) { db.statsDao().insertMisconceptionEvent(ev("old_tag", today - 60)) }
        val top = db.statsDao().topMisconceptions(today - 29, 2)
        assertEquals(listOf("unit_rate_inverted" to 3, "additive_not_multiplicative" to 2), top.map { it.misconceptionId to it.count })
    }

    @Test
    fun wrongTaggedMasteryAnswerIsLoggedAsAMisconception() = runBlocking {
        mastery.ensureSeeded()
        val code = "6.RP.A.1"
        mastery.markLessonOpened(code)
        var logged = false
        for (seed in 1L..40L) {
            val p = mastery.generateGuidedProblem(code, seed)
            val tagged = p.masteryMeta!!.taggedChoices.firstOrNull { it.misconceptionId != null } ?: continue
            mastery.recordAnswer(p.masteryMeta!!, false, tagged.answer)
            val top = db.statsDao().topMisconceptions(today, 5)
            assertEquals(tagged.misconceptionId, top.single().misconceptionId)
            logged = true
            break
        }
        assertTrue(logged)
        // A correct answer logs nothing new.
        val p = mastery.generateGuidedProblem(code, 99L)
        mastery.recordAnswer(p.masteryMeta!!, true, p.correctAnswer)
        assertEquals(1, db.statsDao().topMisconceptions(today, 5).sumOf { it.count })
    }

    @Test
    fun snapshotFillsDaysAndCountsStagesAndGrade7Progress() = runBlocking {
        attempt(today, 1, true); attempt(today, 2, true); attempt(today - 3, 1, false)
        db.streakDao().upsertStreak(StreakEntity(currentStreak = 4, bestStreak = 9))
        mastery.ensureSeeded()
        mastery.applyPlacementCredit(listOf("6.G.A.1", "6.G.A.4"))
        val s = stats.load(days = 14)
        assertEquals(14, s.days.size)
        assertEquals(today - 13, s.days.first().epochDay)
        assertEquals(today, s.days.last().epochDay)
        assertEquals(2, s.days.last().answered)
        assertNull(s.days[5].accuracy)
        assertEquals(3, s.totalAnswered)
        assertEquals(2, s.totalCorrect)
        assertEquals(4, s.currentStreak)
        assertEquals(9, s.bestStreak)
        assertEquals((1..8).toList(), s.units.map { it.unit })
        val unit1 = s.units.first()
        assertEquals(4, unit1.total)
        assertEquals(2, unit1.count(MasteryStage.PRACTICED))
        assertEquals(2, unit1.count(MasteryStage.NOT_STARTED))
        assertEquals(29, s.units.sumOf { it.total })
        assertEquals(29, s.grade7.required)
        assertEquals(0, s.grade7.mastered)
        assertEquals(24, s.grade7.retainedNeeded)
        assertFalse(s.grade7.unlocked)
    }

    @Test
    fun grade7UnlockMatchesTheTierGate() {
        val codes = RpMasteryCatalogSupport.load().standardsForGrade(6).map { it.code }
        fun prog(retained: Int) = codes.mapIndexed { i, c ->
            c to StandardMasteryProgress(c, stage = if (i < retained) MasteryStage.RETAINED else MasteryStage.MASTERED)
        }.toMap()
        val almost = StatsAggregator.grade7Unlock(codes, prog(23))
        assertEquals(29, almost.mastered)
        assertEquals(23, almost.retained)
        assertFalse(almost.unlocked)
        assertTrue(StatsAggregator.grade7Unlock(codes, prog(24)).unlocked)
        assertEquals("Unit rate inverted", StatsAggregator.misconceptionLabel("unit_rate_inverted"))
        assertEquals("Flipped order", StatsAggregator.misconceptionLabel("flipped-order"))
    }

    @Test
    fun migration17To18CreatesTheSameTableRoomExpects() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        fun columns(db: androidx.sqlite.db.SupportSQLiteDatabase): List<String> =
            db.query("PRAGMA table_info(`misconception_events`)").use { c ->
                buildList { while (c.moveToNext()) add("${c.getString(1)}:${c.getString(2)}:${c.getInt(3)}:${c.getInt(5)}") }
            }
        val roomColumns = columns(db.openHelper.writableDatabase)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context).name(null).callback(object : SupportSQLiteOpenHelper.Callback(17) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }).build()
        )
        val raw = helper.writableDatabase
        AppDatabase.MIGRATION_17_18.migrate(raw)
        assertEquals(roomColumns, columns(raw))
        assertTrue(roomColumns.isNotEmpty())
        helper.close()
    }
}
