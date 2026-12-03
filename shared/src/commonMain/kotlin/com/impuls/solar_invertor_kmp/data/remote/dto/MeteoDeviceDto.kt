package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MeteoDeviceDto(
    @SerialName("id")
    val id: Int,
    @SerialName("key")
    val key: String,
    @SerialName("lastUpdate")
    val lastUpdate: String?,
    @SerialName("name")
    val name: String,
    @SerialName("params")
    val meteoParams: List<MeteoParam>
)