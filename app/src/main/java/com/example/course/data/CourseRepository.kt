package com.example.course.data

import android.content.Context
import com.example.course.domain.BktParams
import com.example.course.domain.CourseFiles
import com.example.course.domain.CourseItem
import com.example.course.domain.CourseLoader
import com.example.course.domain.CoursePack
import com.example.course.domain.EndlessLadder
import com.example.course.domain.EndlessOutcome
import com.example.course.domain.EndlessState
import com.example.course.domain.TestAnswer
import com.example.course.domain.LearnerModel
import com.example.course.domain.LessonPath
import com.example.course.domain.ScoredAnswer
import com.example.course.domain.SessionKind
import com.example.course.domain.SkillState
import com.example.course.domain.Track
import com.example.course.domain.TrackEvidence
import com.example.course.domain.fsrs.FsrsCard
import com.example.course.domain.fsrs.FsrsScheduler
import com.example.course.domain.fsrs.FsrsState
import com.example.data.local.AppDatabase
import com.example.data.local.PlacementStatus
import com.example.data.local.UserPreferencesRepository
import com.example.domain.mastery.EpochClock
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** What the upgrade notice tells the learner will be erased. */
data class LegacySummary(
    val answers: Int,
    val standardsStarted: Int,
    val lessonsOpened: Int,
    val sessions: Int,
    val placementTaken: Boolean,
    val streak: Int
) {
    val hasProgress: Boolean get() = answers > 0 || standardsStarted > 0 || lessonsOpened > 0 || sessions > 0 || placementTaken || streak > 0
}

data class AnsweredItem(val item: CourseItem, val response: String, val correct: Boolean, val hintsUsed: Int, val eediId: String?)

