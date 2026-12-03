package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ControlResultDto(
    val status: String? = null,
    val setting: String? = null,
    val title: String? = null,
    val register: Int? = null,
    @SerialName("old_value") val oldValue: Double? = null,
    @SerialName("new_value") val newValue: Double? = null,
    val unit: String? = null,
    val changed: Boolean? = null,
)
