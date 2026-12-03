package com.impuls.solar_invertor_kmp.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingMeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingParamDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.getPlatform
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToDetails: (deviceId: String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadInverters()
        viewModel.eventFlow.collect { event ->
            when (event) {
                is HomeUiEvent.ShowError -> {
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
                        viewModel.onAction(HomeUiAction.OnRetryClick)
                    }
                }
            }
        }
    }

    HomeScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onNavigateToDetails = onNavigateToDetails,
    )
}

@Composable
fun HomeScreenContent(
    onNavigateToDetails: (deviceId: String) -> Unit,
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (HomeUiAction) -> Unit,
) {
    val isWebOrDesktop =
        getPlatform().name.contains("Web", ignoreCase = true) || getPlatform().name.contains(
            "JS",
            ignoreCase = true
        )
    val isRefreshing = (uiState.isPowerFlowLoading || uiState.isSummaryLoading) && uiState.powerFlow != null

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { onAction(HomeUiAction.OnRefreshPowerFlow) },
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
                val contentModifier = if (isWebOrDesktop && !isLandscape) {
                    Modifier.widthIn(max = 550.dp)
                } else {
                    Modifier.fillMaxWidth()
                }

                if (isLandscape && uiState.powerFlow != null && uiState.selectedInverter != null && !uiState.isLoading) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left column: Power flow diagram
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            PowerFlowDiagramOld(
                                powerFlow = uiState.powerFlow,
                                showedMeteoParams = emptyList(),
                                showMeteoSection = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Right column: Header & Meteo params
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.Start
                        ) {
                            InverterSelectorHeader(
                                selectedInverter = uiState.selectedInverter,
                                onNavigateToDetails = onNavigateToDetails,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (uiState.showedMeteoParams.any { it.bindingParamDtos.isNotEmpty() }) {
                                Spacer(modifier = Modifier.height(12.dp))
                                MeteoParamsSection(meteoDevices = uiState.showedMeteoParams)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InverterSelectorHeader(
                            selectedInverter = uiState.selectedInverter,
                            onNavigateToDetails = onNavigateToDetails,
                            modifier = contentModifier
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        when {
                            uiState.isLoading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }

                            uiState.selectedInverter == null -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Инвертор не выбран",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(onClick = {
                                        onNavigateToDetails(uiState.selectedInverter?.deviceId ?: "")
                                    }) {
                                        Text("Перейти к устройствам")
                                    }
                                }
                            }

                            else -> {
                                if (uiState.powerFlow != null) {
                                    PowerFlowDiagramOld(
                                        powerFlow = uiState.powerFlow,
                                        showedMeteoParams = uiState.showedMeteoParams,
                                        modifier = contentModifier
                                    )
                                } else if (uiState.isPowerFlowLoading) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(300.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else {
                                    InverterOverviewCard(inverter = uiState.selectedInverter)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InverterSelectorHeader(
    selectedInverter: InverterConfigDto?,
    onNavigateToDetails: (deviceId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                selectedInverter?.let { onNavigateToDetails(it.deviceId) }
            },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val isOnline = selectedInverter != null
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    val titleText =
                        selectedInverter?.name?.ifBlank { "Инвертор ${selectedInverter.deviceId}" }
                            ?: "Выберите инвертор"
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (selectedInverter?.address?.isNotBlank() == true) {
                        Text(
                            text = selectedInverter.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Сменить",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = TopBarIcons.SwapIcon,
                        contentDescription = "Сменить инвертор",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    AppTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                selectedInverter = InverterConfigDto(
                    deviceId = "inv_001",
                    brand = "Deye",
                    ipAddress = "192.168.1.100",
                    port = 502,
                    slaveId = 1,
                    name = "311 km",
                    address = "Kolima street",
                    latitude = 55.7558,
                    longitude = 37.6173
                ),
                powerFlow = PowerFlowDto(
                    invertorId = "inv_001",
                    pvPowerWatts = 3200,
                    loadPowerWatts = 732,
                    batteryPowerWatts = 942,
                    batterySocPercent = 68,
                    gridPowerWatts = 0,
                    isBatteryCharging = true,
                    generatorPowerWatts = 1700,
                    address = "Kolima street",
                    inverterInternalTime = "2026-10-26T15:39:57",
                    generatorRelayOn = true,
                    isOnline = true,
                    batteryVoltage = 48.0,
                    lastGeneratorOffTime = "2026-10-26T12:39:57",
                    statusWork = 2,
                    batteryCharging = true,
                    online = true,
                    generatorFrequency = 50.0,
                    gridFrequency = 50.0,
                    generatorVoltage = 220.0,
                    gridVoltage = 220.0,
                    bindingMeteoDeviceDtos = listOf(
                        BindingMeteoDeviceDto(
                            id = 1,
                            name = "Метеостанция «Север»",
                            key = "meteo_01",
                            inBinding = true,
                            bindingParamDtos = listOf(
                                BindingParamDto(id = 101, idDevice = 1, idUnit = 2, name = "Температура воздуха", label = "°C", value = "-18.5", classIcon = "wi-thermometer", inBinding = true),
                                BindingParamDto(id = 102, idDevice = 1, idUnit = 3, name = "Влажность", label = "%", value = "78", classIcon = "wi-humidity", inBinding = true)
                            )
                        )
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateToDetails = {},
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun HomeScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            HomeScreenContent(
                uiState = HomeUiState(
                    selectedInverter = InverterConfigDto(
                        deviceId = "inv_001",
                        brand = "Deye",
                        ipAddress = "192.168.1.100",
                        port = 502,
                        slaveId = 1,
                        name = "311 km",
                        address = "Kolima street",
                        latitude = 55.7558,
                        longitude = 37.6173
                    ),
                    powerFlow = PowerFlowDto(
                        invertorId = "inv_001",
                        pvPowerWatts = 3200,
                        loadPowerWatts = 732,
                        batteryPowerWatts = 942,
                        batterySocPercent = 68,
                        gridPowerWatts = 0,
                        isBatteryCharging = true,
                        generatorPowerWatts = 1700,
                        address = "Kolima street",
                        isOnline = true,
                        bindingMeteoDeviceDtos = listOf(
                            BindingMeteoDeviceDto(
                                id = 1,
                                name = "Метеостанция «Север»",
                                key = "meteo_01",
                                inBinding = true,
                                bindingParamDtos = listOf(
                                    BindingParamDto(id = 101, idDevice = 1, idUnit = 2, name = "Температура воздуха", label = "°C", value = "-18.5", classIcon = "wi-thermometer", inBinding = true),
                                    BindingParamDto(id = 102, idDevice = 1, idUnit = 3, name = "Влажность", label = "%", value = "78", classIcon = "wi-humidity", inBinding = true)
                                )
                            )
                        )
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onAction = {},
                onNavigateToDetails = {},
            )
        }
    }
}

@Preview
@Composable
fun HomeScreenLoadingPreview() {
    AppTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateToDetails = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenNoInverterPreview() {
    AppTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                selectedInverter = null
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNavigateToDetails = {},
        )
    }
}
