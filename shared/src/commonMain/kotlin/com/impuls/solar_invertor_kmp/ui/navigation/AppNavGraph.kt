package com.impuls.solar_invertor_kmp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.impuls.solar_invertor_kmp.ui.screens.alarm.AlarmsScreen
import com.impuls.solar_invertor_kmp.ui.screens.control.InverterControlScreen
import com.impuls.solar_invertor_kmp.ui.screens.device.DeviceScreen
import com.impuls.solar_invertor_kmp.ui.screens.inverter.InverterDashboardScreen
import com.impuls.solar_invertor_kmp.ui.screens.login.LoginScreen
import com.impuls.solar_invertor_kmp.ui.screens.main.MainScreen
import com.impuls.solar_invertor_kmp.ui.screens.splash.SplashScreen
import com.impuls.solar_invertor_kmp.ui.screens.users.UsersScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash) {
        composable<Screen.Splash> {
            SplashScreen(
                onNavigateToMain = {
                    navController.navigate(Screen.Main) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                }
            )
        }
        composable<Screen.Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                }
            )
        }
        composable<Screen.Main> {
            MainScreen(
                onNavigateToAlarms = { deviceId ->
                    navController.navigate(Screen.Alarms(deviceId))
                },
                onNavigateToDetails = { deviceId ->
                    navController.navigate(Screen.DeviceDetails(deviceId))
                },
                onNavigateToUsers = {
                    navController.navigate(Screen.Users)
                },
                onLogout = {
                    navController.navigate(Screen.Login) {
                        popUpTo(Screen.Main) { inclusive = true }
                    }
                }
            )
        }
        composable<Screen.Users> {
            UsersScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable<Screen.Alarms> {
            AlarmsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable<Screen.DeviceDetails> {
            DeviceScreen(
                onBack = { navController.navigateUp() },
                onNavigateToAlarms = { deviceId ->
                    navController.navigate(Screen.Alarms(deviceId))
                },
                onNavigateToDashboard = { deviceId ->
                    navController.navigate(Screen.InverterDashboard(deviceId))
                },
                onNavigateToControl = { deviceId ->
                    navController.navigate(Screen.InverterControl(deviceId))
                }
            )
        }
        composable<Screen.InverterDashboard> {
            InverterDashboardScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable<Screen.InverterControl> {
            InverterControlScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
