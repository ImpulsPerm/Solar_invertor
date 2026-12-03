package com.impuls.solar_invertor_kmp.domain.utils

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Formats ISO or standard date-time string into "hh:mm DD-MM-YYYY" (HH:mm dd-MM-yyyy).
 * If [targetTimeZoneId] is explicitly provided and the string contains a timezone offset,
 * it is converted to [targetTimeZoneId]. Otherwise, the raw inverter date-time digits
 * are preserved and displayed directly.
 *
 * Example: "2026-10-26T15:39:57" -> "15:39 26-10-2026"
 *          "2026-11-30T03:18:00Z" (with "Asia/Tashkent") -> "08:18 30-11-2026"
 *          "2026-12-02T13:38:00Z" (no targetTimeZoneId) -> "13:38 02-12-2026"
 */
fun formatDateTimeToHhMmDdMmYyyy(
    timeStr: String?,
    targetTimeZoneId: String? = null
): String {
    if (timeStr.isNullOrBlank()) return "—"
    return try {
        val trimmed = timeStr.trim()
        val isoCandidate = if (trimmed.contains("T")) trimmed else trimmed.replace(" ", "T")

        if (!targetTimeZoneId.isNullOrBlank() && hasExplicitTimeZone(isoCandidate)) {
            val instant = Instant.parse(isoCandidate)
            val tz = resolveTimeZone(targetTimeZoneId) ?: TimeZone.currentSystemDefault()
            val ldt = instant.toLocalDateTime(tz)
            return formatLocalDateTime(ldt)
        }

        val cleaned = trimmed.replace("T", " ")
        val parts = cleaned.split(" ")
        if (parts.size >= 2) {
            val datePart = parts[0]
            val timePart = parts[1]
            val timeParts = timePart.split(":")
            if (timeParts.size >= 2) {
                val hour = timeParts[0].padStart(2, '0')
                val minute = timeParts[1].take(2).padStart(2, '0')

                val dateParts = if (datePart.contains("-")) {
                    datePart.split("-")
                } else if (datePart.contains(".")) {
                    datePart.split(".")
                } else {
                    emptyList()
                }

                if (dateParts.size == 3) {
                    val (day, month, year) = if (dateParts[0].length == 4) {
                        // YYYY-MM-DD or YYYY.MM.DD
                        Triple(dateParts[2].padStart(2, '0'), dateParts[1].padStart(2, '0'), dateParts[0])
                    } else {
                        // DD-MM-YYYY or DD.MM.YYYY
                        Triple(dateParts[0].padStart(2, '0'), dateParts[1].padStart(2, '0'), dateParts[2])
                    }
                    return "$hour:$minute $day-$month-$year"
                }
            }
        }
        val iso = cleaned.take(19).replace(" ", "T")
        val ldt = LocalDateTime.parse(iso)
        formatLocalDateTime(ldt)
    } catch (_: Exception) {
        timeStr ?: "—"
    }
}

/**
 * Calculates and formats the generator start time on the inverter's internal clock timeline.
 * E.g. If inverter clock is 15:40 and generator ran for 5 min (300s), start time is formatted as 15:35.
 */
fun formatGeneratorOnTimeInverterRelative(
    lastGeneratorOnTime: String?,
    inverterInternalTime: String?,
    runtimeSeconds: Long?,
    targetTimeZoneId: String? = null
): String {
    if (lastGeneratorOnTime.isNullOrBlank()) return "—"

    if (!inverterInternalTime.isNullOrBlank() && runtimeSeconds != null && runtimeSeconds >= 0L) {
        val curEpoch = parseToEpochSeconds(inverterInternalTime)
        if (curEpoch != null) {
            val startEpoch = curEpoch - runtimeSeconds
            val startInstant = Instant.fromEpochSeconds(startEpoch)
            val ldt = startInstant.toLocalDateTime(TimeZone.UTC)
            return formatLocalDateTime(ldt)
        }
    }

    return formatDateTimeToHhMmDdMmYyyy(lastGeneratorOnTime, targetTimeZoneId)
}

/**
 * Calculates and formats the generator stop time on the inverter's internal clock timeline.
 * E.g. If inverter clock is 16:15 and generator stopped 6 min ago, stop time is formatted as 16:09.
 */
