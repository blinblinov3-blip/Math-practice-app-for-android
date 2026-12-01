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
     * Plans a daily set close to a 60/25/15 active/review/interleaved mix, while
     * reserving at least 1–2 slots for non-pilot (non-RP) topics when they exist.
     */
    fun planDaily(
        slotCount: Int,
        dueReviewCodes: List<String>,
        unmasteredPilot: List<String>,
        unmasteredNonPilot: List<String>,
        allPilot: List<String>,
        allNonPilot: List<String>,
        seed: Long
    ): List<MasterySetTarget> {
        val count = slotCount.coerceAtLeast(0)
        if (count == 0) return emptyList()

        val unmastered = unmasteredPilot + unmasteredNonPilot
        val all = allPilot + allNonPilot
        if (all.isEmpty()) return emptyList()

        val activePool = unmastered.ifEmpty { all }
        val plan = PilotDailyMixer.plan(
            slotCount = count,
            dueReviewCodes = dueReviewCodes,
            activeStandardCodes = activePool,
            seed = seed
        )
        val rng = Random(seed xor 0x5F3759DFL)
        val reviews = dueReviewCodes.toMutableList()
        val activeCycle = activePool.toMutableList()
        var activeIndex = 0

        fun mark(kind: PilotSlotKind, code: String) = MasterySetTarget(
            kind = kind,
            standardCode = code,
            isPilot = allPilot.contains(code)
        )

        val assigned = plan.slots.map { kind ->
            when (kind) {
                PilotSlotKind.REVIEW -> {
                    val code = reviews.removeFirstOrNull()
                        ?: activeCycle[activeIndex++ % activeCycle.size]
                    mark(kind, code)
                }
                PilotSlotKind.ACTIVE -> {
                    val code = activeCycle[activeIndex++ % activeCycle.size]
                    mark(kind, code)
                }
                PilotSlotKind.INTERLEAVED -> {
                    val pool = all.ifEmpty { activeCycle }
                    mark(kind, pool.random(rng))
                }
            }
        }.toMutableList()

        enforceNonPilotQuota(
            assigned = assigned,
            allNonPilot = allNonPilot,
            preferredNonPilot = unmasteredNonPilot.ifEmpty { allNonPilot },
            rng = rng
        )
        return assigned
    }

    fun pickProgressionTarget(
        dueReviewCodes: List<String>,
        unmasteredPilot: List<String>,
        unmasteredNonPilot: List<String>,
        allPilot: List<String>,
        allNonPilot: List<String>,
        seed: Long
    ): MasterySetTarget? {
        val all = allPilot + allNonPilot
        if (all.isEmpty()) return null
        val rng = Random(seed)
        val unmastered = unmasteredPilot + unmasteredNonPilot
        val code = when {
            dueReviewCodes.isNotEmpty() -> dueReviewCodes[seed.mod(dueReviewCodes.size.toLong()).toInt()]
            unmastered.isNotEmpty() -> unmastered[seed.mod(unmastered.size.toLong()).toInt()]
            else -> all.random(rng)
        }
        val kind = when {
            dueReviewCodes.contains(code) -> PilotSlotKind.REVIEW
            unmastered.contains(code) -> PilotSlotKind.ACTIVE
            else -> PilotSlotKind.INTERLEAVED
        }
        return MasterySetTarget(
            kind = kind,
            standardCode = code,
            isPilot = allPilot.contains(code)
        )
    }

    private fun enforceNonPilotQuota(
        assigned: MutableList<MasterySetTarget>,
        allNonPilot: List<String>,
        preferredNonPilot: List<String>,
        rng: Random
    ) {
        val min = minNonPilotSlots(allNonPilot.size, assigned.size)
        if (min == 0) return
        var count = assigned.count { !isRpStandard(it.standardCode) }
        if (count >= min) return
        val replacements = preferredNonPilot.ifEmpty { allNonPilot }.ifEmpty { return }
        val shuffled = replacements.shuffled(rng)
        val candidateIndices = assigned.indices
            .filter { isRpStandard(assigned[it].standardCode) }
            .sortedBy { index ->
                when (assigned[index].kind) {
                    PilotSlotKind.INTERLEAVED -> 0
                    PilotSlotKind.ACTIVE -> 1
                    PilotSlotKind.REVIEW -> 2
                }
            }
        var i = 0
        for (idx in candidateIndices) {
            if (count >= min) break
            val replacement = shuffled[i % shuffled.size]
            assigned[idx] = assigned[idx].copy(
                standardCode = replacement,
                isPilot = replacement.count { it == '.' } >= 2
            )
            i += 1
            count += 1
        }
    }
}
