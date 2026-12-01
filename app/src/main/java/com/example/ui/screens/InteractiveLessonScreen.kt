package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonProgressEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.TierStandardCoverage
import com.example.ui.components.AmteProgressionAndMisconceptionsCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.FormalTheoryCard
import com.example.ui.components.InteractiveGraphCanvas
import com.example.ui.components.NctmPracticeCard
import com.example.ui.components.StandardMiniLessonCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAxiomColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveLessonScreen(
    lesson: InteractiveLesson,
    onCompleteLesson: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isPreProblemBriefing: Boolean = true,
    highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
    coverage: TierStandardCoverage? = null,
    savedProgress: LessonProgressEntity? = null,
    standardProgress: Map<String, StandardLessonProgressEntity> = emptyMap(),
    onSaveProgress: (param1: Float, param2: Float, selectedCheckIndex: Int?, checkpointPassed: Boolean) -> Unit = { _, _, _, _ -> },
    initiallyExpandedStandardCodes: Set<String> = emptySet(),
    onStandardHowToOpened: (String) -> Unit = {}
) {
    var param1 by remember(lesson.id) { mutableFloatStateOf(savedProgress?.savedParam1 ?: lesson.param1.defaultValue) }
    var param2 by remember(lesson.id) { mutableFloatStateOf(savedProgress?.savedParam2 ?: lesson.param2.defaultValue) }
    var hydratedFromDb by remember(lesson.id) { mutableStateOf(savedProgress != null) }
    var expandedStandards by remember(lesson.id, initiallyExpandedStandardCodes) {
        mutableStateOf(initiallyExpandedStandardCodes)
    }

    LaunchedEffect(lesson.id, expandedStandards) {
        expandedStandards.forEach { code -> onStandardHowToOpened(code) }
    }

    LaunchedEffect(lesson.id, savedProgress?.moduleId) {
        if (!hydratedFromDb && savedProgress != null) {
            savedProgress.savedParam1?.let { param1 = it }
            savedProgress.savedParam2?.let { param2 = it }
            hydratedFromDb = true
        }
    }

    val axiomColors = LocalAxiomColors.current
    val miniLessonsByCode = remember(lesson.id, lesson.standardLessons) {
        lesson.standardLessons.associateBy { it.standardCode }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TierBadge(tier = lesson.tier, track = highSchoolTrack)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .semantics(mergeDescendants = true) {}
                                .testTag("lesson_standard_badge"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = lesson.standardBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (savedProgress != null && savedProgress.isOfflineAvailable) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(axiomColors.masteryContainer.copy(alpha = 0.7f))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                                    .semantics(mergeDescendants = true) {}
                                    .testTag("lesson_offline_badge"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = axiomColors.mastery,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (savedProgress.isCompleted) "Completed · Offline" else "Offline Ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = axiomColors.onMasteryContainer
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_lesson_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close lesson"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPreProblemBriefing) {
                        "PRE-PROBLEM BRIEFING · INTERACTIVE LESSON"
                    } else {
                        "INTERACTIVE LESSON"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Key Formula Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(16.dp)
                        .testTag("lesson_formula_banner")
                ) {
                    Text(
                        text = lesson.keyFormula,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Text-based explanation card
                EditorialCard(modifier = Modifier.testTag("lesson_explanation_card")) {
                    Text(
                        text = "Core Intuition",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lesson.intuition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "Real-world engineering application",
                            tint = axiomColors.streak,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lesson.engineeringNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                FormalTheoryCard(
                    axiomsAndTheorems = lesson.theorySpec.formalTheory
                )

                if (lesson.theorySpec.formalTheory.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                NctmPracticeCard(
                    nctmConceptBridge = lesson.theorySpec.nctmConceptBridge,
                    nctmRepresentations = lesson.theorySpec.nctmRepresentations,
                    nctmInquiryPrompts = lesson.theorySpec.nctmInquiryPrompts
                )

                if (lesson.theorySpec.nctmConceptBridge.isNotBlank() ||
                    lesson.theorySpec.nctmRepresentations.isNotEmpty() ||
                    lesson.theorySpec.nctmInquiryPrompts.isNotEmpty()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AmteProgressionAndMisconceptionsCard(
                    amteProgressionLink = lesson.theorySpec.amteProgressionLink,
                    amteMisconceptions = lesson.theorySpec.amteMisconceptions
                )

                if (lesson.theorySpec.amteProgressionLink.isNotBlank() ||
                    lesson.theorySpec.amteMisconceptions.isNotEmpty()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Standards Coverage Checklist with Expandable How-To & Real-World Lessons (No Quizzes)
                EditorialCard(modifier = Modifier.testTag("lesson_standards_checklist_card")) {
                    val topicItems = coverage?.topics
                    val totalStandards = lesson.standardTopics.size
                    val completedStandardCount = lesson.standardTopics.count { topic ->
                        val persistedDone = standardProgress[topic.code]?.isCompleted == true
                        val coveredInPractice = topicItems?.firstOrNull { it.topic.code == topic.code }?.isCovered == true
                        persistedDone || coveredInPractice
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STANDARDS COVERAGE CHECKLIST",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap any standard for how-to steps & real-world uses · Mastered via Daily & Practice (3/3)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$completedStandardCount/$totalStandards covered",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (completedStandardCount == totalStandards && totalStandards > 0) {
                                axiomColors.mastery
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.testTag("lesson_standards_progress_summary")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lesson.standardTopics.forEach { topic ->
                            val persisted = standardProgress[topic.code]
                            val isCheckedComplete = persisted?.isCompleted == true
                            val coverageItem = topicItems?.firstOrNull { it.topic.code == topic.code }
                            val isCoveredViaPractice = coverageItem?.isCovered == true && !isCheckedComplete
                            val masteryCount = when {
                                isCheckedComplete -> 3
                                persisted != null -> persisted.masteryCount.coerceIn(0, 3)
                                else -> 0
                            }

                            StandardMiniLessonCard(
                                standardCode = topic.code,
                                title = topic.title,
                                miniLesson = miniLessonsByCode[topic.code],
                                isExpanded = topic.code in expandedStandards,
                                masteryCount = masteryCount,
                                isCompleted = isCheckedComplete,
                                isCoveredViaPractice = isCoveredViaPractice,
                                onToggleExpand = {
                                    expandedStandards = if (topic.code in expandedStandards) {
                                        expandedStandards - topic.code
                                    } else {
                                        expandedStandards + topic.code
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Visual Example + Sliders
                InteractiveGraphCanvas(
                    visualType = lesson.visualType,
                    param1 = param1,
                    param2 = param2,
                    modifier = Modifier.testTag("lesson_visual_canvas")
                )

                Spacer(modifier = Modifier.height(12.dp))

                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "EXPLORE PARAMETERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                param1 = lesson.param1.defaultValue
                                param2 = lesson.param2.defaultValue
                                onSaveProgress(param1, param2, null, false)
                            },
                            modifier = Modifier.testTag("reset_visual_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset Visual")
                        }
                    }
                    ParameterSliderRow(
                        label = lesson.param1.label,
                        value = param1,
                        min = lesson.param1.min,
                        max = lesson.param1.max,
                        onValueChange = { param1 = it },
                        onValueChangeFinished = {
                            onSaveProgress(param1, param2, null, false)
                        },
                        testTag = "lesson_slider_1"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ParameterSliderRow(
                        label = lesson.param2.label,
                        value = param2,
                        min = lesson.param2.min,
                        max = lesson.param2.max,
                        onValueChange = { param2 = it },
                        onValueChangeFinished = {
                            onSaveProgress(param1, param2, null, false)
                        },
                        testTag = "lesson_slider_2"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Worked Example Card
                EditorialCard(modifier = Modifier.testTag("lesson_worked_example_card")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WORKED EXAMPLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lesson.workedExample.problem,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    lesson.workedExample.steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(axiomColors.masteryContainer.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = lesson.workedExample.conclusion,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = axiomColors.onMasteryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onCompleteLesson,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_lesson_button")
                ) {
                    Text(
                        text = "Done Reviewing · Go to Daily Problems"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ParameterSliderRow(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit = {},
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(Locale.US, "%.2f", value),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = min..max,
            modifier = Modifier.testTag(testTag)
        )
    }
}
