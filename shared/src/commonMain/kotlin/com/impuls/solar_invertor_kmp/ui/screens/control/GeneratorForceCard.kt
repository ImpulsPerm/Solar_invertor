package com.impuls.solar_invertor_kmp.ui.screens.control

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.control_gen_force_on_status
import solar_invertor_kmp.shared.generated.resources.control_gen_force_start
import solar_invertor_kmp.shared.generated.resources.control_gen_force_stop
import solar_invertor_kmp.shared.generated.resources.control_gen_force_title
import solar_invertor_kmp.shared.generated.resources.control_gen_status_running_auto
import solar_invertor_kmp.shared.generated.resources.control_gen_status_stopped
import solar_invertor_kmp.shared.generated.resources.unit_watts

@Composable
fun GeneratorForceCard(
    uiState: InverterControlUiState,
    onAction: (InverterControlUiAction) -> Unit
) {
    val isRunning = uiState.genForceOn || uiState.isGeneratorRunning
    val statusColor = if (isRunning) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant

    val statusText = when {
        uiState.genForceOn -> stringResource(Res.string.control_gen_force_on_status)
        uiState.isGeneratorRunning -> {
            val wattsText = if (uiState.generatorPowerWatts > 0) " (${uiState.generatorPowerWatts} ${stringResource(Res.string.unit_watts)})" else ""
            "${stringResource(Res.string.control_gen_status_running_auto)}$wattsText"
        }
        else -> stringResource(Res.string.control_gen_status_stopped)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(Res.string.control_gen_force_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isRunning) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        softWrap = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    onAction(InverterControlUiAction.RequestApply(PendingControlCommand.GeneratorForce(!uiState.genForceOn)))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.genForceOn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ),
                enabled = !uiState.isExecutingCommand
            ) {
                Text(
                    text = if (uiState.genForceOn) stringResource(Res.string.control_gen_force_stop) else stringResource(Res.string.control_gen_force_start),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview
@Composable
fun GeneratorForceCardPreview() {
    AppTheme {
        GeneratorForceCard(
            uiState = InverterControlUiState(
                genForceOn = false,
                isGeneratorRunning = true,
                generatorPowerWatts = 1800
            ),
            onAction = {}
        )
    }
}
