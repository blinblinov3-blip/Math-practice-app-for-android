package com.example

import com.example.domain.mastery.PilotDailyMixer
import com.example.domain.mastery.PilotSlotKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PilotDailyMixerTest {

    @Test
    fun sixSlotMixIsAboutSixtyTwentyFiveFifteenWhenReviewsAreDue() {
        val oneDue = PilotDailyMixer.plan(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.2"),
            activeStandardCodes = listOf("6.RP.A.1", "6.RP.A.3"),
            seed = 20430L
        )
        assertEquals(6, oneDue.slots.size)
        assertEquals(1, oneDue.reviewCount)
        assertEquals(1, oneDue.interleavedCount)
        assertEquals(4, oneDue.activeCount)
        assertEquals(listOf("6.RP.A.2"), oneDue.reviewStandardCodes)

        val twoDue = PilotDailyMixer.plan(
            slotCount = 6,
            dueReviewCodes = listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3"),
            activeStandardCodes = listOf("7.RP.A.1"),
            seed = 99L
        )
        assertEquals(2, twoDue.reviewCount)
        assertEquals(1, twoDue.interleavedCount)
        assertEquals(3, twoDue.activeCount)
        assertEquals(0.60, twoDue.activeCount / 6.0, 0.16)
        assertEquals(0.25, twoDue.reviewCount / 6.0, 0.16)
        assertEquals(0.15, twoDue.interleavedCount / 6.0, 0.02)
    }

    @Test
    fun unusedReviewSlotsBecomeActive() {
        val plan = PilotDailyMixer.plan(
            slotCount = 6,
            dueReviewCodes = emptyList(),
            activeStandardCodes = listOf("6.RP.A.1"),
            seed = 1L
        )
        assertEquals(0, plan.reviewCount)
        assertEquals(1, plan.interleavedCount)
        assertEquals(5, plan.activeCount)
        assertTrue(plan.slots.contains(PilotSlotKind.INTERLEAVED))
    }

    @Test
    fun sameSeedIsDeterministic() {
        val a = PilotDailyMixer.plan(6, listOf("6.RP.A.1"), listOf("6.RP.A.2"), 42L)
        val b = PilotDailyMixer.plan(6, listOf("6.RP.A.1"), listOf("6.RP.A.2"), 42L)
        assertEquals(a, b)
    }
}
