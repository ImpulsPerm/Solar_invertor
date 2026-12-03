package com.impuls.solar_invertor_kmp.data.repository

import com.impuls.solar_invertor_kmp.data.remote.ApiConstants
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
import com.impuls.solar_invertor_kmp.data.remote.dto.SyncBindingsRequest
import com.impuls.solar_invertor_kmp.domain.repository.SolarMonitoringRepository
import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.safeKtorCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.prepareGet
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.milliseconds

class SolarMonitoringRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = ApiConstants.BASE_URL,
) : SolarMonitoringRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun getPowerFlowStream(inverterId: String): Flow<PowerFlowDto> = flow {
        while (currentCoroutineContext().isActive) {
            try {
                client.prepareGet("$baseUrl/live/stream/$inverterId") {
                    header(HttpHeaders.Accept, "text/event-stream")
                }.execute { response ->
                    val channel: ByteReadChannel = response.body()
                    var currentEventType: String? = null

                    while (!channel.isClosedForRead && currentCoroutineContext().isActive) {
                        val line = channel.readUTF8Line() ?: break
                        val trimmed = line.trim()

                        if (trimmed.startsWith("event:")) {
                            currentEventType = trimmed.removePrefix("event:").trim()
                        } else if (trimmed.startsWith("data:")) {
                            val jsonText = trimmed.removePrefix("data:").trim()
                            if (jsonText.isNotBlank()) {
                                if (currentEventType == null || currentEventType == "power-flow") {
                                    try {
                                        val dto = json.decodeFromString<PowerFlowDto>(jsonText)
                                        emit(dto)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            currentEventType = null
                        } else if (trimmed.isEmpty()) {
                            currentEventType = null
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
            delay(3000L.milliseconds)
        }
    }

    override suspend fun getSummaryWidgets(deviceId: String): Result<SolarSummaryDashboardDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/summary/$deviceId/widgets")
        }
    }

    override suspend fun getCombinedChart24h(deviceId: String): Result<List<CombinedPowerPointDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/summary/$deviceId/combined-chart")
        }
    }

    override suspend fun getPowerFlow(inverterId: String): Result<PowerFlowDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/live/power-flow/$inverterId")
        }
    }

    override suspend fun getfetchAllMeteoDevices(): Result<List<MeteoDeviceDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/meteo/bindings/all")
        }
    }

    override suspend fun syncMeteoBindings(
        inverterId: String,
        bindingRequests: List<BindingRequest>
    ): Result<PowerFlowDto, DataError.Network> {
        return safeKtorCall {
            val request = SyncBindingsRequest(
                bindings = bindingRequests
            )
            client.put("$baseUrl/meteo/bindings/$inverterId") {
                setBody(request)
            }
        }
    }

    override suspend fun getInverterDashboard(inverterId: String): Result<InverterDashboardDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/inverter/$inverterId/detail")
        }
    }

    override suspend fun getInverterAnalytics(
        deviceId: String,
    ): Result<HistoryDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/history/$deviceId/analytics")
        }
    }

    override suspend fun getDevicesStatusList(): Result<List<InverterDeviceStatusDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/devices/status-list")
        }
    }

    override suspend fun getInverterAnalyticsSummary(
        inverterId: String,
        period: String, //day, month, year, all
        date: String? // Выбранная дата на календаре, формат: "day - 2026-10-16", "month - 2026-10", "year - 2026"
    ): Result<InverterAnalyticsSummaryDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/inverter/$inverterId/dashboard") {
                parameter("period", period)
                date?.let { parameter("date", it) }
            }
        }
    }

    override suspend fun getInverterDetailsSummary(deviceId: String): Result<InverterDetailsCardDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/devices/details/$deviceId/summary")
        }
    }

    override suspend fun getInverterDetailsChart(deviceId: String): Result<List<DailyPowerPointDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/devices/details/$deviceId/chart-24h")
        }
    }

    override suspend fun getTimeline(
        inverterId: String,
        start: String,
        end: String,
    ): Result<List<EnergyTimelinePointDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/analytics/$inverterId/timeline") {
                parameter("start", start)
                parameter("end", end)
            }
        }
    }

    override suspend fun getSummary(
        inverterId: String,
        start: String?,
        end: String?,
    ): Result<InverterSummaryDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/analytics/$inverterId/summary") {
                start?.let { parameter("start", it) }
                end?.let { parameter("end", it) }
            }
        }
    }

    override suspend fun getAlarms(
        deviceId: String,
        tab: String?,
        level: String?,
    ): Result<List<AlarmResponseDto>, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/alarms/$deviceId") {
                tab?.let { parameter("tab", it) }
                level?.let { parameter("level", it) }
            }
        }
    }

    override suspend fun getPeriodSummaryMetrics(
        deviceId: String,
        startTime: String,
        endTime: String
    ): Result<PeriodSummaryDto, DataError.Network> {
        return safeKtorCall {
            client.get("$baseUrl/summary/$deviceId/summary") {
                parameter("startTime", startTime)
                parameter("endTime", endTime) }
            }
        }
}
