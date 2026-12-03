package com.example.course.domain

/**
 * Chooses the questions for a session. Items are picked least-seen first (ties by id), and each item's variant
 * rotates with the number of times it has been seen, so repeats use new numbers where the item has variants.
 * Within a session: no two steps from the same problem, How questions come before Why questions, and
 * [conflicts] pairs never appear together (one explains the other's method).
 */
object Planner {

    /** Pairs of problems whose content would give away each other's reasoning in one sitting. */
    val conflicts: Set<Set<String>> = setOf(
        setOf("im611w2", "im611t3"),
        setOf("im611w8", "im611t3"),
        setOf("im611w8", "im611t1")
    )

    data class Planned(val problemId: String, val stepId: String, val variant: Int, val shuffleSeed: Long)

    /** [seen] maps a step id to how many times it has been answered. */
    fun lessonCheck(pack: CoursePack, lesson: Lesson, seen: Map<String, Int>): List<Planned> {
        val picks = mutableListOf<OatStep>()
        val skills = lesson.skills
        // How: a tier-1 question for every skill, then fill to checkHow with a higher tier.
        for (sk in skills) pick(pack, picks, seen) { it.skillId == sk && it.track == Track.HOW && it.tier == 1 }
        var i = 0
        while (picks.count { it.track == Track.HOW } < lesson.checkHow && i < skills.size * 3) {
            val sk = skills[i % skills.size]
            pick(pack, picks, seen) { it.skillId == sk && it.track == Track.HOW && it.tier >= 2 }
            i++
        }
        // Why: one per skill, then fill.
        for (sk in skills) if (picks.count { it.track == Track.WHY } < lesson.checkWhy) pick(pack, picks, seen) { it.skillId == sk && it.track == Track.WHY }
        while (picks.count { it.track == Track.WHY } < lesson.checkWhy) {
            if (!pick(pack, picks, seen) { it.skillId in skills && it.track == Track.WHY }) break
        }
        return order(pack, picks, seen)
    }

    /** Two How questions on different tiers (new tiers first) and two Why questions for one skill. */
    fun skillCheck(pack: CoursePack, state: SkillState, seen: Map<String, Int>): List<Planned> {
        val picks = mutableListOf<OatStep>()
        val sk = state.skillId
        val missingTiers = (1..3).filter { it !in state.how.correctTiers }
        for (t in missingTiers) if (picks.size < 2) pick(pack, picks, seen) { it.skillId == sk && it.track == Track.HOW && it.tier == t && picks.none { p -> p.tier == t } }
        while (picks.size < 2) {
            if (!pick(pack, picks, seen) { it.skillId == sk && it.track == Track.HOW && picks.none { p -> p.tier == it.tier } }) {
                if (!pick(pack, picks, seen) { it.skillId == sk && it.track == Track.HOW }) break
            }
        }
        repeat(2) { pick(pack, picks, seen) { it.skillId == sk && it.track == Track.WHY } }
        return order(pack, picks, seen)
    }

    /** A spaced review: one How and one Why question. */
    fun review(pack: CoursePack, skillId: String, seen: Map<String, Int>): List<Planned> {
        val picks = mutableListOf<OatStep>()
        pick(pack, picks, seen) { it.skillId == skillId && it.track == Track.HOW }
        pick(pack, picks, seen) { it.skillId == skillId && it.track == Track.WHY }
        return order(pack, picks, seen)
    }

    /** Free practice across the given skills (never promotes; see [LearnerModel]). */
    fun practice(pack: CoursePack, skillIds: List<String>, seen: Map<String, Int>, count: Int = 5): List<Planned> {
        val picks = mutableListOf<OatStep>()
        var i = 0
        while (picks.size < count && i < count * 4) {
            val sk = skillIds[i % skillIds.size]
            val track = if (i % 3 == 2) Track.WHY else Track.HOW
            if (!pick(pack, picks, seen) { it.skillId == sk && it.track == track }) pick(pack, picks, seen) { it.skillId == sk }
            i++
        }
        return order(pack, picks, seen)
    }

    /** Explore (guided) questions of a lesson, in lesson order. */
    fun explore(pack: CoursePack, problemId: String, seen: Map<String, Int>): Planned {
        val p = pack.problems.getValue(problemId)
        val s = p.steps.first()
        return Planned(p.id, s.id, (seen[s.id] ?: 0) % p.variantCount, seed(s.id, seen[s.id] ?: 0))
    }

    private fun pick(pack: CoursePack, picks: MutableList<OatStep>, seen: Map<String, Int>, filter: (OatStep) -> Boolean): Boolean {
        val used = picks.map { it.problemId }.toSet()
        val candidate = pack.checkProblems().flatMap { it.steps }
            .filter { filter(it) && it.problemId !in used && conflicts.none { c -> it.problemId in c && (c - it.problemId).any { o -> o in used } } }
            .minWithOrNull(compareBy<OatStep>({ seen[it.id] ?: 0 }, { it.tier }, { it.id }))
            ?: return false
        picks += candidate
        return true
    }

    private fun order(pack: CoursePack, picks: List<OatStep>, seen: Map<String, Int>): List<Planned> =
        picks.sortedWith(compareBy<OatStep>({ if (it.track == Track.HOW) 0 else 1 }, { it.tier })).map { s ->
            val n = seen[s.id] ?: 0
            val variants = maxOf(1, pack.problems.getValue(s.problemId).variantCount)
            Planned(s.problemId, s.id, n % variants, seed(s.id, n))
        }

    private fun seed(stepId: String, n: Int): Long = (stepId.hashCode().toLong() shl 16) xor n.toLong()
}
