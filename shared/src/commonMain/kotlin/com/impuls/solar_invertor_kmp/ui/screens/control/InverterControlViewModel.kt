package com.impuls.solar_invertor_kmp.ui.screens.control

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlLogEntryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlSettingValueDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorAutoStartRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorForceRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterCurrentLimitCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterGridSellCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterPowerCommandDto
import com.impuls.solar_invertor_kmp.domain.repository.InverterControlRepository
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.ui.navigation.Screen
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import com.impuls.solar_invertor_kmp.ui.uikit.asUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ControlTab {
    SETTINGS,
    LOGS
}

sealed interface PendingControlCommand {
    data class ChargeCurrent(val amperes: Int) : PendingControlCommand
    data class DischargeCurrent(val amperes: Int) : PendingControlCommand
    data class GridSellPower(val maxWatts: Int) : PendingControlCommand
    data class GeneratorAutoStart(
        val startVoltage: Double? = null,
        val startSoc: Int? = null,
        val chargeCurrent: Int? = null,
        val chargeEnabled: Boolean? = null,
        val maxRunTimeHours: Double? = null,
    ) : PendingControlCommand
    data class GeneratorForce(val on: Boolean) : PendingControlCommand
    data class Power(val turnOn: Boolean) : PendingControlCommand
}

data class InverterControlUiState(
    val selectedTab: ControlTab = ControlTab.SETTINGS,
    val isLoading: Boolean = false,
    val isExecutingCommand: Boolean = false,

    // Sliders & settings
    val chargeCurrent: Int = 45,
    val chargeCurrentMin: Float = 0f,
    val chargeCurrentMax: Float = 185f,

    val dischargeCurrent: Int = 45,
    val dischargeCurrentMin: Float = 0f,
    val dischargeCurrentMax: Float = 185f,

    val gridSellPower: Int = 3000,
    val gridSellMin: Float = 0f,
    val gridSellMax: Float = 10000f,

    // Generator Auto-Start
    val genStartVoltage: Double = 51.0,
    val genStartVoltageMin: Float = 38f,
    val genStartVoltageMax: Float = 63f,

    val genStartSoc: Int = 60,
    val genStartSocMin: Float = 0f,
    val genStartSocMax: Float = 100f,

    val genChargeCurrent: Int = 30,
    val genChargeCurrentMin: Float = 0f,
    val genChargeCurrentMax: Float = 185f,

    val genChargeEnabled: Boolean = true,

    val genMaxRunTimeHours: Double = 8.0,
    val genMaxRunTimeMin: Float = 0.1f,
    val genMaxRunTimeMax: Float = 24f,

    // Generator Real-time Status
    val isGeneratorRunning: Boolean = false,
    val generatorPowerWatts: Int = 0,

    // Generator Force Start
    val genForceOn: Boolean = false,

    // Power
    val turnOn: Boolean = true,
    val isPowerControlDisabledOnServer: Boolean = true,

    // Command Log
    val commandLogs: List<ControlLogEntryDto> = emptyList(),

    val pendingCommand: PendingControlCommand? = null,

    // Dynamically supported settings from backend GET /settings (e.g., Deye vs SOFAR)
    val supportedSettings: Set<String> = emptySet(),
)

sealed interface InverterControlUiEvent {
    data class ShowError(val uiText: UiText) : InverterControlUiEvent
    data class ShowSuccess(val message: String) : InverterControlUiEvent
}

sealed interface InverterControlUiAction {
    data class SelectTab(val tab: ControlTab) : InverterControlUiAction
    data class SetChargeCurrent(val amperes: Int) : InverterControlUiAction
    data class SetDischargeCurrent(val amperes: Int) : InverterControlUiAction
    data class SetGridSellPower(val watts: Int) : InverterControlUiAction
    data class SetGenStartVoltage(val voltage: Double) : InverterControlUiAction
    data class SetGenStartSoc(val soc: Int) : InverterControlUiAction
    data class SetGenChargeCurrent(val amperes: Int) : InverterControlUiAction
    data class SetGenChargeEnabled(val enabled: Boolean) : InverterControlUiAction
    data class SetGenMaxRunTimeHours(val hours: Double) : InverterControlUiAction
    data class SetGenForceOn(val on: Boolean) : InverterControlUiAction
    data class SetTurnOn(val turnOn: Boolean) : InverterControlUiAction
    data class RequestApply(val command: PendingControlCommand) : InverterControlUiAction
    data object DismissDialog : InverterControlUiAction
    data object ConfirmExecute : InverterControlUiAction
    data object Refresh : InverterControlUiAction
}

