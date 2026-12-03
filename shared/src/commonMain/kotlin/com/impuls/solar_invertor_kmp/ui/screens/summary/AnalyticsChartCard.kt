package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.ChartPoint
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterAnalyticsSummaryDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PeriodCounters
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.unit_kilowatts
import solar_invertor_kmp.shared.generated.resources.unit_watts

private fun parseLabelToMinutes(label: String): Int? {
    if (label.isBlank()) return null
    return try {
        val timePart = when {
            label.contains(" ") -> label.substringAfter(" ").trim()
            label.contains("T") -> label.substringAfter("T").trim()
            else -> label.trim()
        }
        val parts = timePart.split(":")
        if (parts.size >= 2) {
            val h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (h in 0..23 && m in 0..59) {
                h * 60 + m
            } else null
        } else null
    } catch (_: Exception) {
        null
    }
}

private fun getXForDayPoint(pt: ChartPoint, index: Int, totalPoints: Int, width: Float): Float {
    val minutes = parseLabelToMinutes(pt.label)
    return if (minutes != null) {
        (minutes / 1440f) * width
    } else {
        (index.toFloat() / (totalPoints - 1).coerceAtLeast(1)) * width
    }
}

@Composable
fun AnalyticsChartCard(
    selectedPeriod: SummaryPeriod,
    selectedParameters: Set<SummaryParameter>,
    analyticsData: InverterAnalyticsSummaryDto?,
    highlightedIndex: Int?,
    onHighlightIndexChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val circleColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier.fillMaxWidth(),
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
            val points = analyticsData?.chartPoints.orEmpty()
            val activePoint = if (highlightedIndex != null) points.getOrNull(highlightedIndex) else points.lastOrNull()

            val maxMeasuredDayPower = if (points.isNotEmpty()) {
                points.maxOfOrNull { pt ->
                    maxOf(
                        if (selectedParameters.contains(SummaryParameter.SOLAR)) pt.pvPowerWatts.toFloat() else 0f,
                        if (selectedParameters.contains(SummaryParameter.GENERATOR)) pt.generatorPowerWatts.toFloat() else 0f,
                        if (selectedParameters.contains(SummaryParameter.CONSUMPTION)) pt.homeLoadPowerWatts.toFloat() else 0f,
                        if (selectedParameters.contains(SummaryParameter.CHARGING)) pt.batteryChargePowerWatts.toFloat() else 0f,
                        if (selectedParameters.contains(SummaryParameter.DISCHARGING)) pt.batteryDischargePowerWatts.toFloat() else 0f
                    )
                } ?: 2000f
            } else 2000f

            val unitKw = stringResource(Res.string.unit_kilowatts)
            val unitWatts = stringResource(Res.string.unit_watts)

            val dayMaxVal = maxMeasuredDayPower.coerceAtLeast(1000f) * 1.1f
            val maxKwDayHeader = if (dayMaxVal >= 1000f) {
                val kw = dayMaxVal / 1000f
                val rounded = (kw * 10).toInt() / 10.0
                "$rounded $unitKw"
            } else {
                "${dayMaxVal.toInt()} $unitWatts"
            }

            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val maxValHeader = points.maxOfOrNull { maxOf(it.pvPowerWatts, it.homeLoadPowerWatts) }?.toFloat() ?: 6000f
                val maxKwHeader = if (maxValHeader >= 1000f) "${(maxValHeader / 1000f).toInt()} $unitKw" else "${maxValHeader.toInt()} $unitWatts"

                Text(
                    text = when (selectedPeriod) {
                        SummaryPeriod.MONTH, SummaryPeriod.YEAR, SummaryPeriod.TOTAL -> "$unitWatts\n$maxKwHeader"
                        else -> "$unitKw\n$maxKwDayHeader"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
                Text(
                    text = activePoint?.label ?: (when (selectedPeriod) {
                        SummaryPeriod.MONTH, SummaryPeriod.YEAR, SummaryPeriod.TOTAL -> "Total"
                        else -> "19:15"
                    }),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (highlightedIndex != null) FontWeight.Bold else FontWeight.Normal),
                    color = if (highlightedIndex != null) MaterialTheme.colorScheme.primary else TextGray
                )
                if (selectedPeriod == SummaryPeriod.DAY) {
                    Text("%\n100", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Chart Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .pointerInput(points, selectedPeriod) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (points.isNotEmpty()) {
                                val idx = if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
                                    val slotWidth = size.width / points.size
                                    (down.position.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                                } else {
                                    points.indices.minByOrNull { i ->
                                        val ptX = getXForDayPoint(points[i], i, points.size, size.width.toFloat())
                                        kotlin.math.abs(ptX - down.position.x)
                                    } ?: 0
                                }
                                onHighlightIndexChange(idx)
                            }

                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull()
                                if (change != null && change.pressed && points.isNotEmpty()) {
                                    val idx = if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
                                        val slotWidth = size.width / points.size
                                        (change.position.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                                    } else {
                                        points.indices.minByOrNull { i ->
                                            val ptX = getXForDayPoint(points[i], i, points.size, size.width.toFloat())
                                            kotlin.math.abs(ptX - change.position.x)
                                        } ?: 0
                                    }
                                    onHighlightIndexChange(idx)
                                }
                            } while (event.changes.any { it.pressed })

                            onHighlightIndexChange(null)
                        }
                    }
            ) {
                val width = size.width
                val height = size.height

                val gridColor = Color(0xFFEEEEEE)
                val gridStroke = Stroke(width = 1.dp.toPx())

                for (i in 1..3) {
                    val y = height * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = gridStroke.width
                    )
                }

                for (i in 1..5) {
                    val x = width * (i / 6f)
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, height),
                        strokeWidth = gridStroke.width
                    )
                }

                if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
                    val barCount = points.size.coerceAtLeast(1)
                    val slotWidth = width / barCount
                    val barWidth = (slotWidth * 0.35f).coerceAtLeast(6.dp.toPx()).coerceAtMost(36.dp.toPx())
                    val barPairWidth = barWidth * 2f

                    val maxVal = points.maxOfOrNull { maxOf(it.pvPowerWatts, it.homeLoadPowerWatts) }?.toFloat()?.takeIf { it > 0f } ?: 2000000f

                    points.forEachIndexed { index, pt ->
                        val slotLeft = index * slotWidth
                        val x = slotLeft + (slotWidth - barPairWidth) / 2f

                        val prodVal = pt.pvPowerWatts.toFloat().coerceIn(0f, maxVal)
                        val consVal = pt.homeLoadPowerWatts.toFloat().coerceIn(0f, maxVal)

                        val prodHeight = (prodVal / maxVal) * height
                        val consHeight = (consVal / maxVal) * height

                        // Blue bar (PV Production) with rounded top corners
                        drawRoundRect(
                            color = Color(0xFF1976D2),
                            topLeft = Offset(x, height - prodHeight),
                            size = Size(barWidth, prodHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )

                        // Red bar (Consumption) with rounded top corners
                        drawRoundRect(
                            color = Color(0xFFD32F2F),
                            topLeft = Offset(x + barWidth, height - consHeight),
                            size = Size(barWidth, consHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                } else {
                    if (points.isNotEmpty()) {
                        fun drawMetricLine(color: Color, selector: (ChartPoint) -> Float) {
                            if (points.size < 2) {
                                if (points.size == 1) {
                                    val pt = points.first()
                                    val x = getXForDayPoint(pt, 0, 1, width)
                                    val rawVal = selector(pt)
                                    val normY = (1f - (rawVal / dayMaxVal).coerceIn(0f, 1f)) * height
                                    drawCircle(color = color, radius = 3.dp.toPx(), center = Offset(x, normY))
                                }
                                return
                            }

                            val pts = points.mapIndexed { index, pt ->
                                val x = getXForDayPoint(pt, index, points.size, width)
                                val rawVal = selector(pt)
                                val normY = (1f - (rawVal / dayMaxVal).coerceIn(0f, 1f)) * height
                                Offset(x, normY)
                            }

                            val linePath = Path()
                            val fillPath = Path()

                            linePath.moveTo(pts[0].x, pts[0].y)
                            fillPath.moveTo(pts[0].x, height)
                            fillPath.lineTo(pts[0].x, pts[0].y)

                            for (i in 0 until pts.size - 1) {
                                val p1 = pts[i]
                                val p2 = pts[i + 1]
                                val c1x = p1.x + (p2.x - p1.x) / 2f
                                val c1y = p1.y
                                val c2x = p1.x + (p2.x - p1.x) / 2f
                                val c2y = p2.y

                                linePath.cubicTo(c1x, c1y, c2x, c2y, p2.x, p2.y)
                                fillPath.cubicTo(c1x, c1y, c2x, c2y, p2.x, p2.y)
                            }

                            fillPath.lineTo(pts.last().x, height)
                            fillPath.close()

                            // Draw gradient area fill under smooth curve
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        color.copy(alpha = 0.22f),
                                        color.copy(alpha = 0.01f)
                                    ),
                                    startY = 0f,
                                    endY = height
                                )
                            )

                            // Draw smooth curve line
                            drawPath(
                                path = linePath,
                                color = color,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        if (selectedParameters.contains(SummaryParameter.SOLAR)) {
                            drawMetricLine(SummaryParameter.SOLAR.color) { it.pvPowerWatts.toFloat() }
                        }
                        if (selectedParameters.contains(SummaryParameter.GENERATOR)) {
                            drawMetricLine(SummaryParameter.GENERATOR.color) { it.generatorPowerWatts.toFloat() }
                        }
                        if (selectedParameters.contains(SummaryParameter.CONSUMPTION)) {
                            drawMetricLine(SummaryParameter.CONSUMPTION.color) { it.homeLoadPowerWatts.toFloat() }
                        }
                        if (selectedParameters.contains(SummaryParameter.SOC)) {
                            drawMetricLine(SummaryParameter.SOC.color) { (it.batterySocPercent.toFloat() / 100f) * dayMaxVal }
                        }
                        if (selectedParameters.contains(SummaryParameter.CHARGING)) {
                            drawMetricLine(SummaryParameter.CHARGING.color) { it.batteryChargePowerWatts.toFloat() }
                        }
                        if (selectedParameters.contains(SummaryParameter.DISCHARGING)) {
                            drawMetricLine(SummaryParameter.DISCHARGING.color) { it.batteryDischargePowerWatts.toFloat() }
                        }
                    }
                }

                // Vertical touch indicator line
                if (highlightedIndex != null && points.isNotEmpty()) {
                    val idx = highlightedIndex.coerceIn(0, points.lastIndex)
                    val xCenter = if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
                        val slotWidth = width / points.size
                        idx * slotWidth + slotWidth / 2f
                    } else {
                        getXForDayPoint(points[idx], idx, points.size, width)
                    }

                    drawLine(
                        color = Color(0xFF424242),
                        start = Offset(xCenter, 0f),
                        end = Offset(xCenter, height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )

                    drawCircle(
                        color = circleColor,
                        radius = 5.dp.toPx(),
                        center = Offset(xCenter, height / 2f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // X-Axis labels
            if (selectedPeriod == SummaryPeriod.MONTH || selectedPeriod == SummaryPeriod.YEAR || selectedPeriod == SummaryPeriod.TOTAL) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    points.forEachIndexed { index, pt ->
                        val isHighlighted = index == highlightedIndex
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pt.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isHighlighted) MaterialTheme.colorScheme.primary else TextGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("00:00", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Text("06:00", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Text("12:00", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Text("18:00", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Text("24:00", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }
        }
    }
}

@Preview
@Composable
fun AnalyticsChartCardPreview() {
    AppTheme {
        AnalyticsChartCard(
            selectedPeriod = SummaryPeriod.DAY,
            selectedParameters = SummaryParameter.entries.toSet(),
            analyticsData = InverterAnalyticsSummaryDto(
                periodCounters = PeriodCounters(periodProductionKwh = 12.5, periodConsumptionKwh = 8.4),
                chartPoints = listOf(
                    ChartPoint(label = "00:00", pvPowerWatts = 0, generatorPowerWatts = 0, homeLoadPowerWatts = 300, batterySocPercent = 90, batteryChargePowerWatts = 0, batteryDischargePowerWatts = 100),
                    ChartPoint(label = "06:00", pvPowerWatts = 200, generatorPowerWatts = 0, homeLoadPowerWatts = 400, batterySocPercent = 80, batteryChargePowerWatts = 0, batteryDischargePowerWatts = 200),
                    ChartPoint(label = "12:00", pvPowerWatts = 2500, generatorPowerWatts = 0, homeLoadPowerWatts = 600, batterySocPercent = 100, batteryChargePowerWatts = 1500, batteryDischargePowerWatts = 0),
                    ChartPoint(label = "18:00", pvPowerWatts = 800, generatorPowerWatts = 0, homeLoadPowerWatts = 800, batterySocPercent = 95, batteryChargePowerWatts = 0, batteryDischargePowerWatts = 0)
                )
            ),
            highlightedIndex = 2,
            onHighlightIndexChange = {}
        )
    }
}
