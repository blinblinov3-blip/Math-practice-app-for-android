package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.HighSchoolTrack
import com.example.notifications.NotificationHelper
import com.example.ui.theme.LocalAxiomColors
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AxiomUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: AxiomUiState,
    onDismiss: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onSelectHighSchoolTrack: (HighSchoolTrack) -> Unit = {},
    onUpdateReminders: (Boolean, Int, Int) -> Unit,
    onSendTestReminder: () -> Unit,
    /** Opens the guarded, multi-step reset flow (never resets directly). */
    onOpenReset: () -> Unit,
    onOpenPlacement: () -> Unit = {},
    onOpenStats: () -> Unit = {}
) {
    val context = LocalContext.current
    val axiomColors = LocalAxiomColors.current
    var showDataSection by remember { mutableStateOf(false) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            onUpdateReminders(true, uiState.reminderHour, uiState.reminderMinute)
        } else {
            permissionMessage = "Notification permission was denied. Enable notifications in Android Settings."
            onUpdateReminders(false, uiState.reminderHour, uiState.reminderMinute)
        }
    }

    val testNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            onSendTestReminder()
        } else {
            permissionMessage = "Notification permission is required to preview notifications."
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Appearance / Dark Mode Selector
            Text(
                text = "APPEARANCE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = uiState.themeMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onThemeChange(mode) }
                            .padding(vertical = 12.dp)
                            .testTag("theme_mode_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Grades 9-11 Curriculum Track Selector
            Text(
                text = "GRADES 9–11 TRACK",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val trackOptions = listOf(
                    HighSchoolTrack.CCSSM_TRADITIONAL to Triple("CCSSM Sequence", "Alg I · Geom · Alg II", "settings_track_ccssm"),
                    HighSchoolTrack.IB_MATHEMATICS to Triple("IB Mathematics", "MYP 4–5 · DP AA", "settings_track_ib")
                )
                trackOptions.forEach { (track, meta) ->
                    val (label, subtitle, tag) = meta
                    val selected = uiState.highSchoolTrack == track
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else axiomColors.hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectHighSchoolTrack(track) }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag(tag),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Daily Push Reminders
            Text(
                text = "DAILY PUSH REMINDERS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Reminder Notification",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Scheduled offline at ${formatTime(uiState.reminderHour, uiState.reminderMinute)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.remindersEnabled,
                    onCheckedChange = { enable ->
                        if (enable) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateReminders(true, uiState.reminderHour, uiState.reminderMinute)
                            }
                        } else {
                            onUpdateReminders(false, uiState.reminderHour, uiState.reminderMinute)
                        }
                    },
                    modifier = Modifier.testTag("reminder_toggle")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Time presets for clean reliable scheduling
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    8 to 0,
                    9 to 0,
                    18 to 0,
                    20 to 30
                ).forEach { (h, m) ->
                    val isSelected = uiState.reminderHour == h && uiState.reminderMinute == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .clickable {
                                onUpdateReminders(uiState.remindersEnabled, h, m)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatTime(h, m),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !NotificationHelper.hasNotificationPermission(context)
                    ) {
                        testNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSendTestReminder()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("send_test_notification_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Test Reminder Notification")
            }

            if (permissionMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = permissionMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Offline confirmation pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(axiomColors.masteryContainer.copy(alpha = 0.65f))
                    .padding(12.dp)
                    .testTag("settings_offline_cache_banner"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.OfflinePin,
                    contentDescription = "Offline cache status",
                    tint = axiomColors.mastery
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Offline-ready curriculum & local progress storage enabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = axiomColors.onMasteryContainer
                    )
                    if (uiState.cachedLessonCount > 0 || uiState.cachedStandardCount > 0) {
                        Text(
                            text = "${uiState.cachedLessonCount} lessons · ${uiState.cachedStandardCount} standards cached locally in Room",
                            style = MaterialTheme.typography.labelSmall,
                            color = axiomColors.onMasteryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    onOpenPlacement()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_placement_test")
            ) {
                Text("Take the Grade 6 placement test")
            }
            OutlinedButton(
                onClick = {
                    onOpenStats()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().testTag("settings_stats")
            ) {
                Text("Progress & stats")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Destructive actions live in a collapsed section at the very bottom, away from common buttons.
            Spacer(modifier = Modifier.height(36.dp))
            HorizontalDivider()
            TextButton(
                onClick = { showDataSection = !showDataSection },
                modifier = Modifier.fillMaxWidth().testTag("settings_data_section_toggle")
            ) {
                Text(
                    if (showDataSection) "Data & advanced ▾" else "Data & advanced ▸",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showDataSection) {
                Text(
                    "Start over erases all of your progress. You will be asked three times before anything is erased.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenReset()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.align(Alignment.End).testTag("settings_start_over")
                ) {
                    Text("Start over (erase all progress)…")
                }
            }
        }
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
}
