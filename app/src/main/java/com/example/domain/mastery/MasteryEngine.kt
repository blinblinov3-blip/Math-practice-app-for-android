package com.example.domain.mastery

object MasteryEngine {

    fun applyLessonOpened(
        progress: StandardMasteryProgress,
        nowMillis: Long
    ): StandardMasteryProgress {
        val openedAt = progress.lessonOpenedAtMillis ?: nowMillis
        if (progress.stage.isAtLeast(MasteryStage.LEARNED)) {
            return progress.copy(
                lessonOpenedAtMillis = openedAt,
                updatedAtMillis = nowMillis
            )
        }
        return progress.copy(
            lessonOpenedAtMillis = openedAt,
            stage = MasteryStage.LEARNED,
            learnedAtMillis = progress.learnedAtMillis ?: nowMillis,
            updatedAtMillis = nowMillis
        )
    }

    fun applyGuidedResult(
        progress: StandardMasteryProgress,
        isCorrect: Boolean,
        nowMillis: Long
    ): StandardMasteryProgress {
        if (!isCorrect || progress.lessonOpenedAtMillis == null) {
            return applyMissTracking(progress, isCorrect, nowMillis)
        }
        if (progress.stage.isAtLeast(MasteryStage.LEARNED)) {
            return applyMissTracking(progress, isCorrect = true, nowMillis = nowMillis)
        }
        return applyMissTracking(
            progress.copy(
                stage = MasteryStage.LEARNED,
                learnedAtMillis = nowMillis,
                updatedAtMillis = nowMillis
            ),
            isCorrect = true,
            nowMillis = nowMillis
        )
    }

    /**
     * 3-in-a-row ladder: a correct answer at the current difficulty (basic -> medium -> hard)
     * advances one step. A miss steps back one. Completing a correct hard item reaches PRACTICED.
     */
    fun applyPracticeResult(
        progress: StandardMasteryProgress,
        presentedDifficulty: MasteryDifficulty,
        isCorrect: Boolean,
        nowMillis: Long
    ): StandardMasteryProgress {
        if (!progress.stage.isAtLeast(MasteryStage.LEARNED) ||
            progress.stage.isAtLeast(MasteryStage.PRACTICED)
        ) {
            return applyMissTracking(progress, isCorrect, nowMillis)
        }
        var ladder = progress.practiceLadderIndex.coerceIn(0, 2)
        val expected = MasteryDifficulty.fromLadderIndex(ladder)
        if (presentedDifficulty != expected) {
            // Still accept a harder correct as progress if the learner is at least at that rung.
            if (!(isCorrect && presentedDifficulty.ladderIndex >= ladder)) {
                return applyMissTracking(progress, isCorrect, nowMillis)
            }
            ladder = presentedDifficulty.ladderIndex
        }
        return if (isCorrect) {
            if (ladder >= 2) {
                applyMissTracking(
                    progress.copy(
                        stage = MasteryStage.PRACTICED,
                        practicedAtMillis = nowMillis,
                        practiceLadderIndex = 3,
                        updatedAtMillis = nowMillis
                    ),
                    isCorrect = true,
                    nowMillis = nowMillis
                )
            } else {
                applyMissTracking(
                    progress.copy(
                        practiceLadderIndex = ladder + 1,
                        updatedAtMillis = nowMillis
                    ),
                    isCorrect = true,
                    nowMillis = nowMillis
                )
            }
        } else {
            applyMissTracking(
                progress.copy(
                    practiceLadderIndex = (ladder - 1).coerceAtLeast(0),
                    updatedAtMillis = nowMillis
                ),
                isCorrect = false,
                nowMillis = nowMillis
            )
        }
    }

    fun applyMixedCheckResult(
        progress: StandardMasteryProgress,
        subSkillId: String,
        isCorrect: Boolean,
        allSubSkillIds: List<String>,
        nowMillis: Long,
        todayEpochDay: Long
    ): StandardMasteryProgress {
        if (progress.stage != MasteryStage.PRACTICED) {
            return applyMissTracking(progress, isCorrect, nowMillis)
        }
        val existing = progress.subSkillProgress[subSkillId] ?: SubSkillProgress(
            subSkillId = subSkillId,
            standardCode = progress.standardCode
        )
        val updatedSkill = existing.copy(
            mixedCheckPassed = if (isCorrect) true else false,
            updatedAtMillis = nowMillis
        )
        val nextMap = progress.subSkillProgress + (subSkillId to updatedSkill)
        val allPassed = allSubSkillIds.isNotEmpty() &&
            allSubSkillIds.all { id -> nextMap[id]?.mixedCheckPassed == true }
        val advanced = if (allPassed) {
            progress.copy(
                stage = MasteryStage.MASTERED,
                masteredAtMillis = nowMillis,
                reviewIndex = 0,
                nextReviewEpochDay = todayEpochDay + MasterySchedule.REVIEW_OFFSETS_DAYS.first(),
                subSkillProgress = nextMap,
                updatedAtMillis = nowMillis
            )
        } else {
            progress.copy(
                subSkillProgress = nextMap,
                updatedAtMillis = nowMillis
            )
        }
        return applyMissTracking(advanced, isCorrect, nowMillis)
    }

