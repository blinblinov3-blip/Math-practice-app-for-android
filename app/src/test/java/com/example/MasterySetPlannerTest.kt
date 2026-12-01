package com.example

import com.example.domain.mastery.MasterySetPlanner
import com.example.domain.mastery.PilotDailyMixer
import com.example.domain.mastery.PilotSlotKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterySetPlannerTest {

    private val catalog = setOf("6.G.A.1", "6.G.A.4", "6.RP.A.1", "6.RP.A.2", "6.NS.B.2")

    @Test
    fun sixSlotMixStaysNearSixtyTwentyFiveFifteen() {
        val active = listOf("6.G.A.1", "6.RP.A.1", "6.NS.B.2")
        val plan = MasterySetPlanner.planDaily(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.2"),
            activeCodes = active,
            interleaveCodes = listOf("6.RP.A.2") + active,
            catalogCodes = catalog,
            seed = 42L
        )
        val expected = PilotDailyMixer.plan(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.2"),
            activeStandardCodes = active,
            seed = 42L
        )
        val kinds = plan.map { it.kind }
        assertEquals(6, plan.size)
        assertEquals(expected.reviewCount, kinds.count { it == PilotSlotKind.REVIEW })
        assertEquals(expected.interleavedCount, kinds.count { it == PilotSlotKind.INTERLEAVED })
        assertTrue(plan.count { !MasterySetPlanner.isRpStandard(it.standardCode) } >= 2)
    }

    @Test
    fun nonRpQuotaNeverPullsStandardsOutsideTheSequencePool() {
        val active = listOf("6.G.A.1", "6.RP.A.1")
        val interleave = active
        listOf(1L, 7L, 17L, 42L, 99L, 20410L, 99991L).forEach { seed ->
            val plan = MasterySetPlanner.planDaily(
                slotCount = 6,
                dueReviewCodes = emptyList(),
                activeCodes = active,
                interleaveCodes = interleave,
                catalogCodes = catalog,
                seed = seed
            )
            assertTrue("seed $seed escaped the pool: $plan", plan.all { it.standardCode in active })
            assertTrue(plan.any { it.standardCode == "6.G.A.1" })
        }
    }

    @Test
    fun activeSlotsIntroduceStandardsInPoolOrder() {
        val active = listOf("6.G.A.1", "6.G.A.4", "6.RP.A.1")
        val plan = MasterySetPlanner.planDaily(
            slotCount = 6,
            dueReviewCodes = emptyList(),
            activeCodes = active,
            interleaveCodes = active,
            catalogCodes = catalog,
            seed = 3L
        )
        val activeSlots = plan.filter { it.kind == PilotSlotKind.ACTIVE }.map { it.standardCode }
        // The cycle starts at the first standard in the pool, so earlier standards are never skipped.
        assertEquals("6.G.A.1", activeSlots.first())
    }

    @Test
    fun progressionPrefersDueReviewsThenActivePool() {
        val review = MasterySetPlanner.pickProgressionTarget(
            dueReviewCodes = listOf("6.RP.A.1"),
            activeCodes = listOf("6.G.A.1"),
            interleaveCodes = listOf("6.G.A.1", "6.RP.A.1"),
            catalogCodes = catalog,
            seed = 5L
        )!!
        assertEquals("6.RP.A.1", review.standardCode)
        assertEquals(PilotSlotKind.REVIEW, review.kind)

        val active = MasterySetPlanner.pickProgressionTarget(
            dueReviewCodes = emptyList(),
            activeCodes = listOf("6.G.A.1"),
            interleaveCodes = listOf("6.G.A.1", "6.RP.A.1"),
            catalogCodes = catalog,
            seed = 5L
        )!!
        assertEquals("6.G.A.1", active.standardCode)
        assertEquals(PilotSlotKind.ACTIVE, active.kind)
        assertNotNull(active)
    }
}
