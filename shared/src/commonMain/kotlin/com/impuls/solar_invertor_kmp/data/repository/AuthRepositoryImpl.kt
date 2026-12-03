package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.LoginRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenRequest
import com.impuls.solar_invertor_kmp.domain.repository.AuthRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AuthRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Result<TokenPair, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/auth/login") {
                setBody(request)
            }
        }
    }

    override suspend fun refresh(request: TokenRequest): Result<TokenPair, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/auth/refresh") {
                setBody(request)
            }
        }
    }

    override suspend fun logout(request: TokenRequest): Result<Unit, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/auth/logout") {
                setBody(request)
            }
        }
    }
}
