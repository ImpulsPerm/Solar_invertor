package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.domain.update.AppUpdateManager
import com.impuls.solar_invertor_kmp.domain.update.NoOpAppUpdateManager
import com.impuls.solar_invertor_kmp.ui.screens.alarm.AlarmsViewModel
import com.impuls.solar_invertor_kmp.ui.screens.control.InverterControlViewModel
import com.impuls.solar_invertor_kmp.ui.screens.device.DeviceViewModel
import com.impuls.solar_invertor_kmp.ui.screens.devices.DevicesViewModel
import com.impuls.solar_invertor_kmp.ui.screens.home.HomeViewModel
import com.impuls.solar_invertor_kmp.ui.screens.inverter.InverterDashboardViewModel
import com.impuls.solar_invertor_kmp.ui.screens.login.LoginViewModel
import com.impuls.solar_invertor_kmp.ui.screens.splash.SplashViewModel
import com.impuls.solar_invertor_kmp.ui.screens.summary.SummaryViewModel
import com.impuls.solar_invertor_kmp.ui.screens.users.UsersViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val viewModelModule = module {
    factory { SplashViewModel(get(), get()) }
    factory { LoginViewModel(get(), get(), get(), get()) }
    factory { HomeViewModel(get(), get(), get(), get()) }
    factory { DevicesViewModel(get(), get(), get(), get()) }
    factory { DeviceViewModel(get(), get(),get()) }
    factory { AlarmsViewModel(get(), get()) }
    factory { InverterDashboardViewModel(get(), get()) }
    factory { SummaryViewModel(get(), get()) }
    factory { UsersViewModel(get(), get(), get()) }
    factory { InverterControlViewModel(get(), get(), get()) }
}

val updateModule = module {
    single<AppUpdateManager> { NoOpAppUpdateManager() }
}

val sharedModules = listOf(
    networkModule,
    repositoryModule,
    tokenModule,
    platformTokenStorageModule,
    viewModelModule,
    updateModule,
)

/**
 * Функция инициализации Koin для мультиплатформенного приложения.
 * 
 * @param additionalModules Дополнительные платформенные модули
 * @param appDeclaration Конфигурация Koin (например, androidContext(this) в Android Application)
 */
fun initKoin(
    additionalModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    startKoin {
        appDeclaration()
        modules(sharedModules + additionalModules)
    }
}
