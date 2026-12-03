package com.impuls.solar_invertor_kmp.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.FcmTokenRegisterRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.LoginRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.determinePushProvider
import com.impuls.solar_invertor_kmp.domain.repository.AuthRepository
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import com.impuls.solar_invertor_kmp.ui.uikit.asUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorText: UiText? = null,
    val isPasswordVisible: Boolean = false,
)

sealed interface LoginUiEvent {
    data object NavigateToMain : LoginUiEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val tokenRepository: TokenRepository,
    private val fcmRepository: FcmRepository,
    private val deviceInfoProvider: DeviceInfoProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<LoginUiEvent>()
    val eventFlow: SharedFlow<LoginUiEvent> = _eventFlow.asSharedFlow()

    init {
        loadSavedCredentials()
    }

    private fun loadSavedCredentials() {
        viewModelScope.launch {
            try {
                val credentials = tokenRepository.getSavedUserCredentials()
                if (credentials != null) {
                    _uiState.update {
                        it.copy(
                            email = credentials.first,
                            password = credentials.second
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, errorText = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, errorText = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun login() {
        val currentState = _uiState.value
        if (currentState.email.isBlank() || currentState.password.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorText = null) }
            when (val result = authRepository.login(LoginRequest(currentState.email, currentState.password))) {
                is Result.Success -> {
                    val saveResult = tokenRepository.saveTokenPair(result.data)
                    _uiState.update { it.copy(isLoading = false) }
                    if (saveResult is Result.Success) {
                        try {
                            tokenRepository.saveSavedUserCredentials(currentState.email, currentState.password)

                            val pushToken = tokenRepository.getFcmPushToken()
                            if (!pushToken.isNullOrBlank()) {
                                val pushProvider = determinePushProvider(pushToken, deviceInfoProvider.platform)
                                val a = fcmRepository.registerFcmToken(
                                    FcmTokenRegisterRequest(
                                        token = pushToken,
                                        provider = pushProvider,
                                        platform = deviceInfoProvider.platform,
                                        deviceId = deviceInfoProvider.deviceId,
                                        appVersion = deviceInfoProvider.appVersion,
                                        locale = deviceInfoProvider.locale
                                    )
                                )
                                when (a) {
                                    is Result.Error -> {
                                        println("result 1 fcm error ${a.error}")
                                    }
                                    is Result.Success -> {
                                        println("result 1 fcm success ${a.data}")
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        _eventFlow.emit(LoginUiEvent.NavigateToMain)
                    } else if (saveResult is Result.Error) {
                        val uiText = saveResult.error.asUiText()
                        _uiState.update { it.copy(errorText = uiText) }
                    }
                }
                is Result.Error -> {
                    val uiText = result.error.asUiText()
                    _uiState.update { it.copy(isLoading = false, errorText = uiText) }
                }
            }
        }
    }
}
