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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.control_gen_autostart_title
import solar_invertor_kmp.shared.generated.resources.control_gen_charge_current
import solar_invertor_kmp.shared.generated.resources.control_gen_charge_enabled
import solar_invertor_kmp.shared.generated.resources.control_gen_max_run_time
import solar_invertor_kmp.shared.generated.resources.control_gen_save_settings
import solar_invertor_kmp.shared.generated.resources.control_gen_start_soc
import solar_invertor_kmp.shared.generated.resources.control_gen_start_voltage
import solar_invertor_kmp.shared.generated.resources.unit_amperes
import solar_invertor_kmp.shared.generated.resources.unit_hours
import solar_invertor_kmp.shared.generated.resources.unit_percent
import solar_invertor_kmp.shared.generated.resources.unit_volts

@Composable
fun GeneratorAutoStartCard(
    uiState: InverterControlUiState,
    onAction: (InverterControlUiAction) -> Unit
) {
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(Res.string.control_gen_autostart_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // 1. Charge Enabled Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.control_gen_charge_enabled),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = uiState.genChargeEnabled,
                    onCheckedChange = { onAction(InverterControlUiAction.SetGenChargeEnabled(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

            // 2. Start Voltage
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.control_gen_start_voltage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${uiState.genStartVoltage} ${stringResource(Res.string.unit_volts)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = uiState.genStartVoltage.toFloat(),
                    onValueChange = { onAction(InverterControlUiAction.SetGenStartVoltage(it.toDouble())) },
                    valueRange = uiState.genStartVoltageMin..uiState.genStartVoltageMax
                )
            }

            // 3. Start SoC %
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.control_gen_start_soc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${uiState.genStartSoc} ${stringResource(Res.string.unit_percent)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = uiState.genStartSoc.toFloat(),
                    onValueChange = { onAction(InverterControlUiAction.SetGenStartSoc(it.toInt())) },
                    valueRange = uiState.genStartSocMin..uiState.genStartSocMax
                )
            }

            // 4. Charge Current
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.control_gen_charge_current),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${uiState.genChargeCurrent} ${stringResource(Res.string.unit_amperes)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = uiState.genChargeCurrent.toFloat(),
                    onValueChange = { onAction(InverterControlUiAction.SetGenChargeCurrent(it.toInt())) },
                    valueRange = uiState.genChargeCurrentMin..uiState.genChargeCurrentMax
                )
            }

            // 5. Max Run Time
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.control_gen_max_run_time),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${uiState.genMaxRunTimeHours} ${stringResource(Res.string.unit_hours)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = uiState.genMaxRunTimeHours.toFloat(),
                    onValueChange = { onAction(InverterControlUiAction.SetGenMaxRunTimeHours(it.toDouble())) },
                    valueRange = uiState.genMaxRunTimeMin..uiState.genMaxRunTimeMax
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    onAction(
                        InverterControlUiAction.RequestApply(
                            PendingControlCommand.GeneratorAutoStart(
                                startVoltage = uiState.genStartVoltage,
                                startSoc = uiState.genStartSoc,
                                chargeCurrent = uiState.genChargeCurrent,
                                chargeEnabled = uiState.genChargeEnabled,
                                maxRunTimeHours = uiState.genMaxRunTimeHours
                            )
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isExecutingCommand
            ) {
                Text(stringResource(Res.string.control_gen_save_settings), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview
@Composable
fun GeneratorAutoStartCardPreview() {
    AppTheme {
        GeneratorAutoStartCard(
            uiState = InverterControlUiState(
                genChargeEnabled = true,
                genStartVoltage = 47.5,
                genStartSoc = 20,
                genChargeCurrent = 50,
                genMaxRunTimeHours = 8.0
            ),
            onAction = {}
        )
    }
}
