package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterNotificationSettingsDto
import com.impuls.solar_invertor_kmp.data.remote.dto.NotificationRuleSettingDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_cancel
import solar_invertor_kmp.shared.generated.resources.btn_save

@Composable
fun InverterNotificationSettingsDialog(
    settingsDto: InverterNotificationSettingsDto?,
    isLoading: Boolean,
    onToggleRule: (ruleKey: String, enabled: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (inverterId: String) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        InverterNotificationSettingsDialogContent(
            settingsDto = settingsDto,
            isLoading = isLoading,
            onToggleRule = onToggleRule,
            onDismiss = onDismiss,
            onSubmit = onSubmit
        )
    }
}

@Composable
fun InverterNotificationSettingsDialogContent(
    settingsDto: InverterNotificationSettingsDto?,
    isLoading: Boolean,
    onToggleRule: (ruleKey: String, enabled: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (inverterId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔔", fontSize = 20.sp)
                    Column {
                        Text(
                            text = "Настройки уведомлений",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (settingsDto != null) {
                            Text(
                                text = settingsDto.inverterName.ifBlank { "Инвертор ${settingsDto.inverterId}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Text("✕", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            } else if (settingsDto == null || settingsDto.rules.isEmpty()) {
                Text(
                    text = "Правила уведомлений не найдены",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                val scrollState = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsDto.rules.forEachIndexed { index, rule ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    thickness = 0.5.dp
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rule.title.ifBlank { rule.key },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = rule.enabled,
                                    onCheckedChange = { onToggleRule(rule.key, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }

                    // Полоса прокрутки (Scrollbar)
                    if (scrollState.maxValue > 0) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(4.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(2.dp)
                                )
                        ) {
                            val availableHeight = maxHeight
                            val thumbHeight = (availableHeight * 0.35f).coerceAtLeast(24.dp)
                            val maxScroll = scrollState.maxValue

                            Box(
                                modifier = Modifier
                                    .offset {
                                        val scrollFraction = if (maxScroll > 0) scrollState.value.toFloat() / maxScroll else 0f
                                        val maxOffsetPx = (availableHeight - thumbHeight).toPx()
                                        androidx.compose.ui.unit.IntOffset(
                                            x = 0,
                                            y = (maxOffsetPx * scrollFraction).toInt()
                                        )
                                    }
                                    .fillMaxWidth()
                                    .height(thumbHeight)
                                    .background(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.btn_cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (settingsDto != null) {
                            onSubmit(settingsDto.inverterId)
                        }
                    },
                    enabled = !isLoading && settingsDto != null,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(Res.string.btn_save), fontSize = 15.sp, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Preview
@Composable
fun InverterNotificationSettingsDialogPreview() {
    AppTheme {
        InverterNotificationSettingsDialogContent(
            settingsDto = InverterNotificationSettingsDto(
                inverterId = "2604031464",
                inverterName = "Основной Инвертор",
                enabled = true,
                rules = listOf(
                    NotificationRuleSettingDto(key = "grid_lost", title = "Отключение внешней сети", enabled = true),
                    NotificationRuleSettingDto(key = "battery_low", title = "Низкий уровень заряда АКБ", enabled = true),
                    NotificationRuleSettingDto(key = "generator_start", title = "Пуск генератора", enabled = false),
                    NotificationRuleSettingDto(key = "alarm_critical", title = "Критическая ошибка / Аларм", enabled = true),
                    NotificationRuleSettingDto(key = "temp_overheat", title = "Перегрев инвертора", enabled = false),
                    NotificationRuleSettingDto(key = "pv_low", title = "Низкая генерация солнечных панелей", enabled = true)
                )
            ),
            isLoading = false,
            onToggleRule = { _, _ -> },
            onDismiss = {},
            onSubmit = {}
        )
    }
}
