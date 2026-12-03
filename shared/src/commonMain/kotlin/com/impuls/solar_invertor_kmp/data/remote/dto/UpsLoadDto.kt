package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpsLoadDto(
    @SerialName("ups_load_power_watts")
    val upsLoadPowerWatts: Double? = null,
)
