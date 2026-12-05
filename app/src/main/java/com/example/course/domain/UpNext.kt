package com.example.course.domain

/** The Today tab's "Up next" list, most urgent first. */
sealed interface UpNextCard {
    data object FinishUpgrade : UpNextCard
    data class StartLesson(val lessonId: String, val title: String) : UpNextCard
    /** FSRS says a mastered lesson is due for a recheck: a review Test on [skillIds]. */
    data class ReviewTest(val lessonId: String, val title: String, val skillIds: List<String>) : UpNextCard
    /** A completed lesson that isn't mastered yet: its Test. */
    data class TakeTest(val lessonId: String, val title: String) : UpNextCard
    data class AllCaughtUp(val nextReviewMillis: Long?) : UpNextCard
}

object UpNext {
    fun compute(pack: CoursePack, skills: Map<String, SkillState>, lessonsDone: Set<String>, upgradeNeeded: Boolean, nowMillis: Long): List<UpNextCard> {
        if (upgradeNeeded) return listOf(UpNextCard.FinishUpgrade)
        val out = mutableListOf<UpNextCard>()
        val lessons = pack.course.units.flatMap { it.lessons }
        for (ref in lessons) {
            if (ref.id !in lessonsDone) continue
            val due = pack.course.skills.filter { it.lessonId == ref.id && skills[it.id]?.reviewDue(nowMillis) == true }.map { it.id }
            if (due.isNotEmpty()) out += UpNextCard.ReviewTest(ref.id, ref.title, due)
        }
        for (ref in lessons) if (ref.id !in lessonsDone) out += UpNextCard.StartLesson(ref.id, ref.title)
        for (ref in lessons) {
            if (ref.id !in lessonsDone) continue
            val mine = pack.course.skills.filter { it.lessonId == ref.id }.mapNotNull { skills[it.id] }
            if (mine.any { !it.mastered }) out += UpNextCard.TakeTest(ref.id, ref.title)
        }
        if (out.isEmpty()) {
            val next = skills.values.mapNotNull { it.card?.dueMillis }.filter { it > nowMillis }.minOrNull()
            out += UpNextCard.AllCaughtUp(next)
        }
        return out
    }

    /** Skills of a lesson whose mastery recheck is due now. */
    fun dueSkills(pack: CoursePack, lessonId: String, skills: Map<String, SkillState>, nowMillis: Long): List<String> =
        pack.course.skills.filter { it.lessonId == lessonId && skills[it.id]?.reviewDue(nowMillis) == true }.map { it.id }
}
