package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.ControlLogEntryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlResultDto
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlSettingValueDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorAutoStartRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.GeneratorForceRequestDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterCurrentLimitCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterGridSellCommandDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterPowerCommandDto
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface InverterControlRepository {
    suspend fun getSettings(deviceId: String): Result<List<ControlSettingValueDto>, DataError.Network>
    suspend fun getLog(deviceId: String, limit: Int = 50): Result<List<ControlLogEntryDto>, DataError.Network>
    suspend fun setChargeCurrent(deviceId: String, command: InverterCurrentLimitCommandDto): Result<ControlResultDto, DataError.Network>
    suspend fun setDischargeCurrent(deviceId: String, command: InverterCurrentLimitCommandDto): Result<ControlResultDto, DataError.Network>
    suspend fun setGridSellPower(deviceId: String, command: InverterGridSellCommandDto): Result<ControlResultDto, DataError.Network>
    suspend fun setGeneratorAutoStart(deviceId: String, command: GeneratorAutoStartRequestDto): Result<List<ControlResultDto>, DataError.Network>
    suspend fun forceGenerator(deviceId: String, command: GeneratorForceRequestDto): Result<ControlResultDto, DataError.Network>
    suspend fun controlPower(deviceId: String, command: InverterPowerCommandDto): Result<ControlResultDto, DataError.Network>
}
