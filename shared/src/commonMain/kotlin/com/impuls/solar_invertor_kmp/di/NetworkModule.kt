package com.impuls.solar_invertor_kmp.di

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenRequest
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single<HttpClient> {
        val tokenRepository = get<TokenRepository>()
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                        isLenient = true
                        encodeDefaults = true
                    }
                )
            }
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000   // установка TCP-соединения
                requestTimeoutMillis = 60_000   // весь запрос целиком (сервер ждёт инвертор)
                socketTimeoutMillis  = 60_000   // ожидание данных по уже открытому сокету
            }
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.ALL
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        val currentPair = tokenRepository.getCurrentTokenPair()
                        if (currentPair != null) {
                            BearerTokens(currentPair.accessToken, currentPair.refreshToken)
                        } else {
                            null
                        }
                    }
                    refreshTokens {
                        val currentRefresh = tokenRepository.getCurrentTokenPair()?.refreshToken ?: return@refreshTokens null
                        try {
                            val response = client.post("${ApiConstants.BASE_URL}/auth/refresh") {
                                contentType(ContentType.Application.Json)
                                setBody(TokenRequest(currentRefresh))
                                markAsRefreshTokenRequest()
                            }
                            if (response.status.value in 200..299) {
                                val tokenPair = response.body<TokenPair>()
                                tokenRepository.saveTokenPair(tokenPair)
                                BearerTokens(tokenPair.accessToken, tokenPair.refreshToken)
                            } else {
                                tokenRepository.clearTokenPair()
                                null
                            }
                        } catch (_: Exception) {
                            tokenRepository.clearTokenPair()
                            null
                        }
                    }
                }
            }
            defaultRequest {
                contentType(ContentType.Application.Json)
            }
        }
    }
}
