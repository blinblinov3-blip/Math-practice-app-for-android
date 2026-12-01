package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasterySetPlanner
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasteryDailyAndProgressionTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: MathProgressRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MathProgressRepository(db, UserPreferencesRepository(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun dailySetMixesMasteryStepsAndKeepsNonRpSlots() = runBlocking {
        val day = 21001L
        repository.ensureInitialized(day)
        val problems = db.mathProblemDao().getProblemsForDay(day).map { it.toDomain() }
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, problems.size)
        problems.forEach { problem ->
            assertNotNull(problem.masteryMeta)
            assertTrue(problem.prompt.isNotBlank())
            assertTrue(problem.correctAnswer.isNotBlank())
        }
        val nonRp = problems.count { problem ->
            val code = problem.masteryMeta!!.standardCode
            !code.startsWith("6.RP")
        }
        assertTrue("expected at least 2 non-RP daily slots, found $nonRp", nonRp >= 2)
        val rp = problems.count { it.masteryMeta!!.standardCode.startsWith("6.RP") }
        assertTrue("expected some RP mastery items in the daily set, found $rp", rp >= 1)
    }

    @Test
    fun dailyAnswersUpdatePilotAndNonPilotMastery() = runBlocking {
        val day = 21002L
        repository.masteryRepository.ensureSeeded()
        listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3").forEach { code ->
            repository.masteryRepository.markLessonOpened(code)
        }
        repository.ensureInitialized(day)
        val problems = db.mathProblemDao().getProblemsForDay(day).map { it.toDomain() }

        val rpProblem = problems.first { it.masteryMeta!!.standardCode.startsWith("6.RP") }
        val rpCode = rpProblem.masteryMeta!!.standardCode
        val beforePilot = repository.masteryRepository.snapshot()[rpCode]
        repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = problems.indexOf(rpProblem),
            problem = rpProblem,
            userAnswer = rpProblem.correctAnswer,
            isBonus = false
        )
        val afterPilot = repository.masteryRepository.snapshot()[rpCode]
        assertNotNull(afterPilot)
        assertTrue(
            "pilot practice should move ladder or stage; before=$beforePilot after=$afterPilot",
            (afterPilot!!.practiceLadderIndex > (beforePilot?.practiceLadderIndex ?: 0)) ||
                afterPilot.stage.ordinal > (beforePilot?.stage ?: MasteryStage.NOT_STARTED).ordinal ||
                afterPilot.updatedAtMillis > (beforePilot?.updatedAtMillis ?: 0L)
        )

        val nonRpProblem = problems.first { !it.masteryMeta!!.standardCode.startsWith("6.RP") }
        val nonRpCode = nonRpProblem.masteryMeta!!.standardCode
        repository.masteryRepository.markLessonOpened(nonRpCode)
        val beforeOther = repository.masteryRepository.snapshot()[nonRpCode]
        repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = problems.indexOf(nonRpProblem),
            problem = nonRpProblem,
            userAnswer = nonRpProblem.correctAnswer,
            isBonus = false
        )
        val afterOther = repository.masteryRepository.snapshot()[nonRpCode]
        assertNotNull(afterOther)
        assertTrue(
            "non-RP catalog practice should update mastery; before=$beforeOther after=$afterOther",
            (afterOther!!.practiceLadderIndex > (beforeOther?.practiceLadderIndex ?: 0)) ||
                afterOther.stage.ordinal > (beforeOther?.stage ?: MasteryStage.NOT_STARTED).ordinal ||
                afterOther.updatedAtMillis > (beforeOther?.updatedAtMillis ?: 0L)
        )
    }

    @Test
    fun tierProgressionProblemMatchesCurrentStageAndUpdatesMastery() = runBlocking {
        repository.masteryRepository.ensureSeeded()
        val code = "6.RP.A.2"
        repository.masteryRepository.markLessonOpened(code)
        val progress = repository.masteryRepository.snapshot().getValue(code)
        assertEquals(MasteryStage.LEARNED, progress.stage)
        assertEquals(0, progress.practiceLadderIndex)

        val day = 21003L
        val targeted = MasteryTargetedProblems.generatePilotProblem(
            code = code,
            kind = com.example.domain.mastery.PilotSlotKind.ACTIVE,
            curriculum = repository.masteryRepository.curriculum,
            progress = progress,
            rng = kotlin.random.Random(77L),
            id = "test_prog_$code"
        )
        assertEquals(MasteryDifficulty.BASIC, targeted.masteryMeta!!.difficulty)
        assertEquals(MasteryItemKind.PRACTICE, targeted.masteryMeta!!.itemKind)

        val mixedPick = repository.generateMasteryProgressionProblem(
            tier = MathTier.GRADE_6_CCSSM,
            epochDay = day,
            seed = 77L
        )
        assertNotNull(mixedPick)
        assertNotNull(mixedPick!!.masteryMeta)

        val before = repository.masteryRepository.snapshot().getValue(targeted.masteryMeta!!.standardCode)
        repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = 99,
            problem = targeted,
            userAnswer = targeted.correctAnswer,
            isBonus = true
        )
        val after = repository.masteryRepository.snapshot().getValue(targeted.masteryMeta!!.standardCode)
        assertEquals(MasteryStage.LEARNED, after.stage)
        assertTrue(after.practiceLadderIndex > before.practiceLadderIndex)
    }

    @Test
    fun gradeSixDoesNotAdvanceToGradeSevenUntilRequiredStandardsAreMastered() = runBlocking {
        val day = 21004L
        repository.ensureInitialized(day)
        val problems = db.mathProblemDao().getProblemsForDay(day).map { it.toDomain() }
        problems.forEachIndexed { idx, problem ->
            val outcome = repository.submitProblemAnswer(
                epochDay = day,
                problemIndex = idx,
                problem = problem,
                userAnswer = problem.correctAnswer,
                isBonus = false
            )
            assertEquals(null, outcome.promotedToTier)
        }
        val user = db.userProgressDao().getUserProgress()
        assertEquals(MathTier.GRADE_6_CCSSM.level, user!!.currentTierLevel)
        assertFalse(repository.canAdvanceFromTier(MathTier.GRADE_6_CCSSM))
        assertEquals(2, MasterySetPlanner.minNonPilotSlots(4, 6))
    }
}
