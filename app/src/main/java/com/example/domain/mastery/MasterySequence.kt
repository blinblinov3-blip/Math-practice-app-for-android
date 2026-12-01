package com.example.domain.mastery

/**
 * Teaching-sequence rules for the Grade 6 catalog: which standards and sub-skills are
 * ready to be introduced, and which standards make up the "active" pool for the daily set.
 *
 * Reviews of already-learned material are never gated by this object.
 */
object MasterySequence {
    /** Standards being worked on at once (in-progress ones always stay in; new ones fill the rest). */
    const val ACTIVE_WINDOW = 3

    /** New standards may come from at most this many units beyond the earliest unfinished unit. */
    const val LOOKAHEAD_UNITS = 1

    /** A prerequisite counts as satisfied once its ladder is done (practiced at hard level). */
    val READY_STAGE: MasteryStage = MasteryStage.PRACTICED

    private fun stageOf(code: String, progress: Map<String, StandardMasteryProgress>): MasteryStage =
        progress[code]?.stage ?: MasteryStage.NOT_STARTED

    fun isReady(code: String, progress: Map<String, StandardMasteryProgress>): Boolean =
        stageOf(code, progress).isAtLeast(READY_STAGE)

    /** True once the learner has really practiced a standard (not merely opened its lesson). */
    fun hasBegunPractice(code: String, progress: Map<String, StandardMasteryProgress>): Boolean {
        val row = progress[code] ?: return false
        return row.stage.isAtLeast(MasteryStage.PRACTICED) ||
            row.practiceLadderIndex > 0 ||
            row.subSkillProgress.values.any { it.attemptCount > 0 }
    }

    /** A standard can be introduced when its prerequisites are ready; practice already begun is grandfathered. */
    fun isIntroducible(standard: MasteryStandard, progress: Map<String, StandardMasteryProgress>): Boolean =
        hasBegunPractice(standard.code, progress) || standard.prerequisites.all { isReady(it, progress) }

    fun isSubSkillUnlocked(skill: MasterySubSkill, progress: Map<String, StandardMasteryProgress>): Boolean =
        skill.requiresStandards.all { isReady(it, progress) }

    fun unlockedSubSkills(
        standard: MasteryStandard,
        progress: Map<String, StandardMasteryProgress>
    ): List<MasterySubSkill> = standard.subSkills.filter { isSubSkillUnlocked(it, progress) }

    /**
     * A standard is "waiting" when it has been practiced and every currently unlocked sub-skill has
     * passed its mixed check, but other sub-skills are still locked behind later standards.
     */
    fun isWaiting(standard: MasteryStandard, progress: Map<String, StandardMasteryProgress>): Boolean {
        val row = progress[standard.code] ?: return false
        if (row.stage != MasteryStage.PRACTICED) return false
        val locked = standard.subSkills.filterNot { isSubSkillUnlocked(it, progress) }
        if (locked.isEmpty()) return false
        return unlockedSubSkills(standard, progress).all { row.subSkillProgress[it.id]?.mixedCheckPassed == true }
    }

    /**
     * At most this many standards waiting for their mixed mastery check are in the active pool at
     * once; the rest stay queued in teaching order. Keeps a placement test (which can credit many
     * standards at once) from turning the daily set into nothing but checks.
     */
    const val MAX_CHECK_STANDARDS = 2

