package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PowerFlowDto(
    @SerialName("address")
    val address: String? = null,
    @SerialName("batteryCharging")
    val batteryCharging: Boolean = false,
    @SerialName("battery_power_watts")
    val batteryPowerWatts: Int = 0,
    @SerialName("battery_soc_percent")
    val batterySocPercent: Int = 0,
    @SerialName("battery_voltage")
    val batteryVoltage: Double = 0.0,
    @SerialName("generator_power_watts")
    val generatorPowerWatts: Int = 0,
    @SerialName("generator_relay_on")
    val generatorRelayOn: Boolean = false,
    @SerialName("grid_power_watts")
    val gridPowerWatts: Int = 0,
    @SerialName("inverter_internal_time")
    val inverterInternalTime: String? = null,
    @SerialName("invertor_id")
    val invertorId: String = "",
    @SerialName("is_battery_charging")
    val isBatteryCharging: Boolean = false,
    @SerialName("is_online")
    val isOnline: Boolean = false,
    @SerialName("last_generator_on_time")
    val lastGeneratorOnTime: String? = null,
    @SerialName("last_generator_off_time")
    val lastGeneratorOffTime: String? = null,
    @SerialName("generator_run_duration_seconds")
    val generatorRunDurationSeconds: Long? = null,
    @SerialName("load_power_watts")
    val loadPowerWatts: Int = 0,
    @SerialName("meteo_devices")
    val bindingMeteoDeviceDtos: List<BindingMeteoDeviceDto>? = null,
    @SerialName("online")
    val online: Boolean = false,
    @SerialName("pv_power_watts")
    val pvPowerWatts: Int = 0,
    @SerialName("status_work")
    val statusWork: Int = 0,
    @SerialName("generator_frequency")
    val generatorFrequency: Double = 0.0,
    @SerialName("grid_frequency")
    val gridFrequency: Double = 0.0,
    @SerialName("generator_voltage")
    val generatorVoltage: Double = 0.0,
    @SerialName("grid_voltage")
    val gridVoltage: Double = 0.0,
    @SerialName("weather")
    val weatherData: WeatherData? = null,
)

@Serializable
data class WeatherData(
    @SerialName("temperature")
    val temperature: Double = 0.0,
    @SerialName("weatherCode")
    val weatherCode: Int = 0,
    @SerialName("timezone")
    val timezone: String = "",
)