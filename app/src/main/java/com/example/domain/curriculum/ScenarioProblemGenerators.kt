package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import kotlin.random.Random

/**
 * Dispatches real-world applied scenario problems (Daily Slots 5 & 6) across
 * Finance, Physics, Engineering, and Data Modeling for all 16 standard-aligned tiers.
 *
 * Pre-submission, users see only pure narrative prose; the underlying mathematical
 * equation is stored in [MathProblem.formulaDisplay] and revealed only if the user
 * opens the optional Hint or submits their answer.
 */
object ScenarioProblemGenerators {

    const val DOMAIN_FINANCE = "Finance"
    const val DOMAIN_PHYSICS = "Physics"
    const val DOMAIN_ENGINEERING = "Engineering"
    const val DOMAIN_DATA = "Data Modeling"

    fun generateScenarioProblem(
        tier: MathTier,
        slotOffset: Int,
        escalationLevel: Int,
        rng: Random,
        idPrefix: String,
        highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): MathProblem {
        val level = escalationLevel.coerceIn(0, 2)
        val slot = slotOffset % 2
        return when (tier.stage) {
            MathStage.MIDDLE_SCHOOL,
            MathStage.HIGH_SCHOOL -> ScenarioMiddleHighGenerators.generate(
                tier = tier,
                highSchoolTrack = highSchoolTrack,
                slot = slot,
                level = level,
                rng = rng,
                id = idPrefix
            )
            MathStage.A_LEVEL_FURTHER -> ScenarioFurtherGenerators.generate(
                tier = tier,
                slot = slot,
                level = level,
                rng = rng,
                id = idPrefix
            )
            MathStage.UNIVERSITY -> ScenarioUniversityGenerators.generate(
                tier = tier,
                slot = slot,
                level = level,
                rng = rng,
                id = idPrefix
            )
        }
    }
}
