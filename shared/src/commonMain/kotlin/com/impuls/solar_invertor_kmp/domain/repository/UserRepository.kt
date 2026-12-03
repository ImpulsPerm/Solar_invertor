package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.SyncUserInvertersRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserCreateRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserDto
import com.impuls.solar_invertor_kmp.data.remote.dto.UserEditRequest
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface UserRepository {
    suspend fun getUsers(): Result<List<UserDto>, DataError.Network>
    suspend fun createUser(request: UserCreateRequest): Result<UserDto, DataError.Network>
    suspend fun updateUser(id: String, request: UserEditRequest): Result<UserDto, DataError.Network>
    suspend fun deleteUser(id: String): Result<Unit, DataError.Network>
    suspend fun syncUserInverters(userId: String, request: SyncUserInvertersRequest): Result<Unit, DataError.Network>
}
