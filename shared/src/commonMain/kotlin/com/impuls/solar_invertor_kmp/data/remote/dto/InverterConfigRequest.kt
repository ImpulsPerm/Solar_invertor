package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterConfigRequest (
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("brand")
    val brand: String,
    @SerialName("ip_address")
    val ipAddress: String,
    @SerialName("port")
    val port: Int,
    @SerialName("slave_id")
    val slaveId: Int,
    @SerialName("name")
    val name: String,
    @SerialName("address")
    val address: String,
    @SerialName("latitude")
    val latitude: Double,
    @SerialName("longitude")
    val longitude: Double,
    @SerialName("bindings")
    val bindings: List<BindingRequest>,
)