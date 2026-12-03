package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AlarmResponseDto(
    val id: Long,
    val code: Int,
    val levelLabel: String,
    val description: String,
    val timeLabel: String,
    @SerialName("active")
    val isActive: Boolean,
)
