package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.flow.Flow

interface TokenRepository {
    val tokenPairFlow: Flow<Result<TokenPair?, DataError.Local>>
    fun getCurrentTokenPair(): TokenPair?
    suspend fun saveTokenPair(tokenPair: TokenPair): Result<Unit, DataError.Local>
    suspend fun clearTokenPair(): Result<Unit, DataError.Local>

    suspend fun saveSelectedDeviceId(deviceId: String)
    suspend fun getSelectedDeviceId(): String?

    suspend fun saveFcmPushToken(token: String)
    suspend fun getFcmPushToken(): String?

    suspend fun saveSavedUserCredentials(email: String, password: String)
    suspend fun getSavedUserCredentials(): Pair<String, String>?
}
