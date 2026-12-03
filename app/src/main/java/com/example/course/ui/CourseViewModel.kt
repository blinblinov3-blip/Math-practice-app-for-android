package com.example.course.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.course.data.AnsweredItem
import com.example.course.data.CourseRepository
import com.example.course.data.LegacySummary
import com.example.course.data.PhetSimCache
import com.example.course.domain.CourseItem
import com.example.course.domain.CoursePack
import com.example.course.domain.CourseResponse
import com.example.course.domain.GradeResult
import com.example.course.domain.HintGate
import com.example.course.domain.Lesson
import com.example.course.domain.LessonPath
import com.example.course.domain.PathwayEntry
import com.example.course.domain.Planner
import com.example.course.domain.ScaffoldGrader
import com.example.course.domain.SessionKind
import com.example.course.domain.SkillState
import com.example.course.domain.StepTracer
import com.example.course.domain.StepType
import com.example.course.domain.TraceSource
import com.example.course.domain.UpNext
import com.example.course.domain.UpNextCard
import com.example.course.domain.WorkedComputation
import com.example.data.local.UserPreferencesRepository
import com.example.domain.math.engine.MathEngines
import com.example.domain.math.engine.SymjaEngine
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ScaffoldUi(val input: String = "", val tries: Int = 0, val correct: Boolean = false, val shown: Boolean = false)

/** One question on screen. Nothing derived from the answer is filled in until [submitted]. */
data class ItemUi(
    val item: CourseItem,
    val typed: String = "",
    val choice: String? = null,
    val multi: Set<String> = emptySet(),
    val openedHints: List<String> = emptyList(),
    val scaffolds: Map<String, ScaffoldUi> = emptyMap(),
    val submitted: Boolean = false,
    val result: GradeResult? = null,
    val worked: List<WorkedComputation>? = null
) {
    val hintsUsed: Int get() = openedHints.size
    val canSubmit: Boolean
        get() = !submitted && when (item.type) {
            StepType.TEXT_BOX -> typed.isNotBlank()
            StepType.MULTIPLE_CHOICE -> choice != null
            StepType.MULTIPLE_SELECT -> multi.isNotEmpty()
        }

    fun response(): CourseResponse = when (item.type) {
        StepType.TEXT_BOX -> CourseResponse.Typed(typed)
        StepType.MULTIPLE_CHOICE -> CourseResponse.Choice(choice ?: "")
        StepType.MULTIPLE_SELECT -> CourseResponse.Multi(multi)
    }

    fun responseText(): String = when (item.type) {
        StepType.TEXT_BOX -> typed
        StepType.MULTIPLE_CHOICE -> choice ?: ""
        StepType.MULTIPLE_SELECT -> multi.sorted().joinToString(" | ")
    }
}

data class SessionUi(
    val kind: SessionKind,
    val lessonId: String,
    val skillId: String?,
    val items: List<ItemUi>,
    val index: Int = 0,
    val finished: Boolean = false,
    val saving: Boolean = false,
    /** True for the moment between tapping Start and the questions being picked. */
    val loading: Boolean = false
) {
    val current: ItemUi? get() = items.getOrNull(index)
    val correctCount: Int get() = items.count { it.result?.correct == true }
}

data class LessonUi(
    val lessonId: String,
    /** Null while the Short/Full chooser is showing. */
    val path: LessonPath? = null,
    val preselected: LessonPath = LessonPath.SHORT,
    val sectionIndex: Int = 0,
    val picks: Map<String, String> = emptyMap(),
    val reflections: Map<String, String> = emptyMap(),
    val explore: Map<String, ItemUi> = emptyMap(),
    val check: SessionUi? = null,
    val completed: Boolean = false
)

data class CourseUi(
    val loading: Boolean = true,
    val error: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val upgradeNeeded: Boolean = false,
    val legacy: LegacySummary? = null,
    val lessonsDone: Set<String> = emptySet(),
    val lastPath: Map<String, LessonPath> = emptyMap(),
    val skills: Map<String, SkillState> = emptyMap(),
    val upNext: List<UpNextCard> = emptyList(),
    val totalAnswers: Int = 0,
    val recentMisconceptions: List<String> = emptyList(),
    val nowMillis: Long = 0L
)

enum class PhetStatus { NOT_DOWNLOADED, DOWNLOADING, READY, FAILED }

