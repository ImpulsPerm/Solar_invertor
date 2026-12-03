package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GridStatusDto(
    @SerialName("grid_status_text")
    val gridStatusText: String? = null,
    @SerialName("grid_voltage_l1")
    val gridVoltageL1: Double? = null,
    @SerialName("total_grid_power_watts")
    val totalGridPowerWatts: Double? = null,
    @SerialName("grid_type")
    val gridType: String? = null,
    @SerialName("grid_current_a")
    val gridCurrentA: Double? = null,
    @SerialName("external_ct_power_watts")
    val externalCtPowerWatts: Double? = null,
    @SerialName("grid_frequency_hz")
    val gridFrequencyHz: Double? = null,
    @SerialName("internal_power_watts")
    val internalPowerWatts: Double? = null,
    @SerialName("cumulative_grid_feed_in_kwh")
    val cumulativeGridFeedInKwh: Double? = null,
    @SerialName("daily_grid_feed_in_kwh")
    val dailyGridFeedInKwh: Double? = null,
    @SerialName("cumulative_energy_purchased_kwh")
    val cumulativeEnergyPurchasedKwh: Double? = null,
    @SerialName("daily_energy_purchased_kwh")
    val dailyEnergyPurchasedKwh: Double? = null,
)
