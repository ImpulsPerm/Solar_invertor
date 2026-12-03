package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import web.storage.localStorage

class WebTokenStorage : TokenStorage {

    override suspend fun saveTokenPair(tokenPair: TokenPair) {
        try {
            localStorage.setItem(ACCESS_TOKEN_KEY, tokenPair.accessToken)
            localStorage.setItem(REFRESH_TOKEN_KEY, tokenPair.refreshToken)
        } catch (_: Exception) {}
    }

    override suspend fun getTokenPair(): TokenPair? {
        return try {
            val access = localStorage.getItem(ACCESS_TOKEN_KEY)?.toString()
            val refresh = localStorage.getItem(REFRESH_TOKEN_KEY)?.toString()
            if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
                TokenPair(access, refresh)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun clearTokenPair() {
        try {
            localStorage.removeItem(ACCESS_TOKEN_KEY)
            localStorage.removeItem(REFRESH_TOKEN_KEY)
        } catch (_: Exception) {}
    }

    override suspend fun saveSelectedDeviceId(deviceId: String) {
        try {
            localStorage.setItem(SELECTED_DEVICE_ID_KEY, deviceId)
        } catch (_: Exception) {}
    }

    override suspend fun getSelectedDeviceId(): String? {
        return try {
            localStorage.getItem(SELECTED_DEVICE_ID_KEY)?.toString()
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveFcmPushToken(token: String) {}

    override suspend fun getFcmPushToken(): String? = null

    override suspend fun saveSavedUserCredentials(email: String, password: String) {
        try {
            localStorage.setItem(SAVED_EMAIL_KEY, email)
            localStorage.setItem(SAVED_PASSWORD_KEY, password)
        } catch (_: Exception) {}
    }

    override suspend fun getSavedUserCredentials(): Pair<String, String>? {
        return try {
            val email = localStorage.getItem(SAVED_EMAIL_KEY)?.toString()
            val password = localStorage.getItem(SAVED_PASSWORD_KEY)?.toString()
            if (!email.isNullOrBlank() && !password.isNullOrBlank()) {
                Pair(email, password)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val ACCESS_TOKEN_KEY = "access_token"
        private const val REFRESH_TOKEN_KEY = "refresh_token"
        private const val SELECTED_DEVICE_ID_KEY = "selected_device_id"
        private const val SAVED_EMAIL_KEY = "saved_user_email"
        private const val SAVED_PASSWORD_KEY = "saved_user_password"
    }
}
