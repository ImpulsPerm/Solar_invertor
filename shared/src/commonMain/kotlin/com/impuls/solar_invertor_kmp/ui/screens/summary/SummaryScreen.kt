package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.impuls.solar_invertor_kmp.data.remote.dto.ChartPoint
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterAnalyticsSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PeriodCounters
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.unit_kwh

@Composable
fun SummaryScreen(
    viewModel: SummaryViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is SummaryUiEvent.ShowError -> {
                    val message = when (val text = event.uiText) {
                        is UiText.DynamicString -> text.value
                        is UiText.Resource -> getString(text.resource)
                    }
                    val snackbarResult = snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = "Повторить",
                        duration = SnackbarDuration.Long
                    )
                    if (snackbarResult == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(SummaryUiAction.OnRefresh)
                    }
                }
            }
        }
    }

    SummaryScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@Composable
fun SummaryScreenContent(
    uiState: SummaryUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (SummaryUiAction) -> Unit,
) {
    var highlightedIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopSummaryHeaderBar(
                onToggleTopMenu = { onAction(SummaryUiAction.ToggleTopMenu(!uiState.isTopMenuOpen)) },
                onOpenFilter = { onAction(SummaryUiAction.ToggleFilterDialog(true)) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onAction(SummaryUiAction.OnRefresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val isLandscape = maxWidth > maxHeight
                    val isWideScreen = maxWidth > 600.dp || isLandscape

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Period Segmented Tabs: [День] [Месяц] [Год] [Всего]
                        PeriodSegmentedTabs(
                            selectedPeriod = uiState.selectedPeriod,
                            onSelectPeriod = {
                                highlightedIndex = null
                                onAction(SummaryUiAction.OnSelectPeriod(it))
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Date Navigation Row (hidden for TOTAL period)
                        DateNavigationRow(
                            selectedPeriod = uiState.selectedPeriod,
                            dateText = uiState.dateText,
                            onPrevDate = {
                                highlightedIndex = null
                                onAction(SummaryUiAction.OnPrevDate)
                            },
                            onNextDate = {
                                highlightedIndex = null
                                onAction(SummaryUiAction.OnNextDate)
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Parameter Legend Values List
                        ParameterLegendList(
                            selectedPeriod = uiState.selectedPeriod,
                            selectedParameters = uiState.selectedParameters,
                            analyticsData = uiState.analyticsData,
                            highlightedIndex = highlightedIndex
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Analytics Chart Card
                        if (uiState.showChartsAndAnalysis) {
                            AnalyticsChartCard(
                                selectedPeriod = uiState.selectedPeriod,
                                selectedParameters = uiState.selectedParameters,
                                analyticsData = uiState.analyticsData,
                                highlightedIndex = highlightedIndex,
                                onHighlightIndexChange = { highlightedIndex = it }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Bottom Summary Cards
                        val periodProd = uiState.analyticsData?.periodCounters?.periodProductionKwh ?: 0.0
                        val periodCons = uiState.analyticsData?.periodCounters?.periodConsumptionKwh ?: 0.0

                        val (prodTitle, consTitle) = when (uiState.selectedPeriod) {
                            SummaryPeriod.MONTH -> "Выработка за месяц:" to "Потребление за месяц:"
                            SummaryPeriod.YEAR -> "Выработка за год:" to "Потребление за год:"
                            SummaryPeriod.TOTAL -> "Общий объем производства:" to "Общее потребление:"
                            else -> "Дневная выработка:" to "Суточное потребление:"
                        }

                        val unitKwh = stringResource(Res.string.unit_kwh)

                        if (isWideScreen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    SummaryMetricCard(
                                        icon = SolarIcon,
                                        iconTint = MaterialTheme.colorScheme.primary,
                                        title = prodTitle,
                                        value = "$periodProd $unitKwh"
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    SummaryMetricCard(
                                        icon = LightbulbIcon,
                                        iconTint = Color(0xFFE53935),
                                        title = consTitle,
                                        value = "$periodCons $unitKwh"
                                    )
                                }
                            }
                        } else {
                            SummaryMetricCard(
                                icon = SolarIcon,
                                iconTint = MaterialTheme.colorScheme.primary,
                                title = prodTitle,
                                value = "$periodProd $unitKwh"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            SummaryMetricCard(
                                icon = LightbulbIcon,
                                iconTint = Color(0xFFE53935),
                                title = consTitle,
                                value = "$periodCons $unitKwh"
                            )
                        }

                        // Flexible Statistics Section
                        if (uiState.showFlexibleStats) {
                            Spacer(modifier = Modifier.height(24.dp))
                            FlexibleStatisticsCard(
                                uiState = uiState,
                                onAction = onAction
                            )
                        }

                        // Work Statistics Section
                        if (uiState.showWorkStats) {
                            Spacer(modifier = Modifier.height(24.dp))
                            WorkStatisticsCard(
                                summary = uiState.workStatsSummary
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Top-right Popup Menu overlay
            if (uiState.isTopMenuOpen) {
                val density = LocalDensity.current
                val offsetX = with(density) { (-16).dp.roundToPx() }
                val offsetY = with(density) { 4.dp.roundToPx() }

                Popup(
                    alignment = Alignment.TopEnd,
                    offset = IntOffset(x = offsetX, y = offsetY),
                    onDismissRequest = { onAction(SummaryUiAction.ToggleTopMenu(false)) },
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    )
                ) {
                    TopMenuPopup(
                        uiState = uiState,
                        onAction = onAction
                    )
                }
            }
        }

        // Parameter selection Dialog ("Выбор параметров")
        if (uiState.isFilterDialogOpen) {
            ParameterFilterDialog(
                selectedParameters = uiState.selectedParameters,
                onDismiss = { onAction(SummaryUiAction.ToggleFilterDialog(false)) },
                onConfirm = { onAction(SummaryUiAction.ApplyParameterFilters(it)) },
                onReset = { onAction(SummaryUiAction.ResetParameterFilters) }
            )
        }

        // Flexible Statistics Settings BottomSheet / Dialog
        if (uiState.isFlexibleSettingsOpen) {
            FlexibleSettingsBottomSheet(
                uiState = uiState,
                onDismiss = { onAction(SummaryUiAction.ToggleFlexibleSettingsDialog(false)) },
                onSetStep = { step -> onAction(SummaryUiAction.SetFlexibleSettingsStep(step)) },
                onSave = { startDay, endDay, showSolar, showCons ->
                    onAction(SummaryUiAction.SaveFlexibleSettings(startDay, endDay, showSolar, showCons))
                }
            )
        }
    }
}

@Preview
@Composable
fun SummaryScreenPreview() {
    AppTheme {
        SummaryScreenContent(
            uiState = SummaryUiState(
                dateText = "10-2026",
                selectedPeriod = SummaryPeriod.MONTH
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun SummaryScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            SummaryScreenContent(
                uiState = SummaryUiState(
                    dateText = "10-2026",
                    selectedPeriod = SummaryPeriod.MONTH
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onAction = {}
            )
        }
    }
}

@Preview
@Composable
fun SummaryScreenYearPreview() {
    AppTheme {
        SummaryScreenContent(
            uiState = SummaryUiState(
                dateText = "2026",
                selectedPeriod = SummaryPeriod.YEAR,
                analyticsData = InverterAnalyticsSummaryDto(
                    periodCounters = PeriodCounters(
                        periodProductionKwh = 1611241.0,
                        periodConsumptionKwh = 1655542.0
                    ),
                    chartPoints = listOf(
                        ChartPoint(
                            label = "Октябрь",
                            pvPowerWatts = 1611241,
                            generatorPowerWatts = 0,
                            homeLoadPowerWatts = 1655542,
                            batterySocPercent = 70,
                            batteryChargePowerWatts = 736901,
                            batteryDischargePowerWatts = 802595
                        )
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview
@Composable
fun SummaryScreenTotalPreview() {
    AppTheme {
        SummaryScreenContent(
            uiState = SummaryUiState(
                dateText = "Total",
                selectedPeriod = SummaryPeriod.TOTAL,
                analyticsData = InverterAnalyticsSummaryDto(
                    periodCounters = PeriodCounters(
                        periodProductionKwh = 5230000.0,
                        periodConsumptionKwh = 5120000.0
                    ),
                    chartPoints = listOf(
                        ChartPoint(
                            label = "2024",
                            pvPowerWatts = 1500000,
                            generatorPowerWatts = 0,
                            homeLoadPowerWatts = 1450000,
                            batterySocPercent = 80,
                            batteryChargePowerWatts = 0,
                            batteryDischargePowerWatts = 0
                        ),
                        ChartPoint(
                            label = "2025",
                            pvPowerWatts = 2100000,
                            generatorPowerWatts = 0,
                            homeLoadPowerWatts = 2050000,
                            batterySocPercent = 80,
                            batteryChargePowerWatts = 0,
                            batteryDischargePowerWatts = 0
                        ),
                        ChartPoint(
                            label = "2026",
                            pvPowerWatts = 1630000,
                            generatorPowerWatts = 0,
                            homeLoadPowerWatts = 1620000,
                            batterySocPercent = 80,
                            batteryChargePowerWatts = 0,
                            batteryDischargePowerWatts = 0
                        )
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
