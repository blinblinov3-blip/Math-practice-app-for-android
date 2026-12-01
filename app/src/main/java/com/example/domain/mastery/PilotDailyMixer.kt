package com.example.domain.mastery

import kotlin.random.Random

enum class PilotSlotKind {
    ACTIVE,
    REVIEW,
    INTERLEAVED
}

data class PilotDailyPlan(
    val slots: List<PilotSlotKind>,
    val reviewStandardCodes: List<String>,
    val activeStandardCodes: List<String>
) {
    val activeCount: Int get() = slots.count { it == PilotSlotKind.ACTIVE }
    val reviewCount: Int get() = slots.count { it == PilotSlotKind.REVIEW }
    val interleavedCount: Int get() = slots.count { it == PilotSlotKind.INTERLEAVED }
}

object PilotDailyMixer {
    const val TARGET_ACTIVE = 0.60
    const val TARGET_REVIEW = 0.25
    const val TARGET_INTERLEAVED = 0.15

    /**
     * Builds a daily slot plan close to 60% active, 25% due reviews, 15% interleaved
     * word problems. Unused review slots become extra active items. Active standards
     * are those already at LEARNED or later (lesson-before-daily still applies).
     */
    fun plan(
        slotCount: Int,
        dueReviewCodes: List<String>,
        activeStandardCodes: List<String>,
        seed: Long
    ): PilotDailyPlan {
        val count = slotCount.coerceAtLeast(0)
        if (count == 0) {
            return PilotDailyPlan(emptyList(), emptyList(), emptyList())
        }
        val targetReview = ((count * TARGET_REVIEW) + 0.5).toInt().coerceAtLeast(
            if (dueReviewCodes.isNotEmpty()) 1 else 0
        )
        val reviews = dueReviewCodes.size.coerceAtMost(targetReview).coerceAtMost(count)
        val targetInterleaved = ((count * TARGET_INTERLEAVED) + 0.5).toInt().coerceAtLeast(
            if (count >= 4) 1 else 0
        )
        val interleaved = targetInterleaved.coerceAtMost(count - reviews)
        val active = (count - reviews - interleaved).coerceAtLeast(0)
        val kinds = buildList {
            repeat(active) { add(PilotSlotKind.ACTIVE) }
            repeat(reviews) { add(PilotSlotKind.REVIEW) }
            repeat(interleaved) { add(PilotSlotKind.INTERLEAVED) }
        }
        val rng = Random(seed)
        val shuffled = kinds.shuffled(rng)
        return PilotDailyPlan(
            slots = shuffled,
            reviewStandardCodes = dueReviewCodes.take(reviews),
            activeStandardCodes = activeStandardCodes
        )
    }
}
