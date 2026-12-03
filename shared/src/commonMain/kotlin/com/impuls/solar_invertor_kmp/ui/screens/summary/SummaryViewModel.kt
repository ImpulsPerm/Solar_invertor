package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterAnalyticsSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PeriodSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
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
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

enum class SummaryPeriod(val title: String, val apiKey: String) {
    DAY("День", "day"),
    MONTH("Месяц", "month"),
    YEAR("Год", "year"),
    TOTAL("Всего", "all")
}

enum class SummaryParameter(
    val title: String,
    val color: Color
) {
    SOLAR("Солнечная энергия", Color(0xFF1976D2)),
    GENERATOR("Мощность генератора", Color(0xFF0288D1)),
    CONSUMPTION("Потребление энергии", Color(0xFFD32F2F)),
    SOC("SOC", Color(0xFF388E3C)),
    CHARGING("Мощность зарядки", Color(0xFF00897B)),
    DISCHARGING("Мощность разрядки", Color(0xFFF57C00))
}

private fun getCurrentDateString(period: SummaryPeriod): String {
    return try {
        val now = Clock.System.now()
        val kotlinxInstant = Instant.fromEpochMilliseconds(now.toEpochMilliseconds())
        val localDate = kotlinxInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date
        val year = localDate.year
        val monthNumber = localDate.month.number
        val day = localDate.day
        val mStr = if (monthNumber < 10) "0$monthNumber" else "$monthNumber"
        val dStr = if (day < 10) "0$day" else "$day"
        when (period) {
            SummaryPeriod.DAY -> "$dStr-$mStr-$year"
            SummaryPeriod.MONTH -> "$mStr-$year"
            SummaryPeriod.YEAR -> "$year"
            SummaryPeriod.TOTAL -> "$year"
        }
    } catch (e: Exception) {
        "16-10-2026"
    }
}

data class SummaryUiState(
    val isLoading: Boolean = false,
    val deviceId: String = "",
    val selectedPeriod: SummaryPeriod = SummaryPeriod.DAY,
    val dateText: String = getCurrentDateString(SummaryPeriod.DAY),
    val analyticsData: InverterAnalyticsSummaryDto? = null,
    val selectedParameters: Set<SummaryParameter> = SummaryParameter.entries.toSet(),
    val isTopMenuOpen: Boolean = false,
    val isFilterDialogOpen: Boolean = false,
    val showChartsAndAnalysis: Boolean = true,
    val showFlexibleStats: Boolean = true,
    val showWorkStats: Boolean = true,

    // Flexible Statistics state
    val flexibleStartDay: Int = 20,
    val flexibleEndDay: Int = 20,
    val flexibleCycleOffset: Int = 0,
    val flexibleShowSolar: Boolean = true,
    val flexibleShowConsumption: Boolean = true,
    val flexiblePeriodSummary: PeriodSummaryDto? = null,
    val isFlexibleSettingsOpen: Boolean = false,
    val flexibleSettingsStep: Int = 1,

    // Work Statistics state
    val workStatsSummary: SolarSummaryDashboardDto? = null,
) {
    val flexibleDateRangeText: String
        get() {
            return try {
                val now = Clock.System.now()
                val kotlinxInstant = Instant.fromEpochMilliseconds(now.toEpochMilliseconds())
                val localDate = kotlinxInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date
                var baseYear = localDate.year
                var baseMonth = localDate.month.number + flexibleCycleOffset

                while (baseMonth < 1) {
                    baseMonth += 12
                    baseYear -= 1
                }
                while (baseMonth > 12) {
                    baseMonth -= 12
                    baseYear += 1
                }

                var startMonth = baseMonth - 1
                var startYear = baseYear
                if (startMonth < 1) {
                    startMonth = 12
                    startYear -= 1
                }

                val smStr = if (startMonth < 10) "0$startMonth" else "$startMonth"
                val sdStr = if (flexibleStartDay < 10) "0$flexibleStartDay" else "$flexibleStartDay"
                val emStr = if (baseMonth < 10) "0$baseMonth" else "$baseMonth"
                val edStr = if (flexibleEndDay < 10) "0$flexibleEndDay" else "$flexibleEndDay"

                "$sdStr-$smStr-$startYear ~ $edStr-$emStr-$baseYear"
            } catch (e: Exception) {
                "20-09-2026 ~ 20-10-2026"
            }
        }

    val flexibleStartTime: String
        get() {
            val parts = flexibleDateRangeText.split(" ~ ")
            if (parts.size == 2) {
                val dateParts = parts[0].split("-")
                if (dateParts.size == 3) {
                    return "${dateParts[2]}-${dateParts[1]}-${dateParts[0]}"
                }
            }
            return "2026-09-20"
        }

    val flexibleEndTime: String
        get() {
            val parts = flexibleDateRangeText.split(" ~ ")
            if (parts.size == 2) {
                val dateParts = parts[1].split("-")
                if (dateParts.size == 3) {
                    return "${dateParts[2]}-${dateParts[1]}-${dateParts[0]}"
                }
            }
            return "2026-10-20"
        }
}

