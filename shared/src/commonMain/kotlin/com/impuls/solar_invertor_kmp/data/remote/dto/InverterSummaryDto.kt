package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class InverterSummaryDto(
    val inverterId: String,
    val totalProductionKwh: Double,
    val totalEnergyBoughtKwh: Double,
    val maxPvPowerWatts: Int,
    val averageLoadPowerWatts: Double,
)
