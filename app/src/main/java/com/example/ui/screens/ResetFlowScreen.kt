package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.ui.components.EditorialCard
import kotlinx.coroutines.delay

/** What the learner will lose, shown on the reset warning screens. */
data class ResetSummary(
    val standardsStarted: Int = 0,
    val standardsMastered: Int = 0,
    val answers: Int = 0,
    val currentStreak: Int = 0
)

object ResetFlow {
    /** The learner must type exactly this (case-sensitive) on the last screen. */
    const val CONFIRM_WORD = "RESET"
    const val DEFAULT_COUNTDOWN_SECONDS = 5
    const val STEPS = 3

    fun canConfirm(typed: String, secondsLeft: Int): Boolean = typed == CONFIRM_WORD && secondsLeft <= 0
}

/**
 * Complete restart, guarded against accidents: three warning screens in a row, Cancel is the large
 * default button on every screen, the system back button cancels, and the final step needs the
 * word RESET typed exactly plus a short countdown before the erase button turns on.
 * [onConfirmReset] is only ever called from the final step's enabled button.
 */
@Composable
fun ResetFlowScreen(
    summary: ResetSummary,
    onCancel: () -> Unit,
    onConfirmReset: () -> Unit,
    modifier: Modifier = Modifier,
    countdownSeconds: Int = ResetFlow.DEFAULT_COUNTDOWN_SECONDS,
    /** Optional replacement copy for steps 1 and 2 (the 8.0 upgrade notice and the course reset use their own). */
    stepOne: (@Composable () -> Unit)? = null,
    stepTwo: (@Composable () -> Unit)? = null,
    cancelLabel: String = "Cancel, keep my progress",
    confirmLabel: String = "Erase everything"
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var typed by rememberSaveable { mutableStateOf("") }
    var secondsLeft by rememberSaveable { mutableIntStateOf(countdownSeconds) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = true) { onCancel() }

    LaunchedEffect(step) {
        if (step == ResetFlow.STEPS) {
            secondsLeft = countdownSeconds
            while (secondsLeft > 0) {
                delay(1_000)
                secondsLeft -= 1
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("reset_flow"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            Text(
                "Step $step of ${ResetFlow.STEPS}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("reset_step_label")
            )
            Spacer(Modifier.height(6.dp))
            when (step) {
                1 -> stepOne?.invoke() ?: ResetStepOne(summary)
                2 -> stepTwo?.invoke() ?: ResetStepTwo(summary)
                else -> ResetStepThree(
                    typed = typed,
                    onTypedChange = { typed = it },
                    secondsLeft = secondsLeft
                )
            }
            Spacer(Modifier.height(20.dp))
            // Cancel is always the big, filled, first button.
            Button(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reset_cancel")
            ) { Text(cancelLabel) }
            Spacer(Modifier.height(28.dp))
            if (step < ResetFlow.STEPS) {
                OutlinedButton(
                    onClick = { step += 1 },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.align(Alignment.End).testTag("reset_continue")
                ) { Text(if (step == 1) "I understand, continue" else "Continue to the last step") }
            } else {
                val enabled = ResetFlow.canConfirm(typed, secondsLeft) && !confirmed
                OutlinedButton(
                    onClick = {
                        if (ResetFlow.canConfirm(typed, secondsLeft) && !confirmed) {
                            confirmed = true
                            onConfirmReset()
                        }
                    },
                    enabled = enabled,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.align(Alignment.End).testTag("reset_confirm")
                ) {
                    Text(if (secondsLeft > 0) "$confirmLabel (${secondsLeft}s)" else confirmLabel)
                }
            }
        }
    }
}

@Composable
private fun ResetStepOne(summary: ResetSummary) {
    Text("Start over from the very beginning?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_1"))
    Spacer(Modifier.height(10.dp))
    EditorialCard {
        Text("A reset is a complete restart, as if you had just installed the app. It erases:", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        listOf(
            "Every standard's mastery stage (Learned, Practiced, Mastered, Retained)",
            "All answers, attempts and today's problems",
            "Your spaced-review schedule",
            "Your placement test result",
            "Your mistake log and all stats",
            "Your streak and best streak",
            "Your settings for reminders and high-school track"
        ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp)) }
        Spacer(Modifier.height(6.dp))
        Text("Only your light/dark theme is kept.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ResetStepTwo(summary: ResetSummary) {
    Text("This cannot be undone", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_2"))
    Spacer(Modifier.height(10.dp))
    EditorialCard {
        Text("There is no backup and no way to get this back:", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.testTag("reset_summary")) {
            Text("• ${summary.standardsStarted} standards you have started", style = MaterialTheme.typography.bodyMedium)
            Text("• ${summary.standardsMastered} standards mastered or retained", style = MaterialTheme.typography.bodyMedium)
            Text("• ${summary.answers} answers", style = MaterialTheme.typography.bodyMedium)
            Text("• a ${summary.currentStreak}-day streak", style = MaterialTheme.typography.bodyMedium)
            Text("• any placement test credit", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "If you only want to review earlier topics, you don't need a reset: open any lesson from the Lessons tab.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ResetStepThree(typed: String, onTypedChange: (String) -> Unit, secondsLeft: Int) {
    Text("Last step", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("reset_step_3"))
    Spacer(Modifier.height(10.dp))
    EditorialCard {
        Text(
            "To erase everything, type ${ResetFlow.CONFIRM_WORD} in capital letters.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = typed,
            onValueChange = onTypedChange,
            singleLine = true,
            label = { Text("Type ${ResetFlow.CONFIRM_WORD}") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().testTag("reset_type_field")
        )
        if (secondsLeft > 0) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Take a moment. The erase button turns on in $secondsLeft s.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("reset_countdown")
            )
        }
    }
}
