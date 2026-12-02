package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors

@Composable
fun ProblemAnswerSection(
    problem: MathProblem,
    draftInput: String,
    onDraftChange: (String) -> Unit,
    selectedChoice: String?,
    onSelectChoice: (String) -> Unit,
    isSubmitted: Boolean,
    submittedAnswer: String?,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val axiomColors = LocalAxiomColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        if (problem.inputType == ProblemInputType.NUMERIC) {
            AnswerField(
                questionKey = problem,
                question = problem.prompt,
                value = if (isSubmitted) (submittedAnswer ?: draftInput) else draftInput,
                onValueChange = { if (!isSubmitted) onDraftChange(it) },
                enabled = !isSubmitted,
                canSubmit = draftInput.isNotBlank(),
                onSubmit = { onSubmit(draftInput) },
                fieldTag = "numeric_answer_input",
                label = "Your answer (a number or a fraction)",
                startOnKeyboard = AnswerPadKeys.needsKeyboard(problem)
            )

            if (!isSubmitted) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onSubmit(draftInput) },
                    enabled = draftInput.isNotBlank(),
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(48.dp)
                        .testTag("submit_answer_button")
                ) {
                    Text("Check Answer")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                problem.options.forEachIndexed { idx, option ->
                    val isSelected = if (isSubmitted) {
                        submittedAnswer == option
                    } else {
                        selectedChoice == option
                    }
                    val isCorrectOption = option == problem.correctAnswer

                    val borderColor = when {
                        isSubmitted && isCorrectOption -> axiomColors.mastery
                        isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> axiomColors.hairline
                    }
                    val bgColor = when {
                        isSubmitted && isCorrectOption -> axiomColors.masteryContainer.copy(alpha = 0.65f)
                        isSubmitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                            .clickable(enabled = !isSubmitted) { onSelectChoice(option) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("choice_option_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${('A' + idx)}.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (!isSubmitted) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { selectedChoice?.let(onSubmit) },
                    enabled = selectedChoice != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_answer_button")
                ) {
                    Text("Check Answer")
                }
            }
        }
    }
}
