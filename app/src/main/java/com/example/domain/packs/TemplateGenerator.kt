package com.example.domain.packs

import com.example.domain.mastery.ConceptType
import com.example.domain.mastery.GeneratorGuards
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryProblemMeta
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.mastery.MasteryTargetedProblems
import com.example.domain.math.PreSubmitCopy
import com.example.domain.mastery.complexity
import com.example.domain.mastery.hintsAllowed
import com.example.domain.mastery.TaggedChoice
import com.example.domain.math.Rational
import com.example.domain.math.engine.MathExpr
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

/** How a parameter is drawn: an integer range per difficulty, a list of choices, or a formula of earlier parameters. */
sealed class ParamSpec {
    data class IntRange(val byDifficulty: Map<MasteryDifficulty, Triple<Long, Long, Long>>) : ParamSpec()
    data class Choices(val byDifficulty: Map<MasteryDifficulty, List<Rational>>) : ParamSpec()
    data class Derived(val expression: String) : ParamSpec()
}

/** How the exact answer is written. */
data class AnswerFormat(
    /** "exact" (integer or terminating decimal only), "decimal" (rounded to [places]), "fraction" (simplest form), "expression" (algebra). */
    val type: String = "exact",
    val places: Int? = null
)

data class DistractorTemplate(val answer: String, val misconception: String, val explanation: String)

/** One data-driven problem template (see docs/GRADE_PACKS.md). */
data class ProblemTemplate(
    val id: String,
    val subSkill: String,
    val inputType: ProblemInputType,
    val difficulties: Set<MasteryDifficulty>,
    val params: LinkedHashMap<String, ParamSpec>,
    val constraints: List<String>,
    val prompt: String,
    val answer: String,
    val format: AnswerFormat,
    val unit: String?,
    val formula: String,
    val hint: String,
    val steps: List<String>,
    val distractors: List<DistractorTemplate>
)

/** One data-driven understanding item. Text may use {param} and {=expression}. */
data class ConceptualTemplate(
    val standard: String,
    val type: ConceptType,
    val params: LinkedHashMap<String, ParamSpec>,
    val constraints: List<String>,
    val prompt: String,
    val correct: String,
    val why: String,
    val wrong: List<DistractorTemplate>
)

class TemplateException(message: String) : IllegalStateException(message)

/** Draws parameters and fills text for data-driven templates, with exact arithmetic throughout. */
object TemplateEngine {
    private const val MAX_TRIES = 300

    fun sample(params: Map<String, ParamSpec>, constraints: List<String>, difficulty: MasteryDifficulty, rng: Random, what: String): Map<String, Rational> {
        val parsed = constraints.map { c -> MathExpr.parseOrNull(c) ?: throw TemplateException("$what: constraint '$c' does not parse") }
        repeat(MAX_TRIES) {
            val vars = linkedMapOf<String, Rational>()
            var ok = true
            for ((name, spec) in params) {
                val v = when (spec) {
                    is ParamSpec.IntRange -> {
                        val (lo, hi, step) = spec.byDifficulty[difficulty] ?: spec.byDifficulty.values.first()
                        val n = ((hi - lo) / step) + 1
                        Rational.of(lo + step * rng.nextLong(0, n))
                    }
                    is ParamSpec.Choices -> (spec.byDifficulty[difficulty] ?: spec.byDifficulty.values.first()).random(rng)
                    is ParamSpec.Derived -> MathExpr.eval(spec.expression, vars)
                }
                if (v == null) { ok = false; break }
                vars[name] = v
            }
            if (ok && parsed.all { it.eval(vars) == MathExpr.ONE }) return vars
        }
        throw TemplateException("$what: no parameters satisfy the constraints after $MAX_TRIES tries")
    }

    private val placeholder = Regex("""\{(=?)([^{}]+)\}""")

    /**
     * Replaces {name} with a parameter and {=expr} with its exact value. A `|fraction` suffix
     * ({=a/b+c/d|fraction}) writes the value as a reduced fraction instead of a decimal.
     */
    fun fill(text: String, vars: Map<String, Rational>, what: String): String = placeholder.replace(text) { m ->
        val body = m.groupValues[2].substringBefore('|').trim()
        val asFraction = m.groupValues[2].substringAfter('|', "").trim() == "fraction"
        val value = if (m.groupValues[1] == "=") {
            MathExpr.eval(body, vars) ?: throw TemplateException("$what: '{=$body}' has no exact value")
        } else {
            vars[body] ?: throw TemplateException("$what: unknown parameter {$body}")
        }
        if (asFraction) value.toString().replace("-", "−") else show(value)
    }

