package com.example

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AnswerKindEventEntity
import com.example.data.local.AppDatabase
import com.example.data.local.MisconceptionEventEntity
import com.example.data.local.PlacementStatus
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StreakEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.mastery.MasteryStage
import com.example.domain.model.HighSchoolTrack
import com.example.ui.screens.ResetFlow
import com.example.ui.screens.ResetFlowScreen
import com.example.ui.screens.ResetSummary
import com.example.ui.theme.AxiomTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ResetFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var cancels = 0
    private var resets = 0

    private fun show(countdown: Int = 0) {
        rule.setContent {
            AxiomTheme {
                ResetFlowScreen(
                    summary = ResetSummary(standardsStarted = 12, standardsMastered = 4, answers = 300, currentStreak = 9),
                    onCancel = { cancels++ },
                    onConfirmReset = { resets++ },
                    countdownSeconds = countdown
                )
            }
        }
        rule.waitForIdle()
    }

    private fun next() {
        rule.onNodeWithTag("reset_continue").performScrollTo().performClick()
        rule.waitForIdle()
    }

    @Test
    fun fullFlowNeedsThreeScreensTheExactWordAndTheCountdown() {
        show(countdown = 3)
        rule.onNodeWithTag("reset_step_1").assertExists()
        next()
        rule.onNodeWithTag("reset_step_2").assertExists()
        rule.onNodeWithTag("reset_summary").assertExists()
        // Take manual control of time before the countdown starts on the last step.
        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("reset_continue").performScrollTo().performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithTag("reset_step_3").assertExists()
        rule.onNodeWithTag("reset_type_field").performTextInput("RESET")
        rule.mainClock.advanceTimeBy(1_000)
        rule.onNodeWithTag("reset_confirm").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("reset_countdown").assertExists()
        rule.mainClock.advanceTimeBy(3_500)
        rule.onNodeWithTag("reset_confirm").performScrollTo().assertIsEnabled().performClick()
        rule.mainClock.advanceTimeBy(100)
        // A double tap cannot reset twice.
        rule.onNodeWithTag("reset_confirm").performClick()
        rule.mainClock.advanceTimeBy(100)
        assertEquals(1, resets)
        assertEquals(0, cancels)
    }

    @Test
    fun wrongOrLowercaseWordNeverEnablesTheEraseButton() {
        show(countdown = 0)
        next(); next()
        listOf("reset", "Reset", "RESET ", " RESET", "RESETT", "").forEach { word ->
            assertFalse(word, ResetFlow.canConfirm(word, 0))
        }
        rule.onNodeWithTag("reset_type_field").performTextInput("reset")
        rule.waitForIdle()
        rule.onNodeWithTag("reset_confirm").performScrollTo().assertIsNotEnabled().performClick()
        rule.waitForIdle()
        assertEquals(0, resets)
        assertTrue(ResetFlow.canConfirm("RESET", 0))
        assertFalse(ResetFlow.canConfirm("RESET", 1))
    }

    @Test
    fun cancelOnAnyScreenLeavesWithoutResetting() {
        show()
        rule.onNodeWithTag("reset_cancel").performScrollTo().performClick()
        next()
        rule.onNodeWithTag("reset_cancel").performScrollTo().performClick()
        next()
        rule.onNodeWithTag("reset_cancel").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals(3, cancels)
        assertEquals(0, resets)
    }

    @Test
    fun systemBackCancelsTheFlow() {
        show()
        next()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(1, cancels)
        assertEquals(0, resets)
    }

    @Test
    fun resetWipesEveryLearnerTableAndPreferenceButKeepsTheTheme() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        val prefs = UserPreferencesRepository(context)
        try {
            val repo = MathProgressRepository(db, prefs)
            val today = 20_000L
            repo.ensureInitialized(today)
            val mastery = repo.masteryRepository
            mastery.applyPlacementCredit(listOf("6.G.A.1", "6.RP.A.1"))
            db.statsDao().insertMisconceptionEvent(MisconceptionEventEntity(standardCode = "6.G.A.1", subSkillId = "s", misconceptionId = "m", epochDay = today, timestampMillis = 1))
            db.statsDao().insertAnswerKindEvent(AnswerKindEventEntity(standardCode = "6.G.A.1", conceptual = true, isCorrect = true, source = "placement", epochDay = today, timestampMillis = 1))
            db.problemAttemptDao().upsertAttempt(
                ProblemAttemptEntity(
                    attemptKey = "a", epochDay = today, problemIndex = 0, problemId = "p", tierLevel = 1, topicTag = "t", prompt = "q",
                    formulaDisplay = "", userAnswer = "x", correctAnswer = "y", isCorrect = true, isBonus = false, timestampMillis = 1
                )
            )
            db.streakDao().upsertStreak(StreakEntity(currentStreak = 9, bestStreak = 12, lastCompletedEpochDay = today, totalDaysCompleted = 30))
            prefs.setThemeMode(ThemeMode.DARK)
            prefs.setPlacementStatus(PlacementStatus.COMPLETED)
            prefs.setCurrentTierLevel(3)
            prefs.updateStreak(9, 12, today)
            prefs.setReminderSettings(true, 7, 30)
            prefs.setHighSchoolTrack(HighSchoolTrack.entries.last())
            prefs.markLessonShown("lesson-x")

            repo.resetAllProgress(today)

            assertTrue(db.masteryDao().getStandardProgress().all { it.stage == MasteryStage.NOT_STARTED.name })
            assertTrue(mastery.snapshot().values.all { it.stage == MasteryStage.NOT_STARTED && it.subSkillProgress.values.none { s -> s.attemptCount > 0 } })
            assertTrue(db.statsDao().topMisconceptions(0, 10).isEmpty())
            assertTrue(db.statsDao().kindAccuracy(0).isEmpty())
            assertTrue(db.statsDao().dailyTotals(0).isEmpty())
            val streak = db.streakDao().getStreak()
            assertTrue(streak == null || (streak.currentStreak == 0 && streak.bestStreak == 0 && streak.totalDaysCompleted == 0))
            val p = prefs.getSnapshot()
            assertEquals(ThemeMode.DARK, p.themeMode)
            assertEquals(PlacementStatus.NONE, p.placementStatus)
            assertEquals(1, p.currentTierLevel)
            assertEquals(0, p.currentStreak)
            assertEquals(0, p.bestStreak)
            assertFalse(p.remindersEnabled)
            assertEquals(HighSchoolTrack.CCSSM_TRADITIONAL, p.highSchoolTrack)
            assertEquals("", p.lastLessonKey)
        } finally {
            db.close()
            prefs.resetAllLearnerData()
            prefs.setThemeMode(ThemeMode.SYSTEM)
        }
    }
}
