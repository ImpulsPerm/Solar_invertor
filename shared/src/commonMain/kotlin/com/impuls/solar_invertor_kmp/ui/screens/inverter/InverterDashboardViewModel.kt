package com.impuls.solar_invertor_kmp.ui.screens.inverter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDashboardDto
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

data class InverterDashboardUiState(
    val isLoading: Boolean = false,
    val inverterId: String = "",
    val dashboardData: InverterDashboardDto? = null,
    val expandedSections: Set<String> = setOf("Basic Information", "Version Information", "Electricity Generation")
)

sealed interface InverterDashboardUiEvent {
    data class ShowError(val uiText: UiText) : InverterDashboardUiEvent
}

sealed interface InverterDashboardUiAction {
    data class ToggleSection(val sectionName: String) : InverterDashboardUiAction
    data object OnRefresh : InverterDashboardUiAction
}

class InverterDashboardViewModel(
    private val solarMonitoringRepository: SolarMonitoringRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val initialInverterId = try {
        savedStateHandle.toRoute<Screen.InverterDashboard>().deviceId
    } catch (_: Exception) {
        savedStateHandle.get<String>("deviceId") ?: ""
    }

    private val _uiState = MutableStateFlow(InverterDashboardUiState(inverterId = initialInverterId))
    val uiState = _uiState
        .onStart {
            if (initialInverterId.isNotEmpty()) {
                loadDashboard(initialInverterId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = InverterDashboardUiState(inverterId = initialInverterId)
        )

    private val _eventFlow = MutableSharedFlow<InverterDashboardUiEvent>()
    val eventFlow: SharedFlow<InverterDashboardUiEvent> = _eventFlow.asSharedFlow()

    fun onAction(action: InverterDashboardUiAction) {
        when (action) {
            is InverterDashboardUiAction.ToggleSection -> {
                _uiState.update { state ->
                    val currentExpanded = state.expandedSections.toMutableSet()
                    if (currentExpanded.contains(action.sectionName)) {
                        currentExpanded.remove(action.sectionName)
                    } else {
                        currentExpanded.add(action.sectionName)
                    }
                    state.copy(expandedSections = currentExpanded)
                }
            }
            InverterDashboardUiAction.OnRefresh -> {
                if (_uiState.value.inverterId.isNotEmpty()) {
                    loadDashboard(_uiState.value.inverterId)
                }
            }
        }
    }

    private fun loadDashboard(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = solarMonitoringRepository.getInverterDashboard(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, dashboardData = res.data) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(InverterDashboardUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }
}
