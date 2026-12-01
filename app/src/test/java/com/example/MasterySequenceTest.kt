package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.MasteryStandardEntity
import com.example.data.local.MasteryStandardProgressEntity
import com.example.data.repository.MasteryRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.mastery.FakeEpochClock
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.mastery.SubSkillProgress
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasterySequenceTest {

    private val catalog: MasteryCurriculum by lazy { RpMasteryCatalogSupport.load() }

    private val expectedOrder = listOf(
        "6.G.A.1", "6.G.A.4", "6.G.A.3", "6.G.A.2",
        "6.RP.A.1", "6.RP.A.2",
        "6.RP.A.3",
        "6.NS.A.1",
        "6.NS.B.2", "6.NS.B.3", "6.NS.B.4",
        "6.EE.A.1", "6.EE.A.2", "6.EE.A.3", "6.EE.A.4",
        "6.EE.B.5", "6.EE.B.6", "6.EE.B.7", "6.EE.B.8", "6.EE.C.9",
        "6.NS.C.5", "6.NS.C.6", "6.NS.C.7", "6.NS.C.8",
        "6.SP.A.1", "6.SP.A.2", "6.SP.A.3", "6.SP.B.4", "6.SP.B.5"
    )

    private fun stage(code: String, stage: MasteryStage, extra: StandardMasteryProgress.() -> StandardMasteryProgress = { this }) =
        code to StandardMasteryProgress(code, stage = stage, practiceLadderIndex = if (stage.isAtLeast(MasteryStage.PRACTICED)) 3 else 0).extra()

    private fun progressOf(vararg rows: Pair<String, StandardMasteryProgress>) = rows.toMap()

    @Test
    fun grade6IsOrderedAsTheTeachingSequence() {
        val grade6 = catalog.standardsForGrade(6)
        assertEquals(expectedOrder, grade6.map { it.code })
        assertEquals(expectedOrder, grade6.sortedBy { it.teachingOrder }.map { it.code })
        assertEquals((1..29).toList(), grade6.map { it.teachingOrder })
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8),
            grade6.map { it.unit }.distinct()
        )
        assertEquals(
            mapOf(
                1 to listOf("6.G.A.1", "6.G.A.4", "6.G.A.3", "6.G.A.2"),
                2 to listOf("6.RP.A.1", "6.RP.A.2"),
                3 to listOf("6.RP.A.3"),
                4 to listOf("6.NS.A.1"),
                5 to listOf("6.NS.B.2", "6.NS.B.3", "6.NS.B.4"),
                7 to listOf("6.NS.C.5", "6.NS.C.6", "6.NS.C.7", "6.NS.C.8")
            ),
            grade6.groupBy { it.unit }.filterKeys { it != 6 && it != 8 }.mapValues { (_, v) -> v.map { it.code } }
        )
        // Grade 7 content always sorts after every Grade 6 standard.
        assertTrue(catalog.standardsForGrade(7).all { it.teachingOrder > 29 })
        assertEquals(grade6.map { it.code } + catalog.standardsForGrade(7).map { it.code }, catalog.standards.map { it.code })
    }

    @Test
    fun catalogSequencingIsConsistentAndHasNoCycles() {
        assertEquals(emptyList<String>(), MasterySequence.validate(catalog))
        assertNull(MasterySequence.findCycle(catalog))
        // The validator itself must catch a cycle.
        val a = catalog.standardsByCode.getValue("6.NS.B.2")
        val b = catalog.standardsByCode.getValue("6.NS.B.3")
        val cyclic = catalog.copy(
            standards = catalog.standards.map {
                if (it.code == a.code) it.copy(prerequisites = listOf(b.code)) else it
            }
        )
        assertNotNull(MasterySequence.findCycle(cyclic))
        assertTrue(MasterySequence.validate(cyclic).isNotEmpty())
    }

    @Test
    fun crossAreaPrerequisitesAreInPlace() {
        fun prereq(code: String) = catalog.standardsByCode.getValue(code).prerequisites.toSet()
        fun requires(id: String) = catalog.subSkillsById.getValue(id).requiresStandards.toSet()
        assertTrue("6.NS.B.3" in requires("6.RP.A.3c.percent-rate-per-100"))
        assertTrue("6.NS.A.1" in requires("6.RP.A.3d.convert-units"))
        assertTrue("6.NS.B.4" in prereq("6.EE.A.3"))
        assertTrue("6.NS.B.3" in prereq("6.EE.A.2"))
        assertTrue("6.NS.A.1" in prereq("6.EE.B.7"))
        assertTrue("6.NS.B.3" in prereq("6.NS.C.6"))
        assertTrue("6.NS.C.7" in prereq("6.NS.C.8"))
        assertTrue("6.NS.B.3" in prereq("6.SP.B.5"))
        assertTrue("6.NS.B.3" in prereq("6.SP.A.3"))
        assertEquals(setOf("6.G.A.1"), prereq("6.G.A.2"))
        assertEquals(setOf("6.G.A.1"), prereq("6.G.A.3"))
        assertEquals(setOf("6.NS.A.1"), requires("6.G.A.2.volume-formula-fractional"))
        assertEquals(setOf("6.NS.C.8"), requires("6.G.A.3.side-length-from-coords"))
        assertEquals(setOf("6.G.A.3"), requires("6.EE.C.9.table-graph-relate"))
        // Grade 7 links are untouched.
        assertEquals(setOf("6.RP.A.2", "6.RP.A.3"), prereq("7.RP.A.1"))
    }

    @Test
    fun firstUnitIsUnlockedForANewLearner() {
        val none = emptyMap<String, StandardMasteryProgress>()
        val first = catalog.standardsForGrade(6).first()
        assertEquals("6.G.A.1", first.code)
        assertTrue(first.prerequisites.isEmpty())
        assertTrue(MasterySequence.isIntroducible(first, none))
        assertEquals(first.subSkills.size, MasterySequence.unlockedSubSkills(first, none).size)
        // No standard in the catalog is entirely locked behind a later unit: each has an open sub-skill.
        catalog.standards.forEach { s ->
            assertTrue("${s.code} needs an open sub-skill", s.subSkills.any { it.requiresStandards.isEmpty() })
        }
        // Cross-unit sub-skill locks inside geometry only hide those sub-skills, not the standards.
        listOf("6.G.A.2", "6.G.A.3").forEach { code ->
            val open = MasterySequence.unlockedSubSkills(catalog.standardsByCode.getValue(code), none)
            assertTrue("$code should still have open sub-skills", open.isNotEmpty())
        }
        val firstActive = MasterySequence.activeStandards(catalog.standardsForGrade(6), none).map { it.code }
        assertEquals(listOf("6.G.A.1", "6.RP.A.1"), firstActive)
    }

    @Test
    fun activePoolFollowsSequenceAndPrerequisites() {
        val grade6 = catalog.standardsForGrade(6)
        // Geometry ladder done -> the rest of the unit unlocks.
        val afterG1 = progressOf(stage("6.G.A.1", MasteryStage.PRACTICED))
        val pool = MasterySequence.activeStandards(grade6, afterG1).map { it.code }
        assertEquals(listOf("6.G.A.1", "6.G.A.4", "6.G.A.3"), pool)
        // Standards never appear ahead of their prerequisites or far beyond the earliest unfinished unit.
        val mastered = expectedOrder.take(7).associateWith { StandardMasteryProgress(it, stage = MasteryStage.MASTERED) }
        val later = MasterySequence.activeStandards(grade6, mastered).map { it.code }
        assertEquals(listOf("6.NS.A.1", "6.NS.B.2"), later)
        later.forEach { code ->
            val std = catalog.standardsByCode.getValue(code)
            assertTrue(std.prerequisites.all { MasterySequence.isReady(it, mastered) })
        }
        // Stats can't start while the earliest unfinished unit is still geometry.
        assertFalse(MasterySequence.activeStandards(grade6, emptyMap()).any { it.code.startsWith("6.SP") })
    }

    @Test
    fun waitingStandardStepsAsideUntilItsLaterSubSkillUnlocks() {
        val g3 = catalog.standardsByCode.getValue("6.G.A.3")
        val open = MasterySequence.unlockedSubSkills(g3, emptyMap<String, StandardMasteryProgress>()).map { it.id }
        val row = StandardMasteryProgress(
            "6.G.A.3", stage = MasteryStage.PRACTICED, practiceLadderIndex = 3,
            subSkillProgress = open.associateWith { SubSkillProgress(it, "6.G.A.3", mixedCheckPassed = true) }
        )
        val base = progressOf(
            stage("6.G.A.1", MasteryStage.MASTERED),
            "6.G.A.3" to row
        )
        assertTrue(MasterySequence.isWaiting(g3, base))
        assertFalse(MasterySequence.activeStandards(catalog.standardsForGrade(6), base).any { it.code == "6.G.A.3" })
        val unlocked = base + stage("6.NS.C.8", MasteryStage.PRACTICED)
        assertFalse(MasterySequence.isWaiting(g3, unlocked))
        assertTrue(MasterySequence.activeStandards(catalog.standardsForGrade(6), unlocked).any { it.code == "6.G.A.3" })
    }

    private fun dailyFor(progress: Map<String, StandardMasteryProgress>, day: Long, seed: Long) =
        MasteryTargetedProblems.generateDaily(
            tier = MathTier.GRADE_6_CCSSM,
            lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL),
            curriculum = catalog,
            masteryProgress = progress,
            nonPilotProgress = emptyMap(),
            todayEpochDay = day,
            seed = seed,
            slotCount = 6
        )

    @Test
    fun dailyMixOnlyIntroducesUnlockedStandardsAndSubSkillsInSequence() {
        val states = listOf(
            emptyMap<String, StandardMasteryProgress>(),
            progressOf(stage("6.G.A.1", MasteryStage.PRACTICED), stage("6.RP.A.1", MasteryStage.LEARNED)),
            expectedOrder.take(7).associateWith { StandardMasteryProgress(it, stage = MasteryStage.PRACTICED, practiceLadderIndex = 3) },
            expectedOrder.take(11).associateWith { StandardMasteryProgress(it, stage = MasteryStage.MASTERED, nextReviewEpochDay = 99_999L) }
        )
        states.forEachIndexed { stateIndex, progress ->
            val allowed = MasterySequence.activeStandards(catalog.standardsForGrade(6), progress).map { it.code }.toSet()
            (1L..12L).forEach { seed ->
                val problems = dailyFor(progress, day = 30_000L + seed, seed = seed)
                assertEquals(6, problems.size)
                problems.forEach { problem ->
                    val meta = problem.masteryMeta!!
                    val std = catalog.standardsByCode.getValue(meta.standardCode)
                    val skill = catalog.subSkillsById.getValue(meta.subSkillId)
                    val introduced = progress[std.code]?.stage?.let { it != MasteryStage.NOT_STARTED } == true
                    if (std.code !in allowed) {
                        // Anything outside the active pool must be a standard the learner already met.
                        assertTrue("state $stateIndex seed $seed pulled unmet ${std.code}", introduced)
                    }
                    if (meta.itemKind != MasteryItemKind.REVIEW) {
                        assertTrue(
                            "state $stateIndex: ${std.code} prerequisites not ready",
                            MasterySequence.isIntroducible(std, progress)
                        )
                        assertTrue(
                            "state $stateIndex: sub-skill ${skill.id} is still locked",
                            MasterySequence.isSubSkillUnlocked(skill, progress)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun newLearnerDailySetStartsWithGeometryAndRatios() {
        val seen = mutableSetOf<String>()
        (1L..20L).forEach { seed ->
            dailyFor(emptyMap<String, StandardMasteryProgress>(), 31_000L + seed, seed).forEach { seen += it.masteryMeta!!.standardCode }
        }
        assertEquals(setOf("6.G.A.1", "6.RP.A.1"), seen)
        // Within geometry, the two sub-skills locked behind later units never show up on day one.
        (1L..20L).forEach { seed ->
            dailyFor(emptyMap<String, StandardMasteryProgress>(), 31_100L + seed, seed).forEach {
                assertTrue(it.masteryMeta!!.subSkillId in catalog.standardsByCode.getValue(it.masteryMeta!!.standardCode)
                    .subSkills.filter { s -> s.requiresStandards.isEmpty() }.map { s -> s.id })
            }
        }
    }

    @Test
    fun dueReviewsOfLaterStandardsAreNotGatedBySequence() {
        val today = 40_000L
        val progress = progressOf(
            "6.SP.A.1" to StandardMasteryProgress(
                "6.SP.A.1", stage = MasteryStage.MASTERED, practiceLadderIndex = 3,
                nextReviewEpochDay = today - 1
            )
        )
        val hits = (1L..10L).flatMap { seed -> dailyFor(progress, today, seed) }
            .filter { it.masteryMeta!!.standardCode == "6.SP.A.1" }
        assertTrue("a due review should be served regardless of sequence", hits.isNotEmpty())
        assertTrue(hits.all { it.masteryMeta!!.itemKind == MasteryItemKind.REVIEW })
    }

    @Test
    fun reseedUpdatesTeachingOrderWithoutTouchingProgress() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.masteryDao()
            // Simulate an older install: stale sortOrder (old JSON-file order) plus real progress.
            dao.upsertStandards(
                catalog.standards.mapIndexed { i, s ->
                    MasteryStandardEntity(s.code, s.grade, s.clusterCode, s.clusterTitle, s.officialWording, "[]", null, 1000 - i)
                }
            )
            dao.upsertStandardProgress(
                MasteryStandardProgressEntity("6.RP.A.2", stage = MasteryStage.PRACTICED.name, practiceLadderIndex = 3, updatedAtMillis = 5L)
            )
            val repo = MasteryRepository(dao, FakeEpochClock(nowMillis = 1_700_000_000_000L, epochDay = 20_000L), catalog)
            repo.ensureSeeded()
            val rows = dao.getStandards().sortedBy { it.sortOrder }.map { it.code }
            assertEquals(catalog.standards.map { it.code }, rows)
            assertEquals(1, dao.getStandards().first { it.code == "6.G.A.1" }.sortOrder)
            val kept = dao.getStandardProgress("6.RP.A.2")!!
            assertEquals(MasteryStage.PRACTICED.name, kept.stage)
            assertEquals(5L, kept.updatedAtMillis)
            val prereqs = dao.getPrerequisites().filter { it.standardCode == "6.G.A.2" }.map { it.prerequisiteCode }
            assertEquals(listOf("6.G.A.1"), prereqs)
        } finally {
            db.close()
        }
    }

    @Test
    fun laterStandardsAreRecommendedLaterAndLockedSkillsNameWhatTheyBuildOn() {
        val grade6 = catalog.standardsForGrade(6)
        val fresh = MasterySequence.recommendedLater(grade6, emptyMap())
        val active = MasterySequence.activeStandards(grade6, emptyMap()).map { it.code }
        assertTrue(active.none { it in fresh })
        assertTrue("6.SP.B.5" in fresh)
        assertEquals(grade6.size - active.size, fresh.size)

        // Once a later standard has been practiced it is no longer "later".
        val progress = progressOf(stage("6.SP.B.5", MasteryStage.PRACTICED))
        assertFalse("6.SP.B.5" in MasterySequence.recommendedLater(grade6, progress))

        val convert = catalog.standardsByCode.getValue("6.RP.A.3").subSkills.first { it.id == "6.RP.A.3d.convert-units" }
        assertEquals(listOf("6.NS.B.3", "6.NS.A.1"), MasterySequence.buildsOn(convert, emptyMap()))
        assertEquals(listOf("6.NS.A.1"), MasterySequence.buildsOn(convert, progressOf(stage("6.NS.B.3", MasteryStage.PRACTICED))))
        assertTrue(
            MasterySequence.buildsOn(
                convert,
                progressOf(stage("6.NS.B.3", MasteryStage.PRACTICED), stage("6.NS.A.1", MasteryStage.MASTERED))
            ).isEmpty()
        )
    }
}
