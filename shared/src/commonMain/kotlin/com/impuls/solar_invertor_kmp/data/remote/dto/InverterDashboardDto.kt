package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InverterDashboardDto(
    @SerialName("basic_info")
    val basicInfo: BasicInfoDto? = null,
    @SerialName("version_info")
    val versionInfo: VersionInfoDto? = null,
    @SerialName("electricity_generation")
    val electricityGeneration: ElectricityGenerationDto? = null,
    @SerialName("grid_status")
    val gridStatus: GridStatusDto? = null,
    @SerialName("consumption_status")
    val consumptionStatus: ConsumptionStatusDto? = null,
    @SerialName("battery_status")
    val batteryStatus: BatteryStatusDto? = null,
    @SerialName("temperature_status")
    val temperatureStatus: TemperatureStatusDto? = null,
    @SerialName("state")
    val state: InverterStateDto? = null,
    @SerialName("generator")
    val generator: GeneratorStatusDto? = null,
    @SerialName("ups_load")
    val upsLoad: UpsLoadDto? = null,
)

@Serializable
data class BasicInfoDto(
    @SerialName("serial_number")
    val serialNumber: String? = null,
    @SerialName("inverter_type")
    val inverterType: String? = null,
    @SerialName("general_settings")
    val generalSettings: String? = null,
    @SerialName("battery_voltage_type")
    val batteryVoltageType: String? = null,
    @SerialName("imei")
    val imei: String? = null,
    @SerialName("rated_power_kw")
    val ratedPowerKw: Double? = null,
    @SerialName("system_time")
    val systemTime: String? = null,
)

@Serializable
data class VersionInfoDto(
    @SerialName("protocol_version")
    val protocolVersion: String? = null,
    @SerialName("dsp_version")
    val dspVersion: String? = null,
    @SerialName("main_board_version")
    val mainBoardVersion: String? = null,
    @SerialName("hmi_version")
    val hmiVersion: String? = null,
    @SerialName("lithium_battery_version")
    val lithiumBatteryVersion: String? = null,
)

@Serializable
data class TemperatureStatusDto(
    @SerialName("battery_temperature_c")
    val batteryTemperatureC: Double? = null,
    @SerialName("dc_temperature_c")
    val dcTemperatureC: Double? = null,
    @SerialName("ac_temperature_c")
    val acTemperatureC: Double? = null,
)

@Serializable
data class InverterStateDto(
    @SerialName("inverter_status_code")
    val inverterStatusCode: Int? = null,
    @SerialName("inverter_status_text")
    val inverterStatusText: String? = null,
    @SerialName("grid_relay_closed")
    val gridRelayClosed: Boolean? = null,
    @SerialName("grid_relay_status_text")
    val gridRelayStatusText: String? = null,
)

@Serializable
data class GeneratorStatusDto(
    @SerialName("relay_on")
    val relayOn: Boolean? = null,
    @SerialName("daily_run_time_hours")
    val dailyRunTimeHours: Double? = null,
    @SerialName("frequency_hz")
    val frequencyHz: Double? = null,
    @SerialName("voltage_v")
    val voltageV: Double? = null,
    @SerialName("power_watts")
    val powerWatts: Double? = null,
    @SerialName("daily_production_kwh")
    val dailyProductionKwh: Double? = null,
    @SerialName("total_production_kwh")
    val totalProductionKwh: Double? = null,
)
