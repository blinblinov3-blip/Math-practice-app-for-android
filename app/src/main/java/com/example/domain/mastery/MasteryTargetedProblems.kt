package com.example.domain.mastery

import com.example.domain.model.InteractiveLesson
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import com.example.domain.model.StandardCheckDifficulty
import kotlin.random.Random

data class NonPilotStandardProgress(
    val code: String,
    val masteryCount: Int = 0,
    val isCompleted: Boolean = false,
    val variantOffset: Int = 0
)

object MasteryTargetedProblems {

    fun generateDaily(
        tier: MathTier,
        lesson: InteractiveLesson,
        curriculum: MasteryCurriculum,
        masteryProgress: Map<String, StandardMasteryProgress>,
        nonPilotProgress: Map<String, NonPilotStandardProgress>,
        todayEpochDay: Long,
        seed: Long,
        slotCount: Int
    ): List<MathProblem> {
        val pools = pools(tier, lesson, curriculum, masteryProgress, nonPilotProgress, todayEpochDay)
        val plan = MasterySetPlanner.planDaily(
            slotCount = slotCount,
            dueReviewCodes = pools.dueReviewCodes,
            activeCodes = pools.activeCodes,
            interleaveCodes = pools.interleaveCodes,
            catalogCodes = pools.catalogCodes,
            seed = seed
        )
        val rng = Random(seed * 1009L + 13L)
        val capped = capMasteryChecks(plan, masteryProgress, pools.activeCodes, pools.catalogCodes)
        return capped.mapIndexed { index, (target, allowCheck) ->
            problemFor(
                target = target,
                lesson = lesson,
                curriculum = curriculum,
                masteryProgress = masteryProgress,
                nonPilotProgress = nonPilotProgress,
                rng = rng,
                id = "${todayEpochDay}_${tier.level}_${index}_${target.kind.name.lowercase()}",
                allowMixedCheck = allowCheck
            )
        }
    }

    /** Most mixed mastery-check items in one daily set; further check slots become learning practice. */
    const val MAX_CHECK_ITEMS_PER_SET = 3

    /** True when [target] would be served as a mixed mastery check. */
    internal fun isCheckSlot(target: MasterySetTarget, progress: Map<String, StandardMasteryProgress>): Boolean =
        target.isPilot && target.kind != PilotSlotKind.REVIEW &&
            (progress[target.standardCode]?.stage ?: MasteryStage.NOT_STARTED) == MasteryStage.PRACTICED

