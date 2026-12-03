package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.AppDatabase
import com.example.domain.mastery.LessonPlanner
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.After
import org.junit.Before
import kotlinx.coroutines.runBlocking
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.UserPreferencesRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Runs the real MainActivity with real Hilt wiring on a fresh install: skip the placement offer, then
 * open every bottom-nav tab and every lesson entry point. Regression for the release crash where the
 * Lessons, Progress and Stats screens asked a navigation destination for a Hilt view model with the
 * wrong factory ("Cannot create an instance of StatsViewModel").
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class AppNavigationSmokeTest {

    companion object {
        /** This test covers the 7.x shell, which 8.0 keeps in the code but switches off (see CoursePilot). */
        @JvmStatic
        @org.junit.BeforeClass
        fun legacyShell() { com.example.course.CoursePilot.enabled = false }

        @JvmStatic
        @org.junit.AfterClass
        fun restorePilot() { com.example.course.CoursePilot.enabled = BuildConfig.COURSE_PILOT }
    }

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private val catalog = RpMasteryCatalogSupport.load()

    @Before
    fun inject() = hiltRule.inject()

    /** The Room singleton and the DataStore file are process-wide; wipe them so the next test is a fresh install. */
    @After
    fun wipeEverything() = runBlocking {
        rule.activityRule.scenario.close()
        val f = AppDatabase::class.java.getDeclaredField("INSTANCE").apply { isAccessible = true }
        (f.get(null) as? AppDatabase)?.close()
        f.set(null, null)
        ApplicationProvider.getApplicationContext<android.content.Context>().deleteDatabase(AppDatabase.DATABASE_NAME)
        UserPreferencesRepository(ApplicationProvider.getApplicationContext()).resetAllLearnerData()
    }

    private fun exists(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(tag: String) {
        try {
            rule.waitUntil(timeoutMillis = 15_000) { exists(tag) }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("'$tag' never appeared. Screen:\n" + rule.onRoot().printToString(40), e)
        }
    }

    private fun tap(tag: String) {
        waitFor(tag)
        // Scroll into view when the node lives in a scrolling column; the bottom bar does not scroll.
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.onNodeWithTag(tag).performClick()
        rule.waitForIdle()
    }

    private fun skipPlacement() {
        waitFor("placement_skip")
        tap("placement_skip")
        waitFor("nav_today")
    }

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    @Test
    fun everyBottomTabOpensAfterSkippingPlacement() {
        skipPlacement()
        listOf("today", "practice", "lessons", "progress").forEach { route ->
            tap("nav_$route")
        }
        // Lessons and Progress (the screens that crashed) render real content.
        tap("nav_lessons"); waitFor("lessons_header"); waitFor("up_next_card")
        tap("nav_progress"); waitFor("progress_open_stats")
        tap("progress_open_stats"); waitFor("stats_screen")
        back()
        waitFor("nav_progress")
        // And again, in the opposite order, to exercise the saved/restored tab state.
        tap("nav_lessons"); waitFor("up_next_card")
        tap("nav_today")
    }

    @Test
    fun todaysInteractiveLessonCardOpensTheLessonsScreen() {
        skipPlacement()
        tap("nav_today")
        tap("open_daily_lesson_card")
        waitFor("lessons_header"); waitFor("up_next_card")
        // Its Up Next lesson opens too, and Back returns to Lessons.
        tap("up_next_start"); waitFor("subskill_lesson_screen")
        back(); waitFor("up_next_card")
    }

    @Test
    fun everyLessonEntryPointOpensAfterSkippingPlacement() {
        skipPlacement()
        tap("nav_lessons")
        waitFor("up_next_card")

        // Up Next -> Start
        tap("up_next_start"); waitFor("subskill_lesson_screen"); waitFor("lesson_explanation")
        back(); waitFor("up_next_card")

        // A queue row (queue rows are tagged queue_row_<skill id>)
        val plan = LessonPlanner.plan(catalog.standardsForGrade(6), emptyMap(), 20_000L)
        val queued = plan.queue.first()
        tap("queue_row_${queued.skill.id}"); waitFor("subskill_lesson_screen")
        back(); waitFor("up_next_card")
        // This Unit rows
        // A This Unit row (the current unit moves on once lessons have been opened, so take the first row shown)
        val rowMatcher = SemanticsMatcher("test tag starts with unit_row_") { node ->
            node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("unit_row_") == true
        }
        rule.waitUntil(timeoutMillis = 15_000) { rule.onAllNodes(rowMatcher).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(rowMatcher).onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        waitFor("subskill_lesson_screen")
        back(); waitFor("up_next_card")
        // All Units: expand the first unit, open a standard hub and a sub-skill from it.
        tap("lessons_tab_all_units")
        tap("unit_toggle_1")
        waitFor("pilot_standards_section")
        val first = catalog.standards.filter { it.unit == 1 }.minBy { it.teachingOrder }
        tap("pilot_standard_row_${first.code}"); waitFor("standard_lesson_hub")
        tap("hub_subskill_row_${first.subSkills.first().id}"); waitFor("subskill_lesson_screen")
        back(); waitFor("standard_lesson_hub")
        back(); waitFor("lessons_header")
        // Review tab on a fresh install is empty but must render.
        tap("lessons_tab_review"); waitFor("review_empty")
    }
}
