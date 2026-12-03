package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ElectricityGenerationDto(
    @SerialName("pv1_voltage")
    val pv1Voltage: Double? = null,
    @SerialName("pv1_current")
    val pv1Current: Double? = null,
    @SerialName("pv1_power_watts")
    val pv1PowerWatts: Double? = null,
    @SerialName("pv2_voltage")
    val pv2Voltage: Double? = null,
    @SerialName("pv2_current")
    val pv2Current: Double? = null,
    @SerialName("pv2_power_watts")
    val pv2PowerWatts: Double? = null,
    @SerialName("pv3_voltage")
    val pv3Voltage: Double? = null,
    @SerialName("pv3_current")
    val pv3Current: Double? = null,
    @SerialName("pv3_power_watts")
    val pv3PowerWatts: Double? = null,
    @SerialName("total_dc_input_power_watts")
    val totalDcInputPowerWatts: Double? = null,
    @SerialName("ac_voltage_v")
    val acVoltageV: Double? = null,
    @SerialName("ac_current_a")
    val acCurrentA: Double? = null,
    @SerialName("ac_frequency_hz")
    val acFrequencyHz: Double? = null,
    @SerialName("power_factor")
    val powerFactor: Double? = null,
    @SerialName("cumulative_production_kwh")
    val cumulativeProductionKwh: Double? = null,
    @SerialName("daily_production_kwh")
    val dailyProductionKwh: Double? = null,
    @SerialName("inverter_output_power_watts")
    val inverterOutputPowerWatts: Double? = null,
    @SerialName("grid_tie_power_watts")
    val gridTiePowerWatts: Double? = null,
    @SerialName("generator_input_as_load_enable")
    val generatorInputAsLoadEnable: Int? = null,
    @SerialName("total_inverter_reactive_power_var")
    val totalInverterReactivePowerVar: Double? = null,
)