@HiltViewModel
class CourseViewModel @Inject constructor(
    private val repo: CourseRepository,
    private val preferences: UserPreferencesRepository,
    private val phetCache: PhetSimCache
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)
    private val handler = CoroutineExceptionHandler { _, t -> _error.value = t.message ?: t.toString() }

    private val _upgradeNeeded = MutableStateFlow<Boolean?>(null)
    private val _legacy = MutableStateFlow<LegacySummary?>(null)
    private val _tick = MutableStateFlow(repo.now())

    val pack: CoursePack get() = repo.pack
    val phet: PhetSimCache get() = phetCache

    val ui: StateFlow<CourseUi> = combine(
        combine(repo.observeSkillStates(), repo.observeLessons(), repo.observeRecentAttempts(200)) { a, b, c -> Triple(a, b, c) },
        preferences.preferencesFlow.map { it.themeMode },
        _upgradeNeeded, _legacy, combine(_tick, _error) { t, e -> t to e }
    ) { (skills, lessons, attempts), theme, upgrade, legacy, (now, error) ->
        // Nothing touches the pack until init has loaded it off the main thread.
        if (upgrade == null) return@combine CourseUi(loading = true, error = error, themeMode = theme)
        val done = lessons.filter { it.completedAtMillis != null }.map { it.lessonId }.toSet()
        val eedi = repo.pack.eedi.misconceptions
        CourseUi(
            loading = upgrade == null, error = error, themeMode = theme, upgradeNeeded = upgrade == true, legacy = legacy,
            lessonsDone = done,
            lastPath = lessons.mapNotNull { l -> LessonPath.of(l.lastPath)?.let { l.lessonId to it } }.toMap(),
            skills = skills,
            upNext = UpNext.compute(repo.pack, skills, done, upgrade == true, now),
            totalAnswers = attempts.size,
            recentMisconceptions = attempts.mapNotNull { it.eediMisconception }.distinct().take(5).mapNotNull { eedi[it]?.description },
            nowMillis = now
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CourseUi())

    private val _lesson = MutableStateFlow<LessonUi?>(null)
    val lesson: StateFlow<LessonUi?> = _lesson.asStateFlow()

    private val _session = MutableStateFlow<SessionUi?>(null)
    val session: StateFlow<SessionUi?> = _session.asStateFlow()

    private val _phetStatus = MutableStateFlow(PhetStatus.NOT_DOWNLOADED)
    val phetStatus: StateFlow<PhetStatus> = _phetStatus.asStateFlow()
    private val _phetProgress = MutableStateFlow(0f)
    val phetProgress: StateFlow<Float> = _phetProgress.asStateFlow()

    init {
        viewModelScope.launch(handler) {
            // Load the pack off the main thread; a content error is shown instead of crashing.
            withContext(Dispatchers.IO) { repo.pack }
            _legacy.value = repo.legacySummary()
            _upgradeNeeded.value = repo.upgradeNoticeNeeded()
            _phetStatus.value = withContext(Dispatchers.IO) {
                if (phetCache.cached(PhetSimCache.AREA_BUILDER) != null) PhetStatus.READY else PhetStatus.NOT_DOWNLOADED
            }
        }
    }

    fun refreshClock() { _tick.value = repo.now() }

    fun setTheme(mode: ThemeMode) { viewModelScope.launch(handler) { preferences.setThemeMode(mode) } }

    fun dismissError() { _error.value = null }

    // ---------------------------------------------------------------- upgrade / reset

    /** Called only from the final, enabled step of the safe reset flow. */
    fun confirmEraseAll(onDone: () -> Unit) {
        viewModelScope.launch(handler) {
            repo.eraseAllLearnerDataKeepTheme()
            _lesson.value = null
            _session.value = null
            _legacy.value = repo.legacySummary()
            _upgradeNeeded.value = false
            onDone()
        }
    }

    // ---------------------------------------------------------------- lesson player

    fun openLesson(lessonId: String) {
        val last = ui.value.lastPath[lessonId] ?: LessonPath.SHORT
        // The chooser is shown every time a lesson is opened, with the last choice preselected.
        _lesson.value = LessonUi(lessonId = lessonId, preselected = last)
    }

    fun choosePath(path: LessonPath) {
        val l = _lesson.value ?: return
        _lesson.value = l.copy(path = path, sectionIndex = 0)
        viewModelScope.launch(handler) { repo.startLesson(l.lessonId, path) }
    }

    fun backToChooser() { _lesson.update { it?.copy(path = null, preselected = it.path ?: it.preselected, sectionIndex = 0) } }

    fun closeLesson() { _lesson.value = null }

    fun lessonOf(id: String): Lesson = repo.pack.lessons.getValue(id)

    fun pick(blockId: String, choice: String) { _lesson.update { it?.copy(picks = it.picks + (blockId to choice)) } }

    fun reflect(blockId: String, text: String) { _lesson.update { it?.copy(reflections = it.reflections + (blockId to text.take(1000))) } }

    fun nextSection() {
        val l = _lesson.value ?: return
        val path = l.path ?: return
        val sections = lessonOf(l.lessonId).sectionsFor(path)
        if (l.sectionIndex + 1 < sections.size) {
            _lesson.value = l.copy(sectionIndex = l.sectionIndex + 1)
        } else {
            _lesson.value = l.copy(completed = true)
            viewModelScope.launch(handler) { repo.completeLesson(l.lessonId, path) }
        }
    }

    fun previousSection() { _lesson.update { if (it != null && it.sectionIndex > 0) it.copy(sectionIndex = it.sectionIndex - 1) else it } }

    /** Builds the lesson's check (same for both paths) the first time the check section is reached. */
    fun ensureLessonCheck() {
        val l = _lesson.value ?: return
        if (l.check != null) return
        viewModelScope.launch(handler) {
            val seen = repo.seen()
            val lesson = lessonOf(l.lessonId)
            val items = Planner.lessonCheck(repo.pack, lesson, seen).map { ItemUi(resolve(it)) }
            _lesson.update { it?.copy(check = SessionUi(SessionKind.LESSON_CHECK, l.lessonId, null, items)) }
        }
    }

    fun ensureExplore(problemId: String) {
        val l = _lesson.value ?: return
        if (problemId in l.explore) return
        viewModelScope.launch(handler) {
            val plan = Planner.explore(repo.pack, problemId, repo.seen())
            _lesson.update { it?.copy(explore = it.explore + (problemId to ItemUi(resolve(plan)))) }
        }
    }

    private fun resolve(p: Planner.Planned): CourseItem {
        val problem = repo.pack.problems.getValue(p.problemId)
        return CourseItem.resolve(problem, problem.steps.first { it.id == p.stepId }, p.variant, p.shuffleSeed)
    }

    // ---------------------------------------------------------------- sessions (Today / Practice)

    fun startSkillCheck(skillId: String) = startSession(SessionKind.SKILL_CHECK, skillId)
    fun startReview(skillId: String) = startSession(SessionKind.REVIEW, skillId)
    fun startPractice() = startSession(SessionKind.PRACTICE, null)

    private fun startSession(kind: SessionKind, skillId: String?) {
        // Set synchronously so the session screen never sees "no session" and closes itself.
        _session.value = SessionUi(kind, "", skillId, emptyList(), loading = true)
        viewModelScope.launch(handler) {
            val seen = repo.seen()
            val pack = repo.pack
            val lessonId = skillId?.let { pack.course.skill(it).lessonId } ?: pack.course.units.first().lessons.first().id
            val plan = when (kind) {
                SessionKind.SKILL_CHECK -> Planner.skillCheck(pack, repo.skillStates().getValue(skillId!!), seen)
                SessionKind.REVIEW -> Planner.review(pack, skillId!!, seen)
                else -> Planner.practice(pack, ui.value.lessonsDone.flatMap { id -> pack.lessons.getValue(id).skills }.ifEmpty { pack.course.skills.map { it.id } }, seen)
            }
            _session.value = SessionUi(kind, lessonId, skillId, plan.map { ItemUi(resolve(it)) })
        }
    }

    fun closeSession() { _session.value = null; refreshClock() }

    // ---------------------------------------------------------------- answering (shared by all question screens)

    enum class Target { SESSION, LESSON_CHECK, EXPLORE }

    private fun mutate(target: Target, key: String, f: (ItemUi) -> ItemUi) {
        when (target) {
            Target.SESSION -> _session.update { s -> s?.copy(items = s.items.map { if (it.item.key == key) f(it) else it }) }
            Target.LESSON_CHECK -> _lesson.update { l -> l?.copy(check = l.check?.let { s -> s.copy(items = s.items.map { if (it.item.key == key) f(it) else it }) }) }
            Target.EXPLORE -> _lesson.update { l -> l?.copy(explore = l.explore.mapValues { (_, v) -> if (v.item.key == key) f(v) else v }) }
        }
    }

    private fun find(target: Target, key: String): ItemUi? = when (target) {
        Target.SESSION -> _session.value?.items?.firstOrNull { it.item.key == key }
        Target.LESSON_CHECK -> _lesson.value?.check?.items?.firstOrNull { it.item.key == key }
        Target.EXPLORE -> _lesson.value?.explore?.values?.firstOrNull { it.item.key == key }
    }

    fun type(target: Target, key: String, text: String) = mutate(target, key) { if (it.submitted) it else it.copy(typed = text.take(40)) }
    fun choose(target: Target, key: String, choice: String) = mutate(target, key) { if (it.submitted) it else it.copy(choice = choice) }
    fun toggle(target: Target, key: String, choice: String) = mutate(target, key) {
        if (it.submitted) it else it.copy(multi = if (choice in it.multi) it.multi - choice else it.multi + choice)
    }

    /** Opens the next hint in the pathway. Bottom-out hints can never be opened here. */
    fun openNextHint(target: Target, key: String) = mutate(target, key) { ui ->
        val next = HintGate(ui.item.hints).next(ui.openedHints.toSet(), ui.submitted) ?: return@mutate ui
        ui.copy(openedHints = ui.openedHints + next.id)
    }

    fun scaffoldInput(target: Target, key: String, hintId: String, text: String) = mutate(target, key) { ui ->
        val s = ui.scaffolds[hintId] ?: ScaffoldUi()
        if (s.correct || s.shown) ui else ui.copy(scaffolds = ui.scaffolds + (hintId to s.copy(input = text.take(40))))
    }

    fun scaffoldCheck(target: Target, key: String, hintId: String) = mutate(target, key) { ui ->
        val h = ui.item.hints.firstOrNull { it.id == hintId && it.kind == PathwayEntry.Kind.SCAFFOLD } ?: return@mutate ui
        val s = ui.scaffolds[hintId] ?: ScaffoldUi()
        if (s.correct || s.shown || s.input.isBlank()) return@mutate ui
        ui.copy(scaffolds = ui.scaffolds + (hintId to s.copy(tries = s.tries + 1, correct = ScaffoldGrader.isCorrect(h, s.input.trim()))))
    }

    /** After two tries a scaffold's own answer may be shown (validated never to equal the question's answer). */
    fun scaffoldShow(target: Target, key: String, hintId: String) = mutate(target, key) { ui ->
        val s = ui.scaffolds[hintId] ?: return@mutate ui
        if (s.tries < 2) ui else ui.copy(scaffolds = ui.scaffolds + (hintId to s.copy(shown = true)))
    }

    fun submit(target: Target, key: String) {
        val before = find(target, key) ?: return
        if (!before.canSubmit) return
        val result = before.item.grade(before.response(), repo.pack.eedi)
        mutate(target, key) { it.copy(submitted = true, result = result) }
        val answered = AnsweredItem(before.item, before.responseText(), result.correct, before.hintsUsed,
            result.feedback.firstOrNull { it.eedi != null }?.eedi?.publisherId)
        viewModelScope.launch(handler) {
            // Worked steps (Symja Trace, or the exact fallback) are computed only now, after submitting.
            val symja = MathEngines.symbolic as? SymjaEngine
            val source = symja?.takeIf { it.isReady }?.let { e -> TraceSource { e.trace(it) } }
            val worked = withContext(Dispatchers.Default) { StepTracer.worked(before.item.workedSteps, source) }
            mutate(target, key) { it.copy(worked = worked) }
        }
        viewModelScope.launch(handler) {
            when (target) {
                Target.EXPLORE -> repo.record(SessionKind.EXPLORE, _lesson.value?.lessonId ?: "", listOf(answered))
                Target.LESSON_CHECK -> repo.record(SessionKind.LESSON_CHECK, _lesson.value?.lessonId ?: "", listOf(answered))
                Target.SESSION -> {
                    val s = _session.value ?: return@launch
                    // A review is rated on all its answers together, at the end.
                    if (s.kind != SessionKind.REVIEW) repo.record(s.kind, s.lessonId, listOf(answered))
                }
            }
        }
    }

    fun nextItem(target: Target) {
        when (target) {
            Target.SESSION -> {
                val s = _session.value ?: return
                if (s.current?.submitted != true) return
                if (s.index + 1 < s.items.size) _session.value = s.copy(index = s.index + 1)
                else finishSession()
            }
            Target.LESSON_CHECK -> _lesson.update { l ->
                val c = l?.check ?: return@update l
                if (c.current?.submitted != true) l
                else if (c.index + 1 < c.items.size) l.copy(check = c.copy(index = c.index + 1)) else l.copy(check = c.copy(finished = true))
            }
            Target.EXPLORE -> Unit
        }
    }

    private fun finishSession() {
        val s = _session.value ?: return
        _session.value = s.copy(finished = true, saving = s.kind == SessionKind.REVIEW)
        if (s.kind == SessionKind.REVIEW) {
            viewModelScope.launch(handler) {
                repo.record(SessionKind.REVIEW, s.lessonId, s.items.filter { it.submitted }.map {
                    AnsweredItem(it.item, it.responseText(), it.result?.correct == true, it.hintsUsed,
                        it.result?.feedback?.firstOrNull { f -> f.eedi != null }?.eedi?.publisherId)
                })
                _session.update { it?.copy(saving = false) }
            }
        }
    }

    // ---------------------------------------------------------------- PhET

    fun downloadPhet() {
        if (_phetStatus.value == PhetStatus.DOWNLOADING || _phetStatus.value == PhetStatus.READY) return
        _phetStatus.value = PhetStatus.DOWNLOADING
        viewModelScope.launch(handler) {
            val r = phetCache.download(PhetSimCache.AREA_BUILDER) { p -> _phetProgress.value = p }
            _phetStatus.value = if (r.isSuccess) PhetStatus.READY else PhetStatus.FAILED
        }
    }
}
