package com.impuls.solar_invertor_kmp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.impuls.solar_invertor_kmp.data.repository.AndroidTokenStorage
import com.impuls.solar_invertor_kmp.data.repository.TokenStorage
import com.impuls.solar_invertor_kmp.domain.utils.AndroidDeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

const val DATASTORE_FILE_NAME = "solar_inverter_settings.preferences_pb"

val dataStoreModule = module {
    single<DataStore<Preferences>> {
        createDataStore(androidContext())
    }
}

val androidTokenStorageModule = module {
    single<TokenStorage> { AndroidTokenStorage(get()) }
    single<DeviceInfoProvider> { AndroidDeviceInfoProvider(get()) }
}

fun createDataStore(context: Context): DataStore<Preferences> {
    return PreferenceDataStoreFactory.createWithPath(
        produceFile = {
            context.preferencesDataStoreFile(DATASTORE_FILE_NAME).absolutePath.toPath()
        }
    )
}
