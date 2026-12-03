package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import platform.Foundation.NSUserDefaults

class IosTokenStorage : TokenStorage {

    private val userDefaults = NSUserDefaults.standardUserDefaults

    override suspend fun saveTokenPair(tokenPair: TokenPair) {
        userDefaults.setObject(tokenPair.accessToken, forKey = KEY_ACCESS_TOKEN)
        userDefaults.setObject(tokenPair.refreshToken, forKey = KEY_REFRESH_TOKEN)
        userDefaults.synchronize()
    }

    override suspend fun getTokenPair(): TokenPair? {
        val access = userDefaults.stringForKey(KEY_ACCESS_TOKEN)
        val refresh = userDefaults.stringForKey(KEY_REFRESH_TOKEN)
        return if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
            TokenPair(accessToken = access, refreshToken = refresh)
        } else {
            null
        }
    }

    override suspend fun clearTokenPair() {
        userDefaults.removeObjectForKey(KEY_ACCESS_TOKEN)
        userDefaults.removeObjectForKey(KEY_REFRESH_TOKEN)
        userDefaults.synchronize()
    }

    override suspend fun saveSelectedDeviceId(deviceId: String) {
        userDefaults.setObject(deviceId, forKey = KEY_SELECTED_DEVICE)
        userDefaults.synchronize()
    }

    override suspend fun getSelectedDeviceId(): String? {
        return userDefaults.stringForKey(KEY_SELECTED_DEVICE)
    }

    override suspend fun saveFcmPushToken(token: String) {
        userDefaults.setObject(token, forKey = KEY_FCM_TOKEN)
        userDefaults.synchronize()
    }

    override suspend fun getFcmPushToken(): String? {
        return userDefaults.stringForKey(KEY_FCM_TOKEN)
    }

    override suspend fun saveSavedUserCredentials(email: String, password: String) {
        userDefaults.setObject(email, forKey = KEY_SAVED_EMAIL)
        userDefaults.setObject(password, forKey = KEY_SAVED_PASSWORD)
        userDefaults.synchronize()
    }

    override suspend fun getSavedUserCredentials(): Pair<String, String>? {
        val email = userDefaults.stringForKey(KEY_SAVED_EMAIL)
        val pass = userDefaults.stringForKey(KEY_SAVED_PASSWORD)
        return if (!email.isNullOrBlank() && !pass.isNullOrBlank()) {
            email to pass
        } else {
            null
        }
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_SELECTED_DEVICE = "selected_device_id"
        private const val KEY_FCM_TOKEN = "fcm_push_token"
        private const val KEY_SAVED_EMAIL = "saved_user_email"
        private const val KEY_SAVED_PASSWORD = "saved_user_password"
    }
}
