package com.impuls.solar_invertor_kmp.ui.screens.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingMeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.domain.utils.calculateGeneratorRuntimeSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatDateTimeToHhMmDdMmYyyy
import com.impuls.solar_invertor_kmp.domain.utils.formatDurationSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOffTimeInverterRelative
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOnTimeInverterRelative
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.painterResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.battery
import solar_invertor_kmp.shared.generated.resources.electricity
import solar_invertor_kmp.shared.generated.resources.generator
import solar_invertor_kmp.shared.generated.resources.invertor
import solar_invertor_kmp.shared.generated.resources.power
import solar_invertor_kmp.shared.generated.resources.solar_panel
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun PowerFlowDiagram(
    powerFlow: PowerFlowDto,
    showedMeteoParams: List<BindingMeteoDeviceDto> = emptyList(),
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val bottomColumnMaxWidth = ((maxWidth - 8.dp) / 3f).coerceAtLeast(80.dp)
            val topColumnMaxWidth = ((maxWidth - 80.dp) / 2f).coerceAtLeast(80.dp)
            val adaptiveFontSize11 = (maxWidth.value * 0.033f).coerceIn(11.5f, 13.5f).sp
            val adaptiveFontSize10 = (maxWidth.value * 0.030f).coerceIn(10.5f, 12.0f).sp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
            val dashPeriod = 32f
            val dashIntervals = floatArrayOf(16f, 16f)

            val infiniteTransition = rememberInfiniteTransition()
            val dashOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -dashPeriod,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width

                val yTop = 32.dp.toPx()
                val yBottom = 187.dp.toPx()
                val R = 22.dp.toPx()

                val xPanel = 38.dp.toPx()
                val xInverter = w * 0.50f
                val xLoad = w - 38.dp.toPx()

                val xBattery = 38.dp.toPx()
                val xGenerator = w * 0.50f
                val xGrid = w - 38.dp.toPx()

                val isOnline = powerFlow.isOnline

                // 1. Panel -> Inverter (Horizontal)
                val isPvActive = isOnline && powerFlow.pvPowerWatts > 0
                drawArrowLine(
                    start = Offset(xPanel + R, yTop),
                    end = Offset(xInverter - R, yTop),
                    color = if (isPvActive) activeColor else inactiveColor,
                    strokeWidth = if (isPvActive) 6f else 3f,
                    pathEffect = PathEffect.dashPathEffect(intervals = dashIntervals, phase = if (isPvActive) dashOffset else 0f)
                )

                // 2. Inverter -> Load (Horizontal)
                val isLoadActive = isOnline && powerFlow.loadPowerWatts > 0
                drawArrowLine(
                    start = Offset(xInverter + R, yTop),
                    end = Offset(xLoad - R, yTop),
                    color = if (isLoadActive) activeColor else inactiveColor,
                    strokeWidth = if (isLoadActive) 6f else 3f,
                    pathEffect = PathEffect.dashPathEffect(intervals = dashIntervals, phase = if (isLoadActive) dashOffset else 0f)
                )

                // 3. Generator -> Inverter (Vertical)
                val isGeneratorActive = isOnline && powerFlow.generatorRelayOn && powerFlow.generatorPowerWatts > 0
                drawArrowLine(
                    start = Offset(xGenerator, yBottom - R),
                    end = Offset(xInverter, yTop + R),
                    color = if (isGeneratorActive) activeColor else inactiveColor,
                    strokeWidth = if (isGeneratorActive) 6f else 3f,
                    pathEffect = PathEffect.dashPathEffect(intervals = dashIntervals, phase = if (isGeneratorActive) dashOffset else 0f)
                )

                // 4. Battery <-> Inverter (Diagonal)
                val isBatteryActive = isOnline && powerFlow.batteryPowerWatts != 0
                val isCharging = powerFlow.isBatteryCharging

                val angleBat = atan2(yBottom - yTop, xBattery - xInverter)
                val pInvBat = Offset(xInverter + R * cos(angleBat), yTop + R * sin(angleBat))
                val pBatInv = Offset(xBattery - R * cos(angleBat), yBottom - R * sin(angleBat))

                val (batStart, batEnd) = if (isCharging) (pInvBat to pBatInv) else (pBatInv to pInvBat)

                drawArrowLine(
                    start = batStart,
                    end = batEnd,
                    color = if (isBatteryActive) activeColor else inactiveColor,
                    strokeWidth = if (isBatteryActive) 6f else 3f,
                    pathEffect = PathEffect.dashPathEffect(intervals = dashIntervals, phase = if (isBatteryActive) dashOffset else 0f)
                )

                // 5. Grid <-> Inverter (Diagonal)
                val gridPower = powerFlow.gridPowerWatts
                val isGridActive = isOnline && gridPower != 0

                val angleGrid = atan2(yBottom - yTop, xGrid - xInverter)
                val pInvGrid = Offset(xInverter + R * cos(angleGrid), yTop + R * sin(angleGrid))
                val pGridInv = Offset(xGrid - R * cos(angleGrid), yBottom - R * sin(angleGrid))

                val (gridStart, gridEnd) = if (gridPower > 0) (pGridInv to pInvGrid) else (pGridInv to pGridInv)

                drawArrowLine(
                    start = gridStart,
                    end = gridEnd,
                    color = if (isGridActive) activeColor else inactiveColor,
                    strokeWidth = if (isGridActive) 6f else 3f,
                    pathEffect = PathEffect.dashPathEffect(intervals = dashIntervals, phase = if (isGridActive) dashOffset else 0f)
                )
            }

            // Top-Left: Solar Panel Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 10.dp)
                    .widthIn(min = 70.dp, max = topColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.solar_panel),
                    contentDescription = "Солнечная",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatWatts(powerFlow.pvPowerWatts),
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = adaptiveFontSize11,
                    fontWeight = FontWeight.Bold,
                    color = if (powerFlow.pvPowerWatts > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Top-Center: Inverter Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.invertor),
                    contentDescription = "Инвертор",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Инвертор",
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = adaptiveFontSize11,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Top-Right: Load Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp, top = 10.dp)
                    .widthIn(min = 70.dp, max = topColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.power),
                    contentDescription = "Потребление",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatWatts(powerFlow.loadPowerWatts),
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = adaptiveFontSize11,
                    fontWeight = FontWeight.Bold,
                    color = if (powerFlow.loadPowerWatts > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom-Left: Battery Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 165.dp)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val socPercent = powerFlow.batterySocPercent.coerceIn(0, 100)
                    val ringColor = when {
                        socPercent > 50 -> Color(0xFF00C853)
                        socPercent > 20 -> Color(0xFFFFB300)
                        else -> Color(0xFFD50000)
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6f
                        drawCircle(
                            color = Color(0xFFE0E0E0),
                            style = Stroke(width = stroke)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (socPercent / 100f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }

                    Icon(
                        painter = painterResource(Res.drawable.battery),
                        contentDescription = "АКБ",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = formatWatts(powerFlow.batteryPowerWatts),
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = adaptiveFontSize11,
                    fontWeight = FontWeight.Bold,
                    color = if (powerFlow.batteryPowerWatts != 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val batVf = if (powerFlow.batteryVoltage > 0) {
                    "${powerFlow.batteryVoltage} В (${powerFlow.batterySocPercent}%)"
                } else {
                    "${powerFlow.batterySocPercent}%"
                }
                Text(
                    text = batVf,
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = adaptiveFontSize10,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom-Center: Generator Node
            val isGeneratorActive = powerFlow.isOnline && powerFlow.generatorRelayOn && powerFlow.generatorPowerWatts > 0
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 165.dp)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.generator),
                    contentDescription = "Генератор",
                    tint = if (isGeneratorActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (isGeneratorActive) {
                    Text(
                        text = formatWatts(powerFlow.generatorPowerWatts),
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = adaptiveFontSize11,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val genVf = formatVoltageAndFrequency(powerFlow.generatorVoltage, powerFlow.generatorFrequency)
                    if (genVf.isNotBlank()) {
                        Text(
                            text = genVf,
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = adaptiveFontSize10,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (!powerFlow.generatorRelayOn && !powerFlow.lastGeneratorOffTime.isNullOrBlank()) {
                    val timeAgoText = calculateTimeAgo(
                        currentTimeStr = powerFlow.inverterInternalTime,
                        lastOffTimeStr = powerFlow.lastGeneratorOffTime
                    )
                    val offTimeText = formatGeneratorOffTimeInverterRelative(
                        powerFlow.lastGeneratorOffTime,
                        powerFlow.inverterInternalTime
                    )
                    Text(
                        text = "$timeAgoText\n$offTimeText",
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = adaptiveFontSize10,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (powerFlow.generatorRelayOn) {
                    val runtimeSeconds = calculateGeneratorRuntimeSeconds(
                        generatorRunDurationSeconds = powerFlow.generatorRunDurationSeconds,
                        lastGeneratorOnTime = powerFlow.lastGeneratorOnTime,
                        inverterInternalTime = powerFlow.inverterInternalTime
                    )
                    if (!powerFlow.lastGeneratorOnTime.isNullOrBlank()) {
                        Text(
                            text = "Запуск: ${formatGeneratorOnTimeInverterRelative(powerFlow.lastGeneratorOnTime, powerFlow.inverterInternalTime, runtimeSeconds)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = adaptiveFontSize10,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (runtimeSeconds != null) {
                        Text(
                            text = "В работе: ${formatDurationSeconds(runtimeSeconds)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = adaptiveFontSize10,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }

            // Bottom-Right: Grid Node
            val isGridActive = powerFlow.gridPowerWatts != 0
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp, top = 165.dp)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.electricity),
                    contentDescription = "Сеть",
                    tint = if (isGridActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (isGridActive) {
                    Text(
                        text = formatWatts(powerFlow.gridPowerWatts),
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = adaptiveFontSize11,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val gridVf = formatVoltageAndFrequency(powerFlow.gridVoltage, powerFlow.gridFrequency)
                    if (gridVf.isNotBlank()) {
                        Text(
                            text = gridVf,
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = adaptiveFontSize10,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "Нет сети",
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = adaptiveFontSize11,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Inverter Status & Internal Time & Generator Card
        InverterStatusInfoCard(
            isOnline = powerFlow.isOnline,
            statusWork = powerFlow.statusWork,
            inverterInternalTime = powerFlow.inverterInternalTime,
            generatorRelayOn = powerFlow.generatorRelayOn,
            lastGeneratorOffTime = powerFlow.lastGeneratorOffTime,
            batteryVoltage = powerFlow.batteryVoltage,
            lastGeneratorOnTime = powerFlow.lastGeneratorOnTime,
            generatorRunDurationSeconds = powerFlow.generatorRunDurationSeconds
        )

        val hasMeteoParams = remember(showedMeteoParams) {
            showedMeteoParams.any { it.bindingParamDtos.isNotEmpty() }
        }
        if (hasMeteoParams) {
            Spacer(modifier = Modifier.height(12.dp))
            MeteoParamsSection(meteoDevices = showedMeteoParams)
        }
    }
}

private fun DrawScope.drawArrowLine(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float,
    pathEffect: PathEffect?,
    arrowLength: Float = 12.dp.toPx(),
    arrowWidth: Float = 10.dp.toPx()
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy)
    if (len <= 0.001f) return

    val ux = dx / len
    val uy = dy / len

    val lineEnd = Offset(end.x - ux * arrowLength, end.y - uy * arrowLength)

    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(lineEnd.x, lineEnd.y)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            pathEffect = pathEffect,
            cap = StrokeCap.Round
        )
    )

    val px = -uy * (arrowWidth / 2f)
    val py = ux * (arrowWidth / 2f)

    val arrowPath = Path().apply {
        moveTo(end.x, end.y)
        lineTo(lineEnd.x + px, lineEnd.y + py)
        lineTo(lineEnd.x - px, lineEnd.y - py)
        close()
    }

    drawPath(path = arrowPath, color = color)
}

private fun formatWatts(watts: Int): String {
    return if (watts >= 1000) {
        val kw = watts / 1000.0
        val roundedKw = (kw * 100).toInt() / 100.0
        "$roundedKw кВт"
    } else {
        "$watts Вт"
    }
}

private fun formatVoltageAndFrequency(voltage: Double, frequency: Double): String {
    if (voltage <= 0.0 && frequency <= 0.0) return ""
    val vStr = if (voltage > 0.0) {
        val roundedV = if (voltage % 1.0 == 0.0) voltage.toInt().toString() else voltage.toString()
        "$roundedV В"
    } else ""
    val fStr = if (frequency > 0.0) {
        val roundedF = if (frequency % 1.0 == 0.0) frequency.toInt().toString() else frequency.toString()
        "$roundedF Гц"
    } else ""

    return listOf(vStr, fStr).filter { it.isNotBlank() }.joinToString(" • ")
}

private fun calculateTimeAgo(
    currentTimeStr: String?,
    lastOffTimeStr: String?,
    generatorTimeZone: TimeZone? = null
): String {
    if (lastOffTimeStr.isNullOrBlank()) return "—"

    return try {
        val cleanOff = lastOffTimeStr.trim()
        val isoOff = if (cleanOff.contains("T")) cleanOff else cleanOff.replace(" ", "T")
        val isUtc = isoOff.endsWith("Z") || isoOff.endsWith("z") || (isoOff.length > 10 && (isoOff.substring(10).contains("+") || isoOff.substring(10).contains("-")))

        val diffSeconds: Long = if (isUtc) {
            val offEpochUtc = Instant.parse(isoOff).epochSeconds
            val nowUtc = Clock.System.now().epochSeconds
            (nowUtc - offEpochUtc).coerceAtLeast(0L)
        } else if (!currentTimeStr.isNullOrBlank()) {
            val naiveOffEpoch = parseNaiveLocalEpochSeconds(lastOffTimeStr)
            val naiveCurrentEpoch = parseNaiveLocalEpochSeconds(currentTimeStr)
            if (naiveOffEpoch != null && naiveCurrentEpoch != null) {
                (naiveCurrentEpoch - naiveOffEpoch).coerceAtLeast(0L)
            } else {
                val nowPhoneEpoch = Clock.System.now().epochSeconds
                val lastOffEpoch = parseNaiveLocalEpochSeconds(lastOffTimeStr) ?: return "—"
                (nowPhoneEpoch - lastOffEpoch).coerceAtLeast(0L)
            }
        } else {
            val nowPhoneEpoch = Clock.System.now().epochSeconds
            val lastOffEpoch = parseNaiveLocalEpochSeconds(lastOffTimeStr) ?: return "—"
            (nowPhoneEpoch - lastOffEpoch).coerceAtLeast(0L)
        }

        if (diffSeconds <= 0) return "Только что"

        val diffMinutes = diffSeconds / 60
        val diffHours = diffMinutes / 60
        val diffDays = diffHours / 24

        when {
            diffDays > 0 -> {
                val remainingHours = diffHours % 24
                if (remainingHours > 0) "${diffDays} д ${remainingHours} ч назад" else "${diffDays} д назад"
            }

            diffHours > 0 -> {
                val remainingMinutes = diffMinutes % 60
                if (remainingMinutes > 0) "${diffHours} ч ${remainingMinutes} мин назад" else "${diffHours} ч назад"
            }

            diffMinutes > 0 -> "${diffMinutes} мин назад"
            else -> "Меньше минуты назад"
        }
    } catch (_: Exception) {
        "—"
    }
}

private fun extractTimeZone(str: String?): TimeZone? {
    if (str.isNullOrBlank()) return null
    val clean = str.trim()
    return try {
        val iso = if (clean.contains("T")) clean else clean.replace(" ", "T")
        if (iso.endsWith("Z")) {
            TimeZone.UTC
        } else if (iso.length > 10) {
            val timePart = iso.substring(10)
            val plusIdx = timePart.indexOf('+')
            val minusIdx = timePart.indexOf('-')
            if (plusIdx != -1) {
                TimeZone.of(timePart.substring(plusIdx))
            } else if (minusIdx != -1) {
                TimeZone.of(timePart.substring(minusIdx))
            } else {
                null
            }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun parseToEpochWithZone(str: String, tz: TimeZone): Long? {
    val clean = str.trim()
    if (clean.isBlank()) return null
    return try {
        val iso = if (clean.contains("T")) clean else clean.replace(" ", "T")
        if (iso.endsWith("Z") || (iso.length > 10 && (iso.substring(10).contains("+") || iso.substring(10).contains("-")))) {
            Instant.parse(iso).epochSeconds
        } else {
            val ldt = LocalDateTime.parse(iso.take(19))
            ldt.toInstant(tz).epochSeconds
        }
    } catch (_: Exception) {
        null
    }
}

private fun parseNaiveLocalEpochSeconds(str: String?): Long? {
    if (str.isNullOrBlank()) return null
    val clean = str.trim()
    return try {
        val iso = if (clean.contains("T")) clean else clean.replace(" ", "T")
        val ldt = LocalDateTime.parse(iso.take(19))
        ldt.toInstant(TimeZone.UTC).epochSeconds
    } catch (_: Exception) {
        null
    }
}

@Preview
@Composable
fun PowerFlowDiagramPreview() {
    AppTheme {
        Surface(
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            PowerFlowDiagram(
                powerFlow = PowerFlowDto(
                    invertorId = "inv_001",
                    pvPowerWatts = 3200,
                    loadPowerWatts = 732,
                    batteryPowerWatts = 942,
                    batterySocPercent = 68,
                    gridPowerWatts = 0,
                    isBatteryCharging = true,
                    generatorPowerWatts = 1700,
                    address = "Kolima street",
                    inverterInternalTime = "2026-10-26T15:39:57",
                    generatorRelayOn = true,
                    isOnline = true,
                    batteryVoltage = 48.0,
                    lastGeneratorOffTime = "2026-10-26T12:39:57",
                    statusWork = 2,
                    batteryCharging = true,
                    online = true,
                    generatorFrequency = 50.0,
                    gridFrequency = 50.0,
                    generatorVoltage = 220.0,
                    gridVoltage = 220.0
                )
            )
        }
    }
}