class InverterControlViewModel(
    private val inverterControlRepository: InverterControlRepository,
    private val solarMonitoringRepository: SolarMonitoringRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val deviceId: String = try {
        savedStateHandle.toRoute<Screen.InverterControl>().deviceId
    } catch (_: Exception) {
        savedStateHandle["deviceId"] ?: "2604031464"
    }

    private val _uiState = MutableStateFlow(InverterControlUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<InverterControlUiEvent>()
    val eventFlow: SharedFlow<InverterControlUiEvent> = _eventFlow.asSharedFlow()

    init {
        loadData()
    }

    fun onAction(action: InverterControlUiAction) {
        when (action) {
            is InverterControlUiAction.SelectTab -> {
                _uiState.update { it.copy(selectedTab = action.tab) }
                if (action.tab == ControlTab.LOGS) {
                    loadLogs()
                }
            }
            is InverterControlUiAction.SetChargeCurrent -> {
                _uiState.update { it.copy(chargeCurrent = action.amperes) }
            }
            is InverterControlUiAction.SetDischargeCurrent -> {
                _uiState.update { it.copy(dischargeCurrent = action.amperes) }
            }
            is InverterControlUiAction.SetGridSellPower -> {
                _uiState.update { it.copy(gridSellPower = action.watts) }
            }
            is InverterControlUiAction.SetGenStartVoltage -> {
                _uiState.update { it.copy(genStartVoltage = action.voltage) }
            }
            is InverterControlUiAction.SetGenStartSoc -> {
                _uiState.update { it.copy(genStartSoc = action.soc) }
            }
            is InverterControlUiAction.SetGenChargeCurrent -> {
                _uiState.update { it.copy(genChargeCurrent = action.amperes) }
            }
            is InverterControlUiAction.SetGenChargeEnabled -> {
                _uiState.update { it.copy(genChargeEnabled = action.enabled) }
            }
            is InverterControlUiAction.SetGenMaxRunTimeHours -> {
                _uiState.update { it.copy(genMaxRunTimeHours = action.hours) }
            }
            is InverterControlUiAction.SetGenForceOn -> {
                _uiState.update { it.copy(genForceOn = action.on) }
            }
            is InverterControlUiAction.SetTurnOn -> {
                _uiState.update { it.copy(turnOn = action.turnOn) }
            }
            is InverterControlUiAction.RequestApply -> {
                _uiState.update { it.copy(pendingCommand = action.command) }
            }
            is InverterControlUiAction.DismissDialog -> {
                _uiState.update { it.copy(pendingCommand = null) }
            }
            is InverterControlUiAction.ConfirmExecute -> {
                val cmd = _uiState.value.pendingCommand
                _uiState.update { it.copy(pendingCommand = null) }
                if (cmd != null) {
                    executeCommand(cmd)
                }
            }
            InverterControlUiAction.Refresh -> {
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load real-time power flow status (to check generator relay & active power)
            when (val pfRes = solarMonitoringRepository.getPowerFlow(deviceId)) {
                is Result.Success -> {
                    val pf = pfRes.data
                    _uiState.update {
                        it.copy(
                            isGeneratorRunning = pf.generatorRelayOn || pf.generatorPowerWatts > 0,
                            generatorPowerWatts = pf.generatorPowerWatts
                        )
                    }
                }
                is Result.Error -> {}
            }
            
            // Load settings
            when (val res = inverterControlRepository.getSettings(deviceId)) {
                is Result.Success -> {
                    updateSettingsFromBackend(res.data)
                }
                is Result.Error -> {
                    _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                }
            }

            // Load logs
            loadLogs()

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadLogs() {
        viewModelScope.launch {
            when (val res = inverterControlRepository.getLog(deviceId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(commandLogs = res.data) }
                }
                is Result.Error -> {
                    // Fail silently for logs or emit error
                }
            }
        }
    }

    private fun updateSettingsFromBackend(settings: List<ControlSettingValueDto>) {
        val supportedKeys = settings.mapNotNull { it.setting }.toSet()
        _uiState.update { state ->
            var newState = state.copy(supportedSettings = supportedKeys)
            settings.forEach { item ->
                when (item.setting) {
                    "MAX_CHARGE_CURRENT" -> {
                        item.value?.let { v -> newState = newState.copy(chargeCurrent = v.toInt()) }
                        item.min?.let { min -> newState = newState.copy(chargeCurrentMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(chargeCurrentMax = max.toFloat()) }
                    }
                    "MAX_DISCHARGE_CURRENT" -> {
                        item.value?.let { v -> newState = newState.copy(dischargeCurrent = v.toInt()) }
                        item.min?.let { min -> newState = newState.copy(dischargeCurrentMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(dischargeCurrentMax = max.toFloat()) }
                    }
                    "GRID_SELL_LIMIT" -> {
                        item.value?.let { v -> newState = newState.copy(gridSellPower = v.toInt()) }
                        item.min?.let { min -> newState = newState.copy(gridSellMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(gridSellMax = max.toFloat()) }
                    }
                    "GEN_START_VOLTAGE" -> {
                        item.value?.let { v -> newState = newState.copy(genStartVoltage = v) }
                        item.min?.let { min -> newState = newState.copy(genStartVoltageMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(genStartVoltageMax = max.toFloat()) }
                    }
                    "GEN_START_SOC" -> {
                        item.value?.let { v -> newState = newState.copy(genStartSoc = v.toInt()) }
                        item.min?.let { min -> newState = newState.copy(genStartSocMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(genStartSocMax = max.toFloat()) }
                    }
                    "GEN_CHARGE_CURRENT" -> {
                        item.value?.let { v -> newState = newState.copy(genChargeCurrent = v.toInt()) }
                        item.min?.let { min -> newState = newState.copy(genChargeCurrentMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(genChargeCurrentMax = max.toFloat()) }
                    }
                    "GEN_CHARGE_ENABLE" -> {
                        item.value?.let { v -> newState = newState.copy(genChargeEnabled = v > 0) }
                    }
                    "GEN_MAX_RUN_TIME" -> {
                        item.value?.let { v -> newState = newState.copy(genMaxRunTimeHours = v) }
                        item.min?.let { min -> newState = newState.copy(genMaxRunTimeMin = min.toFloat()) }
                        item.max?.let { max -> newState = newState.copy(genMaxRunTimeMax = max.toFloat()) }
                    }
                    "GEN_FORCE_ON" -> {
                        item.value?.let { v -> newState = newState.copy(genForceOn = v > 0) }
                    }
                    "POWER" -> {
                        item.value?.let { v -> newState = newState.copy(turnOn = v > 0) }
                    }
                }
            }
            newState
        }
    }

    private fun executeCommand(command: PendingControlCommand) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExecutingCommand = true) }
            
            val resultStatusMessage: String? = when (command) {
                is PendingControlCommand.ChargeCurrent -> {
                    when (val res = inverterControlRepository.setChargeCurrent(deviceId, InverterCurrentLimitCommandDto(command.amperes))) {
                        is Result.Success -> res.data.status ?: "Ток заряда успешно изменен"
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
                is PendingControlCommand.DischargeCurrent -> {
                    when (val res = inverterControlRepository.setDischargeCurrent(deviceId, InverterCurrentLimitCommandDto(command.amperes))) {
                        is Result.Success -> res.data.status ?: "Ток разряда успешно изменен"
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
                is PendingControlCommand.GridSellPower -> {
                    when (val res = inverterControlRepository.setGridSellPower(deviceId, InverterGridSellCommandDto(command.maxWatts))) {
                        is Result.Success -> res.data.status ?: "Лимит продажи в сеть успешно изменен"
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
                is PendingControlCommand.GeneratorAutoStart -> {
                    val req = GeneratorAutoStartRequestDto(
                        startVoltage = command.startVoltage,
                        startSoc = command.startSoc,
                        chargeCurrent = command.chargeCurrent,
                        chargeEnabled = command.chargeEnabled,
                        maxRunTimeHours = command.maxRunTimeHours
                    )
                    when (val res = inverterControlRepository.setGeneratorAutoStart(deviceId, req)) {
                        is Result.Success -> {
                            val msgList = res.data.mapNotNull { it.status }
                            if (msgList.isNotEmpty()) msgList.joinToString("\n") else "Настройки автозапуска генератора применены"
                        }
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
                is PendingControlCommand.GeneratorForce -> {
                    when (val res = inverterControlRepository.forceGenerator(deviceId, GeneratorForceRequestDto(command.on))) {
                        is Result.Success -> res.data.status ?: if (command.on) "Принудительный пуск генератора отправлен" else "Принудительный пуск снят"
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
                is PendingControlCommand.Power -> {
                    when (val res = inverterControlRepository.controlPower(deviceId, InverterPowerCommandDto(command.turnOn))) {
                        is Result.Success -> res.data.status ?: "Команда питания отправлена"
                        is Result.Error -> {
                            _eventFlow.emit(InverterControlUiEvent.ShowError(res.error.asUiText()))
                            null
                        }
                    }
                }
            }

            _uiState.update { it.copy(isExecutingCommand = false) }

            if (resultStatusMessage != null) {
                _eventFlow.emit(InverterControlUiEvent.ShowSuccess(resultStatusMessage))
                // После применения команды обновляем настройки с бэкенда
                loadData()
            }
        }
    }
}
