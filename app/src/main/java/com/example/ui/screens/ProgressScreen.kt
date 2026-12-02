package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryStage
import com.example.domain.packs.GradeChoice
import com.example.domain.packs.GradeChoiceState
import com.example.domain.packs.GradeOverview
import com.example.domain.packs.GradePackRegistry
import com.example.domain.packs.GradePacks
import com.example.domain.packs.ProgressOverviewBuilder
import com.example.domain.packs.StandardOverview
import com.example.domain.packs.UnitOverview
import com.example.domain.packs.fromCurriculum
import com.example.domain.stats.StatsSnapshot
import com.example.domain.stats.UnderstandingSplit
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.viewmodel.AxiomUiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * The Progress tab: one grade pack at a time (Grade 6 today), its units in teaching order with a
 * stage bar, procedure vs understanding accuracy and reviews due; each unit opens to its standards
 * and skills. Streak, recent activity and most-missed mistakes follow as secondary sections.
 * Which grades appear comes from the installed packs, never from a hard-coded list.
 */
@Composable
fun ProgressScreen(
    uiState: AxiomUiState,
    modifier: Modifier = Modifier,
    stats: StatsSnapshot? = null,
    registry: GradePackRegistry? = null,
    onOpenStats: () -> Unit = {},
    onOpenPlacement: () -> Unit = {},
    onOpenLesson: (String) -> Unit = {},
    /** Kept for callers of the previous screen; tier practice now lives on the Practice tab. */
    onPracticeTier: (com.example.domain.model.MathTier) -> Unit = {},
    understanding: UnderstandingSplit? = null
) {
    val packs = registry ?: remember(uiState.allPilotStandards) {
        GradePacks.registry.takeIf { it.packs.isNotEmpty() }
            ?: GradePackRegistry.fromCurriculum(MasteryCurriculum(1, "ui", "", "", "", uiState.allPilotStandards))
    }
    val progress = uiState.masteryProgressByCode
    val choices = remember(packs, progress) { ProgressOverviewBuilder.choices(packs, progress) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = choices.firstOrNull { it.pack.id == selectedId && it.state == GradeChoiceState.OPEN }
        ?: ProgressOverviewBuilder.defaultChoice(choices)
    val overview = remember(selected, progress, stats, uiState.todayEpochDay) {
        selected?.let { ProgressOverviewBuilder.build(packs, it.pack, progress, stats?.byStandard.orEmpty(), uiState.todayEpochDay) }
    }

    Box(modifier = modifier.fillMaxSize().testTag("progress_screen"), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Progress", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onOpenStats, modifier = Modifier.testTag("progress_open_stats")) { Text("Detailed stats") }
                TextButton(onClick = onOpenPlacement, modifier = Modifier.testTag("progress_open_placement")) { Text("Placement test") }
            }

            GradeSelector(choices, selected?.pack?.id) { selectedId = it }

            if (overview == null) {
                EditorialCard {
                    Text("Your grades will appear here once the lessons have loaded.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                GradeOverviewCard(overview)
                Text(
                    "Units",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                overview.units.forEach { unit ->
                    UnitCard(unit, uiState.todayEpochDay, onOpenLesson)
                }
            }

            Text(
                "Habits & mistakes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            StreakRow(stats?.currentStreak ?: uiState.currentStreak, stats?.bestStreak ?: uiState.bestStreak)
            ActivityChart(stats)
            MistakesCard(stats)
            (understanding ?: stats?.understanding)?.advice?.let { advice ->
                EditorialCard(modifier = Modifier.testTag("progress_advice")) {
                    Text(advice, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GradeSelector(choices: List<GradeChoice>, selectedId: String?, onSelect: (String) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("grade_selector")
    ) {
        choices.forEach { c ->
            val open = c.state == GradeChoiceState.OPEN
            FilterChip(
                selected = c.pack.id == selectedId,
                onClick = { if (open) onSelect(c.pack.id) },
                enabled = open,
                label = {
                    Column {
                        Text(c.label, style = MaterialTheme.typography.labelLarge)
                        if (c.note.isNotBlank()) Text(c.note, style = MaterialTheme.typography.labelSmall)
                    }
                },
                modifier = Modifier.testTag("grade_chip_${c.pack.id}")
            )
        }
    }
}

@Composable
private fun stageColor(stage: MasteryStage): Color {
    val c = LocalAxiomColors.current
    val scheme = MaterialTheme.colorScheme
    return when (stage) {
        MasteryStage.NOT_STARTED -> scheme.surfaceVariant
        MasteryStage.LEARNED -> scheme.primary.copy(alpha = 0.35f)
        MasteryStage.PRACTICED -> scheme.primary.copy(alpha = 0.75f)
        MasteryStage.MASTERED -> c.mastery.copy(alpha = 0.6f)
        MasteryStage.RETAINED -> c.mastery
    }
}

private fun stageLabel(stage: MasteryStage) = when (stage) {
    MasteryStage.NOT_STARTED -> "Not started"
    MasteryStage.LEARNED -> "Learned"
    MasteryStage.PRACTICED -> "Practiced"
    MasteryStage.MASTERED -> "Mastered"
    MasteryStage.RETAINED -> "Retained"
}

@Composable
private fun GradeOverviewCard(o: GradeOverview) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("grade_overview")
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(o.pack.manifest.title.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            if (o.pack.manifest.subtitle.isNotBlank()) Text(o.pack.manifest.subtitle, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val segments = MasteryStage.entries.reversed().map { it to o.count(it) }
                val colors = MasteryStage.entries.reversed().associateWith { stageColor(it) }
                val atLeastMastered = o.count(MasteryStage.MASTERED) + o.count(MasteryStage.RETAINED)
                val summary = "${o.pack.manifest.title}: $atLeastMastered of ${o.total} standards mastered. " +
                    MasteryStage.entries.joinToString(", ") { "${stageLabel(it)} ${o.count(it)}" }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(112.dp).testTag("grade_overview_ring").semantics { contentDescription = summary }
                ) {
                    Canvas(Modifier.size(112.dp)) {
                        val stroke = 14.dp.toPx()
                        val inset = stroke / 2
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        var start = -90f
                        val total = o.total.coerceAtLeast(1)
                        segments.forEach { (stage, n) ->
                            if (n == 0) return@forEach
                            val sweep = 360f * n / total
                            drawArc(colors.getValue(stage), start, sweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                            start += sweep
                        }
                        if (o.total == 0) drawArc(colors.getValue(MasteryStage.NOT_STARTED), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$atLeastMastered/${o.total}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("mastered", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    MasteryStage.entries.reversed().forEach { stage ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(stageColor(stage)))
                            Spacer(Modifier.width(6.dp))
                            Text("${stageLabel(stage)} · ${o.count(stage)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            o.unlock?.let { u ->
                Spacer(Modifier.height(14.dp))
                Column(Modifier.testTag("unlock_meter")) {
                    Text(
                        if (u.unlocked) "${u.nextTitle} unlocked" else "${u.nextTitle} unlock",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { if (u.required == 0) 0f else (u.mastered.toFloat() / u.required) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = LocalAxiomColors.current.mastery,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${u.mastered}/${u.required} mastered · ${u.retained} retained (need ${u.retainedNeeded})",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("unlock_meter_text")
                    )
                    Text(
                        "Master every standard and keep ${u.retainedNeeded} of them through their spaced reviews.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun StageBar(counts: Map<MasteryStage, Int>, total: Int, tag: String) {
    val description = MasteryStage.entries.joinToString(", ") { "${stageLabel(it)} ${counts[it] ?: 0}" }
    Row(
        Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).testTag(tag).semantics { contentDescription = description }
    ) {
        val safeTotal = total.coerceAtLeast(1)
        MasteryStage.entries.reversed().forEach { stage ->
            val n = counts[stage] ?: 0
            if (n > 0) Box(Modifier.weight(n.toFloat() / safeTotal).fillMaxSize().background(stageColor(stage)))
        }
    }
}

private fun pct(v: Float?): String = v?.let { "${(it * 100).toInt()}%" } ?: "—"

@Composable
private fun UnitCard(unit: UnitOverview, today: Long, onOpenLesson: (String) -> Unit) {
    var expanded by rememberSaveable(unit.number) { mutableStateOf(false) }
    val colors = LocalAxiomColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, colors.hairline, RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .animateContentSize()
            .testTag("unit_card_${unit.number}")
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp)
                .testTag("unit_expand_${unit.number}")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("UNIT ${unit.number}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(unit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                val mastered = unit.count(MasteryStage.MASTERED) + unit.count(MasteryStage.RETAINED)
                Text("$mastered/${unit.standards.size}", style = MaterialTheme.typography.labelLarge, color = colors.mastery)
                Text(if (expanded) "  ▲" else "  ▼", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(8.dp))
            StageBar(unit.counts, unit.standards.size, "unit_stage_bar_${unit.number}")
            Spacer(Modifier.height(8.dp))
            Row {
                Text(
                    "Procedure ${pct(unit.procedureAccuracy)} · Understanding ${pct(unit.understandingAccuracy)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).testTag("unit_accuracy_${unit.number}")
                )
                Text(
                    when (unit.reviewsDue) { 0 -> "No reviews due"; 1 -> "1 review due"; else -> "${unit.reviewsDue} reviews due" },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unit.reviewsDue > 0) colors.streak else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("unit_reviews_${unit.number}")
                )
            }
        }
        if (expanded) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                unit.standards.forEach { StandardRow(it, today, onOpenLesson) }
            }
        }
    }
}

// java.time needs Android 8; minSdk is 7.0, so dates use SimpleDateFormat.
private fun localDay(millis: Long): String = SimpleDateFormat("MMM d", Locale.US).format(java.util.Date(millis))

/** An epoch day (days since 1970-01-01, the app's calendar key) as "Dec 5". */
private fun epochDayText(day: Long): String =
    SimpleDateFormat("MMM d", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(java.util.Date(day * 86_400_000L))

private fun dayText(millis: Long?): String = millis?.let(::localDay) ?: "Not yet"

private fun reviewText(s: StandardOverview, today: Long): String {
    val next = s.nextReviewEpochDay ?: return if (s.stage.isAtLeast(MasteryStage.MASTERED)) "No review scheduled" else "Review after mastery"
    return when {
        next <= today -> "Review due now"
        next == today + 1 -> "Review tomorrow"
        else -> "Review " + epochDayText(next)
    }
}

@Composable
private fun StandardRow(s: StandardOverview, today: Long, onOpenLesson: (String) -> Unit) {
    val colors = LocalAxiomColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(12.dp)
            .testTag("standard_row_${s.standard.code}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.standard.code, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(
                stageLabel(s.stage),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(stageColor(s.stage).copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
                    .testTag("standard_stage_${s.standard.code}")
            )
        }
        Text(
            s.standard.clusterTitle.ifBlank { s.standard.officialWording },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "Last practiced ${dayText(s.lastPracticedMillis)} · ${reviewText(s, today)}",
            style = MaterialTheme.typography.bodySmall,
            color = if (s.reviewDue) colors.streak else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("standard_dates_${s.standard.code}")
        )
        Spacer(Modifier.height(6.dp))
        s.subSkills.forEach { k ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(k.skill.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (k.attempts == 0) "Not practiced yet" else "${k.correct}/${k.attempts} correct · last ${dayText(k.lastPracticedMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { onOpenLesson(k.skill.id) }, modifier = Modifier.testTag("go_to_lesson_${k.skill.id}")) {
                    Text("Go to lesson")
                }
            }
        }
    }
}

@Composable
private fun StreakRow(current: Int, best: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().testTag("progress_streak")) {
        EditorialCard(modifier = Modifier.weight(1f)) {
            Text("CURRENT STREAK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$current ${if (current == 1) "day" else "days"}", style = MaterialTheme.typography.titleLarge, color = LocalAxiomColors.current.streak)
        }
        EditorialCard(modifier = Modifier.weight(1f)) {
            Text("BEST STREAK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$best ${if (best == 1) "day" else "days"}", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ActivityChart(stats: StatsSnapshot?) {
    val days = stats?.days.orEmpty()
    EditorialCard(modifier = Modifier.testTag("progress_activity_chart")) {
        Text("Last 14 days", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        if (days.isEmpty() || days.all { it.answered == 0 }) {
            Text("No answers yet. Each day you practice shows up here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@EditorialCard
        }
        val max = days.maxOf { it.answered }.coerceAtLeast(1)
        val primary = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        val good = LocalAxiomColors.current.mastery
        val description = days.joinToString("; ") { "${epochDayText(it.epochDay)}: ${it.correct} of ${it.answered} correct" }
        Spacer(Modifier.height(8.dp))
        Canvas(Modifier.fillMaxWidth().height(72.dp).semantics { contentDescription = description }) {
            val slot = size.width / days.size
            val barW = slot * 0.6f
            days.forEachIndexed { i, d ->
                val x = i * slot + (slot - barW) / 2
                val h = size.height * d.answered / max
                val hc = size.height * d.correct / max
                drawRect(primary, Offset(x, size.height - h), Size(barW, h))
                drawRect(good, Offset(x, size.height - hc), Size(barW, hc))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "${stats!!.totalCorrect} of ${stats.totalAnswered} correct · green = correct, light = answered",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MistakesCard(stats: StatsSnapshot?) {
    val top = stats?.topMisconceptions.orEmpty()
    EditorialCard(modifier = Modifier.testTag("progress_mistakes")) {
        Text("Most-missed mistakes (30 days)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        if (top.isEmpty()) {
            Text("Nothing repeated yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            top.forEach { m ->
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Text(m.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text("×${m.count}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
