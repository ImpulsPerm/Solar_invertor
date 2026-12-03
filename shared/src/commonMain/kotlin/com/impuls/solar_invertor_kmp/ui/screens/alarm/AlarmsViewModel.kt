package com.impuls.solar_invertor_kmp.ui.screens.alarm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.impuls.solar_invertor_kmp.data.remote.dto.AlarmResponseDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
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

enum class AlarmTab(val title: String, val apiKey: String) {
    REALTIME("Текущие", "current"),
    HISTORY("История", "history"),
    ALL("Все", "all")
}

enum class AlarmLevel(val title: String, val apiKey: String?) {
    ALL("Все уровни", "ALL"),
    ATTENTION("Внимание", "INFO"),
    WARNING("Предупреждение", "WARNING"),
    FAULT("Неисправность", "CRITICAL")
}

data class AlarmsUiState(
    val isLoading: Boolean = false,
    val deviceId: String = "",
    val devicesList: List<InverterDeviceStatusDto> = emptyList(),
    val selectedTab: AlarmTab = AlarmTab.REALTIME,
    val selectedLevel: AlarmLevel = AlarmLevel.ALL,
    val alarms: List<AlarmResponseDto> = emptyList(),
    val isLevelDropdownOpen: Boolean = false,
    val isDeviceDropdownOpen: Boolean = false,
)

sealed interface AlarmsUiEvent {
    data class ShowError(val uiText: UiText) : AlarmsUiEvent
}

sealed interface AlarmsUiAction {
    data class OnTabChanged(val tab: AlarmTab) : AlarmsUiAction
    data class OnLevelChanged(val level: AlarmLevel) : AlarmsUiAction
    data class OnDeviceChanged(val deviceId: String) : AlarmsUiAction
    data class ToggleLevelDropdown(val isOpen: Boolean) : AlarmsUiAction
    data class ToggleDeviceDropdown(val isOpen: Boolean) : AlarmsUiAction
    data object OnRefresh : AlarmsUiAction
}

class AlarmsViewModel(
    private val solarMonitoringRepository: SolarMonitoringRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val initialDeviceId = try {
        savedStateHandle.toRoute<Screen.Alarms>().deviceId
    } catch (_: Exception) {
        savedStateHandle.get<String>("deviceId") ?: ""
    }

    private val _uiState = MutableStateFlow(AlarmsUiState(deviceId = initialDeviceId))
    val uiState = _uiState
        .onStart {
            if (initialDeviceId.isNotEmpty()) {
                _uiState.update { it.copy(deviceId = initialDeviceId) }
            }
            loadAlarms()
            loadDevices()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AlarmsUiState(deviceId = initialDeviceId)
        )

    private val _eventFlow = MutableSharedFlow<AlarmsUiEvent>()
    val eventFlow: SharedFlow<AlarmsUiEvent> = _eventFlow.asSharedFlow()

    fun onAction(action: AlarmsUiAction) {
        when (action) {
            is AlarmsUiAction.OnTabChanged -> {
                if (_uiState.value.selectedTab != action.tab) {
                    _uiState.update { it.copy(selectedTab = action.tab) }
                    loadAlarms()
                }
            }
            is AlarmsUiAction.OnLevelChanged -> {
                if (_uiState.value.selectedLevel != action.level) {
                    _uiState.update { it.copy(selectedLevel = action.level, isLevelDropdownOpen = false) }
                    loadAlarms()
                }
            }
            is AlarmsUiAction.OnDeviceChanged -> {
                if (_uiState.value.deviceId != action.deviceId) {
                    _uiState.update { it.copy(deviceId = action.deviceId, isDeviceDropdownOpen = false) }
                    loadAlarms()
                }
            }
            is AlarmsUiAction.ToggleLevelDropdown -> {
                _uiState.update { it.copy(isLevelDropdownOpen = action.isOpen, isDeviceDropdownOpen = false) }
            }
            is AlarmsUiAction.ToggleDeviceDropdown -> {
                _uiState.update { it.copy(isDeviceDropdownOpen = action.isOpen, isLevelDropdownOpen = false) }
            }
            AlarmsUiAction.OnRefresh -> {
                loadAlarms()
                loadDevices()
            }
        }
    }

    private fun loadAlarms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            when (val res = solarMonitoringRepository.getAlarms(
                deviceId = state.deviceId,
                tab = state.selectedTab.apiKey,
                level = state.selectedLevel.apiKey
            )) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, alarms = res.data) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(AlarmsUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun loadDevices() {
        viewModelScope.launch {
            when (val res = solarMonitoringRepository.getDevicesStatusList()) {
                is Result.Success -> {
                    val devices = res.data
                    val previousDeviceId = _uiState.value.deviceId
                    val isCurrentDeviceValid = devices.any { it.deviceId == previousDeviceId }
                    val newDeviceId = if (isCurrentDeviceValid) {
                        previousDeviceId
                    } else {
                        devices.firstOrNull()?.deviceId ?: ""
                    }
                    _uiState.update { it.copy(devicesList = devices, deviceId = newDeviceId) }
                    if (newDeviceId != previousDeviceId && newDeviceId.isNotEmpty()) {
                        loadAlarms()
                    }
                }
                is Result.Error -> {}
            }
        }
    }
}
