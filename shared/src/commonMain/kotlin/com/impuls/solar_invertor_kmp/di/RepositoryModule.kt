package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.data.repository.AuthRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.FcmRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.InverterControlRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.InverterManagementRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.NotificationSettingsRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.SolarMonitoringRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.UserRepositoryImpl
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationManager
import com.impuls.solar_invertor_kmp.domain.repository.AuthRepository
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.repository.InverterControlRepository
import com.impuls.solar_invertor_kmp.domain.repository.InverterManagementRepository
import com.impuls.solar_invertor_kmp.domain.repository.NotificationSettingsRepository
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.repository.UserRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(client = get()) }
    single<UserRepository> { UserRepositoryImpl(client = get()) }
    single<InverterManagementRepository> { InverterManagementRepositoryImpl(client = get()) }
    single<InverterControlRepository> { InverterControlRepositoryImpl(client = get()) }
    single<SolarMonitoringRepository> { SolarMonitoringRepositoryImpl(client = get()) }
    single<FcmRepository> { FcmRepositoryImpl(client = get()) }
    single<NotificationSettingsRepository> { NotificationSettingsRepositoryImpl(client = get()) }
    single { PushNotificationManager() }
}