    /** Integers and terminating decimals as decimals; anything else as a reduced fraction. */
    fun show(v: Rational): String = v.toAnswerString().let { if (it.startsWith("-")) "−" + it.drop(1) else it }

    fun placeWord(places: Int): String = when (places) {
        0 -> "whole number"
        1 -> "tenth"
        2 -> "hundredth"
        3 -> "thousandth"
        else -> throw TemplateException("rounding to $places places is not supported")
    }

    /** The answer string for [value] under [format], or null when the format cannot express it exactly. */
    fun formatAnswer(value: Rational, format: AnswerFormat): String? = when (format.type) {
        "decimal" -> value.roundTo(format.places ?: throw TemplateException("decimal format needs places")).toAnswerString()
        "fraction" -> value.toString()
        "exact" -> if (value.decimalPlaces != null) value.toAnswerString() else null
        else -> throw TemplateException("unknown answer format '${format.type}'")
    }

    /** The instruction the question must carry for [format], or "" when none is needed. */
    fun formatInstruction(value: Rational, format: AnswerFormat): String = when (format.type) {
        "decimal" -> {
            val p = format.places!!
            if (value.decimalPlaces == null || value.decimalPlaces!! > p) " Round to the nearest ${placeWord(p)}." else ""
        }
        "fraction" -> if (value.isInteger) "" else " Give your answer as a fraction in simplest form."
        else -> ""
    }
}

