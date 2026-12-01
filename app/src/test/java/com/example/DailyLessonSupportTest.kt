package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.DailyLessonSupport
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.mastery.SubSkillProgress
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyLessonSupportTest {

    private val catalog = RpMasteryCatalogSupport.load()
    private val track = HighSchoolTrack.CCSSM_TRADITIONAL

    @Test
    fun clusterTaggedDailyProblemMapsToPilotStandards() {
        val problem = CurriculumRepository.generateProblemVariant(
            tier = MathTier.GRADE_6_CCSSM,
            variantIndex = 0,
            seed = 20481L,
            highSchoolTrack = track
        )
        val links = DailyLessonSupport.linksForProblem(problem, catalog, track)
        val codes = links.map { it.standardCode }
        assertTrue("Expected RP standards for ${problem.topicTag}, got $codes", codes.containsAll(listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3")))
        assertTrue(links.all { it.subSkillId == null })
        assertTrue(links.any { it.chipLabel.contains("Unit rates") && it.chipLabel.contains("6.RP.A.2") })
    }

    @Test
    fun pilotGeneratedProblemMapsToItsSubSkill() {
        val standard = catalog.standardsByCode.getValue("6.RP.A.2")
        val skill = standard.subSkills.first { it.id.contains("unit-rate") }
        val problem = RpMasteryGenerators.generate(
            standard, skill, MasteryDifficulty.BASIC, MasteryItemKind.PRACTICE, Random(7L), "daily-map"
        )
        val links = DailyLessonSupport.linksForProblem(problem, catalog, track)
        assertEquals(1, links.size)
        assertEquals(skill.id, links.single().subSkillId)
        assertEquals(standard.code, links.single().standardCode)
        assertTrue(links.single().chipLabel.startsWith("Learn: "))
        assertTrue(links.single().chipLabel.contains(standard.code))
    }

    @Test
    fun setWithSeveralSkillsListsEachOnce() {
        val rp = CurriculumRepository.generateProblemVariant(
            tier = MathTier.GRADE_6_CCSSM, variantIndex = 0, seed = 1L, highSchoolTrack = track
        )
        val ns = CurriculumRepository.generateProblemVariant(
            tier = MathTier.GRADE_6_CCSSM, variantIndex = 1, seed = 1L, highSchoolTrack = track
        )
        val links = DailyLessonSupport.linksForProblems(listOf(rp, ns, rp), catalog, track)
        val keys = links.map { it.navigationKey }
        assertEquals(keys.distinct(), keys)
        assertTrue(keys.contains("6.RP.A.2"))
        assertTrue(keys.any { it.startsWith("6.NS") || it == "6.NS" })
    }

    @Test
    fun lessonReadUsesSubSkillOrStandardOpenFlags() {
        val standard = catalog.standardsByCode.getValue("6.RP.A.2")
        val skill = standard.subSkills.first()
        val link = DailyLessonSupport.linksForProblem(
            RpMasteryGenerators.generate(
                standard, skill, MasteryDifficulty.BASIC, MasteryItemKind.PRACTICE, Random(1L), "id"
            ),
            catalog,
            track
        ).single()
        assertFalse(DailyLessonSupport.isLessonRead(link, emptyMap(), emptySet()))
        val openedSkill = StandardMasteryProgress(
            standardCode = standard.code,
            subSkillProgress = mapOf(
                skill.id to SubSkillProgress(
                    subSkillId = skill.id,
                    standardCode = standard.code,
                    lessonOpenedAtMillis = 5L
                )
            )
        )
        assertTrue(DailyLessonSupport.isLessonRead(link, mapOf(standard.code to openedSkill), emptySet()))
        val openedStandard = StandardMasteryProgress(
            standardCode = standard.code,
            stage = MasteryStage.LEARNED,
            lessonOpenedAtMillis = 5L
        )
        assertTrue(DailyLessonSupport.isLessonRead(link, mapOf(standard.code to openedStandard), emptySet()))
        assertTrue(DailyLessonSupport.isLessonRead(link, emptyMap(), setOf(standard.code)))
    }

    @Test
    fun dailyBriefIsStableForTheSameDayAndProblemsAndMatchesThoseSkills() {
        val problems = CurriculumRepository.generateDailyProblems(
            tier = MathTier.GRADE_6_CCSSM,
            epochDay = 20_500L,
            consecutiveCorrect = 0,
            maxLearnedTierLevel = 1,
            highSchoolTrack = track
        )
        val first = DailyLessonSupport.buildDailyBrief(20_500L, problems, catalog, track)
        val second = DailyLessonSupport.buildDailyBrief(20_500L, problems, catalog, track)
        assertEquals(first, second)
        assertEquals(20_500L, first.epochDay)
        val expectedKeys = DailyLessonSupport.linksForProblems(problems, catalog, track).map { it.navigationKey }
        assertEquals(expectedKeys, first.sections.map { it.link.navigationKey })
        assertTrue(first.sections.isNotEmpty())
        first.sections.forEach { section ->
            assertTrue(section.refresher.isNotBlank())
            assertTrue(section.keyRule.isNotBlank())
            assertTrue(section.watchOut.isNotBlank())
        }

        val nextDay = DailyLessonSupport.buildDailyBrief(20_501L, problems, catalog, track)
        assertEquals(20_501L, nextDay.epochDay)
        assertEquals(first.sections, nextDay.sections)

        val otherProblems = CurriculumRepository.generateDailyProblems(
            tier = MathTier.GRADE_6_CCSSM,
            epochDay = 20_600L,
            consecutiveCorrect = 0,
            maxLearnedTierLevel = 1,
            highSchoolTrack = track
        )
        val otherBrief = DailyLessonSupport.buildDailyBrief(20_600L, otherProblems, catalog, track)
        val otherKeys = DailyLessonSupport.linksForProblems(otherProblems, catalog, track).map { it.navigationKey }
        assertEquals(otherKeys, otherBrief.sections.map { it.link.navigationKey })
    }
}
