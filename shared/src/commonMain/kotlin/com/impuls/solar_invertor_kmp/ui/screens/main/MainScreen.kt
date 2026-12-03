package com.impuls.solar_invertor_kmp.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationEvent
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationManager
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.getPlatform
import com.impuls.solar_invertor_kmp.ui.navigation.Screen
import com.impuls.solar_invertor_kmp.ui.screens.devices.DevicesScreen
import com.impuls.solar_invertor_kmp.ui.screens.home.HomeScreen
import com.impuls.solar_invertor_kmp.ui.screens.menu.MenuScreen
import com.impuls.solar_invertor_kmp.ui.screens.summary.SummaryScreen
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.BottomNavIcons
import com.impuls.solar_invertor_kmp.ui.uikit.InAppNotificationBanner
import kotlinx.coroutines.launch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Devices.TABLET
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.devices
import solar_invertor_kmp.shared.generated.resources.home
import solar_invertor_kmp.shared.generated.resources.menu
import solar_invertor_kmp.shared.generated.resources.summary
import solar_invertor_kmp.shared.generated.resources.tab_device
import solar_invertor_kmp.shared.generated.resources.tab_home
import solar_invertor_kmp.shared.generated.resources.tab_menu
import solar_invertor_kmp.shared.generated.resources.tab_summary

private data class NavTabItem(
    val screen: Screen,
    val titleRes: org.jetbrains.compose.resources.StringResource,
    val iconRes: org.jetbrains.compose.resources.DrawableResource,
)

