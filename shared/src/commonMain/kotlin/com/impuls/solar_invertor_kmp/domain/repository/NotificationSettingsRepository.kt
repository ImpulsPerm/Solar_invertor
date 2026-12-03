package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.InverterNotificationSettingsDto
import com.impuls.solar_invertor_kmp.data.remote.dto.NotificationSettingsUpdateRequest
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result

interface NotificationSettingsRepository {
    suspend fun getNotificationSettings(): Result<List<InverterNotificationSettingsDto>, DataError.Network>
    suspend fun updateInverterNotificationSettings(
        inverterId: String,
        request: NotificationSettingsUpdateRequest
    ): Result<InverterNotificationSettingsDto, DataError.Network>
}
