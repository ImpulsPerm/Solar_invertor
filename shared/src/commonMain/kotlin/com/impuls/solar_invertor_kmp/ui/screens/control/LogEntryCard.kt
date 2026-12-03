package com.impuls.solar_invertor_kmp.ui.screens.control

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.ControlLogEntryDto
import com.impuls.solar_invertor_kmp.domain.utils.formatDateTimeToHhMmDdMmYyyy
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.control_log_applied
import solar_invertor_kmp.shared.generated.resources.control_log_change
import solar_invertor_kmp.shared.generated.resources.control_log_error
import solar_invertor_kmp.shared.generated.resources.control_log_failed
import solar_invertor_kmp.shared.generated.resources.control_log_operator
import solar_invertor_kmp.shared.generated.resources.control_log_sent
import solar_invertor_kmp.shared.generated.resources.control_log_setting
import solar_invertor_kmp.shared.generated.resources.control_log_unchanged

@Composable
fun LogEntryCard(log: ControlLogEntryDto) {
    val appliedText = stringResource(Res.string.control_log_applied)
    val unchangedText = stringResource(Res.string.control_log_unchanged)
    val failedText = stringResource(Res.string.control_log_failed)
    val sentText = stringResource(Res.string.control_log_sent)

    val (resultColor, resultText) = when (log.result) {
        "APPLIED" -> Color(0xFF2E7D32) to appliedText
        "UNCHANGED" -> MaterialTheme.colorScheme.onSurfaceVariant to unchangedText
        "FAILED" -> Color(0xFFD32F2F) to failedText
        else -> MaterialTheme.colorScheme.onSurfaceVariant to (log.result ?: sentText)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.setting ?: stringResource(Res.string.control_log_setting),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = resultColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = resultText,
                        color = resultColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${stringResource(Res.string.control_log_change)} ${log.oldValue ?: "—"} ➔ ${log.requestedValue ?: "—"} ${log.unit ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!log.actor.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stringResource(Res.string.control_log_operator)} ${log.actor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!log.createdAt.isNullOrBlank()) {
                Text(
                    text = formatDateTimeToHhMmDdMmYyyy(log.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            if (!log.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(Res.string.control_log_error)} ${log.errorMessage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview
@Composable
fun LogEntryCardPreview() {
    AppTheme {
        LogEntryCard(
            log = ControlLogEntryDto(
                createdAt = "2026-11-03T14:25:00",
                actor = "Администратор",
                setting = "Ток заряда аккумулятора",
                oldValue = 40.0,
                requestedValue = 50.0,
                unit = "А",
                result = "APPLIED"
            )
        )
    }
}
