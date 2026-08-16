package com.example.domain

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val PREF_AUDIO_LANG = stringPreferencesKey("pref_audio_language")

    val preferredAudioLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PREF_AUDIO_LANG] ?: "System Default"
    }

    suspend fun setPreferredAudioLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[PREF_AUDIO_LANG] = language
        }
    }
}
