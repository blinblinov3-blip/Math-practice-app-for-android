package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.MasteryStandardProgressEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MathProgressRepository
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.RpMasteryJson
import kotlin.random.Random
import com.example.domain.mastery.MasteryStage
import com.example.domain.model.MathTier
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Grade6CatalogAndLockTest {

    private val expectedGrade6Codes = listOf(
        "6.RP.A.1", "6.RP.A.2", "6.RP.A.3",
        "6.NS.A.1", "6.NS.B.2", "6.NS.B.3", "6.NS.B.4",
        "6.NS.C.5", "6.NS.C.6", "6.NS.C.7", "6.NS.C.8",
        "6.EE.A.1", "6.EE.A.2", "6.EE.A.3", "6.EE.A.4",
        "6.EE.B.5", "6.EE.B.6", "6.EE.B.7", "6.EE.B.8",
        "6.EE.C.9",
        "6.G.A.1", "6.G.A.2", "6.G.A.3", "6.G.A.4",
        "6.SP.A.1", "6.SP.A.2", "6.SP.A.3",
        "6.SP.B.4", "6.SP.B.5"
    )

    private lateinit var db: AppDatabase
    private lateinit var repository: MathProgressRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MathProgressRepository(db, UserPreferencesRepository(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun mergedCatalogLoadsEveryGrade6Standard() {
        val catalog = RpMasteryJson.loadFromClasspath()
        val grade6 = catalog.standards.filter { it.grade == 6 }.map { it.code }
        assertEquals(expectedGrade6Codes.toSet(), grade6.toSet())
        assertEquals(expectedGrade6Codes, expectedGrade6Codes.filter { it in catalog.standardsByCode })
        assertEquals(expectedGrade6Codes.toSet(), repository.masteryRepository.requiredCodesForTier(1).toSet())
        catalog.standards.filter { it.grade == 6 }.forEach { standard ->
            assertTrue("${standard.code} should have 2–5 sub-skills", standard.subSkills.size in 2..5)
            assertTrue(standard.officialWording.isNotBlank())
            standard.subSkills.forEach { skill ->
                assertTrue(skill.lesson.explanation.isNotBlank())
                assertTrue(skill.lesson.workedExample.problem.isNotBlank())
                assertTrue(skill.lesson.whyItMatters.isNotBlank())
                assertTrue(skill.lesson.watchOut.isNotEmpty())
                assertTrue(skill.lesson.recap.isNotBlank())
                assertTrue(skill.lesson.chunks.isNotEmpty())
            }
        }
        assertEquals(
            "Interpret and compute quotients of fractions, and solve word problems involving division of fractions by fractions, e.g., by using visual fraction models and equations to represent the problem.",
            catalog.standardsByCode.getValue("6.NS.A.1").officialWording
        )
        assertEquals(
            "Find the area of right triangles, other triangles, special quadrilaterals, and polygons by composing into rectangles or decomposing into triangles and other shapes; apply these techniques in the context of solving real-world and mathematical problems.",
            catalog.standardsByCode.getValue("6.G.A.1").officialWording
        )
        assertEquals(
            "Interpret statements of inequality as statements about the relative position of two numbers on a number line diagram.",
            catalog.subSkillsById.getValue("6.NS.C.7.inequality-position").officialWording
        )
        assertEquals(
            "Reporting the number of observations.",
            catalog.subSkillsById.getValue("6.SP.B.5.report-observations").officialWording
        )
    }

    @Test
    fun everyGrade6SubSkillHasAGenerator() {
        val catalog = RpMasteryJson.loadFromClasspath()
        val grade6Skills = catalog.standards.filter { it.grade == 6 }.flatMap { it.subSkills }
        assertEquals(74, grade6Skills.size)
        val failures = mutableListOf<String>()
        grade6Skills.forEach { skill ->
            val hasGen = com.example.domain.mastery.Grade6MasteryGenerators.covers(skill.id) ||
                skill.id.startsWith("6.RP")
            if (!hasGen) failures += "missing generator for ${skill.id}"
            val standard = catalog.standardsByCode.getValue(skill.standardCode)
            MasteryDifficulty.entries.forEach { difficulty ->
                val variants = listOf(11L, 99_917L, 123_456L, 7L).map { seed ->
                    RpMasteryGenerators.generate(
                        standard, skill, difficulty, MasteryItemKind.PRACTICE, Random(seed), "s$seed"
                    )
                }
                val distinct = variants.map { Triple(it.prompt, it.correctAnswer, it.options) }.toSet()
                if (distinct.size < 2) {
                    failures += "${skill.id} $difficulty only ${distinct.size}: ${distinct.first()}"
                }
            }
        }
        assertTrue(failures.joinToString(" | "), failures.isEmpty())
    }

    @Test
    fun dailySetAndProgressionStayOnGrade6UntilMastered() = runBlocking {
        val day = 22001L
        repository.ensureInitialized(day)
        val fromGrade7Request = repository.generateMasteryTargetedDailyProblems(
            tier = MathTier.GRADE_7_CCSSM,
            epochDay = day + 1
        )
        assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, fromGrade7Request.size)
        fromGrade7Request.forEach { problem ->
            val code = problem.masteryMeta!!.standardCode
            assertTrue("daily item $code should stay on Grade 6", code.startsWith("6."))
        }
        assertTrue(
            "daily mix should keep non-RP Grade 6 slots",
            fromGrade7Request.count { !it.masteryMeta!!.standardCode.startsWith("6.RP") } >= 2
        )
        val progression = repository.generateMasteryProgressionProblem(
            tier = MathTier.GRADE_7_CCSSM,
            epochDay = day,
            seed = 7L
        )
        assertNotNull(progression)
        assertTrue(progression!!.masteryMeta!!.standardCode.startsWith("6."))
        assertFalse(repository.canAdvanceFromTier(MathTier.GRADE_6_CCSSM))
        repository.selectActiveTier(day, MathTier.GRADE_7_CCSSM)
        val progress = db.userProgressDao().getUserProgress()!!
        assertEquals(MathTier.GRADE_6_CCSSM.level, progress.currentTierLevel)
        assertEquals(MathTier.GRADE_6_CCSSM.level, progress.highestTierReached)
    }

    @Test
    fun grade7UnlocksOnlyWhenEveryGrade6StandardIsMasteredAndMostlyRetained() = runBlocking {
        repository.masteryRepository.ensureSeeded()
        val codes = repository.masteryRepository.requiredCodesForTier(1)
        assertEquals(expectedGrade6Codes.toSet(), codes.toSet())
        val retainedNeeded = kotlin.math.ceil(codes.size * 0.80).toInt()

        codes.forEach { code ->
            db.masteryDao().upsertStandardProgress(
                MasteryStandardProgressEntity(
                    standardCode = code,
                    stage = MasteryStage.MASTERED.name,
                    updatedAtMillis = 1L
                )
            )
        }
        assertFalse(
            "all mastered but under the 80% retained rule should stay locked",
            repository.canAdvanceFromTier(MathTier.GRADE_6_CCSSM)
        )

        codes.forEachIndexed { index, code ->
            val stage = if (index < retainedNeeded) MasteryStage.RETAINED else MasteryStage.MASTERED
            db.masteryDao().upsertStandardProgress(
                MasteryStandardProgressEntity(
                    standardCode = code,
                    stage = stage.name,
                    updatedAtMillis = 2L
                )
            )
        }
        assertTrue(repository.canAdvanceFromTier(MathTier.GRADE_6_CCSSM))
        val day = 22010L
        repository.selectActiveTier(day, MathTier.GRADE_7_CCSSM)
        val progress = db.userProgressDao().getUserProgress()!!
        assertEquals(MathTier.GRADE_7_CCSSM.level, progress.currentTierLevel)
        val daily = repository.generateMasteryTargetedDailyProblems(
            tier = MathTier.GRADE_7_CCSSM,
            epochDay = day
        )
        assertTrue(daily.isNotEmpty())
        // Once Grade 6 is complete, Grade 7 catalog items may appear.
        assertTrue(daily.all { it.masteryMeta != null })
    }

}
