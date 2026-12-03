package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class TokenRepositoryImpl(
    private val tokenStorage: TokenStorage? = null,
) : TokenRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _tokenPair = MutableStateFlow<TokenPair?>(null)

    override val tokenPairFlow: Flow<Result<TokenPair?, DataError.Local>> =
        _tokenPair.map {
            println("store pairs $it")
            Result.Success(it)
        }

    init {
        if (tokenStorage != null) {
            scope.launch {
                try {
                    val pair = tokenStorage.getTokenPair()
                    println("init store pairs $pair")
                    if (pair != null) {
                        _tokenPair.value = pair
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun getCurrentTokenPair(): TokenPair? {
        return _tokenPair.value
    }

    override suspend fun saveTokenPair(tokenPair: TokenPair): Result<Unit, DataError.Local> {
        return try {
            _tokenPair.value = tokenPair
            tokenStorage?.saveTokenPair(tokenPair)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(DataError.Local.WRITE_ERROR)
        }
    }

    override suspend fun clearTokenPair(): Result<Unit, DataError.Local> {
        return try {
            _tokenPair.value = null
            tokenStorage?.clearTokenPair()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(DataError.Local.WRITE_ERROR)
        }
    }

    override suspend fun saveSelectedDeviceId(deviceId: String) {
        tokenStorage?.saveSelectedDeviceId(deviceId)
    }

    override suspend fun getSelectedDeviceId(): String? {
        return tokenStorage?.getSelectedDeviceId()
    }

    override suspend fun saveFcmPushToken(token: String) {
        tokenStorage?.saveFcmPushToken(token)
    }

    override suspend fun getFcmPushToken(): String? {
        return tokenStorage?.getFcmPushToken()
    }

    override suspend fun saveSavedUserCredentials(email: String, password: String) {
        tokenStorage?.saveSavedUserCredentials(email, password)
    }

    override suspend fun getSavedUserCredentials(): Pair<String, String>? {
        return tokenStorage?.getSavedUserCredentials()
    }
}
