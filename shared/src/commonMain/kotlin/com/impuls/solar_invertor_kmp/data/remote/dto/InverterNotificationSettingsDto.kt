package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterNotificationSettingsDto(
    @SerialName("inverterId")
    val inverterId: String,
    @SerialName("inverterName")
    val inverterName: String,
    @SerialName("enabled")
    val enabled: Boolean,
    @SerialName("rules")
    val rules: List<NotificationRuleSettingDto> = emptyList()
)
