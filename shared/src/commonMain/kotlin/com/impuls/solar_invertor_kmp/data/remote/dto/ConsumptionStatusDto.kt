package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConsumptionStatusDto(
    @SerialName("load_voltage_l1")
    val loadVoltageL1: Double? = null,
    @SerialName("total_consumption_power_watts")
    val totalConsumptionPowerWatts: Double? = null,
    @SerialName("daily_consumption_kwh")
    val dailyConsumptionKwh: Double? = null,
    @SerialName("cumulative_consumption_kwh")
    val cumulativeConsumptionKwh: Double? = null,
)
