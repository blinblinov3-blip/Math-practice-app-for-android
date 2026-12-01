package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.LessonRepository
import com.example.data.repository.MathProblemRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.StandardChecklistTracker
import com.example.domain.model.ProblemComplexity
import com.example.ui.viewmodel.MathProblemViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executors

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MathProblemViewModelTest {

    private lateinit var mainDispatcher: ExecutorCoroutineDispatcher
    private lateinit var db: AppDatabase
    private lateinit var mathProblemRepository: MathProblemRepository
    private lateinit var progressRepository: MathProgressRepository

    @Before
    fun setUp() {
        mainDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
        Dispatchers.setMain(mainDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        mathProblemRepository = MathProblemRepository(
            mathProblemDao = db.mathProblemDao(),
            streakDao = db.streakDao(),
            dailySessionDao = db.dailySessionDao()
        )
        progressRepository = MathProgressRepository(
            mathProblemRepository = mathProblemRepository,
            userProgressDao = db.userProgressDao(),
            streakDao = db.streakDao(),
            sessionDao = db.dailySessionDao(),
            attemptDao = db.problemAttemptDao(),
            tierDao = db.tierProgressDao(),
            lessonProgressDao = db.lessonProgressDao(),
            standardLessonProgressDao = db.standardLessonProgressDao(),
            lessonRepository = LessonRepository(db.lessonDao()),
            preferences = UserPreferencesRepository(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
        mainDispatcher.close()
    }

    private suspend fun <T> awaitCondition(predicate: suspend () -> T): T =
        withTimeout(5_000) {
            predicate()
        }


    private suspend fun openHowTosForDailyProblems(problems: List<com.example.domain.model.DailyProblemState>) {
        val track = HighSchoolTrack.CCSSM_TRADITIONAL
        problems.forEach { slot ->
            val lesson = LessonCatalog.lessonForTier(slot.problem.tier, track)
            StandardChecklistTracker.matchingStandardsForProblem(slot.problem, track).forEach { topic ->
                progressRepository.markStandardHowToOpened(lesson, track, topic.code)
            }
        }
    }

    @Test
    fun fetchesDailyProblemsAndManagesCurrentProblemAttemptState() = runBlocking {
        val viewModel = MathProblemViewModel(mathProblemRepository, progressRepository)
        val collectJob = launch { viewModel.uiState.collect() }

        val targetDay = 20430L
        viewModel.fetchDailyProblems(targetDay)

        val initialState = awaitCondition {
            viewModel.uiState.first {
                !it.isLoading &&
                    it.todayEpochDay == targetDay &&
                    it.dailyProblems.size == CurriculumRepository.DAILY_PROBLEM_COUNT
            }
        }
        assertEquals(0, initialState.selectedProblemIndex)
        assertNotNull(initialState.activeProblem)
        assertFalse(initialState.isCurrentSubmitted)
        openHowTosForDailyProblems(initialState.dailyProblems)

        // Draft input, choice selection, and hint visibility state
        viewModel.updateDraftInput("42")
        viewModel.selectChoice("Option A")
        viewModel.toggleHint()

        val editedState = awaitCondition {
            viewModel.uiState.first {
                it.draftInput == "42" && it.selectedChoice == "Option A" && it.showHintForCurrent
            }
        }
        assertEquals("42", editedState.draftInput)
        assertEquals("Option A", editedState.selectedChoice)
        assertTrue(editedState.showHintForCurrent)

        // Submitting an answer persists via repository and marks current slot submitted
        val firstProblem = editedState.activeProblem!!
        viewModel.submitAnswer(firstProblem.correctAnswer)

        val afterSubmit = awaitCondition {
            viewModel.uiState.first { it.isCurrentSubmitted && !it.isSubmitting }
        }
        assertTrue(afterSubmit.isCurrentCorrect)
        assertFalse(afterSubmit.showHintForCurrent)
        assertEquals(firstProblem.correctAnswer, afterSubmit.currentSubmittedAnswer)

        // Advancing resets transient attempt input and moves to the next unsolved problem
        viewModel.advanceToNextProblem()

        val nextState = awaitCondition {
            viewModel.uiState.first { it.selectedProblemIndex == 1 && !it.isCurrentSubmitted }
        }
        assertEquals("", nextState.draftInput)
        assertNull(nextState.selectedChoice)

        // Bonus problem mode
        viewModel.startBonusProblem()
        val bonusState = awaitCondition {
            viewModel.uiState.first { it.bonusProblem != null }
        }
        assertNotNull(bonusState.bonusProblem)

        viewModel.exitBonusMode()
        val exitedBonusState = awaitCondition {
            viewModel.uiState.first { it.bonusProblem == null }
        }
        assertNull(exitedBonusState.bonusProblem)

        // Complete slots 1..4 first and confirm daily set is NOT complete until slot 5 (6th problem) is finished
        for (idx in 1 until CurriculumRepository.DAILY_PROBLEM_COUNT) {
            openHowTosForDailyProblems(viewModel.uiState.value.dailyProblems)
            viewModel.selectProblemIndex(idx)
            val slotState = awaitCondition {
                viewModel.uiState.first { it.selectedProblemIndex == idx && !it.isCurrentSubmitted }
            }
            viewModel.submitAnswer(slotState.activeProblem!!.correctAnswer)
            val submittedSlot = awaitCondition {
                viewModel.uiState.first { it.isCurrentSubmitted && !it.isSubmitting }
            }
            if (idx < CurriculumRepository.DAILY_PROBLEM_COUNT - 1) {
                assertFalse(submittedSlot.dailyCompleted)
            }
        }

        val completedDayState = awaitCondition {
            viewModel.uiState.first {
                it.dailyCompleted && it.currentStreak == 1 && it.isStreakCompletedToday
            }
        }
        assertEquals(6, completedDayState.dailyProblems.size)
        assertEquals(1, completedDayState.currentStreak)
        assertEquals(1, completedDayState.bestStreak)
        assertTrue(completedDayState.streakJustIncremented)

        collectJob.cancel()
    }

    @Test
    fun correctSubmissionsEscalateRemainingProblemsAndScenarioSlotsToMultiStepAndSynthesis() = runBlocking {
        val viewModel = MathProblemViewModel(mathProblemRepository, progressRepository)
        val collectJob = launch { viewModel.uiState.collect() }

        val targetDay = 20440L
        viewModel.fetchDailyProblems(targetDay)

        val initialState = awaitCondition {
            viewModel.uiState.first {
                !it.isLoading &&
                    it.todayEpochDay == targetDay &&
                    it.dailyProblems.size == CurriculumRepository.DAILY_PROBLEM_COUNT
            }
        }
        assertTrue(initialState.dailyProblems.all { it.problem.complexity == ProblemComplexity.STANDARD })
        assertTrue(initialState.dailyProblems[4].problem.isScenarioExtraction)
        assertTrue(initialState.dailyProblems[5].problem.isScenarioExtraction)
        openHowTosForDailyProblems(initialState.dailyProblems)

        // Answer slot 0 and slot 1 correctly -> consecutiveCorrect reaches 2, upgrading slots 2..5 to MULTI_STEP
        for (idx in 0..1) {
            viewModel.selectProblemIndex(idx)
            val current = awaitCondition {
                viewModel.uiState.first { it.selectedProblemIndex == idx && !it.isCurrentSubmitted }
            }
            viewModel.submitAnswer(current.activeProblem!!.correctAnswer)
            awaitCondition {
                viewModel.uiState.first { it.isCurrentSubmitted && !it.isSubmitting }
            }
        }

        val escalatedToMultiStep = awaitCondition {
            viewModel.uiState.first {
                it.consecutiveCorrect == 2 &&
                    it.dailyProblems[2].problem.complexity == ProblemComplexity.MULTI_STEP &&
                    it.dailyProblems[4].problem.complexity == ProblemComplexity.MULTI_STEP &&
                    it.dailyProblems[5].problem.complexity == ProblemComplexity.MULTI_STEP
            }
        }
        assertTrue(escalatedToMultiStep.dailyProblems[4].problem.isScenarioExtraction)
        assertTrue(escalatedToMultiStep.dailyProblems[4].problem.solutionSteps.size >= 4)
        openHowTosForDailyProblems(escalatedToMultiStep.dailyProblems)

        // Answer slot 2 (Multi-Step) and slot 3 correctly -> consecutiveCorrect reaches 4, upgrading scenario slots 4 and 5 to SYNTHESIS
        for (idx in 2..3) {
            openHowTosForDailyProblems(viewModel.uiState.value.dailyProblems)
            viewModel.selectProblemIndex(idx)
            val slotState = awaitCondition {
                viewModel.uiState.first { it.selectedProblemIndex == idx && !it.isCurrentSubmitted }
            }
            viewModel.submitAnswer(slotState.activeProblem!!.correctAnswer)
            awaitCondition {
                viewModel.uiState.first { it.isCurrentSubmitted && !it.isSubmitting }
            }
        }

        val escalatedToSynthesis = awaitCondition {
            viewModel.uiState.first {
                it.consecutiveCorrect == 4 &&
                    it.dailyProblems[4].problem.complexity == ProblemComplexity.SYNTHESIS &&
                    it.dailyProblems[5].problem.complexity == ProblemComplexity.SYNTHESIS
            }
        }
        assertTrue(escalatedToSynthesis.dailyProblems[4].problem.combinedConcepts.size >= 2)
        assertTrue(escalatedToSynthesis.dailyProblems[5].problem.combinedConcepts.size >= 2)

        // Bonus problem at consecutiveCorrect >= 4 also serves Multi-Step / Combined Concepts
        viewModel.startBonusProblem()
        val bonusState = awaitCondition {
            viewModel.uiState.first { it.bonusProblem != null }
        }
        val escalatedBonus = bonusState.bonusProblem!!
        assertTrue(escalatedBonus.complexity != ProblemComplexity.STANDARD)
        assertTrue(escalatedBonus.solutionSteps.size >= 4)

        collectJob.cancel()
    }
}
