package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MeteoParam(
    @SerialName("classIcon")
    val classIcon: String,
    @SerialName("id")
    val id: Int,
    @SerialName("id_device")
    val idDevice: Int,
    @SerialName("id_unit")
    val idUnit: Int,
    @SerialName("label")
    val label: String,
    @SerialName("name")
    val name: String,
    @SerialName("value")
    val value: String
)