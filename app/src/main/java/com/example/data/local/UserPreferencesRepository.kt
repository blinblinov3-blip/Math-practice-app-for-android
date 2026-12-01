package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.HighSchoolTrack
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "axiom_prefs")

data class UserPreferencesState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val currentTierLevel: Int = 1,
    val consecutiveCorrect: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedEpochDay: Long = -1L,
    val lastLessonKey: String = "",
    val highSchoolTrack: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
    val dailyBriefCollapsedEpochDay: Long = -1L,
    /** NONE (never offered), SKIPPED, or COMPLETED. */
    val placementStatus: String = PlacementStatus.NONE
)

object PlacementStatus {
    const val NONE = "NONE"
    const val SKIPPED = "SKIPPED"
    const val COMPLETED = "COMPLETED"
}

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val CURRENT_TIER_LEVEL = intPreferencesKey("current_tier_level")
        val CONSECUTIVE_CORRECT = intPreferencesKey("consecutive_correct")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_COMPLETED_EPOCH_DAY = longPreferencesKey("last_completed_epoch_day")
        val LAST_LESSON_KEY = stringPreferencesKey("last_lesson_key")
        val HIGH_SCHOOL_TRACK = stringPreferencesKey("high_school_track")
        val DAILY_BRIEF_COLLAPSED_EPOCH_DAY = longPreferencesKey("daily_brief_collapsed_epoch_day")
        val PLACEMENT_STATUS = stringPreferencesKey("placement_status")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM
        val trackStr = prefs[Keys.HIGH_SCHOOL_TRACK] ?: HighSchoolTrack.CCSSM_TRADITIONAL.name
        val highSchoolTrack = HighSchoolTrack.entries.firstOrNull { it.name == trackStr }
            ?: HighSchoolTrack.CCSSM_TRADITIONAL
        UserPreferencesState(
            themeMode = themeMode,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            currentTierLevel = prefs[Keys.CURRENT_TIER_LEVEL] ?: 1,
            consecutiveCorrect = prefs[Keys.CONSECUTIVE_CORRECT] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            lastCompletedEpochDay = prefs[Keys.LAST_COMPLETED_EPOCH_DAY] ?: -1L,
            lastLessonKey = prefs[Keys.LAST_LESSON_KEY] ?: "",
            highSchoolTrack = highSchoolTrack,
            dailyBriefCollapsedEpochDay = prefs[Keys.DAILY_BRIEF_COLLAPSED_EPOCH_DAY] ?: -1L,
            placementStatus = prefs[Keys.PLACEMENT_STATUS] ?: PlacementStatus.NONE
        )
    }

    suspend fun getSnapshot(): UserPreferencesState = preferencesFlow.first()

    suspend fun setPlacementStatus(status: String) {
        context.dataStore.edit { it[Keys.PLACEMENT_STATUS] = status }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHighSchoolTrack(track: HighSchoolTrack) {
        context.dataStore.edit { it[Keys.HIGH_SCHOOL_TRACK] = track.name }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDERS_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setCurrentTierLevel(level: Int) {
        context.dataStore.edit {
            it[Keys.CURRENT_TIER_LEVEL] = level
            it[Keys.CONSECUTIVE_CORRECT] = 0
        }
    }

    suspend fun updateConsecutiveCorrect(count: Int) {
        context.dataStore.edit { it[Keys.CONSECUTIVE_CORRECT] = count }
    }

    suspend fun updateStreak(current: Int, best: Int, lastCompletedDay: Long) {
        context.dataStore.edit {
            it[Keys.CURRENT_STREAK] = current
            it[Keys.BEST_STREAK] = best
            it[Keys.LAST_COMPLETED_EPOCH_DAY] = lastCompletedDay
        }
    }

    suspend fun markLessonShown(lessonKey: String) {
        context.dataStore.edit { it[Keys.LAST_LESSON_KEY] = lessonKey }
    }

    suspend fun setDailyBriefCollapsedEpochDay(epochDay: Long) {
        context.dataStore.edit { it[Keys.DAILY_BRIEF_COLLAPSED_EPOCH_DAY] = epochDay }
    }

    /**
     * Complete reset: removes every stored preference (tier, streaks, placement status, reminders,
     * high-school track, collapsed cards, last lesson) except the light/dark theme, which is a
     * display setting rather than learner data and avoids a jarring flash on restart.
     */
    suspend fun resetAllLearnerData() {
        context.dataStore.edit { prefs ->
            val theme = prefs[Keys.THEME_MODE]
            prefs.clear()
            if (theme != null) prefs[Keys.THEME_MODE] = theme
        }
    }

    suspend fun resetProgress() {
        context.dataStore.edit {
            it[Keys.CURRENT_TIER_LEVEL] = 1
            it[Keys.CONSECUTIVE_CORRECT] = 0
            it[Keys.CURRENT_STREAK] = 0
            it[Keys.BEST_STREAK] = 0
            it[Keys.LAST_COMPLETED_EPOCH_DAY] = -1L
            it[Keys.LAST_LESSON_KEY] = ""
            it[Keys.DAILY_BRIEF_COLLAPSED_EPOCH_DAY] = -1L
        }
    }
}
