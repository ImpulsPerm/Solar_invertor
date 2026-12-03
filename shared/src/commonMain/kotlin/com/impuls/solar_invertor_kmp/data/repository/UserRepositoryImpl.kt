package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.SyncUserInvertersRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserCreateRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserDto
import com.impuls.solar_invertor_kmp.data.remote.dto.UserEditRequest
import com.impuls.solar_invertor_kmp.domain.repository.UserRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import kotlinx.serialization.json.Json

class UserRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : UserRepository {

    override suspend fun getUsers(): Result<List<UserDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/users")
        }
    }

    override suspend fun createUser(request: UserCreateRequest): Result<UserDto, DataError.Network> {
        return safeKtorCall {
            val json = Json { encodeDefaults = true }
            val jsonString = json.encodeToString(request)
            println("response 111: $jsonString")
            client.post("$baseUrl/users") {
                setBody(request)
            }
        }
    }

    override suspend fun updateUser(id: String, request: UserEditRequest): Result<UserDto, DataError.Network> {
        return safeKtorCall {
            client.put("$baseUrl/users/$id") {
                setBody(request)
            }
        }
    }

    override suspend fun deleteUser(id: String): Result<Unit, DataError.Network> {
        return safeKtorCall {
            client.delete("$baseUrl/users/$id")
        }
    }

    override suspend fun syncUserInverters(userId: String, request: SyncUserInvertersRequest): Result<Unit, DataError.Network> {
        return safeKtorCall {
            client.put("$baseUrl/users/$userId/inverters") {
                setBody(request)
            }
        }
    }
}
