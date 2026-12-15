package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.erpSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sy_erp_settings"
)

const val DEFAULT_GAS_WEBAPP_URL =
    "https://script.google.com/macros/s/AKfycbz6pTDtjNqj8mViTmvjaXfl9_lSRqYs2spQOVSuSvLd3khYu0CeZQybMWmPgObnd5RB/exec"

data class ErpSettings(
    val gasWebAppUrl: String = DEFAULT_GAS_WEBAPP_URL,
    val autoSync: Boolean = true,
    val lastSyncedAt: String = "",
    val activeProjectId: String = "PRJ-001",
    val loggedInUserId: String = "",
    val themeMode: String = "light" // "light", "dark", "system"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val GAS_WEBAPP_URL = stringPreferencesKey("gas_webapp_url")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val LAST_SYNCED_AT = stringPreferencesKey("last_synced_at")
        val ACTIVE_PROJECT_ID = stringPreferencesKey("active_project_id")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<ErpSettings> = context.erpSettingsDataStore.data.map { prefs ->
        ErpSettings(
            gasWebAppUrl = prefs[Keys.GAS_WEBAPP_URL] ?: DEFAULT_GAS_WEBAPP_URL,
            autoSync = prefs[Keys.AUTO_SYNC] ?: true,
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: "",
            activeProjectId = prefs[Keys.ACTIVE_PROJECT_ID] ?: "PRJ-001",
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID] ?: "",
            themeMode = prefs[Keys.THEME_MODE] ?: "light"
        )
    }

    suspend fun saveGasWebAppUrl(url: String) {
        context.erpSettingsDataStore.edit { it[Keys.GAS_WEBAPP_URL] = url.trim() }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.erpSettingsDataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setLastSyncedAt(timestamp: String) {
        context.erpSettingsDataStore.edit { it[Keys.LAST_SYNCED_AT] = timestamp }
    }

    suspend fun setActiveProjectId(projectId: String) {
        context.erpSettingsDataStore.edit { it[Keys.ACTIVE_PROJECT_ID] = projectId }
    }

    suspend fun setLoggedInUserId(userId: String) {
        context.erpSettingsDataStore.edit { it[Keys.LOGGED_IN_USER_ID] = userId }
    }

    suspend fun setThemeMode(mode: String) {
        context.erpSettingsDataStore.edit { it[Keys.THEME_MODE] = mode }
    }
}
