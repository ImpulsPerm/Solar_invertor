package com.impuls.solar_invertor_kmp.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    // Root screens
    @Serializable
    data object Splash : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object Main : Screen

    // Main tabs
    @Serializable
    data object Home : Screen

    @Serializable
    data object Device : Screen

    @Serializable
    data object Summary : Screen

    @Serializable
    data object Menu : Screen

    // Sub-screens
    @Serializable
    data object Users : Screen

    @Serializable
    data class Alarms(val deviceId: String) : Screen

    @Serializable
    data class DeviceDetails(val deviceId: String) : Screen

    @Serializable
    data class InverterDashboard(val deviceId: String) : Screen

    @Serializable
    data class InverterControl(val deviceId: String) : Screen
}

