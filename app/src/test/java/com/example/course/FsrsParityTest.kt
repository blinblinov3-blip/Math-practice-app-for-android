package com.example.course

import com.example.course.domain.fsrs.FsrsCard
import com.example.course.domain.fsrs.FsrsRating
import com.example.course.domain.fsrs.FsrsScheduler
import com.example.course.domain.fsrs.FsrsState
import io.github.openspacedrepetition.Card
import io.github.openspacedrepetition.Rating
import io.github.openspacedrepetition.Scheduler
import io.github.openspacedrepetition.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

/** The vendored Kotlin port must schedule exactly like java-fsrs 1.0.0 (the real jar, test-only). */
class FsrsParityTest {

    private fun javaScheduler(retention: Double, steps: Boolean, fuzz: Boolean): Scheduler = Scheduler.builder()
        .desiredRetention(retention)
        .learningSteps(if (steps) arrayOf(Duration.ofMinutes(1), Duration.ofMinutes(10)) else arrayOf())
        .relearningSteps(if (steps) arrayOf(Duration.ofMinutes(10)) else arrayOf())
        .enableFuzzing(fuzz)
        .build()

    private fun kotlinScheduler(retention: Double, steps: Boolean, fuzz: Boolean) = FsrsScheduler(
        desiredRetention = retention,
        learningStepsMillis = if (steps) longArrayOf(60_000, 600_000) else LongArray(0),
        relearningStepsMillis = if (steps) longArrayOf(600_000) else LongArray(0),
        enableFuzzing = fuzz
    )

    private fun runParity(retention: Double, steps: Boolean, fuzz: Boolean, seed: Int) {
        val js = javaScheduler(retention, steps, fuzz)
        val ks = kotlinScheduler(retention, steps, fuzz)
        val start = Instant.parse("2026-12-01T15:00:00Z")
        var jc: Card = Card.builder().cardId(1).due(start).build()
        var kc = FsrsCard(dueMillis = start.toEpochMilli())
        var now = start
        val rng = Random(seed)
        repeat(60) { i ->
            val r = when (rng.nextInt(10)) { 0, 1 -> 1; 2 -> 2; 9 -> 4; else -> 3 }
            jc = js.reviewCard(jc, Rating.entries[r - 1], now).card()
            kc = ks.review(kc, FsrsRating.entries[r - 1], now.toEpochMilli())
            val where = "seed=$seed review=$i rating=$r retention=$retention steps=$steps fuzz=$fuzz"
            assertEquals(where, jc.state.value, kc.state.value)
            assertEquals(where, jc.step, kc.step)
            assertEquals(where, jc.stability!!, kc.stability!!, 1e-9)
            assertEquals(where, jc.difficulty!!, kc.difficulty!!, 1e-9)
            assertEquals(where, jc.due.toEpochMilli(), kc.dueMillis)
            assertEquals(where, jc.lastReview.toEpochMilli(), kc.lastReviewMillis)
            // next review: on time, early, or late (sometimes the same day)
            val gap = jc.due.toEpochMilli() - now.toEpochMilli()
            val factor = listOf(0.0, 0.5, 1.0, 1.0, 1.7, 3.0)[rng.nextInt(6)]
            now = now.plusMillis((gap * factor).toLong() + rng.nextLong(0, 3_600_000))
            assertEquals(where, js.getCardRetrievability(jc, now), ks.retrievability(kc, now.toEpochMilli()), 1e-12)
        }
    }

    @Test
    fun matchesJavaFsrsWithDefaultSettings() {
        for (seed in 1..20) runParity(0.9, steps = true, fuzz = false, seed = seed)
    }

    @Test
    fun matchesJavaFsrsWithFuzzing() {
        // Both use java.util.Random(42) and draw in the same order, so fuzzed intervals agree too.
        runParity(0.9, steps = true, fuzz = true, seed = 99)
    }

    @Test
    fun matchesJavaFsrsWithTheCourseSettings() {
        for (seed in 1..20) runParity(0.95, steps = false, fuzz = false, seed = seed)
    }

    @Test
    fun courseSchedulerGoesStraightToDayIntervalsAtRetention95() {
        val s = FsrsScheduler.course()
        assertEquals(0.95, s.desiredRetention, 0.0)
        val now = 1_800_000_000_000L
        val c = s.review(FsrsCard(dueMillis = now), FsrsRating.GOOD, now)
        assertEquals(FsrsState.REVIEW, c.state)
        assertTrue(c.dueMillis - now >= FsrsScheduler.DAY)
        // Higher retention means shorter intervals than the 0.9 default for the same stability.
        assertTrue(s.nextInterval(30.0) < FsrsScheduler(enableFuzzing = false).nextInterval(30.0))
        // Again after a lapse still schedules at least a day out (no same-day relearning steps).
        val lapsed = s.review(c, FsrsRating.AGAIN, c.dueMillis)
        assertTrue(lapsed.dueMillis - c.dueMillis >= FsrsScheduler.DAY)
        assertEquals(State.REVIEW.value, lapsed.state.value)
    }
}
