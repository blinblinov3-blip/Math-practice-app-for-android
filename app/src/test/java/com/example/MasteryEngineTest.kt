package com.example

import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasterySchedule
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.StandardMasteryProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryEngineTest {

    private fun fresh(code: String = "6.RP.A.1") = StandardMasteryProgress(standardCode = code)

    @Test
    fun learnedRequiresLessonOpenedAndGuidedCorrect() {
        val now = 1_000L
        val openedOnly = MasteryEngine.applyLessonOpened(fresh(), now)
        assertTrue(openedOnly.lessonOpened)
        assertEquals(MasteryStage.NOT_STARTED, openedOnly.stage)

        val guidedWithoutLesson = MasteryEngine.applyGuidedResult(fresh(), isCorrect = true, nowMillis = now)
        assertEquals(MasteryStage.NOT_STARTED, guidedWithoutLesson.stage)

        val missedGuided = MasteryEngine.applyGuidedResult(openedOnly, isCorrect = false, nowMillis = now)
        assertEquals(MasteryStage.NOT_STARTED, missedGuided.stage)

        val learned = MasteryEngine.applyGuidedResult(openedOnly, isCorrect = true, nowMillis = now)
        assertEquals(MasteryStage.LEARNED, learned.stage)
        assertEquals(now, learned.learnedAtMillis)
    }

    @Test
    fun practiceLadderAdvancesOnCorrectAndStepsBackOnMiss() {
        val now = 2_000L
        var progress = MasteryEngine.applyGuidedResult(
            MasteryEngine.applyLessonOpened(fresh(), now),
            isCorrect = true,
            nowMillis = now
        )
        assertEquals(0, progress.practiceLadderIndex)

        progress = MasteryEngine.applyPracticeResult(progress, MasteryDifficulty.BASIC, true, now)
        assertEquals(MasteryStage.LEARNED, progress.stage)
        assertEquals(1, progress.practiceLadderIndex)

        progress = MasteryEngine.applyPracticeResult(progress, MasteryDifficulty.MEDIUM, true, now)
        assertEquals(2, progress.practiceLadderIndex)

        val afterMiss = MasteryEngine.applyPracticeResult(progress, MasteryDifficulty.HARD, false, now)
        assertEquals(MasteryStage.LEARNED, afterMiss.stage)
        assertEquals(1, afterMiss.practiceLadderIndex)

        progress = MasteryEngine.applyPracticeResult(afterMiss, MasteryDifficulty.MEDIUM, true, now)
        progress = MasteryEngine.applyPracticeResult(progress, MasteryDifficulty.HARD, true, now)
        assertEquals(MasteryStage.PRACTICED, progress.stage)
        assertEquals(now, progress.practicedAtMillis)
    }

    @Test
    fun mixedCheckCoversEverySubSkillThenSchedulesFirstReview() {
        val now = 3_000L
        val today = 10_000L
        val skills = listOf("s1", "s2", "s3")
        var progress = practiced()
        progress = MasteryEngine.applyMixedCheckResult(progress, "s1", true, skills, now, today)
        assertEquals(MasteryStage.PRACTICED, progress.stage)
        progress = MasteryEngine.applyMixedCheckResult(progress, "s2", true, skills, now, today)
        progress = MasteryEngine.applyMixedCheckResult(progress, "s3", false, skills, now, today)
        assertEquals(MasteryStage.PRACTICED, progress.stage)
        assertFalse(progress.subSkillProgress["s3"]?.mixedCheckPassed == true)

        progress = MasteryEngine.applyMixedCheckResult(progress, "s3", true, skills, now, today)
        assertEquals(MasteryStage.MASTERED, progress.stage)
        assertEquals(today + MasterySchedule.REVIEW_OFFSETS_DAYS[0], progress.nextReviewEpochDay)
        assertEquals(0, progress.reviewIndex)
    }

    @Test
    fun missedReviewDropsToPracticedAndCorrectReviewsReachRetained() {
        val now = 4_000L
        var today = 20L
        var progress = mastered(today)
        assertTrue(MasteryEngine.isReviewDue(progress, today + 1))

        val missed = MasteryEngine.applyReviewResult(progress, isCorrect = false, nowMillis = now, todayEpochDay = today + 1)
        assertEquals(MasteryStage.PRACTICED, missed.stage)
        assertNull(missed.nextReviewEpochDay)
        assertNull(missed.masteredAtMillis)

        progress = mastered(today)
        MasterySchedule.REVIEW_OFFSETS_DAYS.forEach { offset ->
            today += offset
            progress = MasteryEngine.applyReviewResult(progress, isCorrect = true, nowMillis = now, todayEpochDay = today)
        }
        assertEquals(MasteryStage.RETAINED, progress.stage)
        assertEquals(now, progress.retainedAtMillis)
        assertNull(progress.nextReviewEpochDay)
    }

    @Test
    fun twoConsecutiveMissesSurfacePrerequisite() {
        var progress = MasteryEngine.applyMissTracking(fresh("7.RP.A.2"), false, 1L)
        progress = MasteryEngine.withSuggestedPrerequisite(
            progress,
            listOf("6.RP.A.3"),
            mapOf("6.RP.A.3" to MasteryStage.LEARNED)
        )
        assertNull(progress.suggestedPrerequisiteCode)

        progress = MasteryEngine.applyMissTracking(progress, false, 2L)
        progress = MasteryEngine.withSuggestedPrerequisite(
            progress,
            listOf("6.RP.A.3"),
            mapOf("6.RP.A.3" to MasteryStage.LEARNED)
        )
        assertEquals("6.RP.A.3", progress.suggestedPrerequisiteCode)

        progress = MasteryEngine.applyMissTracking(progress, true, 3L)
        progress = MasteryEngine.withSuggestedPrerequisite(
            progress,
            listOf("6.RP.A.3"),
            mapOf("6.RP.A.3" to MasteryStage.LEARNED)
        )
        assertNull(progress.suggestedPrerequisiteCode)
    }

    @Test
    fun tierAdvanceRequiresAllMasteredAndEightyPercentRetained() {
        val codes = listOf("6.RP.A.1", "6.RP.A.2", "6.RP.A.3")
        val twoRetained = codes.associateWith { code ->
            StandardMasteryProgress(
                standardCode = code,
                stage = if (code == "6.RP.A.3") MasteryStage.MASTERED else MasteryStage.RETAINED
            )
        }
        val almost = MasteryEngine.evaluateTierAdvance(1, codes, twoRetained)
        assertTrue(almost.allMastered)
        assertEquals(2, almost.retainedCount)
        assertFalse(almost.meetsRetentionThreshold)
        assertFalse(almost.eligible)

        val allRetained = codes.associateWith { StandardMasteryProgress(it, stage = MasteryStage.RETAINED) }
        val ready = MasteryEngine.evaluateTierAdvance(1, codes, allRetained)
        assertTrue(ready.eligible)
        assertEquals(MasteryEngine.requiredCodesForTier(1), codes)
    }

    private fun practiced(): StandardMasteryProgress = StandardMasteryProgress(
        standardCode = "6.RP.A.1",
        stage = MasteryStage.PRACTICED,
        lessonOpenedAtMillis = 1L,
        learnedAtMillis = 2L,
        practicedAtMillis = 3L,
        practiceLadderIndex = 3
    )

    private fun mastered(today: Long): StandardMasteryProgress = practiced().copy(
        stage = MasteryStage.MASTERED,
        masteredAtMillis = 4L,
        reviewIndex = 0,
        nextReviewEpochDay = today + 1
    )
}
