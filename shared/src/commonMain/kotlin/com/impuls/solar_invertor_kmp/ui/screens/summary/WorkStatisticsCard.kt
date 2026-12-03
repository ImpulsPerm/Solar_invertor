package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.SolarSummaryDashboardDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.home_total_prod
import solar_invertor_kmp.shared.generated.resources.summary_daily_charge
import solar_invertor_kmp.shared.generated.resources.summary_daily_cons
import solar_invertor_kmp.shared.generated.resources.summary_daily_discharge
import solar_invertor_kmp.shared.generated.resources.summary_daily_prod
import solar_invertor_kmp.shared.generated.resources.summary_days_in_operation
import solar_invertor_kmp.shared.generated.resources.summary_work_stats
import solar_invertor_kmp.shared.generated.resources.unit_days
import solar_invertor_kmp.shared.generated.resources.unit_kwh
import solar_invertor_kmp.shared.generated.resources.unit_mwh

@Composable
fun WorkStatisticsCard(
    summary: SolarSummaryDashboardDto?,
    modifier: Modifier = Modifier
) {
    val daysInOp = summary?.daysInOperation ?: 0
    val totalProd = summary?.totalProductionKwh ?: 0.0
    val dailyProd = summary?.dailyProductionKwh ?: 0.0
    val dailyCons = summary?.dailyConsumptionKwh ?: 0.0
    val dailyCharge = summary?.dailyBatteryChargeKwh ?: 0.0
    val dailyDischarge = summary?.dailyBatteryDischargeKwh ?: 0.0

    val unitKwh = stringResource(Res.string.unit_kwh)
    val unitMwh = stringResource(Res.string.unit_mwh)
    val unitDays = stringResource(Res.string.unit_days)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(Res.string.summary_work_stats),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkStatItemCard(
                    title = stringResource(Res.string.summary_daily_prod),
                    value = formatEnergyValue(dailyProd, unitKwh, unitMwh),
                    icon = "☀️",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                WorkStatItemCard(
                    title = stringResource(Res.string.summary_daily_cons),
                    value = formatEnergyValue(dailyCons, unitKwh, unitMwh),
                    icon = "🏠",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkStatItemCard(
                    title = stringResource(Res.string.summary_daily_charge),
                    value = formatEnergyValue(dailyCharge, unitKwh, unitMwh),
                    icon = "🔋",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                WorkStatItemCard(
                    title = stringResource(Res.string.summary_daily_discharge),
                    value = formatEnergyValue(dailyDischarge, unitKwh, unitMwh),
                    icon = "🪫",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkStatItemCard(
                    title = stringResource(Res.string.home_total_prod),
                    value = formatEnergyValue(totalProd, unitKwh, unitMwh),
                    icon = "⚡",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                WorkStatItemCard(
                    title = stringResource(Res.string.summary_days_in_operation),
                    value = "$daysInOp $unitDays",
                    icon = "📅",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun WorkStatItemCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun formatEnergyValue(valueKwh: Double, unitKwh: String, unitMwh: String): String {
    return if (valueKwh >= 1000.0) {
        val mwh = valueKwh / 1000.0
        val rounded = (mwh * 100).toInt() / 100.0
        "$rounded $unitMwh"
    } else {
        val rounded = (valueKwh * 10).toInt() / 10.0
        "$rounded $unitKwh"
    }
}

@Preview
@Composable
fun WorkStatisticsCardPreview() {
    AppTheme {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            WorkStatisticsCard(
                summary = SolarSummaryDashboardDto(
                    dailyProductionKwh = 12.5,
                    dailyConsumptionKwh = 8.4,
                    daysInOperation = 142,
                    totalProductionKwh = 1850.0,
                    co2ReductionKg = 920.0,
                    treesPlantedCount = 24,
                    dailyBatteryChargeKwh = 4.2,
                    dailyBatteryDischargeKwh = 3.8
                )
            )
        }
    }
}
