package com.example.course.domain

/**
 * Bayesian Knowledge Tracing, the standard four-parameter model (Corbett & Anderson, 1995), as used by
 * OATutor's `bktParams` (probMastery, probTransit, probSlip, probGuess). Pure Kotlin, on device.
 *
 *   P(L | correct) = L(1 − S) / (L(1 − S) + (1 − L)G)
 *   P(L | wrong)   = L·S / (L·S + (1 − L)(1 − G))
 *   new L          = P + (1 − P)·T
 *
 * Default parameters (docs/COURSE_PILOT.md): L0 = 0.10, T = 0.10, S = 0.10, G = 0.25 for multiple choice
 * (and select-all), 0.15 for typed answers. Mastery threshold 0.95.
 */
data class BktParams(
    val probMastery: Double = 0.10,
    val probTransit: Double = 0.10,
    val probSlip: Double = 0.10,
    val probGuessChoice: Double = 0.25,
    val probGuessTyped: Double = 0.15
) {
    init {
        listOf(probMastery, probTransit, probSlip, probGuessChoice, probGuessTyped).forEach {
            require(it in 0.0..1.0) { "BKT parameter out of range: $it" }
        }
        require(probSlip + probGuessChoice < 1.0 && probSlip + probGuessTyped < 1.0) { "S + G must be < 1 (otherwise a correct answer is evidence of not knowing)" }
    }

    fun guessFor(answerKind: AnswerKind): Double = if (answerKind == AnswerKind.TYPED) probGuessTyped else probGuessChoice
}

enum class AnswerKind { TYPED, CHOICE }

enum class Track(val key: String, val label: String) {
    HOW("how", "How"), WHY("why", "Why");

    companion object {
        fun of(key: String): Track = entries.firstOrNull { it.key == key.lowercase() }
            ?: throw IllegalArgumentException("Unknown track '$key' (expected how or why)")
    }
}

object Bkt {
    const val MASTERY_THRESHOLD = 0.95

    /** One observation: the posterior given the answer, then the learning transition. */
    fun update(pLearned: Double, correct: Boolean, kind: AnswerKind, params: BktParams = BktParams()): Double {
        val l = pLearned.coerceIn(0.0, 1.0)
        val s = params.probSlip
        val g = params.guessFor(kind)
        val posterior = if (correct) {
            val num = l * (1 - s)
            num / (num + (1 - l) * g)
        } else {
            val num = l * s
            num / (num + (1 - l) * (1 - g))
        }
        return (posterior + (1 - posterior) * params.probTransit).coerceIn(0.0, 1.0)
    }
}

/** Everything the mastery rule looks at for one skill and one track. */
data class TrackEvidence(
    val pLearned: Double,
    val attempts: Int = 0,
    val correct: Int = 0,
    /** Difficulty tiers (1–3) on which this track has at least one correct first attempt. */
    val correctTiers: Set<Int> = emptySet()
)

/**
 * The course mastery rule (redesign decision 5): a skill is mastered only when BOTH tracks pass.
 *  - How (solving) and Why (rules and understanding) each have p(learned) ≥ 0.95;
 *  - at least [MIN_ANSWERS] scored answers across both tracks;
 *  - correct How answers on at least [MIN_TIERS] difficulty tiers;
 *  - at least [MIN_CORRECT_WHY] correct Why answers.
 */
object MasteryRule {
    const val MIN_ANSWERS = 5
    const val MIN_TIERS = 2
    const val MIN_CORRECT_WHY = 2

    fun isMastered(how: TrackEvidence, why: TrackEvidence): Boolean = missing(how, why).isEmpty()

    /** Plain-language reasons the skill is not mastered yet (empty when it is). */
    fun missing(how: TrackEvidence, why: TrackEvidence): List<String> {
        val out = mutableListOf<String>()
        if (how.pLearned < Bkt.MASTERY_THRESHOLD) out += "How: solving is not yet reliable"
        if (why.pLearned < Bkt.MASTERY_THRESHOLD) out += "Why: explaining the rule is not yet reliable"
        if (how.attempts + why.attempts < MIN_ANSWERS) out += "At least $MIN_ANSWERS answers"
        if (how.correctTiers.size < MIN_TIERS) out += "Correct solving at $MIN_TIERS difficulty levels"
        if (why.correct < MIN_CORRECT_WHY) out += "At least $MIN_CORRECT_WHY correct why answers"
        return out
    }
}
