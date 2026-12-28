package com.scrollsitter.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

const val DEFAULT_LIMIT = 50
const val DEFAULT_GOAL_MINUTES = 15

data class UserSettings(
    val onboarded: Boolean = false,
    /** Whether the user agreed to the accessibility disclosure. Nothing is counted before that. */
    val agreed: Boolean = false,
    val goal: String = "",
    val goalMinutes: Int = DEFAULT_GOAL_MINUTES,
    val dailyLimit: Int = DEFAULT_LIMIT,
)

private val Context.dataStore by preferencesDataStore("settings")

class SettingsStore(private val context: Context) {
    val settings: Flow<UserSettings> = context.dataStore.data.map {
        UserSettings(
            onboarded = it[ONBOARDED] ?: false,
            agreed = it[AGREED] ?: false,
            goal = it[GOAL].orEmpty(),
            goalMinutes = it[GOAL_MINUTES] ?: DEFAULT_GOAL_MINUTES,
            dailyLimit = it[DAILY_LIMIT] ?: DEFAULT_LIMIT,
        )
    }

    suspend fun setOnboarded() {
        context.dataStore.edit { it[ONBOARDED] = true }
    }

    suspend fun setAgreed() {
        context.dataStore.edit { it[AGREED] = true }
    }

    suspend fun setGoal(goal: String, minutes: Int) {
        context.dataStore.edit {
            it[GOAL] = goal
            it[GOAL_MINUTES] = minutes
        }
    }

    suspend fun setDailyLimit(limit: Int) {
        context.dataStore.edit { it[DAILY_LIMIT] = limit }
    }

    private companion object {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val AGREED = booleanPreferencesKey("agreed")
        val GOAL = stringPreferencesKey("goal")
        val GOAL_MINUTES = intPreferencesKey("goal_minutes")
        val DAILY_LIMIT = intPreferencesKey("daily_limit")
    }
}
