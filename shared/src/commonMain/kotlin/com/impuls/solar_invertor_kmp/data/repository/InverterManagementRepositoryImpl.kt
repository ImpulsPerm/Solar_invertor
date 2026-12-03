package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserInvertorDto
import com.impuls.solar_invertor_kmp.domain.repository.InverterManagementRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class InverterManagementRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : InverterManagementRepository {

    override suspend fun getAllInverters(): Result<List<InverterConfigDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/management/inverters")
        }
    }

    override suspend fun getAllInvertersAll(): Result<List<InverterConfigDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/management/inverters/all")
        }
    }

    override suspend fun getUsersInverters(): Result<List<UserInvertorDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/management/inverters/usersInvertors")
        }
    }

    override suspend fun getInverterById(deviceId: String): Result<InverterConfigDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/management/inverters/$deviceId")
        }
    }

    override suspend fun addInverter(config: InverterConfigRequest): Result<InverterConfigDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/management/inverters") {
                setBody(config)
            }
        }
    }

    override suspend fun updateInverter(config: InverterConfigRequest): Result<InverterConfigDto, DataError.Network> {
        return safeKtorCall {
            client.put("$baseUrl/management/inverters/${config.deviceId}") {
                setBody(config)
            }
        }
    }

    override suspend fun deleteInverter(deviceId: String): Result<Unit, DataError.Network> {
        return safeKtorCall {
            client.delete("$baseUrl/management/inverters/$deviceId")
        }
    }
}
