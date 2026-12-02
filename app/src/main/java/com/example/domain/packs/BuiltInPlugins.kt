package com.example.domain.packs

import com.example.domain.mastery.ConceptType
import com.example.domain.mastery.ConceptualGenerators
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.model.MathProblem
import kotlin.random.Random

/**
 * The Kotlin generators that shipped before packs existed (Grade 6 and the Grade 7 RP preview),
 * exposed as a pack plugin. Behaviour is identical: it calls the very same generator code.
 */
object CcssmBuiltInPlugin : ProblemGeneratorPlugin {
    override val id = "builtin.ccssm"

    override val conceptual: ConceptualItemSource = object : ConceptualItemSource {
        override fun hasConceptual(code: String) = ConceptualGenerators.hasConceptual(code)
        override fun templateCount(code: String) = ConceptualGenerators.templateCount(code)
        override fun conceptTypes(code: String): List<ConceptType> = ConceptualGenerators.conceptTypes(code)
        override fun anchorFor(standard: MasteryStandard) = ConceptualGenerators.anchorFor(standard)
        override fun generate(standard: MasteryStandard, difficulty: MasteryDifficulty, kind: MasteryItemKind, rng: Random, id: String, templateIndex: Int?) =
            ConceptualGenerators.generate(standard, difficulty, kind, rng, id, templateIndex)
    }

    override fun handles(subSkillId: String): Boolean = true

    override fun procedural(standard: MasteryStandard, subSkill: MasterySubSkill, difficulty: MasteryDifficulty, kind: MasteryItemKind, rng: Random, id: String): MathProblem =
        RpMasteryGenerators.generateProcedural(standard, subSkill, difficulty, kind, rng, id)
}

/** Kotlin plugins compiled into this build, by id. A pack manifest names one with "plugin". */
object PackPlugins {
    private val plugins = mutableMapOf<String, ProblemGeneratorPlugin>(CcssmBuiltInPlugin.id to CcssmBuiltInPlugin)

    fun get(id: String): ProblemGeneratorPlugin? = synchronized(plugins) { plugins[id] }

    /** Registers a plugin shipped in a later app version (or a test). */
    fun register(plugin: ProblemGeneratorPlugin) = synchronized(plugins) { plugins[plugin.id] = plugin }
}
