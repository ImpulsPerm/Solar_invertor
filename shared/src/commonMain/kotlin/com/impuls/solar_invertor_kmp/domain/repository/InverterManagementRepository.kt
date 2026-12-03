package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserInvertorDto
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface InverterManagementRepository {
    suspend fun getAllInverters(): Result<List<InverterConfigDto>, DataError.Network>
    suspend fun getAllInvertersAll(): Result<List<InverterConfigDto>, DataError.Network>
    suspend fun getUsersInverters(): Result<List<UserInvertorDto>, DataError.Network>
    suspend fun addInverter(config: InverterConfigRequest): Result<InverterConfigDto, DataError.Network>
    suspend fun updateInverter(config: InverterConfigRequest): Result<InverterConfigDto, DataError.Network>
    suspend fun deleteInverter(deviceId: String): Result<Unit, DataError.Network>
    suspend fun getInverterById(deviceId: String): Result<InverterConfigDto, DataError.Network>
}
