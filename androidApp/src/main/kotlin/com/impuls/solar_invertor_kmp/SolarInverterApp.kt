package com.impuls.solar_invertor_kmp

import android.app.Application
import com.edurda77.download_install.DownloadProvider
import com.edurda77.download_install.downloader.DownloadRepository
import com.edurda77.download_install.installer.Installer
import com.edurda77.download_install.refresher.Refresher
import com.impuls.solar_invertor_kmp.di.initKoinAndroid
import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.update.AndroidAppUpdateManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.dsl.module

val androidAppModule = module {
    single<DownloadRepository> {
        DownloadProvider.provideDownloader(
            httpClient = DownloadProvider.provideHttpClient(),
            application = get()
        )
    }
    single<Installer> {
        DownloadProvider.provideInstaller(application = get())
    }
    single<Refresher> {
        DownloadProvider.provideRefresher(application = get(), downloadRepository = get(), installer = get())
    }
    single<AppUpdateManager> {
        AndroidAppUpdateManager(refresher = get(), context = get())
    }
}

class SolarInverterApp : Application(), KoinComponent {
    private val appUpdateManager: AppUpdateManager by inject()

    override fun onCreate() {
        super.onCreate()
        initKoinAndroid(this, listOf(androidAppModule))
        appUpdateManager.scheduleBackgroundChecks()
        appUpdateManager.checkUpdatesInBackground(forceNotify = false)
    }
}
