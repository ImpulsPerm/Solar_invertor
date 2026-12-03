package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterNotificationSettingsDto
import com.impuls.solar_invertor_kmp.data.remote.dto.MeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.NotificationRuleSettingDto
import com.impuls.solar_invertor_kmp.data.remote.dto.NotificationSettingsUpdateRequest
import com.impuls.solar_invertor_kmp.domain.repository.InverterManagementRepository
import com.impuls.solar_invertor_kmp.domain.repository.NotificationSettingsRepository
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.decodeJwt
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

data class DevicesUiState(
    val isLoading: Boolean = false,
    val devices: List<InverterDeviceStatusDto> = emptyList(),
    val invertersConfigs: List<InverterConfigDto> = emptyList(),
    val isInvertersExpanded: Boolean = true,
    val isAdmin: Boolean = false,
    val isAddEditInverterDialogVisible: Boolean = false,
    val inverterToEdit: InverterConfigDto? = null,
    val inverterToDelete: InverterDeviceStatusDto? = null,
    val allMeteoDevices: List<MeteoDeviceDto> = emptyList(),
    val isMeteoLoading: Boolean = false,

    // Notification Settings
    val isNotificationSettingsOpen: Boolean = false,
    val selectedNotificationSettings: InverterNotificationSettingsDto? = null,
    val isNotificationSettingsLoading: Boolean = false,
    val notificationsByInverterId: Map<String, InverterNotificationSettingsDto> = emptyMap(),
)

sealed interface DevicesUiEvent {
    data class ShowError(val uiText: UiText) : DevicesUiEvent
    data class ShowMessage(val message: String) : DevicesUiEvent
    data class NavigateToHome(val deviceId: String) : DevicesUiEvent
}

sealed interface DevicesUiAction {
    data object OnRefresh : DevicesUiAction
    data object OnToggleInvertersExpand : DevicesUiAction
    data class OnSelectInverter(val deviceId: String) : DevicesUiAction
    data object OnAddInverterClick : DevicesUiAction
    data class OnEditInverterClick(val inverter: InverterConfigDto) : DevicesUiAction
    data object OnDismissAddEditDialog : DevicesUiAction
    data class OnSubmitAddInverter(val config: InverterConfigRequest) : DevicesUiAction
    data class OnSubmitUpdateInverter(val config: InverterConfigRequest) : DevicesUiAction
    data class OnDeleteInverterClick(val device: InverterDeviceStatusDto) : DevicesUiAction
    data object OnDismissDeleteConfirmation : DevicesUiAction
    data class OnConfirmDeleteInverter(val deviceId: String) : DevicesUiAction

    // Notification Settings Actions
    data class OnNotificationSettingsClick(val device: InverterDeviceStatusDto) : DevicesUiAction
    data class OnToggleNotificationRule(val ruleKey: String, val enabled: Boolean) : DevicesUiAction
    data class OnSubmitNotificationSettings(val inverterId: String) : DevicesUiAction
    data object OnDismissNotificationSettingsDialog : DevicesUiAction
}

