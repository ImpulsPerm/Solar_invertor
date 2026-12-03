package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.getPlatform
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_cancel
import solar_invertor_kmp.shared.generated.resources.btn_delete
import solar_invertor_kmp.shared.generated.resources.btn_retry
import solar_invertor_kmp.shared.generated.resources.devices_add_inverter
import solar_invertor_kmp.shared.generated.resources.devices_delete_title
import solar_invertor_kmp.shared.generated.resources.devices_empty
import solar_invertor_kmp.shared.generated.resources.devices_title

@Composable
fun DevicesScreen(
    onInitialSingleDeviceAutoRedirect: (deviceId: String) -> Unit = {},
    onDeviceClickAndNavigateToHome: (deviceId: String) -> Unit = {},
    viewModel: DevicesViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(Res.string.btn_retry)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is DevicesUiEvent.ShowError -> {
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
                        viewModel.onAction(DevicesUiAction.OnRefresh)
                    }
                }
                is DevicesUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is DevicesUiEvent.NavigateToHome -> {
                    onInitialSingleDeviceAutoRedirect(event.deviceId)
                }
            }
        }
    }

    DevicesScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onDeviceClick = { deviceId ->
            viewModel.onAction(DevicesUiAction.OnSelectInverter(deviceId))
            onDeviceClickAndNavigateToHome(deviceId)
        },
    )
}

