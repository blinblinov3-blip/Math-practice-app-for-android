package com.example.course.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.course.domain.HintGate
import com.example.course.domain.PathwayEntry
import com.example.course.domain.StepType
import com.example.ui.components.AnswerField
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalAxiomColors

/** How a question card behaves. */
enum class CardMode {
    /** Lessons and Endless: hints available, verdict and feedback right after Check. */
    LEARN,
    /** A Test question: no hints and no verdict (feedback comes in the review at the end). */
    TEST,
    /** The end-of-Test review of one answered question. */
    REVIEW
}

/**
 * One question. Before Check it shows only the prompt, figure, choices and the hints the learner opened
 * (never a bottom-out hint). After Check it shows the verdict, the answer, specific misconception
 * feedback, the worked steps and the explanation. The hints are then folded away behind "Show hints":
 * after a correct answer (and in the Test review) they start folded; after a wrong answer they start open,
 * so the learner can see where the reasoning went off.
 */
@Composable
fun ItemCard(
    ui: ItemUi,
    target: CourseViewModel.Target,
    vm: CourseViewModel,
    scored: Boolean,
    header: String? = null,
    mode: CardMode = CardMode.LEARN
) {
    val item = ui.item
    val key = item.key
    val enabled = !ui.submitted
    EditorialCard(modifier = Modifier.testTag("item_card")) {
        header?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("item_header"))
            Spacer(Modifier.height(4.dp))
        }
        Text(item.problem.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(item.prompt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.testTag("item_prompt"))
        item.figure?.let {
            Spacer(Modifier.height(8.dp))
            CourseFigure(it)
        }
        Spacer(Modifier.height(10.dp))
        when (item.type) {
            StepType.TEXT_BOX -> {
                AnswerField(
                    questionKey = key,
                    question = item.prompt,
                    value = ui.typed,
                    onValueChange = { vm.type(target, key, it) },
                    enabled = enabled,
                    canSubmit = ui.canSubmit,
                    onSubmit = { vm.submit(target, key) },
                    label = item.step.unit?.let { "Your answer ($it)" } ?: "Your answer",
                    submitLabel = if (mode == CardMode.TEST) "Submit" else "Check"
                )
            }
            StepType.MULTIPLE_CHOICE -> Column(Modifier.testTag("item_choices")) {
                item.choices.forEachIndexed { i, c ->
                    ChoiceRow(c, selected = ui.choice == c, enabled = enabled, multi = false, tag = "choice_$i",
                        mark = markFor(ui, c)) { vm.choose(target, key, c) }
                }
            }
            StepType.MULTIPLE_SELECT -> Column(Modifier.testTag("item_choices")) {
                Text("Select all that apply.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                item.choices.forEachIndexed { i, c ->
                    ChoiceRow(c, selected = c in ui.multi, enabled = enabled, multi = true, tag = "choice_$i",
                        mark = markFor(ui, c)) { vm.toggle(target, key, c) }
                }
            }
        }
        if (!ui.submitted) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { vm.submit(target, key) }, enabled = ui.canSubmit, modifier = Modifier.testTag("item_check")) {
                    Text(if (mode == CardMode.TEST) "Submit" else "Check")
                }
                Spacer(Modifier.width(8.dp))
                val next = if (mode == CardMode.TEST) null else HintGate(item.hints).next(ui.openedHints.toSet(), submitted = false)
                if (next != null) {
                    TextButton(onClick = { vm.openNextHint(target, key) }, modifier = Modifier.testTag("item_hint")) {
                        Text(if (ui.openedHints.isEmpty()) "Hint" else "Another hint")
                    }
                }
            }
            if (scored && ui.openedHints.isNotEmpty()) {
                Text(
                    "Hints are there to help. An answer given after a hint doesn't count as evidence that you've learned it.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp).testTag("hint_note")
                )
            }
        }
        if (mode == CardMode.TEST && ui.submitted) return@EditorialCard
        if (ui.submitted) PostSubmit(ui)
        // Hints opened so far (before submit), or all hints including the bottom-out one (after submit).
        val shown = HintGate(item.hints).visible(ui.openedHints.toSet(), ui.submitted)
            .let { all -> if (ui.submitted) all else ui.openedHints.mapNotNull { id -> all.firstOrNull { it.id == id } } }
        if (shown.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            if (ui.submitted) {
                val startOpen = mode == CardMode.LEARN && ui.result?.correct == false
                var open by rememberSaveable(key, ui.submitted) { mutableStateOf(startOpen) }
                TextButton(onClick = { open = !open }, modifier = Modifier.testTag("hints_toggle")) {
                    Text(if (open) "Hide hints" else "Show hints (${shown.size})")
                }
                if (open) Column(Modifier.testTag("hints_after_check")) {
                    shown.forEach { h ->
                        HintView(h.id, h.title, h.text, h.kind, h.bottomOut, h.scaffoldType, h.scaffoldChoices, ui.scaffolds[h.id], true,
                            answerAfterSubmit = h.scaffoldAnswers.firstOrNull(), target = target, itemKey = key, vm = vm)
                    }
                }
            } else shown.forEach { h ->
                HintView(h.id, h.title, h.text, h.kind, h.bottomOut, h.scaffoldType, h.scaffoldChoices, ui.scaffolds[h.id], false,
                    answerAfterSubmit = h.scaffoldAnswers.firstOrNull(), target = target, itemKey = key, vm = vm)
            }
        }
    }
}

