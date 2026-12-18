package com.example.helloandroid_syakiraabigailalwahaby.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "catalog_preferences")

class SettingsDataStore(private val context: Context) {
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    private val SORT_ASCENDING_KEY = booleanPreferencesKey("sort_ascending")

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[DARK_MODE_KEY] ?: false }

    val isSortAscending: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[SORT_ASCENDING_KEY] ?: true }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DARK_MODE_KEY] = enabled }
    }

    suspend fun setSortAscending(ascending: Boolean) {
        context.dataStore.edit { prefs -> prefs[SORT_ASCENDING_KEY] = ascending }
    }
}