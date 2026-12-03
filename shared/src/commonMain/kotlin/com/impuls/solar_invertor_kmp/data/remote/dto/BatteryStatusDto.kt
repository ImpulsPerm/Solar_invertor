package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BatteryStatusDto(
    @SerialName("battery_status_text")
    val batteryStatusText: String? = null,
    @SerialName("battery_voltage")
    val batteryVoltage: Double? = null,
    @SerialName("battery_current")
    val batteryCurrent: Double? = null,
    @SerialName("battery_power_watts")
    val batteryPowerWatts: Double? = null,
    @SerialName("battery_soc_percent")
    val batterySocPercent: Double? = null,
    @SerialName("battery_rated_capacity_ah")
    val batteryRatedCapacityAh: Double? = null,
    @SerialName("total_charging_energy_kwh")
    val totalChargingEnergyKwh: Double? = null,
    @SerialName("total_discharging_energy_kwh")
    val totalDischargingEnergyKwh: Double? = null,
    @SerialName("daily_charging_energy_kwh")
    val dailyChargingEnergyKwh: Double? = null,
    @SerialName("daily_discharging_energy_kwh")
    val dailyDischargingEnergyKwh: Double? = null,
    @SerialName("battery_type")
    val batteryType: String? = null,
    @SerialName("battery_mode")
    val batteryMode: String? = null,
)
