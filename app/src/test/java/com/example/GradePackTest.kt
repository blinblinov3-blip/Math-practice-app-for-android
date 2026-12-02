package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.math.AnswerGrader
import com.example.domain.packs.GradePack
import com.example.domain.packs.GradePackRegistry
import com.example.domain.packs.GradePacks
import com.example.domain.packs.PackStatus
import com.example.domain.packs.PackValidator
import com.example.domain.packs.ProgressOverviewBuilder
import com.example.domain.packs.GradeChoiceState
import com.example.domain.model.ProblemInputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Grade packs: discovery, the built-in migration, the validator, the data-only sample pack, gating and the DB migration. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GradePackTest {

    private val shipped = PackTestSupport.shipped
    private val sample = PackTestSupport.sample

    @Test
    fun builtInPacksReproduceTheOldCatalogExactly() {
        val old = RpMasteryJson.loadFromClasspath()
        assertEquals(old.standards, shipped.mergedCurriculum().standards)
        val g6 = shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        assertEquals(29, g6.standards.size)
        assertEquals(8, g6.units.size)
        assertEquals((1..8).toList(), g6.units.map { it.number })
        assertEquals(PackStatus.AVAILABLE, g6.manifest.status)
        val g7 = shipped.pack(GradePackRegistry.GRADE_7_PREVIEW_PACK_ID)!!
        assertEquals(PackStatus.PREVIEW, g7.manifest.status)
        assertEquals(listOf("7.RP.A.1", "7.RP.A.2", "7.RP.A.3"), g7.standards.map { it.code })
        // The built-in pack's generator is the same code as before packs.
        val s = g6.standards.first(); val k = s.subSkills.first()
        MasteryItemKind.entries.forEach { kind ->
            assertEquals(
                RpMasteryGenerators.generate(s, k, MasteryDifficulty.MEDIUM, kind, Random(7), "x"),
                g6.generate(s, k, MasteryDifficulty.MEDIUM, kind, Random(7), "x")
            )
        }
    }

    @Test
    fun everyRegisteredPackPassesTheValidator() {
        val issues = PackTestSupport.packs().flatMap {
            PackValidator.validate(it, PackTestSupport.all, legacyExempt = GeneratorPropertyTest.LEGACY_WITHOUT_CONCEPTUAL_CONTENT)
        }
        issues.forEach { println("PACKFAIL $it") }
        assertTrue("${issues.size} pack problems (see PACKFAIL lines)", issues.isEmpty())
    }

    @Test
    fun theValidatorCatchesBrokenPacks() {
        val g6 = shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val brokenStandard = sample.standards.first().let { s ->
            s.copy(rulesAndWhy = emptyList(), subSkills = s.subSkills.map { it.copy(lesson = it.lesson.copy(recap = "")) })
        }
        val broken = GradePack(
            manifest = sample.manifest.copy(id = "Bad Id", schemaVersion = 99),
            curriculum = sample.curriculum.copy(standards = listOf(brokenStandard, g6.standards.first())),
            plugin = sample.plugin,
            formulas = sample.formulas + sample.formulas.first().copy(id = "f", expression = "1/2*b*q"),
            applets = sample.applets.map { it.copy(fallbackText = "", subSkills = listOf("nope")) }
        )
        val issues = PackValidator.validate(broken, GradePackRegistry(shipped.packs + broken)).joinToString("\n")
        listOf("id must be", "schemaVersion", "Rules & why", "no recap", "already belongs to another pack", "variable 'q'", "no fallback text", "unknown sub-skill nope")
            .forEach { assertTrue("expected '$it' in:\n$issues", issues.contains(it)) }
    }

    @Test
    fun aDataOnlyPackLoadsGeneratesAndGrades() {
        assertEquals("test-sample-pack", sample.id)
        assertFalse(sample.builtIn)
        assertEquals(2, sample.formulas.size)
        assertEquals(1, sample.applets.size)
        val byId = sample.standards.flatMap { s -> s.subSkills.map { it.id to (s to it) } }.toMap()

        val (rs, rk) = byId.getValue("SAMPLE.5.A.1.rectangle-area")
        val rect = sample.generate(rs, rk, MasteryDifficulty.BASIC, MasteryItemKind.PRACTICE, Random(3), "r")
        val area = AnswerGrader.parseNumber(rect.correctAnswer)!!
        assertTrue(sample.answerChecker.isCorrect(rect, rect.correctAnswer))
        assertTrue(sample.answerChecker.isCorrect(rect, "${rect.correctAnswer} cm²"))
        assertFalse(sample.answerChecker.isCorrect(rect, (area + com.example.domain.math.Rational.of(1)).toAnswerString()))
        assertTrue(rect.masteryMeta!!.taggedChoices.any { it.misconceptionId == "area_perimeter_confused" })
        assertTrue("no hint on a check item", sample.generate(rs, rk, MasteryDifficulty.BASIC, MasteryItemKind.REVIEW, Random(3), "r").hint.isBlank())

        val (ts, tk) = byId.getValue("SAMPLE.5.A.1.triangle-area-rounded")
        val rounded = (1L..40L).map { sample.generate(ts, tk, MasteryDifficulty.HARD, MasteryItemKind.PRACTICE, Random(it), "t") }
            .first { it.prompt.contains("nearest tenth") }
        assertEquals(1, AnswerGrader.askedPlaces(rounded.prompt))
        assertTrue(sample.answerChecker.isCorrect(rounded, rounded.correctAnswer))

        val (fs, fk) = byId.getValue("SAMPLE.5.A.2.add-fractions")
        val frac = (1L..40L).map { sample.generate(fs, fk, MasteryDifficulty.MEDIUM, MasteryItemKind.PRACTICE, Random(it), "f") }
            .first { '/' in it.correctAnswer }
        assertTrue(frac.prompt.contains("simplest form"))
        assertTrue(sample.answerChecker.isCorrect(frac, frac.correctAnswer))

        val (cs, ck) = byId.getValue("SAMPLE.5.A.2.compare-fractions")
        val choice = sample.generate(cs, ck, MasteryDifficulty.BASIC, MasteryItemKind.PRACTICE, Random(5), "c")
        assertEquals(ProblemInputType.CHOICE, choice.inputType)
        assertEquals(1, choice.options.count { it == choice.correctAnswer })
        assertEquals(choice.options.size, choice.options.toSet().size)

        // The anchor's mixed check is an understanding item from the pack's own data.
        val check = sample.generate(rs, rk, MasteryDifficulty.MEDIUM, MasteryItemKind.MIXED_CHECK, Random(1), "m")
        assertTrue(check.masteryMeta!!.conceptual)
    }

    @Test
    fun theAppRoutesADataPacksStandardsToItsTemplates() {
        val before = GradePacks.registry
        try {
            GradePacks.registry = PackTestSupport.all
            val s = sample.standards.first(); val k = s.subSkills.first()
            val p = RpMasteryGenerators.generate(s, k, MasteryDifficulty.BASIC, MasteryItemKind.PRACTICE, Random(2), "z")
            assertTrue(p.prompt, p.prompt.startsWith("A rectangle is"))
            assertEquals("test-sample-pack", GradePacks.registry.packIdFor(s.code))
            assertEquals(GradePackRegistry.GRADE_6_PACK_ID, GradePacks.registry.packIdFor("6.RP.A.1"))
        } finally {
            GradePacks.registry = before
        }
    }

    @Test
    fun thePackAfterAGradeUnlocksOnlyWhenThatGradesGateIsMet() {
        val g6 = shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val g7 = shipped.pack(GradePackRegistry.GRADE_7_PREVIEW_PACK_ID)!!
        val g7Open = GradePack(g7.manifest.copy(status = PackStatus.AVAILABLE), g7.curriculum, g7.plugin, builtIn = true)
        val registry = GradePackRegistry(listOf(g6, g7Open, sample))
        val codes = g6.gateCodes
        fun progress(mastered: Int, retained: Int) = codes.mapIndexed { i, c ->
            c to StandardMasteryProgress(c).copy(stage = when { i < retained -> MasteryStage.RETAINED; i < mastered -> MasteryStage.MASTERED; else -> MasteryStage.PRACTICED })
        }.toMap()

        assertTrue(registry.isUnlocked(g6, emptyMap()))
        assertTrue("other tracks do not gate Grade 6", registry.isUnlocked(sample, emptyMap()))
        assertFalse(registry.isUnlocked(g7Open, progress(28, 28)))
        assertFalse(registry.isUnlocked(g7Open, progress(29, 23)))
        assertTrue(registry.isUnlocked(g7Open, progress(29, 24)))
        // The shipped Grade 7 pack is a preview: listed as coming soon, never open.
        assertFalse(shipped.isUnlocked(g7, progress(29, 29)))
        val choices = ProgressOverviewBuilder.choices(shipped, progress(29, 29))
        assertEquals(GradeChoiceState.COMING_SOON, choices.first { it.pack.id == g7.id }.state)
        assertEquals(GradeChoiceState.OPEN, choices.first { it.pack.id == g6.id }.state)
    }

    @Test
    fun overviewCountsUnitsStagesAndTheUnlockMeter() {
        val g6 = shipped.pack(GradePackRegistry.GRADE_6_PACK_ID)!!
        val today = 20_000L
        val first = g6.units.first().standards
        val progress = mapOf(
            first[0].code to StandardMasteryProgress(first[0].code).copy(stage = MasteryStage.MASTERED, nextReviewEpochDay = today - 1),
            first[1].code to StandardMasteryProgress(first[1].code).copy(stage = MasteryStage.RETAINED, nextReviewEpochDay = today + 5)
        )
        val splits = mapOf(first[0].code to com.example.domain.stats.UnderstandingSplit(4, 3, 2, 1))
        val o = ProgressOverviewBuilder.build(shipped, g6, progress, splits, today)
        assertEquals(29, o.total)
        assertEquals(8, o.units.size)
        val u1 = o.units.first()
        assertEquals(1, u1.reviewsDue)
        assertEquals(0.75f, u1.procedureAccuracy!!, 1e-6f)
        assertEquals(0.5f, u1.understandingAccuracy!!, 1e-6f)
        assertEquals(1, o.count(MasteryStage.MASTERED))
        assertEquals(1, o.count(MasteryStage.RETAINED))
        val meter = assertNotNull(o.unlock).let { o.unlock!! }
        assertEquals("Grade 7", meter.nextTitle)
        assertEquals(29, meter.required)
        assertEquals(2, meter.mastered)
        assertEquals(1, meter.retained)
        assertEquals(24, meter.retainedNeeded)
    }

    @Test
    fun migration19To20KeepsEveryRowAndTagsItsPack() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val room = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        fun info(db: SupportSQLiteDatabase, table: String): List<String> = db.query("PRAGMA table_info(`$table`)").use { c ->
            buildList { while (c.moveToNext()) add("${c.getString(1)}:${c.getString(2)}:${c.getInt(3)}:${c.getString(4)}:${c.getInt(5)}") }
        }
        val tables = mapOf("mastery_standard_progress" to "standardCode", "mastery_sub_skill_progress" to "subSkillId")
        val expected = tables.keys.associateWith { info(room.openHelper.writableDatabase, it) }
        room.close()

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context).name(null).callback(object : SupportSQLiteOpenHelper.Callback(19) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }).build()
        )
        val raw = helper.writableDatabase
        // Build the v19 tables: Room's v20 columns without packId.
        tables.forEach { (table, key) ->
            val cols = expected.getValue(table).map { it.split(":") }.filter { it[0] != "packId" }
            val defs = cols.joinToString(", ") { c -> "`${c[0]}` ${c[1]}" + (if (c[2] == "1") " NOT NULL" else "") + (if (c[3] != "null") " DEFAULT ${c[3]}" else "") }
            raw.execSQL("CREATE TABLE `$table` ($defs, PRIMARY KEY(`$key`))")
        }
        raw.execSQL("INSERT INTO mastery_standard_progress (standardCode, stage, practiceLadderIndex, consecutiveMisses, reviewIndex, updatedAtMillis) VALUES ('6.RP.A.1','RETAINED',3,0,2,5), ('7.RP.A.2','PRACTICED',1,0,0,6)")
        raw.execSQL("INSERT INTO mastery_sub_skill_progress (subSkillId, standardCode, attemptCount, correctCount, consecutiveCorrect, mixedCheckPassed, updatedAtMillis) VALUES ('6.RP.A.1.ratio-language','6.RP.A.1',9,8,3,1,5)")

        AppDatabase.MIGRATION_19_20.migrate(raw)

        tables.keys.forEach { assertEquals("$it matches Room's schema", expected.getValue(it), info(raw, it)) }
        raw.query("SELECT standardCode, stage, reviewIndex, packId FROM mastery_standard_progress ORDER BY standardCode").use { c ->
            val rows = buildList { while (c.moveToNext()) add("${c.getString(0)}|${c.getString(1)}|${c.getInt(2)}|${c.getString(3)}") }
            assertEquals(listOf("6.RP.A.1|RETAINED|2|ccssm-grade-6", "7.RP.A.2|PRACTICED|0|ccssm-grade-7-rp-preview"), rows)
        }
        raw.query("SELECT correctCount, packId FROM mastery_sub_skill_progress").use { c ->
            assertTrue(c.moveToFirst()); assertEquals(8, c.getInt(0)); assertEquals("ccssm-grade-6", c.getString(1))
        }
        helper.close()
    }
}
