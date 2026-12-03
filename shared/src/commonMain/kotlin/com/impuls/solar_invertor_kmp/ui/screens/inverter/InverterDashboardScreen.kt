package com.impuls.solar_invertor_kmp.ui.screens.inverter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_retry
import solar_invertor_kmp.shared.generated.resources.dashboard_basic_info
import solar_invertor_kmp.shared.generated.resources.dashboard_battery
import solar_invertor_kmp.shared.generated.resources.dashboard_consumption
import solar_invertor_kmp.shared.generated.resources.dashboard_electricity_gen
import solar_invertor_kmp.shared.generated.resources.dashboard_generator
import solar_invertor_kmp.shared.generated.resources.dashboard_grid
import solar_invertor_kmp.shared.generated.resources.dashboard_loading
import solar_invertor_kmp.shared.generated.resources.dashboard_state
import solar_invertor_kmp.shared.generated.resources.dashboard_temperature
import solar_invertor_kmp.shared.generated.resources.dashboard_ups
import solar_invertor_kmp.shared.generated.resources.dashboard_version_info

@Composable
fun InverterDashboardScreen(
    onBack: () -> Unit,
    onHistoryClick: () -> Unit = {},
    viewModel: InverterDashboardViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(Res.string.btn_retry)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is InverterDashboardUiEvent.ShowError -> {
                    val message = when (val text = event.uiText) {
                        is UiText.DynamicString -> text.value
                        is UiText.Resource -> getString(text.resource)
                    }
                    val snackbarResult = snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = retryLabel,
                        duration = SnackbarDuration.Long
                    )
                    if (snackbarResult == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(InverterDashboardUiAction.OnRefresh)
                    }
                }
            }
        }
    }

    InverterDashboardScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onHistoryClick = onHistoryClick,
        onAction = viewModel::onAction
    )
}

@Composable
fun InverterDashboardScreenContent(
    uiState: InverterDashboardUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit,
    onAction: (InverterDashboardUiAction) -> Unit,
) {
    val electricityGenTitle = stringResource(Res.string.dashboard_electricity_gen)
    val basicInfoTitle = stringResource(Res.string.dashboard_basic_info)
    val versionInfoTitle = stringResource(Res.string.dashboard_version_info)
    val stateTitle = stringResource(Res.string.dashboard_state)
    val gridTitle = stringResource(Res.string.dashboard_grid)
    val consumptionTitle = stringResource(Res.string.dashboard_consumption)
    val batteryTitle = stringResource(Res.string.dashboard_battery)
    val generatorTitle = stringResource(Res.string.dashboard_generator)
    val temperatureTitle = stringResource(Res.string.dashboard_temperature)
    val upsTitle = stringResource(Res.string.dashboard_ups)

    val sections = remember(
        uiState.dashboardData,
        uiState.inverterId,
        electricityGenTitle,
        basicInfoTitle,
        versionInfoTitle,
        stateTitle,
        gridTitle,
        consumptionTitle,
        batteryTitle,
        generatorTitle,
        temperatureTitle,
        upsTitle
    ) {
        buildDashboardSections(
            dto = uiState.dashboardData,
            inverterId = uiState.inverterId,
            electricityGenTitle = electricityGenTitle,
            basicInfoTitle = basicInfoTitle,
            versionInfoTitle = versionInfoTitle,
            stateTitle = stateTitle,
            gridTitle = gridTitle,
            consumptionTitle = consumptionTitle,
            batteryTitle = batteryTitle,
            generatorTitle = generatorTitle,
            temperatureTitle = temperatureTitle,
            upsTitle = upsTitle
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopDashboardHeaderBar(
                inverterId = uiState.inverterId,
                onBack = onBack,
                onHistoryClick = onHistoryClick
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { onAction(InverterDashboardUiAction.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading && uiState.dashboardData == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LoadingBoxIllustration(modifier = Modifier.size(160.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(Res.string.dashboard_loading),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    items(sections, key = { it.title }) { section ->
                        val isExpanded = uiState.expandedSections.contains(section.title) ||
                                (uiState.expandedSections.contains("Electricity Generation") && section.title == electricityGenTitle) ||
                                (uiState.expandedSections.contains("Basic Information") && section.title == basicInfoTitle) ||
                                (uiState.expandedSections.contains("Version Information") && section.title == versionInfoTitle)

                        if (section.title == electricityGenTitle) {
                            ElectricityGenerationCard(
                                title = section.title,
                                dto = uiState.dashboardData,
                                isExpanded = isExpanded,
                                onToggle = { onAction(InverterDashboardUiAction.ToggleSection(section.title)) }
                            )
                        } else {
                            ExpandableDashboardCard(
                                section = section,
                                isExpanded = isExpanded,
                                onToggle = { onAction(InverterDashboardUiAction.ToggleSection(section.title)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun InverterDashboardScreenPreview() {
    AppTheme {
        InverterDashboardScreenContent(
            uiState = InverterDashboardUiState(
                inverterId = "2604031464",
                expandedSections = setOf("Основная информация", "Информация о версиях", "Выработка электроэнергии")
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onHistoryClick = {},
            onAction = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun InverterDashboardScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            InverterDashboardScreenContent(
                uiState = InverterDashboardUiState(
                    inverterId = "2604031464",
                    expandedSections = setOf("Основная информация", "Информация о версиях", "Выработка электроэнергии")
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onHistoryClick = {},
                onAction = {}
            )
        }
    }
}
