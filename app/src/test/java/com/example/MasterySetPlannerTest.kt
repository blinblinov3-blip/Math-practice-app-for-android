package com.example

import com.example.domain.mastery.MasterySetPlanner
import com.example.domain.mastery.PilotDailyMixer
import com.example.domain.mastery.PilotSlotKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterySetPlannerTest {

    private val pilot = listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3")
    private val nonPilot = listOf("6.NS", "6.EE", "6.G", "6.SP")

    @Test
    fun sixSlotMixStaysNearSixtyTwentyFiveFifteen() {
        val plan = MasterySetPlanner.planDaily(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.1"),
            unmasteredPilot = listOf("6.RP.A.2", "6.RP.A.3"),
            unmasteredNonPilot = nonPilot,
            allPilot = pilot,
            allNonPilot = nonPilot,
            seed = 42L
        )
        val kinds = plan.map { it.kind }
        val expected = PilotDailyMixer.plan(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.1"),
            activeStandardCodes = listOf("6.RP.A.2", "6.RP.A.3") + nonPilot,
            seed = 42L
        )
        assertEquals(6, plan.size)
        assertEquals(expected.reviewCount, kinds.count { it == PilotSlotKind.REVIEW })
        assertTrue(plan.count { !MasterySetPlanner.isRpStandard(it.standardCode) } >= MasterySetPlanner.minNonPilotSlots(nonPilot.size, 6))
    }

    @Test
    fun gradeSixDailyMixKeepsAtLeastTwoNonRpSlots() {
        val seeds = listOf(1L, 7L, 17L, 42L, 99L, 20410L, 99991L)
        seeds.forEach { seed ->
            val plan = MasterySetPlanner.planDaily(
                slotCount = 6,
                dueReviewCodes = listOf("6.RP.A.1", "6.RP.A.2"),
                unmasteredPilot = listOf("6.RP.A.3"),
                unmasteredNonPilot = nonPilot,
                allPilot = pilot,
                allNonPilot = nonPilot,
                seed = seed
            )
            val nonRp = plan.count { !MasterySetPlanner.isRpStandard(it.standardCode) }
            assertTrue("seed $seed only reserved $nonRp non-RP slots: $plan", nonRp >= 2)
            assertTrue(plan.all { it.standardCode in (pilot + nonPilot) })
        }
    }

    @Test
    fun progressionPrefersDueReviewsThenUnmastered() {
        val review = MasterySetPlanner.pickProgressionTarget(
            dueReviewCodes = listOf("6.RP.A.1"),
            unmasteredPilot = listOf("6.RP.A.2"),
            unmasteredNonPilot = listOf("6.NS"),
            allPilot = pilot,
            allNonPilot = nonPilot,
            seed = 5L
        )!!
        assertEquals("6.RP.A.1", review.standardCode)
        assertEquals(PilotSlotKind.REVIEW, review.kind)

        val active = MasterySetPlanner.pickProgressionTarget(
            dueReviewCodes = emptyList(),
            unmasteredPilot = listOf("6.RP.A.2"),
            unmasteredNonPilot = emptyList(),
            allPilot = pilot,
            allNonPilot = nonPilot,
            seed = 5L
        )!!
        assertEquals("6.RP.A.2", active.standardCode)
        assertEquals(PilotSlotKind.ACTIVE, active.kind)
    }
}
