package com.davidsimba.vintbeats.core.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore("onboarding")

@Singleton
class OnboardingPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore = context.onboardingDataStore

    val isComplete: Flow<Boolean> = dataStore.data.map { it[KEY_COMPLETE] ?: false }
    val userName: Flow<String> = dataStore.data.map { it[KEY_NAME] ?: "" }
    val photoUri: Flow<String?> = dataStore.data.map { it[KEY_PHOTO_URI] }
    /** Robot elegido como avatar ("bip", "bop" o "zip"). Si hay foto, la foto tiene prioridad. */
    val avatarRobot: Flow<String> = dataStore.data.map { it[KEY_AVATAR_ROBOT] ?: "bip" }
    val photoVersion: Flow<Long> = dataStore.data.map { it[KEY_PHOTO_VERSION] ?: 0L }
    val autoDownloadFavorites: Flow<Boolean> = dataStore.data.map { it[KEY_AUTO_DOWNLOAD_FAVORITES] ?: false }
    val styleId: Flow<String> = dataStore.data.map { it[KEY_STYLE_ID] ?: "vint" }

    val analyticsEnabled: Flow<Boolean> = dataStore.data.map { it[KEY_ANALYTICS_ENABLED] ?: false }
    val coverAsBackground: Flow<Boolean> = dataStore.data.map { it[KEY_COVER_AS_BACKGROUND] ?: false }

    suspend fun setComplete(complete: Boolean) {
        dataStore.edit { it[KEY_COMPLETE] = complete }
    }

    suspend fun setName(name: String) {
        dataStore.edit { it[KEY_NAME] = name }
    }

    suspend fun setPhotoUri(uri: String?) {
        dataStore.edit { prefs ->
            if (uri != null) prefs[KEY_PHOTO_URI] = uri
            else prefs.remove(KEY_PHOTO_URI)
            prefs[KEY_PHOTO_VERSION] = System.currentTimeMillis()
        }
    }

    suspend fun setAvatarRobot(id: String) {
        dataStore.edit { it[KEY_AVATAR_ROBOT] = id }
    }

    suspend fun setStyleId(id: String) {
        dataStore.edit { it[KEY_STYLE_ID] = id }
    }

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ANALYTICS_ENABLED] = enabled }
    }

    suspend fun setAutoDownloadFavorites(enabled: Boolean) {
        dataStore.edit { it[KEY_AUTO_DOWNLOAD_FAVORITES] = enabled }
    }

    suspend fun setCoverAsBackground(enabled: Boolean) {
        dataStore.edit { it[KEY_COVER_AS_BACKGROUND] = enabled }
    }

    companion object {
        private val KEY_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val KEY_NAME = stringPreferencesKey("user_name")
        private val KEY_PHOTO_URI = stringPreferencesKey("photo_uri")
        private val KEY_AVATAR_ROBOT = stringPreferencesKey("avatar_robot")
        private val KEY_PHOTO_VERSION = longPreferencesKey("photo_version")
        private val KEY_AUTO_DOWNLOAD_FAVORITES = booleanPreferencesKey("auto_download_favorites")
        private val KEY_STYLE_ID = stringPreferencesKey("style_id")
        private val KEY_ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
        private val KEY_COVER_AS_BACKGROUND = booleanPreferencesKey("cover_as_background")
    }
}
