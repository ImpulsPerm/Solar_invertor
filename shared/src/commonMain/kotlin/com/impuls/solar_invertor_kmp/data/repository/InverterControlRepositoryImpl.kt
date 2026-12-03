package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlLogEntryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlResultDto
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlSettingValueDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorAutoStartRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorForceRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterCurrentLimitCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterGridSellCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterPowerCommandDto
import com.impuls.solar_invertor_kmp.domain.repository.InverterControlRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class InverterControlRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : InverterControlRepository {

    override suspend fun getSettings(deviceId: String): Result<List<ControlSettingValueDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/inverter/$deviceId/control/settings")
        }
    }

    override suspend fun getLog(deviceId: String, limit: Int): Result<List<ControlLogEntryDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/inverter/$deviceId/control/log") {
                parameter("limit", limit)
            }
        }
    }

    override suspend fun setChargeCurrent(
        deviceId: String,
        command: InverterCurrentLimitCommandDto,
    ): Result<ControlResultDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/charge-current") {
                setBody(command)
            }
        }
    }

    override suspend fun setDischargeCurrent(
        deviceId: String,
        command: InverterCurrentLimitCommandDto,
    ): Result<ControlResultDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/discharge-current") {
                setBody(command)
            }
        }
    }

    override suspend fun setGridSellPower(
        deviceId: String,
        command: InverterGridSellCommandDto,
    ): Result<ControlResultDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/grid-sell") {
                setBody(command)
            }
        }
    }

    override suspend fun setGeneratorAutoStart(
        deviceId: String,
        command: GeneratorAutoStartRequestDto,
    ): Result<List<ControlResultDto>, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/generator/auto-start") {
                setBody(command)
            }
        }
    }

    override suspend fun forceGenerator(
        deviceId: String,
        command: GeneratorForceRequestDto,
    ): Result<ControlResultDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/generator/force") {
                setBody(command)
            }
        }
    }

    override suspend fun controlPower(
        deviceId: String,
        command: InverterPowerCommandDto,
    ): Result<ControlResultDto, DataError.Network> {
        return safeKtorCall {
            client.post("$baseUrl/inverter/$deviceId/control/power") {
                setBody(command)
            }
        }
    }
}
