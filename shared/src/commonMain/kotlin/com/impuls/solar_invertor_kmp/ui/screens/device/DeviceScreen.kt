package com.impuls.solar_invertor_kmp.ui.screens.device

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.getPlatform
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DeviceScreen(
    onBack: () -> Unit,
    onNavigateToAlarms: (deviceId: String) -> Unit = {},
    onNavigateToDashboard: (deviceId: String) -> Unit = {},
    onNavigateToControl: (deviceId: String) -> Unit = {},
    viewModel: DeviceViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is DeviceUiEvent.ShowError -> {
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
                        viewModel.onAction(DeviceUiAction.OnRefresh)
                    }
                }
            }
        }
    }

    DeviceDetailsScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onNavigateToAlarms = { onNavigateToAlarms(uiState.deviceId) },
        onNavigateToDashboard = { onNavigateToDashboard(uiState.deviceId) },
        onNavigateToControl = { onNavigateToControl(uiState.deviceId) },
        onAction = viewModel::onAction,
    )
}

@Composable
fun DeviceDetailsScreenContent(
    uiState: DeviceUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onNavigateToAlarms: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToControl: () -> Unit,
    onAction: (DeviceUiAction) -> Unit,
) {
    val isWebOrDesktop = getPlatform().name.contains("Web", ignoreCase = true) || getPlatform().name.contains("JS", ignoreCase = true)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { onAction(DeviceUiAction.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val isLandscape = maxWidth > maxHeight
                val isWideScreen = maxWidth > 600.dp || isLandscape

                val contentModifier = if (isWebOrDesktop && !isWideScreen) {
                    Modifier.widthIn(max = 550.dp)
                } else {
                    Modifier.fillMaxWidth()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = contentModifier) {
                        // Top Bar Back Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = TopBarIcons.CloseIcon,
                                    contentDescription = "Назад",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        if (isWideScreen) {
                            // Landscape / Wide screen: Header & Summary cards side-by-side
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    InverterHeaderCard(
                                        deviceId = uiState.deviceId,
                                        statusCode = uiState.dashboard?.statusCode ?: 4,
                                        statusName = uiState.dashboard?.statusName ?: "Ошибка",
                                        onNavigateToAlarms = onNavigateToAlarms
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    InverterSummaryCard(summary = uiState.summary)
                                }
                            }
                        } else {
                            // Portrait Mode
                            InverterHeaderCard(
                                deviceId = uiState.deviceId,
                                statusCode = uiState.dashboard?.statusCode ?: 4,
                                statusName = uiState.dashboard?.statusName ?: "Ошибка",
                                onNavigateToAlarms = onNavigateToAlarms
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            InverterSummaryCard(summary = uiState.summary)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Card 3: Interactive Power 24h Area Chart with Dynamic Y-Scale & Touch Cursor
                        PowerChartCard(analytics = uiState.analytics)

                        Spacer(modifier = Modifier.height(16.dp))

                        if (uiState.isAdmin) {
                            // Card: Управление инвертором
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onNavigateToControl() },
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "⚙️",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Управление инвертором",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        "›",
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Card 4: Device Parameter Details Row
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onNavigateToDashboard() },
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "≡",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Подробнее об устройстве",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    "›",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun DeviceDetailsScreenPreview() {
    AppTheme {
        DeviceDetailsScreenContent(
            uiState = DeviceUiState(
                summary = SolarSummaryDashboardDto(
                    dailyProductionKwh = 7.3,
                    dailyConsumptionKwh = 4.2,
                    daysInOperation = 142,
                    totalProductionKwh = 828.9,
                    co2ReductionKg = 620.0,
                    treesPlantedCount = 18,
                    dailyBatteryChargeKwh = 2.1,
                    dailyBatteryDischargeKwh = 1.8
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onNavigateToAlarms = {},
            onNavigateToDashboard = {},
            onNavigateToControl = {},
            onAction = {}
        )
    }
}

@Preview
@Composable
fun DeviceDetailsScreenPreview1() {
    AppTheme {
        DeviceDetailsScreenContent(
            uiState = DeviceUiState(
                summary = SolarSummaryDashboardDto(
                    dailyProductionKwh = 7.3,
                    dailyConsumptionKwh = 4.2,
                    daysInOperation = 142,
                    totalProductionKwh = 828.9,
                    co2ReductionKg = 620.0,
                    treesPlantedCount = 18,
                    dailyBatteryChargeKwh = 2.1,
                    dailyBatteryDischargeKwh = 1.8
                ),
                isAdmin = true,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onNavigateToAlarms = {},
            onNavigateToDashboard = {},
            onNavigateToControl = {},
            onAction = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun DeviceDetailsScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            DeviceDetailsScreenContent(
                uiState = DeviceUiState(
                    deviceId = "2604031464",
                    summary = SolarSummaryDashboardDto(
                        dailyProductionKwh = 7.3,
                        dailyConsumptionKwh = 4.2,
                        daysInOperation = 142,
                        totalProductionKwh = 828.9,
                        co2ReductionKg = 620.0,
                        treesPlantedCount = 18,
                        dailyBatteryChargeKwh = 2.1,
                        dailyBatteryDischargeKwh = 1.8
                    ),
                    isAdmin = true,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onNavigateToAlarms = {},
                onNavigateToDashboard = {},
                onNavigateToControl = {},
                onAction = {}
            )
        }
    }
}

@Preview
@Composable
fun DeviceDetailsScreenDarkPreview() {
    AppTheme(darkTheme = true) {
        DeviceDetailsScreenContent(
            uiState = DeviceUiState(
                deviceId = "2604031464",
                summary = SolarSummaryDashboardDto(
                    dailyProductionKwh = 7.3,
                    dailyConsumptionKwh = 4.2,
                    daysInOperation = 142,
                    totalProductionKwh = 828.9,
                    co2ReductionKg = 620.0,
                    treesPlantedCount = 18,
                    dailyBatteryChargeKwh = 2.1,
                    dailyBatteryDischargeKwh = 1.8
                ),
                isAdmin = true,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onNavigateToAlarms = {},
            onNavigateToDashboard = {},
            onNavigateToControl = {},
            onAction = {}
        )
    }
}
