package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kasir_sheet_prefs")

enum class AppThemePreset(val label: String, val tagline: String) {
    MINT_SEGAR("Segar Mint", "Hijau mint cerah & ramah mata"),
    SENJA_HANGAT("Hangat Kopi", "Krem hangat & terakota nyaman")
}

enum class AppDarkMode(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Mode Terang"),
    DARK("Mode Gelap")
}

data class StoreSettings(
    val storeName: String = "Toko Berkah",
    val storeSubtitle: String = "Kasir & Pencatatan Barang",
    val googleSheetUrl: String = "",
    val lastSyncMillis: Long = 0L,
    val themePreset: AppThemePreset = AppThemePreset.MINT_SEGAR,
    val darkMode: AppDarkMode = AppDarkMode.LIGHT,
    val offlineOnly: Boolean = false
)

class StorePreferences(private val context: Context) {
    private object Keys {
        val STORE_NAME = stringPreferencesKey("store_name")
        val STORE_SUBTITLE = stringPreferencesKey("store_subtitle")
        val GOOGLE_SHEET_URL = stringPreferencesKey("google_sheet_url")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val OFFLINE_ONLY = booleanPreferencesKey("offline_only")
    }

    val settingsFlow: Flow<StoreSettings> = context.dataStore.data.map { prefs ->
        val preset = prefs[Keys.THEME_PRESET]?.let { raw ->
            AppThemePreset.entries.firstOrNull { it.name == raw }
        } ?: AppThemePreset.MINT_SEGAR

        val dark = prefs[Keys.DARK_MODE]?.let { raw ->
            AppDarkMode.entries.firstOrNull { it.name == raw }
        } ?: AppDarkMode.LIGHT

        StoreSettings(
            storeName = prefs[Keys.STORE_NAME] ?: "Toko Berkah",
            storeSubtitle = prefs[Keys.STORE_SUBTITLE] ?: "Kasir & Pencatatan Barang",
            googleSheetUrl = prefs[Keys.GOOGLE_SHEET_URL] ?: "",
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
            themePreset = preset,
            darkMode = dark,
            offlineOnly = prefs[Keys.OFFLINE_ONLY] ?: false
        )
    }

    suspend fun updateStoreProfile(name: String, subtitle: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STORE_NAME] = name.trim().ifEmpty { "Toko Berkah" }
            prefs[Keys.STORE_SUBTITLE] = subtitle.trim().ifEmpty { "Kasir & Pencatatan Barang" }
        }
    }

    suspend fun updateGoogleSheetSync(url: String, syncedAt: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_SHEET_URL] = url.trim()
            prefs[Keys.LAST_SYNC_MILLIS] = syncedAt
        }
    }

    suspend fun updateThemePreset(preset: AppThemePreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.name
        }
    }

    suspend fun updateDarkMode(mode: AppDarkMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = mode.name
        }
    }

    suspend fun updateOfflineOnly(offlineOnly: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OFFLINE_ONLY] = offlineOnly
        }
    }
}
