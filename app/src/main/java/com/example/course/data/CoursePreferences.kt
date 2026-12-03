package com.example.course.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.courseStore: DataStore<Preferences> by preferencesDataStore(name = "course_prefs")

/**
 * Course settings kept apart from the legacy "axiom_prefs" store. [upgradeResolved] becomes true once the 8.0
 * upgrade question is settled: either there was no old progress, or the learner confirmed the safe reset.
 */
@Singleton
class CoursePreferences @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val UPGRADE_RESOLVED = booleanPreferencesKey("upgrade_8_0_resolved")
    }

    val upgradeResolved: Flow<Boolean> = context.courseStore.data.map { it[Keys.UPGRADE_RESOLVED] ?: false }

    suspend fun isUpgradeResolved(): Boolean = upgradeResolved.first()

    suspend fun setUpgradeResolved(value: Boolean) {
        context.courseStore.edit { it[Keys.UPGRADE_RESOLVED] = value }
    }

    /** Test helper: forget everything (as on a fresh install). */
    suspend fun clearForTests() {
        context.courseStore.edit { it.clear() }
    }
}
