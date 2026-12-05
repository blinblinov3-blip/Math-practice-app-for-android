package com.example.course.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.course.data.LegacySummary
import com.example.course.data.PhetSimCache
import com.example.course.domain.Bkt
import com.example.course.domain.CoursePack
import com.example.course.domain.EndlessConfig
import com.example.course.domain.EndlessLevel
import com.example.course.domain.MasteryDisplay
import com.example.course.domain.MasteryLabel
import com.example.course.domain.MasteryRule
import com.example.course.domain.TestConfig
import com.example.course.domain.UpNext
import com.example.course.domain.UpNextCard
import com.example.ui.components.AnswerPadController
import com.example.ui.components.AnswerPadDock
import com.example.ui.components.EditorialCard
import com.example.ui.components.LocalAnswerPad
import com.example.ui.screens.ResetFlowScreen
import com.example.ui.screens.ResetSummary
import com.example.ui.theme.ThemeMode
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

object CourseRoutes {
    const val TODAY = "today"
    const val LESSONS = "lessons"
    const val PROGRESS = "progress"
    const val TEST = "test"
    const val ENDLESS = "endless"
    const val LESSON = "lesson"
    const val SESSION = "session"
    const val SETTINGS = "settings"
    const val CREDITS = "credits"
    const val UPGRADE = "upgrade"
    const val UPGRADE_RESET = "upgrade_reset"
    const val RESET = "reset"
    val fullScreen = setOf(LESSON, SESSION, UPGRADE, UPGRADE_RESET, RESET)
}

private data class Tab(val route: String, val label: String, val on: ImageVector, val off: ImageVector)

private val tabs = listOf(
    Tab(CourseRoutes.TODAY, "Today", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    Tab(CourseRoutes.LESSONS, "Lessons", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    Tab(CourseRoutes.TEST, "Test", Icons.AutoMirrored.Rounded.FactCheck, Icons.AutoMirrored.Outlined.FactCheck),
    Tab(CourseRoutes.ENDLESS, "Endless", Icons.Rounded.AllInclusive, Icons.Outlined.AllInclusive),
    Tab(CourseRoutes.PROGRESS, "Progress", Icons.Rounded.BarChart, Icons.Outlined.BarChart)
)

/** The pilot app: Today / Lessons / Test / Endless / Progress around one IM lesson. */
@Composable
fun CourseApp(vm: CourseViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    if (ui.loading) {
        Box(Modifier.fillMaxSize().testTag("course_loading"), contentAlignment = Alignment.Center) {
            if (ui.error != null) Text("The lesson content could not be loaded: ${ui.error}", modifier = Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
            else CircularProgressIndicator()
        }
        return
    }
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val pad = remember { AnswerPadController() }
    BackHandler(enabled = pad.active != null) { pad.closeAny() }

    // The upgrade notice comes back on each launch until the learner resolves it.
    var noticeShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ui.upgradeNeeded) {
        if (ui.upgradeNeeded && !noticeShown) {
            noticeShown = true
            nav.navigate(CourseRoutes.UPGRADE)
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAnswerPad provides pad) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (pad.active != null) AnswerPadDock(pad)
                else if (route !in CourseRoutes.fullScreen) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { t ->
                        val selected = route == t.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { nav.goTab(t.route) },
                            icon = { Icon(if (selected) t.on else t.off, contentDescription = null) },
                            // Five tabs on a 360 dp phone: one line, small type, never wrapped.
                            label = { Text(t.label, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("tab_${t.route}")
                        )
                    }
                }
            }
        ) { inner ->
            NavHost(nav, startDestination = CourseRoutes.TODAY, modifier = Modifier.padding(inner).testTag("course_nav")) {
                composable(CourseRoutes.TODAY) { TodayScreen(vm, ui, nav) }
                composable(CourseRoutes.LESSONS) { LessonsScreen(vm, ui, nav) }
                composable(CourseRoutes.PROGRESS) { ProgressScreen(vm.pack, ui, nav) }
                composable(CourseRoutes.TEST) { TestScreen(vm, ui, nav) }
                composable(CourseRoutes.ENDLESS) { EndlessScreen(vm, ui, nav) }
                composable(CourseRoutes.LESSON) { LessonScreen(vm) { nav.leave(CourseRoutes.LESSON) } }
                composable(CourseRoutes.SESSION) { SessionScreen(vm) { nav.leave(CourseRoutes.SESSION) } }
                composable(CourseRoutes.SETTINGS) { SettingsScreen(ui.themeMode, vm::setTheme, nav) }
                composable(CourseRoutes.CREDITS) { CreditsScreen(vm.pack, nav) }
                composable(CourseRoutes.UPGRADE) {
                    UpgradeNoticeScreen(ui.legacy, onNotNow = { nav.popBackStack() }, onContinue = { nav.navigate(CourseRoutes.UPGRADE_RESET) { popUpTo(CourseRoutes.UPGRADE) { inclusive = true } } })
                }
                composable(CourseRoutes.UPGRADE_RESET) {
                    val l = ui.legacy
                    ResetFlowScreen(
                        summary = ResetSummary(answers = l?.answers ?: 0, currentStreak = l?.streak ?: 0, standardsStarted = l?.standardsStarted ?: 0),
                        onCancel = { nav.popBackStack() },
                        onConfirmReset = { vm.confirmEraseAll { nav.popBackStack(CourseRoutes.TODAY, inclusive = false) } },
                        stepOne = { UpgradeStepOne() },
                        stepTwo = { UpgradeStepTwo(l) },
                        cancelLabel = "Not now, keep my old progress",
                        confirmLabel = "Erase old progress"
                    )
                }
                composable(CourseRoutes.RESET) {
                    ResetFlowScreen(
                        summary = ResetSummary(),
                        onCancel = { nav.popBackStack() },
                        onConfirmReset = { vm.confirmEraseAll { nav.popBackStack(CourseRoutes.TODAY, inclusive = false) } },
                        stepOne = { CourseResetStepOne() },
                        stepTwo = { CourseResetStepTwo(ui) }
                    )
                }
            }
        }
    }
}

