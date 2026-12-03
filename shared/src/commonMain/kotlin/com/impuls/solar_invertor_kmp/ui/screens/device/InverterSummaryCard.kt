package com.impuls.solar_invertor_kmp.ui.screens.device

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

private fun formatEnergyKwh(valueKwh: Double): String {
    return if (valueKwh >= 1000.0) {
        val mwh = valueKwh / 1000.0
        val rounded = (mwh * 100).toInt() / 100.0
        "$rounded МВт·ч"
    } else {
        val rounded = (valueKwh * 10).toInt() / 10.0
        "$rounded кВт·ч"
    }
}

@Composable
fun InverterSummaryCard(
    summary: SolarSummaryDashboardDto?,
    modifier: Modifier = Modifier,
) {
    val dailyKwh = summary?.dailyProductionKwh ?: 7.3
    val totalKwh = summary?.totalProductionKwh ?: 828.9

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Daily Production
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("☀️", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatEnergyKwh(dailyKwh),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Дневная выработка",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Total Production
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⚡", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatEnergyKwh(totalKwh),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Общая выработка",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview
@Composable
fun InverterSummaryCardPreview() {
    AppTheme {
        InverterSummaryCard(
            summary = SolarSummaryDashboardDto(
                dailyProductionKwh = 7.3,
                dailyConsumptionKwh = 4.2,
                daysInOperation = 142,
                totalProductionKwh = 1828.9,
                co2ReductionKg = 620.0,
                treesPlantedCount = 18,
                dailyBatteryChargeKwh = 2.1,
                dailyBatteryDischargeKwh = 1.8
            )
        )
    }
}

@Preview
@Composable
fun InverterSummaryCardDarkPreview() {
    AppTheme(darkTheme = true) {
        InverterSummaryCard(
            summary = SolarSummaryDashboardDto(
                dailyProductionKwh = 12.5,
                dailyConsumptionKwh = 6.8,
                daysInOperation = 210,
                totalProductionKwh = 1450.2,
                co2ReductionKg = 980.0,
                treesPlantedCount = 35,
                dailyBatteryChargeKwh = 3.5,
                dailyBatteryDischargeKwh = 3.0
            )
        )
    }
}
