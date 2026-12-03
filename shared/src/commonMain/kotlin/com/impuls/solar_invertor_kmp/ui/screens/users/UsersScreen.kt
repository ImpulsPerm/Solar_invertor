package com.impuls.solar_invertor_kmp.ui.screens.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.UserDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_retry
import solar_invertor_kmp.shared.generated.resources.users_empty

@Composable
fun UsersScreen(
    onBack: () -> Unit,
    viewModel: UsersViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(Res.string.btn_retry)

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is UsersUiEvent.ShowError -> {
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
                        viewModel.onAction(UsersUiAction.OnRefresh)
                    }
                }
                is UsersUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    UsersScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onAction = viewModel::onAction
    )
}

@Composable
fun UsersScreenContent(
    uiState: UsersUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onAction: (UsersUiAction) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopUsersHeaderBar(
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAction(UsersUiAction.ToggleAddDialog(true)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isLandscape = maxWidth > maxHeight
            val isWideScreen = maxWidth > 600.dp || isLandscape

            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onAction(UsersUiAction.OnRefresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                if (uiState.users.isEmpty() && !uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.users_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (isWideScreen) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        items(uiState.users, key = { it.id }) { user ->
                            UserItemCard(
                                user = user,
                                isCurrentUser = uiState.isCurrentUser(user),
                                onEdit = { onAction(UsersUiAction.OpenEditDialog(user)) },
                                onInverters = { onAction(UsersUiAction.OpenInvertersDialog(user)) },
                                onDelete = { onAction(UsersUiAction.OpenDeleteConfirmation(user)) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.users, key = { it.id }) { user ->
                            UserItemCard(
                                user = user,
                                isCurrentUser = uiState.isCurrentUser(user),
                                onEdit = { onAction(UsersUiAction.OpenEditDialog(user)) },
                                onInverters = { onAction(UsersUiAction.OpenInvertersDialog(user)) },
                                onDelete = { onAction(UsersUiAction.OpenDeleteConfirmation(user)) }
                            )
                        }
                    }
                }
            }
        }

        // Add User Dialog
        if (uiState.isAddDialogOpen) {
            AddUserDialog(
                onDismiss = { onAction(UsersUiAction.ToggleAddDialog(false)) },
                onConfirm = { username, email, password, role, isDisabled ->
                    onAction(
                        UsersUiAction.SubmitCreateUser(
                            username = username,
                            email = email,
                            password = password,
                            role = role,
                            isDisabled = isDisabled
                        )
                    )
                }
            )
        }

        // Edit User Dialog
        uiState.userToEdit?.let { user ->
            EditUserDialog(
                user = user,
                onDismiss = { onAction(UsersUiAction.OpenEditDialog(null)) },
                onConfirm = { username, email, password, role, isDisabled ->
                    onAction(
                        UsersUiAction.SubmitUpdateUser(
                            id = user.id,
                            username = username,
                            email = email,
                            password = password,
                            role = role,
                            isDisabled = isDisabled
                        )
                    )
                }
            )
        }

        // User Inverters Dialog
        uiState.userToManageInverters?.let { user ->
            UserInvertersDialog(
                user = user,
                allInverters = uiState.allInverters,
                selectedInverterIds = uiState.selectedUserInverterIds,
                onToggleInverter = { deviceId ->
                    onAction(UsersUiAction.ToggleUserInverterSelection(deviceId))
                },
                onDismiss = { onAction(UsersUiAction.OpenInvertersDialog(null)) },
                onConfirm = { inverterIds ->
                    onAction(UsersUiAction.SubmitSyncUserInverters(user.id, inverterIds))
                }
            )
        }

        // Delete User Confirmation Dialog
        uiState.userToDelete?.let { user ->
            DeleteUserDialog(
                user = user,
                onDismiss = { onAction(UsersUiAction.OpenDeleteConfirmation(null)) },
                onConfirm = { onAction(UsersUiAction.ConfirmDeleteUser(user.id)) }
            )
        }
    }
}

@Preview
@Composable
fun UsersScreenPreview() {
    AppTheme {
        UsersScreenContent(
            uiState = UsersUiState(
                users = listOf(
                    UserDto(
                        id = "1",
                        username = "admin",
                        email = "admin@solar.com",
                        role = "ADMIN",
                        isDisabled = false
                    ),
                    UserDto(
                        id = "2",
                        username = "engineer",
                        email = "engineer@solar.com",
                        role = "USER",
                        isDisabled = false
                    ),
                    UserDto(
                        id = "3",
                        username = "Сергей Басманов",
                        email = "serg@mail.ru",
                        role = "USER",
                        isDisabled = false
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
fun UsersScreenLandscapePreview() {
    AppTheme {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
            UsersScreenContent(
                uiState = UsersUiState(
                    users = listOf(
                        UserDto(
                            id = "1",
                            username = "admin",
                            email = "admin@solar.com",
                            role = "ADMIN",
                            isDisabled = false
                        ),
                        UserDto(
                            id = "2",
                            username = "engineer",
                            email = "engineer@solar.com",
                            role = "USER",
                            isDisabled = false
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

@Preview
@Composable
fun UsersScreenEmptyPreview() {
    AppTheme {
        UsersScreenContent(
            uiState = UsersUiState(
                users = emptyList()
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onAction = {}
        )
    }
}

@Preview
@Composable
fun UsersScreenAddDialogPreview() {
    AppTheme {
        UsersScreenContent(
            uiState = UsersUiState(
                users = listOf(
                    UserDto(
                        id = "1",
                        username = "admin",
                        email = "admin@solar.com",
                        role = "ADMIN",
                        isDisabled = false
                    )
                ),
                isAddDialogOpen = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onAction = {}
        )
    }
}
