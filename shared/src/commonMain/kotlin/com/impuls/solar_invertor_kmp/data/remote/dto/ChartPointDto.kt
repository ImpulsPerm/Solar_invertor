package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChartPointDto(
    @SerialName("label")
    val label: String,
    @SerialName("loadConsumptionKwh")
    val loadConsumptionKwh: Double,
    @SerialName("pvProductionKwh")
    val pvProductionKwh: Double
)