package com.example.course

import com.example.course.domain.CourseItem
import com.example.course.domain.MaeLoader
import com.example.course.domain.ResolvedWorkedStep
import com.example.course.domain.StepTracer
import com.example.course.domain.TraceSource
import com.example.domain.math.ExactExpr
import com.example.domain.math.engine.SymjaEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StepTracerAndMaeTest {
    private val pack = CourseTestSupport.pack

    @Test
    fun parsesSymjaTraceIntoLines() {
        assertEquals(listOf("3*4 = 12", "2*6 = 12", "12+12 = 24"), StepTracer.parseTrace("{{3*4,12},{2*6,12},12+12,24}"))
        assertEquals(listOf("3/4*7 = 21/4"), StepTracer.parseTrace("{3/4*7,21/4}"))
        assertEquals(emptyList<String>(), StepTracer.parseTrace("42"))
        assertEquals(emptyList<String>(), StepTracer.parseTrace("{{broken"))
        assertEquals("3 × 4 = 12", StepTracer.pretty("3*4 = 12"))
        assertEquals("(5/2)² = 25/4", StepTracer.pretty("(5/2)^2 = 25/4"))
    }

    @Test
    fun aWrongTraceIsDiscardedForTheExactFallback() {
        val lying = TraceSource { "{{3*4,12},12+12,25}" }
        val w = StepTracer.worked(listOf(ResolvedWorkedStep("x", "4*3+6*2")), lying).single()
        assertEquals("exact", w.engine)
        assertEquals("24", w.value)
        assertEquals(listOf("4 × 3 = 12", "6 × 2 = 12", "12 + 12 = 24"), w.lines)
    }

    @Test
    fun fallbackIsExactForEveryWorkedStepInThePack() {
        for (p in pack.problems.values) for (s in p.steps) for (v in 0 until p.variantCount) {
            val item = CourseItem.resolve(p, s, v)
            for (w in StepTracer.worked(item.workedSteps, null)) {
                val last = w.lines.last().substringAfterLast("=").trim()
                assertEquals(item.key, ExactExpr.eval(w.value!!), ExactExpr.eval(last.replace("−", "-")))
            }
        }
    }

    @Test
    fun realSymjaTraceAgreesWithTheAnswerForEveryWorkedStep() {
        val engine = SymjaEngine(timeoutMillis = 20_000).start()
        assertTrue("Symja failed to start: ${engine.startupError}", engine.awaitReady(120_000))
        val source = TraceSource { engine.trace(it) }
        val t5 = pack.problems.getValue("im611t5")
        val item = CourseItem.resolve(t5, t5.steps.first(), 0)
        val worked = StepTracer.worked(item.workedSteps, source)
        assertEquals(2, worked.size)
        worked.forEach { assertEquals("Symja", it.engine); assertEquals("42", it.value) }
        val p6 = pack.problems.getValue("im611t6").let { CourseItem.resolve(it, it.steps.first(), 0) }
        val w6 = StepTracer.worked(p6.workedSteps, source)
        assertEquals(listOf("21/4", "25/4"), w6.map { it.value })
        assertTrue(w6.all { it.engine == "Symja" })
    }

    @Test
    fun maeLoaderParsesAndFindsNothingForThisLesson() {
        val items = MaeLoader.parse(File("src/test/resources/course/mae_fixture.json").readText())
        assertEquals(2, items.size)
        assertEquals("MaE37", items[0].id)
        val lesson = pack.lessons.getValue("6.1.1")
        assertTrue(MaeLoader.forLesson(items, lesson).isEmpty())
        // the filter does pick an item aligned to the lesson's standard
        val aligned = items[1].copy(standards = listOf("6.G.A.1"), needsImage = false)
        assertEquals(listOf(aligned), MaeLoader.forLesson(listOf(aligned), lesson))
    }
}