/** Leaves a full-screen route once; a second call (e.g. from a state change while leaving) does nothing. */
private fun NavHostController.leave(route: String) {
    if (currentDestination?.route == route) popBackStack()
}

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun TabPage(title: String, nav: NavHostController, tag: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f).semantics { heading() })
                IconButton(onClick = { nav.navigate(CourseRoutes.SETTINGS) }, modifier = Modifier.testTag("open_settings")) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                }
            }
            content()
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun formatDate(millis: Long): String =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(millis))

@Composable
private fun LockedByUpgrade(nav: NavHostController) {
    EditorialCard(modifier = Modifier.testTag("upgrade_locked")) {
        Text("Finish the 8.0 update first", style = MaterialTheme.typography.titleMedium)
        Text("Math Mastery 8.0 replaces the old Grade 6 lessons with a new course. Your old progress is still on this phone until you choose to clear it.", style = MaterialTheme.typography.bodyMedium)
        Button(onClick = { nav.navigate(CourseRoutes.UPGRADE) }, modifier = Modifier.padding(top = 8.dp).testTag("open_upgrade")) { Text("See what changes") }
    }
}

@Composable
private fun TodayScreen(vm: CourseViewModel, ui: CourseUi, nav: NavHostController) {
    LaunchedEffect(Unit) { vm.refreshClock() }
    TabPage("Today", nav, "course_today") {
        Text("Up next", style = MaterialTheme.typography.titleMedium)
        ui.upNext.forEach { c ->
            when (c) {
                UpNextCard.FinishUpgrade -> LockedByUpgrade(nav)
                is UpNextCard.StartLesson -> EditorialCard(modifier = Modifier.testTag("upnext_lesson")) {
                    Text("Lesson", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text("Short (about ${vm.lessonOf(c.lessonId).minutesFor(com.example.course.domain.LessonPath.SHORT)} min) or Full (about ${vm.lessonOf(c.lessonId).minutesFor(com.example.course.domain.LessonPath.FULL)} min).", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { vm.openLesson(c.lessonId); nav.navigate(CourseRoutes.LESSON) }, modifier = Modifier.padding(top = 8.dp).testTag("upnext_start_lesson")) { Text("Start") }
                }
                is UpNextCard.ReviewTest -> EditorialCard(modifier = Modifier.testTag("upnext_review_test_${c.lessonId}")) {
                    Text("Mastery check due", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text("A short review Test (at least ${TestConfig.REVIEW_MIN_HOW} How and ${TestConfig.REVIEW_MIN_WHY} Why questions) to confirm you still know it. Your mastery stays until you take it.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { vm.startReviewTest(c.lessonId); nav.navigate(CourseRoutes.SESSION) }, modifier = Modifier.padding(top = 8.dp).testTag("upnext_start_review_test_${c.lessonId}")) { Text("Start review Test") }
                }
                is UpNextCard.TakeTest -> EditorialCard(modifier = Modifier.testTag("upnext_test_${c.lessonId}")) {
                    Text("Test", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text("The Test decides mastery: ${TestConfig.MIN_HOW}–${TestConfig.MAX_QUESTIONS} questions, no hints, feedback at the end.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { vm.startTest(c.lessonId); nav.navigate(CourseRoutes.SESSION) }, modifier = Modifier.padding(top = 8.dp).testTag("upnext_start_test_${c.lessonId}")) { Text("Take the Test") }
                }
                is UpNextCard.AllCaughtUp -> EditorialCard(modifier = Modifier.testTag("upnext_caught_up")) {
                    Text("All caught up", style = MaterialTheme.typography.titleMedium)
                    Text(c.nextReviewMillis?.let { "Next mastery check: ${formatDate(it)}. Endless is open any time." } ?: "Endless is open any time.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Text(
            "Pilot: one lesson from IM 6–8 Math (Grade 6, Unit 1, Lesson 1). More lessons will come in later versions.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LessonsScreen(vm: CourseViewModel, ui: CourseUi, nav: NavHostController) {
    TabPage("Lessons", nav, "course_lessons") {
        if (ui.upgradeNeeded) { LockedByUpgrade(nav); return@TabPage }
        vm.pack.course.units.forEach { unit ->
            Text("Unit ${unit.id.substringAfter('.')}: ${unit.title}", style = MaterialTheme.typography.titleMedium)
            unit.lessons.forEach { ref ->
                val lesson = vm.lessonOf(ref.id)
                val done = ref.id in ui.lessonsDone
                EditorialCard(modifier = Modifier.testTag("lesson_card_${ref.id}")) {
                    Text("Lesson ${lesson.number}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    Text(lesson.studentGoal, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        (if (done) "Done" else "Not started") + (ui.lastPath[ref.id]?.let { " · last time: ${it.label}" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("lesson_status_${ref.id}")
                    )
                    Button(onClick = { vm.openLesson(ref.id); nav.navigate(CourseRoutes.LESSON) }, modifier = Modifier.padding(top = 8.dp).testTag("open_lesson_${ref.id}")) {
                        Text(if (done) "Do it again" else "Start")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(pack: CoursePack, ui: CourseUi, nav: NavHostController) {
    TabPage("Progress", nav, "course_progress") {
        if (ui.upgradeNeeded) { LockedByUpgrade(nav); return@TabPage }
        pack.course.skills.forEach { sk ->
            val s = ui.skills[sk.id] ?: return@forEach
            val label = MasteryDisplay.label(s, sk.lessonId in ui.lessonsDone)
            EditorialCard(modifier = Modifier.testTag("skill_${sk.id}")) {
                Text(sk.title, style = MaterialTheme.typography.titleMedium)
                Text(label.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("stage_${sk.id}"))
                Text(sk.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                MasteryBar(if (label == MasteryLabel.NOT_STARTED) 0f else MasteryDisplay.progress(s), "mastery_bar_${sk.id}")
                s.card?.let { c -> if (s.mastered) Text("Next mastery check: ${formatDate(c.dueMillis)}", style = MaterialTheme.typography.bodySmall) }
            }
        }
        EditorialCard(modifier = Modifier.testTag("progress_endless")) {
            Text("Endless tier", style = MaterialTheme.typography.titleSmall)
            Text(ui.endless.level.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            MasteryBar(ui.endless.progress, "progress_endless_bar")
            Text("Endless never changes mastery.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (ui.recentMisconceptions.isNotEmpty()) EditorialCard(modifier = Modifier.testTag("recent_misconceptions")) {
            Text("Mistakes to watch for", style = MaterialTheme.typography.titleSmall)
            ui.recentMisconceptions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            Text("From the Eedi Misconceptions Graph (CC BY 4.0).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "Only a lesson's Test decides mastery. Mastered means the Test is confident " +
                "that you know both How to solve and Why the rules work, with at least ${MasteryRule.MIN_CORRECT_WHY} correct why answers. " +
                "Mastered lessons come back as a short review Test on Today when they're due.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** A progress bar with no number on it. */
@Composable
private fun MasteryBar(progress: Float, tag: String) {
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag(tag))
}

@Composable
private fun TestScreen(vm: CourseViewModel, ui: CourseUi, nav: NavHostController) {
    TabPage("Test", nav, "course_test") {
        if (ui.upgradeNeeded) { LockedByUpgrade(nav); return@TabPage }
        Text(
            "Each lesson has one Test, and only the Test decides mastery. It adapts: at least ${TestConfig.MIN_HOW} solving (How) and ${TestConfig.MIN_WHY} Why questions, " +
                "up to ${TestConfig.MAX_QUESTIONS}, and it stops as soon as the result is clear. No hints. You see every answer at the end.",
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("test_intro")
        )
        vm.pack.course.units.forEach { unit ->
            unit.lessons.forEach { ref ->
                val lesson = vm.lessonOf(ref.id)
                val done = ref.id in ui.lessonsDone
                val states = lesson.skills.mapNotNull { ui.skills[it] }
                val label = MasteryDisplay.lessonLabel(states, done)
                val due = UpNext.dueSkills(vm.pack, ref.id, ui.skills, ui.nowMillis)
                EditorialCard(modifier = Modifier.testTag("test_card_${ref.id}")) {
                    Text("Lesson ${lesson.number}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    Text(label.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("test_mastery_${ref.id}"))
                    MasteryBar(if (label == MasteryLabel.NOT_STARTED) 0f else MasteryDisplay.lessonProgress(states), "test_bar_${ref.id}")
                    when {
                        !done -> {
                            Text("Finish the lesson to unlock its Test.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("test_locked_${ref.id}"))
                            OutlinedButton(onClick = { nav.goTab(CourseRoutes.LESSONS) }, modifier = Modifier.padding(top = 8.dp)) { Text("Go to Lessons") }
                        }
                        due.isNotEmpty() -> Button(onClick = { vm.startReviewTest(ref.id); nav.navigate(CourseRoutes.SESSION) }, modifier = Modifier.padding(top = 8.dp).testTag("start_review_test_${ref.id}")) { Text("Start review Test (due)") }
                        else -> Button(onClick = { vm.startTest(ref.id); nav.navigate(CourseRoutes.SESSION) }, modifier = Modifier.padding(top = 8.dp).testTag("start_test_${ref.id}")) {
                            Text(if (label == MasteryLabel.MASTERED) "Take the Test again" else "Take the Test")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EndlessScreen(vm: CourseViewModel, ui: CourseUi, nav: NavHostController) {
    TabPage("Endless", nav, "course_endless") {
        if (ui.upgradeNeeded) { LockedByUpgrade(nav); return@TabPage }
        val e = ui.endless
        EditorialCard(modifier = Modifier.testTag("endless_tier")) {
            Text("Your tier", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(e.level.label, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("endless_level"))
            MasteryBar(e.progress, "endless_progress")
            Text(
                if (e.atTop) "Top tier open in this version." else "Next: ${EndlessLevel.entries[e.level.ordinal + 1].label}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                EndlessLevel.entries.joinToString(" → ") { it.label } + (if (!EndlessConfig.ELITE_UNLOCKED) " (Elite opens with Grades 7–8)" else ""),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (ui.lessonsDone.isEmpty()) {
            EditorialCard(modifier = Modifier.testTag("endless_locked")) {
                Text("Endless opens after your first lesson.", style = MaterialTheme.typography.titleSmall)
                Button(onClick = { nav.goTab(CourseRoutes.LESSONS) }, modifier = Modifier.padding(top = 8.dp)) { Text("Go to Lessons") }
            }
            return@TabPage
        }
        EditorialCard {
            Text("Questions from the lessons you've finished, as many as you like", style = MaterialTheme.typography.titleSmall)
            Text(
                "Questions get harder as your tier goes up. Right answers fill the bar; a slip costs a little. " +
                    "You only drop a tier after ${EndlessConfig.DEMOTE_AFTER_MISSES} misses in a row. Hints are allowed. Endless never changes mastery.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { vm.startEndless(); nav.navigate(CourseRoutes.SESSION) }, modifier = Modifier.padding(top = 8.dp).testTag("start_endless")) { Text("Start Endless") }
        }
    }
}

@Composable
private fun SettingsScreen(theme: ThemeMode, onTheme: (ThemeMode) -> Unit, nav: NavHostController) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("course_settings"), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Settings", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = { nav.popBackStack() }) { Text("Close") }
            }
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            ThemeMode.entries.forEach { m ->
                Row(
                    Modifier.fillMaxWidth().selectable(selected = theme == m, role = Role.RadioButton) { onTheme(m) }.padding(vertical = 6.dp).testTag("theme_${m.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) { RadioButton(selected = theme == m, onClick = null); Text(m.label, modifier = Modifier.padding(start = 8.dp)) }
            }
            OutlinedButton(onClick = { nav.navigate(CourseRoutes.CREDITS) }, modifier = Modifier.fillMaxWidth().testTag("open_credits")) { Text("Credits and licenses") }
            Spacer(Modifier.height(24.dp))
            Text("Start over", style = MaterialTheme.typography.titleMedium)
            Text("Erase all lesson progress on this phone. You'll be asked three times first.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { nav.navigate(CourseRoutes.RESET) }, modifier = Modifier.testTag("open_reset")) { Text("Start over…", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun CreditsScreen(pack: CoursePack, nav: NavHostController) {
    val lesson = pack.lessons.values.first()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("course_credits"), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Credits and licenses", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = { nav.popBackStack() }) { Text("Close") }
            }
            CreditCard("Lesson content", "${lesson.source.title}. ${lesson.source.url}\n${lesson.source.notice}\nChanges: ${lesson.source.changes}\nLicense: ${lesson.source.license} ${lesson.source.licenseUrl}")
            CreditCard("Course credit", pack.course.credit)
            CreditCard("Misconceptions", pack.eedi.attribution + "\nLicense: " + pack.eedi.license)
            CreditCard("Hint and step format", "Questions, hints and scaffolds use the OATutor content format (Open Adaptive Tutor, UC Berkeley CAHL; MIT license). The BKT mastery model follows OATutor's conventions.")
            CreditCard("Spaced review", "FSRS-6 scheduling ported from java-fsrs (Open Spaced Repetition, MIT license).")
            CreditCard("Simulation", PhetSimCache.AREA_BUILDER.attribution + "\nDownloaded only when you ask; PhET's analytics and update checks are blocked.")
            CreditCard("Interactive diagrams", "JSXGraph 1.14.3 (MIT license), bundled in the app.")
            CreditCard("Worked steps", "Symja / matheclipse-core (LGPL-3.0).")
        }
    }
}

@Composable
private fun CreditCard(title: String, body: String) = EditorialCard {
    Text(title, style = MaterialTheme.typography.titleSmall)
    Text(body, style = MaterialTheme.typography.bodySmall)
}

// ------------------------------------------------------------------------------------------------ upgrade notice

/**
 * Shown once per launch until resolved. "Not now" keeps every bit of old data (the new course stays locked);
 * "Continue" leads to the same three-step reset used everywhere else (typed RESET plus a countdown).
 */
@Composable
fun UpgradeNoticeScreen(legacy: LegacySummary?, onNotNow: () -> Unit, onContinue: () -> Unit) {
    BackHandler { onNotNow() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("upgrade_notice"), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Math Mastery 8.0: a new course", style = MaterialTheme.typography.headlineSmall)
            EditorialCard {
                Text("This version is a pilot of a rebuilt course. It has one complete lesson from IM 6–8 Math (Grade 6, Unit 1, Lesson 1: Tiling the Plane), with Short and Full paths, How and Why questions, hints, and spaced reviews.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text("The old Grade 6 lessons are retired. Their progress doesn't carry over to the new course, so to start the new course your old progress has to be cleared.", style = MaterialTheme.typography.bodyMedium)
            }
            legacy?.let { l ->
                EditorialCard(modifier = Modifier.testTag("upgrade_summary")) {
                    Text("Old progress on this phone", style = MaterialTheme.typography.titleSmall)
                    Text("• ${l.answers} answers", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${l.standardsStarted} standards started", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${l.lessonsOpened} lessons opened", style = MaterialTheme.typography.bodyMedium)
                    Text("• a ${l.streak}-day streak", style = MaterialTheme.typography.bodyMedium)
                    if (l.placementTaken) Text("• your placement test result", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text("Nothing is erased unless you finish the next three steps. Your theme setting is kept.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = onNotNow, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("upgrade_not_now")) { Text("Not now, keep everything") }
            OutlinedButton(onClick = onContinue, modifier = Modifier.align(Alignment.End).testTag("upgrade_continue")) { Text("Continue to clear old progress") }
            Text("If you choose Not now, the new course stays locked and this notice comes back next time you open the app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UpgradeStepOne() {
    Text("Clear old progress?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_1"))
    Spacer(Modifier.height(10.dp))
    EditorialCard {
        Text("To start the new course, the app erases everything from the old Grade 6 lessons:", style = MaterialTheme.typography.bodyMedium)
        listOf(
            "Mastery stages and spaced reviews from the old lessons",
            "All old answers, attempts and the mistake log",
            "Your placement test result",
            "Your streak and best streak",
            "Reminder and track settings"
        ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
        Text("Your light/dark theme is kept.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun UpgradeStepTwo(l: LegacySummary?) {
    Text("This cannot be undone", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_2"))
    Spacer(Modifier.height(10.dp))
    EditorialCard(modifier = Modifier.testTag("reset_summary")) {
        Text("There is no backup. You will lose:", style = MaterialTheme.typography.bodyMedium)
        Text("• ${l?.answers ?: 0} answers", style = MaterialTheme.typography.bodyMedium)
        Text("• ${l?.standardsStarted ?: 0} standards started", style = MaterialTheme.typography.bodyMedium)
        Text("• a ${l?.streak ?: 0}-day streak", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CourseResetStepOne() {
    Text("Start over from the very beginning?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_1"))
    Spacer(Modifier.height(10.dp))
    EditorialCard {
        Text("A reset erases all lesson progress, mastery, mastery checks, your Endless tier and answers on this phone. Your theme is kept.", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CourseResetStepTwo(ui: CourseUi) {
    Text("This cannot be undone", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_2"))
    Spacer(Modifier.height(10.dp))
    EditorialCard(modifier = Modifier.testTag("reset_summary")) {
        Text("• ${ui.lessonsDone.size} lessons done", style = MaterialTheme.typography.bodyMedium)
        Text("• ${ui.skills.values.count { it.mastered }} skills mastered", style = MaterialTheme.typography.bodyMedium)
        Text("• ${ui.totalAnswers} recent answers", style = MaterialTheme.typography.bodyMedium)
    }
}
