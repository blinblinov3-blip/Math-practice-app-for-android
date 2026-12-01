package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import kotlin.math.abs
import kotlin.random.Random

object CurriculumRepository {

    const val DAILY_PROBLEM_COUNT = 6

    /**
     * Builds an adaptive 6-problem daily ramp aligned to CCSSM (6-8),
     * CCSSM Traditional or IB Mathematics (9-11), Cambridge A-Level Further Math 9231 (12),
     * and ABET / NCEES FE (University):
     * - Slots 1-4: Core mastery progression scaling from Standard to Multi-Step (4-6 steps)
     *   and Combined-Concept Synthesis as consecutiveCorrect increases.
     * - Slots 5-6: Real-world applied scenario extraction problems across Finance, Physics,
     *   Engineering, and Data Modeling, escalating through clean prose -> distractors &
     *   multi-step -> cross-concept synthesis as consecutiveCorrect grows.
     */
    fun generateDailyProblems(
        tier: MathTier,
        epochDay: Long,
        consecutiveCorrect: Int = 0,
        maxLearnedTierLevel: Int = tier.level,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): List<MathProblem> {
        val rng = Random(epochDay * 1009L + tier.level * 97L + highSchoolTrack.ordinal * 31L)
        val prevTier = tier.prevTier()
        val effectiveMaxLevel = maxLearnedTierLevel.coerceAtLeast(tier.level)
        val topicCount = tier.standardTopics(highSchoolTrack).size.coerceAtLeast(1)

        val p0 = if (prevTier != null) {
            val prevCount = prevTier.standardTopics(highSchoolTrack).size.coerceAtLeast(1)
            val bridge = if (consecutiveCorrect >= 2) {
                AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = prevTier,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_0_ms",
                    highSchoolTrack = highSchoolTrack
                )
            } else {
                generateProblem(
                    tier = prevTier,
                    highSchoolTrack = highSchoolTrack,
                    variantIndex = (epochDay % prevCount).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_0"
                )
            }
            bridge.copy(
                tier = tier,
                topicTag = "Warm-Up · ${bridge.topicTag}"
            )
        } else {
            generateProblem(tier, highSchoolTrack, 0, rng, "${epochDay}_${tier.level}_0")
        }

        val v1 = (epochDay % topicCount).toInt()
        val v2 = ((epochDay + 1) % topicCount).toInt()
        val v3 = ((epochDay + 2) % topicCount).toInt()

