package com.example

import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.model.ProblemInputType
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * Property checks across many seeds for every catalog sub-skill: the right answer is accepted,
 * appears exactly once among distinct options, distractors carry misconception tags, and no
 * broken or ugly numbers leak into prompts or answers.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeneratorPropertyTest {

    private val catalog = RpMasteryCatalogSupport.load()
    private val seeds = 1L..120L
    private val kinds = listOf(MasteryItemKind.GUIDED, MasteryItemKind.PRACTICE, MasteryItemKind.MIXED_CHECK, MasteryItemKind.REVIEW)
    private val ugly = Regex("""\d\.\d{4,}""")
    private val broken = Regex("""NaN|Infinity|null|\b-0\b(?![.,]\d)|\+ -|- -|÷ 0(?![.\d])""")

    private fun norm(s: String) = s.trim().lowercase().replace("−", "-").replace(" ", "")

    @Test
    fun everyGeneratorSatisfiesProperties() {
        val failures = linkedMapOf<String, String>()
        // Grade 6 only: the pre-existing Grade 7 RP entries are intentionally left untouched.
        catalog.standards.filter { it.grade == 6 }.forEach { standard ->
            standard.subSkills.forEach { skill ->
                MasteryDifficulty.entries.forEach { difficulty ->
                    kinds.forEach { kind ->
                        for (seed in seeds) {
                            val key = "${skill.id}/$difficulty"
                            if (failures.containsKey(key)) break
                            val p = try {
                                RpMasteryGenerators.generate(standard, skill, difficulty, kind, Random(seed * 31 + kind.ordinal), "t$seed")
                            } catch (e: Throwable) {
                                failures[key] = "threw ${e::class.simpleName}: ${e.message}"; break
                            }
                            val texts = listOf(p.prompt, p.correctAnswer) + p.options
                            val problem = when {
                                p.prompt.isBlank() || p.correctAnswer.isBlank() -> "blank prompt/answer"
                                texts.any { broken.containsMatchIn(it) } -> "broken token in ${texts.first { broken.containsMatchIn(it) }}"
                                texts.any { ugly.containsMatchIn(it) } -> "ugly number in ${texts.first { ugly.containsMatchIn(it) }}"
                                !CurriculumRepository.isAnswerCorrect(p, p.correctAnswer) -> "correct answer rejected"
                                p.masteryMeta?.subSkillId != skill.id -> "meta sub-skill mismatch"
                                p.masteryMeta!!.taggedChoices.any { it.misconceptionId != null && (norm(it.answer) == norm(p.correctAnswer) || CurriculumRepository.isAnswerCorrect(p, it.answer)) } ->
                                    "a tagged misconception equals the correct answer ${p.correctAnswer}"
                                p.inputType == ProblemInputType.CHOICE && p.options.size !in 2..6 -> "option count ${p.options.size}"
                                p.inputType == ProblemInputType.CHOICE && p.options.map(::norm).toSet().size != p.options.size -> "duplicate options ${p.options}"
                                p.inputType == ProblemInputType.CHOICE && p.options.count { norm(it) == norm(p.correctAnswer) } != 1 -> "correct present ${p.options.count { norm(it) == norm(p.correctAnswer) }}x in ${p.options} (ans ${p.correctAnswer})"
                                p.inputType == ProblemInputType.CHOICE && p.options.filter { norm(it) != norm(p.correctAnswer) }.any { CurriculumRepository.isAnswerCorrect(p, it) } -> "a distractor is accepted"
                                p.inputType == ProblemInputType.CHOICE && p.masteryMeta!!.taggedChoices.isNotEmpty() &&
                                    p.options.filter { norm(it) != norm(p.correctAnswer) }.any { o ->
                                        p.masteryMeta!!.taggedChoices.none { norm(it.answer) == norm(o) && it.misconceptionId != null }
                                    } -> "untagged distractor in ${p.options}"
                                else -> null
                            }
                            if (problem != null) failures[key] = "$problem | seed=$seed kind=$kind | ${p.prompt.take(140)}"
                        }
                    }
                }
            }
        }
        failures.forEach { (k, v) -> println("GENFAIL $k :: $v") }
        assertTrue("${failures.size} generator property failures (see GENFAIL lines)", failures.isEmpty())
    }

    @Test
    fun everyGrade6LessonIsCompleteAndStudentFriendly() {
        val grade6 = catalog.standards.filter { it.grade == 6 }
        assertTrue("expected all 29 Grade 6 standards, got ${grade6.size}", grade6.size == 29)
        val issues = mutableListOf<String>()
        val jargon = Regex("""\b(TODO|TBD|lorem|FIXME)\b""", RegexOption.IGNORE_CASE)
        grade6.forEach { s ->
            s.subSkills.forEach { k ->
                val l = k.lesson
                if (l.explanation.isBlank()) issues += "${k.id}: no explanation"
                if (l.recap.isBlank()) issues += "${k.id}: no recap"
                if (l.workedExample == null) issues += "${k.id}: no worked example"
                if (l.watchOut.isEmpty()) issues += "${k.id}: no watch-out"
                val all = listOf(k.title, k.description, l.explanation, l.recap, l.whyItMatters) + l.watchOut
                if (all.any { jargon.containsMatchIn(it) }) issues += "${k.id}: placeholder text"
                if (l.explanation.split(Regex("[.!?]")).any { it.trim().split(Regex("\\s+")).size > 45 }) issues += "${k.id}: very long sentence"
            }
        }
        issues.forEach { println("LESSONFAIL $it") }
        assertTrue("${issues.size} lesson issues", issues.isEmpty())
    }

    /** Basic, medium and hard must not draw from the very same pool of problems (a flat ladder). */
    @Test
    fun grade6DifficultyLaddersAreNotFlat() {
        val flat = mutableListOf<String>()
        catalog.standards.filter { it.grade == 6 }.forEach { standard ->
            standard.subSkills.forEach { skill ->
                val prompts = MasteryDifficulty.entries.associateWith { d ->
                    (1L..60L).map { s -> RpMasteryGenerators.generate(standard, skill, d, MasteryItemKind.PRACTICE, Random(s), "l$s").prompt }.toSet()
                }
                if (prompts[MasteryDifficulty.BASIC] == prompts[MasteryDifficulty.HARD]) flat += skill.id
            }
        }
        flat.forEach { println("FLATLADDER $it") }
        assertTrue("${flat.size} flat difficulty ladders", flat.isEmpty())
    }

    /** Every Grade 6 sub-skill offers more than one distinct problem at each difficulty. */
    @Test
    fun grade6GeneratorsHaveVariety() {
        val single = mutableListOf<String>()
        catalog.standards.filter { it.grade == 6 }.forEach { standard ->
            standard.subSkills.forEach { skill ->
                MasteryDifficulty.entries.forEach { d ->
                    val n = (1L..60L).map { s -> RpMasteryGenerators.generate(standard, skill, d, MasteryItemKind.PRACTICE, Random(s), "v$s").let { it.prompt + "|" + it.correctAnswer } }.toSet().size
                    if (n < 2) single += "${skill.id}/$d"
                }
            }
        }
        single.forEach { println("NOVARIETY $it") }
        assertTrue("${single.size} sub-skill difficulties always show the same problem", single.isEmpty())
    }
}
