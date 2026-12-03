package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CombinedPowerPointDto(
    val timeLabel: String,
    val pvPowerWatts: Int,
    val loadPowerWatts: Int,
)
