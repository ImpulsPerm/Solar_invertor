package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import com.impuls.solar_invertor_kmp.data.remote.dto.ChartPoint
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterAnalyticsSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PeriodCounters
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.unit_kwh
import solar_invertor_kmp.shared.generated.resources.unit_percent
import solar_invertor_kmp.shared.generated.resources.unit_watts

@Composable
fun ParameterLegendList(
    selectedPeriod: SummaryPeriod,
    selectedParameters: Set<SummaryParameter>,
    analyticsData: InverterAnalyticsSummaryDto?,
    highlightedIndex: Int?,
    modifier: Modifier = Modifier
) {
    val points = analyticsData?.chartPoints.orEmpty()
    val activePoint = if (highlightedIndex != null) {
        points.getOrNull(highlightedIndex)
    } else {
        points.lastOrNull()
    }
    val hasData = activePoint != null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
            val prodVal = if (highlightedIndex != null) {
                activePoint?.pvPowerWatts?.toDouble() ?: 0.0
            } else {
                analyticsData?.periodCounters?.periodProductionKwh ?: activePoint?.pvPowerWatts?.toDouble() ?: 0.0
            }

            val consVal = if (highlightedIndex != null) {
                activePoint?.homeLoadPowerWatts?.toDouble() ?: 0.0
            } else {
                analyticsData?.periodCounters?.periodConsumptionKwh ?: activePoint?.homeLoadPowerWatts?.toDouble() ?: 0.0
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF1976D2)))
                Text("Производство солнечной энергии:", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurface)
                Text("$prodVal ${stringResource(Res.string.unit_kwh)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurface)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFD32F2F)))
                Text("Объем потребления энергии:", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurface)
                Text("$consVal ${stringResource(Res.string.unit_kwh)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurface)
            }
        } else {
            val unitWatts = stringResource(Res.string.unit_watts)
            val unitPercent = stringResource(Res.string.unit_percent)
            SummaryParameter.entries.forEach { param ->
                if (selectedParameters.contains(param)) {
                    val valueText = when (param) {
                        SummaryParameter.SOLAR -> "${if (hasData) activePoint.pvPowerWatts else 0} $unitWatts"
                        SummaryParameter.GENERATOR -> "${if (hasData) activePoint.generatorPowerWatts else 0} $unitWatts"
                        SummaryParameter.CONSUMPTION -> "${if (hasData) activePoint.homeLoadPowerWatts else 0} $unitWatts"
                        SummaryParameter.SOC -> "${if (hasData) activePoint.batterySocPercent else 0} $unitPercent"
                        SummaryParameter.CHARGING -> "${if (hasData) activePoint.batteryChargePowerWatts else 0} $unitWatts"
                        SummaryParameter.DISCHARGING -> "${if (hasData) activePoint.batteryDischargePowerWatts else 0} $unitWatts"
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(param.color)
                        )
                        Text(
                            text = "${param.title}:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = valueText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ParameterLegendListPreview() {
    AppTheme {
        ParameterLegendList(
            selectedPeriod = SummaryPeriod.DAY,
            selectedParameters = SummaryParameter.entries.toSet(),
            analyticsData = InverterAnalyticsSummaryDto(
                periodCounters = PeriodCounters(periodProductionKwh = 12.5, periodConsumptionKwh = 8.4),
                chartPoints = listOf(
                    ChartPoint(
                        label = "12:00",
                        pvPowerWatts = 1200,
                        generatorPowerWatts = 0,
                        homeLoadPowerWatts = 450,
                        batterySocPercent = 85,
                        batteryChargePowerWatts = 300,
                        batteryDischargePowerWatts = 0
                    )
                )
            ),
            highlightedIndex = 0
        )
    }
}
