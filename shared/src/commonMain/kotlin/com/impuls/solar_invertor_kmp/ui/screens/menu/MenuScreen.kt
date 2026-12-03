package com.impuls.solar_invertor_kmp.ui.screens.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.domain.update.UpdateState
import com.impuls.solar_invertor_kmp.domain.utils.decodeJwt
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.menu_logout
import solar_invertor_kmp.shared.generated.resources.menu_title
import solar_invertor_kmp.shared.generated.resources.menu_users

@Composable
fun MenuScreen(
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit,
) {
    val tokenRepository = koinInject<TokenRepository>()
    val fcmRepository = koinInject<FcmRepository>()
    val updateManager = koinInject<AppUpdateManager>()
    val updateState by updateManager.updateState.collectAsState()

    val scope = rememberCoroutineScope()
    val accessToken = remember { tokenRepository.getCurrentTokenPair()?.accessToken }
    val isAdmin = remember(accessToken) { accessToken?.let { decodeJwt(it)?.isAdmin } == true }

    MenuScreenContent(
        isAdmin = isAdmin,
        updateIsSupported = updateManager.isSupported,
        currentVersion = updateManager.currentVersion,
        updateState = updateState,
        onNavigateToUsers = onNavigateToUsers,
        onLogout = {
            scope.launch {
                try {
                    val fcmPushToken = tokenRepository.getFcmPushToken()
                    if (!fcmPushToken.isNullOrBlank()) {
                        fcmRepository.unregisterFcmToken(fcmPushToken)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                tokenRepository.clearTokenPair()
                onLogout()
            }
        },
        onCheckForUpdates = { updateManager.checkForUpdates() },
        onStartUpdate = { inBackground -> updateManager.startUpdate(inBackground) }
    )
}

@Composable
fun MenuScreenContent(
    isAdmin: Boolean,
    updateIsSupported: Boolean,
    currentVersion: String,
    updateState: UpdateState,
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: (inBackground: Boolean) -> Unit,
) {
    var isLogoutDialogVisible by remember { mutableStateOf(false) }

    if (isLogoutDialogVisible) {
        LogoutConfirmationDialog(
            onConfirm = {
                isLogoutDialogVisible = false
                onLogout()
            },
            onDismiss = { isLogoutDialogVisible = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(Res.string.menu_title), style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(32.dp))

            if (isAdmin) {
                Button(
                    onClick = onNavigateToUsers,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(Res.string.menu_users), fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (updateIsSupported) {
                AppUpdateCard(
                    currentVersion = currentVersion,
                    updateState = updateState,
                    onCheckForUpdates = onCheckForUpdates,
                    onStartUpdate = onStartUpdate
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = { isLogoutDialogVisible = true },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(Res.string.menu_logout), fontSize = 16.sp)
            }
        }
    }
}

@Preview
@Composable
fun MenuScreenPreview() {
    AppTheme {
        MenuScreenContent(
            isAdmin = true,
            updateIsSupported = true,
            currentVersion = "1.001",
            updateState = UpdateState.UpdateAvailable("1.002", "Solar_invertor"),
            onNavigateToUsers = {},
            onLogout = {},
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview
@Composable
fun MenuScreenUpToDatePreview() {
    AppTheme {
        MenuScreenContent(
            isAdmin = false,
            updateIsSupported = true,
            currentVersion = "1.001",
            updateState = UpdateState.UpToDate,
            onNavigateToUsers = {},
            onLogout = {},
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview
@Composable
fun MenuScreenDarkPreview() {
    AppTheme(darkTheme = true) {
        MenuScreenContent(
            isAdmin = true,
            updateIsSupported = true,
            currentVersion = "1.011",
            updateState = UpdateState.UpdateAvailable("1.012", "Solar_invertor"),
            onNavigateToUsers = {},
            onLogout = {},
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}

@Preview(
    device = Devices.TABLET
)
@Composable
fun MenuScreenLandscapePreview() {
    AppTheme {
        MenuScreenContent(
            isAdmin = true,
            updateIsSupported = true,
            currentVersion = "1.011",
            updateState = UpdateState.Idle,
            onNavigateToUsers = {},
            onLogout = {},
            onCheckForUpdates = {},
            onStartUpdate = {}
        )
    }
}