@Singleton
class CourseRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val preferences: UserPreferencesRepository,
    private val coursePreferences: CoursePreferences,
    private val clock: EpochClock
) {
    private val dao: CourseDao get() = database.courseDao()
    private val writeLock = Mutex()

    val scheduler: FsrsScheduler = FsrsScheduler.course()

    val pack: CoursePack by lazy {
        CourseLoader.load(CourseFiles { path -> context.assets.open(path).bufferedReader().use { it.readText() } })
    }

    fun now(): Long = clock.nowMillis()

    fun observeLessons(): Flow<List<CourseLessonProgressEntity>> = dao.observeLessons()

    fun observeSkillStates(): Flow<Map<String, SkillState>> =
        combine(dao.observeTracks(), dao.observeCards()) { tracks, cards -> assemble(tracks, cards) }

    fun observeRecentAttempts(limit: Int = 50): Flow<List<CourseAttemptEntity>> = dao.observeRecentAttempts(limit)

    val upgradeResolved: Flow<Boolean> get() = coursePreferences.upgradeResolved

    suspend fun skillStates(): Map<String, SkillState> = withContext(Dispatchers.IO) { assemble(dao.tracks(), dao.cards()) }

    suspend fun seen(): Map<String, Int> = withContext(Dispatchers.IO) { dao.seenCounts().associate { it.stepId to it.n } }

    private fun params(skillId: String): BktParams = pack.bktFor(skillId)

    private fun assemble(tracks: List<CourseSkillTrackEntity>, cards: List<CourseReviewCardEntity>): Map<String, SkillState> =
        pack.course.skills.associate { sk ->
            val how = tracks.firstOrNull { it.skillId == sk.id && it.track == Track.HOW.key }
            val why = tracks.firstOrNull { it.skillId == sk.id && it.track == Track.WHY.key }
            val c = cards.firstOrNull { it.skillId == sk.id }
            val p0 = params(sk.id).probMastery
            sk.id to SkillState(
                skillId = sk.id,
                how = how?.toEvidence() ?: TrackEvidence(p0),
                why = why?.toEvidence() ?: TrackEvidence(p0),
                masteredAtMillis = c?.masteredAtMillis,
                card = c?.toCard(),
                successfulReviews = c?.successfulReviews ?: 0,
                lapses = c?.lapses ?: 0,
                sessionsAfterLesson = c?.sessionsAfterLesson ?: 0
            )
        }

    private fun CourseSkillTrackEntity.toEvidence() = TrackEvidence(
        pLearned, attempts, correct, correctTiers.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    )

    private fun CourseReviewCardEntity.toCard(): FsrsCard? {
        val st = fsrsState ?: return null
        return FsrsCard(FsrsState.of(st), fsrsStep, stability, difficulty, dueMillis ?: 0L, lastReviewMillis)
    }

    private suspend fun save(state: SkillState, now: Long) {
        for (t in Track.entries) {
            val e = state.track(t)
            dao.upsertTrack(CourseSkillTrackEntity(state.skillId, t.key, e.pLearned, e.attempts, e.correct, e.correctTiers.sorted().joinToString(","), now))
        }
        val c = state.card
        dao.upsertCard(
            CourseReviewCardEntity(
                skillId = state.skillId, masteredAtMillis = state.masteredAtMillis, fsrsState = c?.state?.value, fsrsStep = c?.step,
                stability = c?.stability, difficulty = c?.difficulty, dueMillis = c?.dueMillis, lastReviewMillis = c?.lastReviewMillis,
                successfulReviews = state.successfulReviews, lapses = state.lapses, sessionsAfterLesson = state.sessionsAfterLesson
            )
        )
    }

    /**
     * Records answers and applies them to the learner model. Check and practice sessions call this after every
     * answer (so nothing is lost if the app is closed mid-session); a review calls it once with both answers,
     * because its FSRS rating depends on all of them.
     */
    suspend fun record(kind: SessionKind, lessonId: String, answers: List<AnsweredItem>): Map<String, SkillState> =
        withContext(Dispatchers.IO + NonCancellable) {
            writeLock.withLock {
                val now = clock.nowMillis()
                database.withTransaction {
                    insert(kind, lessonId, answers, now)
                    // A Test's answers are stored as they come but applied only when the Test finishes (applyTest);
                    // Endless never touches the learner model.
                    if (kind != SessionKind.EXPLORE && !kind.isTest && kind != SessionKind.ENDLESS) {
                        val states = assemble(dao.tracks(), dao.cards())
                        val scored = answers.map { ScoredAnswer(it.item.skillId, it.item.track, it.item.tier, it.item.answerKind, it.correct, it.hintsUsed) }
                        for (skillId in scored.map { it.skillId }.distinct()) {
                            val before = states.getValue(skillId)
                            val after = LearnerModel.apply(before, kind, scored, now, params(skillId), scheduler)
                            if (after != before) save(after, now)
                        }
                    }
                }
                assemble(dao.tracks(), dao.cards())
            }
        }

    private suspend fun insert(kind: SessionKind, lessonId: String, answers: List<AnsweredItem>, now: Long) {
        dao.insertAttempts(answers.map { a ->
            CourseAttemptEntity(
                sessionKind = kind.key, lessonId = lessonId, problemId = a.item.problem.id, stepId = a.item.step.id,
                variant = a.item.variant, skillId = a.item.skillId, track = a.item.track.key, tier = a.item.tier,
                correct = a.correct, hintsUsed = a.hintsUsed, response = a.response.take(500), eediMisconception = a.eediId,
                answeredAtMillis = now
            )
        })
    }

    /**
     * Applies a finished Test (or review Test) to mastery, in one transaction: BKT for every answer, then each tested
     * skill is mastered exactly when the rule passes. The answers themselves were already stored by [record].
     * This is the only place mastery changes.
     */
    suspend fun applyTest(kind: SessionKind, skills: List<String>, answers: List<TestAnswer>, passed: Set<String>? = null): Map<String, SkillState> =
        withContext(Dispatchers.IO + NonCancellable) {
            require(kind.isTest)
            writeLock.withLock {
                val now = clock.nowMillis()
                database.withTransaction {
                    val states = assemble(dao.tracks(), dao.cards())
                    val scored = answers.map { it.scored() }
                    for (skillId in skills) {
                        val before = states.getValue(skillId)
                        val after = LearnerModel.apply(before, kind, scored, now, params(skillId), scheduler, passed?.let { skillId in it })
                        if (after != before) save(after, now)
                    }
                }
                assemble(dao.tracks(), dao.cards())
            }
        }

    fun observeEndless(): Flow<EndlessState> = coursePreferences.endless()

    /** Stores an Endless answer and moves the Endless tier. Never touches BKT or mastery. */
    suspend fun recordEndless(lessonId: String, answer: AnsweredItem): EndlessOutcome = withContext(Dispatchers.IO + NonCancellable) {
        writeLock.withLock {
            val now = clock.nowMillis()
            database.withTransaction { insert(SessionKind.ENDLESS, lessonId, listOf(answer), now) }
            var outcome: EndlessOutcome? = null
            coursePreferences.updateEndless { st ->
                EndlessLadder.apply(st, answer.item.tier, answer.correct, answer.hintsUsed).also { outcome = it }.state
            }
            outcome!!
        }
    }

    /** Recent problem ids answered in Endless, oldest first (to avoid repeats). */
    suspend fun recentEndlessProblems(limit: Int = 10): List<String> = withContext(Dispatchers.IO) {
        dao.recentProblems(SessionKind.ENDLESS.key, limit).reversed()
    }

    suspend fun startLesson(lessonId: String, path: LessonPath) = withContext(Dispatchers.IO) {
        val now = clock.nowMillis()
        val row = dao.lesson(lessonId)
        dao.upsertLesson(
            row?.copy(lastPath = path.key, startedAtMillis = row.startedAtMillis ?: now)
                ?: CourseLessonProgressEntity(lessonId, path.key, now, null, 0, 0)
        )
    }

    suspend fun completeLesson(lessonId: String, path: LessonPath) = withContext(Dispatchers.IO + NonCancellable) {
        val now = clock.nowMillis()
        val row = dao.lesson(lessonId) ?: CourseLessonProgressEntity(lessonId, path.key, now, null, 0, 0)
        dao.upsertLesson(
            row.copy(
                lastPath = path.key, completedAtMillis = row.completedAtMillis ?: now,
                shortCompletions = row.shortCompletions + if (path == LessonPath.SHORT) 1 else 0,
                fullCompletions = row.fullCompletions + if (path == LessonPath.FULL) 1 else 0
            )
        )
    }

    // ---------------------------------------------------------------------------------------------------------
    // Upgrade from the retired Grade 6 pack, and reset
    // ---------------------------------------------------------------------------------------------------------

    /** Learner data left by 7.x (not the seeded catalogue rows): answers, progress, sessions, placement, streak. */
    suspend fun legacySummary(): LegacySummary = withContext(Dispatchers.IO) {
        fun count(sql: String): Int = runCatching {
            database.openHelper.readableDatabase.query(sql).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        }.getOrDefault(0)
        val prefs = preferences.getSnapshot()
        LegacySummary(
            answers = count("SELECT COUNT(*) FROM problem_attempts") + count("SELECT COUNT(*) FROM misconception_events") +
                count("SELECT COUNT(*) FROM answer_kind_events"),
            standardsStarted = count("SELECT COUNT(*) FROM mastery_standard_progress") + count("SELECT COUNT(*) FROM mastery_sub_skill_progress WHERE attemptCount > 0"),
            lessonsOpened = count("SELECT COUNT(*) FROM standard_lesson_progress") + count("SELECT COUNT(*) FROM lesson_progress WHERE completionCount > 0 OR isCompleted = 1"),
            sessions = count("SELECT COUNT(*) FROM daily_sessions"),
            placementTaken = prefs.placementStatus != PlacementStatus.NONE,
            streak = maxOf(prefs.currentStreak, prefs.bestStreak)
        )
    }

    /**
     * Decides at start-up whether the upgrade notice is needed. A fresh install (or a 7.x install with no learner
     * activity) needs none, and is marked resolved. Old progress is never touched here.
     */
    suspend fun upgradeNoticeNeeded(): Boolean {
        if (coursePreferences.isUpgradeResolved()) return false
        if (legacySummary().hasProgress) return true
        coursePreferences.setUpgradeResolved(true)
        return false
    }

    /**
     * Erases all learner data, old (7.x) and new (course), keeping only the theme. Used by the upgrade notice after
     * its confirmation steps, and by Settings > Reset. Runs to completion even if the screen goes away.
     */
    suspend fun eraseAllLearnerDataKeepTheme() = withContext(Dispatchers.IO + NonCancellable) {
        writeLock.withLock {
            database.clearAllTables()
            preferences.resetAllLearnerData()
            coursePreferences.clearEndless()
            coursePreferences.setUpgradeResolved(true)
        }
    }
}
