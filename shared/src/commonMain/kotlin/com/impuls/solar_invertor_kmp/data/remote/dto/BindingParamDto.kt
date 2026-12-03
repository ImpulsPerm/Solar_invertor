package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BindingParamDto(
    @SerialName("classIcon")
    val classIcon: String = "",
    @SerialName("id")
    val id: Int = 0,
    @SerialName("id_device")
    val idDevice: Int = 0,
    @SerialName("id_unit")
    val idUnit: Int = 0,
    @SerialName("inBinding")
    val inBinding: Boolean = false,
    @SerialName("label")
    val label: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("value")
    val value: String = "",
)