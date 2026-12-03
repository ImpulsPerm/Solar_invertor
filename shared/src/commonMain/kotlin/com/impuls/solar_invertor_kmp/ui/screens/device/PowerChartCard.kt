package com.impuls.solar_invertor_kmp.ui.screens.device

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.ChartPointDto
import com.impuls.solar_invertor_kmp.data.remote.dto.HistoryDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import kotlin.math.abs

@Composable
fun PowerChartCard(
    analytics: HistoryDto?,
    modifier: Modifier = Modifier,
) {
    val chartPoints = analytics?.chartPoints ?: emptyList()

    fun parseMinutes(label: String): Int {
        val parts = label.split(":")
        if (parts.size == 2) {
            val h = parts[0].toIntOrNull() ?: 0
            val m = parts[1].toIntOrNull() ?: 0
            return h * 60 + m
        }
        return 0
    }

    val mappedPoints = chartPoints.map { point ->
        val mins = parseMinutes(point.label)
        val fractionX = (mins / 1440f).coerceIn(0f, 1f)
        Pair(fractionX, point.pvProductionKwh)
    }.sortedBy { it.first }

    val maxValInPoints = mappedPoints.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 0.3
    val yMaxKwh = maxValInPoints * 1.25

    var touchXRatio by remember { mutableStateOf<Float?>(null) }
    var isTouching by remember { mutableStateOf(false) }

    val currentFraction = touchXRatio ?: 0.72f
    val selectedMinutes = (currentFraction * 1440f).toInt()
    val selH = selectedMinutes / 60
    val selM = selectedMinutes % 60
    val selectedTimeLabel = "${selH.toString().padStart(2, '0')}:${selM.toString().padStart(2, '0')}"

    val selectedValKwh = if (mappedPoints.isNotEmpty()) {
        val closest = mappedPoints.minByOrNull { abs(it.first - currentFraction) }
        closest?.second ?: 0.0
    } else {
        0.0
    }

    val selectedWatts = if (isTouching) (selectedValKwh * 1000).toInt() else 0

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
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTouching) "Мощность: ${selectedWatts} Вт" else "Мощность: 0 Вт",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isTouching) selectedTimeLabel else "17:48",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val primaryLineColor = MaterialTheme.colorScheme.primary
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(primaryLineColor.copy(alpha = 0.28f), primaryLineColor.copy(alpha = 0.02f))
                )
                val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull()
                                    if (change != null) {
                                        if (change.pressed) {
                                            isTouching = true
                                            touchXRatio = (change.position.x / size.width).coerceIn(0f, 1f)
                                        } else {
                                            isTouching = false
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    val topY = h * 0.10f
                    val baselineY = h * 0.85f
                    val chartHeight = baselineY - topY

                    // Draw 3 horizontal Y-Grid lines
                    val yGridValues = listOf(topY, (topY + baselineY) / 2f, baselineY)
                    yGridValues.forEach { y ->
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }

                    if (mappedPoints.isNotEmpty()) {
                        val offsets = mappedPoints.map { (fractionX, valKwh) ->
                            val px = fractionX * w
                            val py = baselineY - ((valKwh / yMaxKwh).coerceIn(0.0, 1.0) * chartHeight).toFloat()
                            Offset(px, py)
                        }

                        val linePath = Path()
                        val fillPath = Path()

                        linePath.moveTo(offsets.first().x, offsets.first().y)
                        fillPath.moveTo(offsets.first().x, baselineY)
                        fillPath.lineTo(offsets.first().x, offsets.first().y)

                        for (i in 0 until offsets.size - 1) {
                            val p1 = offsets[i]
                            val p2 = offsets[i + 1]
                            val c1x = p1.x + (p2.x - p1.x) / 2f
                            val c1y = p1.y
                            val c2x = p1.x + (p2.x - p1.x) / 2f
                            val c2y = p2.y

                            linePath.cubicTo(c1x, c1y, c2x, c2y, p2.x, p2.y)
                            fillPath.cubicTo(c1x, c1y, c2x, c2y, p2.x, p2.y)
                        }

                        fillPath.lineTo(offsets.last().x, baselineY)
                        fillPath.close()

                        drawPath(path = fillPath, brush = fillBrush)
                        drawPath(
                            path = linePath,
                            color = primaryLineColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw vertical cursor line and dot ONLY while touching
                        if (isTouching) {
                            val cursorX = currentFraction * w
                            val closestOffset = offsets.minByOrNull { abs(it.x - cursorX) } ?: offsets.first()

                            drawLine(
                                color = primaryLineColor.copy(alpha = 0.6f),
                                start = Offset(cursorX, topY),
                                end = Offset(cursorX, baselineY),
                                strokeWidth = 2.dp.toPx()
                            )

                            drawCircle(
                                color = primaryLineColor.copy(alpha = 0.25f),
                                radius = 8.dp.toPx(),
                                center = Offset(cursorX, closestOffset.y)
                            )
                            drawCircle(
                                color = primaryLineColor,
                                radius = 4.dp.toPx(),
                                center = Offset(cursorX, closestOffset.y)
                            )
                        }
                    }
                }

                // Dynamic Y-Axis Labels
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatKwOrW(yMaxKwh), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatKwOrW(yMaxKwh / 2.0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("0.00 kW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-axis time labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("06:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("12:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("18:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("24:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatKwOrW(valueKwh: Double): String {
    val watts = (valueKwh * 1000).toInt()
    return if (watts >= 1000) {
        val kw = (watts / 10.0) / 100.0
        "$kw kW"
    } else {
        "$watts W"
    }
}

@Preview
@Composable
fun PowerChartCardPreview() {
    AppTheme {
        PowerChartCard(
            analytics = HistoryDto(
                chartPoints = listOf(
                    ChartPointDto(label = "06:00", loadConsumptionKwh = 0.2, pvProductionKwh = 0.0),
                    ChartPointDto(label = "08:00", loadConsumptionKwh = 0.3, pvProductionKwh = 0.5),
                    ChartPointDto(label = "10:00", loadConsumptionKwh = 0.4, pvProductionKwh = 1.8),
                    ChartPointDto(label = "12:00", loadConsumptionKwh = 0.5, pvProductionKwh = 3.2),
                    ChartPointDto(label = "14:00", loadConsumptionKwh = 0.4, pvProductionKwh = 2.9),
                    ChartPointDto(label = "16:00", loadConsumptionKwh = 0.3, pvProductionKwh = 1.2),
                    ChartPointDto(label = "18:00", loadConsumptionKwh = 0.2, pvProductionKwh = 0.2),
                    ChartPointDto(label = "20:00", loadConsumptionKwh = 0.2, pvProductionKwh = 0.0)
                ),
                totalPeriodConsumptionKwh = 2.5,
                totalPeriodProductionKwh = 9.8
            )
        )
    }
}

@Preview
@Composable
fun PowerChartCardDarkPreview() {
    AppTheme(darkTheme = true) {
        PowerChartCard(
            analytics = HistoryDto(
                chartPoints = listOf(
                    ChartPointDto(label = "06:00", loadConsumptionKwh = 0.1, pvProductionKwh = 0.0),
                    ChartPointDto(label = "09:00", loadConsumptionKwh = 0.3, pvProductionKwh = 1.0),
                    ChartPointDto(label = "12:00", loadConsumptionKwh = 0.6, pvProductionKwh = 2.5),
                    ChartPointDto(label = "15:00", loadConsumptionKwh = 0.5, pvProductionKwh = 2.0),
                    ChartPointDto(label = "18:00", loadConsumptionKwh = 0.2, pvProductionKwh = 0.3)
                ),
                totalPeriodConsumptionKwh = 1.7,
                totalPeriodProductionKwh = 5.8
            )
        )
    }
}
