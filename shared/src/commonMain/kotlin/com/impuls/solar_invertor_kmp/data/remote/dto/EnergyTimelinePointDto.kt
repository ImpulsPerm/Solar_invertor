package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class EnergyTimelinePointDto(
    val bucketTime: String,
    val dailyProductionKwh: Double,
    val dailyEnergyBoughtKwh: Double,
)
