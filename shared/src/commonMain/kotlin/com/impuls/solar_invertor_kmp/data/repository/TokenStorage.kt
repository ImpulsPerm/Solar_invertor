package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair

interface TokenStorage {
    suspend fun saveTokenPair(tokenPair: TokenPair)
    suspend fun getTokenPair(): TokenPair?
    suspend fun clearTokenPair()

    suspend fun saveSelectedDeviceId(deviceId: String)
    suspend fun getSelectedDeviceId(): String?

    suspend fun saveFcmPushToken(token: String)
    suspend fun getFcmPushToken(): String?

    suspend fun saveSavedUserCredentials(email: String, password: String)
    suspend fun getSavedUserCredentials(): Pair<String, String>?
}