    fun applyReviewResult(
        progress: StandardMasteryProgress,
        isCorrect: Boolean,
        nowMillis: Long,
        todayEpochDay: Long
    ): StandardMasteryProgress {
        if (progress.stage != MasteryStage.MASTERED && progress.stage != MasteryStage.RETAINED) {
            return applyMissTracking(progress, isCorrect, nowMillis)
        }
        if (!isCorrect) {
            val resetChecks = progress.subSkillProgress.mapValues { (_, row) ->
                row.copy(mixedCheckPassed = false, updatedAtMillis = nowMillis)
            }
            return applyMissTracking(
                progress.copy(
                    stage = MasteryStage.PRACTICED,
                    masteredAtMillis = null,
                    retainedAtMillis = null,
                    reviewIndex = 0,
                    nextReviewEpochDay = null,
                    subSkillProgress = resetChecks,
                    updatedAtMillis = nowMillis
                ),
                isCorrect = false,
                nowMillis = nowMillis
            )
        }
        val nextIndex = progress.reviewIndex + 1
        return if (nextIndex >= MasterySchedule.REVIEW_OFFSETS_DAYS.size) {
            applyMissTracking(
                progress.copy(
                    stage = MasteryStage.RETAINED,
                    retainedAtMillis = nowMillis,
                    reviewIndex = nextIndex,
                    nextReviewEpochDay = null,
                    updatedAtMillis = nowMillis
                ),
                isCorrect = true,
                nowMillis = nowMillis
            )
        } else {
            applyMissTracking(
                progress.copy(
                    reviewIndex = nextIndex,
                    nextReviewEpochDay = todayEpochDay + MasterySchedule.REVIEW_OFFSETS_DAYS[nextIndex],
                    updatedAtMillis = nowMillis
                ),
                isCorrect = true,
                nowMillis = nowMillis
            )
        }
    }

    fun applyMissTracking(
        progress: StandardMasteryProgress,
        isCorrect: Boolean,
        nowMillis: Long
    ): StandardMasteryProgress {
        val misses = if (isCorrect) 0 else progress.consecutiveMisses + 1
        return progress.copy(
            consecutiveMisses = misses,
            updatedAtMillis = nowMillis
        )
    }

    fun withSuggestedPrerequisite(
        progress: StandardMasteryProgress,
        prerequisiteCodes: List<String>,
        prerequisiteStages: Map<String, MasteryStage>
    ): StandardMasteryProgress {
        if (progress.consecutiveMisses < MasterySchedule.CONSECUTIVE_MISSES_FOR_REMEDIATION) {
            return progress.copy(suggestedPrerequisiteCode = null)
        }
        val suggestion = prerequisiteCodes.firstOrNull { code ->
            val stage = prerequisiteStages[code] ?: MasteryStage.NOT_STARTED
            !stage.isAtLeast(MasteryStage.MASTERED)
        } ?: prerequisiteCodes.firstOrNull()
        return progress.copy(suggestedPrerequisiteCode = suggestion)
    }

    fun isReviewDue(progress: StandardMasteryProgress, todayEpochDay: Long): Boolean {
        val dueOn = progress.nextReviewEpochDay ?: return false
        return (progress.stage == MasteryStage.MASTERED || progress.stage == MasteryStage.RETAINED) &&
            dueOn <= todayEpochDay
    }

    fun dueReviews(
        progress: Collection<StandardMasteryProgress>,
        todayEpochDay: Long
    ): List<StandardMasteryProgress> = progress.filter { isReviewDue(it, todayEpochDay) }

    fun nextPracticeDifficulty(progress: StandardMasteryProgress): MasteryDifficulty =
        MasteryDifficulty.fromLadderIndex(progress.practiceLadderIndex.coerceIn(0, 2))

    fun evaluateTierAdvance(
        tierLevel: Int,
        requiredCodes: List<String>,
        progressByCode: Map<String, StandardMasteryProgress>
    ): PilotTierAdvanceStatus {
        val stages = requiredCodes.map { code ->
            progressByCode[code]?.stage ?: MasteryStage.NOT_STARTED
        }
        val allMastered = stages.isNotEmpty() &&
            stages.all { it.isAtLeast(MasteryStage.MASTERED) }
        val retainedCount = stages.count { it == MasteryStage.RETAINED }
        val fraction = if (requiredCodes.isEmpty()) {
            0f
        } else {
            retainedCount.toFloat() / requiredCodes.size.toFloat()
        }
        val meetsRetention = fraction >= MasterySchedule.RETENTION_THRESHOLD
        return PilotTierAdvanceStatus(
            tierLevel = tierLevel,
            requiredCodes = requiredCodes,
            allMastered = allMastered,
            retainedCount = retainedCount,
            retainedFraction = fraction,
            meetsRetentionThreshold = meetsRetention,
            eligible = allMastered && meetsRetention
        )
    }

    fun requiredCodesForTier(tierLevel: Int): List<String> = when (tierLevel) {
        1 -> listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3")
        2 -> listOf("7.RP.A.1", "7.RP.A.2", "7.RP.A.3")
        else -> emptyList()
    }
}
