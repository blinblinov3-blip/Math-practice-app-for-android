package com.example.course

import com.example.course.domain.Block
import com.example.course.domain.CourseItem
import com.example.course.domain.CourseLeakAudit
import com.example.course.domain.CoursePackValidator
import com.example.course.domain.CourseResponse
import com.example.course.domain.HintGate
import com.example.course.domain.LessonPath
import com.example.course.domain.MisconceptionRule
import com.example.course.domain.PathwayEntry
import com.example.course.domain.ProblemRole
import com.example.course.domain.StepType
import com.example.course.domain.Track
import com.example.domain.math.Rational
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Pack validator, no-leak audit and grading properties for the pilot lesson (IM 6.1.1). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoursePackTest {
    private val pack = CourseTestSupport.pack
    private val lesson = pack.lessons.getValue("6.1.1")

    private fun allItems(): List<CourseItem> = pack.problems.values.flatMap { p ->
        p.steps.flatMap { s -> (0 until p.variantCount).map { v -> CourseItem.resolve(p, s, v) } }
    }

    @Test
    fun packIsValid() {
        val errors = CoursePackValidator.validate(pack, CourseTestSupport.files)
        assertTrue(errors.joinToString("\n"), errors.isEmpty())
    }

    @Test
    fun lessonIsTilingThePlaneWithBothPathsAndTwoSkills() {
        assertEquals("Tiling the Plane", lesson.title)
        assertEquals(listOf("I can explain the meaning of area."), lesson.learningTargets)
        assertEquals(2, lesson.skills.size)
        val short = lesson.sectionsFor(LessonPath.SHORT).map { it.id }
        val full = lesson.sectionsFor(LessonPath.FULL).map { it.id }
        assertEquals(listOf("warmup", "keyidea", "check", "summary"), short)
        assertEquals(listOf("warmup", "explore", "keyidea", "check", "wrapup", "summary"), full)
        assertTrue("short path is 5–10 minutes", lesson.minutesFor(LessonPath.SHORT) in 5..10)
        assertEquals(3, lesson.checkHow)
        assertEquals(2, lesson.checkWhy)
        // IM attribution is carried with the lesson
        assertTrue(lesson.source.url.startsWith("https://im.kendallhunt.com/MS/teachers/1/1/1/"))
        assertEquals("CC BY 4.0", lesson.source.license)
        assertTrue(pack.course.credit.contains("not affiliated with, or endorsed by, Illustrative Mathematics"))
    }

    @Test
    fun imContentIsCopiedFaithfully() {
        val texts = lesson.sections.flatMap { it.blocks }.flatMap { b ->
            when (b) {
                is Block.Text -> listOf(b.text)
                is Block.Pick -> listOf(b.prompt)
                is Block.Rules -> b.rules.map { it.rule }
                is Block.Glossary -> b.terms.map { it.definition }
                is Block.Challenge -> listOf(b.text)
                is Block.Reflect -> listOf(b.prompt)
                else -> emptyList()
            }
        }.joinToString("\n")
        listOf(
            "Which pattern doesn’t belong?",
            "If two figures can be placed one on top of the other so that they match up exactly, then they have the same area.",
            "The area of a region does not change when the region is decomposed and rearranged.",
            "Area is the number of square units that cover a two-dimensional region, without any gaps or overlaps.",
            "A region is the space inside of a shape.",
            "In this lesson, we learned about tiling the plane, which means covering a two-dimensional region with copies of the same shape or shapes such that there are no gaps or overlaps.",
            "The pattern has at least two different shapes.",
            "Draw two shapes that you know do not have the same area. How can you tell?"
        ).forEach { assertTrue("missing IM text: $it", texts.contains(it)) }
        // IM practice problem stems used as questions
        val stems = pack.steps().joinToString("\n") { it.body }
        assertTrue(stems.contains("Which square—large, medium, or small—covers more of the plane?"))
        assertTrue(stems.contains("The area of this shape is 24 square units. Which of these statements is true about the area? Select all that apply."))
        assertTrue(stems.contains("Which shape has a larger area: a rectangle that is 7 inches by ¾ inch, or a square with side length of 2½ inches?"))
        assertTrue(stems.contains("In your pattern, which shape covers more of the plane: blue rhombuses, red trapezoids, or green triangles?"))
    }

    @Test
    fun noAnswerIsVisibleBeforeSubmitInAnyVariant() {
        val items = allItems()
        assertTrue(items.size >= 30)
        for (item in items) {
            val leaks = CourseLeakAudit.leaks(item)
            assertTrue("${item.key}: $leaks", leaks.isEmpty())
            // structural: the bottom-out hint is never in the pre-submit list, and every item has one locked
            assertTrue(item.preSubmitHints.none { it.bottomOut })
            if (item.problem.role == ProblemRole.CHECK) {
                assertTrue("${item.key} needs a locked answer hint", HintGate(item.hints).hasLockedAnswerHint() || item.track == Track.WHY)
            }
        }
    }

    @Test
    fun leakAuditCatchesPlantedLeaks() {
        val p = pack.problems.getValue("im611t5")
        val item = CourseItem.resolve(p, p.steps.first(), 0)
        val leakyHint = item.hints.first().copy(text = "Add them: the area is ${item.answers.first()}.")
        val leaky = item.copy(hints = listOf(leakyHint) + item.hints.drop(1))
        assertFalse(CourseLeakAudit.leaks(leaky).isEmpty())
        val unlocked = item.copy(hints = item.hints.map { it.copy(bottomOut = false) })
        assertFalse("an unlocked bottom-out hint must be caught", CourseLeakAudit.leaks(unlocked).isEmpty())
        val mc = pack.problems.getValue("im611t4").let { CourseItem.resolve(it, it.steps.first(), 0) }
        val pointing = mc.copy(hints = listOf(mc.hints.first().copy(text = "Large squares cover the most.")) + mc.hints.drop(1))
        assertFalse(CourseLeakAudit.leaks(pointing).isEmpty())
    }

    @Test
    fun hintGateKeepsTheAnswerHintLockedUntilSubmit() {
        for (item in allItems()) {
            val gate = HintGate(item.hints)
            val opened = mutableSetOf<String>()
            while (true) {
                val next = gate.next(opened, submitted = false) ?: break
                assertFalse(next.bottomOut)
                opened += next.id
            }
            assertTrue(gate.visible(opened, submitted = false).none { it.bottomOut })
            item.hints.filter { it.bottomOut }.forEach { assertFalse(gate.canOpen(it.id, opened, submitted = false)) }
            assertEquals(item.hints, gate.visible(emptySet(), submitted = true))
        }
    }

    @Test
    fun gradingIsExactAndAcceptsEquivalentForms() {
        for (item in allItems().filter { it.type == StepType.TEXT_BOX }) {
            val a = Rational.parse(item.answers.first())!!
            assertTrue(item.key, item.isCorrect(CourseResponse.Typed(a.toString())))
            assertTrue(item.key, item.isCorrect(CourseResponse.Typed("$a square units")))
            assertTrue(item.key, item.isCorrect(CourseResponse.Typed(" $a ")))
            assertFalse(item.key, item.isCorrect(CourseResponse.Typed((a + Rational.of(1)).toString())))
            assertFalse(item.key, item.isCorrect(CourseResponse.Typed("")))
            // every numeric distractor is graded wrong and gets its specific feedback
            item.misconceptions.filter { it.rule.whenKind == MisconceptionRule.When.ANSWER }.forEach { m ->
                val r = item.grade(CourseResponse.Typed(m.value!!), pack.eedi)
                assertFalse(r.correct)
                assertEquals("${item.key} ${m.value}", m.feedback, r.feedback.single().text)
            }
        }
        // scaffold for IM practice problem 6 accepts 21/4, 5.25 and 5 1/4, and rejects 5
        val p6 = pack.problems.getValue("im611t6").let { CourseItem.resolve(it, it.steps.first(), 0) }
        val rect = p6.hints.first { it.kind == PathwayEntry.Kind.SCAFFOLD }
        listOf("21/4", "5.25", "5 1/4", "5.250").forEach { assertTrue(it, com.example.course.domain.ScaffoldGrader.isCorrect(rect, it)) }
        listOf("5", "5.2", "21/5").forEach { assertFalse(it, com.example.course.domain.ScaffoldGrader.isCorrect(rect, it)) }
    }

    @Test
    fun choiceAndSelectAllGradingWithMisconceptionFeedback() {
        for (item in allItems().filter { it.type == StepType.MULTIPLE_CHOICE }) {
            for (c in item.choices) {
                val r = item.grade(CourseResponse.Choice(c), pack.eedi)
                assertEquals(item.key + c, c in item.answers, r.correct)
            }
        }
        // IM practice problem 4: B, D, E. Choosing C as well is wrong and explains the coincidence (Eedi 18452).
        val p4 = pack.problems.getValue("im611t7").let { CourseItem.resolve(it, it.steps.first(), 0) }
        assertEquals(3, p4.answers.size)
        assertTrue(p4.isCorrect(CourseResponse.Multi(p4.answers.toSet())))
        val withC = p4.grade(CourseResponse.Multi(p4.answers.toSet() + p4.choices[2]), pack.eedi)
        assertFalse(withC.correct)
        assertEquals("18452", withC.feedback.first().eedi!!.publisherId)
        assertTrue(withC.feedback.first().text.contains("coincidence"))
        // only one choice picked: Eedi 22128 ("assumes only one correct answer")
        val one = p4.grade(CourseResponse.Multi(setOf(p4.answers.first())), pack.eedi)
        assertTrue(one.feedback.any { it.eedi?.publisherId == "22128" })
        // a subset is not correct
        assertFalse(p4.isCorrect(CourseResponse.Multi(p4.answers.take(2).toSet())))
    }

    @Test
    fun imPracticeAnswersAreRight() {
        fun item(id: String, v: Int = 0) = pack.problems.getValue(id).let { CourseItem.resolve(it, it.steps.first(), v) }
        assertEquals("Large squares", item("im611t4").answers.single())         // 45 vs 40 vs 10
        assertEquals("42", item("im611t5", 0).answers.single())                 // 10×3 + 5×2 + 2×1
        assertEquals("The square", item("im611t6").answers.single())            // 21/4 < 25/4
        assertEquals("Red trapezoids", item("im611e3").answers.single())        // 72 > 64 > 56 triangles
        val t5 = item("im611t5", 0)
        val labels = t5.figure!!.props
        assertEquals(listOf("5", "3", "2", "3", "2", "1"), listOf("a", "b", "c", "p", "q", "s").map { labels[it] })
    }

    @Test
    fun everyEediReferenceResolvesAndCarriesAttribution() {
        val used = pack.steps().flatMap { it.misconceptions }.mapNotNull { it.eediId }.toSet()
        assertEquals(used, pack.eedi.misconceptions.keys)
        assertTrue(pack.eedi.attribution.contains("Eedi Misconceptions Graph v1.0"))
        assertTrue(pack.eedi.attribution.contains("CC BY 4.0"))
        assertEquals("CC BY 4.0", pack.eedi.license)
        val m = pack.eedi.misconceptions.getValue("25814")
        assertEquals("Believes that area is the total distance around the outside of a 2D shape", m.description)
        assertTrue(m.identifier.matches(Regex("[0-9a-f-]{36}")))
        assertNotNull(pack.eedi.misconceptions["22088"])
        assertNull(pack.eedi.misconceptions["99999"])
    }

    @Test
    fun explorePickIsUngradedAndHasAnAnswerForEveryPattern() {
        val pick = lesson.sections.first { it.id == "warmup" }.blocks.filterIsInstance<Block.Pick>().single()
        assertEquals(listOf("A", "B", "C", "D"), pick.choices)
        assertTrue(pick.afterPick.contains("no single correct answer"))
    }
}
