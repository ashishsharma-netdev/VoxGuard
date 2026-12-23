package com.voxguard.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.voxguardStore by preferencesDataStore(name = "voxguard_settings")

class SettingsStore(private val context: Context) {
    private val delayKey = intPreferencesKey("answer_delay_seconds")
    private val reminderKey = intPreferencesKey("reminder_interval_minutes")
    private val remindersKey = booleanPreferencesKey("reminders_enabled")

    val answerDelay = context.voxguardStore.data.map { it[delayKey] ?: 15 }
    val reminderInterval = context.voxguardStore.data.map { it[reminderKey] ?: 10 }
    val remindersEnabled = context.voxguardStore.data.map { it[remindersKey] ?: true }

    suspend fun setAnswerDelay(value: Int) {
        require(value in 10..30)
        context.voxguardStore.edit { it[delayKey] = value }
    }
    suspend fun setReminderInterval(value: Int) {
        require(value in 5..120)
        context.voxguardStore.edit { it[reminderKey] = value }
    }
    suspend fun setRemindersEnabled(value: Boolean) {
        context.voxguardStore.edit { it[remindersKey] = value }
    }
}
