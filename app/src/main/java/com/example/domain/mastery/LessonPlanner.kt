package com.example.domain.mastery

/**
 * Decides what the Lessons tab suggests ("Up Next", the short queue, the Review list and the
 * current unit). Pure logic so it can be unit tested.
 *
 * Next-pick priority:
 *  1. a skill whose lesson is still unread but is needed for today's daily set;
 *  2. a skill whose rules are repeatedly missed (conceptual "why" items);
 *  3. the next new skill in teaching order whose prerequisites are ready.
 * "Not now" moves a suggestion to the back of the line; it is never dropped.
 */
object LessonPlanner {

    /** Conceptual misses (in the recent window) that count as "repeatedly missing the rules". */
    const val REPEATED_RULE_MISSES = 2
    const val QUEUE_SIZE = 3

    enum class PickReason { TODAY, RULES, NEW, REVIEW }

    /** Explain → Example → Practice, as far as the learner has got on one skill. */
    enum class LessonStep(val label: String) { EXPLAIN("Explain"), EXAMPLE("Example"), PRACTICE("Practice") }

    data class Pick(
        val standard: MasteryStandard,
        val skill: MasterySubSkill,
        val reason: PickReason,
        val why: String,
        /** Steps finished so far (0..3), in [LessonStep] order. */
        val stepsDone: Int,
        val minutes: Int
    ) {
        val id: String get() = skill.id
    }

    data class Plan(
        val upNext: Pick?,
        val queue: List<Pick>,
        val review: List<Pick>,
        val currentUnit: Int,
        /** Everything suggested, in order, after "Not now" moves (upNext first). */
        val ordered: List<Pick>
    )

    /** Recent conceptual results on one standard. */
    data class RuleResults(val answered: Int, val correct: Int) {
        val misses: Int get() = answered - correct
        val repeatedlyMissed: Boolean get() = misses >= REPEATED_RULE_MISSES && misses >= correct
    }

