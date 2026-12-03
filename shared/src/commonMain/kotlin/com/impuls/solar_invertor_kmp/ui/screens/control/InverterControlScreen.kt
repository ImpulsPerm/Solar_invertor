package com.impuls.solar_invertor_kmp.ui.screens.control

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlLogEntryDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.control_charge_current
import solar_invertor_kmp.shared.generated.resources.control_discharge_current
import solar_invertor_kmp.shared.generated.resources.control_grid_sell
import solar_invertor_kmp.shared.generated.resources.control_logs_empty
import solar_invertor_kmp.shared.generated.resources.unit_amperes
import solar_invertor_kmp.shared.generated.resources.unit_watts

@Composable
fun InverterControlScreen(
    onBack: () -> Unit,
    viewModel: InverterControlViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is InverterControlUiEvent.ShowError -> {
                    val message = when (val text = event.uiText) {
                        is UiText.DynamicString -> text.value
                        is UiText.Resource -> getString(text.resource)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Long
                    )
                }
                is InverterControlUiEvent.ShowSuccess -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    InverterControlScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onAction = viewModel::onAction
    )
}

@Composable
fun InverterControlScreenContent(
    uiState: InverterControlUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onAction: (InverterControlUiAction) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopControlHeaderBar(
                onBack = onBack,
                selectedTab = uiState.selectedTab,
                onTabSelected = { onAction(InverterControlUiAction.SelectTab(it)) }
            )
        }
    ) { padding ->
        val isPullRefreshing = uiState.isLoading && uiState.supportedSettings.isNotEmpty()
        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = { onAction(InverterControlUiAction.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.selectedTab == ControlTab.SETTINGS) {
                if (uiState.isLoading && uiState.supportedSettings.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    ControlSettingsContent(
                        uiState = uiState,
                        onAction = onAction
                    )
                }
            } else {
                ControlLogsContent(
                    logs = uiState.commandLogs
                )
            }
        }

        // Confirmation Dialog
        if (uiState.pendingCommand != null) {
            ConfirmationDialog(
                command = uiState.pendingCommand,
                onDismiss = { onAction(InverterControlUiAction.DismissDialog) },
                onConfirm = { onAction(InverterControlUiAction.ConfirmExecute) }
            )
        }
    }
}

@Composable
private fun ControlSettingsContent(
    uiState: InverterControlUiState,
    onAction: (InverterControlUiAction) -> Unit
) {
    val supported = uiState.supportedSettings
    val showAllFallback = supported.isEmpty()

    val showChargeCurrent = showAllFallback || supported.contains("MAX_CHARGE_CURRENT")
    val showDischargeCurrent = showAllFallback || supported.contains("MAX_DISCHARGE_CURRENT")
    val showGridSell = showAllFallback || supported.contains("GRID_SELL_LIMIT")
    val showGenAutoStart = showAllFallback || supported.contains("GEN_START_VOLTAGE") || supported.contains("GEN_START_SOC")
    val showGenForce = showAllFallback || supported.contains("GEN_FORCE_ON")
    val showPower = showAllFallback || supported.contains("POWER")

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Important Notice Card (Spans full width)
        item(span = { GridItemSpan(maxLineSpan) }) {
            ControlNoticeCard()
        }

        // Control Card 1: Charge Current
        if (showChargeCurrent) {
            item {
                ControlSliderCard(
                    title = stringResource(Res.string.control_charge_current),
                    value = uiState.chargeCurrent.toFloat(),
                    valueText = "${uiState.chargeCurrent} ${stringResource(Res.string.unit_amperes)}",
                    valueRange = uiState.chargeCurrentMin..uiState.chargeCurrentMax,
                    onValueChange = { onAction(InverterControlUiAction.SetChargeCurrent(it.toInt())) },
                    onApply = { onAction(InverterControlUiAction.RequestApply(PendingControlCommand.ChargeCurrent(uiState.chargeCurrent))) },
                    isExecuting = uiState.isExecutingCommand
                )
            }
        }

        // Control Card 2: Discharge Current
        if (showDischargeCurrent) {
            item {
                ControlSliderCard(
                    title = stringResource(Res.string.control_discharge_current),
                    value = uiState.dischargeCurrent.toFloat(),
                    valueText = "${uiState.dischargeCurrent} ${stringResource(Res.string.unit_amperes)}",
                    valueRange = uiState.dischargeCurrentMin..uiState.dischargeCurrentMax,
                    onValueChange = { onAction(InverterControlUiAction.SetDischargeCurrent(it.toInt())) },
                    onApply = { onAction(InverterControlUiAction.RequestApply(PendingControlCommand.DischargeCurrent(uiState.dischargeCurrent))) },
                    isExecuting = uiState.isExecutingCommand
                )
            }
        }

        // Control Card 3: Grid Sell Power
        if (showGridSell) {
            item {
                ControlSliderCard(
                    title = stringResource(Res.string.control_grid_sell),
                    value = uiState.gridSellPower.toFloat(),
                    valueText = "${uiState.gridSellPower} ${stringResource(Res.string.unit_watts)}",
                    valueRange = uiState.gridSellMin..uiState.gridSellMax,
                    onValueChange = { onAction(InverterControlUiAction.SetGridSellPower(it.toInt())) },
                    onApply = { onAction(InverterControlUiAction.RequestApply(PendingControlCommand.GridSellPower(uiState.gridSellPower))) },
                    isExecuting = uiState.isExecutingCommand
                )
            }
        }

        // Control Card 4: Generator Auto-Start Settings
        if (showGenAutoStart) {
            item {
                GeneratorAutoStartCard(
                    uiState = uiState,
                    onAction = onAction
                )
            }
        }

        // Control Card 5: Generator Force Run
        if (showGenForce) {
            item {
                GeneratorForceCard(
                    uiState = uiState,
                    onAction = onAction
                )
            }
        }

        // Control Card 6: Power Switch (Disabled on server)
        if (showPower) {
            item {
                InverterPowerCard(
                    uiState = uiState,
                    onAction = onAction
                )
            }
        }
    }
}

@Composable
private fun ControlLogsContent(
    logs: List<ControlLogEntryDto>
) {
    if (logs.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(Res.string.control_logs_empty), color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(logs) { log ->
                LogEntryCard(log = log)
            }
        }
    }
}

@Preview
@Composable
fun InverterControlScreenPreview() {
    AppTheme {
        InverterControlScreenContent(
            uiState = InverterControlUiState(
                chargeCurrent = 45,
                dischargeCurrent = 60,
                gridSellPower = 4000,
                turnOn = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onAction = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun InverterControlScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            InverterControlScreenContent(
                uiState = InverterControlUiState(
                    chargeCurrent = 45,
                    dischargeCurrent = 60,
                    gridSellPower = 4000,
                    turnOn = true
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onAction = {}
            )
        }
    }
}