    /** Standards that are practiced and waiting for their mixed mastery check, in teaching order. */
    fun awaitingCheck(
        standards: List<MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>
    ): List<MasteryStandard> =
        standards.sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }
            .filter { stageOf(it.code, progress) == MasteryStage.PRACTICED && !isWaiting(it, progress) }

    /**
     * The standards to introduce/practice now, in teaching order: standards being learned, up to
     * [MAX_CHECK_STANDARDS] standards awaiting their mastery check (the rest queue), plus the next
     * introducible standards (earliest unlearned units first) until [window] are in play. There is
     * always room for at least one learning standard, so new learning never stalls behind checks.
     */
    fun activeStandards(
        standards: List<MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>,
        window: Int = ACTIVE_WINDOW
    ): List<MasteryStandard> {
        val ordered = standards.sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }
        val live = ordered.filter { !stageOf(it.code, progress).isAtLeast(MasteryStage.MASTERED) && !isWaiting(it, progress) }
        if (live.isEmpty()) return emptyList()
        val checks = live.filter { stageOf(it.code, progress) == MasteryStage.PRACTICED }.take(MAX_CHECK_STANDARDS)
        val unlearned = live.filter { !stageOf(it.code, progress).isAtLeast(MasteryStage.PRACTICED) }
        val learning = unlearned.filter { hasBegunPractice(it.code, progress) }
        val lowestUnit = (unlearned.ifEmpty { live }).minOf { it.unit }
        val fresh = unlearned.filter {
            !hasBegunPractice(it.code, progress) &&
                isIntroducible(it, progress) &&
                it.unit <= lowestUnit + LOOKAHEAD_UNITS
        }
        val room = (window - learning.size - checks.size).coerceAtLeast(if (learning.isEmpty()) 1 else 0)
        val picked = checks + learning + fresh.take(room)
        return picked.ifEmpty { fresh.take(1) }.sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }
    }

    /**
     * Standards that come later in the sequence: not begun, not yet practiced, and not in the
     * current active pool. The Lessons tab labels these "Recommended later" (they stay openable).
     */
    fun recommendedLater(
        standards: List<MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>
    ): Set<String> {
        val active = activeStandards(standards, progress).map { it.code }.toSet()
        return standards.filter {
            it.code !in active &&
                !hasBegunPractice(it.code, progress) &&
                !stageOf(it.code, progress).isAtLeast(MasteryStage.PRACTICED)
        }.map { it.code }.toSet()
    }

    /** Standards a locked sub-skill still waits on (empty when the sub-skill is open). */
    fun buildsOn(skill: MasterySubSkill, progress: Map<String, StandardMasteryProgress>): List<String> =
        skill.requiresStandards.filterNot { isReady(it, progress) }

    /** Problems found in the catalog's sequencing data (empty means it is consistent). */
    fun validate(curriculum: MasteryCurriculum): List<String> {
        val problems = mutableListOf<String>()
        val byCode = curriculum.standardsByCode
        val seenOrders = mutableMapOf<Int, String>()
        curriculum.standards.forEach { s ->
            if (s.teachingOrder <= 0) problems += "${s.code} has no teachingOrder"
            else seenOrders.put(s.teachingOrder, s.code)?.let { problems += "${s.code} shares teachingOrder with $it" }
            s.prerequisites.forEach { pre ->
                val target = byCode[pre]
                if (target == null) problems += "${s.code} prerequisite $pre is not in the catalog"
                else if (target.teachingOrder >= s.teachingOrder) problems += "${s.code} prerequisite $pre does not come earlier"
            }
            s.subSkills.forEach { k ->
                k.requiresStandards.forEach { req ->
                    if (req !in byCode) problems += "${k.id} requires unknown $req"
                }
            }
            if (s.subSkills.isNotEmpty() && s.subSkills.none { it.requiresStandards.isEmpty() }) {
                problems += "${s.code} has no sub-skill that is open from the start"
            }
        }
        findCycle(curriculum)?.let { problems += "cycle: ${it.joinToString(" -> ")}" }
        return problems
    }

    /** Edges: standard -> prerequisite standards and standard -> standards required by its sub-skills. */
    fun dependencies(standard: MasteryStandard): Set<String> =
        (standard.prerequisites + standard.subSkills.flatMap { it.requiresStandards }).toSet()

    fun findCycle(curriculum: MasteryCurriculum): List<String>? {
        val state = mutableMapOf<String, Int>() // 1 = visiting, 2 = done
        val path = ArrayDeque<String>()
        fun visit(code: String): List<String>? {
            when (state[code]) {
                2 -> return null
                1 -> return path.toList().dropWhile { it != code } + code
            }
            state[code] = 1
            path.addLast(code)
            val standard = curriculum.standardsByCode[code]
            if (standard != null) {
                for (dep in dependencies(standard)) {
                    visit(dep)?.let { return it }
                }
            }
            path.removeLast()
            state[code] = 2
            return null
        }
        for (s in curriculum.standards) visit(s.code)?.let { return it }
        return null
    }
}
