package com.example.course

import android.util.Log
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.example.MainActivity
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Device walk-through of the 8.0 pilot on a fresh install: chooser, warm-up, the JSXGraph diagram, the
 * Short path's 5-question check (number pad, hint lock, a wrong answer with misconception feedback,
 * Check, worked steps), and the end of the lesson. Uses only test tags and the lesson's own asset
 * files, never app classes, so it runs against the minified release build.
 */
@RunWith(AndroidJUnit4::class)
class PilotShortPathTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private var shot = 0

    private fun screenshot(name: String) {
        rule.waitForIdle()
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        val f = File(dir, "%02d-%s.png".format(++shot, name))
        device.takeScreenshot(f)
        // Test Lab collects files under /sdcard/screenshots when --directories-to-pull is set.
        runCatching { File("/sdcard/screenshots").mkdirs(); f.copyTo(File("/sdcard/screenshots/${f.name}"), overwrite = true) }
        Log.i("PilotTest", "screenshot ${f.name}")
    }

    private fun exists(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(tag: String, ms: Long = 20_000) {
        try { rule.waitUntil(ms) { exists(tag) } } catch (e: ComposeTimeoutException) {
            throw AssertionError("'$tag' never appeared:\n" + rule.onRoot().printToString(30), e)
        }
    }

    private fun tap(tag: String) {
        waitFor(tag)
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.onNodeWithTag(tag).performClick()
        rule.waitForIdle()
    }

    private fun text(tag: String): String =
        rule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text } ?: ""

    // ---------------------------------------------------------------- answers from the lesson's own files

    private data class Known(val type: String, val answers: List<String>, val choices: List<String>, val wrong: String?, val wrongFeedback: String?, val worked: Boolean)

    private val pool: List<Pair<String, Known>> by lazy {
        val assets = InstrumentationRegistry.getInstrumentation().targetContext.assets
        val root = "course/im-g6/lessons/6.1.1/content-pool"
        fun read(p: String) = assets.open(p).bufferedReader().use { it.readText() }
        fun list(a: JSONArray?) = (0 until (a?.length() ?: 0)).map { a!!.getString(it) }
        val out = mutableListOf<Pair<String, Known>>()
        for (pid in assets.list(root)!!.filter { !it.endsWith(".json") }) {
            val prob = JSONObject(read("$root/$pid/$pid.json"))
            val vars = prob.optJSONObject("variabilization") ?: JSONObject()
            val n = vars.keys().asSequence().firstOrNull()?.let { vars.getJSONArray(it).length() } ?: 1
            for (sid in assets.list("$root/$pid/steps")!!) {
                val st = JSONObject(read("$root/$pid/steps/$sid/$sid.json"))
                for (v in 0 until n) {
                    fun sub(s: String): String { var r = s; vars.keys().forEach { k -> r = r.replace("@{$k}", vars.getJSONArray(k).getString(v)) }; return r }
                    val mis = st.optJSONArray("misconceptions")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } }.orEmpty()
                        .firstOrNull { it.optString("when") == "answer" && it.has("value") }
                    out += sub(st.getString("stepBody")) to Known(
                        st.getString("problemType"), list(st.getJSONArray("stepAnswer")).map(::sub),
                        list(st.optJSONArray("answerChoices") ?: st.optJSONArray("choices")).map(::sub),
                        mis?.getString("value")?.let(::sub), mis?.getString("feedback")?.let(::sub),
                        (st.optJSONArray("workedSteps")?.length() ?: 0) > 0
                    )
                }
            }
        }
        out
    }

    private fun known(prompt: String): Known = pool.firstOrNull { it.first == prompt }?.second
        ?: throw AssertionError("prompt not found in the lesson files: $prompt")

    private fun typeOnPad(value: String) {
        tap("answer_field")
        waitFor("number_pad")
        waitFor("pad_question")
        for (ch in value) when (ch) {
            in '0'..'9' -> tap("pad_key_$ch")
            '/' -> tap("pad_slash")
            '.' -> tap("pad_dot")
            '-' -> tap("pad_minus")
            else -> error("can't type '$ch' on the pad")
        }
    }

    private fun choose(k: Known, value: String) {
        val idx = k.choices.indexOf(value)
        if (idx >= 0) {
            // Choices are shuffled on screen; find the node by its text inside the choice list.
            val node = rule.onNode(hasText(value) and hasAnyAncestor(hasTestTag("item_choices")), useUnmergedTree = true)
            runCatching { node.performScrollTo() }
            node.performClick()
        } else error("choice '$value' not offered")
        rule.waitForIdle()
    }

    private fun assertNoLeak() {
        listOf("item_answer", "hint_bottom_out", "worked_steps", "misconception_feedback", "item_explanation").forEach {
            assertFalse("$it visible before Check", exists(it))
        }
    }

    @Test
    fun shortPathEndToEnd() {
        waitFor("course_today", 60_000)
        screenshot("today")
        tap("upnext_start_lesson")
        waitFor("path_chooser")
        screenshot("chooser")

        // Full path first, just to open the JSXGraph diagram from the Explore section.
        tap("path_full"); tap("path_start")
        waitFor("lesson_player")
        tap("pick_choice_D"); waitFor("pick_feedback")
        screenshot("warmup")
        tap("section_next")
        waitFor("jsx_open_patterns")
        screenshot("explore")
        tap("jsx_open_patterns")
        waitFor("jsx_web_dialog")
        Thread.sleep(4_000) // let the WebView load JSXGraph
        screenshot("jsx_diagram")
        // Drag across the diagram (a loose shape sits low in the board).
        val w = device.displayWidth; val h = device.displayHeight
        device.drag(w / 4, (h * 0.70).toInt(), w / 2, h / 2, 30)
        Thread.sleep(1_000)
        screenshot("jsx_after_drag")
        tap("jsx_web_close")
        waitFor("phet_card")
        screenshot("phet_card")
        tap("phet_download")
        try { rule.waitUntil(60_000) { exists("phet_open") || exists("phet_failed") } } catch (_: ComposeTimeoutException) {}
        screenshot("phet_after_download")
        if (exists("phet_open")) {
            tap("phet_open"); waitFor("phet_web_dialog"); Thread.sleep(8_000)
            screenshot("phet_sim"); tap("phet_web_close")
        }
        Log.i("PilotTest", "phet open=${exists("phet_open")} failed=${exists("phet_failed")}")

        // Back to the chooser, then the Short path.
        tap("lesson_close")
        waitFor("course_today")
        tap("upnext_start_lesson")
        waitFor("path_chooser")
        tap("path_short"); tap("path_start")
        tap("pick_choice_A"); waitFor("pick_feedback")
        tap("section_next"); waitFor("key_idea")
        screenshot("key_idea")
        tap("section_next"); waitFor("section_check")

        var wrongShown = false
        var padShown = false
        for (i in 1..5) {
            waitFor("item_prompt")
            val prompt = text("item_prompt")
            val k = known(prompt)
            assertNoLeak()
            if (i == 1) {
                while (exists("item_hint")) tap("item_hint")
                assertNoLeak()
                screenshot("hints_open_answer_locked")
            }
            val goWrong = !wrongShown && k.wrong != null && k.type != "MultipleSelect"
            val value = if (goWrong) k.wrong!! else k.answers.first()
            when (k.type) {
                "TextBox" -> {
                    typeOnPad(value)
                    if (!padShown) { screenshot("number_pad"); padShown = true }
                    tap("pad_check")
                }
                "MultipleChoice" -> { choose(k, value); tap("item_check") }
                else -> { k.answers.forEach { choose(k, it) }; tap("item_check") }
            }
            waitFor("item_result")
            if (goWrong) {
                waitFor("misconception_feedback")
                screenshot("misconception_feedback")
                wrongShown = true
            } else waitFor("verdict_correct")
            if (k.worked) {
                waitFor("worked_steps", 30_000)
                screenshot("worked_steps_q$i")
            }
            tap("check_next")
        }
        waitFor("check_done")
        screenshot("check_done")
        rule.onNodeWithTag("section_next").assertIsEnabled()
        tap("section_next"); tap("section_next")
        waitFor("lesson_done")
        screenshot("lesson_done")
        tap("lesson_done_button")
        waitFor("course_today")
        tap("tab_progress"); waitFor("course_progress"); screenshot("progress")
        tap("tab_practice"); waitFor("course_practice"); screenshot("practice")
        tap("open_settings"); tap("open_credits"); waitFor("course_credits"); screenshot("credits")
        assertTrue(padShown)
        assertTrue("no wrong answer with misconception feedback was exercised", wrongShown)
    }
}
