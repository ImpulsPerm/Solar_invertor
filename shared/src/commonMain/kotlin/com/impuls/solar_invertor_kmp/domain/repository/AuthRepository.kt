package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.LoginRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenPair
import com.impuls.solar_invertor_kmp.data.remote.dto.TokenRequest
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface AuthRepository {
    suspend fun login(request: LoginRequest): Result<TokenPair, DataError.Network>
    suspend fun refresh(request: TokenRequest): Result<TokenPair, DataError.Network>
    suspend fun logout(request: TokenRequest): Result<Unit, DataError.Network>
}
