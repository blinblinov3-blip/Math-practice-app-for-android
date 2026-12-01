package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.MasteryRepository
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.RpMasteryGenerators
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LessonPracticeDoesNotAffectMasteryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: MasteryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val clock = FakeEpochClock(nowMillis = 1_700_000_000_000L, epochDay = 20_000L)
        repository = MasteryRepository(db.masteryDao(), clock, RpMasteryCatalogSupport.load())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun openingASubSkillLessonMarksLearnedButLocalPracticeDoesNotRecordAttempts() = runBlocking {
        repository.ensureSeeded()
        val skillId = "6.RP.A.1.ratio-language"
        val code = "6.RP.A.1"
        val before = repository.progressFor(code)
        assertEquals(MasteryStage.NOT_STARTED, before.stage)
        assertEquals(0, before.subSkillProgress[skillId]?.attemptCount ?: 0)

        val opened = repository.markSubSkillLessonOpened(skillId)
        assertNotNull(opened)
        assertEquals(MasteryStage.LEARNED, opened!!.stage)
        assertTrue(opened.lessonOpened)
        assertTrue(opened.subSkillProgress.getValue(skillId).lessonOpened)
        assertEquals(0, opened.subSkillProgress.getValue(skillId).attemptCount)
        assertEquals(0, opened.subSkillProgress.getValue(skillId).correctCount)

        val standard = repository.curriculum.standardsByCode.getValue(code)
        val skill = standard.subSkills.first { it.id == skillId }
        MasteryDifficulty.entries.forEach { difficulty ->
            val set = RpMasteryGenerators.generatePracticeSet(
                standard, skill, difficulty, Random(99L), size = 4
            )
            assertTrue(set.size in 3..5)
            // Intentionally do not call repository.recordAnswer — lesson practice is local only.
            set.forEach { problem ->
                assertEquals(skillId, problem.masteryMeta?.subSkillId)
                assertEquals(difficulty, problem.masteryMeta?.difficulty)
            }
        }

        val after = repository.progressFor(code)
        assertEquals(MasteryStage.LEARNED, after.stage)
        assertEquals(0, after.subSkillProgress.getValue(skillId).attemptCount)
        assertEquals(0, after.subSkillProgress.getValue(skillId).correctCount)
        assertEquals(0, after.practiceLadderIndex)
        assertEquals(opened.learnedAtMillis, after.learnedAtMillis)
        db.query("SELECT COUNT(*) FROM problem_attempts", emptyArray()).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT attemptCount, correctCount FROM mastery_sub_skill_progress WHERE subSkillId = ?", arrayOf(skillId)).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
            assertEquals(0, cursor.getInt(1))
        }
    }
}
