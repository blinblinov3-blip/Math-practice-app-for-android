package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import kotlin.random.Random

/**
 * Generates extended multi-step problems (4-6 derivation steps) and cross-concept
 * synthesis problems combining previously mastered concepts as the learner answers
 * problems accurately and demonstrates conceptual understanding.
 */
object AdaptiveProblemGenerators {

    fun generateMultiStepProblem(
        tier: MathTier,
        variantIndex: Int,
        rng: Random,
        idPrefix: String,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem = when (tier) {
        MathTier.GRADE_6_CCSSM -> AdaptiveMiddleHighGenerators.multiGrade6(variantIndex, rng, idPrefix)
        MathTier.GRADE_7_CCSSM -> AdaptiveMiddleHighGenerators.multiGrade7(variantIndex, rng, idPrefix)
        MathTier.GRADE_8_CCSSM -> AdaptiveMiddleHighGenerators.multiGrade8(variantIndex, rng, idPrefix)
        MathTier.GRADE_9_HS -> AdaptiveMiddleHighGenerators.multiGrade9(highSchoolTrack, variantIndex, rng, idPrefix)
        MathTier.GRADE_10_HS -> AdaptiveMiddleHighGenerators.multiGrade10(highSchoolTrack, variantIndex, rng, idPrefix)
        MathTier.GRADE_11_HS -> AdaptiveMiddleHighGenerators.multiGrade11(highSchoolTrack, variantIndex, rng, idPrefix)
        MathTier.FURTHER_PURE_1 -> AdaptiveFurtherUniGenerators.multiFurtherPure1(variantIndex, rng, idPrefix)
        MathTier.FURTHER_PURE_2 -> AdaptiveFurtherUniGenerators.multiFurtherPure2(variantIndex, rng, idPrefix)
        MathTier.FURTHER_MECHANICS -> AdaptiveFurtherUniGenerators.multiFurtherMechanics(variantIndex, rng, idPrefix)
        MathTier.FURTHER_STATS -> AdaptiveFurtherUniGenerators.multiFurtherStats(variantIndex, rng, idPrefix)
        MathTier.UNI_CALCULUS -> AdaptiveFurtherUniGenerators.multiUniCalculus(variantIndex, rng, idPrefix)
        MathTier.UNI_LINEAR_ALGEBRA -> AdaptiveFurtherUniGenerators.multiUniLinearAlgebra(variantIndex, rng, idPrefix)
        MathTier.UNI_MULTIVARIABLE -> AdaptiveFurtherUniGenerators.multiUniMultivariable(variantIndex, rng, idPrefix)
        MathTier.UNI_ODES_NUMERICAL -> AdaptiveFurtherUniGenerators.multiUniOdesNumerical(variantIndex, rng, idPrefix)
        MathTier.UNI_PROB_STATS -> AdaptiveFurtherUniGenerators.multiUniProbStats(variantIndex, rng, idPrefix)
        MathTier.UNI_FOURIER_PDES -> AdaptiveFurtherUniGenerators.multiUniFourierPdes(variantIndex, rng, idPrefix)
    }

    fun generateCombinedConceptProblem(
        tier: MathTier,
        maxLearnedTierLevel: Int,
        variantIndex: Int,
        rng: Random,
        idPrefix: String,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val effectiveLevel = maxLearnedTierLevel.coerceAtLeast(tier.level)
        val base = when (tier) {
            MathTier.GRADE_6_CCSSM -> AdaptiveMiddleHighGenerators.synthGrade6(variantIndex, rng, idPrefix)
            MathTier.GRADE_7_CCSSM -> AdaptiveMiddleHighGenerators.synthGrade7(variantIndex, rng, idPrefix)
            MathTier.GRADE_8_CCSSM -> AdaptiveMiddleHighGenerators.synthGrade8(variantIndex, rng, idPrefix)
            MathTier.GRADE_9_HS -> AdaptiveMiddleHighGenerators.synthGrade9(highSchoolTrack, variantIndex, rng, idPrefix)
            MathTier.GRADE_10_HS -> AdaptiveMiddleHighGenerators.synthGrade10(highSchoolTrack, variantIndex, rng, idPrefix)
            MathTier.GRADE_11_HS -> AdaptiveMiddleHighGenerators.synthGrade11(highSchoolTrack, variantIndex, rng, idPrefix)
            MathTier.FURTHER_PURE_1 -> AdaptiveFurtherUniGenerators.synthFurtherPure1(variantIndex, rng, idPrefix)
            MathTier.FURTHER_PURE_2 -> AdaptiveFurtherUniGenerators.synthFurtherPure2(variantIndex, rng, idPrefix)
            MathTier.FURTHER_MECHANICS -> AdaptiveFurtherUniGenerators.synthFurtherMechanics(variantIndex, rng, idPrefix)
            MathTier.FURTHER_STATS -> AdaptiveFurtherUniGenerators.synthFurtherStats(variantIndex, rng, idPrefix)
            MathTier.UNI_CALCULUS -> AdaptiveFurtherUniGenerators.synthUniCalculus(variantIndex, rng, idPrefix)
            MathTier.UNI_LINEAR_ALGEBRA -> AdaptiveFurtherUniGenerators.synthUniLinearAlgebra(variantIndex, rng, idPrefix)
            MathTier.UNI_MULTIVARIABLE -> AdaptiveFurtherUniGenerators.synthUniMultivariable(variantIndex, rng, idPrefix)
            MathTier.UNI_ODES_NUMERICAL -> AdaptiveFurtherUniGenerators.synthUniOdesNumerical(variantIndex, rng, idPrefix)
            MathTier.UNI_PROB_STATS -> AdaptiveFurtherUniGenerators.synthUniProbStats(variantIndex, rng, idPrefix)
            MathTier.UNI_FOURIER_PDES -> AdaptiveFurtherUniGenerators.synthUniFourierPdes(variantIndex, rng, idPrefix)
        }
        return if (effectiveLevel > tier.level) {
            base.copy(topicTag = "${base.topicTag} (L$effectiveLevel)")
        } else {
            base
        }
    }
}
