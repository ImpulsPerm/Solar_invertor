package com.impuls.solar_invertor_kmp.domain.update

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NoOpAppUpdateManager : AppUpdateManager {
    override val isSupported: Boolean = false
    override val currentVersion: String = ""
    override val updateState: StateFlow<UpdateState> = MutableStateFlow(UpdateState.Idle)
    override val pendingOpenUpdate: StateFlow<Boolean> = MutableStateFlow(false)

    override fun checkForUpdates() {}
    override fun startUpdate(inBackground: Boolean) {}
}
