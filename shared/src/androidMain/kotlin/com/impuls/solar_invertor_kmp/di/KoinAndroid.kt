package com.impuls.solar_invertor_kmp.di

import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.module.Module

/**
 * Инициализация Koin со всеми модулями для Android (включая DataStore и Ktor)
 */
fun initKoinAndroid(context: Context, additionalModules: List<Module> = emptyList()) {
    initKoin(
        additionalModules = additionalModules,
        appDeclaration = {
            androidContext(context)
            androidLogger()
        }
    )
}