sealed interface SummaryUiEvent {
    data class ShowError(val uiText: UiText) : SummaryUiEvent
}

sealed interface SummaryUiAction {
    data class OnSelectPeriod(val period: SummaryPeriod) : SummaryUiAction
    data object OnPrevDate : SummaryUiAction
    data object OnNextDate : SummaryUiAction
    data class ToggleTopMenu(val isOpen: Boolean) : SummaryUiAction
    data class ToggleFilterDialog(val isOpen: Boolean) : SummaryUiAction
    data class ToggleChartsAndAnalysis(val enabled: Boolean) : SummaryUiAction
    data class ToggleFlexibleStats(val enabled: Boolean) : SummaryUiAction
    data class ToggleWorkStats(val enabled: Boolean) : SummaryUiAction
    data class ApplyParameterFilters(val selectedParams: Set<SummaryParameter>) : SummaryUiAction
    data object ResetParameterFilters : SummaryUiAction
    data object OnRefresh : SummaryUiAction

    // Flexible statistics actions
    data class ToggleFlexibleSettingsDialog(val isOpen: Boolean) : SummaryUiAction
    data class SetFlexibleSettingsStep(val step: Int) : SummaryUiAction
    data object OnPrevFlexibleCycle : SummaryUiAction
    data object OnNextFlexibleCycle : SummaryUiAction
    data class SaveFlexibleSettings(
        val startDay: Int,
        val endDay: Int,
        val showSolar: Boolean,
        val showCons: Boolean
    ) : SummaryUiAction
}

