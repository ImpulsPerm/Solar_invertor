package com.impuls.solar_invertor_kmp.domain.repository

import com.impuls.solar_invertor_kmp.data.remote.dto.AlarmResponseDto
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.CombinedPowerPointDto
import com.impuls.solar_invertor_kmp.data.remote.dto.DailyPowerPointDto
import com.impuls.solar_invertor_kmp.data.remote.dto.EnergyTimelinePointDto
import com.impuls.solar_invertor_kmp.data.remote.dto.HistoryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterAnalyticsSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDashboardDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDetailsCardDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.MeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PeriodSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.flow.Flow

interface SolarMonitoringRepository {
    suspend fun getSummaryWidgets(deviceId: String): Result<SolarSummaryDashboardDto, DataError.Network>
    suspend fun getCombinedChart24h(deviceId: String): Result<List<CombinedPowerPointDto>, DataError.Network>
    suspend fun getPowerFlow(inverterId: String): Result<PowerFlowDto, DataError.Network>
    fun getPowerFlowStream(inverterId: String): Flow<PowerFlowDto>
    suspend fun getInverterDashboard(inverterId: String): Result<InverterDashboardDto, DataError.Network>
    suspend fun getInverterAnalytics(
        deviceId: String
    ): Result<HistoryDto, DataError.Network>
    suspend fun getDevicesStatusList(): Result<List<InverterDeviceStatusDto>, DataError.Network>
    suspend fun getInverterDetailsSummary(deviceId: String): Result<InverterDetailsCardDto, DataError.Network>
    suspend fun getInverterDetailsChart(deviceId: String): Result<List<DailyPowerPointDto>, DataError.Network>
    suspend fun getTimeline(
        inverterId: String,
        start: String,
        end: String,
    ): Result<List<EnergyTimelinePointDto>, DataError.Network>
    suspend fun getSummary(
        inverterId: String,
        start: String? = null,
        end: String? = null,
    ): Result<InverterSummaryDto, DataError.Network>
    suspend fun getAlarms(
        deviceId: String,
        tab: String? = null,
        level: String? = null,
    ): Result<List<AlarmResponseDto>, DataError.Network>

    suspend fun getInverterAnalyticsSummary(
        inverterId: String,
        period: String,
        date: String?
    ): Result<InverterAnalyticsSummaryDto, DataError.Network>

    suspend fun getPeriodSummaryMetrics(
        deviceId: String,
        startTime: String,
        endTime: String
    ): Result<PeriodSummaryDto, DataError.Network>

    suspend fun syncMeteoBindings(
        inverterId: String,
        bindingRequests: List<BindingRequest>
    ): Result<PowerFlowDto, DataError.Network>

    suspend fun getfetchAllMeteoDevices(): Result<List<MeteoDeviceDto>, DataError.Network>
}