        val coreFour = when {
            consecutiveCorrect >= 4 -> {
                val p1 = AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = tier,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_1_ms",
                    highSchoolTrack = highSchoolTrack
                )
                val p2 = AdaptiveProblemGenerators.generateCombinedConceptProblem(
                    tier = tier,
                    maxLearnedTierLevel = effectiveMaxLevel,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_2_syn",
                    highSchoolTrack = highSchoolTrack
                )
                val p3 = AdaptiveProblemGenerators.generateCombinedConceptProblem(
                    tier = tier,
                    maxLearnedTierLevel = effectiveMaxLevel,
                    variantIndex = ((epochDay + 1) % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_3_syn",
                    highSchoolTrack = highSchoolTrack
                )
                listOf(p0, p1, p2, p3)
            }
            consecutiveCorrect == 3 -> {
                val p1 = AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = tier,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_1_ms",
                    highSchoolTrack = highSchoolTrack
                )
                val p2 = AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = tier,
                    variantIndex = ((epochDay + 1) % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_2_ms",
                    highSchoolTrack = highSchoolTrack
                )
                val p3 = AdaptiveProblemGenerators.generateCombinedConceptProblem(
                    tier = tier,
                    maxLearnedTierLevel = effectiveMaxLevel,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_3_syn",
                    highSchoolTrack = highSchoolTrack
                )
                listOf(p0, p1, p2, p3)
            }
            consecutiveCorrect >= 2 -> {
                val p1 = generateProblem(tier, highSchoolTrack, v1, rng, "${epochDay}_${tier.level}_1")
                val p2 = AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = tier,
                    variantIndex = (epochDay % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_2_ms",
                    highSchoolTrack = highSchoolTrack
                )
                val p3 = AdaptiveProblemGenerators.generateMultiStepProblem(
                    tier = tier,
                    variantIndex = ((epochDay + 1) % 2).toInt(),
                    rng = rng,
                    idPrefix = "${epochDay}_${tier.level}_3_ms",
                    highSchoolTrack = highSchoolTrack
                )
                listOf(p0, p1, p2, p3)
            }
            else -> {
                val p1 = generateProblem(tier, highSchoolTrack, v1, rng, "${epochDay}_${tier.level}_1")
                val p2 = generateProblem(tier, highSchoolTrack, v2, rng, "${epochDay}_${tier.level}_2")
                val p3 = generateProblem(tier, highSchoolTrack, v3, rng, "${epochDay}_${tier.level}_3")
                listOf(p0, p1, p2, p3)
            }
        }

        val scenarioEscalation = when {
            consecutiveCorrect >= 4 -> 2
            consecutiveCorrect >= 2 -> 1
            else -> 0
        }
        val p4 = ScenarioProblemGenerators.generateScenarioProblem(
            tier = tier,
            slotOffset = 0,
            escalationLevel = scenarioEscalation,
            rng = rng,
            idPrefix = "${epochDay}_${tier.level}_4_sc$scenarioEscalation",
            highSchoolTrack = highSchoolTrack
        )
        val p5 = ScenarioProblemGenerators.generateScenarioProblem(
            tier = tier,
            slotOffset = 1,
            escalationLevel = scenarioEscalation,
            rng = rng,
            idPrefix = "${epochDay}_${tier.level}_5_sc$scenarioEscalation",
            highSchoolTrack = highSchoolTrack
        )
        return coreFour + listOf(p4, p5)
    }

    fun generateBonusProblem(
        tier: MathTier,
        seed: Long,
        consecutiveCorrect: Int = 0,
        maxLearnedTierLevel: Int = tier.level,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val rng = Random(seed)
        val effectiveMaxLevel = maxLearnedTierLevel.coerceAtLeast(tier.level)
        val topicCount = tier.standardTopics(highSchoolTrack).size.coerceAtLeast(1)
        return when {
            consecutiveCorrect >= 4 -> {
                if (rng.nextInt(3) == 0) {
                    AdaptiveProblemGenerators.generateMultiStepProblem(
                        tier = tier,
                        variantIndex = rng.nextInt(2),
                        rng = rng,
                        idPrefix = "bonus_ms_$seed",
                        highSchoolTrack = highSchoolTrack
                    )
                } else {
                    AdaptiveProblemGenerators.generateCombinedConceptProblem(
                        tier = tier,
                        maxLearnedTierLevel = effectiveMaxLevel,
                        variantIndex = rng.nextInt(2),
                        rng = rng,
                        idPrefix = "bonus_syn_$seed",
                        highSchoolTrack = highSchoolTrack
                    )
                }
            }
            consecutiveCorrect >= 2 -> {
                if (rng.nextBoolean()) {
                    AdaptiveProblemGenerators.generateMultiStepProblem(
                        tier = tier,
                        variantIndex = rng.nextInt(2),
                        rng = rng,
                        idPrefix = "bonus_ms_$seed",
                        highSchoolTrack = highSchoolTrack
                    )
                } else {
                    AdaptiveProblemGenerators.generateCombinedConceptProblem(
                        tier = tier,
                        maxLearnedTierLevel = effectiveMaxLevel,
                        variantIndex = rng.nextInt(2),
                        rng = rng,
                        idPrefix = "bonus_syn_$seed",
                        highSchoolTrack = highSchoolTrack
                    )
                }
            }
            else -> {
                val variant = rng.nextInt(topicCount)
                generateProblem(
                    tier = tier,
                    highSchoolTrack = highSchoolTrack,
                    variantIndex = variant,
                    rng = rng,
                    idPrefix = "bonus_$seed"
                )
            }
        }
    }

    fun generateProblemVariant(
        tier: MathTier,
        variantIndex: Int,
        seed: Long,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val rng = Random(seed)
        return generateProblem(
            tier = tier,
            highSchoolTrack = highSchoolTrack,
            variantIndex = variantIndex,
            rng = rng,
            idPrefix = "v_${tier.level}_${variantIndex}_$seed"
        )
    }

    fun generateMultiStepVariant(
        tier: MathTier,
        variantIndex: Int,
        seed: Long,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val rng = Random(seed)
        return AdaptiveProblemGenerators.generateMultiStepProblem(
            tier = tier,
            variantIndex = variantIndex,
            rng = rng,
            idPrefix = "ms_${tier.level}_${variantIndex}_$seed",
            highSchoolTrack = highSchoolTrack
        )
    }

    fun generateCombinedConceptVariant(
        tier: MathTier,
        variantIndex: Int,
        seed: Long,
        maxLearnedTierLevel: Int = tier.level,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val rng = Random(seed)
        return AdaptiveProblemGenerators.generateCombinedConceptProblem(
            tier = tier,
            maxLearnedTierLevel = maxLearnedTierLevel,
            variantIndex = variantIndex,
            rng = rng,
            idPrefix = "syn_${tier.level}_${variantIndex}_$seed",
            highSchoolTrack = highSchoolTrack
        )
    }

    fun generateScenarioVariant(
        tier: MathTier,
        slotOffset: Int,
        escalationLevel: Int,
        seed: Long,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val rng = Random(seed)
        return ScenarioProblemGenerators.generateScenarioProblem(
            tier = tier,
            slotOffset = slotOffset,
            escalationLevel = escalationLevel,
            rng = rng,
            idPrefix = "sc_${tier.level}_${slotOffset}_${escalationLevel}_$seed",
            highSchoolTrack = highSchoolTrack
        )
    }

    fun isAnswerCorrect(problem: MathProblem, rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return false

        if (problem.inputType == ProblemInputType.CHOICE) {
            return trimmed.equals(problem.correctAnswer.trim(), ignoreCase = true)
        }

        val normalizedInput = normalizeMathToken(trimmed)
        val candidates = listOf(problem.correctAnswer) + problem.acceptedAliases
        for (candidate in candidates) {
            if (normalizedInput.equals(normalizeMathToken(candidate), ignoreCase = true)) {
                return true
            }
            val parsedUser = parseNumericOrFraction(normalizedInput)
            val parsedCorrect = parseNumericOrFraction(normalizeMathToken(candidate))
            if (parsedUser != null && parsedCorrect != null && abs(parsedUser - parsedCorrect) < 1e-3) {
                return true
            }
        }
        return false
    }

    private fun normalizeMathToken(raw: String): String =
        raw.trim()
            .replace(" ", "")
            .replace("−", "-")
            .replace("π", "pi")
            .lowercase()

    private fun parseNumericOrFraction(token: String): Double? {
        token.toDoubleOrNull()?.let { return it }
        if ('/' in token) {
            val parts = token.split('/')
            if (parts.size == 2) {
                val num = parts[0].toDoubleOrNull()
                val den = parts[1].toDoubleOrNull()
                if (num != null && den != null && abs(den) > 1e-9) {
                    return num / den
                }
            }
        }
        return null
    }

    private fun generateProblem(
        tier: MathTier,
        highSchoolTrack: HighSchoolTrack,
        variantIndex: Int,
        rng: Random,
        idPrefix: String
    ): MathProblem = when (tier.stage) {
        MathStage.MIDDLE_SCHOOL -> MiddleSchoolGenerators.generate(tier, variantIndex, rng, idPrefix)
        MathStage.HIGH_SCHOOL -> HighSchoolGenerators.generate(tier, highSchoolTrack, variantIndex, rng, idPrefix)
        MathStage.A_LEVEL_FURTHER -> FurtherMathGenerators.generate(tier, variantIndex, rng, idPrefix)
        MathStage.UNIVERSITY -> UniversityGenerators.generate(tier, variantIndex, rng, idPrefix)
    }
}
