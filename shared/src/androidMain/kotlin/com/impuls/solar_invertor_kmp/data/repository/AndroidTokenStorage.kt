package com.impuls.solar_invertor_kmp.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import kotlinx.coroutines.flow.first

class AndroidTokenStorage(
    private val dataStore: DataStore<Preferences>
) : TokenStorage {

    override suspend fun saveTokenPair(tokenPair: TokenPair) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = tokenPair.accessToken
            preferences[REFRESH_TOKEN_KEY] = tokenPair.refreshToken
        }
    }

    override suspend fun getTokenPair(): TokenPair? {
        return try {
            val preferences = dataStore.data.first()
            val access = preferences[ACCESS_TOKEN_KEY]
            val refresh = preferences[REFRESH_TOKEN_KEY]
            if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
                TokenPair(access, refresh)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun clearTokenPair() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }

    override suspend fun saveSelectedDeviceId(deviceId: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_DEVICE_ID_KEY] = deviceId
        }
    }

    override suspend fun getSelectedDeviceId(): String? {
        return try {
            val preferences = dataStore.data.first()
            preferences[SELECTED_DEVICE_ID_KEY]
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveFcmPushToken(token: String) {
        dataStore.edit { preferences ->
            preferences[FCM_PUSH_TOKEN_KEY] = token
        }
    }

    override suspend fun getFcmPushToken(): String? {
        return try {
            val preferences = dataStore.data.first()
            preferences[FCM_PUSH_TOKEN_KEY]
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveSavedUserCredentials(email: String, password: String) {
        dataStore.edit { preferences ->
            preferences[SAVED_EMAIL_KEY] = email
            preferences[SAVED_PASSWORD_KEY] = password
        }
    }

    override suspend fun getSavedUserCredentials(): Pair<String, String>? {
        return try {
            val preferences = dataStore.data.first()
            val email = preferences[SAVED_EMAIL_KEY]
            val password = preferences[SAVED_PASSWORD_KEY]
            if (!email.isNullOrBlank() && !password.isNullOrBlank()) {
                Pair(email, password)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val SELECTED_DEVICE_ID_KEY = stringPreferencesKey("selected_device_id")
        private val FCM_PUSH_TOKEN_KEY = stringPreferencesKey("fcm_push_token")
        private val SAVED_EMAIL_KEY = stringPreferencesKey("saved_user_email")
        private val SAVED_PASSWORD_KEY = stringPreferencesKey("saved_user_password")
    }
}
