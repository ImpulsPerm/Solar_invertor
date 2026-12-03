package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.data.repository.IosTokenStorage
import com.impuls.solar_invertor_kmp.data.repository.TokenStorage
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.IosDeviceInfoProvider
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformTokenStorageModule: Module = module {
    single<TokenStorage> { IosTokenStorage() }
    single<DeviceInfoProvider> { IosDeviceInfoProvider() }
}