class DevicesViewModel(
    private val solarMonitoringRepository: SolarMonitoringRepository,
    private val inverterManagementRepository: InverterManagementRepository,
    private val notificationSettingsRepository: NotificationSettingsRepository,
    private val tokenRepository: TokenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DevicesUiState())

    private val _eventFlow = MutableSharedFlow<DevicesUiEvent>()
    val eventFlow: SharedFlow<DevicesUiEvent> = _eventFlow.asSharedFlow()

    private var isInitialCheckPerformed = false

    val uiState = _uiState
        .onStart {
            checkUser()
            loadDevices()
            loadMeteoDevices()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DevicesUiState()
        )

    fun onAction(action: DevicesUiAction) {
        when (action) {
            DevicesUiAction.OnRefresh -> loadDevices()
            DevicesUiAction.OnToggleInvertersExpand -> {
                _uiState.update { it.copy(isInvertersExpanded = !it.isInvertersExpanded) }
            }
            is DevicesUiAction.OnSelectInverter -> {
                viewModelScope.launch {
                    tokenRepository.saveSelectedDeviceId(action.deviceId)
                }
            }
            DevicesUiAction.OnAddInverterClick -> {
                _uiState.update {
                    it.copy(
                        isAddEditInverterDialogVisible = true,
                        inverterToEdit = null
                    )
                }
            }
            is DevicesUiAction.OnEditInverterClick -> {
                _uiState.update {
                    it.copy(
                        isAddEditInverterDialogVisible = true,
                        inverterToEdit = action.inverter
                    )
                }
            }
            DevicesUiAction.OnDismissAddEditDialog -> {
                _uiState.update { it.copy(isAddEditInverterDialogVisible = false, inverterToEdit = null) }
            }
            is DevicesUiAction.OnSubmitAddInverter -> {
                addInverter(action.config)
            }
            is DevicesUiAction.OnSubmitUpdateInverter -> {
                updateInverter(action.config)
            }
            is DevicesUiAction.OnDeleteInverterClick -> {
                _uiState.update { it.copy(inverterToDelete = action.device) }
            }
            DevicesUiAction.OnDismissDeleteConfirmation -> {
                _uiState.update { it.copy(inverterToDelete = null) }
            }
            is DevicesUiAction.OnConfirmDeleteInverter -> {
                _uiState.update { it.copy(inverterToDelete = null) }
                deleteInverter(action.deviceId)
            }
            is DevicesUiAction.OnNotificationSettingsClick -> {
                loadNotificationSettings(action.device)
            }
            is DevicesUiAction.OnToggleNotificationRule -> {
                _uiState.update { state ->
                    val currentDto = state.selectedNotificationSettings ?: return@update state
                    val updatedRules = currentDto.rules.map { rule ->
                        if (rule.key == action.ruleKey) rule.copy(enabled = action.enabled) else rule
                    }
                    state.copy(selectedNotificationSettings = currentDto.copy(rules = updatedRules))
                }
            }
            is DevicesUiAction.OnSubmitNotificationSettings -> {
                submitNotificationSettings(action.inverterId)
            }
            DevicesUiAction.OnDismissNotificationSettingsDialog -> {
                _uiState.update { it.copy(isNotificationSettingsOpen = false, selectedNotificationSettings = null) }
            }
        }
    }

    fun loadDevices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val devicesJob = launch {
                when (val result = solarMonitoringRepository.getDevicesStatusList()) {
                    is Result.Success -> {
                        val devices = result.data
                        _uiState.update { it.copy(devices = devices) }

                        val savedDeviceId = tokenRepository.getSelectedDeviceId()
                        val isSavedDeviceValid = !savedDeviceId.isNullOrBlank() && devices.any { it.deviceId == savedDeviceId }

                        if (!isSavedDeviceValid) {
                            if (devices.isNotEmpty()) {
                                val fallbackDevice = devices.first()
                                tokenRepository.saveSelectedDeviceId(fallbackDevice.deviceId)
                            } else {
                                tokenRepository.saveSelectedDeviceId("")
                            }
                        }

                        if (devices.size == 1 && !isInitialCheckPerformed) {
                            isInitialCheckPerformed = true
                            _eventFlow.emit(DevicesUiEvent.NavigateToHome(devices.first().deviceId))
                        }
                    }
                    is Result.Error -> {
                        val uiText = result.error.asUiText()
                        _eventFlow.emit(DevicesUiEvent.ShowError(uiText))
                    }
                }
            }
            val configsJob = launch {
                when (val result = inverterManagementRepository.getAllInverters()) {
                    is Result.Success -> {
                        _uiState.update { it.copy(invertersConfigs = result.data) }
                    }
                    is Result.Error -> {
                        // ignore error if configs cannot be loaded
                    }
                }
            }
            val notificationsJob = launch {
                when (val result = notificationSettingsRepository.getNotificationSettings()) {
                    is Result.Success -> {
                        val map = result.data.associateBy { it.inverterId }
                        _uiState.update { it.copy(notificationsByInverterId = map) }
                    }
                    is Result.Error -> {
                        // ignore error
                    }
                }
            }
            devicesJob.join()
            configsJob.join()
            notificationsJob.join()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadNotificationSettings(device: InverterDeviceStatusDto) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isNotificationSettingsOpen = true,
                    isNotificationSettingsLoading = true,
                    selectedNotificationSettings = InverterNotificationSettingsDto(
                        inverterId = device.deviceId,
                        inverterName = device.name.ifBlank { "Инвертор ${device.deviceId}" },
                        enabled = true,
                        rules = emptyList()
                    )
                )
            }
            when (val res = notificationSettingsRepository.getNotificationSettings()) {
                is Result.Success -> {
                    val settingsItem = res.data.find { it.inverterId == device.deviceId }
                        ?: InverterNotificationSettingsDto(
                            inverterId = device.deviceId,
                            inverterName = device.name.ifBlank { "Инвертор ${device.deviceId}" },
                            enabled = true,
                            rules = listOf(
                                NotificationRuleSettingDto("grid_lost", "Отключение внешней сети", true),
                                NotificationRuleSettingDto("battery_low", "Низкий уровень заряда АКБ", true),
                                NotificationRuleSettingDto("generator_start", "Пуск генератора", true),
                                NotificationRuleSettingDto("alarm_critical", "Критический аларм / сбой", true)
                            )
                        )
                    _uiState.update {
                        it.copy(
                            selectedNotificationSettings = settingsItem,
                            isNotificationSettingsLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    val fallback = InverterNotificationSettingsDto(
                        inverterId = device.deviceId,
                        inverterName = device.name.ifBlank { "Инвертор ${device.deviceId}" },
                        enabled = true,
                        rules = listOf(
                            NotificationRuleSettingDto("grid_lost", "Отключение внешней сети", true),
                            NotificationRuleSettingDto("battery_low", "Низкий уровень заряда АКБ", true),
                            NotificationRuleSettingDto("generator_start", "Пуск генератора", true),
                            NotificationRuleSettingDto("alarm_critical", "Критический аларм / сбой", true)
                        )
                    )
                    _uiState.update {
                        it.copy(
                            selectedNotificationSettings = fallback,
                            isNotificationSettingsLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun submitNotificationSettings(inverterId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isNotificationSettingsLoading = true) }
            val currentSettings = _uiState.value.selectedNotificationSettings
            val rulesMap = currentSettings?.rules?.associate { it.key to it.enabled } ?: emptyMap()
            val req = NotificationSettingsUpdateRequest(rulesMap)

            when (val res = notificationSettingsRepository.updateInverterNotificationSettings(inverterId, req)) {
                is Result.Success -> {
                    _eventFlow.emit(DevicesUiEvent.ShowMessage("Настройки уведомлений сохранены"))
                    val updatedDto = res.data
                    _uiState.update {
                        val updatedMap = it.notificationsByInverterId.toMutableMap()
                        updatedMap[inverterId] = updatedDto
                        it.copy(
                            isNotificationSettingsOpen = false,
                            selectedNotificationSettings = null,
                            isNotificationSettingsLoading = false,
                            notificationsByInverterId = updatedMap
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isNotificationSettingsLoading = false) }
                    _eventFlow.emit(DevicesUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun loadMeteoDevices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isMeteoLoading = true) }
            when (val meteoResult = solarMonitoringRepository.getfetchAllMeteoDevices()) {
                is Result.Success -> {
                    _uiState.update { it.copy(allMeteoDevices = meteoResult.data, isMeteoLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(allMeteoDevices = emptyList(), isMeteoLoading = false) }
                }
            }
        }
    }

    private fun addInverter(config: InverterConfigRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isAddEditInverterDialogVisible = false, inverterToEdit = null) }
            when (val result = inverterManagementRepository.addInverter(config)) {
                is Result.Success -> {
                    loadDevices()
                }
                is Result.Error -> {
                    val uiText = result.error.asUiText()
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(DevicesUiEvent.ShowError(uiText))
                }
            }
        }
    }

    private fun updateInverter(config: InverterConfigRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isAddEditInverterDialogVisible = false, inverterToEdit = null) }
            when (val result = inverterManagementRepository.updateInverter(config)) {
                is Result.Success -> {
                    loadDevices()
                }
                is Result.Error -> {
                    val uiText = result.error.asUiText()
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(DevicesUiEvent.ShowError(uiText))
                }
            }
        }
    }

    private fun deleteInverter(deviceId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = inverterManagementRepository.deleteInverter(deviceId)) {
                is Result.Success -> {
                    loadDevices()
                }
                is Result.Error -> {
                    val uiText = result.error.asUiText()
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(DevicesUiEvent.ShowError(uiText))
                }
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
