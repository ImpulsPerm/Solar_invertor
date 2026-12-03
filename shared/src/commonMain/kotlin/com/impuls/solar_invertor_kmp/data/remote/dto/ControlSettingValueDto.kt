package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ControlSettingValueDto(
    val setting: String? = null,
    val title: String? = null,
    val register: Int? = null,
    val value: Double? = null,
    val unit: String? = null,
    val min: Double? = null,
    val max: Double? = null,
)
