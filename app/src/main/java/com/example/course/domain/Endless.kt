package com.example.course.domain

/**
 * Endless mode: unlimited questions from completed lessons, with a tier ladder. It changes only the tier, never
 * BKT or mastery. The rating is internal; the learner sees the level name and a progress bar.
 */
enum class EndlessLevel(
    /** Stored id: stable across builds (enum names can be renamed by the release shrinker). */
    val id: String,
    val label: String,
    /** Content tiers (1–3) served at this level, most preferred first. */
    val tiers: List<Int>
) {
    BEGINNER("beginner", "Beginner", listOf(1, 2)),
    NOVICE("novice", "Novice", listOf(2, 1)),
    INTERMEDIATE("intermediate", "Intermediate", listOf(2, 3, 1)),
    ADVANCED("advanced", "Advanced", listOf(3, 2)),
    ELITE("elite", "Elite", listOf(3));

    val targetTier: Int get() = tiers.first()

    companion object {
        fun fromId(id: String): EndlessLevel? = entries.firstOrNull { it.id == id }
    }
}

/** Endless settings in one place. */
object EndlessConfig {
    val START_LEVEL = EndlessLevel.BEGINNER

    /** Elite opens once Grades 7–8 are in the course. */
    const val ELITE_UNLOCKED = false

    const val POINTS_PER_LEVEL = 100
    const val POINTS_CORRECT = 20
    /** Bonus or reduction for a question harder or easier than the level's target tier (per tier of difference). */
    const val POINTS_PER_TIER_DIFFERENCE = 10
    const val POINTS_CORRECT_MIN = 5
    /** A correct answer after a hint still moves the bar, a little. */
    const val POINTS_HINTED = 5
    const val POINTS_WRONG = 10

    /** Misses in a row before dropping a level, so one slip never demotes. */
    const val DEMOTE_AFTER_MISSES = 3
    /** Where the bar starts after dropping a level. */
    const val POINTS_AFTER_DEMOTION = 50

    /** One Why question for every [HOW_PER_WHY] How questions. */
    const val HOW_PER_WHY = 2
    /** A problem isn't repeated within this many questions. */
    const val NO_REPEAT_WINDOW = 4

    /** A single overall tier for now. Per-topic tiers would use their own scope keys (e.g. a skill or unit id). */
    const val SCOPE_OVERALL = "overall"

    fun highestOpen(): EndlessLevel = if (ELITE_UNLOCKED) EndlessLevel.ELITE else EndlessLevel.ADVANCED
}

data class EndlessState(
    val level: EndlessLevel = EndlessConfig.START_LEVEL,
    val points: Int = 0,
    val missStreak: Int = 0,
    val answered: Int = 0,
    val correct: Int = 0
) {
    /** Internal rating, never shown. */
    val rating: Int get() = level.ordinal * EndlessConfig.POINTS_PER_LEVEL + points
    val progress: Float get() = (points.toFloat() / EndlessConfig.POINTS_PER_LEVEL).coerceIn(0f, 1f)
    val atTop: Boolean get() = level == EndlessConfig.highestOpen()

    fun encode(): String = listOf(level.id, points, missStreak, answered, correct).joinToString("|")

    companion object {
        /** Bad or missing data starts over at the start level (never crashes). */
        fun decode(raw: String?): EndlessState {
            val p = raw?.split('|') ?: return EndlessState()
            return runCatching {
                val level = EndlessLevel.fromId(p[0])!!.let { if (it.ordinal > EndlessConfig.highestOpen().ordinal) EndlessConfig.highestOpen() else it }
                EndlessState(level, p[1].toInt().coerceIn(0, EndlessConfig.POINTS_PER_LEVEL), p[2].toInt().coerceAtLeast(0), p[3].toInt().coerceAtLeast(0), p[4].toInt().coerceAtLeast(0))
            }.getOrDefault(EndlessState())
        }
    }
}

enum class EndlessChange { NONE, LEVEL_UP, LEVEL_DOWN }

data class EndlessOutcome(val state: EndlessState, val change: EndlessChange, val pointsDelta: Int)

object EndlessLadder {

    fun apply(state: EndlessState, itemTier: Int, correct: Boolean, hintsUsed: Int): EndlessOutcome {
        val c = EndlessConfig
        var s = state.copy(answered = state.answered + 1, correct = state.correct + if (correct) 1 else 0)
        if (correct) {
            val delta = if (hintsUsed > 0) c.POINTS_HINTED
            else maxOf(c.POINTS_CORRECT_MIN, c.POINTS_CORRECT + (itemTier - state.level.targetTier) * c.POINTS_PER_TIER_DIFFERENCE)
            var points = s.points + delta
            var level = s.level
            var change = EndlessChange.NONE
            if (points >= c.POINTS_PER_LEVEL) {
                if (level.ordinal < c.highestOpen().ordinal) {
                    level = EndlessLevel.entries[level.ordinal + 1]; points -= c.POINTS_PER_LEVEL; change = EndlessChange.LEVEL_UP
                } else points = c.POINTS_PER_LEVEL
            }
            s = s.copy(level = level, points = points, missStreak = 0)
            return EndlessOutcome(s, change, delta)
        }
        val streak = s.missStreak + 1
        if (streak >= c.DEMOTE_AFTER_MISSES) {
            return if (s.level.ordinal > 0) {
                EndlessOutcome(s.copy(level = EndlessLevel.entries[s.level.ordinal - 1], points = c.POINTS_AFTER_DEMOTION, missStreak = 0), EndlessChange.LEVEL_DOWN, -c.POINTS_WRONG)
            } else EndlessOutcome(s.copy(points = 0, missStreak = 0), EndlessChange.NONE, -s.points)
        }
        val newPoints = (s.points - c.POINTS_WRONG).coerceAtLeast(0)
        return EndlessOutcome(s.copy(points = newPoints, missStreak = streak), EndlessChange.NONE, newPoints - s.points)
    }

    /**
     * The next Endless question: only from completed lessons' skills, at the level's preferred tiers, least-seen
     * first, never a problem from the last [EndlessConfig.NO_REPEAT_WINDOW] questions.
     */
    fun next(pack: CoursePack, level: EndlessLevel, skills: List<String>, recentProblems: List<String>, servedCount: Int, seen: Map<String, Int>): Planner.Planned? {
        if (skills.isEmpty()) return null
        val wantWhy = servedCount % (EndlessConfig.HOW_PER_WHY + 1) == EndlessConfig.HOW_PER_WHY
        val avoid = recentProblems.takeLast(EndlessConfig.NO_REPEAT_WINDOW).toSet()
        val all = pack.checkProblems().flatMap { it.steps }.filter { it.skillId in skills }
        fun choose(track: Track?, avoidRecent: Boolean): OatStep? {
            val pool = all.filter { (track == null || it.track == track) && (!avoidRecent || it.problemId !in avoid) }
            for (tier in level.tiers) {
                pool.filter { it.tier == tier }.minWithOrNull(compareBy<OatStep>({ seen[it.id] ?: 0 }, { skills.indexOf(it.skillId) }, { it.id }))?.let { return it }
            }
            return pool.minWithOrNull(compareBy<OatStep>({ kotlin.math.abs(it.tier - level.targetTier) }, { seen[it.id] ?: 0 }, { it.id }))
        }
        val track = if (wantWhy) Track.WHY else Track.HOW
        val step = choose(track, true) ?: choose(null, true) ?: choose(null, false) ?: return null
        return Planner.plannedFor(pack, step, seen)
    }
}
