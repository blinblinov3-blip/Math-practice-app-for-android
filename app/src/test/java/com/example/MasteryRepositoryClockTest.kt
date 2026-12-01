package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.MasteryRepository
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasterySchedule
import com.example.domain.mastery.MasteryStage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasteryRepositoryClockTest {

    private lateinit var db: AppDatabase
    private lateinit var clock: FakeEpochClock
    private lateinit var repository: MasteryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        clock = FakeEpochClock(nowMillis = 1_700_000_000_000L, epochDay = 20_000L)
        repository = MasteryRepository(db.masteryDao(), clock, RpMasteryCatalogSupport.load())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun injectableClockSchedulesSpacedReviewsAndDropsOnAMiss() = kotlinx.coroutines.runBlocking {
        repository.ensureSeeded()
        val code = "6.RP.A.1"
        val standard = repository.curriculum.standardsByCode.getValue(code)
        repository.markLessonOpened(code)
        val guided = repository.generateGuidedProblem(code, seed = 1L)
        val learned = repository.recordAnswer(guided.masteryMeta!!, true, guided.correctAnswer)
        assertEquals(MasteryStage.LEARNED, learned.progress.stage)

        var progress = learned.progress
        standard.subSkills.take(3).forEachIndexed { index, _ ->
            val problem = repository.generatePracticeProblem(code, progress, seed = 10L + index)
            val result = repository.recordAnswer(problem.masteryMeta!!, true, problem.correctAnswer)
            progress = result.progress
        }
        // Force the ladder if the generated kinds were mixed: climb explicitly.
        if (progress.stage == MasteryStage.LEARNED) {
            listOf(
                com.example.domain.mastery.MasteryDifficulty.BASIC,
                com.example.domain.mastery.MasteryDifficulty.MEDIUM,
                com.example.domain.mastery.MasteryDifficulty.HARD
            ).forEach { difficulty ->
                val meta = com.example.domain.mastery.MasteryProblemMeta(
                    standardCode = code,
                    subSkillId = standard.subSkills.first().id,
                    difficulty = difficulty,
                    itemKind = MasteryItemKind.PRACTICE,
                    hintsAllowed = true
                )
                progress = repository.recordAnswer(meta, true, "ok").progress
            }
        }
        assertEquals(MasteryStage.PRACTICED, progress.stage)

        standard.subSkills.forEach { skill ->
            val meta = com.example.domain.mastery.MasteryProblemMeta(
                standardCode = code,
                subSkillId = skill.id,
                difficulty = com.example.domain.mastery.MasteryDifficulty.MEDIUM,
                itemKind = MasteryItemKind.MIXED_CHECK,
                hintsAllowed = false
            )
            progress = repository.recordAnswer(meta, true, "ok").progress
        }
        assertEquals(MasteryStage.MASTERED, progress.stage)
        assertEquals(clock.epochDay + 1, progress.nextReviewEpochDay)
        assertTrue(repository.isCovered(progress))
        assertEquals(0, repository.dueReviewCount())

        clock.advanceDays(1)
        assertEquals(1, repository.dueReviewCount())
        val firstReview = com.example.domain.mastery.MasteryProblemMeta(
            standardCode = code,
            subSkillId = standard.subSkills.first().id,
            difficulty = com.example.domain.mastery.MasteryDifficulty.MEDIUM,
            itemKind = MasteryItemKind.REVIEW,
            hintsAllowed = false
        )
        progress = repository.recordAnswer(firstReview, true, "ok").progress
        assertEquals(MasteryStage.MASTERED, progress.stage)
        assertEquals(clock.epochDay + MasterySchedule.REVIEW_OFFSETS_DAYS[1], progress.nextReviewEpochDay)

        // Jump to the next due date and miss the review.
        val skip = (progress.nextReviewEpochDay!! - clock.epochDay).toInt()
        clock.advanceDays(skip)
        progress = repository.recordAnswer(firstReview, false, "wrong").progress
        assertEquals(MasteryStage.PRACTICED, progress.stage)
        assertFalse(repository.isCovered(progress))
        assertEquals(0, repository.dueReviewCount())
    }

    @Test
    fun twoMissesSuggestPrerequisite() = kotlinx.coroutines.runBlocking {
        repository.ensureSeeded()
        val code = "7.RP.A.2"
        repository.markLessonOpened(code)
        val meta = com.example.domain.mastery.MasteryProblemMeta(
            standardCode = code,
            subSkillId = "7.RP.A.2a.test-proportional",
            difficulty = com.example.domain.mastery.MasteryDifficulty.BASIC,
            itemKind = MasteryItemKind.GUIDED,
            hintsAllowed = true
        )
        repository.recordAnswer(meta, false, "nope")
        val second = repository.recordAnswer(meta, false, "nope")
        assertEquals("6.RP.A.3", second.suggestedPrerequisiteCode)
    }
}