/** A [ProblemGeneratorPlugin] driven entirely by a pack's JSON templates. */
class TemplateGeneratorPlugin(
    private val packId: String,
    private val templates: List<ProblemTemplate>,
    conceptualTemplates: List<ConceptualTemplate>
) : ProblemGeneratorPlugin {
    override val id = "templates:$packId"

    private val bySkill = templates.groupBy { it.subSkill }

    override fun handles(subSkillId: String) = bySkill.containsKey(subSkillId)

    fun templatesFor(subSkillId: String): List<ProblemTemplate> = bySkill[subSkillId].orEmpty()

    override fun procedural(standard: MasteryStandard, subSkill: MasterySubSkill, difficulty: MasteryDifficulty, kind: MasteryItemKind, rng: Random, id: String): MathProblem {
        val options = bySkill[subSkill.id] ?: throw TemplateException("$packId: no template for ${subSkill.id}")
        val forLevel = options.filter { difficulty in it.difficulties }.ifEmpty { options }
        return build(forLevel.random(rng), standard, subSkill, difficulty, kind, rng, id)
    }

    fun build(t: ProblemTemplate, standard: MasteryStandard, subSkill: MasterySubSkill, difficulty: MasteryDifficulty, kind: MasteryItemKind, rng: Random, id: String): MathProblem {
        val what = "$packId/${t.id}"
        repeat(50) {
            val vars = TemplateEngine.sample(t.params, t.constraints, difficulty, rng, what)
            val exact = MathExpr.eval(t.answer, vars) ?: throw TemplateException("$what: answer '${t.answer}' has no exact value")
            val answer = TemplateEngine.formatAnswer(exact, t.format) ?: return@repeat // e.g. 1/3 with an "exact" format: draw again
            val tagged = t.distractors.mapNotNull { d ->
                val v = MathExpr.eval(d.answer, vars) ?: return@mapNotNull null
                val text = TemplateEngine.formatAnswer(v, t.format.copy(type = if (t.format.type == "exact" && v.decimalPlaces == null) "fraction" else t.format.type)) ?: return@mapNotNull null
                if (text == answer) null else TaggedChoice(text, d.misconception, TemplateEngine.fill(d.explanation, vars, what))
            }.distinctBy { it.answer }
            if (t.inputType == ProblemInputType.CHOICE && tagged.size < 2) return@repeat
            val prompt = TemplateEngine.fill(t.prompt, vars, what) + TemplateEngine.formatInstruction(exact, t.format)
            val steps = t.steps.map { TemplateEngine.fill(it, vars, what) }
            val aliases = buildList {
                if (t.unit != null) add("$answer ${t.unit}")
                if (t.format.type == "fraction" && exact.decimalPlaces != null && !exact.isInteger) add(exact.toAnswerString())
            }
            val choices = (listOf(TaggedChoice(answer)) + tagged).shuffled(rng)
            val raw = MathProblem(
                id = id,
                tier = standard.tier,
                topicTag = "[${standard.code}] ${subSkill.title}",
                prompt = if (t.inputType == ProblemInputType.NUMERIC) GeneratorGuards.promptWithAnswerFormat(prompt, answer) else prompt,
                formulaDisplay = t.formula,
                inputType = t.inputType,
                options = if (t.inputType == ProblemInputType.CHOICE) choices.map { it.answer } else emptyList(),
                correctAnswer = answer,
                acceptedAliases = aliases,
                hint = if (kind.hintsAllowed) t.hint else "",
                solutionSteps = steps,
                complexity = difficulty.complexity,
                masteryMeta = MasteryProblemMeta(
                    standardCode = standard.code,
                    subSkillId = subSkill.id,
                    difficulty = difficulty,
                    itemKind = kind,
                    hintsAllowed = kind.hintsAllowed,
                    taggedChoices = if (t.inputType == ProblemInputType.CHOICE) choices else tagged,
                    skillTitle = subSkill.title,
                    stepLabel = MasteryTargetedProblems.defaultStepLabel(kind, difficulty)
                )
            )
            return PreSubmitCopy.sanitized(raw)
        }
        throw TemplateException("$what: could not draw an answer that fits format '${t.format.type}'")
    }

    override val conceptual: ConceptualItemSource = object : ConceptualItemSource {
        private val byStandard = conceptualTemplates.groupBy { it.standard }
        override fun hasConceptual(code: String) = byStandard.containsKey(code)
        override fun templateCount(code: String) = byStandard[code]?.size ?: 0
        override fun conceptTypes(code: String) = byStandard[code].orEmpty().map { it.type }
        override fun anchorFor(standard: MasteryStandard): MasterySubSkill? =
            standard.subSkills.sortedBy { it.sortOrder }.firstOrNull { it.requiresStandards.isEmpty() } ?: standard.subSkills.firstOrNull()

        override fun generate(standard: MasteryStandard, difficulty: MasteryDifficulty, kind: MasteryItemKind, rng: Random, id: String, templateIndex: Int?): MathProblem? {
            val list = byStandard[standard.code] ?: return null
            val anchor = anchorFor(standard) ?: return null
            val t = list[(templateIndex ?: rng.nextInt(list.size)).mod(list.size)]
            val what = "$packId/${standard.code}#${list.indexOf(t)}"
            val vars = TemplateEngine.sample(t.params, t.constraints, difficulty, rng, what)
            val correct = TemplateEngine.fill(t.correct, vars, what)
            val why = TemplateEngine.fill(t.why, vars, what)
            val wrong = t.wrong.map { TaggedChoice(TemplateEngine.fill(it.answer, vars, what), it.misconception, TemplateEngine.fill(it.explanation, vars, what)) }
                .filter { it.answer.trim() != correct.trim() }
                .distinctBy { it.answer.trim().lowercase() }
            val choices = (listOf(TaggedChoice(correct, null, why)) + wrong).shuffled(rng)
            return MathProblem(
                id = id,
                tier = standard.tier,
                topicTag = "[${standard.code}] ${anchor.title}",
                prompt = TemplateEngine.fill(t.prompt, vars, what),
                formulaDisplay = t.type.label,
                inputType = ProblemInputType.CHOICE,
                options = choices.map { it.answer },
                correctAnswer = correct,
                hint = if (kind.hintsAllowed) why else "",
                solutionSteps = listOf(why),
                complexity = difficulty.complexity,
                masteryMeta = MasteryProblemMeta(
                    standardCode = standard.code,
                    subSkillId = anchor.id,
                    difficulty = difficulty,
                    itemKind = kind,
                    hintsAllowed = kind.hintsAllowed,
                    taggedChoices = choices,
                    skillTitle = anchor.title,
                    stepLabel = "Understanding check · ${t.type.label}",
                    conceptual = true
                )
            )
        }
    }
}
