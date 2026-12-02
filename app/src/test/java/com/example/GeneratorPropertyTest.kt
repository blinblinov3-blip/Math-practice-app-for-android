package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.ConceptualGenerators
import com.example.domain.mastery.GeneratorGuards
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

/**
 * Grade-agnostic property checks. Every standard and sub-skill in every catalog file (any grade,
 * any level) is discovered automatically, so a new grade gets the same guarantees with no new
 * test code: the right answer is accepted, options are distinct with the answer exactly once,
 * every distractor names its misconception, numbers are exact (no NaN/Infinity, no repeating
 * decimals, fractions reduced), problems vary, difficulty levels differ, and every lesson has its
 * Rules & why plus understanding (conceptual) items. See CONTENT_CHECKLIST.md.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeneratorPropertyTest {

    companion object {
        /**
         * Pre-existing Grade 7 pilot standards that predate Rules & why and conceptual items.
         * Frozen: the test fails if a code is added here, or if a listed code gains the content
         * (then remove it). New grades must ship complete; they cannot be added to this list.
         */
        val LEGACY_WITHOUT_CONCEPTUAL_CONTENT = setOf("7.RP.A.1", "7.RP.A.2", "7.RP.A.3")
        private const val FROZEN_LEGACY_COUNT = 3
    }

    private val catalog = RpMasteryCatalogSupport.load()
    private val seeds = 1L..120L
    private val kinds = listOf(MasteryItemKind.GUIDED, MasteryItemKind.PRACTICE, MasteryItemKind.MIXED_CHECK, MasteryItemKind.REVIEW)
    private val ugly = Regex("""\d\.\d{4,}""")
    private val broken = Regex("""NaN|Infinity|null|\b-0\b(?![.,]\d)|\+ -|- -|÷ 0(?![.\d])""")
    private val fraction = Regex("""^-?(\d+)/(\d+)$""")

    private fun norm(s: String) = s.trim().lowercase().replace("−", "-").replace(" ", "")

    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

    /** Returns the first property a generated item breaks, or null when it is sound. */
    private fun violation(p: MathProblem, expectedSubSkill: String?): String? {
        val meta = p.masteryMeta ?: return "no mastery metadata"
        val texts = listOf(p.prompt, p.correctAnswer) + p.options
        val frac = fraction.find(p.correctAnswer.trim())
        return when {
            p.prompt.isBlank() || p.correctAnswer.isBlank() -> "blank prompt/answer"
            texts.any { broken.containsMatchIn(it) } -> "broken token in ${texts.first { broken.containsMatchIn(it) }}"
            texts.any { ugly.containsMatchIn(it) } -> "repeating/ugly decimal in ${texts.first { ugly.containsMatchIn(it) }}"
            frac != null && (frac.groupValues[2] == "1" || frac.groupValues[2] == "0" ||
                gcd(frac.groupValues[1].toLong(), frac.groupValues[2].toLong()) != 1L) -> "unreduced fraction answer ${p.correctAnswer}"
            !CurriculumRepository.isAnswerCorrect(p, p.correctAnswer) -> "correct answer rejected"
            expectedSubSkill != null && meta.subSkillId != expectedSubSkill -> "meta sub-skill mismatch"
            meta.taggedChoices.any { it.misconceptionId != null && (norm(it.answer) == norm(p.correctAnswer) || CurriculumRepository.isAnswerCorrect(p, it.answer)) } ->
                "a tagged misconception equals the correct answer ${p.correctAnswer}"
            p.inputType == ProblemInputType.CHOICE && p.options.size !in 2..6 -> "option count ${p.options.size}"
            p.inputType == ProblemInputType.CHOICE && p.options.map(::norm).toSet().size != p.options.size -> "duplicate options ${p.options}"
            p.inputType == ProblemInputType.CHOICE && p.options.count { norm(it) == norm(p.correctAnswer) } != 1 ->
                "correct present ${p.options.count { norm(it) == norm(p.correctAnswer) }}x in ${p.options} (ans ${p.correctAnswer})"
            p.inputType == ProblemInputType.CHOICE && p.options.filter { norm(it) != norm(p.correctAnswer) }.any { CurriculumRepository.isAnswerCorrect(p, it) } ->
                "a distractor is accepted"
            p.inputType == ProblemInputType.CHOICE && meta.taggedChoices.isNotEmpty() &&
                p.options.filter { norm(it) != norm(p.correctAnswer) }.any { o ->
                    meta.taggedChoices.none { norm(it.answer) == norm(o) && it.misconceptionId != null }
                } -> "untagged distractor in ${p.options}"
            !meta.itemKind.let { it == MasteryItemKind.GUIDED || it == MasteryItemKind.PRACTICE } && p.hint.isNotBlank() -> "hint shown on a ${meta.itemKind} item"
            else -> null
        }
    }

    @Test
    fun everyGeneratorInEveryCatalogSatisfiesProperties() {
        val failures = linkedMapOf<String, String>()
        assertTrue("catalog should span more than one grade", catalog.standards.map { it.grade }.toSet().size >= 2)
        PackTestSupport.packsCovering(catalog)
        PackTestSupport.standards().forEach { (pack, standard) ->
            standard.subSkills.forEach { skill ->
                MasteryDifficulty.entries.forEach { difficulty ->
                    kinds.forEach { kind ->
                        for (seed in seeds) {
                            val key = "${skill.id}/$difficulty"
                            if (failures.containsKey(key)) break
                            val p = try {
                                pack.generate(standard, skill, difficulty, kind, Random(seed * 31 + kind.ordinal), "t$seed")
                            } catch (e: Throwable) {
                                failures[key] = "threw ${e::class.simpleName}: ${e.message}"; break
                            }
                            // A mixed check on the anchor sub-skill is a conceptual item for that anchor.
                            violation(p, skill.id)?.let { failures[key] = "$it | seed=$seed kind=$kind | ${p.prompt.take(140)}" }
                            // The guard must never have to fix a generator: check the raw output too.
                            val raw = pack.generateRaw(standard, skill, difficulty, kind, Random(seed * 31 + kind.ordinal), "t$seed")
                            if (GeneratorGuards.sanitize(raw) != raw) failures[key] = "raw generator output needed GeneratorGuards | seed=$seed kind=$kind | ${raw.prompt.take(140)}"
                            violation(raw, skill.id)?.let { failures.putIfAbsent(key, "raw: $it | seed=$seed kind=$kind") }
                        }
                    }
                }
            }
        }
        failures.forEach { (k, v) -> println("GENFAIL $k :: $v") }
        assertTrue("${failures.size} generator property failures (see GENFAIL lines)", failures.isEmpty())
    }

    @Test
    fun everyConceptualTemplateSatisfiesProperties() {
        val failures = linkedMapOf<String, String>()
        PackTestSupport.standards().filter { (pack, s) -> pack.plugin.conceptual.hasConceptual(s.code) }.forEach { (pack, standard) ->
            val concepts = pack.plugin.conceptual
            repeat(concepts.templateCount(standard.code)) { template ->
                MasteryDifficulty.entries.forEach { difficulty ->
                    for (seed in 1L..60L) {
                        val key = "${standard.code}#$template/$difficulty"
                        if (failures.containsKey(key)) break
                        val p = try {
                            concepts.generate(standard, difficulty, MasteryItemKind.MIXED_CHECK, Random(seed), "c$seed", template)!!
                        } catch (e: Throwable) {
                            failures[key] = "threw ${e::class.simpleName}: ${e.message}"; break
                        }
                        val meta = p.masteryMeta!!
                        val problem = violation(p, concepts.anchorFor(standard)!!.id) ?: when {
                            !meta.conceptual -> "not flagged conceptual"
                            p.inputType != ProblemInputType.CHOICE -> "conceptual items are multiple choice"
                            p.options.size < 3 -> "only ${p.options.size} options"
                            meta.taggedChoices.filter { it.misconceptionId != null }.any { it.explanation.isNullOrBlank() } -> "a distractor lacks an explanation"
                            p.solutionSteps.isEmpty() || p.solutionSteps.first().isBlank() -> "no explanation of why"
                            else -> null
                        }
                        problem?.let { failures[key] = "$it | seed=$seed | ${p.prompt.take(140)}" }
                    }
                }
            }
        }
        failures.forEach { (k, v) -> println("CONCEPTFAIL $k :: $v") }
        assertTrue("${failures.size} conceptual item failures (see CONCEPTFAIL lines)", failures.isEmpty())
    }

    @Test
    fun conceptualTemplatesVaryAcrossSeeds() {
        val single = mutableListOf<String>()
        PackTestSupport.standards().filter { (pack, s) -> pack.plugin.conceptual.hasConceptual(s.code) }.forEach { (pack, standard) ->
            repeat(pack.plugin.conceptual.templateCount(standard.code)) { template ->
                MasteryDifficulty.entries.forEach { d ->
                    val n = (1L..40L).map { s ->
                        pack.plugin.conceptual.generate(standard, d, MasteryItemKind.MIXED_CHECK, Random(s), "v", template)!!.prompt
                    }.toSet().size
                    if (n < 2) single += "${standard.code}#$template/$d"
                }
            }
        }
        single.forEach { println("NOVARIETY $it") }
        assertTrue("${single.size} conceptual templates never vary", single.isEmpty())
    }

    /** Every standard in every grade has Rules & why and conceptual items, except the frozen legacy list. */
    @Test
    fun everyStandardTeachesRulesAndChecksUnderstanding() {
        assertEquals("the legacy exemption list is frozen", FROZEN_LEGACY_COUNT, LEGACY_WITHOUT_CONCEPTUAL_CONTENT.size)
        val codes = catalog.standards.map { it.code }.toSet()
        assertTrue("legacy codes must exist", codes.containsAll(LEGACY_WITHOUT_CONCEPTUAL_CONTENT))
        val issues = mutableListOf<String>()
        PackTestSupport.standards().forEach { (pack, s: MasteryStandard) ->
            val legacy = s.code in LEGACY_WITHOUT_CONCEPTUAL_CONTENT
            val hasRules = s.rulesAndWhy.size >= 2 && s.rulesAndWhy.all { it.rule.isNotBlank() && it.why.isNotBlank() }
            val types = pack.plugin.conceptual.conceptTypes(s.code)
            val hasConcepts = types.size >= 3 && types.toSet().size >= 2
            if (legacy) {
                if (hasRules || hasConcepts) issues += "${s.code}: now has content; remove it from LEGACY_WITHOUT_CONCEPTUAL_CONTENT"
            } else {
                if (!hasRules) issues += "${s.code}: needs at least 2 Rules & why entries, each with a why"
                if (!hasConcepts) issues += "${s.code}: needs at least 3 conceptual templates of at least 2 types (has ${types.size})"
                if (pack.plugin.conceptual.anchorFor(s) == null) issues += "${s.code}: no anchor sub-skill for its understanding check"
            }
        }
        // Conceptual content must not point at standards that do not exist.
        (ConceptualGenerators.coveredCodes - codes).forEach { issues += "$it: conceptual templates for an unknown standard" }
        issues.forEach { println("CONTENTFAIL $it") }
        assertTrue("${issues.size} content gaps", issues.isEmpty())
    }

    @Test
    fun everyLessonIsCompleteAndStudentFriendly() {
        assertEquals("expected all 29 Grade 6 standards", 29, catalog.standardsForGrade(6).size)
        val issues = mutableListOf<String>()
        val jargon = Regex("""\b(TODO|TBD|lorem|FIXME)\b""", RegexOption.IGNORE_CASE)
        PackTestSupport.standards().forEach { (_, s) ->
            s.subSkills.forEach { k ->
                val l = k.lesson
                if (l.explanation.isBlank()) issues += "${k.id}: no explanation"
                if (l.recap.isBlank()) issues += "${k.id}: no recap"
                if (l.workedExample.problem.isBlank()) issues += "${k.id}: no worked example"
                if (l.watchOut.isEmpty()) issues += "${k.id}: no watch-out"
                val all = listOf(k.title, k.description, l.explanation, l.recap, l.whyItMatters) + l.watchOut +
                    s.rulesAndWhy.flatMap { listOf(it.rule, it.why) }
                if (all.any { jargon.containsMatchIn(it) }) issues += "${k.id}: placeholder text"
                if (l.explanation.split(Regex("[.!?]")).any { it.trim().split(Regex("\\s+")).size > 45 }) issues += "${k.id}: very long sentence"
            }
        }
        issues.forEach { println("LESSONFAIL $it") }
        assertTrue("${issues.size} lesson issues", issues.isEmpty())
    }

    /** Basic, medium and hard must not draw from the very same pool of problems (a flat ladder). */
    @Test
    fun difficultyLaddersAreNotFlat() {
        val flat = mutableListOf<String>()
        PackTestSupport.standards().forEach { (pack, standard) ->
            standard.subSkills.forEach { skill ->
                val prompts = MasteryDifficulty.entries.associateWith { d ->
                    (1L..60L).map { s -> pack.generate(standard, skill, d, MasteryItemKind.PRACTICE, Random(s), "l$s").prompt }.toSet()
                }
                if (prompts[MasteryDifficulty.BASIC] == prompts[MasteryDifficulty.HARD]) flat += skill.id
            }
        }
        flat.forEach { println("FLATLADDER $it") }
        assertTrue("${flat.size} flat difficulty ladders", flat.isEmpty())
    }

    /** Every sub-skill offers more than one distinct problem at each difficulty. */
    @Test
    fun generatorsHaveVariety() {
        val single = mutableListOf<String>()
        PackTestSupport.standards().forEach { (pack, standard) ->
            standard.subSkills.forEach { skill ->
                MasteryDifficulty.entries.forEach { d ->
                    val n = (1L..60L).map { s -> pack.generate(standard, skill, d, MasteryItemKind.PRACTICE, Random(s), "v$s").let { it.prompt + "|" + it.correctAnswer } }.toSet().size
                    if (n < 2) single += "${skill.id}/$d"
                }
            }
        }
        single.forEach { println("NOVARIETY $it") }
        assertTrue("${single.size} sub-skill difficulties always show the same problem", single.isEmpty())
    }

    /** The unit-test copies of the catalog must match the shipped assets exactly. */
    @Test
    fun testCatalogCopiesMatchTheShippedAssets() {
        listOf("grade6_mastery.json", "rp_mastery_pilot.json").forEach { name ->
            val asset = listOf(File("src/main/assets/curriculum/$name"), File("app/src/main/assets/curriculum/$name")).first { it.exists() }
            val copy = listOf(File("src/test/resources/curriculum/$name"), File("app/src/test/resources/curriculum/$name")).first { it.exists() }
            assertEquals("$name test copy is stale; copy it from src/main/assets/curriculum", asset.readText(), copy.readText())
        }
    }
}
