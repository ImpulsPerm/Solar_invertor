package com.impuls.solar_invertor_kmp.di

import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformTokenStorageModule: Module = module {
    includes(dataStoreModule, androidTokenStorageModule)
}
