package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BrowseRegion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.frekansDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "frekans_settings"
)

data class AppSettings(
    val highQualityOnly: Boolean = false,
    val defaultRegion: BrowseRegion = BrowseRegion.TURKEY,
    val isRegistered: Boolean = false,
    val userEmail: String = "",
    val userName: String = ""
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val HIGH_QUALITY_ONLY = booleanPreferencesKey("high_quality_only")
        val DEFAULT_REGION = stringPreferencesKey("default_region")
        val IS_REGISTERED = booleanPreferencesKey("is_registered")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settings: Flow<AppSettings> = context.frekansDataStore.data.map { prefs ->
        val regionName = prefs[Keys.DEFAULT_REGION] ?: BrowseRegion.TURKEY.name
        val region = runCatching { BrowseRegion.valueOf(regionName) }.getOrDefault(BrowseRegion.TURKEY)
        AppSettings(
            highQualityOnly = prefs[Keys.HIGH_QUALITY_ONLY] ?: false,
            defaultRegion = region,
            isRegistered = prefs[Keys.IS_REGISTERED] ?: false,
            userEmail = prefs[Keys.USER_EMAIL].orEmpty(),
            userName = prefs[Keys.USER_NAME].orEmpty()
        )
    }

    suspend fun setHighQualityOnly(enabled: Boolean) {
        context.frekansDataStore.edit { prefs ->
            prefs[Keys.HIGH_QUALITY_ONLY] = enabled
        }
    }

    suspend fun setDefaultRegion(region: BrowseRegion) {
        context.frekansDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_REGION] = region.name
        }
    }

    suspend fun saveLocalAccount(email: String, displayName: String) {
        context.frekansDataStore.edit { prefs ->
            prefs[Keys.IS_REGISTERED] = true
            prefs[Keys.USER_EMAIL] = email.trim()
            prefs[Keys.USER_NAME] = displayName.trim()
        }
    }

    suspend fun signOutLocalAccount() {
        context.frekansDataStore.edit { prefs ->
            prefs[Keys.IS_REGISTERED] = false
            prefs[Keys.USER_EMAIL] = ""
            prefs[Keys.USER_NAME] = ""
        }
    }
}
