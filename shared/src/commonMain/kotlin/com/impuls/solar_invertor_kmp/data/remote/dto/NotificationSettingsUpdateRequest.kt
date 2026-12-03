package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificationSettingsUpdateRequest(
    @SerialName("rules")
    val rules: Map<String, Boolean>
)
