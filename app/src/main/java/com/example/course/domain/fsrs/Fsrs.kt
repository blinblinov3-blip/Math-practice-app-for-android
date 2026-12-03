/*
 * Kotlin port of java-fsrs 1.0.0 (FSRS-6), io.github.openspacedrepetition.Scheduler / Card / Rating / State.
 * https://github.com/open-spaced-repetition/java-fsrs
 *
 * MIT License
 * Copyright (c) 2025 Open Spaced Repetition
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or substantial
 * portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO
 * EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE
 * USE OR OTHER DEALINGS IN THE SOFTWARE.
 *
 * Why a port rather than the jar: java-fsrs 1.0.0 is Java 17 bytecode built on java.time and Jackson
 * (jackson-databind + jsr310, ~2 MB) and Lombok; this app targets minSdk 24 with Java 11. The port keeps
 * the algorithm line for line, uses epoch milliseconds instead of Instant/Duration, and drops JSON. Parity
 * with the real library is checked in FsrsParityTest (the jar is a test-only dependency).
 */
package com.example.course.domain.fsrs

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class FsrsRating(val value: Int) { AGAIN(1), HARD(2), GOOD(3), EASY(4) }

enum class FsrsState(val value: Int) {
    LEARNING(1), REVIEW(2), RELEARNING(3);

    companion object {
        fun of(value: Int): FsrsState = entries.first { it.value == value }
    }
}

/** A card. Times are epoch milliseconds. [step] is null in REVIEW, as in java-fsrs. */
data class FsrsCard(
    val state: FsrsState = FsrsState.LEARNING,
    val step: Int? = 0,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val dueMillis: Long,
    val lastReviewMillis: Long? = null
)

