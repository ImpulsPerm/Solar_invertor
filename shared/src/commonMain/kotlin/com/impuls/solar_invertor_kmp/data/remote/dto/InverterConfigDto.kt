package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterConfigDto(
    @SerialName("device_id") val deviceId: String,
    val brand: String,
    @SerialName("ip_address") val ipAddress: String,
    val port: Int,
    @SerialName("slave_id") val slaveId: Int,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("bindings")
    val bindings: List<UserInverterBindingDto> = emptyList(),
)

@Serializable
data class UserInverterBindingDto(
    val id: String? = null,
    @SerialName("user_id")
    val userId: String? = null,
    @SerialName("inverter_id")
    val inverterId: String? = null,
    @SerialName("meteo_device_id")
    val meteoDeviceId: Long = 0L,
    @SerialName("param_id")
    val paramId: Long = 0L,
)