    private fun ordered(standards: List<MasteryStandard>) =
        standards.sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }

    fun stepsDone(standard: MasteryStandard, skill: MasterySubSkill, progress: Map<String, StandardMasteryProgress>): Int {
        val row = progress[standard.code] ?: return 0
        val sub = row.subSkillProgress[skill.id]
        if (sub?.mixedCheckPassed == true || row.stage.isAtLeast(MasteryStage.PRACTICED)) return 3
        val opened = sub?.lessonOpenedAtMillis != null || (row.lessonOpenedAtMillis != null && standard.subSkills.size == 1)
        val attempted = (sub?.attemptCount ?: 0) > 0
        return when {
            attempted && (sub?.consecutiveCorrect ?: 0) >= 3 -> 3
            attempted -> 2 // read the lesson and worked the example / guided item
            opened -> 1
            else -> 0
        }
    }

    /** Rough minutes for Explain + Example + Practice, from the lesson's length. */
    fun minutesFor(skill: MasterySubSkill): Int {
        val l = skill.lesson
        val words = (listOf(l.explanation, l.recap, l.whyItMatters, l.workedExample.problem) + l.explanationChunks + l.watchOut)
            .sumOf { it.split(Regex("\\s+")).count { w -> w.isNotBlank() } }
        return (3 + words / 120 + 3).coerceIn(5, 15)
    }

    private fun shortTitle(s: MasteryStandard): String =
        s.subSkills.firstOrNull()?.title?.takeIf { s.subSkills.size == 1 } ?: s.clusterTitle.ifBlank { s.code }

    private fun newWhy(
        standard: MasteryStandard,
        skill: MasterySubSkill,
        byCode: Map<String, MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>
    ): String {
        val earlier = standard.subSkills.filter { it.sortOrder < skill.sortOrder }
            .lastOrNull { stepsDoneSafe(standard, it, progress) >= 2 }
        if (earlier != null) return "Next step after ${earlier.title.lowercase()}, which you just worked on."
        val prereq = (skill.requiresStandards + standard.prerequisites).distinct()
            .mapNotNull { code -> progress[code]?.takeIf { it.stage.isAtLeast(MasteryStage.PRACTICED) }?.let { code to it } }
            .maxByOrNull { (_, p) -> p.practicedAtMillis ?: p.updatedAtMillis }
        if (prereq != null) {
            val title = byCode[prereq.first]?.let(::shortTitle) ?: prereq.first
            return "Builds on ${title.lowercase()} (${prereq.first}), which you just practiced."
        }
        val unit = if (standard.unit > 0) "Unit ${standard.unit}" else "this unit"
        return "Next new skill in $unit, in teaching order."
    }

    private fun stepsDoneSafe(s: MasteryStandard, k: MasterySubSkill, p: Map<String, StandardMasteryProgress>) = stepsDone(s, k, p)

    private fun anchorOrFirst(standard: MasteryStandard, progress: Map<String, StandardMasteryProgress>): MasterySubSkill? =
        ConceptualGenerators.anchorFor(standard)?.takeIf { MasterySequence.isSubSkillUnlocked(it, progress) }
            ?: MasterySequence.unlockedSubSkills(standard, progress).firstOrNull()

    /**
     * @param standards the grade's standards (teaching order is read from each one).
     * @param todayNeeds sub-skill ids (or standard codes) behind today's unfinished problems whose lesson is unread.
     * @param ruleResults recent conceptual results per standard code.
     * @param notNow suggestions the learner skipped, oldest first; they move to the back of the line.
     */
    fun plan(
        standards: List<MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>,
        todayEpochDay: Long,
        todayNeeds: List<String> = emptyList(),
        ruleResults: Map<String, RuleResults> = emptyMap(),
        notNow: List<String> = emptyList()
    ): Plan {
        val sorted = ordered(standards)
        val byCode = sorted.associateBy { it.code }
        val skillById = sorted.flatMap { s -> s.subSkills.map { it.id to (s to it) } }.toMap()
        fun pick(s: MasteryStandard, k: MasterySubSkill, reason: PickReason, why: String) =
            Pick(s, k, reason, why, stepsDone(s, k, progress), minutesFor(k))

        val candidates = mutableListOf<Pick>()

        // 1. Needed for today's set.
        todayNeeds.forEach { key ->
            val hit = skillById[key] ?: byCode[key]?.let { s -> anchorOrFirst(s, progress)?.let { s to it } }
            if (hit != null) {
                candidates += pick(hit.first, hit.second, PickReason.TODAY, "Today's problems use this. Read it first so they make sense.")
            }
        }

        // 2. Rules repeatedly missed.
        sorted.forEach { s ->
            val r = ruleResults[s.code] ?: return@forEach
            if (!r.repeatedlyMissed) return@forEach
            // Only standards the learner is actually working on (not misses from an untaught placement unit).
            val begun = MasterySequence.hasBegunPractice(s.code, progress) ||
                (progress[s.code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.LEARNED)
            if (!begun) return@forEach
            val k = anchorOrFirst(s, progress) ?: return@forEach
            candidates += pick(s, k, PickReason.RULES, "You missed ${r.misses} of ${r.answered} recent “why” questions here. Re-read the rules and why they work.")
        }

        // 3. Next new skills in teaching order (active pool first, then the rest that are introducible).
        val active = MasterySequence.activeStandards(sorted, progress)
        val learnable = (active + sorted.filter { it !in active && MasterySequence.isIntroducible(it, progress) })
            .filter { !(progress[it.code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.PRACTICED) }
        learnable.forEach { s ->
            MasterySequence.unlockedSubSkills(s, progress).sortedBy { it.sortOrder }
                .filter { stepsDone(s, it, progress) < 3 }
                .forEach { k -> candidates += pick(s, k, PickReason.NEW, newWhy(s, k, byCode, progress)) }
        }

        val unique = candidates.distinctBy { it.id }
        val skipped = notNow.distinct().filter { id -> unique.any { it.id == id } }
        val front = unique.filterNot { it.id in skipped }
        val back = skipped.mapNotNull { id -> unique.firstOrNull { it.id == id } }
        val line = front + back

        val review = review(sorted, progress, todayEpochDay, ruleResults)
        val upNext = line.firstOrNull()
        val unit = upNext?.standard?.unit
            ?: sorted.firstOrNull { !(progress[it.code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.MASTERED) }?.unit
            ?: sorted.lastOrNull()?.unit ?: 0
        return Plan(upNext, line.drop(1).take(QUEUE_SIZE), review, unit, line)
    }

    /** Lessons worth re-reading: reviews due today, rules missed, or a skill missed several times in a row. */
    fun review(
        standards: List<MasteryStandard>,
        progress: Map<String, StandardMasteryProgress>,
        todayEpochDay: Long,
        ruleResults: Map<String, RuleResults> = emptyMap()
    ): List<Pick> {
        val out = mutableListOf<Pick>()
        ordered(standards).forEach { s ->
            val row = progress[s.code]
            val anchor = anchorOrFirst(s, progress)
            val r = ruleResults[s.code]
            val begun = row != null && (MasterySequence.hasBegunPractice(s.code, progress) || row.stage.isAtLeast(MasteryStage.LEARNED))
            if (anchor != null && begun && r != null && r.misses > 0 && r.misses >= r.correct) {
                out += Pick(s, anchor, PickReason.RULES, "Missed ${r.misses} “why” question${if (r.misses == 1) "" else "s"} recently.", stepsDone(s, anchor, progress), minutesFor(anchor))
            }
            if (row != null && anchor != null && MasteryEngine.isReviewDue(row, todayEpochDay)) {
                out += Pick(s, anchor, PickReason.REVIEW, "Review is due. A quick re-read keeps it fresh.", stepsDone(s, anchor, progress), minutesFor(anchor))
            }
            s.subSkills.forEach { k ->
                val sub = row?.subSkillProgress?.get(k.id) ?: return@forEach
                val missedInARow = sub.attemptCount >= 2 && sub.consecutiveCorrect == 0 && sub.lastMissMisconception != null
                if (missedInARow) {
                    out += Pick(s, k, PickReason.REVIEW, "Your last tries here were missed. The lesson shows the usual slip.", stepsDone(s, k, progress), minutesFor(k))
                }
            }
        }
        return out.distinctBy { it.id }
    }

    /** All skills in [unit], in teaching order, each with the standards it still builds on (empty = open). */
    fun unitSkills(
        standards: List<MasteryStandard>,
        unit: Int,
        progress: Map<String, StandardMasteryProgress>
    ): List<Triple<MasteryStandard, MasterySubSkill, List<String>>> =
        ordered(standards).filter { it.unit == unit }.flatMap { s ->
            val prereqsMissing = s.prerequisites.filterNot { MasterySequence.isReady(it, progress) }
                .takeUnless { MasterySequence.hasBegunPractice(s.code, progress) }.orEmpty()
            s.subSkills.sortedBy { it.sortOrder }.map { k -> Triple(s, k, (MasterySequence.buildsOn(k, progress) + prereqsMissing).distinct()) }
        }
}