fun formatGeneratorOffTimeInverterRelative(
    lastGeneratorOffTime: String?,
    inverterInternalTime: String?,
    targetTimeZoneId: String? = null
): String {
    if (lastGeneratorOffTime.isNullOrBlank()) return "—"

    return try {
        val cleanOff = lastGeneratorOffTime.trim()
        val isoOff = if (cleanOff.contains("T")) cleanOff else cleanOff.replace(" ", "T")

        if (hasExplicitTimeZone(isoOff) && !inverterInternalTime.isNullOrBlank()) {
            val offEpochUtc = Instant.parse(isoOff).epochSeconds
            val nowUtc = Clock.System.now().epochSeconds
            val elapsedSeconds = (nowUtc - offEpochUtc).coerceAtLeast(0L)

            val curInverterEpoch = parseToEpochSeconds(inverterInternalTime)
            if (curInverterEpoch != null) {
                val offInverterEpoch = curInverterEpoch - elapsedSeconds
                val offInstant = Instant.fromEpochSeconds(offInverterEpoch)
                val ldt = offInstant.toLocalDateTime(TimeZone.UTC)
                return formatLocalDateTime(ldt)
            }
        }

        formatDateTimeToHhMmDdMmYyyy(lastGeneratorOffTime, targetTimeZoneId)
    } catch (_: Exception) {
        formatDateTimeToHhMmDdMmYyyy(lastGeneratorOffTime, targetTimeZoneId)
    }
}

fun formatDurationSeconds(totalSeconds: Long): String {
    if (totalSeconds <= 0L) return "< 1\u00A0мин"
    val totalMinutes = totalSeconds / 60
    val days = totalMinutes / (60 * 24)
    val hours = (totalMinutes % (60 * 24)) / 60
    val minutes = totalMinutes % 60

    return when {
        days > 0 -> if (hours > 0) "$days\u00A0д $hours\u00A0ч" else "$days\u00A0д"
        hours > 0 -> if (minutes > 0) "$hours\u00A0ч $minutes\u00A0мин" else "$hours\u00A0ч"
        totalMinutes > 0 -> "$totalMinutes\u00A0мин"
        else -> "$totalSeconds\u00A0сек"
    }
}

fun calculateGeneratorRuntimeSeconds(
    generatorRunDurationSeconds: Long?,
    lastGeneratorOnTime: String?,
    inverterInternalTime: String? = null
): Long? {
    if (generatorRunDurationSeconds != null && generatorRunDurationSeconds >= 0L) {
        return generatorRunDurationSeconds
    }
    if (lastGeneratorOnTime.isNullOrBlank()) return null

    return try {
        val onEpoch = parseToEpochSeconds(lastGeneratorOnTime)

        if (!inverterInternalTime.isNullOrBlank()) {
            val curEpoch = parseToEpochSeconds(inverterInternalTime)
            if (curEpoch != null && onEpoch != null) {
                return (curEpoch - onEpoch).coerceAtLeast(0L)
            }
        }

        // Fallback to phone system clock if inverterInternalTime is not provided
        if (onEpoch != null) {
            val nowEpoch = Clock.System.now().epochSeconds
            return (nowEpoch - onEpoch).coerceAtLeast(0L)
        }
        null
    } catch (_: Exception) {
        null
    }
}

private fun parseToEpochSeconds(timeStr: String): Long? {
    return try {
        val cleaned = timeStr.trim()
        val iso = if (cleaned.contains("T")) cleaned else cleaned.replace(" ", "T")
        if (hasExplicitTimeZone(iso)) {
            Instant.parse(iso).epochSeconds
        } else {
            val ldt = LocalDateTime.parse(iso.take(19))
            ldt.toInstant(TimeZone.UTC).epochSeconds
        }
    } catch (_: Exception) {
        null
    }
}

private fun formatLocalDateTime(ldt: LocalDateTime): String {
    val day = ldt.day.toString().padStart(2, '0')
    val month = ldt.month.number.toString().padStart(2, '0')
    val year = ldt.year.toString()
    val hour = ldt.hour.toString().padStart(2, '0')
    val minute = ldt.minute.toString().padStart(2, '0')
    return "$hour:$minute $day-$month-$year"
}

private fun hasExplicitTimeZone(iso: String): Boolean {
    if (iso.endsWith("Z") || iso.endsWith("z")) return true
    if (iso.length <= 10) return false
    val timePart = iso.substring(10)
    return timePart.contains("+") || timePart.contains("-")
}

private fun resolveTimeZone(timeZoneId: String?): TimeZone? {
    if (timeZoneId.isNullOrBlank()) return null
    return try {
        TimeZone.of(timeZoneId.trim())
    } catch (_: Exception) {
        null
    }
}