@Composable
fun DevicesScreenContent(
    uiState: DevicesUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (DevicesUiAction) -> Unit,
    onDeviceClick: (deviceId: String) -> Unit,
) {
    val isWebOrDesktop = getPlatform().name.contains("Web", ignoreCase = true) || getPlatform().name.contains("JS", ignoreCase = true)

    var searchQuery by remember { mutableStateOf("") }

    val filteredDevices = remember(uiState.devices, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.devices
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.devices.filter {
                it.name.lowercase().contains(q) ||
                it.deviceId.lowercase().contains(q) ||
                it.brand.lowercase().contains(q) ||
                it.ipAddress.lowercase().contains(q)
            }
        }
    }

    if (uiState.isAddEditInverterDialogVisible) {
        AddEditInverterDialog(
            inverterToEdit = uiState.inverterToEdit,
            allMeteoDevices = uiState.allMeteoDevices,
            isMeteoLoading = uiState.isMeteoLoading,
            onDismiss = { onAction(DevicesUiAction.OnDismissAddEditDialog) },
            onSubmit = { config ->
                if (uiState.inverterToEdit != null) {
                    onAction(DevicesUiAction.OnSubmitUpdateInverter(config))
                } else {
                    onAction(DevicesUiAction.OnSubmitAddInverter(config))
                }
            }
        )
    }

    if (uiState.inverterToDelete != null) {
        val device = uiState.inverterToDelete
        val displayName = device.name.ifBlank { "Инвертор ${device.deviceId}" }
        AlertDialog(
            onDismissRequest = { onAction(DevicesUiAction.OnDismissDeleteConfirmation) },
            title = {
                Text(
                    text = stringResource(Res.string.devices_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Вы уверены, что хотите удалить \"$displayName\"? Это действие нельзя отменить.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { onAction(DevicesUiAction.OnConfirmDeleteInverter(device.deviceId)) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(Res.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(DevicesUiAction.OnDismissDeleteConfirmation) }) {
                    Text(stringResource(Res.string.btn_cancel))
                }
            }
        )
    }

    if (uiState.isNotificationSettingsOpen) {
        InverterNotificationSettingsDialog(
            settingsDto = uiState.selectedNotificationSettings,
            isLoading = uiState.isNotificationSettingsLoading,
            onToggleRule = { ruleKey, enabled ->
                onAction(DevicesUiAction.OnToggleNotificationRule(ruleKey, enabled))
            },
            onDismiss = { onAction(DevicesUiAction.OnDismissNotificationSettingsDialog) },
            onSubmit = { inverterId ->
                onAction(DevicesUiAction.OnSubmitNotificationSettings(inverterId))
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState.isAdmin) {
                FloatingActionButton(
                    onClick = { onAction(DevicesUiAction.OnAddInverterClick) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = TopBarIcons.PlusIcon,
                        contentDescription = stringResource(Res.string.devices_add_inverter)
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.devices.isNotEmpty(),
            onRefresh = { onAction(DevicesUiAction.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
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
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = contentModifier) {
                        // Header Title
                        Text(
                            text = stringResource(Res.string.devices_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp, top = 4.dp)
                        )

                        // Search Field for 3+ devices
                        if (uiState.devices.size > 2) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Поиск по названию или SN...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = TopBarIcons.SearchIcon,
                                        contentDescription = "Поиск",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = TopBarIcons.CloseIcon,
                                                contentDescription = "Очистить",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )
                        }

                        if (uiState.isLoading && uiState.devices.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else if (filteredDevices.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Ничего не найдено по запросу \"$searchQuery\"" else stringResource(Res.string.devices_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (isWideScreen) {
                            // Adaptive Grid for Landscape / Wide screens
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 340.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(filteredDevices, key = { it.deviceId }) { device ->
                                    val matchingConfig = uiState.invertersConfigs.find { it.deviceId == device.deviceId }
                                        ?: InverterConfigDto(
                                            deviceId = device.deviceId,
                                            brand = device.brand.ifBlank { "Deye" },
                                            ipAddress = device.ipAddress,
                                            port = 502,
                                            slaveId = 1,
                                            name = device.name,
                                            address = "",
                                            latitude = 0.0,
                                            longitude = 0.0
                                        )

                                    val notifSettings = uiState.notificationsByInverterId[device.deviceId]
                                    val isNotificationsEnabled = notifSettings == null || (notifSettings.enabled && notifSettings.rules.any { it.enabled })

                                    InverterDeviceItemCard(
                                        device = device,
                                        isAdmin = uiState.isAdmin,
                                        isNotificationsEnabled = isNotificationsEnabled,
                                        onNotificationClick = { onAction(DevicesUiAction.OnNotificationSettingsClick(device)) },
                                        onEditClick = { onAction(DevicesUiAction.OnEditInverterClick(matchingConfig)) },
                                        onDeleteClick = { onAction(DevicesUiAction.OnDeleteInverterClick(device)) },
                                        onClick = { onDeviceClick(device.deviceId) }
                                    )
                                }
                            }
                        } else {
                            // Standalone Device Cards for Portrait Mode
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                filteredDevices.forEach { device ->
                                    val matchingConfig = uiState.invertersConfigs.find { it.deviceId == device.deviceId }
                                        ?: InverterConfigDto(
                                            deviceId = device.deviceId,
                                            brand = device.brand.ifBlank { "Deye" },
                                            ipAddress = device.ipAddress,
                                            port = 502,
                                            slaveId = 1,
                                            name = device.name,
                                            address = "",
                                            latitude = 0.0,
                                            longitude = 0.0
                                        )

                                    val notifSettings = uiState.notificationsByInverterId[device.deviceId]
                                    val isNotificationsEnabled = notifSettings == null || (notifSettings.enabled && notifSettings.rules.any { it.enabled })

                                    InverterDeviceItemCard(
                                        device = device,
                                        isAdmin = uiState.isAdmin,
                                        isNotificationsEnabled = isNotificationsEnabled,
                                        onNotificationClick = { onAction(DevicesUiAction.OnNotificationSettingsClick(device)) },
                                        onEditClick = { onAction(DevicesUiAction.OnEditInverterClick(matchingConfig)) },
                                        onDeleteClick = { onAction(DevicesUiAction.OnDeleteInverterClick(device)) },
                                        onClick = { onDeviceClick(device.deviceId) }
                                    )
                                }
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
fun DevicesScreenPreview() {
    AppTheme {
        DevicesScreenContent(
            uiState = DevicesUiState(
                devices = listOf(
                    InverterDeviceStatusDto(
                        deviceId = "2604031464",
                        name = "Инвертор",
                        brand = "Deye",
                        ipAddress = "192.168.1.100",
                        isOnline = true
                    )
                ),
                isAdmin = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onDeviceClick = {}
        )
    }
}

@Preview
@Composable
fun DevicesScreenDarkPreview() {
    AppTheme(
        darkTheme = true
    ) {
        DevicesScreenContent(
            uiState = DevicesUiState(
                devices = listOf(
                    InverterDeviceStatusDto(
                        deviceId = "2604031464",
                        name = "Инвертор",
                        brand = "Deye",
                        ipAddress = "192.168.1.100",
                        isOnline = true
                    )
                ),
                isAdmin = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onDeviceClick = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun DevicesScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            DevicesScreenContent(
                uiState = DevicesUiState(
                    devices = listOf(
                        InverterDeviceStatusDto(
                            deviceId = "2604031464",
                            name = "Инвертор 1",
                            brand = "Deye",
                            ipAddress = "192.168.1.100",
                            isOnline = true
                        ),
                        InverterDeviceStatusDto(
                            deviceId = "2604031465",
                            name = "Инвертор 2",
                            brand = "Deye",
                            ipAddress = "192.168.1.101",
                            isOnline = true
                        )
                    ),
                    isAdmin = true
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onAction = {},
                onDeviceClick = {}
            )
        }
    }
}
