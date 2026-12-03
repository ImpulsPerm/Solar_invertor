package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.FcmTokenRegisterRequest
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface FcmRepository {
    suspend fun registerFcmToken(request: FcmTokenRegisterRequest): Result<String, DataError.Network>
    suspend fun unregisterFcmToken(token: String): Result<Unit, DataError.Network>
}
