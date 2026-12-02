package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.domain.model.MathProblem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors

/**
 * The one answer input every free-response question in the app uses (daily set, Practice mode, mastery
 * checks, lesson practice sets, placement test).
 *
 * The answer box on the page is a plain display. Tapping it opens the [AnswerPadDock]: a pinned panel
 * that shows the question (so it can never scroll out of sight), the answer being typed with a caret, and
 * either the in-app number pad (default) or, after tapping ABC, the system keyboard. The system keyboard is
 * never shown while the pad is up because the pad is not a text field at all.
 */
object AnswerPadKeys {
    const val MAX_LENGTH = 14

    private val padTypeable = Regex("""-?\d+(\.\d+)?(/\d+(\.\d+)?)?%?""")

    fun digit(current: String, d: Char): String = if (current.length >= MAX_LENGTH) current else current + d

    /** One decimal point per number (each side of a fraction slash counts separately). */
    fun decimal(current: String): String {
        if (current.length >= MAX_LENGTH) return current
        val token = current.substringAfterLast('/')
        if ('.' in token) return current
        return current + (if (token.isEmpty() || token == "-") "0." else ".")
    }

    /** Flips the sign of the whole answer: "5" becomes "-5" and "-5" becomes "5". */
    fun negate(current: String): String = if (current.startsWith("-")) current.removePrefix("-") else "-$current"

    /** One slash, only after a digit ("3/4"). */
    fun fraction(current: String): String =
        if (current.isNotEmpty() && current.last().isDigit() && '/' !in current && '%' !in current && current.length < MAX_LENGTH) "$current/" else current

    fun percent(current: String): String =
        if (current.isNotEmpty() && current.last().isDigit() && '%' !in current && '/' !in current && current.length < MAX_LENGTH) "$current%" else current

    fun backspace(current: String): String = current.dropLast(1)

    /** True when no accepted form of the answer can be typed on the pad (letters, units, expressions). */
    fun needsKeyboard(problem: MathProblem): Boolean =
        (listOf(problem.correctAnswer) + problem.acceptedAliases)
            .none { padTypeable.matches(it.trim().replace("−", "-")) }
}

/** The state of the field that currently owns the pad. Kept in plain state so the dock can render it anywhere. */
@Stable
class AnswerSession {
    var question by mutableStateOf("")
    var value by mutableStateOf("")
    var canSubmit by mutableStateOf(false)
    var submitLabel by mutableStateOf("Check")
    var keyboard by mutableStateOf(false)
    var onChange: (String) -> Unit = {}
    var onSubmit: () -> Unit = {}
}

@Stable
class AnswerPadController {
    var active by mutableStateOf<AnswerSession?>(null)
        private set

    fun open(session: AnswerSession) { active = session }
    fun close(session: AnswerSession) { if (active === session) active = null }
    fun closeAny() { active = null }
}

/** Provided once near the root so one dock serves every screen; screens without a host show the dock inline. */
val LocalAnswerPad = staticCompositionLocalOf<AnswerPadController?> { null }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AnswerField(
    questionKey: Any,
    question: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    canSubmit: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    fieldTag: String = "answer_field",
    label: String = "Your answer",
    submitLabel: String = "Check",
    startOnKeyboard: Boolean = false
) {
    val host = LocalAnswerPad.current
    val ownController = remember { AnswerPadController() }
    val controller = host ?: ownController
    // The pad/keyboard choice lives with the question only; a new question starts on the pad again.
    val session = remember(questionKey) { AnswerSession().also { it.keyboard = startOnKeyboard } }
    SideEffect {
        session.question = question
        session.value = value
        session.canSubmit = canSubmit && enabled
        session.submitLabel = submitLabel
        session.onChange = onValueChange
        session.onSubmit = onSubmit
    }
    val open = controller.active === session
    DisposableEffect(session, controller) { onDispose { controller.close(session) } }
    LaunchedEffect(enabled) { if (!enabled) controller.close(session) }

    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(open) { if (open) bringIntoView.bringIntoView() }

    Column(modifier = modifier.fillMaxWidth()) {
        AnswerDisplay(
            label = label,
            text = value,
            open = open,
            enabled = enabled,
            onClick = { controller.open(session) },
            modifier = Modifier.bringIntoViewRequester(bringIntoView).testTag(fieldTag),
            valueTag = "${fieldTag}_value"
        )
        if (host == null && open) {
            Spacer(Modifier.height(8.dp))
            AnswerPadDock(ownController)
        }
    }
}

@Composable
private fun AnswerDisplay(
    label: String,
    text: String,
    open: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    valueTag: String
) {
    val colors = LocalAxiomColors.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(if (open) 2.dp else 1.dp, if (open) MaterialTheme.colorScheme.primary else colors.hairline, shape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = "Open number pad", onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
            Text(
                text = text.ifEmpty { if (open) "" else "Tap to answer" },
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(valueTag)
            )
            if (open) Caret()
        }
    }
}

@Composable
private fun Caret() {
    val alpha by rememberInfiniteTransition(label = "caret").animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "caretAlpha"
    )
    Box(
        Modifier.padding(start = 2.dp).width(2.dp).height(26.dp).alpha(alpha)
            .background(MaterialTheme.colorScheme.primary).testTag("answer_caret")
    )
}

