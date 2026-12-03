package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.FcmTokenRegisterRequest
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class FcmRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : FcmRepository {

    override suspend fun registerFcmToken(request: FcmTokenRegisterRequest): Result<String, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/fcm_manager/register") {
                setBody(request)
            }
        }
    }

    override suspend fun unregisterFcmToken(token: String): Result<Unit, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/fcm_manager/unregister") {
                parameter("token", token)
            }
        }
    }
}
