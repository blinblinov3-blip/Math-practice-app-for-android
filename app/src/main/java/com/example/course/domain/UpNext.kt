package com.example.course.domain

/** The Today tab's "Up next" list, most urgent first. */
sealed interface UpNextCard {
    data object FinishUpgrade : UpNextCard
    data class StartLesson(val lessonId: String, val title: String) : UpNextCard
    data class Review(val skillId: String, val title: String) : UpNextCard
    data class SkillCheck(val skillId: String, val title: String, val missing: List<String>) : UpNextCard
    data class AllCaughtUp(val nextReviewMillis: Long?) : UpNextCard
}

object UpNext {
    fun compute(pack: CoursePack, skills: Map<String, SkillState>, lessonsDone: Set<String>, upgradeNeeded: Boolean, nowMillis: Long): List<UpNextCard> {
        if (upgradeNeeded) return listOf(UpNextCard.FinishUpgrade)
        val out = mutableListOf<UpNextCard>()
        for (unit in pack.course.units) for (ref in unit.lessons) if (ref.id !in lessonsDone) out += UpNextCard.StartLesson(ref.id, ref.title)
        for (sk in pack.course.skills) {
            val s = skills[sk.id] ?: continue
            if (sk.lessonId !in lessonsDone) continue
            if (s.reviewDue(nowMillis)) out += UpNextCard.Review(sk.id, sk.title)
        }
        for (sk in pack.course.skills) {
            val s = skills[sk.id] ?: continue
            if (sk.lessonId !in lessonsDone || s.mastered) continue
            out += UpNextCard.SkillCheck(sk.id, sk.title, MasteryRule.missing(s.how, s.why))
        }
        if (out.isEmpty()) {
            val next = skills.values.mapNotNull { it.card?.dueMillis }.filter { it > nowMillis }.minOrNull()
            out += UpNextCard.AllCaughtUp(next)
        }
        return out
    }
}
