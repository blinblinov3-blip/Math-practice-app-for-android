package com.example.domain.packs

import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.math.PreSubmitCopy
import com.example.domain.math.engine.MathExpr
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

/**
 * Checks a grade pack before it ships (run by the unit tests for every registered pack, and for
 * the test-only sample pack). Returns human-readable problems; an empty list means the pack is fine.
 */
object PackValidator {
    private val idPattern = Regex("""^[a-z0-9][a-z0-9-]{2,63}$""")

    fun validate(
        pack: GradePack,
        registry: GradePackRegistry,
        /** Standards that predate Rules & why and understanding items (frozen; see GeneratorPropertyTest). */
        legacyExempt: Set<String> = emptySet(),
        seeds: LongRange = 1L..12L
    ): List<String> {
        val issues = mutableListOf<String>()
        val m = pack.manifest
        fun bad(msg: String) { issues += "${m.id}: $msg" }

        if (!idPattern.matches(m.id)) bad("id must be lowercase letters, digits and dashes")
        if (m.title.isBlank()) bad("title is blank")
        if (m.version.isBlank()) bad("version is blank")
        if (m.grade !in 0..12) bad("grade ${m.grade} is outside K-12")
        if (m.schemaVersion > PackFormat.SCHEMA_VERSION) bad("schemaVersion ${m.schemaVersion} is newer than ${PackFormat.SCHEMA_VERSION}")
        if (m.minAppVersionCode > PackFormat.APP_VERSION_CODE) bad("needs app version ${m.minAppVersionCode}")
        if (m.gate.retainedFraction !in 0f..1f) bad("gate.retainedFraction must be between 0 and 1")
        m.requiresPacks.forEach { if (registry.pack(it) == null) bad("requires pack '$it', which is not installed") }
        if (pack.standards.isEmpty()) bad("has no standards")

        // Codes and ids are global keys for progress: they must be unique across every pack.
        val otherCodes = registry.packs.filter { it.id != pack.id }.flatMap { p -> p.standards.map { it.code } }.toSet()
        pack.standards.map { it.code }.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.forEach { bad("standard $it is listed twice") }
        pack.standards.filter { it.code in otherCodes }.forEach { bad("standard ${it.code} already belongs to another pack") }
        val skillIds = pack.standards.flatMap { s -> s.subSkills.map { it.id } }
        skillIds.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.forEach { bad("sub-skill $it is listed twice") }

        val visibleCodes = pack.standards.map { it.code }.toSet() +
            (m.requiresPacks.mapNotNull(registry::pack) + listOfNotNull(registry.previous(pack))).flatMap { p -> p.standards.map { it.code } }
        val concept = pack.plugin.conceptual

        pack.standards.forEach { s ->
            val legacy = s.code in legacyExempt
            if (s.unit <= 0) bad("${s.code}: unit number missing")
            if (s.unitTitle.isBlank()) bad("${s.code}: unitTitle missing")
            if (s.teachingOrder <= 0) bad("${s.code}: teachingOrder missing")
            if (s.subSkills.isEmpty()) bad("${s.code}: no sub-skills")
            s.prerequisites.filter { it !in visibleCodes }.forEach { bad("${s.code}: prerequisite $it is not in this pack or an earlier/required pack") }
            if (!legacy) {
                if (s.rulesAndWhy.size < 2 || s.rulesAndWhy.any { it.rule.isBlank() || it.why.isBlank() }) bad("${s.code}: needs at least 2 Rules & why entries, each with a why")
                val types = concept.conceptTypes(s.code)
                if (types.size < 3 || types.toSet().size < 2) bad("${s.code}: needs at least 3 understanding items of at least 2 types (has ${types.size})")
            }
            s.subSkills.forEach { k ->
                val l = k.lesson
                if (l.explanation.isBlank()) bad("${k.id}: lesson has no explanation")
                if (l.recap.isBlank()) bad("${k.id}: lesson has no recap")
                if (l.workedExample.problem.isBlank()) bad("${k.id}: lesson has no worked example")
                if (l.watchOut.isEmpty()) bad("${k.id}: lesson has no watch-out")
                k.requiresStandards.filter { it !in visibleCodes }.forEach { bad("${k.id}: requires unknown standard $it") }
                if (!pack.plugin.handles(k.id)) { bad("${k.id}: no generator or template"); return@forEach }
                sample@ for (d in MasteryDifficulty.entries) for (kind in listOf(MasteryItemKind.GUIDED, MasteryItemKind.PRACTICE, MasteryItemKind.MIXED_CHECK)) for (seed in seeds) {
                    val p = try {
                        pack.generate(s, k, d, kind, Random(seed), "v$seed")
                    } catch (t: Throwable) {
                        bad("${k.id}/$d: generator failed: ${t.message}"); break@sample
                    }
                    val problem = when {
                        p.prompt.isBlank() || p.correctAnswer.isBlank() -> "blank prompt or answer"
                        !pack.answerChecker.isCorrect(p, p.correctAnswer) -> "its own answer '${p.correctAnswer}' is rejected"
                        p.inputType == ProblemInputType.CHOICE && p.options.count { it.trim().equals(p.correctAnswer.trim(), true) } != 1 -> "the answer is not among the options exactly once"
                        p.inputType == ProblemInputType.CHOICE && p.options.map { it.trim().lowercase() }.toSet().size != p.options.size -> "duplicate options ${p.options}"
                        PreSubmitCopy.leaks(p).isNotEmpty() -> "shows its answer before submit (${PreSubmitCopy.leaks(p).first().field})"
                        else -> null
                    }
                    if (problem != null) { bad("${k.id}/$d/$kind seed $seed: $problem"); break@sample }
                }
            }
        }

        pack.formulas.forEach { f ->
            val e = MathExpr.parseOrNull(f.expression)
            if (e == null) bad("formula ${f.id}: expression '${f.expression}' does not parse")
            else (e.variables() - f.variables.keys).forEach { bad("formula ${f.id}: variable '$it' is not described") }
            if (f.latex.isBlank()) bad("formula ${f.id}: no latex for display")
        }
        pack.applets.forEach { a ->
            if (a.commands.isEmpty()) bad("applet ${a.id}: no commands")
            if (a.fallbackText.isBlank()) bad("applet ${a.id}: no fallback text for offline use")
            a.subSkills.filter { it !in skillIds }.forEach { bad("applet ${a.id}: unknown sub-skill $it") }
            if (a.commands.any { Regex("""(?i)^\s*(Execute|SetPerspective\(\s*"?[A-Z]*C|Delete\(\s*All)""").containsMatchIn(it) }) bad("applet ${a.id}: scripting commands are not allowed")
        }
        return issues
    }
}
