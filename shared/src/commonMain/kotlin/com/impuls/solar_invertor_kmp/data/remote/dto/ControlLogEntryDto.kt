package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ControlLogEntryDto(
    @SerialName("created_at") val createdAt: String? = null,
    val actor: String? = null,
    val setting: String? = null,
    val register: Int? = null,
    @SerialName("old_value") val oldValue: Double? = null,
    @SerialName("requested_value") val requestedValue: Double? = null,
    @SerialName("read_back_value") val readBackValue: Double? = null,
    val unit: String? = null,
    val result: String? = null,
    @SerialName("error_message") val errorMessage: String? = null,
)
