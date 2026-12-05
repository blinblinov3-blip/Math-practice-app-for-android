package com.example.course.domain

/**
 * How mastery is shown to the learner: a label (Not started / Learning / Mastered) and a progress bar, never a
 * percentage. Change the labels here.
 */
enum class MasteryLabel(val label: String) { NOT_STARTED("Not started"), LEARNING("Learning"), MASTERED("Mastered") }

object MasteryDisplay {
    /** A skill that isn't mastered never shows a full bar. */
    const val MAX_BAR_UNMASTERED = 0.9f

    fun label(s: SkillState, lessonDone: Boolean): MasteryLabel = when {
        s.mastered -> MasteryLabel.MASTERED
        !lessonDone && s.how.attempts + s.why.attempts == 0 -> MasteryLabel.NOT_STARTED
        else -> MasteryLabel.LEARNING
    }

    /** 0..1: the share of the mastery rule met so far (BKT on both tracks, tiers, correct why answers). */
    fun progress(s: SkillState): Float {
        if (s.mastered) return 1f
        val parts = listOf(
            (s.how.pLearned / Bkt.MASTERY_THRESHOLD).coerceAtMost(1.0),
            (s.why.pLearned / Bkt.MASTERY_THRESHOLD).coerceAtMost(1.0),
            (s.how.correctTiers.size.toDouble() / MasteryRule.MIN_TIERS).coerceAtMost(1.0),
            (s.why.correct.toDouble() / MasteryRule.MIN_CORRECT_WHY).coerceAtMost(1.0)
        )
        return (parts.average().toFloat() * MAX_BAR_UNMASTERED).coerceIn(0f, MAX_BAR_UNMASTERED)
    }

    /** A lesson is shown as mastered when every one of its skills is. */
    fun lessonLabel(skills: List<SkillState>, lessonDone: Boolean): MasteryLabel = when {
        skills.isNotEmpty() && skills.all { it.mastered } -> MasteryLabel.MASTERED
        skills.all { label(it, lessonDone) == MasteryLabel.NOT_STARTED } -> MasteryLabel.NOT_STARTED
        else -> MasteryLabel.LEARNING
    }

    fun lessonProgress(skills: List<SkillState>): Float = if (skills.isEmpty()) 0f else skills.map { progress(it) }.average().toFloat()
}
