package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PeriodSummaryDto(
    @JsonNames("consumption_kwh", "consumptionKwh")
    val consumptionKwh: Double? = null,
    @JsonNames("production_kwh", "productionKwh")
    val productionKwh: Double? = null
)