    /**
     * Keeps at most [MAX_CHECK_ITEMS_PER_SET] mastery-check items in a set. Extra check slots go to a
     * standard still being learned (round robin, keeping the mix balanced); when there is none, the
     * slot stays on its standard as a non-check practice item. Returns each target with whether a
     * mixed check is allowed for it.
     */
    internal fun capMasteryChecks(
        plan: List<MasterySetTarget>,
        progress: Map<String, StandardMasteryProgress>,
        activeCodes: List<String>,
        catalogCodes: Set<String>
    ): List<Pair<MasterySetTarget, Boolean>> {
        val learningCodes = activeCodes.filter { code ->
            !(progress[code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.PRACTICED)
        }
        var checks = 0
        var next = 0
        return plan.map { target ->
            if (!isCheckSlot(target, progress)) return@map target to true
            if (checks < MAX_CHECK_ITEMS_PER_SET) {
                checks++
                target to true
            } else if (learningCodes.isNotEmpty()) {
                val code = learningCodes[next++ % learningCodes.size]
                target.copy(kind = PilotSlotKind.ACTIVE, standardCode = code, isPilot = code in catalogCodes) to true
            } else {
                target to false
            }
        }
    }

    fun generateProgression(
        tier: MathTier,
        lesson: InteractiveLesson,
        curriculum: MasteryCurriculum,
        masteryProgress: Map<String, StandardMasteryProgress>,
        nonPilotProgress: Map<String, NonPilotStandardProgress>,
        todayEpochDay: Long,
        seed: Long
    ): MathProblem? {
        val pools = pools(tier, lesson, curriculum, masteryProgress, nonPilotProgress, todayEpochDay)
        val target = MasterySetPlanner.pickProgressionTarget(
            dueReviewCodes = pools.dueReviewCodes,
            activeCodes = pools.activeCodes,
            interleaveCodes = pools.interleaveCodes,
            catalogCodes = pools.catalogCodes,
            seed = seed
        ) ?: return null
        return problemFor(
            target = target,
            lesson = lesson,
            curriculum = curriculum,
            masteryProgress = masteryProgress,
            nonPilotProgress = nonPilotProgress,
            rng = Random(seed),
            id = "prog_${tier.level}_${target.standardCode}_$seed"
        )
    }

    fun skillStepLabel(meta: MasteryProblemMeta?): String? {
        if (meta == null) return null
        val title = meta.skillTitle?.takeIf { it.isNotBlank() } ?: meta.standardCode
        val step = meta.stepLabel?.takeIf { it.isNotBlank() } ?: defaultStepLabel(meta.itemKind, meta.difficulty)
        return "$title (${meta.standardCode}) · $step"
    }

    fun defaultStepLabel(kind: MasteryItemKind, difficulty: MasteryDifficulty): String = when (kind) {
        MasteryItemKind.MIXED_CHECK -> "Mixed check"
        MasteryItemKind.REVIEW -> "Review"
        MasteryItemKind.INTERLEAVED -> "Interleaved"
        MasteryItemKind.GUIDED -> "Basic"
        MasteryItemKind.PRACTICE -> when (difficulty) {
            MasteryDifficulty.BASIC -> "Basic"
            MasteryDifficulty.MEDIUM -> "Medium"
            MasteryDifficulty.HARD -> "Hard"
        }
    }

    internal data class StandardPools(
        val catalogCodes: Set<String>,
        val dueReviewCodes: List<String>,
        /** Sequence-aware standards to introduce/practice now, in teaching order. */
        val activeCodes: List<String>,
        /** Standards the learner has already met (for interleaved items). */
        val interleaveCodes: List<String>
    )

    internal fun pools(
        tier: MathTier,
        lesson: InteractiveLesson,
        curriculum: MasteryCurriculum,
        masteryProgress: Map<String, StandardMasteryProgress>,
        nonPilotProgress: Map<String, NonPilotStandardProgress>,
        todayEpochDay: Long
    ): StandardPools {
        val grade = when (tier) {
            MathTier.GRADE_6_CCSSM -> 6
            MathTier.GRADE_7_CCSSM -> 7
            else -> null
        }
        val catalog = if (grade != null) curriculum.standardsForGrade(grade) else emptyList()
        val catalogCodes = catalog.map { it.code }
        val leftoverTopics = lesson.standardTopics
            .map { it.code }
            .filterNot { topicCode -> isCoveredByPilot(topicCode, catalogCodes) }
        // Reviews are never gated by the teaching sequence.
        val dueReviewCodes = MasteryEngine.dueReviews(
            catalogCodes.map { code -> masteryProgress[code] ?: StandardMasteryProgress(code) },
            todayEpochDay
        ).map { it.standardCode }
        val activeCatalog = MasterySequence.activeStandards(catalog, masteryProgress).map { it.code }
        val unmasteredLeftover = leftoverTopics.filter { code ->
            val row = nonPilotProgress[code]
            row == null || (!row.isCompleted && row.masteryCount < 3)
        }
        val introduced = catalog.sortedBy { it.teachingOrder }.map { it.code }.filter { code ->
            (masteryProgress[code]?.stage ?: MasteryStage.NOT_STARTED) != MasteryStage.NOT_STARTED ||
                MasterySequence.hasBegunPractice(code, masteryProgress)
        }
        return StandardPools(
            catalogCodes = catalogCodes.toSet(),
            dueReviewCodes = dueReviewCodes,
            activeCodes = activeCatalog + unmasteredLeftover,
            interleaveCodes = (introduced + leftoverTopics).distinct()
        )
    }

    internal fun isCoveredByPilot(topicCode: String, pilotCodes: List<String>): Boolean =
        pilotCodes.any { code -> code == topicCode || code.startsWith("$topicCode.") }

    private fun problemFor(
        target: MasterySetTarget,
        lesson: InteractiveLesson,
        curriculum: MasteryCurriculum,
        masteryProgress: Map<String, StandardMasteryProgress>,
        nonPilotProgress: Map<String, NonPilotStandardProgress>,
        rng: Random,
        id: String,
        allowMixedCheck: Boolean = true
    ): MathProblem {
        return if (target.isPilot) {
            generatePilotProblem(
                code = target.standardCode,
                kind = target.kind,
                curriculum = curriculum,
                progress = masteryProgress[target.standardCode],
                rng = rng,
                id = id,
                allProgress = masteryProgress,
                allowMixedCheck = allowMixedCheck
            )
        } else {
            generateNonPilotProblem(
                lesson = lesson,
                code = target.standardCode,
                progress = nonPilotProgress[target.standardCode],
                seed = rng.nextLong(),
                id = id
            )
        }
    }

    fun generatePilotProblem(
        code: String,
        kind: PilotSlotKind,
        curriculum: MasteryCurriculum,
        progress: StandardMasteryProgress?,
        rng: Random,
        id: String,
        allProgress: Map<String, StandardMasteryProgress> = emptyMap(),
        allowMixedCheck: Boolean = true
    ): MathProblem {
        val standard = curriculum.standardsByCode.getValue(code)
        val stage = progress?.stage ?: MasteryStage.NOT_STARTED
        val resolvedKind = when {
            kind == PilotSlotKind.REVIEW || stage == MasteryStage.MASTERED || stage == MasteryStage.RETAINED ->
                MasteryItemKind.REVIEW
            // Over the daily check cap: keep the standard warm with a medium item that is not a check.
            stage == MasteryStage.PRACTICED && !allowMixedCheck -> MasteryItemKind.INTERLEAVED
            stage == MasteryStage.PRACTICED -> MasteryItemKind.MIXED_CHECK
            kind == PilotSlotKind.INTERLEAVED && stage.isAtLeast(MasteryStage.LEARNED) ->
                when (stage) {
                    MasteryStage.PRACTICED -> MasteryItemKind.MIXED_CHECK
                    MasteryStage.MASTERED, MasteryStage.RETAINED -> MasteryItemKind.REVIEW
                    else -> MasteryItemKind.PRACTICE
                }
            stage.isAtLeast(MasteryStage.LEARNED) -> MasteryItemKind.PRACTICE
            else -> MasteryItemKind.GUIDED
        }
        // Mastered/retained standards have passed every sub-skill, so reviews may use any of them.
        val reviewing = resolvedKind == MasteryItemKind.REVIEW &&
            (stage == MasteryStage.MASTERED || stage == MasteryStage.RETAINED)
        val openSkills = if (reviewing) {
            standard.subSkills
        } else {
            MasterySequence.unlockedSubSkills(standard, allProgress).ifEmpty { standard.subSkills }
        }
        val skill = when {
            resolvedKind == MasteryItemKind.MIXED_CHECK -> {
                openSkills.firstOrNull { item ->
                    progress?.subSkillProgress?.get(item.id)?.mixedCheckPassed != true
                } ?: openSkills.random(rng)
            }
            else -> openSkills.random(rng)
        }
        val difficulty = when (resolvedKind) {
            MasteryItemKind.GUIDED -> MasteryDifficulty.BASIC
            MasteryItemKind.PRACTICE ->
                MasteryEngine.nextPracticeDifficulty(progress ?: StandardMasteryProgress(code))
            MasteryItemKind.MIXED_CHECK, MasteryItemKind.REVIEW, MasteryItemKind.INTERLEAVED ->
                MasteryDifficulty.MEDIUM
        }
        return RpMasteryGenerators.generate(
            standard = standard,
            subSkill = skill,
            difficulty = difficulty,
            kind = resolvedKind,
            rng = rng,
            id = id
        )
    }

    fun generateNonPilotProblem(
        lesson: InteractiveLesson,
        code: String,
        progress: NonPilotStandardProgress?,
        seed: Long,
        id: String
    ): MathProblem {
        val mini = lesson.standardLessons.first { it.standardCode == code }
        val masteryCount = when {
            progress?.isCompleted == true -> 3
            else -> (progress?.masteryCount ?: 0).coerceIn(0, 3)
        }
        val difficultyCount = if (masteryCount >= 3) {
            seed.mod(3L).toInt()
        } else {
            masteryCount.coerceIn(0, 2)
        }
        val variantOffset = (progress?.variantOffset ?: 0) + seed.mod(97L).toInt()
        val check = mini.activeCheck(difficultyCount, variantOffset)
        val step = when {
            masteryCount >= 3 -> "Review"
            else -> StandardCheckDifficulty.forMasteryCount(difficultyCount).label
        }
        val correct = check.options[check.correctIndex]
        return MathProblem(
            id = id,
            tier = lesson.tier,
            topicTag = "[$code] ${mini.title}",
            prompt = check.question,
            formulaDisplay = mini.keyFormula.ifBlank { code },
            inputType = ProblemInputType.CHOICE,
            options = check.options,
            correctAnswer = correct,
            hint = check.explanation,
            solutionSteps = listOf(check.explanation),
            masteryMeta = MasteryProblemMeta(
                standardCode = code,
                subSkillId = code,
                difficulty = MasteryDifficulty.fromLadderIndex(difficultyCount),
                itemKind = if (masteryCount >= 3) MasteryItemKind.REVIEW else MasteryItemKind.PRACTICE,
                hintsAllowed = true,
                skillTitle = mini.title,
                stepLabel = step
            )
        )
    }
}
