package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BindingMeteoDeviceDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("inBinding")
    val inBinding: Boolean = false,
    @SerialName("key")
    val key: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("params")
    val bindingParamDtos: List<BindingParamDto> = emptyList()
)