private enum class Mark { NONE, RIGHT, WRONG_PICK, MISSED }

private fun markFor(ui: ItemUi, choice: String): Mark {
    if (!ui.submitted) return Mark.NONE
    val right = choice in ui.item.answers
    val picked = when (ui.item.type) {
        StepType.MULTIPLE_CHOICE -> ui.choice == choice
        StepType.MULTIPLE_SELECT -> choice in ui.multi
        else -> false
    }
    return when {
        right && picked -> Mark.RIGHT
        right -> Mark.MISSED
        picked -> Mark.WRONG_PICK
        else -> Mark.NONE
    }
}

@Composable
private fun ChoiceRow(text: String, selected: Boolean, enabled: Boolean, multi: Boolean, tag: String, mark: Mark, onClick: () -> Unit) {
    val colors = LocalAxiomColors.current
    val shape = RoundedCornerShape(10.dp)
    val border = when (mark) {
        Mark.RIGHT, Mark.MISSED -> MaterialTheme.colorScheme.primary
        Mark.WRONG_PICK -> MaterialTheme.colorScheme.error
        Mark.NONE -> if (selected) MaterialTheme.colorScheme.primary else colors.hairline
    }
    val mod = Modifier.fillMaxWidth().padding(vertical = 3.dp).border(if (selected || mark != Mark.NONE) 2.dp else 1.dp, border, shape)
    val interact = if (multi) Modifier.toggleable(value = selected, enabled = enabled, role = Role.Checkbox) { onClick() }
    else Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
    Row(mod.then(interact).padding(horizontal = 8.dp, vertical = 6.dp).testTag(tag), verticalAlignment = Alignment.CenterVertically) {
        if (multi) Checkbox(checked = selected, onCheckedChange = null, enabled = enabled) else RadioButton(selected = selected, onClick = null, enabled = enabled)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        when (mark) {
            Mark.RIGHT -> Text("✓ correct", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Mark.MISSED -> Text("correct, not picked", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Mark.WRONG_PICK -> Text("✗", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            Mark.NONE -> Unit
        }
    }
}

@Composable
private fun HintView(
    id: String, title: String, text: String, kind: PathwayEntry.Kind, bottomOut: Boolean,
    scaffoldType: StepType?, scaffoldChoices: List<String>, state: ScaffoldUi?, submitted: Boolean,
    answerAfterSubmit: String?, target: CourseViewModel.Target, itemKey: String, vm: CourseViewModel
) {
    val colors = LocalAxiomColors.current
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp)
            .border(1.dp, colors.hairline, RoundedCornerShape(10.dp)).padding(10.dp)
            .testTag(if (bottomOut) "hint_bottom_out" else "hint_$id")
    ) {
        Text(
            title.ifBlank { if (kind == PathwayEntry.Kind.SCAFFOLD) "Try this step" else "Hint" }
                .let { t -> if (bottomOut && !t.startsWith("Answer")) "Answer: $t" else t },
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
        if (kind == PathwayEntry.Kind.SCAFFOLD) {
            val s = state ?: ScaffoldUi()
            val done = s.correct || s.shown || submitted
            Spacer(Modifier.height(6.dp))
            if (scaffoldType == StepType.MULTIPLE_CHOICE) {
                scaffoldChoices.forEachIndexed { i, c ->
                    ChoiceRow(c, selected = s.input == c, enabled = !done, multi = false, tag = "scaffold_${id}_choice_$i", mark = Mark.NONE) {
                        vm.scaffoldInput(target, itemKey, id, c)
                    }
                }
            } else {
                AnswerField(
                    questionKey = "$itemKey/$id", question = text, value = s.input,
                    onValueChange = { vm.scaffoldInput(target, itemKey, id, it) },
                    enabled = !done, canSubmit = s.input.isNotBlank(),
                    onSubmit = { vm.scaffoldCheck(target, itemKey, id) },
                    fieldTag = "scaffold_field_$id", label = "This step", submitLabel = "Check step"
                )
            }
            if (!done) Row {
                OutlinedButton(onClick = { vm.scaffoldCheck(target, itemKey, id) }, enabled = s.input.isNotBlank(),
                    modifier = Modifier.testTag("scaffold_check_$id")) { Text("Check step") }
                if (s.tries >= 2) TextButton(onClick = { vm.scaffoldShow(target, itemKey, id) }, modifier = Modifier.testTag("scaffold_show_$id")) { Text("Show this step") }
            }
            when {
                s.correct -> Text("Right, that step is correct.", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("scaffold_ok_$id"))
                s.tries > 0 && !s.shown && !submitted -> Text("Not yet. Look at the hint again and try once more.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if ((s.shown || submitted) && answerAfterSubmit != null && !s.correct) {
                Text("This step: $answerAfterSubmit", style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("scaffold_answer_$id"))
            }
        }
    }
}

@Composable
private fun PostSubmit(ui: ItemUi) {
    val r = ui.result ?: return
    val item = ui.item
    Spacer(Modifier.height(10.dp))
    Column(Modifier.testTag("item_result")) {
        Text(
            if (r.correct) "Correct" else "Not quite",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (r.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag(if (r.correct) "verdict_correct" else "verdict_wrong")
        )
        if (item.type == StepType.TEXT_BOX) {
            Text("You answered: ${ui.typed}", style = MaterialTheme.typography.bodyMedium)
        }
        Text("Answer: ${item.answerDisplay}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("item_answer"))
        r.feedback.forEach { f ->
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f), RoundedCornerShape(10.dp)).padding(10.dp).testTag("misconception_feedback")) {
                Text(f.text, style = MaterialTheme.typography.bodyMedium)
                f.eedi?.let { e ->
                    Text(
                        "Common misconception: ${e.description} (Eedi Misconceptions Graph, CC BY 4.0)",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp).testTag("eedi_credit")
                    )
                }
            }
        }
        val worked = ui.worked
        if (item.workedSteps.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text("Worked steps", style = MaterialTheme.typography.labelLarge)
            if (worked == null) {
                Text("Working it out…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(Modifier.testTag("worked_steps"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    worked.forEach { w ->
                        Text(w.label, style = MaterialTheme.typography.bodyMedium)
                        w.lines.forEach { line ->
                            Text("  $line", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
                        }
                    }
                    val engines = worked.map { it.engine }.distinct()
                    Text(
                        if ("Symja" in engines) "Steps traced with the Symja math engine." else "Steps computed with exact arithmetic.",
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (item.explanation.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("Why", style = MaterialTheme.typography.labelLarge)
            Text(item.explanation, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("item_explanation"))
        }
    }
}
