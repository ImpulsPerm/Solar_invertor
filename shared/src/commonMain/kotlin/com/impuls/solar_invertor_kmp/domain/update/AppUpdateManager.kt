package com.impuls.solar_invertor_kmp.domain.update

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpdateAvailable(val latestVersion: String, val appName: String) : UpdateState
    data object UpToDate : UpdateState
    data class Downloading(val progress: Int) : UpdateState
    data object Success : UpdateState
    data class Error(val message: String) : UpdateState
}

interface AppUpdateManager {
    val isSupported: Boolean get() = false
    val currentVersion: String get() = ""
    val updateState: StateFlow<UpdateState>
    val pendingOpenUpdate: StateFlow<Boolean> get() = MutableStateFlow(false)

    fun checkForUpdates()
    fun startUpdate(inBackground: Boolean = false)
    fun scheduleBackgroundChecks() {}
    fun checkUpdatesInBackground(forceNotify: Boolean = false) {}
    fun requestOpenUpdateScreen() {}
    fun consumeOpenUpdateRequest() {}
}
