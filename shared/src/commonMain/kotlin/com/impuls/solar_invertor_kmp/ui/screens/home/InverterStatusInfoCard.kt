package com.impuls.solar_invertor_kmp.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.domain.utils.calculateGeneratorRuntimeSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatDateTimeToHhMmDdMmYyyy
import com.impuls.solar_invertor_kmp.domain.utils.formatDurationSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOffTimeInverterRelative
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOnTimeInverterRelative
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

@Composable
fun InverterStatusInfoCard(
    isOnline: Boolean,
    statusWork: Int?,
    inverterInternalTime: String?,
    generatorRelayOn: Boolean,
    lastGeneratorOffTime: String?,
    batteryVoltage: Double,
    modifier: Modifier = Modifier,
    lastGeneratorOnTime: String? = null,
    generatorRunDurationSeconds: Long? = null,
    timeZoneId: String? = null
) {
    val statusColor = if (isOnline) getInverterStatusColor(statusWork) else Color(0xFFD32F2F)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Row 1: Status Work & Inverter Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Work
                Column {
                    Text(
                        text = "Статус работы",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isOnline) getInverterStatusText(statusWork) else "Не в сети",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }

                // Inverter Time
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Время инвертора",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = formatInverterTime(inverterInternalTime),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                thickness = 1.dp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Generator Relay & Generator Time Ago
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Generator Relay
                Column {
                    Text(
                        text = "Реле генератора",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (generatorRelayOn) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = if (generatorRelayOn) "Включен" else "Отключен",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (generatorRelayOn) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Generator Time Ago
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Работа генератора",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    if (generatorRelayOn) {
                        val runtimeSeconds = calculateGeneratorRuntimeSeconds(
                            generatorRunDurationSeconds = generatorRunDurationSeconds,
                            lastGeneratorOnTime = lastGeneratorOnTime,
                            inverterInternalTime = inverterInternalTime
                        )
                        val startText = if (!lastGeneratorOnTime.isNullOrBlank()) {
                            "Запуск: ${formatGeneratorOnTimeInverterRelative(lastGeneratorOnTime, inverterInternalTime, runtimeSeconds, timeZoneId)}"
                        } else {
                            "Работает сейчас"
                        }
                        Text(
                            text = startText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (runtimeSeconds != null) {
                            Text(
                                text = "В работе: ${formatDurationSeconds(runtimeSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Text(
                            text = formatGeneratorOffTimeInverterRelative(lastGeneratorOffTime, inverterInternalTime, timeZoneId),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

fun formatInverterTime(timeStr: String?): String {
    if (timeStr.isNullOrBlank()) return "—"
    return try {
        val cleaned = timeStr.trim().replace("T", " ")
        val parts = cleaned.split(" ")
        if (parts.size >= 2) {
            val dateParts = parts[0].split("-")
            val timeParts = parts[1].split(":")
            if (dateParts.size == 3 && timeParts.size >= 2) {
                val year = dateParts[0]
                val month = dateParts[1]
                val day = dateParts[2]
                val hour = timeParts[0]
                val minute = timeParts[1]
                return "$hour:$minute $day-$month-$year"
            }
        }
        val ldt = LocalDateTime.parse(timeStr.take(19))
        val day = ldt.day.toString().padStart(2, '0')
        val month = ldt.month.number.toString().padStart(2, '0')
        val year = ldt.year.toString()
        val hour = ldt.hour.toString().padStart(2, '0')
        val minute = ldt.minute.toString().padStart(2, '0')
        "$hour:$minute $day-$month-$year"
    } catch (_: Exception) {
        timeStr
    }
}

fun getInverterStatusText(status: Int?): String = when (status) {
    0 -> "Ожидание (Standby)"
    1 -> "Самопроверка"
    2 -> "В работе"
    3 -> "Предупреждение"
    4 -> "Ошибка (Fault)"
    else -> "Неизвестно"
}

fun getInverterStatusColor(status: Int?): Color = when (status) {
    0 -> Color(0xFF757575)
    1 -> Color(0xFF0288D1)
    2 -> Color(0xFF2E7D32)
    3 -> Color(0xFFED6C02)
    4 -> Color(0xFFD32F2F)
    else -> Color(0xFF757575)
}

@Preview
@Composable
fun InverterStatusInfoCardPreview() {
    AppTheme {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            InverterStatusInfoCard(
                isOnline = true,
                statusWork = 2,
                inverterInternalTime = "2026-10-26T15:39:57",
                generatorRelayOn = false,
                lastGeneratorOffTime = "2026-10-26T12:39:57",
                batteryVoltage = 48.0
            )
        }
    }
}
