package com.example.course

import com.example.course.domain.AnswerKind
import com.example.course.domain.Bkt
import com.example.course.domain.BktParams
import com.example.course.domain.MasteryRule
import com.example.course.domain.TrackEvidence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BktAndMasteryTest {
    private val p = BktParams()

    @Test
    fun updateMatchesTheTextbookFormulas() {
        // P(L|correct) = .1*.9 / (.1*.9 + .9*.25) = 0.285714…; then + (1 - P)*T
        val post = 0.09 / (0.09 + 0.9 * 0.25)
        assertEquals(post + (1 - post) * 0.1, Bkt.update(0.1, true, AnswerKind.CHOICE, p), 1e-12)
        // P(L|wrong) = .1*.1 / (.1*.1 + .9*.75)
        val postW = 0.01 / (0.01 + 0.9 * 0.75)
        assertEquals(postW + (1 - postW) * 0.1, Bkt.update(0.1, false, AnswerKind.CHOICE, p), 1e-12)
        // typed answers use the lower guess, so a correct typed answer is stronger evidence
        assertTrue(Bkt.update(0.1, true, AnswerKind.TYPED, p) > Bkt.update(0.1, true, AnswerKind.CHOICE, p))
    }

    @Test
    fun fourCorrectMultipleChoiceAnswersReachTheThresholdButThreeDoNot() {
        var l = p.probMastery
        repeat(3) { l = Bkt.update(l, true, AnswerKind.CHOICE, p) }
        assertTrue("3 answers: $l", l < Bkt.MASTERY_THRESHOLD)
        l = Bkt.update(l, true, AnswerKind.CHOICE, p)
        assertTrue("4 answers: $l", l >= Bkt.MASTERY_THRESHOLD)
    }

    @Test
    fun propertyCorrectNeverLowersAndWrongNeverRaisesPastTransit() {
        val rng = Random(7)
        repeat(2000) {
            val l = rng.nextDouble()
            val kind = if (rng.nextBoolean()) AnswerKind.CHOICE else AnswerKind.TYPED
            val up = Bkt.update(l, true, kind, p)
            val down = Bkt.update(l, false, kind, p)
            assertTrue(up >= l - 1e-12)
            assertTrue(down <= up)
            assertTrue(up in 0.0..1.0 && down in 0.0..1.0)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun degenerateParametersAreRejected() {
        BktParams(probSlip = 0.5, probGuessChoice = 0.6)
    }

    @Test
    fun masteryNeedsBothTracksAnswersTiersAndTwoCorrectWhys() {
        val strong = TrackEvidence(0.97, attempts = 3, correct = 3, correctTiers = setOf(1, 2))
        val strongWhy = TrackEvidence(0.96, attempts = 2, correct = 2)
        assertTrue(MasteryRule.isMastered(strong, strongWhy))
        // why below threshold
        assertFalse(MasteryRule.isMastered(strong, strongWhy.copy(pLearned = 0.94)))
        // how below threshold
        assertFalse(MasteryRule.isMastered(strong.copy(pLearned = 0.9), strongWhy))
        // one tier only
        assertFalse(MasteryRule.isMastered(strong.copy(correctTiers = setOf(1)), strongWhy))
        // only one correct why
        assertFalse(MasteryRule.isMastered(strong, strongWhy.copy(correct = 1)))
        // fewer than five answers in total
        assertFalse(MasteryRule.isMastered(strong.copy(attempts = 2), strongWhy))
        assertEquals(5, MasteryRule.missing(TrackEvidence(0.1), TrackEvidence(0.1)).size)
    }
}
