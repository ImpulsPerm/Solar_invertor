package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class InverterDetailsCardDto(
    val deviceId: String,
    val statusName: String,
    val statusCode: Int,
    val dailyProductionKwh: Double,
    val totalProductionKwh: Double,
    val currentPvPowerWatts: Int,
)
