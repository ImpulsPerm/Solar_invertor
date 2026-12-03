package com.impuls.solar_invertor_kmp.update

import android.content.Context
import com.edurda77.download_install.model.UpdateConfig
import com.edurda77.download_install.refresher.Refresher
import com.edurda77.download_install.utils.DownloadStatus
import com.edurda77.download_install.utils.ResultDownloadWork
import com.edurda77.download_install.utils.getCurrentAppVersionName
import com.edurda77.download_install.utils.isNewVersionAvailable
import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.domain.update.UpdateState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AndroidAppUpdateManager(
    private val refresher: Refresher,
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) : AppUpdateManager {

    override val isSupported: Boolean = true

    override val currentVersion: String
        get() = context.getCurrentAppVersionName() ?: "1.001"

    private var cachedLatestVersion: String? = null
    private var cachedAppName: String? = null

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _pendingOpenUpdate = MutableStateFlow(false)
    override val pendingOpenUpdate: StateFlow<Boolean> = _pendingOpenUpdate.asStateFlow()

    private val updateConfig = UpdateConfig(
        versionUrl = "https://apps.kvadroks.ru/api/links/95ee28f5-2e4c-4a8f-a3e4-f966a286f70f/version",
        downloadUrl = "https://apps.kvadroks.ru/api/links/95ee28f5-2e4c-4a8f-a3e4-f966a286f70f/file",
        downloadedFileName = "solar_inverter_update.apk",
        checkIntervalHours = 6L,
    )

    override fun checkForUpdates() {
        _updateState.value = UpdateState.Checking
        scope.launch {
            when (val result = refresher.getLastVersion(updateConfig)) {
                is ResultDownloadWork.Success -> {
                    val lastVersionApp = result.data
                    cachedLatestVersion = lastVersionApp.lastVersion
                    cachedAppName = lastVersionApp.name

                    if (isNewVersionAvailable(currentVersion, lastVersionApp.lastVersion)) {
                        _updateState.value = UpdateState.UpdateAvailable(
                            latestVersion = lastVersionApp.lastVersion,
                            appName = lastVersionApp.name
                        )
                    } else {
                        _updateState.value = UpdateState.UpToDate
                    }
                }
                is ResultDownloadWork.Error -> {
                    _updateState.value = UpdateState.Error("Не удалось проверить наличие обновлений")
                }
            }
        }
    }

    override fun startUpdate(inBackground: Boolean) {
        _updateState.value = UpdateState.Downloading(0)
        scope.launch {
            val updateFlow = if (inBackground) {
                refresher.updateInBackground(updateConfig)
            } else {
                refresher.updateInApp(updateConfig)
            }

            updateFlow.collect { status ->
                when (status) {
                    is DownloadStatus.Started -> {
                        _updateState.value = UpdateState.Downloading(0)
                    }
                    is DownloadStatus.InProgress -> {
                        _updateState.value = UpdateState.Downloading(status.percentage)
                    }
                    is DownloadStatus.Success -> {
                        _updateState.value = UpdateState.Success
                    }
                    is DownloadStatus.Error -> {
                        _updateState.value = UpdateState.Error("Ошибка при скачивании обновления")
                    }
                }
            }
        }
    }

    override fun scheduleBackgroundChecks() {
        refresher.schedulePeriodicUpdateCheck(updateConfig)
    }

    override fun checkUpdatesInBackground(forceNotify: Boolean) {
        refresher.checkUpdatesInBackground(
            config = updateConfig,
            forceNotify = forceNotify
        )
    }

    override fun requestOpenUpdateScreen() {
        _pendingOpenUpdate.value = true
    }

    override fun consumeOpenUpdateRequest() {
        _pendingOpenUpdate.value = false
    }
}
