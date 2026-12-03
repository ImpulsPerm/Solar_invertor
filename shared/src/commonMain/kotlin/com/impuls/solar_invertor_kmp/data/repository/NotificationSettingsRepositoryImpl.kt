package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterNotificationSettingsDto
import com.impuls.solar_invertor_kmp.data.remote.dto.NotificationSettingsUpdateRequest
import com.impuls.solar_invertor_kmp.domain.repository.NotificationSettingsRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class NotificationSettingsRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : NotificationSettingsRepository {

    override suspend fun getNotificationSettings(): Result<List<InverterNotificationSettingsDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/notifications/settings")
        }
    }

    override suspend fun updateInverterNotificationSettings(
        inverterId: String,
        request: NotificationSettingsUpdateRequest
    ): Result<InverterNotificationSettingsDto, DataError.Network> {
        return safeKtorCall {
            client.put("$baseUrl/notifications/settings/$inverterId") {
                setBody(request)
            }
        }
    }
}
