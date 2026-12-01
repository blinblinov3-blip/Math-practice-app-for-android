package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.AxiomTypeConverters
import com.example.data.local.Lesson
import com.example.data.local.LessonCacheDao
import com.example.data.local.LessonCompletionStatus
import com.example.data.local.LessonDao
import com.example.data.local.LessonModuleStatus
import com.example.data.local.LessonProgressDao
import com.example.data.local.MathProblemDao
import com.example.data.local.ModuleOfflineStatus
import com.example.data.local.ProblemCompletionStatus
import com.example.data.local.UserPreferencesRepository
import com.example.domain.model.StandardCheckDifficulty
import com.example.domain.model.StandardQuickCheck
import com.example.data.repository.LessonRepository
import com.example.data.repository.MathProblemRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.domain.model.StandardChecklistTracker
import com.example.domain.model.MisconceptionNote
import com.example.domain.model.PedagogicalTheorySpec
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.inject.Inject
import javax.inject.Provider

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class AppDatabaseTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var injectedDatabase1: AppDatabase

    @Inject
    lateinit var injectedDatabase2: AppDatabase

    @Inject
    lateinit var injectedMathProblemDao1: MathProblemDao

    @Inject
    lateinit var injectedMathProblemDao2: MathProblemDao

    @Inject
    lateinit var injectedRepositoryProvider: Provider<MathProgressRepository>

    @Inject
    lateinit var injectedMathProblemRepo1: MathProblemRepository

    @Inject
    lateinit var injectedMathProblemRepo2: MathProblemRepository

    @Inject
    lateinit var injectedLessonProgressDao1: LessonProgressDao

    @Inject
    lateinit var injectedLessonProgressDao2: LessonProgressDao

    @Inject
    lateinit var injectedLessonDao1: LessonDao

    @Inject
    lateinit var injectedLessonDao2: LessonDao

    @Inject
    lateinit var injectedLessonRepo1: LessonRepository

    @Inject
    lateinit var injectedLessonRepo2: LessonRepository

    @Inject
    lateinit var injectedLessonCacheDao1: LessonCacheDao

    @Inject
    lateinit var injectedLessonCacheDao2: LessonCacheDao

    private lateinit var db: AppDatabase
    private lateinit var mathProblemRepository: MathProblemRepository
    private lateinit var lessonRepository: LessonRepository
    private lateinit var repository: MathProgressRepository

    @Before
    fun setUp() {
        hiltRule.inject()
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        mathProblemRepository = MathProblemRepository(
            mathProblemDao = db.mathProblemDao(),
            streakDao = db.streakDao(),
            dailySessionDao = db.dailySessionDao()
        )
        lessonRepository = LessonRepository(db.lessonDao(), db.lessonCacheDao())
        repository = MathProgressRepository(db, UserPreferencesRepository(context))
    }

    @After
    fun tearDown() {
        db.close()
    }


    private suspend fun openHowTosFor(problem: com.example.domain.model.MathProblem, track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL) {
        val lesson = LessonCatalog.lessonForTier(problem.tier, track)
        StandardChecklistTracker.matchingStandardsForProblem(problem, track).forEach { topic ->
            repository.markStandardHowToOpened(lesson, track, topic.code)
        }
    }

    @Test
    fun persistsMathProblemsProgressHistoryAndStreakInRoom() = runTest {
        val day1 = 20410L
        repository.ensureInitialized(day1)

        // Verify MathProblem Room entities were populated with id, content, difficultyLevel, solution, and completion status
        val initialProblems = db.mathProblemDao().getProblemsForDay(day1)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, initialProblems.size)
        initialProblems.forEach { entity ->
            assertTrue(entity.id.isNotBlank())
            assertEquals(MathTier.GRADE_6_CCSSM.level, entity.difficultyLevel)
            assertTrue(entity.content.isNotBlank())
            assertTrue(entity.solution.isNotBlank())
            assertTrue(entity.solutionSteps.isNotEmpty())
            assertFalse(entity.isCompleted)
            assertEquals(ProblemCompletionStatus.PENDING.name, entity.completionStatus)
        }

        val problems = initialProblems.map { it.toDomain() }
        problems.forEach { openHowTosFor(it) }
        problems.forEachIndexed { idx, problem ->
            val outcome = repository.submitProblemAnswer(
                epochDay = day1,
                problemIndex = idx,
                problem = problem,
                userAnswer = problem.correctAnswer,
                isBonus = false
            )
            assertTrue(outcome.isCorrect)
            if (idx == problems.lastIndex) {
                assertTrue(outcome.completedDailySet)
            }
        }

        // Verify MathProblem Room entities now record completion status, user answer, and correctness
        val completedProblems = db.mathProblemDao().getProblemsForDay(day1)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, completedProblems.size)
        assertTrue(completedProblems[4].isScenarioExtraction)
        assertTrue(completedProblems[5].isScenarioExtraction)
        assertFalse(completedProblems[4].scenarioDomain.isNullOrBlank())
        completedProblems.forEach { entity ->
            assertTrue(entity.isCompleted)
            assertEquals(ProblemCompletionStatus.CORRECT.name, entity.completionStatus)
            assertTrue(entity.isCorrect)
            assertEquals(entity.solution, entity.userAnswer)
            assertNotNull(entity.completedAtMillis)
        }

        val userProgress = db.userProgressDao().getUserProgress()
        assertNotNull(userProgress)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, userProgress!!.totalSolved)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, userProgress.totalCorrect)
        assertEquals(MathTier.GRADE_7_CCSSM.level, userProgress.highestTierReached)

        val offlineCompleted = mathProblemRepository.observeCompletedProblems().first()
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, offlineCompleted.size)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, mathProblemRepository.observeCompletedProblemCount().first())
        assertEquals(
            CurriculumRepository.DAILY_PROBLEM_COUNT,
            mathProblemRepository.getCompletedProblemsForTier(MathTier.GRADE_6_CCSSM).size
        )

        val streak = db.streakDao().getStreak()
        assertNotNull(streak)
        assertEquals(1, streak!!.currentStreak)
        assertEquals(1, streak.bestStreak)
        assertEquals(day1, streak.lastCompletedEpochDay)
        assertEquals(1, streak.totalDaysCompleted)

        val history = db.problemAttemptDao().observeRecentAttempts(10).first()
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, history.size)
        assertEquals(problems[0].prompt, history.last().prompt)
        assertEquals(problems[0].correctAnswer, history.last().correctAnswer)

        val daySession = db.dailySessionDao().getSession(day1)
        assertNotNull(daySession)
        assertTrue(daySession!!.completed)
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, daySession.correctCount)
    }

    @Test
    fun hiltDatabaseModuleProvidesSingletonAppDatabaseAndMathProblemDao() {
        assertSame(injectedDatabase1, injectedDatabase2)
        assertSame(injectedMathProblemDao1, injectedMathProblemDao2)
        assertSame(injectedDatabase1.mathProblemDao(), injectedMathProblemDao1)
        assertSame(injectedLessonProgressDao1, injectedLessonProgressDao2)
        assertSame(injectedDatabase1.lessonProgressDao(), injectedLessonProgressDao1)
        assertSame(injectedLessonDao1, injectedLessonDao2)
        assertSame(injectedDatabase1.lessonDao(), injectedLessonDao1)
        assertSame(injectedLessonCacheDao1, injectedLessonCacheDao2)
        assertSame(injectedDatabase1.lessonCacheDao(), injectedLessonCacheDao1)
        assertSame(injectedLessonRepo1, injectedLessonRepo2)
        assertSame(injectedRepositoryProvider.get(), injectedRepositoryProvider.get())
        assertSame(injectedMathProblemRepo1, injectedMathProblemRepo2)
    }

    @Test
    fun mathProblemRepositoryAbstractsDaoOperationsCleanly() = runTest {
        val day = 20420L
        val problems = CurriculumRepository.generateDailyProblems(MathTier.GRADE_7_CCSSM, day)
        assertFalse(mathProblemRepository.hasProblemsForDay(day))

        mathProblemRepository.saveDailyProblems(day, problems)
        assertTrue(mathProblemRepository.hasProblemsForDay(day))

        val observed = mathProblemRepository.observeDailyProblems(day).first()
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, observed.size)
        assertEquals(problems[0].id, observed[0].problem.id)
        assertFalse(observed[0].isSubmitted)

        val fetched = mathProblemRepository.getProblemById(problems[0].id)
        assertNotNull(fetched)
        assertEquals(problems[0].correctAnswer, fetched!!.correctAnswer)

        mathProblemRepository.markProblemCompleted(
            id = problems[0].id,
            isCorrect = true,
            userAnswer = problems[0].correctAnswer
        )
        val afterComplete = mathProblemRepository.getDailyProblems(day)
        assertTrue(afterComplete[0].isSubmitted)
        assertTrue(afterComplete[0].isCorrect)
        assertEquals(problems[0].correctAnswer, afterComplete[0].userAnswer)

        val byDifficulty = mathProblemRepository.observeProblemsByDifficulty(MathTier.GRADE_7_CCSSM).first()
        assertTrue(byDifficulty.isNotEmpty())
    }

    @Test
    fun repositoryTracksConsecutiveStreaksMissedDaysAndProblemStatuses() = runTest {
        val day1 = 20500L
        val day2 = 20501L
        val day4 = 20503L // missed day 20502

        mathProblemRepository.ensureStreakInitialized(day1)
        val day1Problems = CurriculumRepository.generateDailyProblems(MathTier.GRADE_6_CCSSM, day1)
        mathProblemRepository.saveDailyProblems(day1, day1Problems)

        // Submit 3 correct + 1 incorrect on day1: still completes day1 with >0 correct
        day1Problems.forEachIndexed { idx, problem ->
            val answer = if (idx == 0) "999999" else problem.correctAnswer
            val res = mathProblemRepository.submitProblemAttempt(
                problem = problem,
                epochDay = day1,
                problemIndex = idx,
                userAnswer = answer
            )
            if (idx == 0) {
                assertFalse(res.isCorrect)
                assertEquals(ProblemCompletionStatus.INCORRECT, res.status)
            } else {
                assertTrue(res.isCorrect)
                assertEquals(ProblemCompletionStatus.CORRECT, res.status)
            }
            if (idx == day1Problems.lastIndex) {
                assertTrue(res.completedDailySet)
                assertTrue(res.streakIncremented)
                assertEquals(1, res.updatedStreak.currentStreak)
                assertEquals(1, res.updatedStreak.bestStreak)
                assertTrue(res.updatedStreak.isCompletedToday)
            }
        }

        // Day 2 consecutive completion increments streak to 2
        val day2Problems = CurriculumRepository.generateDailyProblems(MathTier.GRADE_6_CCSSM, day2)
        mathProblemRepository.saveDailyProblems(day2, day2Problems)
        day2Problems.forEachIndexed { idx, problem ->
            val res = mathProblemRepository.submitProblemAttempt(
                problem = problem,
                epochDay = day2,
                problemIndex = idx,
                userAnswer = problem.correctAnswer
            )
            if (idx == day2Problems.lastIndex) {
                assertTrue(res.streakIncremented)
                assertEquals(2, res.updatedStreak.currentStreak)
                assertEquals(2, res.updatedStreak.bestStreak)
            }
        }

        // Skipping day 3 resets active currentStreak to 0 on day 4 initialization, preserving bestStreak = 2
        mathProblemRepository.ensureStreakInitialized(day4)
        val beforeDay4 = mathProblemRepository.getStreakStatus(day4)
        assertEquals(0, beforeDay4.currentStreak)
        assertEquals(2, beforeDay4.bestStreak)
        assertFalse(beforeDay4.isCompletedToday)

        val day4Problems = CurriculumRepository.generateDailyProblems(MathTier.GRADE_6_CCSSM, day4)
        mathProblemRepository.saveDailyProblems(day4, day4Problems)
        day4Problems.forEachIndexed { idx, problem ->
            val res = mathProblemRepository.submitProblemAttempt(
                problem = problem,
                epochDay = day4,
                problemIndex = idx,
                userAnswer = problem.correctAnswer
            )
            if (idx == day4Problems.lastIndex) {
                assertTrue(res.streakIncremented)
                assertEquals(1, res.updatedStreak.currentStreak)
                assertEquals(2, res.updatedStreak.bestStreak)
            }
        }
    }

    @Test
    fun lessonProgressEntityAndDaoTrackModulesAndOfflineState() = runTest {
        val day1 = 20510L
        repository.ensureInitialized(day1)

        val expectedModuleCount = LessonCatalog.allModuleEntries().size
        val dao = db.lessonProgressDao()

        val initialModules = dao.observeAllModules().first()
        assertEquals(expectedModuleCount, initialModules.size)
        assertEquals(expectedModuleCount, dao.observeOfflineAvailableCount().first())
        assertEquals(0, dao.observeCompletedModuleCount().first())
        assertEquals(0, dao.observePendingSyncCount().first())
        assertTrue(initialModules.all { it.isOfflineAvailable && it.parsedOfflineStatus() == ModuleOfflineStatus.OFFLINE_READY })
        assertTrue(initialModules.all { !it.isCompleted && it.parsedStatus() == LessonModuleStatus.NOT_STARTED })

        // Open Tier 1 lesson and update interactive slider + checkpoint state
        val lesson1 = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        repository.markLessonOpened(day1, lesson1, HighSchoolTrack.CCSSM_TRADITIONAL)

        val afterOpen = dao.observeModule(lesson1.id).first()!!
        assertEquals(LessonModuleStatus.IN_PROGRESS, afterOpen.parsedStatus())
        assertEquals(day1, afterOpen.lastOpenedEpochDay)
        assertFalse(afterOpen.isCompleted)

        repository.updateLessonInteraction(
            lesson = lesson1,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            param1 = 2.25f,
            param2 = -1.5f,
            selectedCheckOptionIndex = lesson1.checkCorrectIndex,
            checkpointPassed = true
        )

        val afterInteract = dao.getModule(lesson1.id)!!
        assertEquals(2.25f, afterInteract.savedParam1!!, 0.001f)
        assertEquals(-1.5f, afterInteract.savedParam2!!, 0.001f)
        assertEquals(lesson1.checkCorrectIndex, afterInteract.selectedCheckOptionIndex)
        assertTrue(afterInteract.checkpointAttempted)
        assertTrue(afterInteract.checkpointPassed)
        assertTrue(afterInteract.needsSync)
        assertEquals(ModuleOfflineStatus.PENDING_SYNC, afterInteract.parsedOfflineStatus())
        assertEquals(1, dao.observePendingSyncCount().first())

        // Complete the module and verify counts and IB track module separation
        repository.markLessonCompleted(day1, lesson1, HighSchoolTrack.CCSSM_TRADITIONAL, markDailySession = true)
        val afterComplete = dao.getModule(lesson1.id)!!
        assertTrue(afterComplete.isCompleted)
        assertEquals(LessonModuleStatus.COMPLETED, afterComplete.parsedStatus())
        assertEquals(1, afterComplete.completionCount)
        assertEquals(day1, afterComplete.completedEpochDay)
        assertNotNull(afterComplete.completedAtMillis)
        assertEquals(1, dao.observeCompletedModuleCount().first())

        val daySession = db.dailySessionDao().getSession(day1)!!
        assertTrue(daySession.lessonCompleted)

        // Verify IB Grade 9 module is tracked distinctly from CCSSM Grade 9 module
        val ibGrade9 = LessonCatalog.lessonForTier(MathTier.GRADE_9_HS, HighSchoolTrack.IB_MATHEMATICS)
        val ccssmGrade9 = LessonCatalog.lessonForTier(MathTier.GRADE_9_HS, HighSchoolTrack.CCSSM_TRADITIONAL)
        repository.markLessonCompleted(day1, ibGrade9, HighSchoolTrack.IB_MATHEMATICS, markDailySession = false)
        assertTrue(dao.getModule(ibGrade9.id)!!.isCompleted)
        assertFalse(dao.getModule(ccssmGrade9.id)!!.isCompleted)
        assertEquals(2, dao.observeModulesForTier(MathTier.GRADE_9_HS.level).first().size)

        // Toggle offline availability and mark pending changes synced
        repository.setModuleOfflineAvailability(lesson1.id, available = false)
        val uncached = dao.getModule(lesson1.id)!!
        assertFalse(uncached.isOfflineAvailable)
        assertEquals(ModuleOfflineStatus.NOT_CACHED, uncached.parsedOfflineStatus())
        assertEquals(expectedModuleCount - 1, dao.observeOfflineAvailableCount().first())

        repository.setModuleOfflineAvailability(lesson1.id, available = true)
        assertEquals(ModuleOfflineStatus.PENDING_SYNC, dao.getModule(lesson1.id)!!.parsedOfflineStatus())

        repository.markPendingModuleChangesSynced()
        assertEquals(0, dao.observePendingSyncCount().first())
        val synced = dao.getModule(lesson1.id)!!
        assertFalse(synced.needsSync)
        assertEquals(ModuleOfflineStatus.SYNCED, synced.parsedOfflineStatus())
        assertNotNull(synced.lastSyncedAtMillis)
    }

    @Test
    fun lessonEntityAndDaoTrackProgressTitleCategoryAndCompletionStatusOffline() = runTest {
        val day = 20520L
        repository.ensureInitialized(day)

        val lessonDao = db.lessonDao()
        val allLessons = lessonDao.observeAllLessons().first()
        assertEquals(LessonCatalog.allModuleEntries().size, allLessons.size)
        assertTrue(allLessons.all { it.isOfflineCached })
        assertTrue(allLessons.all { it.parsedCompletionStatus() == LessonCompletionStatus.NOT_STARTED })
        assertTrue(allLessons.all { it.progress == 0f && it.progressPercent == 0 })

        // Query by category
        val middleCategory = Lesson.categoryFor(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val middleLessons = lessonDao.observeLessonsByCategory(middleCategory).first()
        assertEquals(3, middleLessons.size)
        assertTrue(middleLessons.all { it.category == middleCategory })

        val lesson1 = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val initialEntity = lessonDao.getLessonById(lesson1.id)!!
        assertEquals(lesson1.title, initialEntity.lessonTitle)
        assertEquals(middleCategory, initialEntity.category)

        // Opening sets 25% IN_PROGRESS
        repository.markLessonOpened(day, lesson1, HighSchoolTrack.CCSSM_TRADITIONAL)
        val opened = lessonDao.getLessonById(lesson1.id)!!
        assertEquals(0.25f, opened.progress, 0.001f)
        assertEquals(25, opened.progressPercent)
        assertEquals(LessonCompletionStatus.IN_PROGRESS, opened.parsedCompletionStatus())
        assertFalse(opened.isCompleted)

        // Passing checkpoint sets 75% IN_PROGRESS
        repository.updateLessonInteraction(
            lesson = lesson1,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            param1 = 1.5f,
            param2 = 2.0f,
            selectedCheckOptionIndex = lesson1.checkCorrectIndex,
            checkpointPassed = true
        )
        val interacted = lessonDao.getLessonById(lesson1.id)!!
        assertEquals(0.75f, interacted.progress, 0.001f)
        assertEquals(75, interacted.progressPercent)
        assertEquals(LessonCompletionStatus.IN_PROGRESS, interacted.parsedCompletionStatus())

        // Completing sets 100% COMPLETED
        repository.markLessonCompleted(day, lesson1, HighSchoolTrack.CCSSM_TRADITIONAL, markDailySession = true)
        val completed = lessonDao.getLessonById(lesson1.id)!!
        assertEquals(1.0f, completed.progress, 0.001f)
        assertEquals(100, completed.progressPercent)
        assertEquals(LessonCompletionStatus.COMPLETED, completed.parsedCompletionStatus())
        assertTrue(completed.isCompleted)
        assertNotNull(completed.completedAtMillis)
        assertEquals(1, lessonDao.observeCompletedLessonCount().first())

        // Offline cache status toggle
        repository.setModuleOfflineAvailability(lesson1.id, available = false)
        assertFalse(lessonDao.getLessonById(lesson1.id)!!.isOfflineCached)
        assertEquals(allLessons.size - 1, lessonDao.observeOfflineLessons().first().size)

        repository.setModuleOfflineAvailability(lesson1.id, available = true)
        assertTrue(lessonDao.getLessonById(lesson1.id)!!.isOfflineCached)
        assertEquals(allLessons.size, lessonDao.observeOfflineLessons().first().size)
    }

    @Test
    fun lessonRepositoryActsAsSingleSourceOfTruthForLessonData() = runTest {
        lessonRepository.ensureBundledLessonsSeeded(nowMillis = 1000L)

        val expectedCount = LessonCatalog.allModuleEntries().size
        assertEquals(expectedCount, lessonRepository.allLessonsFlow.first().size)
        assertEquals(expectedCount, lessonRepository.offlineLessonsFlow.first().size)
        assertEquals(0, lessonRepository.completedLessonCountFlow.first())
        assertEquals(0f, lessonRepository.averageProgressFlow.first(), 0.001f)

        val tier6 = MathTier.GRADE_11_HS
        val ibLesson = LessonCatalog.lessonForTier(tier6, HighSchoolTrack.IB_MATHEMATICS)
        val ibCategory = Lesson.categoryFor(tier6, HighSchoolTrack.IB_MATHEMATICS)
        assertEquals(3, lessonRepository.observeLessonsByCategory(ibCategory).first().size)

        // Open -> 25% IN_PROGRESS
        lessonRepository.markLessonOpened(ibLesson, HighSchoolTrack.IB_MATHEMATICS, nowMillis = 2000L)
        val opened = lessonRepository.observeLessonForTier(tier6, HighSchoolTrack.IB_MATHEMATICS).first()!!
        assertEquals(0.25f, opened.progress, 0.001f)
        assertEquals(LessonCompletionStatus.IN_PROGRESS, opened.parsedCompletionStatus())
        assertEquals(1, lessonRepository.observeLessonsByCompletionStatus(LessonCompletionStatus.IN_PROGRESS).first().size)

        // Interaction -> 75% IN_PROGRESS
        lessonRepository.recordLessonInteraction(
            lesson = ibLesson,
            track = HighSchoolTrack.IB_MATHEMATICS,
            param1 = 1.0f,
            param2 = 0.5f,
            selectedCheckOptionIndex = ibLesson.checkCorrectIndex,
            checkpointPassed = true,
            nowMillis = 3000L
        )
        assertEquals(75, lessonRepository.getLessonById(ibLesson.id)!!.progressPercent)

        // Complete -> 100% COMPLETED (never regresses even if lower progress update arrives)
        lessonRepository.markLessonCompleted(ibLesson, HighSchoolTrack.IB_MATHEMATICS, nowMillis = 4000L)
        lessonRepository.updateLessonProgress(ibLesson, HighSchoolTrack.IB_MATHEMATICS, progress = 0.4f, nowMillis = 5000L)
        val completed = lessonRepository.getLessonById(ibLesson.id)!!
        assertTrue(completed.isCompleted)
        assertEquals(100, completed.progressPercent)
        assertEquals(LessonCompletionStatus.COMPLETED, completed.parsedCompletionStatus())
        assertEquals(1, lessonRepository.completedLessonCountFlow.first())

        // Offline cache flag abstraction
        assertTrue(lessonRepository.setOfflineCacheStatus(ibLesson.id, isOfflineCached = false, nowMillis = 6000L))
        assertFalse(lessonRepository.getLessonById(ibLesson.id)!!.isOfflineCached)
        assertEquals(expectedCount - 1, lessonRepository.offlineLessonsFlow.first().size)
    }

    @Test
    fun standardQuickCheckPersistsThreeStepMasteryWithStepBackAndAdvancesLessonProgress() = runTest {
        val day = 20530L
        repository.ensureInitialized(day)

        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val standards = lesson.standardLessons
        assertEquals(5, standards.size)
        val firstStd = standards[0]

        // Wrong answer at 0/3 stays at 0/3 (min 0), increments variantOffset to 1, does not complete
        repository.recordStandardQuickCheck(
            epochDay = day,
            lesson = lesson,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            standardCode = firstStd.standardCode,
            selectedOptionIndex = 1,
            isCorrect = false
        )
        val afterFirstWrong = db.standardLessonProgressDao().getStandardProgress(lesson.id, firstStd.standardCode)!!
        assertEquals(1, afterFirstWrong.selectedOptionIndex)
        assertEquals(0, afterFirstWrong.masteryCount)
        assertEquals(1, afterFirstWrong.variantOffset)
        assertEquals(1, afterFirstWrong.attemptCount)
        assertEquals(false, afterFirstWrong.lastAttemptCorrect)
        assertFalse(afterFirstWrong.isCompleted)
        assertEquals(25, db.lessonDao().getLessonById(lesson.id)!!.progressPercent)

        // 1 correct -> masteryCount = 1 (still not completed!)
        val regCheck = firstStd.activeCheck(0, afterFirstWrong.variantOffset)
        repository.recordStandardQuickCheck(
            epochDay = day,
            lesson = lesson,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            standardCode = firstStd.standardCode,
            selectedOptionIndex = regCheck.correctIndex,
            isCorrect = true
        )
        val afterStep1 = db.standardLessonProgressDao().getStandardProgress(lesson.id, firstStd.standardCode)!!
        assertEquals(1, afterStep1.masteryCount)
        assertEquals(1, afterStep1.variantOffset)
        assertEquals(true, afterStep1.lastAttemptCorrect)
        assertFalse(afterStep1.isCompleted)
        // 25% + 75% * (1/15) = 30%
        assertEquals(30, db.lessonDao().getLessonById(lesson.id)!!.progressPercent)

        // Wrong answer at 1/3 subtracts 1 back to 0/3 and rotates variantOffset to 2
        repository.recordStandardQuickCheck(
            epochDay = day,
            lesson = lesson,
            track = HighSchoolTrack.CCSSM_TRADITIONAL,
            standardCode = firstStd.standardCode,
            selectedOptionIndex = 2,
            isCorrect = false
        )
        val afterStepBack = db.standardLessonProgressDao().getStandardProgress(lesson.id, firstStd.standardCode)!!
        assertEquals(0, afterStepBack.masteryCount)
        assertEquals(2, afterStepBack.variantOffset)
        assertFalse(afterStepBack.isCompleted)

        // Answering 3 escalating checks (Regular -> Increased -> Maximum) completes standards[0] and standards[1]
        for (i in 0..1) {
            val std = standards[i]
            for (step in 0..2) {
                val state = db.standardLessonProgressDao().getStandardProgress(lesson.id, std.standardCode)
                val check = std.activeCheck(state?.masteryCount ?: 0, state?.variantOffset ?: 0)
                repository.recordStandardQuickCheck(
                    epochDay = day,
                    lesson = lesson,
                    track = HighSchoolTrack.CCSSM_TRADITIONAL,
                    standardCode = std.standardCode,
                    selectedOptionIndex = check.correctIndex,
                    isCorrect = true
                )
            }
        }
        val afterTwo = db.lessonDao().getLessonById(lesson.id)!!
        // 6 of 15 mastery steps -> 25% + 75% * (6/15) = 55%
        assertEquals(55, afterTwo.progressPercent)
        assertEquals(LessonCompletionStatus.IN_PROGRESS, afterTwo.parsedCompletionStatus())
        assertEquals(2, db.standardLessonProgressDao().getStandardsForModule(lesson.id).count { it.isCompleted })
        assertEquals(3, db.standardLessonProgressDao().getStandardProgress(lesson.id, firstStd.standardCode)!!.masteryCount)

        // Passing remaining 3 standards (3 escalating checks each) completes the module
        // without the removed lesson checkpoint quiz.
        for (i in 2 until standards.size) {
            val std = standards[i]
            for (step in 0..2) {
                val check = std.activeCheck(step, 0)
                repository.recordStandardQuickCheck(
                    epochDay = day,
                    lesson = lesson,
                    track = HighSchoolTrack.CCSSM_TRADITIONAL,
                    standardCode = std.standardCode,
                    selectedOptionIndex = check.correctIndex,
                    isCorrect = true
                )
            }
        }

        val finalLesson = db.lessonDao().getLessonById(lesson.id)!!
        assertEquals(100, finalLesson.progressPercent)
        assertTrue(finalLesson.isCompleted)
        assertEquals(LessonCompletionStatus.COMPLETED, finalLesson.parsedCompletionStatus())
        assertTrue(db.lessonProgressDao().getModule(lesson.id)!!.isCompleted)
    }

    @Test
    fun migration10To11AddsMasteryColumnsAndBackfillsCompletedStandards() {
        val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
        sqliteDb.execSQL(
            """
            CREATE TABLE `standard_lesson_progress` (
                `moduleId` TEXT NOT NULL,
                `standardCode` TEXT NOT NULL,
                `tierLevel` INTEGER NOT NULL,
                `highSchoolTrack` TEXT NOT NULL,
                `selectedOptionIndex` INTEGER,
                `isCompleted` INTEGER NOT NULL,
                `completedAtMillis` INTEGER,
                `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`moduleId`, `standardCode`)
            )
            """.trimIndent()
        )
        sqliteDb.execSQL(
            "INSERT INTO `standard_lesson_progress` VALUES ('lesson_tier_1', '6.RP', 1, 'CCSSM_TRADITIONAL', 0, 1, 1000, 1000)"
        )
        sqliteDb.execSQL(
            "INSERT INTO `standard_lesson_progress` VALUES ('lesson_tier_1', '6.NS', 1, 'CCSSM_TRADITIONAL', 1, 0, NULL, 1000)"
        )

        val supportDb = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory()
            .let { sqliteDb }
        // Run exact SQL from MIGRATION_10_11
        supportDb.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `masteryCount` INTEGER NOT NULL DEFAULT 0")
        supportDb.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `variantOffset` INTEGER NOT NULL DEFAULT 0")
        supportDb.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `attemptCount` INTEGER NOT NULL DEFAULT 0")
        supportDb.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `lastAttemptCorrect` INTEGER")
        supportDb.execSQL("UPDATE `standard_lesson_progress` SET `masteryCount` = 3 WHERE `isCompleted` = 1")

        supportDb.rawQuery(
            "SELECT standardCode, masteryCount, variantOffset, attemptCount FROM standard_lesson_progress ORDER BY standardCode ASC",
            null
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("6.NS", cursor.getString(0))
            assertEquals(0, cursor.getInt(1))
            assertEquals(0, cursor.getInt(2))
            assertEquals(0, cursor.getInt(3))

            assertTrue(cursor.moveToNext())
            assertEquals("6.RP", cursor.getString(0))
            assertEquals(3, cursor.getInt(1))
            assertEquals(0, cursor.getInt(2))
            assertEquals(0, cursor.getInt(3))
        }
        sqliteDb.close()
    }

    @Test
    fun roomCachesAllMathLessonsAndStandardsForOfflineExecution() = runTest {
        val day = 20540L
        repository.ensureInitialized(day)

        val expectedEntries = LessonCatalog.allModuleEntries()
        val expectedStandardCount = expectedEntries.sumOf { (_, lesson) -> lesson.standardTopics.size }

        assertEquals(expectedEntries.size, lessonRepository.cachedLessonCountFlow.first())
        assertEquals(expectedStandardCount, lessonRepository.cachedStandardCountFlow.first())

        val cachedLessons = lessonRepository.cachedLessonsWithStandardsFlow.first()
        assertEquals(expectedEntries.size, cachedLessons.size)

        // Verify every cached lesson and standard reconstructs identically to the domain model
        expectedEntries.forEach { (track, original) ->
            val fromRoom = lessonRepository.getCachedLessonForTier(original.tier, track)
            assertEquals(original.id, fromRoom.id)
            assertEquals(original.title, fromRoom.title)
            assertEquals(original.subtitle, fromRoom.subtitle)
            assertEquals(original.intuition, fromRoom.intuition)
            assertEquals(original.keyFormula, fromRoom.keyFormula)
            assertEquals(original.engineeringNote, fromRoom.engineeringNote)
            assertEquals(original.visualType, fromRoom.visualType)
            assertEquals(original.workedExample, fromRoom.workedExample)
            assertEquals(original.checkQuestion, fromRoom.checkQuestion)
            assertEquals(original.checkOptions, fromRoom.checkOptions)
            assertEquals(original.checkCorrectIndex, fromRoom.checkCorrectIndex)
            assertEquals(original.standardTopics, fromRoom.standardTopics)
            assertEquals(original.standardLessons, fromRoom.standardLessons)
            assertEquals(original.theorySpec, fromRoom.theorySpec)
            assertTrue(fromRoom.theorySpec.formalTheory.isNotEmpty())
            assertTrue(fromRoom.theorySpec.nctmConceptBridge.isNotBlank())
            assertTrue(fromRoom.theorySpec.nctmRepresentations.isNotEmpty())
            assertTrue(fromRoom.theorySpec.nctmInquiryPrompts.isNotEmpty())
            assertTrue(fromRoom.theorySpec.amteProgressionLink.isNotBlank())
            assertTrue(fromRoom.theorySpec.amteMisconceptions.isNotEmpty())
        }

        // Verify individual standard lookup & reactive flow
        val tier1Lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val cachedStd = lessonRepository.getCachedStandard(tier1Lesson.id, "6.RP")
        assertNotNull(cachedStd)
        assertEquals("Ratios, Unit Rates & Percent Reasoning", cachedStd!!.title)
        assertTrue(cachedStd.realWorldApplication.isNotBlank())
        assertTrue(cachedStd.regularChecks.size >= 2)
        assertTrue(cachedStd.increasedChecks.size >= 2)
        assertTrue(cachedStd.maximumChecks.size >= 2)

        val observedStandards = lessonRepository.observeCachedStandardsForLesson(tier1Lesson.id).first()
        assertEquals(tier1Lesson.standardTopics.size, observedStandards.size)

        // Toggling offline cache availability updates both cached_lessons and cached_standards counts
        repository.setModuleOfflineAvailability(tier1Lesson.id, available = false)
        assertEquals(expectedEntries.size - 1, lessonRepository.cachedLessonCountFlow.first())
        assertEquals(
            expectedStandardCount - tier1Lesson.standardTopics.size,
            lessonRepository.cachedStandardCountFlow.first()
        )

        repository.setModuleOfflineAvailability(tier1Lesson.id, available = true)
        assertEquals(expectedEntries.size, lessonRepository.cachedLessonCountFlow.first())
        assertEquals(expectedStandardCount, lessonRepository.cachedStandardCountFlow.first())
    }

    @Test
    fun typeConverterRoundTripsComplexMathStringsInQuickChecks() {
        val converters = AxiomTypeConverters()
        val input = listOf(
            StandardQuickCheck(
                question = "Evaluate ∫₀² (3x² + 1) dx: what is [x³ + x]₀²?",
                options = listOf("10 : exact", "8 | approx", "Quote \"9\"", "Line\nBreak"),
                correctIndex = 0,
                explanation = "Substitute x = 2: 2³ + 2 = 10; subtract 0.\u001FEnd",
                difficulty = StandardCheckDifficulty.MAXIMUM
            )
        )
        val encoded = converters.fromStandardQuickCheckList(input)
        val decoded = converters.toStandardQuickCheckList(encoded)
        assertEquals(input, decoded)
    }

    @Test
    fun dailyProblemsAndPracticeModeAdvanceThreeStepStandardMastery() = runTest {
        val day = 20550L
        repository.ensureInitialized(day)

        val lesson1 = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)
        val stdRp = lesson1.standardLessons.first { it.standardCode == "6.RP" }
        val dailyProblems = db.mathProblemDao().getProblemsForDay(day).map { it.toDomain() }
        val rpDailyProblem = dailyProblems.first { it.topicTag.contains("[6.RP]") }
        openHowTosFor(rpDailyProblem)

        // Step 1 via Daily Problem (+1 -> 1/3)
        val dailyOutcome = repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = 0,
            problem = rpDailyProblem,
            userAnswer = rpDailyProblem.correctAnswer,
            isBonus = false
        )
        assertTrue(dailyOutcome.isCorrect)
        assertTrue("6.RP" in dailyOutcome.updatedStandardCodes)
        val afterDaily = db.standardLessonProgressDao().getStandardProgress(lesson1.id, "6.RP")!!
        assertEquals(1, afterDaily.masteryCount)
        assertFalse(afterDaily.isCompleted)

        // Step 2 via Practice Mode By-Standard Increased check (+1 -> 2/3)
        val incCheck = stdRp.activeCheck(afterDaily.masteryCount, afterDaily.variantOffset)
        assertEquals(StandardCheckDifficulty.INCREASED, incCheck.difficulty)
        assertTrue(
            repository.submitStandardPracticeCheck(
                epochDay = day,
                lesson = lesson1,
                track = HighSchoolTrack.CCSSM_TRADITIONAL,
                standardCode = "6.RP",
                check = incCheck,
                selectedOptionIndex = incCheck.correctIndex
            )
        )
        val afterStep2 = db.standardLessonProgressDao().getStandardProgress(lesson1.id, "6.RP")!!
        assertEquals(2, afterStep2.masteryCount)
        assertFalse(afterStep2.isCompleted)

        // Wrong answer at Step 3 steps back -1 to 1/3 and increments variantOffset
        val maxCheck = stdRp.activeCheck(afterStep2.masteryCount, afterStep2.variantOffset)
        val wrongIdx = (maxCheck.correctIndex + 1) % maxCheck.options.size
        assertFalse(
            repository.submitStandardPracticeCheck(
                epochDay = day,
                lesson = lesson1,
                track = HighSchoolTrack.CCSSM_TRADITIONAL,
                standardCode = "6.RP",
                check = maxCheck,
                selectedOptionIndex = wrongIdx
            )
        )
        val afterWrong = db.standardLessonProgressDao().getStandardProgress(lesson1.id, "6.RP")!!
        assertEquals(1, afterWrong.masteryCount)
        assertEquals(1, afterWrong.variantOffset)
        assertFalse(afterWrong.isCompleted)

        // Complete steps 2 and 3 to finish 6.RP (3/3)
        val incRetry = stdRp.activeCheck(afterWrong.masteryCount, afterWrong.variantOffset)
        assertTrue(
            repository.submitStandardPracticeCheck(
                epochDay = day,
                lesson = lesson1,
                track = HighSchoolTrack.CCSSM_TRADITIONAL,
                standardCode = "6.RP",
                check = incRetry,
                selectedOptionIndex = incRetry.correctIndex
            )
        )
        val maxRetry = stdRp.activeCheck(2, afterWrong.variantOffset)
        assertTrue(
            repository.submitStandardPracticeCheck(
                epochDay = day,
                lesson = lesson1,
                track = HighSchoolTrack.CCSSM_TRADITIONAL,
                standardCode = "6.RP",
                check = maxRetry,
                selectedOptionIndex = maxRetry.correctIndex
            )
        )
        val completedStd = db.standardLessonProgressDao().getStandardProgress(lesson1.id, "6.RP")!!
        assertEquals(3, completedStd.masteryCount)
        assertTrue(completedStd.isCompleted)
    }

    @Test
    fun migration11To12And12To13CreateAndExtendCachedStandards() {
        val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
        sqliteDb.execSQL("PRAGMA foreign_keys = ON")

        // Run exact SQL statements from AppDatabase.MIGRATION_11_12
        sqliteDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_lessons` (
                `id` TEXT NOT NULL,
                `tierLevel` INTEGER NOT NULL,
                `highSchoolTrack` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `subtitle` TEXT NOT NULL,
                `intuition` TEXT NOT NULL,
                `keyFormula` TEXT NOT NULL,
                `engineeringNote` TEXT NOT NULL,
                `visualType` TEXT NOT NULL,
                `param1Label` TEXT NOT NULL,
                `param1Min` REAL NOT NULL,
                `param1Max` REAL NOT NULL,
                `param1Default` REAL NOT NULL,
                `param1Unit` TEXT NOT NULL,
                `param2Label` TEXT NOT NULL,
                `param2Min` REAL NOT NULL,
                `param2Max` REAL NOT NULL,
                `param2Default` REAL NOT NULL,
                `param2Unit` TEXT NOT NULL,
                `exampleProblem` TEXT NOT NULL,
                `exampleSteps` TEXT NOT NULL,
                `exampleConclusion` TEXT NOT NULL,
                `checkQuestion` TEXT NOT NULL,
                `checkOptions` TEXT NOT NULL,
                `checkCorrectIndex` INTEGER NOT NULL,
                `checkExplanation` TEXT NOT NULL,
                `standardBadge` TEXT NOT NULL,
                `isCachedOffline` INTEGER NOT NULL,
                `cacheVersion` INTEGER NOT NULL,
                `cachedAtMillis` INTEGER NOT NULL,
                `lastVerifiedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_lessons_tierLevel_highSchoolTrack` ON `cached_lessons` (`tierLevel`, `highSchoolTrack`)")
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_lessons_isCachedOffline` ON `cached_lessons` (`isCachedOffline`)")
        sqliteDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_standards` (
                `lessonId` TEXT NOT NULL,
                `standardCode` TEXT NOT NULL,
                `orderIndex` INTEGER NOT NULL,
                `tierLevel` INTEGER NOT NULL,
                `highSchoolTrack` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `summary` TEXT NOT NULL,
                `keyFormula` TEXT NOT NULL,
                `exampleProblem` TEXT NOT NULL,
                `exampleSteps` TEXT NOT NULL,
                `exampleConclusion` TEXT NOT NULL,
                `regularChecks` TEXT NOT NULL,
                `increasedChecks` TEXT NOT NULL,
                `maximumChecks` TEXT NOT NULL,
                `isCachedOffline` INTEGER NOT NULL,
                `cachedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`lessonId`, `standardCode`),
                FOREIGN KEY(`lessonId`) REFERENCES `cached_lessons`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_lessonId` ON `cached_standards` (`lessonId`)")
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_tierLevel_highSchoolTrack` ON `cached_standards` (`tierLevel`, `highSchoolTrack`)")
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_standardCode` ON `cached_standards` (`standardCode`)")
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_isCachedOffline` ON `cached_standards` (`isCachedOffline`)")

        // Run exact SQL from MIGRATION_12_13
        sqliteDb.execSQL("ALTER TABLE `cached_standards` ADD COLUMN `realWorldApplication` TEXT NOT NULL DEFAULT ''")

        // Run exact SQL from MIGRATION_13_14
        sqliteDb.execSQL("ALTER TABLE `cached_lessons` ADD COLUMN `theorySpec` TEXT NOT NULL DEFAULT ''")
        sqliteDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_foundations` (
                `id` TEXT NOT NULL,
                `orderIndex` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `subtitle` TEXT NOT NULL,
                `standardTag` TEXT NOT NULL,
                `coreFormulaBanner` TEXT NOT NULL,
                `intuition` TEXT NOT NULL,
                `axiomsAndTheorems` TEXT NOT NULL,
                `nctmConceptBridge` TEXT NOT NULL,
                `nctmRepresentations` TEXT NOT NULL,
                `nctmInquiryPrompts` TEXT NOT NULL,
                `amteProgressionLink` TEXT NOT NULL,
                `amteMisconceptions` TEXT NOT NULL,
                `exampleProblem` TEXT NOT NULL,
                `exampleSteps` TEXT NOT NULL,
                `exampleConclusion` TEXT NOT NULL,
                `realWorldConnection` TEXT NOT NULL,
                `isReviewed` INTEGER NOT NULL,
                `reviewedAtMillis` INTEGER,
                `cacheVersion` INTEGER NOT NULL,
                `cachedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_foundations_orderIndex` ON `cached_foundations` (`orderIndex`)")
        sqliteDb.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_foundations_isReviewed` ON `cached_foundations` (`isReviewed`)")

        sqliteDb.rawQuery("PRAGMA table_info(`cached_standards`)", null).use { cursor ->
            val columns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                columns.add(cursor.getString(1))
            }
            assertTrue("realWorldApplication" in columns)
        }
        sqliteDb.rawQuery("PRAGMA table_info(`cached_lessons`)", null).use { cursor ->
            val columns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                columns.add(cursor.getString(1))
            }
            assertTrue("theorySpec" in columns)
        }
        sqliteDb.rawQuery("PRAGMA table_info(`cached_foundations`)", null).use { cursor ->
            val columns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                columns.add(cursor.getString(1))
            }
            assertTrue("axiomsAndTheorems" in columns)
            assertTrue("amteMisconceptions" in columns)
            assertTrue("isReviewed" in columns)
        }
        sqliteDb.close()
    }

    @Test
    fun typeConverterRoundTripsPedagogicalTheorySpecWithSpecialDelimiters() {
        val converters = AxiomTypeConverters()
        val spec = PedagogicalTheorySpec(
            formalTheory = listOf("Axiom 1: a(b+c) = ab + ac", "Axiom 2: 0 ≠ 1 | colons:ok"),
            nctmConceptBridge = "Bridge conceptual area model\nwith procedural factoring.",
            nctmRepresentations = listOf("Area grid", "Number line\u001Funit"),
            nctmInquiryPrompts = listOf("Why is 1/0 undefined?"),
            amteProgressionLink = "Grades 6–8 → High School → University",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "(a+b)² = a² + b²",
                    whyItHappens = "Distributive overgeneralization",
                    correctionStrategy = "Verify with 3 and 4: 49 ≠ 25"
                )
            )
        )
        val encoded = converters.fromPedagogicalTheorySpec(spec)
        val decoded = converters.toPedagogicalTheorySpec(encoded)
        assertEquals(spec, decoded)
    }

    @Test
    fun roomCachesFoundationalLessonsAndPersistsReviewStatusOffline() = runTest {
        val day = 20560L
        repository.ensureInitialized(day)

        val cached = lessonRepository.cachedFoundationsFlow.first()
        assertEquals(FoundationalLessonsCatalog.modules.size, cached.size)
        assertEquals(0, lessonRepository.reviewedFoundationCountFlow.first())
        assertTrue(cached.all { !it.isReviewed })

        val first = FoundationalLessonsCatalog.modules.first()
        assertEquals(first, cached.first())

        repository.markFoundationReviewed(first.id)
        val updated = lessonRepository.cachedFoundationsFlow.first()
        assertTrue(updated.first().isReviewed)
        assertEquals(1, lessonRepository.reviewedFoundationCountFlow.first())

        // Force refreshing lesson cache preserves reviewed state on foundational lessons
        repository.refreshOfflineLessonCache(forceRefresh = true)
        val afterRefresh = lessonRepository.getCachedFoundation(first.id)!!
        assertTrue(afterRefresh.isReviewed)
    }

    @Test
    fun dailySubmissionRequiresHowToLessonBeforeAnswering() = runTest {
        val day = 20600L
        repository.ensureInitialized(day)

        val track = HighSchoolTrack.CCSSM_TRADITIONAL
        val lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, track)
        val problem = CurriculumRepository.generateProblemVariant(
            tier = MathTier.GRADE_6_CCSSM,
            variantIndex = 0,
            seed = day,
            highSchoolTrack = track
        )
        val required = StandardChecklistTracker.matchingStandardsForProblem(problem, track)
        assertTrue(required.isNotEmpty())

        val blocked = repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = 0,
            problem = problem,
            userAnswer = problem.correctAnswer,
            isBonus = false
        )
        assertEquals(required.map { it.code }, blocked.unreadHowToStandardCodes)
        assertFalse(blocked.isCorrect)
        assertTrue(db.problemAttemptDao().observeDailyAttemptsForDay(day).first().isEmpty())

        required.forEach { topic ->
            repository.markStandardHowToOpened(
                lesson = lesson,
                track = track,
                standardCode = topic.code,
                nowMillis = 1L
            )
            val row = db.standardLessonProgressDao().getStandardProgress(lesson.id, topic.code)!!
            assertEquals(1L, row.howToOpenedAtMillis)
        }

        val allowed = repository.submitProblemAnswer(
            epochDay = day,
            problemIndex = 0,
            problem = problem,
            userAnswer = problem.correctAnswer,
            isBonus = false
        )
        assertTrue(allowed.unreadHowToStandardCodes.isEmpty())
        assertTrue(allowed.isCorrect)
        assertEquals(1, db.problemAttemptDao().observeDailyAttemptsForDay(day).first().size)
    }

    @Test
    fun migration14To15AddsHowToOpenedColumn() {
        val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
        sqliteDb.execSQL(
            """
            CREATE TABLE `standard_lesson_progress` (
                `moduleId` TEXT NOT NULL,
                `standardCode` TEXT NOT NULL,
                `tierLevel` INTEGER NOT NULL,
                `highSchoolTrack` TEXT NOT NULL,
                `selectedOptionIndex` INTEGER,
                `masteryCount` INTEGER NOT NULL,
                `variantOffset` INTEGER NOT NULL,
                `attemptCount` INTEGER NOT NULL,
                `lastAttemptCorrect` INTEGER,
                `isCompleted` INTEGER NOT NULL,
                `completedAtMillis` INTEGER,
                `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`moduleId`, `standardCode`)
            )
            """.trimIndent()
        )
        sqliteDb.execSQL(
            "INSERT INTO `standard_lesson_progress` VALUES ('lesson_tier_1', '6.RP', 1, 'CCSSM_TRADITIONAL', 0, 1, 0, 1, 1, 0, NULL, 1000)"
        )
        sqliteDb.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `howToOpenedAtMillis` INTEGER")
        sqliteDb.rawQuery(
            "SELECT howToOpenedAtMillis FROM standard_lesson_progress WHERE standardCode = '6.RP'",
            null
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
        }
        sqliteDb.close()
    }
}
