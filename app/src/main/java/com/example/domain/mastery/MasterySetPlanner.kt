package com.example.domain.mastery

import kotlin.random.Random

data class MasterySetTarget(
    val kind: PilotSlotKind,
    val standardCode: String,
    val isPilot: Boolean
)

object MasterySetPlanner {
    const val MIN_NON_PILOT_SLOTS = 2

    fun isRpStandard(code: String): Boolean =
        code.startsWith("6.RP") || code.startsWith("7.RP") || code.contains(".RP.")

    fun minNonPilotSlots(nonPilotCount: Int, slotCount: Int): Int {
        if (nonPilotCount <= 0 || slotCount <= 0) return 0
        return MIN_NON_PILOT_SLOTS.coerceAtMost(nonPilotCount).coerceAtMost(slotCount)
    }

    /**
     * Plans a daily set close to a 60/25/15 active/review/interleaved mix.
     *
     * [activeCodes] is the sequence-aware pool of standards being introduced or practiced now
     * (already ordered by the teaching sequence and filtered by prerequisites). [interleaveCodes]
     * holds standards the learner has already met, used for interleaved items. Due reviews are
     * never gated by the sequence. At least 1–2 slots go to non-RP standards when the sequence
     * currently offers them, so other topics stay fresh without skipping ahead.
     */
    fun planDaily(
        slotCount: Int,
        dueReviewCodes: List<String>,
        activeCodes: List<String>,
        interleaveCodes: List<String>,
        catalogCodes: Set<String>,
        seed: Long
    ): List<MasterySetTarget> {
        val count = slotCount.coerceAtLeast(0)
        if (count == 0) return emptyList()

        val everything = (activeCodes + interleaveCodes + dueReviewCodes).distinct()
        if (everything.isEmpty()) return emptyList()

        val activePool = activeCodes.ifEmpty { interleaveCodes.ifEmpty { dueReviewCodes } }
        val interleavePool = (interleaveCodes + activeCodes).distinct().ifEmpty { activePool }
        val plan = PilotDailyMixer.plan(
            slotCount = count,
            dueReviewCodes = dueReviewCodes,
            activeStandardCodes = activePool,
            seed = seed
        )
        val rng = Random(seed xor 0x5F3759DFL)
        val reviews = dueReviewCodes.toMutableList()
        var activeIndex = 0

        fun mark(kind: PilotSlotKind, code: String) = MasterySetTarget(
            kind = kind,
            standardCode = code,
            isPilot = catalogCodes.contains(code)
        )

        val assigned = plan.slots.map { kind ->
            when (kind) {
                PilotSlotKind.REVIEW -> {
                    val code = reviews.removeFirstOrNull() ?: activePool[activeIndex++ % activePool.size]
                    mark(kind, code)
                }
                PilotSlotKind.ACTIVE -> mark(kind, activePool[activeIndex++ % activePool.size])
                PilotSlotKind.INTERLEAVED -> mark(kind, interleavePool.random(rng))
            }
        }.toMutableList()

        enforceNonRpQuota(
            assigned = assigned,
            nonRpActive = activePool.filterNot { isRpStandard(it) },
            nonRpInterleave = interleavePool.filterNot { isRpStandard(it) },
            catalogCodes = catalogCodes,
            rng = rng
        )
        return assigned
    }

    fun pickProgressionTarget(
        dueReviewCodes: List<String>,
        activeCodes: List<String>,
        interleaveCodes: List<String>,
        catalogCodes: Set<String>,
        seed: Long
    ): MasterySetTarget? {
        val rng = Random(seed)
        val code = when {
            dueReviewCodes.isNotEmpty() -> dueReviewCodes[seed.mod(dueReviewCodes.size.toLong()).toInt()]
            activeCodes.isNotEmpty() -> activeCodes[seed.mod(activeCodes.size.toLong()).toInt()]
            interleaveCodes.isNotEmpty() -> interleaveCodes.random(rng)
            else -> return null
        }
        val kind = when {
            dueReviewCodes.contains(code) -> PilotSlotKind.REVIEW
            activeCodes.contains(code) -> PilotSlotKind.ACTIVE
            else -> PilotSlotKind.INTERLEAVED
        }
        return MasterySetTarget(kind = kind, standardCode = code, isPilot = catalogCodes.contains(code))
    }

    private fun enforceNonRpQuota(
        assigned: MutableList<MasterySetTarget>,
        nonRpActive: List<String>,
        nonRpInterleave: List<String>,
        catalogCodes: Set<String>,
        rng: Random
    ) {
        val replacements = nonRpActive.ifEmpty { nonRpInterleave }
        if (replacements.isEmpty()) return
        val min = minNonPilotSlots((nonRpActive + nonRpInterleave).distinct().size, assigned.size)
        if (min == 0) return
        var count = assigned.count { !isRpStandard(it.standardCode) }
        if (count >= min) return
        val shuffled = replacements.shuffled(rng)
        val candidateIndices = assigned.indices
            .filter { isRpStandard(assigned[it].standardCode) && assigned[it].kind != PilotSlotKind.REVIEW }
            .sortedBy { index -> if (assigned[index].kind == PilotSlotKind.INTERLEAVED) 0 else 1 }
        var i = 0
        for (idx in candidateIndices) {
            if (count >= min) break
            val replacement = shuffled[i % shuffled.size]
            assigned[idx] = assigned[idx].copy(
                standardCode = replacement,
                isPilot = catalogCodes.contains(replacement)
            )
            i += 1
            count += 1
        }
    }
}
