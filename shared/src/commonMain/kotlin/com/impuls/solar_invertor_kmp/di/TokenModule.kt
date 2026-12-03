package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.data.repository.TokenRepositoryImpl
import com.impuls.solar_invertor_kmp.data.repository.TokenStorage
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val tokenModule = module {
    single<TokenRepository> { TokenRepositoryImpl(tokenStorage = getOrNull<TokenStorage>()) }
}

expect val platformTokenStorageModule: Module
