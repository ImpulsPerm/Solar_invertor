package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PeriodCounters(
    @SerialName("period_consumption_kwh")
    val periodConsumptionKwh: Double,
    @SerialName("period_production_kwh")
    val periodProductionKwh: Double
)