package com.example.course

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.course.domain.Block
import com.example.course.domain.CourseItem
import com.example.course.domain.FigureSpec
import com.example.course.ui.CourseFigure
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Draws every figure in the lesson (all variants) and checks it actually paints; PNGs go to build/figures for review. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FigureRenderTest {
    @get:Rule
    val rule = androidx.compose.ui.test.junit4.createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private fun allFigures(): List<Pair<String, FigureSpec>> {
        val pack = CourseTestSupport.pack
        val out = mutableListOf<Pair<String, FigureSpec>>()
        pack.lessons.values.forEach { l -> l.sections.forEach { s -> s.blocks.forEach { b ->
            if (b is Block.Figure) out += "${s.id}-${b.figure.type}" to b.figure
            if (b is Block.Glossary) b.terms.forEach { t -> t.figure?.let { out += "glossary-${t.term}" to it } }
        } } }
        pack.problems.values.forEach { p -> p.steps.forEach { st -> st.figure?.let {
            for (v in 0 until p.variantCount) CourseItem.resolve(p, st, v).figure?.let { f -> out += "${st.id}-v$v" to f }
        } } }
        return out
    }

    @Test
    fun everyFigurePaints() {
        val figs = allFigures()
        assertTrue(figs.size >= 10)
        var current by androidx.compose.runtime.mutableStateOf(figs.first().second)
        rule.setContent {
            Column(Modifier.width(380.dp).background(Color.White).testTag("fig")) { CourseFigure(current) }
        }
        val dir = File("build/figures").apply { mkdirs() }
        figs.forEach { (name, f) ->
            rule.runOnIdle { current = f }
            rule.waitForIdle()
            val r = rule.onNodeWithTag("fig", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val root = rule.activity.window.decorView.rootView
            val full = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
            rule.runOnIdle { root.draw(android.graphics.Canvas(full)) }
            val bmp = Bitmap.createBitmap(full, r.left.toInt(), r.top.toInt(), r.width.toInt().coerceAtMost(full.width - r.left.toInt()), r.height.toInt().coerceAtMost(full.height - r.top.toInt()))
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val px = IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
            assertTrue("$name drew nothing", px.distinct().size > 2)
        }
    }
}
