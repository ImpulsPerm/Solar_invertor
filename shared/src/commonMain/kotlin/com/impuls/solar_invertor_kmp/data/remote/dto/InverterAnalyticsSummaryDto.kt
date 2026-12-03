package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterAnalyticsSummaryDto(
    @SerialName("chart_points")
    val chartPoints: List<ChartPoint>,
    @SerialName("period_counters")
    val periodCounters: PeriodCounters
)