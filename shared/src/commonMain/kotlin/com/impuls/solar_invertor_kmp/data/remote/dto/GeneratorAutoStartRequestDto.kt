package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeneratorAutoStartRequestDto(
    @SerialName("start_voltage") val startVoltage: Double? = null,
    @SerialName("start_soc") val startSoc: Int? = null,
    @SerialName("charge_current") val chargeCurrent: Int? = null,
    @SerialName("charge_enabled") val chargeEnabled: Boolean? = null,
    @SerialName("max_run_time_hours") val maxRunTimeHours: Double? = null,
)
