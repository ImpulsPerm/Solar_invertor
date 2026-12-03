package com.impuls.solar_invertor_kmp.data.remote.dto


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChartPoint(
    @SerialName("battery_charge_power_watts")
    val batteryChargePowerWatts: Int,
    @SerialName("battery_discharge_power_watts")
    val batteryDischargePowerWatts: Int,
    @SerialName("battery_soc_percent")
    val batterySocPercent: Int,
    @SerialName("generator_power_watts")
    val generatorPowerWatts: Int,
    @SerialName("home_load_power_watts")
    val homeLoadPowerWatts: Int,
    @SerialName("label")
    val label: String,
    @SerialName("pv_power_watts")
    val pvPowerWatts: Int
)