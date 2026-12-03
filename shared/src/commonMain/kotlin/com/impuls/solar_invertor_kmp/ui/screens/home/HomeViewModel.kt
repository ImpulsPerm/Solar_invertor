package com.impuls.solar_invertor_kmp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingMeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingParamDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationManager
import com.impuls.solar_invertor_kmp.domain.repository.InverterManagementRepository
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.decodeJwt
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import com.impuls.solar_invertor_kmp.ui.uikit.asUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val isPowerFlowLoading: Boolean = false,
    val isSummaryLoading: Boolean = false,
    val selectedInverter: InverterConfigDto? = null,
    val powerFlow: PowerFlowDto? = null,
    val summaryDashboard: SolarSummaryDashboardDto? = null,
    val isAdmin: Boolean = false,
) {
    val showedMeteoParams: List<BindingMeteoDeviceDto> = powerFlow?.let { pf ->
        val boundMeteo = pf.bindingMeteoDeviceDtos
            ?.filter { it.inBinding }
            ?.map { device ->
                device.copy(bindingParamDtos = device.bindingParamDtos.filter { it.inBinding })
            }
            ?.filter { it.bindingParamDtos.isNotEmpty() }

        if (!boundMeteo.isNullOrEmpty()) {
            boundMeteo
        } else if (pf.weatherData != null) {
            val weather = pf.weatherData
            val params = listOf(
                BindingParamDto(
                    id = -1,
                    idDevice = -1,
                    idUnit = 2,
                    inBinding = true,
                    name = "DHT_T",
                    label = "Температура воздуха",
                    value = weather.temperature.toString(),
                    classIcon = "wi wi-thermometer"
                )
            )
            listOf(
                BindingMeteoDeviceDto(
                    id = -1,
                    inBinding = true,
                    key = "weather_info",
                    name = "Погода",
                    bindingParamDtos = params
                )
            )
        } else {
            emptyList()
        }
    } ?: emptyList()
}

sealed interface HomeUiEvent {
    data class ShowError(val uiText: UiText) : HomeUiEvent
}

sealed interface HomeUiAction {
    data object OnRetryClick : HomeUiAction
    data object OnRefreshPowerFlow : HomeUiAction
}

class HomeViewModel(
    private val inverterManagementRepository: InverterManagementRepository,
    private val solarMonitoringRepository: SolarMonitoringRepository,
    private val tokenRepository: TokenRepository,
    private val pushNotificationManager: PushNotificationManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    private val _eventFlow = MutableSharedFlow<HomeUiEvent>()
    val eventFlow: SharedFlow<HomeUiEvent> = _eventFlow.asSharedFlow()

    private var powerFlowJob: Job? = null

    val uiState = _uiState
        .onStart {
            checkUser()
            loadInverters()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeUiState()
        )

    init {
        viewModelScope.launch {
            pushNotificationManager.notifications.collect { event ->
                val selectedId = _uiState.value.selectedInverter?.deviceId
                if (!event.inverterId.isNullOrBlank()) {
                    if (event.inverterId == selectedId) {
                        loadInverterMonitoringData(selectedId)
                    } else {
                        loadInverters()
                    }
                }
            }
        }
    }

    fun onAction(action: HomeUiAction) {
        when (action) {
            HomeUiAction.OnRetryClick -> loadInverters()
            HomeUiAction.OnRefreshPowerFlow -> {
                _uiState.value.selectedInverter?.let {
                    loadInverterMonitoringData(it.deviceId)
                }
            }
        }
    }

    fun loadInverters() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val savedDeviceId = tokenRepository.getSelectedDeviceId()
            if (!savedDeviceId.isNullOrBlank()) {
                when (val result = inverterManagementRepository.getInverterById(savedDeviceId)) {
                    is Result.Success -> {
                        val config = result.data
                        _uiState.update { it.copy(isLoading = false, selectedInverter = config) }
                        loadInverterMonitoringData(config.deviceId)
                    }

                    is Result.Error -> {
                        tokenRepository.saveSelectedDeviceId("")
                        fallbackToAvailableInverter()
                    }
                }
            } else {
                fallbackToAvailableInverter()
            }
        }
    }

    private fun fallbackToAvailableInverter() {
        viewModelScope.launch {
            when (val allResult = inverterManagementRepository.getAllInverters()) {
                is Result.Success -> {
                    val firstInverter = allResult.data.firstOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedInverter = firstInverter
                        )
                    }
                    if (firstInverter != null) {
                        tokenRepository.saveSelectedDeviceId(firstInverter.deviceId)
                        loadInverterMonitoringData(firstInverter.deviceId)
                    } else {
                        tokenRepository.saveSelectedDeviceId("")
                        powerFlowJob?.cancel()
                        _uiState.update { it.copy(powerFlow = null, summaryDashboard = null) }
                    }
                }

                is Result.Error -> {
                    val uiText = allResult.error.asUiText()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedInverter = null
                        )
                    }
                    _eventFlow.emit(HomeUiEvent.ShowError(uiText))
                }
            }
        }
    }

    private fun loadInverterMonitoringData(deviceId: String) {
        powerFlowJob?.cancel()
        powerFlowJob = viewModelScope.launch {
            _uiState.update { it.copy(isPowerFlowLoading = true, isSummaryLoading = true) }

            launch {
                when (val result = solarMonitoringRepository.getPowerFlow(deviceId)) {
                    is Result.Success -> {
                        _uiState.update { it.copy(powerFlow = result.data) }
                    }

                    is Result.Error -> {
                        _uiState.update { it.copy(powerFlow = null) }
                        if (result.error == DataError.Network.FORBIDDEN || result.error == DataError.Network.NOT_FOUND) {
                            tokenRepository.saveSelectedDeviceId("")
                            fallbackToAvailableInverter()
                        }
                    }
                }
                _uiState.update { it.copy(isPowerFlowLoading = false) }
            }

            launch {
                solarMonitoringRepository.getPowerFlowStream(deviceId).collect { streamDto ->
                    _uiState.update { it.copy(powerFlow = streamDto, isPowerFlowLoading = false) }
                }
            }

            launch {
                when (val result = solarMonitoringRepository.getSummaryWidgets(deviceId)) {
                    is Result.Success -> {
                        _uiState.update { it.copy(summaryDashboard = result.data) }
                    }

                    is Result.Error -> {
                        _uiState.update { it.copy(summaryDashboard = null) }
                    }
                }
                _uiState.update { it.copy(isSummaryLoading = false) }
            }
        }
    }

    private fun checkUser() {
        viewModelScope.launch {
            val tokenPair = tokenRepository.getCurrentTokenPair()
            val accessToken = tokenPair?.accessToken
            val isAdmin = if (!accessToken.isNullOrBlank()) {
                decodeJwt(accessToken)?.isAdmin == true
            } else false

            _uiState.update { it.copy(isAdmin = isAdmin) }
        }
    }
}
