package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HistoryDto(
    @SerialName("chartPoints")
    val chartPoints: List<ChartPointDto>,
    @SerialName("totalPeriodConsumptionKwh")
    val totalPeriodConsumptionKwh: Double,
    @SerialName("totalPeriodProductionKwh")
    val totalPeriodProductionKwh: Double
)