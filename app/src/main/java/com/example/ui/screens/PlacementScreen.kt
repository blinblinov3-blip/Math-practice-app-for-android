package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.ProblemInputType
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.PlacementPhase
import com.example.ui.viewmodel.PlacementUiState

@Composable
fun PlacementScreen(
    state: PlacementUiState,
    onStart: () -> Unit,
    onSkip: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onFinishNow: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .testTag("placement_screen")
        ) {
            Text("Placement test", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(8.dp))
            when (state.phase) {
                PlacementPhase.INTRO -> PlacementIntro(onStart, onSkip)
                PlacementPhase.QUESTION -> PlacementQuestion(state, onDraftChange, onSubmit, onFinishNow)
                PlacementPhase.RESULTS -> PlacementResults(state, onDone)
            }
        }
    }
}

@Composable
private fun PlacementIntro(onStart: () -> Unit, onSkip: () -> Unit) {
    EditorialCard(modifier = Modifier.testTag("placement_intro")) {
        Text(
            "Already know some Grade 6 math? This optional check moves you ahead.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "It goes through the 8 Grade 6 units in order and takes about 15–25 questions. " +
                "It stops early once questions get too hard. There are no hints, and nothing counts against you.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Units you pass are marked Practiced. You still take each mastery check and the spaced reviews, so nothing is marked Mastered from the test alone.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth().testTag("placement_start")) { Text("Start placement test") }
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().testTag("placement_skip")) { Text("Skip, start from the beginning") }
    }
}

@Composable
private fun PlacementQuestion(
    state: PlacementUiState,
    onDraftChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onFinishNow: () -> Unit
) {
    val item = state.item ?: return
    val problem = item.problem
    Text(
        "Question ${item.number} · Unit ${item.unit.unit} of ${state.unitCount}: ${item.unit.title}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("placement_progress_label")
    )
    Spacer(Modifier.height(6.dp))
    LinearProgressIndicator(
        progress = { (item.unit.unit - 1).toFloat() / state.unitCount.coerceAtLeast(1) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    EditorialCard(modifier = Modifier.testTag("placement_question")) {
        Text(problem.prompt, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(12.dp))
        if (problem.inputType == ProblemInputType.CHOICE && problem.options.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                problem.options.forEachIndexed { i, option ->
                    val selected = state.draft == option
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else LocalAxiomColors.current.hairline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onDraftChange(option) }
                            .padding(12.dp)
                            .testTag("placement_choice_$i")
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                label = { Text("Your answer") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth().testTag("placement_input")
            )
            Text(
                "Fractions like 3/4 are fine.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onSubmit,
            enabled = state.draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth().testTag("placement_submit")
        ) { Text("Next") }
    }
    Spacer(Modifier.height(8.dp))
    TextButton(onClick = onFinishNow, modifier = Modifier.testTag("placement_finish_now")) {
        Text("Stop here and keep what I've shown so far")
    }
}

@Composable
private fun PlacementResults(state: PlacementUiState, onDone: () -> Unit) {
    EditorialCard(modifier = Modifier.testTag("placement_results")) {
        val passed = state.results.count { it.passed == true }
        Text(
            if (passed == 0) "Let's start from the beginning of Grade 6." else "You placed out of $passed unit${if (passed == 1) "" else "s"}.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${state.answered} questions answered. ${state.creditedCodes.size} standards are now marked Practiced; their mastery checks will show up in your daily set.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        state.results.forEach { r ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("placement_unit_${r.unit}"),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Unit ${r.unit} · ${r.title}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    when (r.passed) {
                        true -> "Credited (${r.correct}/${r.asked})"
                        false -> "To learn (${r.correct}/${r.asked})"
                        null -> "Not reached"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (r.passed == true) LocalAxiomColors.current.mastery else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth().testTag("placement_done")) { Text("Go to today's practice") }
    }
}
