package com.example.course

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.MainActivity
import com.example.course.data.CoursePreferences
import com.example.course.domain.MisconceptionRule
import com.example.course.domain.StepType
import com.example.course.ui.CourseViewModel
import com.example.course.ui.CourseViewModel.Target
import com.example.course.ui.ItemUi
import com.example.data.local.AppDatabase
import com.example.data.local.PlacementStatus
import com.example.data.local.UserPreferencesRepository
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * The 8.0 pilot through the real MainActivity, Hilt graph, Room database and DataStore: the chooser on every
 * open, both paths, the check with its no-leak rules, misconception feedback, and the upgrade notice.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class CourseUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val rule = createEmptyComposeRule()

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        hiltRule.inject()
        CoursePilot.enabled = true
    }

    @After
    fun wipe() = runBlocking {
        scenario?.close()
        val f = AppDatabase::class.java.getDeclaredField("INSTANCE").apply { isAccessible = true }
        (f.get(null) as? AppDatabase)?.close()
        f.set(null, null)
        ctx.deleteDatabase(AppDatabase.DATABASE_NAME)
        UserPreferencesRepository(ctx).resetAllLearnerData()
        UserPreferencesRepository(ctx).setThemeMode(ThemeMode.SYSTEM)
        CoursePreferences(ctx).setUpgradeResolved(false)
        File(ctx.filesDir, "phet").deleteRecursively()
        Unit
    }

    private fun launch() { scenario = ActivityScenario.launch(MainActivity::class.java) }

    private fun relaunch() { scenario?.close(); launch() }

    private fun vm(): CourseViewModel {
        var out: CourseViewModel? = null
        scenario!!.onActivity { out = ViewModelProvider(it)[CourseViewModel::class.java] }
        return out!!
    }

    private fun exists(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(tag: String) {
        try {
            rule.waitUntil(timeoutMillis = 15_000) { exists(tag) }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("'$tag' never appeared. Screen:\n" + rule.onRoot().printToString(40), e)
        }
    }

    private fun tap(tag: String) {
        waitFor(tag)
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.onNodeWithTag(tag).performClick()
        rule.waitForIdle()
    }

    private fun currentCheckItem(): ItemUi {
        rule.waitUntil(10_000) { vm().lesson.value?.check?.current != null }
        return vm().lesson.value!!.check!!.current!!
    }

    /** Nothing that depends on the answer is on screen before Check. */
    private fun assertNothingLeaksBeforeSubmit(ui: ItemUi) {
        listOf("item_answer", "hint_bottom_out", "worked_steps", "misconception_feedback", "item_explanation", "item_result", "eedi_credit")
            .forEach { assertFalse("$it visible before submit on ${ui.item.key}", exists(it)) }
        if (ui.item.type == StepType.TEXT_BOX) {
            // Every text inside the question card except its "Question k of 5" header.
            val card = rule.onNodeWithTag("item_card", useUnmergedTree = true).fetchSemanticsNode()
            val texts = mutableListOf<String>()
            fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
                if (n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == "item_header") return
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.forEach { texts += it.text }
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.let { texts += it }
                n.children.forEach(::walk)
            }
            walk(card)
            val screen = texts.joinToString("\n")
            assertTrue("question text missing from card", screen.contains(ui.item.prompt))
            ui.item.answers.forEach { a ->
                val given = Regex("""(?<![\d.])${Regex.escape(a)}(?![\d.])""")
                if (!given.containsMatchIn(ui.item.prompt)) assertFalse("answer $a on screen before submit for ${ui.item.key}:\n$screen", given.containsMatchIn(screen))
            }
        }
    }

    private fun answerCorrectly(ui: ItemUi, target: Target) {
        val item = ui.item
        when (item.type) {
            StepType.TEXT_BOX -> rule.runOnIdle { vm().type(target, item.key, item.answers.first()) }
            StepType.MULTIPLE_CHOICE -> tap("choice_${item.choices.indexOf(item.answers.first())}")
            StepType.MULTIPLE_SELECT -> item.answers.forEach { tap("choice_${item.choices.indexOf(it)}") }
        }
        tap("item_check")
        waitFor("verdict_correct")
        waitFor("item_answer")
    }

    private fun startLesson(path: String) {
        waitFor("course_today")
        tap("upnext_start_lesson")
        waitFor("path_chooser")
        tap("path_$path")
        tap("path_start")
        waitFor("lesson_player")
    }

    private fun goToCheck() {
        while (!exists("section_check")) tap("section_next")
    }

    @Test
    fun freshInstallHasNoNoticeAndTheShortLessonRunsEndToEnd() {
        launch()
        waitFor("course_today")
        assertFalse(exists("upgrade_notice"))
        tap("upnext_start_lesson")
        waitFor("path_chooser")
        rule.onNodeWithTag("path_short").assertIsSelected()
        tap("path_start")
        rule.onNodeWithTag("section_counter").assertTextContains("Part 1 of 4")
        waitFor("figure_tiling")
        // The tiling definition is revealed only after a pick.
        assertTrue(rule.onAllNodesWithText("Pattern D is not, because it has gaps", substring = true).fetchSemanticsNodes().isEmpty())
        tap("pick_choice_D")
        waitFor("pick_feedback")
        assertTrue(rule.onAllNodesWithText("Pattern D is not, because it has gaps", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertFalse("no explore on the short path", exists("jsx_block") || exists("phet_card"))

        tap("section_next"); waitFor("key_idea"); waitFor("rules"); waitFor("glossary"); waitFor("figure_glossary-area")
        tap("section_next"); waitFor("section_check")
        rule.onNodeWithTag("section_next").assertIsNotEnabled()

        repeat(5) { i ->
            val ui = currentCheckItem()
            waitFor("item_prompt")
            assertNothingLeaksBeforeSubmit(ui)
            if (i == 0) {
                // Open every pre-submit hint: the bottom-out hint must stay locked.
                while (exists("item_hint")) tap("item_hint")
                assertNothingLeaksBeforeSubmit(ui)
                waitFor("hint_note")
            }
            answerCorrectly(currentCheckItem(), Target.LESSON_CHECK)
            if (ui.item.workedSteps.isNotEmpty()) waitFor("worked_steps")
            if (ui.item.hints.isNotEmpty()) {
                // After a correct answer the hints are folded away, and open on request.
                waitFor("hints_toggle")
                assertFalse(exists("hint_bottom_out"))
                assertFalse(exists("hints_after_check"))
                tap("hints_toggle")
                waitFor("hints_after_check")
                if (ui.item.hints.any { it.bottomOut }) waitFor("hint_bottom_out")
            }
            tap("check_next")
        }
        waitFor("check_done")
        rule.onNodeWithTag("section_next").assertIsEnabled()
        tap("section_next")
        rule.onNodeWithTag("section_counter").assertTextContains("Part 4 of 4")
        tap("section_next")
        waitFor("lesson_done")
        tap("lesson_done_button")
        waitFor("course_today")
        waitFor("upnext_test_6.1.1")

        // The chooser comes back every time, with last time's path picked.
        tap("tab_lessons")
        waitFor("lesson_status_6.1.1")
        rule.onNodeWithTag("lesson_status_6.1.1").assertTextContains("Done · last time: Short")
        tap("open_lesson_6.1.1")
        waitFor("path_chooser")
        rule.onNodeWithTag("path_short").assertIsSelected()
        tap("path_full"); tap("path_start")
        rule.onNodeWithTag("section_counter").assertTextContains("Part 1 of 6")
    }

    @Test
    fun fullPathHasTheHandsOnActivityAndNothingDownloadsUntilAsked() {
        launch()
        startLesson("full")
        rule.onNodeWithTag("section_counter").assertTextContains("Part 1 of 6")
        tap("section_next")
        waitFor("section_explore")
        waitFor("jsx_block")
        waitFor("jsx_open_patterns")
        waitFor("phet_card")
        waitFor("phet_download")
        rule.onNodeWithTag("phet_attribution", useUnmergedTree = true).assertTextContains("PhET Interactive Simulations", substring = true)
        rule.onNodeWithTag("phet_attribution", useUnmergedTree = true).assertTextContains("CC BY 4.0", substring = true)
        assertFalse("PhET must not download on its own", File(ctx.filesDir, "phet").listFiles()?.isNotEmpty() == true)
        waitFor("challenge")
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("item_card").fetchSemanticsNodes().size == 3 }
        // Explore questions are unscored but still graded exactly.
        val e1 = vm().lesson.value!!.explore.getValue("im611e1")
        rule.runOnIdle { vm().type(Target.EXPLORE, e1.item.key, "6") }
        rule.runOnIdle { vm().submit(Target.EXPLORE, e1.item.key) }
        rule.waitUntil(10_000) { vm().lesson.value!!.explore.getValue("im611e1").result?.correct == false }
        tap("section_next"); waitFor("key_idea")
        tap("section_next"); waitFor("section_check")
    }

    @Test
    fun wrongAnswersGetTheirSpecificMisconceptionFeedback() {
        launch()
        startLesson("short")
        goToCheck()
        var shown = 0
        repeat(5) {
            val ui = currentCheckItem()
            val rule0 = ui.item.misconceptions.firstOrNull { it.rule.whenKind == MisconceptionRule.When.ANSWER && it.rule.value != null }
            if (rule0 != null && ui.item.type != StepType.MULTIPLE_SELECT) {
                val value = rule0.value!!
                when (ui.item.type) {
                    StepType.TEXT_BOX -> rule.runOnIdle { vm().type(Target.LESSON_CHECK, ui.item.key, value) }
                    else -> tap("choice_${ui.item.choices.indexOf(value)}")
                }
                tap("item_check")
                waitFor("verdict_wrong")
                waitFor("misconception_feedback")
                assertTrue(rule.onAllNodesWithText(rule0.feedback, substring = true).fetchSemanticsNodes().isNotEmpty())
                if (rule0.rule.eediId != null) waitFor("eedi_credit")
                shown++
            } else {
                answerCorrectly(ui, Target.LESSON_CHECK)
            }
            tap("check_next")
        }
        assertTrue("the check should include at least one question with a known wrong answer", shown > 0)
    }

    @Test
    fun upgradeNoticeNeverErasesSilentlyAndKeepsTheTheme() {
        runBlocking {
            UserPreferencesRepository(ctx).setPlacementStatus(PlacementStatus.COMPLETED)
            UserPreferencesRepository(ctx).setThemeMode(ThemeMode.DARK)
        }
        launch()
        waitFor("upgrade_notice")
        waitFor("upgrade_summary")
        // Not now keeps everything and keeps the course locked.
        tap("upgrade_not_now")
        waitFor("course_today")
        waitFor("upgrade_locked")
        tap("tab_lessons"); waitFor("upgrade_locked")
        assertEquals(PlacementStatus.COMPLETED, runBlocking { UserPreferencesRepository(ctx).getSnapshot().placementStatus })

        // It comes back on the next launch; cancelling inside the reset flow also keeps everything.
        relaunch()
        waitFor("upgrade_notice")
        tap("upgrade_continue")
        waitFor("reset_step_1")
        tap("reset_cancel")
        waitFor("course_today")
        assertEquals(PlacementStatus.COMPLETED, runBlocking { UserPreferencesRepository(ctx).getSnapshot().placementStatus })

        relaunch()
        waitFor("upgrade_notice")
        tap("upgrade_continue")
        waitFor("reset_step_1"); tap("reset_continue")
        waitFor("reset_step_2"); tap("reset_continue")
        waitFor("reset_step_3")
        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("reset_type_field").performTextInput("reset")
        rule.mainClock.advanceTimeBy(6_000)
        // The wrong word never enables the erase button, even after the countdown.
        rule.onNodeWithTag("reset_confirm").performScrollTo().assertIsNotEnabled()
        rule.onNodeWithTag("reset_type_field").performTextClearance()
        rule.onNodeWithTag("reset_type_field").performTextInput("RESET")
        rule.mainClock.advanceTimeBy(100)
        rule.mainClock.autoAdvance = true
        assertEquals(PlacementStatus.COMPLETED, runBlocking { UserPreferencesRepository(ctx).getSnapshot().placementStatus })
        rule.onNodeWithTag("reset_confirm").performScrollTo().assertIsEnabled().performClick()
        runCatching { waitFor("upnext_lesson") }.onFailure { throw AssertionError("error=" + vm().ui.value.error + " upgrade=" + vm().ui.value.upgradeNeeded, it) }
        val prefs = runBlocking { UserPreferencesRepository(ctx).getSnapshot() }
        assertEquals(PlacementStatus.NONE, prefs.placementStatus)
        assertEquals(ThemeMode.DARK, prefs.themeMode)
        assertTrue(runBlocking { CoursePreferences(ctx).isUpgradeResolved() })

        relaunch()
        waitFor("course_today")
        assertFalse(exists("upgrade_notice"))
    }

    private fun finishShortLessonQuickly() {
        startLesson("short")
        goToCheck()
        repeat(5) { answerCorrectly(currentCheckItem(), Target.LESSON_CHECK); tap("check_next") }
        waitFor("check_done")
        tap("section_next"); tap("section_next")
        waitFor("lesson_done"); tap("lesson_done_button")
        waitFor("course_today")
    }

    /** Answers the current Test question correctly; a Test shows no verdict and moves straight on. */
    private fun answerTestQuestion(correct: Boolean = true) {
        val before = vm().session.value!!.answeredCount
        val ui = vm().session.value!!.current!!
        val item = ui.item
        waitFor("item_prompt")
        assertFalse("no hints in a Test", exists("item_hint"))
        assertNothingLeaksBeforeSubmit(ui)
        if (correct) when (item.type) {
            StepType.TEXT_BOX -> rule.runOnIdle { vm().type(Target.SESSION, item.key, item.answers.first()) }
            StepType.MULTIPLE_CHOICE -> tap("choice_${item.choices.indexOf(item.answers.first())}")
            StepType.MULTIPLE_SELECT -> item.answers.forEach { tap("choice_${item.choices.indexOf(it)}") }
        } else when (item.type) {
            StepType.TEXT_BOX -> rule.runOnIdle { vm().type(Target.SESSION, item.key, "999") }
            else -> tap("choice_${item.choices.indexOfFirst { it !in item.answers }}")
        }
        tap("item_check")
        rule.waitUntil(10_000) { vm().session.value!!.answeredCount == before + 1 }
        rule.waitForIdle()
        if (vm().session.value?.finished != true) assertFalse("no verdict during a Test", exists("verdict_correct") || exists("verdict_wrong"))
    }

    @Test
    fun afterTheLessonOnlyTheTestDecidesMasteryAndEndlessOnlyMovesTheTier() {
        launch()
        waitFor("tab_test"); tap("tab_test"); waitFor("test_locked_6.1.1")
        tap("tab_endless"); waitFor("endless_locked")
        tap("tab_today")
        finishShortLessonQuickly()
        assertTrue("the lesson check never masters", vm().ui.value.skills.values.none { it.mastered })

        // Endless: tier only. Hints fold after a correct answer.
        tap("tab_endless"); waitFor("endless_level")
        rule.onNodeWithTag("endless_level").assertTextContains("Beginner")
        tap("start_endless"); waitFor("session_endless")
        rule.waitUntil(10_000) { vm().session.value?.current != null }
        val e = vm().session.value!!.current!!
        assertTrue(e.item.tier in com.example.course.domain.EndlessLevel.BEGINNER.tiers)
        answerCorrectly(e, Target.SESSION)
        if (e.item.hints.isNotEmpty()) { waitFor("hints_toggle"); assertFalse(exists("hint_bottom_out")) }
        rule.waitUntil(10_000) { vm().ui.value.endless.answered == 1 }
        tap("session_next")
        rule.waitUntil(10_000) { vm().session.value?.items?.size == 2 }
        assertTrue("no repeat of the same problem", vm().session.value!!.items[1].item.problem.id != e.item.problem.id)
        answerCorrectly(vm().session.value!!.current!!, Target.SESSION)
        tap("endless_stop"); waitFor("session_done"); tap("session_done_button")
        waitFor("course_endless")
        assertTrue("Endless never masters", vm().ui.value.skills.values.none { it.mastered })
        assertTrue(vm().ui.value.endless.points > 0)

        // The Test: adaptive, no hints, no feedback until the end, then a review of every answer.
        tap("tab_test"); tap("start_test_6.1.1"); waitFor("session_test")
        waitFor("test_note")
        var guard = 0
        while (vm().session.value?.finished != true) {
            rule.waitUntil(10_000) { vm().session.value?.current != null }
            answerTestQuestion()
            assertTrue(++guard <= com.example.course.domain.TestConfig.MAX_QUESTIONS)
        }
        val run = vm().session.value!!.test!!
        assertTrue(run.howAsked >= com.example.course.domain.TestConfig.MIN_HOW && run.whyAsked >= com.example.course.domain.TestConfig.MIN_WHY)
        waitFor("test_result")
        rule.waitUntil(10_000) { vm().session.value?.masteredAfter != null }
        waitFor("test_verdict_g6.1.1.tile-compare")
        waitFor("test_review")
        assertTrue(vm().session.value!!.masteredAfter!!.values.all { it })
        assertFalse("no retake offered once mastered", exists("test_retake"))
        tap("session_done_button")
        waitFor("course_test")
        assertTrue(vm().ui.value.skills.values.all { it.mastered })
        rule.onNodeWithTag("test_mastery_6.1.1", useUnmergedTree = true).assertTextContains("Mastered")

        // Leaving a Test part-way asks first and changes nothing.
        tap("start_test_6.1.1"); waitFor("session_test")
        rule.waitUntil(10_000) { vm().session.value?.current != null }
        answerTestQuestion(correct = false)
        tap("session_close"); waitFor("test_leave_dialog"); tap("test_leave_confirm")
        waitFor("course_test")
        assertTrue(vm().ui.value.skills.values.all { it.mastered })

        tap("tab_progress"); waitFor("course_progress")
        assertTrue("no percentages on Progress", rule.onAllNodesWithText("%", substring = true).fetchSemanticsNodes().isEmpty())
        waitFor("stage_g6.1.1.tile-compare")
        tap("open_settings"); waitFor("course_settings")
        tap("open_credits"); waitFor("course_credits")
        assertTrue(rule.onAllNodesWithText("Creative Commons Attribution 4.0", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun scaffoldsCheckTheirOwnStepAndNeverRevealTheFinalAnswer() {
        launch()
        waitFor("course_today")
        val pack = vm().pack
        val p = pack.problems.values.first { pr -> pr.steps.any { st -> st.pathway.any { it.kind == com.example.course.domain.PathwayEntry.Kind.SCAFFOLD } } }
        val st = p.steps.first { st -> st.pathway.any { it.kind == com.example.course.domain.PathwayEntry.Kind.SCAFFOLD } }
        val item = com.example.course.domain.CourseItem.resolve(p, st, 0)
        val gate = com.example.course.domain.HintGate(item.hints)
        val opened = mutableSetOf<String>()
        while (true) { val n = gate.next(opened, false) ?: break; opened += n.id }
        assertTrue(item.hints.filter { it.kind == com.example.course.domain.PathwayEntry.Kind.SCAFFOLD }.all { it.id in opened })
        assertTrue(item.hints.filter { it.bottomOut }.none { it.id in opened })
        item.hints.filter { it.kind == com.example.course.domain.PathwayEntry.Kind.SCAFFOLD }.forEach { h ->
            assertTrue(com.example.course.domain.ScaffoldGrader.isCorrect(h, h.scaffoldAnswers.first()))
            h.scaffoldAnswers.forEach { a -> assertFalse("scaffold ${h.id} answer equals the final answer", item.answers.any { it == a }) }
        }
    }
}
