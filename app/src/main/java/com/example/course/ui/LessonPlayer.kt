package com.example.course.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.course.data.PhetSimCache
import com.example.course.domain.Block
import com.example.course.domain.Lesson
import com.example.course.domain.LessonPath
import com.example.course.domain.LessonSection
import com.example.course.domain.SessionKind
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalAxiomColors

/** The Short/Full chooser (shown every time a lesson is opened), then the lesson's sections in order. */
@Composable
fun LessonScreen(vm: CourseViewModel, onExit: () -> Unit) {
    val state by vm.lesson.collectAsStateWithLifecycle()
    val l = state ?: run { LaunchedEffect(Unit) { onExit() }; return }
    val lesson = vm.lessonOf(l.lessonId)
    when {
        l.path == null -> PathChooser(lesson, l.preselected, onStart = vm::choosePath, onClose = { vm.closeLesson(); onExit() })
        l.completed -> LessonDone(lesson, l, onDone = { vm.closeLesson(); onExit() })
        else -> SectionPlayer(vm, lesson, l, onExit)
    }
}

@Composable
private fun PathChooser(lesson: Lesson, preselected: LessonPath, onStart: (LessonPath) -> Unit, onClose: () -> Unit) {
    var choice by rememberSaveable(lesson.id) { mutableStateOf(preselected) }
    BackHandler { onClose() }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("path_chooser"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Unit ${lesson.unitId.substringAfter('.')} · Lesson ${lesson.number}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(lesson.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            Text(lesson.studentGoal, style = MaterialTheme.typography.bodyLarge)
            Text("How much time do you have?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            LessonPath.entries.forEach { p ->
                val names = lesson.sectionsFor(p).joinToString(" · ") { it.title.substringBefore(':') }
                PathOption(
                    title = "${p.label} · about ${lesson.minutesFor(p)} min",
                    detail = if (p == LessonPath.SHORT) "The key idea and the check. $names" else "Everything, with the hands-on activity. $names",
                    selected = choice == p, tag = "path_${p.key}"
                ) { choice = p }
            }
            Text(
                "Both paths end with the same 5-question check, and both count the same toward mastery.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = { onStart(choice) }, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("path_start")) {
                Text("Start ${choice.label.lowercase()} lesson")
            }
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End).testTag("path_cancel")) { Text("Not now") }
            Text(lesson.source.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Adapted from IM 6–8 Math, ${lesson.source.license}. ${lesson.source.url}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PathOption(title: String, detail: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val colors = LocalAxiomColors.current
    Row(
        Modifier.fillMaxWidth()
            .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else colors.hairline, RoundedCornerShape(12.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(12.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionPlayer(vm: CourseViewModel, lesson: Lesson, l: LessonUi, onExit: () -> Unit) {
    val path = l.path ?: return
    val sections = lesson.sectionsFor(path)
    val section = sections[l.sectionIndex.coerceIn(0, sections.lastIndex)]
    val isCheck = section.blocks.any { it is Block.Check }
    val checkDone = l.check?.finished == true
    val scroll = rememberScrollState()
    LaunchedEffect(l.sectionIndex) { scroll.scrollTo(0) }
    BackHandler { if (l.sectionIndex > 0) vm.previousSection() else vm.backToChooser() }
    Column(Modifier.fillMaxSize().testTag("lesson_player")) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${lesson.title} · ${path.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Part ${l.sectionIndex + 1} of ${sections.size}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.testTag("section_counter"))
            }
            TextButton(onClick = { vm.closeLesson(); onExit() }, modifier = Modifier.testTag("lesson_close")) { Text("Close") }
        }
        LinearProgressIndicator(progress = { (l.sectionIndex + 1f) / sections.size }, modifier = Modifier.fillMaxWidth())
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(section.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }.testTag("section_${section.id}"))
                section.blocks.forEach { b -> BlockView(vm, l, section, b) }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(onClick = { if (l.sectionIndex > 0) vm.previousSection() else vm.backToChooser() }, modifier = Modifier.testTag("section_back")) {
                        Text("Back")
                    }
                    Button(
                        onClick = vm::nextSection,
                        enabled = !isCheck || checkDone,
                        modifier = Modifier.testTag("section_next")
                    ) { Text(if (l.sectionIndex == sections.lastIndex) "Finish lesson" else "Next") }
                }
                if (isCheck && !checkDone) Text(
                    "Answer all 5 questions to go on.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.End)
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BlockView(vm: CourseViewModel, l: LessonUi, section: LessonSection, b: Block) {
    when (b) {
        is Block.Text -> if (b.revealAfter == null || b.revealAfter in l.picks) {
            Text(b.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.testTag("text_block"))
        }
        is Block.Figure -> CourseFigure(b.figure)
        is Block.Pick -> PickView(b, l.picks[b.id]) { vm.pick(b.id, it) }
        is Block.Jsx -> JsxBlockView(b.page, title = "Patterns A and B", intro = b.alt.removePrefix("Interactive: "), phet = vm.phet, buttonLabel = "Open the patterns")
        is Block.Item -> {
            LaunchedEffect(b.problemId) { vm.ensureExplore(b.problemId) }
            l.explore[b.problemId]?.let { ItemCard(it, CourseViewModel.Target.EXPLORE, vm, scored = false, header = "Explore (not scored)") }
        }
        is Block.Phet -> {
            val status by vm.phetStatus.collectAsStateWithLifecycle()
            val progress by vm.phetProgress.collectAsStateWithLifecycle()
            PhetCard(PhetSimCache.AREA_BUILDER, b.text, status, progress, vm.phet, vm::downloadPhet)
        }
        is Block.Challenge -> EditorialCard(modifier = Modifier.testTag("challenge")) {
            Text(b.title, style = MaterialTheme.typography.titleSmall)
            Text(b.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            Text("Optional. Not graded.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            b.jsx?.let { j ->
                Spacer(Modifier.height(8.dp))
                JsxBlockView(j.page, title = "Grid paper", intro = j.alt, phet = vm.phet, buttonLabel = "Open grid paper")
            }
        }
        is Block.KeyIdea -> Column(
            Modifier.fillMaxWidth().border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)).padding(14.dp).testTag("key_idea")
        ) {
            Text("Key idea", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(b.text, style = MaterialTheme.typography.bodyLarge)
        }
        is Block.Rules -> Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("rules")) {
            Text("Rules", style = MaterialTheme.typography.titleMedium)
            b.rules.forEachIndexed { i, r ->
                EditorialCard {
                    Text("${i + 1}. ${r.rule}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                    Text("Why: ${r.why}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        is Block.Glossary -> Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("glossary")) {
            Text("Glossary", style = MaterialTheme.typography.titleMedium)
            b.terms.forEach { t ->
                EditorialCard {
                    Text(t.term, style = MaterialTheme.typography.titleSmall)
                    Text(t.definition, style = MaterialTheme.typography.bodyMedium)
                    t.figure?.let { Spacer(Modifier.height(6.dp)); CourseFigure(it) }
                }
            }
        }
        is Block.Check -> CheckView(vm, l, b)
        is Block.Reflect -> ReflectView(b, l.reflections[b.id] ?: "") { vm.reflect(b.id, it) }
    }
}

@Composable
private fun PickView(b: Block.Pick, picked: String?, onPick: (String) -> Unit) {
    Column(Modifier.testTag("pick_${b.id}"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(b.prompt, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            b.choices.forEach { c ->
                val sel = picked == c
                if (sel) Button(onClick = { onPick(c) }, modifier = Modifier.testTag("pick_choice_$c")) { Text(c) }
                else OutlinedButton(onClick = { onPick(c) }, modifier = Modifier.testTag("pick_choice_$c")) { Text(c) }
            }
        }
        picked?.let {
            b.feedback[it]?.let { f -> Text(f, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("pick_feedback")) }
            Text(b.afterPick, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReflectView(b: Block.Reflect, value: String, onChange: (String) -> Unit) {
    EditorialCard(modifier = Modifier.testTag("reflect")) {
        Text(b.prompt, style = MaterialTheme.typography.titleSmall)
        Text(b.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        OutlinedTextField(value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth().testTag("reflect_field"),
            label = { Text("Your thinking (optional, not saved)") }, minLines = 2)
    }
}

@Composable
private fun CheckView(vm: CourseViewModel, l: LessonUi, b: Block.Check) {
    LaunchedEffect(l.lessonId) { vm.ensureLessonCheck() }
    Text(b.text, style = MaterialTheme.typography.bodyLarge)
    val check = l.check ?: return
    if (check.finished) {
        EditorialCard(modifier = Modifier.testTag("check_done")) {
            Text("Check complete: ${check.correctCount} of ${check.items.size} correct", style = MaterialTheme.typography.titleMedium)
            Text(
                "Mastery needs correct answers on both kinds of question, without hints. You'll get a short skill check or review on the Today tab.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }
    val cur = check.current ?: return
    ItemCard(cur, CourseViewModel.Target.LESSON_CHECK, vm, scored = true,
        header = "Question ${check.index + 1} of ${check.items.size} · ${cur.item.track.label}")
    if (cur.submitted) Button(onClick = { vm.nextItem(CourseViewModel.Target.LESSON_CHECK) }, modifier = Modifier.fillMaxWidth().testTag("check_next")) {
        Text(if (check.index == check.items.lastIndex) "Finish check" else "Next question")
    }
}

@Composable
private fun LessonDone(lesson: Lesson, l: LessonUi, onDone: () -> Unit) {
    BackHandler { onDone() }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("lesson_done"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Lesson complete", style = MaterialTheme.typography.headlineSmall)
            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
            l.check?.let { Text("Check: ${it.correctCount} of ${it.items.size} correct", style = MaterialTheme.typography.bodyLarge) }
            Text("Learning target: ${lesson.learningTargets.joinToString(" ")}", style = MaterialTheme.typography.bodyMedium)
            Text("What's next: the Today tab shows a skill check or a review when one is due. Practice is open any time.", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().testTag("lesson_done_button")) { Text("Done") }
        }
    }
}

/** Today's skill check, a review, or practice: one question at a time, then a summary. */
@Composable
fun SessionScreen(vm: CourseViewModel, onExit: () -> Unit) {
    val state by vm.session.collectAsStateWithLifecycle()
    val s = state ?: run { LaunchedEffect(Unit) { onExit() }; return }
    BackHandler { vm.closeSession(); onExit() }
    val title = when (s.kind) {
        SessionKind.SKILL_CHECK -> "Skill check"
        SessionKind.REVIEW -> "Review"
        SessionKind.PRACTICE -> "Practice"
        else -> "Questions"
    }
    Column(Modifier.fillMaxSize().testTag("session_${s.kind.name.lowercase()}")) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = { vm.closeSession(); onExit() }, modifier = Modifier.testTag("session_close")) { Text("Close") }
        }
        LinearProgressIndicator(progress = { (s.index + if (s.finished) 1f else 0f) / s.items.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (s.kind == SessionKind.PRACTICE) Text(
                    "Practice keeps skills fresh. It never raises mastery; a miss on a mastered skill brings back a skill check.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("practice_note")
                )
                if (s.loading) {
                    androidx.compose.material3.CircularProgressIndicator(Modifier.testTag("session_loading"))
                } else if (s.finished) {
                    EditorialCard(modifier = Modifier.testTag("session_done")) {
                        Text("$title complete: ${s.correctCount} of ${s.items.size} correct", style = MaterialTheme.typography.titleMedium)
                        if (s.saving) Text("Saving…", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = { vm.closeSession(); onExit() }, enabled = !s.saving, modifier = Modifier.fillMaxWidth().testTag("session_done_button")) { Text("Done") }
                } else s.current?.let { cur ->
                    ItemCard(cur, CourseViewModel.Target.SESSION, vm, scored = s.kind != SessionKind.PRACTICE,
                        header = "Question ${s.index + 1} of ${s.items.size} · ${cur.item.track.label}")
                    if (cur.submitted) Button(onClick = { vm.nextItem(CourseViewModel.Target.SESSION) }, modifier = Modifier.fillMaxWidth().testTag("session_next")) {
                        Text(if (s.index == s.items.lastIndex) "Finish" else "Next question")
                    }
                }
            }
        }
    }
}
