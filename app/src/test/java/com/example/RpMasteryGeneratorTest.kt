package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.RpMasteryGenerators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RpMasteryGeneratorTest {

    private val catalog = RpMasteryCatalogSupport.load()

    @Test
    fun officialWordingMatchesCcssmPdf() {
        val s61 = catalog.standardsByCode.getValue("6.RP.A.1")
        assertEquals(
            "Understand the concept of a ratio and use ratio language to describe a ratio relationship between two quantities.",
            s61.officialWording
        )
        assertTrue(s61.officialExamples[0].contains("wings to beaks"))
        val s62 = catalog.standardsByCode.getValue("6.RP.A.2")
        assertEquals(
            "Understand the concept of a unit rate a/b associated with a ratio a:b with b ≠ 0, and use rate language in the context of a ratio relationship.",
            s62.officialWording
        )
        assertEquals(
            "Expectations for unit rates in this grade are limited to non-complex fractions.",
            s62.officialFootnote
        )
        val s63 = catalog.standardsByCode.getValue("6.RP.A.3")
        assertTrue(s63.officialWording.startsWith("Use ratio and rate reasoning to solve real-world and mathematical problems"))
        assertEquals(
            "Make tables of equivalent ratios relating quantities with whole-number measurements, find missing values in the tables, and plot the pairs of values on the coordinate plane. Use tables to compare ratios.",
            s63.subSkills.first { it.id == "6.RP.A.3a.equivalent-tables" }.officialWording
        )
        assertEquals(
            "Compute unit rates associated with ratios of fractions, including ratios of lengths, areas and other quantities measured in like or different units.",
            catalog.standardsByCode.getValue("7.RP.A.1").officialWording
        )
        assertEquals(
            "Recognize and represent proportional relationships between quantities.",
            catalog.standardsByCode.getValue("7.RP.A.2").officialWording
        )
        assertEquals(
            "Use proportional relationships to solve multistep ratio and percent problems.",
            catalog.standardsByCode.getValue("7.RP.A.3").officialWording
        )
        assertEquals(listOf("6.RP.A.1", "6.RP.A.2"), catalog.standardsByCode.getValue("6.RP.A.3").prerequisites)
        assertEquals(listOf("6.RP.A.3"), catalog.standardsByCode.getValue("7.RP.A.2").prerequisites)
        catalog.standards.forEach { standard ->
            assertTrue(standard.subSkills.size in 2..5)
            standard.subSkills.forEach { skill ->
                assertTrue(skill.lesson.explanation.isNotBlank())
                assertTrue(skill.lesson.workedExample.problem.isNotBlank())
                assertTrue(skill.lesson.whyItMatters.isNotBlank())
                assertTrue(skill.lesson.watchOut.isNotEmpty())
                assertTrue(skill.lesson.recap.isNotBlank())
                assertTrue(skill.lesson.chunks.isNotEmpty())
                assertTrue(skill.lesson.realWorldApplication.isNotBlank())
            }
        }
    }

    @Test
    fun everySubSkillAndDifficultyProducesACorrectFreshVariant() {
        catalog.standards.forEach { standard ->
            standard.subSkills.forEach { skill ->
                MasteryDifficulty.entries.forEach { difficulty ->
                    val variants = listOf(11L, 99_917L, 123_456L, 7L).map { seed ->
                        RpMasteryGenerators.generate(
                            standard, skill, difficulty, MasteryItemKind.PRACTICE, Random(seed), "s$seed"
                        )
                    }
                    variants.forEach { problem ->
                        assertTrue(
                            "Correct answer rejected for ${skill.id} $difficulty: ${problem.prompt} => ${problem.correctAnswer}",
                            CurriculumRepository.isAnswerCorrect(problem, problem.correctAnswer)
                        )
                    }
                    val a = variants.first()
                    assertFalse(CurriculumRepository.isAnswerCorrect(a, ""))
                    assertEquals(skill.id, a.masteryMeta?.subSkillId)
                    assertEquals(standard.code, a.masteryMeta?.standardCode)
                    assertEquals(difficulty, a.masteryMeta?.difficulty)
                    val distinct = variants.map { Triple(it.prompt, it.correctAnswer, it.options) }.toSet()
                    assertTrue("Expected distinct variants for ${skill.id} $difficulty", distinct.size >= 2)
                    if (a.inputType.name == "CHOICE") {
                        assertTrue(a.options.contains(a.correctAnswer))
                        assertTrue(a.masteryMeta!!.taggedChoices.any { it.misconceptionId != null })
                    }
                }
            }
        }
    }

    @Test
    fun mixedCheckDisablesHintsAndGuidedKeepsThem() {
        val standard = catalog.standards.first()
        val skill = standard.subSkills.first()
        val guided = RpMasteryGenerators.generate(
            standard, skill, MasteryDifficulty.BASIC, MasteryItemKind.GUIDED, Random(1L), "g"
        )
        val check = RpMasteryGenerators.generate(
            standard, skill, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(1L), "c"
        )
        assertTrue(guided.masteryMeta!!.hintsAllowed)
        assertTrue(guided.hint.isNotBlank())
        assertFalse(check.masteryMeta!!.hintsAllowed)
        assertEquals("", check.hint)
    }

    @Test
    fun generatePracticeSetProducesThreeDifficultySets() {
        val standard = catalog.standards.first()
        val skill = standard.subSkills.first()
        MasteryDifficulty.entries.forEach { difficulty ->
            val set = RpMasteryGenerators.generatePracticeSet(
                standard, skill, difficulty, Random(42L), size = 4, idPrefix = "set-test"
            )
            assertTrue("Expected 3-5 items for $difficulty, got ${set.size}", set.size in 3..5)
            assertTrue(set.all { it.masteryMeta?.difficulty == difficulty })
            assertTrue(set.all { it.masteryMeta?.subSkillId == skill.id })
        }
    }
}