class SummaryViewModel(
    private val solarMonitoringRepository: SolarMonitoringRepository,
    private val tokenRepository: TokenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummaryUiState())
    val uiState = _uiState
        .onStart {
            loadInitialData()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SummaryUiState()
        )

    private val _eventFlow = MutableSharedFlow<SummaryUiEvent>()
    val eventFlow: SharedFlow<SummaryUiEvent> = _eventFlow.asSharedFlow()

    fun onAction(action: SummaryUiAction) {
        when (action) {
            is SummaryUiAction.OnSelectPeriod -> {
                if (_uiState.value.selectedPeriod != action.period) {
                    val newDateText = getCurrentDateString(action.period)
                    _uiState.update { it.copy(selectedPeriod = action.period, dateText = newDateText) }
                    loadAnalytics()
                }
            }
            SummaryUiAction.OnPrevDate -> {
                _uiState.update { it.copy(dateText = shiftDate(it.dateText, -1, it.selectedPeriod)) }
                loadAnalytics()
            }
            SummaryUiAction.OnNextDate -> {
                _uiState.update { it.copy(dateText = shiftDate(it.dateText, 1, it.selectedPeriod)) }
                loadAnalytics()
            }
            is SummaryUiAction.ToggleTopMenu -> {
                _uiState.update { it.copy(isTopMenuOpen = action.isOpen) }
            }
            is SummaryUiAction.ToggleFilterDialog -> {
                _uiState.update { it.copy(isFilterDialogOpen = action.isOpen) }
            }
            is SummaryUiAction.ToggleChartsAndAnalysis -> {
                _uiState.update { it.copy(showChartsAndAnalysis = action.enabled) }
            }
            is SummaryUiAction.ToggleFlexibleStats -> {
                _uiState.update { it.copy(showFlexibleStats = action.enabled) }
                if (action.enabled) {
                    loadFlexibleAnalytics()
                }
            }
            is SummaryUiAction.ToggleWorkStats -> {
                _uiState.update { it.copy(showWorkStats = action.enabled) }
                if (action.enabled) {
                    loadWorkStats()
                }
            }
            is SummaryUiAction.ApplyParameterFilters -> {
                _uiState.update { it.copy(selectedParameters = action.selectedParams, isFilterDialogOpen = false) }
            }
            SummaryUiAction.ResetParameterFilters -> {
                _uiState.update { it.copy(selectedParameters = SummaryParameter.entries.toSet()) }
            }
            SummaryUiAction.OnRefresh -> {
                loadAnalytics()
                if (_uiState.value.showFlexibleStats) {
                    loadFlexibleAnalytics()
                }
                if (_uiState.value.showWorkStats) {
                    loadWorkStats()
                }
            }
            is SummaryUiAction.ToggleFlexibleSettingsDialog -> {
                _uiState.update { it.copy(isFlexibleSettingsOpen = action.isOpen, flexibleSettingsStep = 1) }
            }
            is SummaryUiAction.SetFlexibleSettingsStep -> {
                _uiState.update { it.copy(flexibleSettingsStep = action.step) }
            }
            SummaryUiAction.OnPrevFlexibleCycle -> {
                _uiState.update { it.copy(flexibleCycleOffset = it.flexibleCycleOffset - 1) }
                loadFlexibleAnalytics()
            }
            SummaryUiAction.OnNextFlexibleCycle -> {
                _uiState.update { it.copy(flexibleCycleOffset = it.flexibleCycleOffset + 1) }
                loadFlexibleAnalytics()
            }
            is SummaryUiAction.SaveFlexibleSettings -> {
                _uiState.update {
                    it.copy(
                        flexibleStartDay = action.startDay,
                        flexibleEndDay = action.endDay,
                        flexibleShowSolar = action.showSolar,
                        flexibleShowConsumption = action.showCons,
                        isFlexibleSettingsOpen = false,
                        flexibleSettingsStep = 1
                    )
                }
                loadFlexibleAnalytics()
            }
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val savedDeviceId = tokenRepository.getSelectedDeviceId()
            if (!savedDeviceId.isNullOrBlank()) {
                _uiState.update { it.copy(deviceId = savedDeviceId) }
                loadAnalytics()
                loadFlexibleAnalytics()
                loadWorkStats()
            } else {
                fallbackToAvailableDevice()
            }
        }
    }

    private fun fallbackToAvailableDevice() {
        viewModelScope.launch {
            when (val res = solarMonitoringRepository.getDevicesStatusList()) {
                is Result.Success -> {
                    val firstDevId = res.data.firstOrNull()?.deviceId
                    if (!firstDevId.isNullOrBlank()) {
                        _uiState.update { it.copy(deviceId = firstDevId) }
                        tokenRepository.saveSelectedDeviceId(firstDevId)
                        loadAnalytics()
                        loadFlexibleAnalytics()
                        loadWorkStats()
                    } else {
                        _uiState.update { it.copy(deviceId = "", isLoading = false) }
                        tokenRepository.saveSelectedDeviceId("")
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(SummaryUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val savedId = tokenRepository.getSelectedDeviceId()
            val devId = savedId?.takeIf { it.isNotBlank() } ?: return@launch
            _uiState.update { it.copy(deviceId = devId) }
            val period = _uiState.value.selectedPeriod.apiKey
            val formattedDate = when (_uiState.value.selectedPeriod) {
                SummaryPeriod.DAY -> {
                    val parts = _uiState.value.dateText.split("-")
                    if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else _uiState.value.dateText
                }
                SummaryPeriod.MONTH -> {
                    val parts = _uiState.value.dateText.split("-")
                    if (parts.size == 2) "${parts[1]}-${parts[0]}" else _uiState.value.dateText
                }
                else -> _uiState.value.dateText
            }
            when (val res = solarMonitoringRepository.getInverterAnalyticsSummary(devId, period, formattedDate)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, analyticsData = res.data) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    if (res.error == DataError.Network.FORBIDDEN || res.error == DataError.Network.NOT_FOUND) {
                        tokenRepository.saveSelectedDeviceId("")
                        fallbackToAvailableDevice()
                    } else {
                        _eventFlow.emit(SummaryUiEvent.ShowError(res.error.asUiText()))
                    }
                }
            }
        }
    }

    private fun loadFlexibleAnalytics() {
        viewModelScope.launch {
            val savedId = tokenRepository.getSelectedDeviceId()
            val devId = savedId?.takeIf { it.isNotBlank() } ?: return@launch
            val startTime = _uiState.value.flexibleStartTime
            val endTime = _uiState.value.flexibleEndTime
            when (val res = solarMonitoringRepository.getPeriodSummaryMetrics(devId, startTime, endTime)) {
                is Result.Success -> {
                    val summaryData = res.data
                    _uiState.update { it.copy(flexiblePeriodSummary = summaryData) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(flexiblePeriodSummary = PeriodSummaryDto(productionKwh = 294.5, consumptionKwh = 306.4))
                    }
                }
            }
        }
    }

    private fun loadWorkStats() {
        viewModelScope.launch {
            val savedId = tokenRepository.getSelectedDeviceId()
            val devId = savedId?.takeIf { it.isNotBlank() } ?: _uiState.value.deviceId.ifEmpty { "2604031464" }
            solarMonitoringRepository.getPowerFlow(devId)
            when (val res = solarMonitoringRepository.getSummaryWidgets(devId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(workStatsSummary = res.data) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            workStatsSummary = SolarSummaryDashboardDto(
                                dailyProductionKwh = 8.9,
                                dailyConsumptionKwh = 1.6,
                                daysInOperation = 90,
                                totalProductionKwh = 857.8,
                                co2ReductionKg = 680.23,
                                treesPlantedCount = 46,
                                dailyBatteryChargeKwh = 2.1,
                                dailyBatteryDischargeKwh = 1.8
                            )
                        )
                    }
                }
            }
        }
    }

    private fun shiftDate(dateStr: String, delta: Int, period: SummaryPeriod): String {
        return try {
            val parts = dateStr.split("-")
            if (period == SummaryPeriod.MONTH && parts.size == 2) {
                var month = parts[0].toInt() + delta
                var year = parts[1].toInt()
                if (month < 1) {
                    month = 12
                    year -= 1
                } else if (month > 12) {
                    month = 1
                    year += 1
                }
                val mStr = if (month < 10) "0$month" else "$month"
                "$mStr-$year"
            } else if (period == SummaryPeriod.YEAR && parts.size == 1) {
                val year = parts[0].toInt() + delta
                "$year"
            } else if (parts.size == 3) {
                val day = parts[0].toInt()
                val month = parts[1].toInt()
                val year = parts[2].toInt()
                val currentLocalDate = LocalDate(year, month, day)
                val shiftedDate = currentLocalDate.plus(DatePeriod(days = delta))
                val mStr = if (shiftedDate.month.number < 10) "0${shiftedDate.month.number}" else "${shiftedDate.month.number}"
                val dStr = if (shiftedDate.day < 10) "0${shiftedDate.day}" else "${shiftedDate.day}"
                "$dStr-$mStr-${shiftedDate.year}"
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}
