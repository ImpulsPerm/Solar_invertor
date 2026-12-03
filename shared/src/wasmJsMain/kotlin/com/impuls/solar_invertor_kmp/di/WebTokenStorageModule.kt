package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.data.repository.TokenStorage
import com.impuls.solar_invertor_kmp.data.repository.WebTokenStorage
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.WebDeviceInfoProvider
import org.koin.dsl.module

val webTokenStorageModule = module {
    single<TokenStorage> { WebTokenStorage() }
    single<DeviceInfoProvider> { WebDeviceInfoProvider() }
}
