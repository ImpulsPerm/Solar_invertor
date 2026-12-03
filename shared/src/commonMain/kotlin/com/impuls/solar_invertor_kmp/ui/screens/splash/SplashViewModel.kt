package com.impuls.solar_invertor_kmp.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenRequest
import com.impuls.solar_invertor_kmp.domain.repository.AuthRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

sealed interface SplashState {
    data object Idle : SplashState
    data object NavigateToMain : SplashState
    data object NavigateToLogin : SplashState
}

class SplashViewModel(
    private val authRepository: AuthRepository,
    private val tokenRepository: TokenRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Idle)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkAuth()
    }

    private fun checkAuth() {
        viewModelScope.launch {
            delay(1000.milliseconds)
            val tokenPair = tokenRepository.getCurrentTokenPair()
            val accessToken = tokenPair?.accessToken
            val refreshToken = tokenPair?.refreshToken

            if (accessToken.isNullOrBlank()) {
                _state.value = SplashState.NavigateToLogin
                return@launch
            }

            if (!isJwtExpired(accessToken)) {
                // Токен доступа валиден
                _state.value = SplashState.NavigateToMain
            } else {
                // Токен доступа протух, пробуем обновить через refresh token
                if (refreshToken.isNullOrBlank()) {
                    tokenRepository.clearTokenPair()
                    _state.value = SplashState.NavigateToLogin
                    return@launch
                }

                when (val refreshResult = authRepository.refresh(TokenRequest(refreshToken))) {
                    is Result.Success -> {
                        tokenRepository.saveTokenPair(refreshResult.data)
                        _state.value = SplashState.NavigateToMain
                    }
                    is Result.Error -> {
                        tokenRepository.clearTokenPair()
                        _state.value = SplashState.NavigateToLogin
                    }
                }
            }
        }
    }

    private fun isJwtExpired(token: String): Boolean {
        try {
            val parts = token.split(".")
            if (parts.size < 2) return true
            val payloadJson = decodeJwtPart(parts[1]) ?: return true
            val expMatch = Regex(""""exp"\s*:\s*(\d+)""").find(payloadJson)
            if (expMatch != null) {
                val expEpochSeconds = expMatch.groupValues[1].toLong()
                val currentEpochSeconds = Clock.System.now().epochSeconds
                // Буфер в 10 секунд на случай задержки сети
                return currentEpochSeconds >= (expEpochSeconds - 10)
            }
        } catch (_: Exception) {
            return true
        }
        return true
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun decodeJwtPart(base64Url: String): String? {
        try {
            val base64 = base64Url.replace('-', '+').replace('_', '/')
            val padded = when (base64.length % 4) {
                2 -> "$base64=="
                3 -> "$base64="
                else -> base64
            }
            val decodedBytes = Base64.decode(padded)
            return decodedBytes.decodeToString()
        } catch (_: Exception) {
            return null
        }
    }
}
