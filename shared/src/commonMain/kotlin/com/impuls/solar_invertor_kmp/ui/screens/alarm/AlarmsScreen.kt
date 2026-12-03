package com.impuls.solar_invertor_kmp.ui.screens.alarm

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.AlarmResponseDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

private val PrimaryBlue = Color(0xFF1976D2)

@Composable
fun AlarmsScreen(
    onBack: () -> Unit,
    viewModel: AlarmsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is AlarmsUiEvent.ShowError -> {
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
                        viewModel.onAction(AlarmsUiAction.OnRefresh)
                    }
                }
            }
        }
    }

    AlarmsScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onAction = viewModel::onAction
    )
}

@Composable
fun AlarmsScreenContent(
    uiState: AlarmsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onAction: (AlarmsUiAction) -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopHeaderBar(onBack = onBack)
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isLandscape = maxWidth > maxHeight
            val isWideScreen = maxWidth > 600.dp || isLandscape

            Column(modifier = Modifier.fillMaxSize()) {
                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            AlarmTabRow(
                                selectedTab = uiState.selectedTab,
                                onTabSelected = { onAction(AlarmsUiAction.OnTabChanged(it)) }
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            FilterDropdownsRow(
                                uiState = uiState,
                                onAction = onAction
                            )
                        }
                    }
                } else {
                    // Portrait Mode
                    AlarmTabRow(
                        selectedTab = uiState.selectedTab,
                        onTabSelected = { onAction(AlarmsUiAction.OnTabChanged(it)) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FilterDropdownsRow(
                        uiState = uiState,
                        onAction = onAction
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Main Content Area
                PullToRefreshBox(
                    isRefreshing = uiState.isLoading && uiState.alarms.isNotEmpty(),
                    onRefresh = { onAction(AlarmsUiAction.OnRefresh) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.isLoading && uiState.alarms.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryBlue)
                        }
                    } else if (uiState.alarms.isEmpty()) {
                        EmptyAlarmsState()
                    } else if (isWideScreen) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 340.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            items(uiState.alarms, key = { it.id }) { alarm ->
                                AlarmCardItem(alarm = alarm)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.alarms, key = { it.id }) { alarm ->
                                AlarmCardItem(alarm = alarm)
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
fun AlarmsScreenEmptyPreview() {
    AppTheme {
        AlarmsScreenContent(
            uiState = AlarmsUiState(
                deviceId = "2604031464",
                selectedTab = AlarmTab.REALTIME,
                selectedLevel = AlarmLevel.ALL,
                alarms = emptyList()
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onAction = {}
        )
    }
}

@Preview
@Composable
fun AlarmsScreenWithDataPreview() {
    AppTheme {
        AlarmsScreenContent(
            uiState = AlarmsUiState(
                deviceId = "2604031464",
                selectedTab = AlarmTab.REALTIME,
                selectedLevel = AlarmLevel.ALL,
                alarms = listOf(
                    AlarmResponseDto(
                        id = 1L,
                        code = 201,
                        levelLabel = "Предупреждение",
                        description = "Высокое напряжение на входе инвертора PV1",
                        timeLabel = "10:42 12-05-2024",
                        isActive = true
                    ),
                    AlarmResponseDto(
                        id = 2L,
                        code = 104,
                        levelLabel = "Внимание",
                        description = "Температура корпуса выше нормы (48°C)",
                        timeLabel = "09:15 12-05-2024",
                        isActive = false
                    ),
                    AlarmResponseDto(
                        id = 3L,
                        code = 305,
                        levelLabel = "Неисправность",
                        description = "Ошибка связи с аккумулятором BMS",
                        timeLabel = "18:30 11-05-2024",
                        isActive = false
                    )
                )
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
fun AlarmsScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            AlarmsScreenContent(
                uiState = AlarmsUiState(
                    deviceId = "2604031464",
                    selectedTab = AlarmTab.REALTIME,
                    selectedLevel = AlarmLevel.ALL,
                    alarms = listOf(
                        AlarmResponseDto(
                            id = 1L,
                            code = 201,
                            levelLabel = "Предупреждение",
                            description = "Высокое напряжение на входе инвертора PV1",
                            timeLabel = "10:42 12-05-2024",
                            isActive = true
                        ),
                        AlarmResponseDto(
                            id = 2L,
                            code = 104,
                            levelLabel = "Внимание",
                            description = "Температура корпуса выше нормы (48°C)",
                            timeLabel = "09:15 12-05-2024",
                            isActive = false
                        )
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onAction = {}
            )
        }
    }
}
