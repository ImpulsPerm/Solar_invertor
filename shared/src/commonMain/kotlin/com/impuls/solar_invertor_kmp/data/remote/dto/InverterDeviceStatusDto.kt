package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterDeviceStatusDto(
    val deviceId: String,
    val name: String,
    val brand: String,
    val ipAddress: String,
    @SerialName("online")
    val isOnline: Boolean,
)
