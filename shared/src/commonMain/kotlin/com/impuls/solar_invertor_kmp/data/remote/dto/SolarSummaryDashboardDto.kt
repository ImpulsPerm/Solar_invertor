package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SolarSummaryDashboardDto(
    val dailyProductionKwh: Double,
    val dailyConsumptionKwh: Double,
    val daysInOperation: Long,
    val totalProductionKwh: Double,
    val co2ReductionKg: Double,
    val treesPlantedCount: Int,
    val dailyBatteryChargeKwh: Double,
    val dailyBatteryDischargeKwh: Double
)