/** Pinned panel: question, answer line, then the number pad or the keyboard toolbar. */
@Composable
fun AnswerPadDock(controller: AnswerPadController, modifier: Modifier = Modifier) {
    val s = controller.active ?: return
    val screenHeight = LocalConfiguration.current.screenHeightDp
    val questionMax = (screenHeight * 0.14f).coerceIn(48f, 84f).dp
    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 10.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth().testTag("answer_dock")
    ) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = questionMax).verticalScroll(rememberScrollState())
            ) {
                Text(
                    s.question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("pad_question")
                )
            }
            Spacer(Modifier.height(6.dp))
            if (s.keyboard) KeyboardAnswerLine(s) else PadAnswerLine(s)
            Spacer(Modifier.height(6.dp))
            if (s.keyboard) KeyboardToolbar(controller, s) else NumberPad(controller, s)
        }
    }
}

@Composable
private fun PadAnswerLine(s: AnswerSession) {
    val colors = LocalAxiomColors.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).border(1.dp, colors.hairline, shape)
            .padding(horizontal = 12.dp, vertical = 6.dp).heightIn(min = 36.dp).testTag("pad_answer_line"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            s.value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            modifier = Modifier.testTag("pad_answer_value")
        )
        Caret()
    }
}

@Composable
private fun KeyboardAnswerLine(s: AnswerSession) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        focus.requestFocus()
        keyboard?.show()
    }
    // Keep the caret at the end of what the pad typed so keyboard input continues from there.
    var field by remember { mutableStateOf(TextFieldValue(s.value, TextRange(s.value.length))) }
    if (field.text != s.value) field = TextFieldValue(s.value, TextRange(s.value.length))
    OutlinedTextField(
        value = field,
        onValueChange = { field = it; s.onChange(it.text) },
        singleLine = true,
        label = { Text("Your answer") },
        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (s.canSubmit) s.onSubmit() }),
        modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("kb_answer_field")
    )
}

@Composable
private fun KeyboardToolbar(controller: AnswerPadController, s: AnswerSession) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { s.keyboard = false }, modifier = Modifier.testTag("pad_123")) { Text("123") }
        OutlinedButton(onClick = { controller.closeAny() }, modifier = Modifier.testTag("pad_hide")) { Text("Hide") }
        Button(
            onClick = { s.onSubmit() }, enabled = s.canSubmit,
            modifier = Modifier.weight(1f).testTag("pad_check")
        ) { Text(s.submitLabel) }
    }
}

@Composable
private fun NumberPad(controller: AnswerPadController, s: AnswerSession) {
    val keyboard = LocalSoftwareKeyboardController.current
    fun edit(f: (String) -> String) = s.onChange(f(s.value))
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.testTag("number_pad")) {
        PadRow {
            DigitKey('7', s); DigitKey('8', s); DigitKey('9', s)
            PadKey("⌫", "pad_back", "Backspace") { edit(AnswerPadKeys::backspace) }
        }
        PadRow {
            DigitKey('4', s); DigitKey('5', s); DigitKey('6', s)
            PadKey("C", "pad_clear", "Clear") { s.onChange("") }
        }
        PadRow {
            DigitKey('1', s); DigitKey('2', s); DigitKey('3', s)
            PadKey("−", "pad_minus", "Minus sign, makes the answer negative") { edit(AnswerPadKeys::negate) }
        }
        PadRow {
            DigitKey('0', s)
            PadKey(".", "pad_dot", "Decimal point") { edit(AnswerPadKeys::decimal) }
            PadKey("/", "pad_slash", "Fraction slash") { edit(AnswerPadKeys::fraction) }
            PadKey("%", "pad_percent", "Percent") { edit(AnswerPadKeys::percent) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { s.keyboard = true },
                modifier = Modifier.height(44.dp).testTag("pad_abc")
            ) { Text("ABC keyboard") }
            OutlinedButton(
                onClick = { keyboard?.hide(); controller.closeAny() },
                modifier = Modifier.height(44.dp).testTag("pad_hide")
            ) { Text("Hide") }
            Button(
                onClick = { s.onSubmit() }, enabled = s.canSubmit,
                modifier = Modifier.weight(1f).height(44.dp).testTag("pad_check")
            ) { Text(s.submitLabel) }
        }
    }
}

@Composable
private fun PadRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), content = content)
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DigitKey(d: Char, s: AnswerSession) {
    PadKey(d.toString(), "pad_key_$d", d.toString()) { s.onChange(AnswerPadKeys.digit(s.value, d)) }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.PadKey(label: String, tag: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Test and preview helper: content above, the dock pinned below (the app root uses the Scaffold bottom bar). */
@Composable
fun AnswerPadHost(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val controller = remember { AnswerPadController() }
    androidx.compose.runtime.CompositionLocalProvider(LocalAnswerPad provides controller) {
        Column(modifier) {
            Box(Modifier.weight(1f)) { content() }
            AnswerPadDock(controller)
        }
    }
}
