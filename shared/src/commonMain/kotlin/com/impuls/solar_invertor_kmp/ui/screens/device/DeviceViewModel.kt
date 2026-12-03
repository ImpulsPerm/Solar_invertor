package com.impuls.solar_invertor_kmp.ui.screens.device

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.impuls.solar_invertor_kmp.data.remote.dto.HistoryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDetailsCardDto
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.decodeJwt
import com.impuls.solar_invertor_kmp.ui.navigation.Screen
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import com.impuls.solar_invertor_kmp.ui.uikit.asUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeviceUiState(
    val isLoading: Boolean = false,
    val deviceId: String = "",
    val dashboard: InverterDetailsCardDto? = null,
    val summary: SolarSummaryDashboardDto? = null,
    val analytics: HistoryDto? = null,
    val selectedPeriod: String = "day",
    val isAdmin: Boolean = false,
)

sealed interface DeviceUiEvent {
    data class ShowError(val uiText: UiText) : DeviceUiEvent
}

sealed interface DeviceUiAction {
    data class LoadData(val deviceId: String) : DeviceUiAction
    data class OnChangePeriod(val period: String) : DeviceUiAction
    data object OnRefresh : DeviceUiAction
}

class DeviceViewModel(
    private val solarMonitoringRepository: SolarMonitoringRepository,
    private val tokenRepository: TokenRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val deviceId = try {
        savedStateHandle.toRoute<Screen.DeviceDetails>().deviceId
    } catch (_: Exception) {
        savedStateHandle.get<String>("deviceId")
    }

    private val _uiState = MutableStateFlow(DeviceUiState())
    val uiState = _uiState
        .onStart {
            checkUser()
            deviceId?.let {
                loadAllDetails(deviceId)
                _uiState.update { it.copy(deviceId = deviceId) }
            }

        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DeviceUiState()
        )

    private val _eventFlow = MutableSharedFlow<DeviceUiEvent>()
    val eventFlow: SharedFlow<DeviceUiEvent> = _eventFlow.asSharedFlow()

    fun onAction(action: DeviceUiAction) {
        when (action) {
            is DeviceUiAction.LoadData -> {
                loadAllDetails(action.deviceId)
            }
            is DeviceUiAction.OnChangePeriod -> {
                _uiState.update { it.copy(selectedPeriod = action.period) }
                loadAnalytics(_uiState.value.deviceId)
            }
            DeviceUiAction.OnRefresh -> {
                loadAllDetails(_uiState.value.deviceId)
            }
        }
    }

    private fun loadAllDetails(deviceId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val detailsJob = launch {
                when (val res = solarMonitoringRepository.getInverterDetailsSummary(deviceId)) {
                    is Result.Success -> _uiState.update { it.copy(dashboard = res.data) }
                    is Result.Error -> {
                        val uiText = res.error.asUiText()
                        _eventFlow.emit(DeviceUiEvent.ShowError(uiText))
                    }
                }
            }

            val summaryJob = launch {
                when (val res = solarMonitoringRepository.getSummaryWidgets(deviceId)) {
                    is Result.Success -> _uiState.update { it.copy(summary = res.data) }
                    is Result.Error -> {
                        val uiText = res.error.asUiText()
                        _eventFlow.emit(DeviceUiEvent.ShowError(uiText))
                    }
                }
            }

            val analyticsJob = launch {
                loadAnalytics(deviceId)
            }

            detailsJob.join()
            summaryJob.join()
            analyticsJob.join()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadAnalytics(deviceId: String) {
        viewModelScope.launch {
            when (val res = solarMonitoringRepository.getInverterAnalytics(deviceId)) {
                is Result.Success -> _uiState.update { it.copy(analytics = res.data) }
                is Result.Error -> {
                    val uiText = res.error.asUiText()
                    _eventFlow.emit(DeviceUiEvent.ShowError(uiText))
                }
            }
        }
    }

    private fun checkUser () {
        viewModelScope.launch {
            tokenRepository.getCurrentTokenPair()?.let { pair->
                _uiState.update { it.copy(isAdmin = decodeJwt(pair.accessToken)?.isAdmin == true) }
            }
        }
    }
}