class FsrsScheduler(
    val parameters: DoubleArray = DEFAULT_PARAMETERS,
    val desiredRetention: Double = DEFAULT_DESIRED_RETENTION,
    /** Durations in milliseconds. */
    val learningStepsMillis: LongArray = longArrayOf(MINUTE, 10 * MINUTE),
    val relearningStepsMillis: LongArray = longArrayOf(10 * MINUTE),
    val maximumInterval: Int = 36500,
    val enableFuzzing: Boolean = true,
    randomSeedNumber: Int = 42
) {
    init {
        require(parameters.size == 21) { "FSRS-6 needs 21 parameters" }
        require(desiredRetention > 0.0 && desiredRetention < 1.0)
    }

    val decay: Double = -parameters[20]
    val factor: Double = 0.9.pow(1.0 / decay) - 1
    private val random = java.util.Random(randomSeedNumber.toLong())

    /** java.time ChronoUnit.DAYS.between(a, b) for instants: whole days, truncated toward zero. */
    private fun daysBetween(fromMillis: Long, toMillis: Long): Long = (toMillis - fromMillis) / DAY

    fun retrievability(card: FsrsCard, nowMillis: Long): Double {
        val last = card.lastReviewMillis ?: return 0.0
        val elapsedDays = max(0L, daysBetween(last, nowMillis)).toInt()
        return (1 + factor * elapsedDays / card.stability!!).pow(decay)
    }

    private fun clampStability(s: Double) = max(s, STABILITY_MIN)
    private fun clampDifficulty(d: Double) = min(max(d, 1.0), 10.0)

    private fun initialStability(r: FsrsRating) = clampStability(parameters[r.value - 1])

    private fun initialDifficulty(r: FsrsRating) =
        clampDifficulty(parameters[4] - Math.pow(Math.E, parameters[5] * (r.value - 1)) + 1)

    private fun shortTermStability(stability: Double, r: FsrsRating): Double {
        var inc = exp(parameters[17] * (r.value - 3 + parameters[18])) * stability.pow(-parameters[19])
        if (r == FsrsRating.GOOD || r == FsrsRating.EASY) inc = max(inc, 1.0)
        return clampStability(stability * inc)
    }

    private fun nextDifficulty(difficulty: Double, r: FsrsRating): Double {
        val arg1 = initialDifficulty(FsrsRating.EASY)
        val delta = -(parameters[6] * (r.value - 3))
        val arg2 = difficulty + (10.0 - difficulty) * delta / 9.0
        return clampDifficulty(parameters[7] * arg1 + (1 - parameters[7]) * arg2)
    }

    private fun nextForgetStability(d: Double, s: Double, r: Double): Double {
        val longTerm = parameters[11] * d.pow(-parameters[12]) * ((s + 1).pow(parameters[13]) - 1) * exp((1 - r) * parameters[14])
        val shortTerm = s / exp(parameters[17] * parameters[18])
        return min(longTerm, shortTerm)
    }

    private fun nextRecallStability(d: Double, s: Double, r: Double, rating: FsrsRating): Double {
        val hardPenalty = if (rating == FsrsRating.HARD) parameters[15] else 1.0
        val easyBonus = if (rating == FsrsRating.EASY) parameters[16] else 1.0
        return s * (1 + exp(parameters[8]) * (11 - d) * s.pow(-parameters[9]) * (exp((1 - r) * parameters[10]) - 1) * hardPenalty * easyBonus)
    }

    private fun nextStability(d: Double, s: Double, r: Double, rating: FsrsRating): Double =
        clampStability(if (rating == FsrsRating.AGAIN) nextForgetStability(d, s, r) else nextRecallStability(d, s, r, rating))

    /** Days until the next review for a stability, at the desired retention (at least 1, at most the maximum). */
    fun nextInterval(stability: Double): Int {
        var ivl = Math.round((stability / factor) * (desiredRetention.pow(1 / decay) - 1)).toInt()
        ivl = max(ivl, 1)
        ivl = min(ivl, maximumInterval)
        return ivl
    }

    private fun fuzzedIntervalMillis(intervalMillis: Long): Long {
        val intervalDays = (intervalMillis / DAY).toInt()
        if (intervalDays < 2.5) return intervalMillis
        var delta = 1.0
        for ((start, end, f) in FUZZ_RANGES) delta += f * max(min(intervalDays.toDouble(), end - start), 0.0)
        var minIvl = Math.round(intervalDays - delta).toInt()
        var maxIvl = Math.round(intervalDays + delta).toInt()
        minIvl = max(2, minIvl)
        maxIvl = min(maxIvl, maximumInterval)
        minIvl = min(minIvl, maxIvl)
        val fuzzed = random.nextDouble() * (maxIvl - minIvl + 1) + minIvl
        return min(Math.round(fuzzed).toInt(), maximumInterval).toLong() * DAY
    }

    fun review(input: FsrsCard, rating: FsrsRating, nowMillis: Long): FsrsCard {
        var state = input.state
        var step = input.step
        var stability = input.stability
        var difficulty = input.difficulty
        val daysSinceLast: Long? = input.lastReviewMillis?.let { daysBetween(it, nowMillis) }
        var next = 0L
        val learning = learningStepsMillis
        val relearning = relearningStepsMillis
        fun r() = retrievability(input.copy(stability = stability), nowMillis)

        when (state) {
            FsrsState.LEARNING -> {
                if (stability == null && difficulty == null) {
                    stability = initialStability(rating)
                    difficulty = initialDifficulty(rating)
                } else if (daysSinceLast != null && daysSinceLast < 1) {
                    stability = shortTermStability(stability!!, rating)
                    difficulty = nextDifficulty(difficulty!!, rating)
                } else {
                    val ret = r()
                    stability = nextStability(difficulty!!, stability!!, ret, rating)
                    difficulty = nextDifficulty(difficulty, rating)
                }
                if (learning.isEmpty() || (step!! >= learning.size && rating != FsrsRating.AGAIN)) {
                    state = FsrsState.REVIEW; step = null
                    next = nextInterval(stability!!).toLong() * DAY
                } else {
                    when (rating) {
                        FsrsRating.AGAIN -> { step = 0; next = learning[0] }
                        FsrsRating.HARD -> next = when {
                            step == 0 && learning.size == 1 -> Math.round(learning[0] * 1.5)
                            step == 0 -> Math.round((learning[0] + learning[1]) / 2.0)
                            else -> learning[step!!]
                        }
                        FsrsRating.GOOD -> if (step!! + 1 == learning.size) {
                            state = FsrsState.REVIEW; step = null
                            next = nextInterval(stability!!).toLong() * DAY
                        } else {
                            step = step!! + 1; next = learning[step!!]
                        }
                        FsrsRating.EASY -> {
                            state = FsrsState.REVIEW; step = null
                            next = nextInterval(stability!!).toLong() * DAY
                        }
                    }
                }
            }
            FsrsState.REVIEW -> {
                stability = if (daysSinceLast != null && daysSinceLast < 1) shortTermStability(stability!!, rating)
                else nextStability(difficulty!!, stability!!, r(), rating)
                difficulty = nextDifficulty(difficulty!!, rating)
                if (rating == FsrsRating.AGAIN) {
                    if (relearning.isEmpty()) {
                        next = nextInterval(stability).toLong() * DAY
                    } else {
                        state = FsrsState.RELEARNING; step = 0; next = relearning[0]
                    }
                } else {
                    next = nextInterval(stability).toLong() * DAY
                }
            }
            FsrsState.RELEARNING -> {
                stability = if (daysSinceLast != null && daysSinceLast < 1) shortTermStability(stability!!, rating)
                else nextStability(difficulty!!, stability!!, r(), rating)
                difficulty = nextDifficulty(difficulty!!, rating)
                if (relearning.isEmpty() || (step!! >= relearning.size && rating != FsrsRating.AGAIN)) {
                    state = FsrsState.REVIEW; step = null
                    next = nextInterval(stability).toLong() * DAY
                } else {
                    when (rating) {
                        FsrsRating.AGAIN -> { step = 0; next = relearning[0] }
                        FsrsRating.HARD -> next = when {
                            step == 0 && relearning.size == 1 -> Math.round(relearning[0] * 1.5)
                            step == 0 -> Math.round((learning[0] + learning[1]) / 2.0) // sic: java-fsrs 1.0.0 uses learning steps here
                            else -> relearning[step!!]
                        }
                        FsrsRating.GOOD -> if (step!! + 1 == relearning.size) {
                            state = FsrsState.REVIEW; step = null
                            next = nextInterval(stability).toLong() * DAY
                        } else {
                            step = step!! + 1; next = relearning[step!!]
                        }
                        FsrsRating.EASY -> {
                            state = FsrsState.REVIEW; step = null
                            next = nextInterval(stability).toLong() * DAY
                        }
                    }
                }
            }
        }
        if (enableFuzzing && state == FsrsState.REVIEW) next = fuzzedIntervalMillis(next)
        return FsrsCard(state, step, stability, difficulty, dueMillis = nowMillis + next, lastReviewMillis = nowMillis)
    }

    companion object {
        const val MINUTE = 60_000L
        const val DAY = 86_400_000L
        const val STABILITY_MIN = 0.001
        const val DEFAULT_DESIRED_RETENTION = 0.9
        val DEFAULT_PARAMETERS = doubleArrayOf(
            0.2172, 1.1771, 3.2602, 16.1507, 7.0114, 0.57, 2.0966, 0.0069, 1.5261, 0.112, 1.0178, 1.849,
            0.1133, 0.3127, 2.2934, 0.2191, 3.0004, 0.7536, 0.3332, 0.1437, 0.2
        )
        private val FUZZ_RANGES = listOf(Triple(2.5, 7.0, 0.15), Triple(7.0, 20.0, 0.1), Triple(20.0, Double.POSITIVE_INFINITY, 0.05))

        /**
         * The course's review scheduler: desired retention 0.95 (redesign decision), day-granularity reviews
         * (no same-day learning or relearning steps, so a new or lapsed card goes straight to a day interval),
         * no fuzzing (due dates are predictable and testable). Default FSRS-6 weights.
         */
        fun course(): FsrsScheduler = FsrsScheduler(
            desiredRetention = 0.95,
            learningStepsMillis = LongArray(0),
            relearningStepsMillis = LongArray(0),
            enableFuzzing = false
        )
    }
}