@Composable
fun MainScreen(
    onNavigateToAlarms: (String) -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var hasInitialAutoRedirectOccurred by rememberSaveable { mutableStateOf(false) }

    val pushNotificationManager = koinInject<PushNotificationManager>()
    val tokenRepository = koinInject<TokenRepository>()
    val updateManager = koinInject<AppUpdateManager>()
    val pendingOpenUpdate by updateManager.pendingOpenUpdate.collectAsState()
    val scope = rememberCoroutineScope()

    var activeNotification by remember { mutableStateOf<PushNotificationEvent?>(null) }

    LaunchedEffect(Unit) {
        pushNotificationManager.notifications.collect { event ->
            activeNotification = event
        }
    }

    LaunchedEffect(pendingOpenUpdate) {
        if (pendingOpenUpdate) {
            navController.navigate(Screen.Menu) {
                launchSingleTop = true
                restoreState = true
            }
            updateManager.consumeOpenUpdateRequest()
        }
    }

    val currentTab = when {
        currentDestination?.hasRoute<Screen.Device>() == true -> Screen.Device
        currentDestination?.hasRoute<Screen.Summary>() == true -> Screen.Summary
        currentDestination?.hasRoute<Screen.Menu>() == true -> Screen.Menu
        else -> Screen.Home
    }
    val isWebOrDesktop = getPlatform().name.contains("Web", ignoreCase = true) || getPlatform().name.contains("JS", ignoreCase = true)

    val onTabSelected: (Screen) -> Unit = { screen ->
        val isAlreadySelected = when (screen) {
            Screen.Device -> currentDestination?.hasRoute<Screen.Device>() == true
            Screen.Summary -> currentDestination?.hasRoute<Screen.Summary>() == true
            Screen.Menu -> currentDestination?.hasRoute<Screen.Menu>() == true
            Screen.Home -> currentDestination?.hasRoute<Screen.Home>() == true
            else -> false
        }
        if (!isAlreadySelected) {
            navController.navigate(screen) {
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MainScreenContent(
            currentTab = currentTab,
            isWebOrDesktop = isWebOrDesktop,
            onTabSelected = onTabSelected,
            content = {
                TabNavHost(
                    navController = navController,
                    onNavigateToAlarms = onNavigateToAlarms,
                    onNavigateToDetails = onNavigateToDetails,
                    onNavigateToUsers = onNavigateToUsers,
                    onLogout = onLogout,
                    hasInitialAutoRedirectOccurred = hasInitialAutoRedirectOccurred,
                    onAutoRedirectPerformed = { hasInitialAutoRedirectOccurred = true }
                )
            }
        )

        InAppNotificationBanner(
            event = activeNotification,
            onDismiss = { activeNotification = null },
            onClick = { event ->
                activeNotification = null
                val inverterId = event.inverterId
                if (!inverterId.isNullOrBlank()) {
                    scope.launch {
                        tokenRepository.saveSelectedDeviceId(inverterId)
                        onTabSelected(Screen.Home)
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }
}

@Composable
fun MainScreenContent(
    currentTab: Screen,
    isWebOrDesktop: Boolean,
    onTabSelected: (Screen) -> Unit,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        val useSideNav = isWebOrDesktop || isLandscape

        val activeColor = MaterialTheme.colorScheme.primary
        val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

        val tabs = listOf(
            NavTabItem(Screen.Device, Res.string.tab_device, Res.drawable.devices),
            NavTabItem(Screen.Home, Res.string.tab_home, Res.drawable.home),
            NavTabItem(Screen.Summary, Res.string.tab_summary, Res.drawable.summary),
            NavTabItem(Screen.Menu, Res.string.tab_menu, Res.drawable.menu),
        )

        if (useSideNav) {
            // Side Menu (Navigation Rail) - for Web, Desktop, or Landscape Phone
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEach { tab ->
                        val isSelected = currentTab == tab.screen
                        val titleText = stringResource(tab.titleRes)
                        NavigationRailItem(
                            icon = {
                                Icon(
                                    painter = painterResource(tab.iconRes),
                                    contentDescription = titleText,
                                    tint = if (isSelected) activeColor else inactiveColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = titleText,
                                    color = if (isSelected) activeColor else inactiveColor
                                )
                            },
                            selected = isSelected,
                            onClick = { onTabSelected(tab.screen) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        } else {
            // Android - Bottom Navigation Bar (Portrait)
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = currentTab == tab.screen
                            val titleText = stringResource(tab.titleRes)
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        painter = painterResource(tab.iconRes),
                                        contentDescription = titleText,
                                        tint = if (isSelected) activeColor else inactiveColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = titleText,
                                        color = if (isSelected) activeColor else inactiveColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 11.sp
                                    )
                                },
                                selected = isSelected,
                                onClick = { onTabSelected(tab.screen) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun TabNavHost(
    navController: androidx.navigation.NavHostController,
    onNavigateToAlarms: (String) -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit,
    hasInitialAutoRedirectOccurred: Boolean,
    onAutoRedirectPerformed: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Device,
        modifier = Modifier.fillMaxSize()
    ) {
        composable<Screen.Device> {
            DevicesScreen(
                //onNavigateToAlarms = onNavigateToAlarms,
               // onNavigateToDetails = onNavigateToDetails,
                onInitialSingleDeviceAutoRedirect = {
                    if (!hasInitialAutoRedirectOccurred) {
                        onAutoRedirectPerformed()
                        navController.navigate(Screen.Home) {
                            launchSingleTop = true
                        }
                    }
                },
                onDeviceClickAndNavigateToHome = { deviceId ->
                    onAutoRedirectPerformed()
                    navController.navigate(Screen.Home) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Screen.Home> {
            HomeScreen(
                onNavigateToDetails = onNavigateToDetails
            )
        }
        composable<Screen.Summary> { SummaryScreen() }
        composable<Screen.Menu> { MenuScreen(onNavigateToUsers, onLogout) }
    }
}

@Preview
@Composable
fun MainScreenPreview() {
    AppTheme {
        MainScreenContent(
            currentTab = Screen.Home,
            isWebOrDesktop = false,
            onTabSelected = {},
            content = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Главный экран (Android Bottom Bar)")
                }
            }
        )
    }
}

@Preview
@Composable
fun MainScreenWebPreview() {
    AppTheme {
        MainScreenContent(
            currentTab = Screen.Home,
            isWebOrDesktop = true,
            onTabSelected = {},
            content = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Главный экран (Web/Desktop Navigation Rail)")
                }
            }
        )
    }
}

@Preview(
    device = TABLET
)
@Composable
fun MainScreenLandscapePreview() {
    AppTheme {
        MainScreenContent(
            currentTab = Screen.Home,
            isWebOrDesktop = false,
            onTabSelected = {},
            content = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Главный экран (Android Landscape Navigation Rail)")
                }
            }
        )
    }
}
