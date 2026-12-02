package com.example.domain.packs

import com.example.domain.mastery.ConceptType
import com.example.domain.mastery.GeneratorGuards
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasterySchedule
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.math.engine.AnswerChecker
import com.example.domain.math.engine.MathEngines
import com.example.domain.model.MathProblem
import kotlin.random.Random

/** The pack format versions this build understands. */
object PackFormat {
    const val SCHEMA_VERSION = 1
    /** This app's versionCode, for a pack's minAppVersionCode check. Kept in step with build.gradle.kts. */
    const val APP_VERSION_CODE = 11
}

/** AVAILABLE packs can be studied; PREVIEW packs are listed as "coming soon" and cannot be opened. */
enum class PackStatus { AVAILABLE, PREVIEW }

/**
 * When the NEXT pack unlocks. With the defaults (the app's rule since 7.0): every standard in this
 * pack mastered and at least 80% of them retained. [standards] narrows the gate to a subset.
 */
data class PackGateRule(
    val allMastered: Boolean = true,
    val retainedFraction: Float = MasterySchedule.RETENTION_THRESHOLD,
    val standards: List<String>? = null
)

data class GradePackManifest(
    val id: String,
    val grade: Int,
    val title: String,
    val subtitle: String = "",
    val version: String,
    val schemaVersion: Int,
    val minAppVersionCode: Int,
    /** Sort position; packs unlock in this order (usually equal to the grade). */
    val order: Int = grade,
    val status: PackStatus = PackStatus.AVAILABLE,
    /** Packs on the same track gate each other (e.g. "ccssm"). */
    val track: String = "ccssm",
    /** Kotlin generator plugin id, or null for a data-only pack. */
    val plugin: String? = null,
    val gate: PackGateRule = PackGateRule(),
    /** Packs whose standards this pack's prerequisites may point at (earlier grades). */
    val requiresPacks: List<String> = emptyList(),
    /** Optional features the pack uses: "katex", "geogebra", "symbolic-answers". */
    val capabilities: Set<String> = emptySet(),
    val license: String = ""
)

/** A named formula. [latex] is for display (KaTeX); [expression] is exact-math DSL ([com.example.domain.math.engine.MathExpr]). */
data class FormulaDefinition(
    val id: String,
    val name: String,
    val latex: String,
    val expression: String,
    val variables: Map<String, String> = emptyMap()
)

/**
 * An interactive GeoGebra construction shown in a lesson (never inside a practice problem, so it
 * can never give away a problem's answer). [commands] are GeoGebra script commands run in order;
 * [fallbackText] describes a static diagram when GeoGebra cannot load (offline).
 */
data class GeoGebraApplet(
    val id: String,
    val title: String,
    val appName: String = "geometry",
    val subSkills: List<String>,
    val commands: List<String>,
    val caption: String,
    val fallbackText: String,
    val showAlgebraInput: Boolean = false
)

/** A pack's understanding ("why") items. */
interface ConceptualItemSource {
    fun hasConceptual(code: String): Boolean
    fun templateCount(code: String): Int
    fun conceptTypes(code: String): List<ConceptType>
    fun anchorFor(standard: MasteryStandard): MasterySubSkill?
    fun generate(
        standard: MasteryStandard,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String,
        templateIndex: Int? = null
    ): MathProblem?

    fun isAnchor(standard: MasteryStandard, subSkill: MasterySubSkill): Boolean =
        hasConceptual(standard.code) && anchorFor(standard)?.id == subSkill.id
}

/**
 * Kotlin generator plugin for packs whose problems need code (graphs, custom numbers). A
 * data-only pack uses [TemplateGeneratorPlugin] instead and needs no Kotlin at all.
 */
interface ProblemGeneratorPlugin {
    val id: String
    val conceptual: ConceptualItemSource

    /** True when this plugin can make problems for [subSkillId]. */
    fun handles(subSkillId: String): Boolean

    /** A raw procedural item (before [GeneratorGuards]); the pack applies the guards. */
    fun procedural(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem
}

data class PackUnit(val number: Int, val title: String, val standards: List<MasteryStandard>)

/** One installed grade pack: its manifest, curriculum, generators, formulas and applets. */
class GradePack(
    val manifest: GradePackManifest,
    /** This pack's standards only, in teaching order. */
    val curriculum: MasteryCurriculum,
    val plugin: ProblemGeneratorPlugin,
    val formulas: List<FormulaDefinition> = emptyList(),
    val applets: List<GeoGebraApplet> = emptyList(),
    val answerChecker: AnswerChecker = MathEngines.checker,
    /** True for packs compiled into the app (their generators predate packs). */
    val builtIn: Boolean = false
) {
    val id: String get() = manifest.id
    val standards: List<MasteryStandard> get() = curriculum.standards

    val units: List<PackUnit> by lazy {
        standards.sortedBy { it.teachingOrder }
            .groupBy { it.unit }
            .toSortedMap()
            .map { (n, list) -> PackUnit(n, list.first().unitTitle.ifBlank { "Unit $n" }, list) }
    }

    /** Standard codes counted by this pack's gate. */
    val gateCodes: List<String> get() = manifest.gate.standards ?: standards.map { it.code }

    fun appletsFor(subSkillId: String): List<GeoGebraApplet> = applets.filter { subSkillId in it.subSkills }

    /**
     * The item a learner sees: an understanding item for the anchor sub-skill's mixed check,
     * otherwise a procedural item; always passed through [GeneratorGuards] (no answer leaks,
     * answer-format line).
     */
    fun generate(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        if (kind == MasteryItemKind.MIXED_CHECK && plugin.conceptual.isAnchor(standard, subSkill)) {
            plugin.conceptual.generate(standard, difficulty, kind, rng, id)?.let { return GeneratorGuards.sanitize(it) }
        }
        return GeneratorGuards.sanitize(generateRaw(standard, subSkill, difficulty, kind, rng, id))
    }

    fun generateRaw(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem = plugin.procedural(standard, subSkill, difficulty, kind, rng, id)
}
