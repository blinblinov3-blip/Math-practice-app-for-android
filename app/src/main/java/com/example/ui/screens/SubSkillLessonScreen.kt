package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.MasterySequence
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.domain.model.LessonVisualType
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.StandardQuickCheck
import com.example.ui.components.EditorialCard
import com.example.ui.components.InteractiveGraphCanvas
import com.example.ui.components.MasteryStageBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import kotlin.random.Random

object LessonRoutes {
    const val HOME = "lessons"
    const val STANDARD = "lessons/standard/{standardCode}"
    const val SUBSKILL = "lessons/subskill/{subSkillId}"

    fun standard(code: String): String = "lessons/standard/${Uri.encode(code)}"
    fun subSkill(id: String): String = "lessons/subskill/${Uri.encode(id)}"

    fun decodeArg(raw: String?): String = Uri.decode(raw ?: "")

    fun isDetailRoute(route: String?): Boolean =
        route == STANDARD || route == SUBSKILL
}

@Composable
fun StandardLessonHubScreen(
    standard: MasteryStandard,
    progress: StandardMasteryProgress?,
    onBack: () -> Unit,
    onOpenSubSkill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LessonScaffold(
        title = standard.code,
        subtitle = "Choose a skill to open its lesson.",
        onBack = onBack,
        modifier = modifier.testTag("standard_lesson_hub"),
        badge = { MasteryStageBadge(progress?.stage ?: com.example.domain.mastery.MasteryStage.NOT_STARTED) }
    ) {
        Text(
            text = standard.code,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("standard_code_label")
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = standard.officialWording,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!standard.officialFootnote.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = standard.officialFootnote.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        standard.subSkills.forEach { skill ->
            val opened = progress?.subSkillProgress?.get(skill.id)?.lessonOpened == true
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, LocalAxiomColors.current.hairline, RoundedCornerShape(12.dp))
                    .clickable { onOpenSubSkill(skill.id) }
                    .padding(14.dp)
                    .testTag("hub_subskill_row_${skill.id}")
            ) {
                Text(skill.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = skill.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (opened) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lesson opened",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        if (standard.rulesAndWhy.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            RulesAndWhyCard(standard.rulesAndWhy, tag = "hub_rules_and_why")
        }
    }
}

@Composable
fun NonPilotStandardLessonScreen(
    standardCode: String,
    miniLesson: StandardMiniLesson?,
    titleFallback: String,
    onBack: () -> Unit,
    onOpened: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(standardCode) { onOpened(standardCode) }
    LessonScaffold(
        title = miniLesson?.title ?: titleFallback,
        subtitle = "Lesson",
        onBack = onBack,
        modifier = modifier.testTag("nonpilot_standard_lesson")
    ) {
        Text(
            text = standardCode,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("standard_code_label")
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (miniLesson == null) {
            Text(
                text = "A full walkthrough for this skill is not in this version yet. The short summary below is what we have for now.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(titleFallback, style = MaterialTheme.typography.titleMedium)
        } else {
            EditorialCard(modifier = Modifier.testTag("lesson_explanation")) {
                SectionLabel("What's going on")
                Text(miniLesson.summary, style = MaterialTheme.typography.bodyMedium)
                if (miniLesson.keyFormula.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = miniLesson.keyFormula,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            StepByStepExample(
                problem = miniLesson.miniExample.problem,
                steps = miniLesson.miniExample.steps,
                conclusion = miniLesson.miniExample.conclusion
            )
            if (miniLesson.realWorldApplication.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                EditorialCard {
                    SectionLabel("Where you might use this")
                    Text(miniLesson.realWorldApplication, style = MaterialTheme.typography.bodyMedium)
                }
            }
            val practicePools = listOf(
                "Basic" to miniLesson.regularChecks,
                "Medium" to miniLesson.increasedChecks,
                "Hard" to miniLesson.maximumChecks
            )
            if (practicePools.any { it.second.isNotEmpty() }) {
                Spacer(modifier = Modifier.height(12.dp))
                ExistingCheckPractice(pools = practicePools)
            }
        }
    }
}

@Composable
fun SubSkillLessonScreen(
    standard: MasteryStandard,
    subSkill: MasterySubSkill,
    onBack: () -> Unit,
    onLessonOpened: (String) -> Unit,
    modifier: Modifier = Modifier,
    allProgress: Map<String, StandardMasteryProgress> = emptyMap(),
    onOpenStandard: (String) -> Unit = {}
) {
    val lesson = subSkill.lesson
    LaunchedEffect(subSkill.id) { onLessonOpened(subSkill.id) }
    val buildsOn = MasterySequence.buildsOn(subSkill, allProgress)

    LessonScaffold(
        title = subSkill.title,
        subtitle = "Your lesson",
        onBack = onBack,
        modifier = modifier.testTag("subskill_lesson_screen")
    ) {
        Text(
            text = standard.code,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("standard_code_label")
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (buildsOn.isNotEmpty()) {
            EditorialCard(modifier = Modifier.testTag("builds_on_note")) {
                SectionLabel("Builds on…")
                Text(
                    text = "You can read this lesson now. Practice for it opens once you have practiced these first:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                buildsOn.forEach { code ->
                    TextButton(
                        onClick = { onOpenStandard(code) },
                        modifier = Modifier.testTag("builds_on_link_$code")
                    ) {
                        Text("$code lesson →", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        EditorialCard(modifier = Modifier.testTag("lesson_explanation")) {
            SectionLabel("What's going on")
            lesson.chunks.forEach { chunk ->
                com.example.ui.math.MathText(
                    text = chunk,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        // Interactive diagrams the grade pack provides for this skill (lessons only, never in practice).
        val applets = remember(subSkill.id) {
            com.example.domain.packs.GradePacks.registry.packForStandard(standard.code)?.appletsFor(subSkill.id).orEmpty()
        }
        applets.forEach { applet ->
            Spacer(modifier = Modifier.height(12.dp))
            com.example.ui.math.GeoGebraAppletCard(applet)
        }

        if (standard.rulesAndWhy.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            RulesAndWhyCard(standard.rulesAndWhy)
        }

        if (lesson.whyItMatters.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard(modifier = Modifier.testTag("why_it_matters")) {
                SectionLabel("Why it matters")
                Text(lesson.whyItMatters.removePrefix("Why it matters: ").trim(), style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (lesson.watchOut.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard(modifier = Modifier.testTag("watch_out")) {
                SectionLabel("Watch out")
                lesson.watchOut.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }

        // Only lessons that declare a visual get the interactive graph (a slope graph is off-topic elsewhere).
        if (lesson.visualTypeName != null) {
            val visualType = runCatching {
                LessonVisualType.valueOf(lesson.visualTypeName ?: "LINEAR_SLOPE")
            }.getOrDefault(LessonVisualType.LINEAR_SLOPE)
            var param1 by remember(subSkill.id) { mutableFloatStateOf(1.5f) }
            var param2 by remember(subSkill.id) { mutableFloatStateOf(0f) }
            Spacer(modifier = Modifier.height(12.dp))
            InteractiveGraphCanvas(
                visualType = visualType,
                param1 = param1,
                param2 = param2,
                modifier = Modifier.testTag("lesson_visual_canvas")
            )
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SectionLabel("Explore the graph")
                Text(
                    text = "The slope is the unit rate. For a proportional relationship, the line should go through the origin, so the y-intercept stays at 0.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LessonSliderRow("Unit rate (slope)", param1, 0.2f, 3f) { param1 = it }
                LessonSliderRow("Y-intercept (0 for a proportion)", param2, -2f, 2f) { param2 = it }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        StepByStepExample(
            problem = lesson.workedExample.problem,
            steps = lesson.workedExample.steps,
            conclusion = lesson.workedExample.conclusion
        )

        if (lesson.realWorldApplication.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard {
                SectionLabel("Where you might use this")
                Text(lesson.realWorldApplication, style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (lesson.recap.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            EditorialCard(modifier = Modifier.testTag("recap")) {
                SectionLabel("Quick recap")
                Text(lesson.recap, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        UngradedGeneratorPractice(
            standard = standard,
            subSkill = subSkill
        )
    }
}

@Composable
private fun LessonScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("subskill_lesson_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                badge?.invoke()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun StepByStepExample(
    problem: String,
    steps: List<String>,
    conclusion: String
) {
    var revealed by remember(problem, steps) { mutableIntStateOf(0) }
    val total = steps.size
    EditorialCard(modifier = Modifier.testTag("worked_example")) {
        SectionLabel("Worked example")
        Text(problem, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        steps.take(revealed).forEachIndexed { index, step ->
            Text(
                text = "${index + 1}. $step",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        if (revealed >= total && conclusion.isNotBlank()) {
            Text(conclusion, style = MaterialTheme.typography.bodyMedium)
        }
        if (revealed < total) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { revealed += 1 },
                modifier = Modifier.testTag("reveal_next_step")
            ) {
                Text(if (revealed == 0) "Show first step" else "Show next step")
            }
        }
    }
}

@Composable
private fun LessonSliderRow(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(
            text = "$label: ${"%.1f".format(value)}",
            style = MaterialTheme.typography.labelMedium
        )
        Slider(value = value, onValueChange = onChange, valueRange = min..max)
    }
}

private data class LocalPracticeItem(
    val problem: MathProblem,
    val draft: String = "",
    val submitted: Boolean = false,
    val correct: Boolean = false,
    val showSolution: Boolean = false
)

@Composable
private fun UngradedGeneratorPractice(
    standard: MasteryStandard,
    subSkill: MasterySubSkill
) {
    var difficulty by remember(subSkill.id) { mutableStateOf(MasteryDifficulty.BASIC) }
    var seeds by remember(subSkill.id) {
        mutableStateOf(
            MasteryDifficulty.entries.associateWith { Random.nextLong() }
        )
    }
    val problems = remember(subSkill.id, difficulty, seeds[difficulty]) {
        RpMasteryGenerators.generatePracticeSet(
            standard = standard,
            subSkill = subSkill,
            difficulty = difficulty,
            rng = Random(seeds[difficulty] ?: 1L),
            size = 4,
            idPrefix = "lesson-practice-${subSkill.id}"
        )
    }
    var items by remember(subSkill.id, difficulty, seeds[difficulty]) {
        mutableStateOf(problems.map { LocalPracticeItem(it) })
    }
    val setCompleted = items.isNotEmpty() && items.all { it.submitted }

    Text(
        text = "Practice (does not change your mastery score)",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.testTag("practice_sets_header")
    )
    Text(
        text = "Try a few problems at each level. These are just for practice. They will not change your stage, streak, or daily progress.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MasteryDifficulty.entries.forEach { level ->
            val label = when (level) {
                MasteryDifficulty.BASIC -> "Basic"
                MasteryDifficulty.MEDIUM -> "Medium"
                MasteryDifficulty.HARD -> "Hard"
            }
            FilterChip(
                selected = difficulty == level,
                onClick = { difficulty = level },
                label = { Text(label) },
                modifier = Modifier.testTag("practice_set_${level.name.lowercase()}")
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    items.forEachIndexed { index, item ->
        PracticeProblemCard(
            index = index,
            item = item,
            onDraft = { draft ->
                items = items.toMutableList().also { list ->
                    list[index] = list[index].copy(draft = draft)
                }
            },
            onSubmit = {
                val current = items[index]
                val correct = answersMatch(current.problem, current.draft)
                items = items.toMutableList().also { list ->
                    list[index] = current.copy(submitted = true, correct = correct)
                }
            },
            onToggleSolution = {
                items = items.toMutableList().also { list ->
                    list[index] = list[index].copy(showSolution = !list[index].showSolution)
                }
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
    if (setCompleted) {
        Text(
            text = "Set complete. You can try a new set anytime.",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("set_completed")
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
    OutlinedButton(
        onClick = {
            seeds = seeds + (difficulty to Random.nextLong())
        },
        modifier = Modifier.testTag("try_new_set")
    ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Text("  Try a new set", modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun PracticeProblemCard(
    index: Int,
    item: LocalPracticeItem,
    onDraft: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleSolution: () -> Unit
) {
    val problem = item.problem
    EditorialCard(modifier = Modifier.testTag("practice_item_${index}")) {
        Text("Problem ${index + 1}", style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Text(problem.prompt, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (problem.inputType == ProblemInputType.CHOICE || problem.options.isNotEmpty()) {
            problem.options.forEach { option ->
                val selected = item.draft == option
                val color = when {
                    item.submitted && option == problem.correctAnswer -> MaterialTheme.colorScheme.primaryContainer
                    item.submitted && selected && !item.correct -> MaterialTheme.colorScheme.errorContainer
                    selected -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .border(1.dp, LocalAxiomColors.current.hairline, RoundedCornerShape(8.dp))
                        .clickable(enabled = !item.submitted) { onDraft(option) }
                        .padding(10.dp)
                )
            }
        } else {
            com.example.ui.components.AnswerField(
                questionKey = problem,
                question = problem.prompt,
                value = item.draft,
                onValueChange = { if (!item.submitted) onDraft(it) },
                enabled = !item.submitted,
                canSubmit = item.draft.isNotBlank(),
                onSubmit = onSubmit,
                fieldTag = "practice_draft_${index}",
                startOnKeyboard = com.example.ui.components.AnswerPadKeys.needsKeyboard(problem)
            )
        }
        if (!item.submitted) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onSubmit, enabled = item.draft.isNotBlank(), modifier = Modifier.testTag("practice_submit_${index}")) {
                Text("Check")
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (item.correct) "That's right." else "Not quite.",
                style = MaterialTheme.typography.titleSmall,
                color = if (item.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("practice_feedback_${index}")
            )
            if (!item.correct) {
                val misconception = problem.masteryMeta?.explanationFor(item.draft)
                if (!misconception.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(misconception, style = MaterialTheme.typography.bodySmall)
                }
            }
            TextButton(onClick = onToggleSolution, modifier = Modifier.testTag("show_solution_${index}")) {
                Text(if (item.showSolution) "Hide solution" else "Show solution")
            }
            if (item.showSolution) {
                Text("Answer: ${problem.correctAnswer}", style = MaterialTheme.typography.bodyMedium)
                problem.solutionSteps.forEachIndexed { stepIndex, step ->
                    com.example.ui.math.MathText("${stepIndex + 1}. $step", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ExistingCheckPractice(
    pools: List<Pair<String, List<StandardQuickCheck>>>
) {
    var selected by remember { mutableStateOf(pools.firstOrNull { it.second.isNotEmpty() }?.first ?: "Basic") }
    var seed by remember { mutableIntStateOf(0) }
    val available = pools.filter { it.second.isNotEmpty() }
    val checks = remember(selected, seed) {
        available.firstOrNull { it.first == selected }?.second.orEmpty().take(4)
    }
    var answers by remember(selected, seed) { mutableStateOf(List(checks.size) { -1 }) }
    var submitted by remember(selected, seed) { mutableStateOf(List(checks.size) { false }) }

    Text(
        text = "Practice (does not change your mastery score)",
        style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = "These practice questions come from this skill's existing lesson. They will not change your stage or daily progress.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        available.forEach { (label, _) ->
            FilterChip(
                selected = selected == label,
                onClick = { selected = label },
                label = { Text(label) }
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    checks.forEachIndexed { index, check ->
        EditorialCard {
            Text("Problem ${index + 1}", style = MaterialTheme.typography.labelSmall)
            Text(check.question, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            check.options.forEachIndexed { optionIndex, option ->
                val chosen = answers[index] == optionIndex
                Text(
                    text = option,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                submitted[index] && optionIndex == check.correctIndex ->
                                    MaterialTheme.colorScheme.primaryContainer
                                submitted[index] && chosen && optionIndex != check.correctIndex ->
                                    MaterialTheme.colorScheme.errorContainer
                                chosen -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                        .border(1.dp, LocalAxiomColors.current.hairline, RoundedCornerShape(8.dp))
                        .clickable(enabled = !submitted[index]) {
                            answers = answers.toMutableList().also { it[index] = optionIndex }
                        }
                        .padding(10.dp)
                )
            }
            if (!submitted[index]) {
                Button(
                    onClick = {
                        submitted = submitted.toMutableList().also { it[index] = true }
                    },
                    enabled = answers[index] >= 0
                ) { Text("Check") }
            } else {
                val correct = answers[index] == check.correctIndex
                Text(if (correct) "That's right." else "Not quite. ${check.explanation}")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
    if (submitted.isNotEmpty() && submitted.all { it }) {
        Text("Set complete.", modifier = Modifier.testTag("set_completed"))
    }
    OutlinedButton(onClick = { seed += 1 }, modifier = Modifier.testTag("try_new_set")) {
        Text("Try a new set")
    }
}

private fun answersMatch(problem: MathProblem, user: String): Boolean =
    com.example.domain.curriculum.CurriculumRepository.isAnswerCorrect(problem, user)

fun findNonPilotMiniLesson(
    standardCode: String,
    track: HighSchoolTrack
): StandardMiniLesson? {
    MathTier.entries.forEach { tier ->
        val lesson = LessonCatalog.lessonForTier(tier, track)
        lesson.standardLessons.firstOrNull { it.standardCode == standardCode }?.let { return it }
    }
    return null
}

fun findNonPilotTitle(standardCode: String, track: HighSchoolTrack): String {
    MathTier.entries.forEach { tier ->
        val lesson = LessonCatalog.lessonForTier(tier, track)
        lesson.standardTopics.firstOrNull { it.code == standardCode }?.let { return it.title }
        lesson.standardLessons.firstOrNull { it.standardCode == standardCode }?.let { return it.title }
    }
    return standardCode
}

/** States the standard's rules/properties explicitly, each with the reason it works. */
@Composable
fun RulesAndWhyCard(rules: List<com.example.domain.mastery.RuleAndWhy>, tag: String = "rules_and_why") {
    EditorialCard(modifier = Modifier.testTag(tag)) {
        SectionLabel("Rules & why")
        Text(
            text = "Know what you are allowed to do, and why. That is what lets you handle a problem you have not seen before.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        rules.forEachIndexed { index, item ->
            com.example.ui.math.MathText(
                text = "${index + 1}. ${item.rule}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                modifier = Modifier.testTag("rule_$index")
            )
            if (item.why.isNotBlank()) {
                com.example.ui.math.MathText(
                    text = "Why: ${item.why}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                )
            }
        }
    }
}
