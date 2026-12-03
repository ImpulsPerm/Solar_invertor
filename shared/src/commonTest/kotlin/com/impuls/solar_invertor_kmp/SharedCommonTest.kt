package com.impuls.solar_invertor_kmp

import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.domain.utils.calculateGeneratorRuntimeSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatDateTimeToHhMmDdMmYyyy
import com.impuls.solar_invertor_kmp.domain.utils.formatDurationSeconds
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun formatUtcTimestampToSiteTimeZone() {
        assertEquals(
            "08:18 30-11-2026",
            formatDateTimeToHhMmDdMmYyyy("2026-11-30T03:18:00Z", "Asia/Tashkent")
        )
        assertEquals(
            "02:40 30-11-2026",
            formatDateTimeToHhMmDdMmYyyy("2026-11-29T21:40:00Z", "Asia/Tashkent")
        )
        assertEquals(
            "08:43 30-11-2026",
            formatDateTimeToHhMmDdMmYyyy("2026-11-30T08:43:00", "Asia/Tashkent")
        )
    }

    @Test
    fun formatDurationFormatsSecondsProperly() {
        assertEquals("25\u00A0мин", formatDurationSeconds(1500))
        assertEquals("1\u00A0ч 25\u00A0мин", formatDurationSeconds(5100))
        assertEquals("2\u00A0ч", formatDurationSeconds(7200))
        assertEquals("1\u00A0д 2\u00A0ч", formatDurationSeconds(93600))
        assertEquals("45\u00A0сек", formatDurationSeconds(45))
    }

    @Test
    fun calculateGeneratorRuntimePrefersServerDuration() {
        assertEquals(
            1500L,
            calculateGeneratorRuntimeSeconds(
                generatorRunDurationSeconds = 1500L,
                lastGeneratorOnTime = "2026-11-30T03:18:00Z",
                inverterInternalTime = "2026-11-30T08:43:00"
            )
        )
        assertEquals(
            1500L,
            calculateGeneratorRuntimeSeconds(
                generatorRunDurationSeconds = null,
                lastGeneratorOnTime = "2026-11-30T08:18:00",
                inverterInternalTime = "2026-11-30T08:43:00"
            )
        )
    }

    @Test
    fun powerFlowDtoParsesGeneratorFieldsFromJson() {
        val rawJson = """
            {
              "invertor_id": "2604031464",
              "generator_relay_on": true,
              "last_generator_on_time": "2026-11-30T03:18:00Z",
              "last_generator_off_time": "2026-11-29T21:40:00Z",
              "generator_run_duration_seconds": 1500,
              "weather": {
                "temperature": 12.4,
                "weatherCode": 2,
                "timezone": "Asia/Tashkent"
              }
            }
        """.trimIndent()

        val dto = json.decodeFromString<PowerFlowDto>(rawJson)
        assertTrue(dto.generatorRelayOn)
        assertEquals("2026-11-30T03:18:00Z", dto.lastGeneratorOnTime)
        assertEquals("2026-11-29T21:40:00Z", dto.lastGeneratorOffTime)
        assertEquals(1500L, dto.generatorRunDurationSeconds)
        assertEquals("Asia/Tashkent", dto.weatherData?.timezone)
    }
}
