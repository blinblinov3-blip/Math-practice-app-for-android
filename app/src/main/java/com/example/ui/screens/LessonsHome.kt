package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.mastery.LessonPlanner
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.ui.theme.LocalAxiomColors

enum class LessonsTab(val label: String) { THIS_UNIT("This Unit"), REVIEW("Review"), ALL_UNITS("All Units") }

/** Large, the only bold/colored element on the Lessons tab. */
@Composable
fun UpNextCard(pick: LessonPlanner.Pick, onStart: () -> Unit, onNotNow: (() -> Unit)?) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("up_next_card")
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("UP NEXT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                pick.skill.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("up_next_title")
            )
            Text(
                unitLine(pick.standard),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(pick.why, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("up_next_why"))
            Spacer(Modifier.height(12.dp))
            StepProgress(pick.stepsDone)
            Spacer(Modifier.height(6.dp))
            Text("About ${pick.minutes} min", style = MaterialTheme.typography.labelMedium, modifier = Modifier.testTag("up_next_minutes"))
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onStart, modifier = Modifier.testTag("up_next_start")) {
                    Text(if (pick.stepsDone == 0) "Start" else "Continue")
                }
                if (onNotNow != null) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onNotNow, modifier = Modifier.testTag("up_next_not_now")) { Text("Not now") }
                }
            }
        }
    }
}

private fun unitLine(s: MasteryStandard): String =
    (if (s.unit > 0) "Unit ${s.unit}" else s.clusterTitle) + (if (s.unitTitle.isNotBlank()) " · ${s.unitTitle}" else "") + " · ${s.code}"

@Composable
private fun StepProgress(done: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("up_next_steps")) {
        LessonPlanner.LessonStep.entries.forEachIndexed { i, step ->
            val complete = i < done
            Text(
                text = (if (complete) "✓ " else "") + step.label + if (i < 2) "  →" else "",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (complete) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

/** Compact, muted row for queue / tab lists. */
@Composable
fun QuietSkillRow(
    title: String,
    subtitle: String,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = LocalAxiomColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag(tag)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank()) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LessonsTabRow(selected: LessonsTab, onSelect: (LessonsTab) -> Unit) {
    PrimaryTabRow(selectedTabIndex = selected.ordinal, modifier = Modifier.testTag("lessons_tabs")) {
        LessonsTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                text = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                modifier = Modifier.testTag("lessons_tab_${tab.name.lowercase()}")
            )
        }
    }
}

/** Up Next + short queue + the This Unit / Review tab bodies. All Units is supplied by the caller. */
@Composable
fun LessonsHomeTop(
    plan: LessonPlanner.Plan,
    onOpenSubSkill: (String) -> Unit,
    onNotNow: (String) -> Unit
) {
    val up = plan.upNext
    if (up == null) {
        Text(
            "Nothing new to learn right now. Everything open is practiced; check Review or All Units.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("up_next_empty")
        )
        return
    }
    UpNextCard(
        pick = up,
        onStart = { onOpenSubSkill(up.skill.id) },
        onNotNow = if (plan.queue.isNotEmpty()) ({ onNotNow(up.skill.id) }) else null
    )
    if (plan.queue.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        Text("AFTER THAT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("up_next_queue")) {
            plan.queue.forEach { p ->
                QuietSkillRow(
                    title = p.skill.title,
                    subtitle = "${p.standard.code} · ${p.minutes} min",
                    tag = "queue_row_${p.skill.id}"
                ) { onOpenSubSkill(p.skill.id) }
            }
        }
    }
}

@Composable
fun ThisUnitTab(
    rows: List<Triple<MasteryStandard, MasterySubSkill, List<String>>>,
    stepsDone: (MasteryStandard, MasterySubSkill) -> Int,
    onOpenSubSkill: (String) -> Unit
) {
    if (rows.isEmpty()) {
        Text("No skills in this unit.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val s0 = rows.first().first
    Text(
        unitLine(s0).substringBeforeLast(" · "),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp).testTag("this_unit_title")
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("this_unit_list")) {
        rows.forEach { (s, k, buildsOn) ->
            val done = stepsDone(s, k)
            val status = when {
                buildsOn.isNotEmpty() -> "Builds on ${buildsOn.joinToString(", ")}"
                done >= 3 -> "Done"
                done > 0 -> "${LessonPlanner.LessonStep.entries[done - 1].label} done"
                else -> "Not started"
            }
            QuietSkillRow(
                title = (if (done >= 3) "✓ " else "") + k.title,
                subtitle = "${s.code} · $status",
                tag = "unit_row_${k.id}",
                enabled = buildsOn.isEmpty()
            ) { onOpenSubSkill(k.id) }
        }
    }
}

@Composable
fun ReviewTab(review: List<LessonPlanner.Pick>, onOpenSubSkill: (String) -> Unit) {
    if (review.isEmpty()) {
        Text(
            "Nothing to review right now. Lessons show up here when a review is due or you miss a skill or its rules more than once.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("review_empty")
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("review_list")) {
        review.forEach { p ->
            QuietSkillRow(title = p.skill.title, subtitle = "${p.standard.code} · ${p.why}", tag = "review_row_${p.skill.id}") {
                onOpenSubSkill(p.skill.id)
            }
        }
    }
}
