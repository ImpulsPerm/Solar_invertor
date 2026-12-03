package com.impuls.solar_invertor_kmp.ui.screens.home


import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingMeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.PowerFlowDto
import com.impuls.solar_invertor_kmp.domain.utils.calculateGeneratorRuntimeSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatDurationSeconds
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOffTimeInverterRelative
import com.impuls.solar_invertor_kmp.domain.utils.formatGeneratorOnTimeInverterRelative
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.theme.statusGreenDark
import com.impuls.solar_invertor_kmp.ui.theme.statusGreenLight
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.painterResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.battery
import solar_invertor_kmp.shared.generated.resources.electricity
import solar_invertor_kmp.shared.generated.resources.generator
import solar_invertor_kmp.shared.generated.resources.power
import solar_invertor_kmp.shared.generated.resources.solar_panel
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun PowerFlowDiagramOld(
    powerFlow: PowerFlowDto,
    showedMeteoParams: List<BindingMeteoDeviceDto> = emptyList(),
    showMeteoSection: Boolean = true,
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
        var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var panelIconCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var loadIconCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var batteryIconCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var generatorIconCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var gridIconCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val adaptiveFontSize = (maxWidth.value * 0.033f).coerceIn(11.5f, 13.5f).sp
            val adaptiveLineHeight = (adaptiveFontSize.value * 1.18f).sp
            val diagramLabelStyle = MaterialTheme.typography.titleSmall.copy(
                fontSize = adaptiveFontSize,
                lineHeight = adaptiveLineHeight,
                fontWeight = FontWeight.Bold
            )

            val bottomColumnMaxWidth = ((maxWidth - 12.dp) / 3f).coerceAtLeast(80.dp)
            val topColumnMaxWidth = ((maxWidth - 120.dp) / 2f).coerceAtLeast(80.dp)

            val invWidth = (maxWidth / 2f).coerceAtLeast(140.dp)
            val invTerminalHeight = (invWidth * 0.14f).coerceAtMost(28.dp)
            val invBodyHeight = (invWidth * 0.54f).coerceAtMost(106.dp)
            val invTotalHeight = invBodyHeight + invTerminalHeight * 2f

            val invTopDp = 84.dp
            val inverterCenterY = invTopDp + invTotalHeight / 2f
            val invBottomDp = invTopDp + invTotalHeight
            val bottomArrowGap = 40.dp
            val bottomRowTop = invBottomDp + bottomArrowGap + 4.dp
            val diagramHeight = bottomRowTop + 132.dp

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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(diagramHeight)
                    .onGloballyPositioned { containerCoords = it }
            ) {

            // Top-Left: Solar Panel Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 4.dp)
                    .widthIn(min = 70.dp, max = topColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatWatts(powerFlow.pvPowerWatts),
                    style = diagramLabelStyle,
                    color = if (powerFlow.pvPowerWatts > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Icon(
                    painter = painterResource(Res.drawable.solar_panel),
                    contentDescription = "Солнечная",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(58.dp)
                        .onGloballyPositioned { panelIconCoords = it }
                )
            }

            // Top-Right: Load Node
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp, top = 4.dp)
                    .widthIn(min = 70.dp, max = topColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatWatts(powerFlow.loadPowerWatts),
                    style = diagramLabelStyle,
                    color = if (powerFlow.loadPowerWatts > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Icon(
                    painter = painterResource(Res.drawable.power),
                    contentDescription = "Потребление",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(58.dp)
                        .onGloballyPositioned { loadIconCoords = it }
                )
            }

            // Center: Inverter Node
            val statusText = if (powerFlow.isOnline) {
                getShortInverterStatusText(powerFlow.statusWork)
            } else {
                "Не в сети"
            }
            val statusColor = if (powerFlow.isOnline) {
                getMaterialInverterStatusColor(powerFlow.statusWork)
            } else {
                MaterialTheme.colorScheme.error
            }
            val timeText = formatShortInverterTime(powerFlow.inverterInternalTime)

            InverterDiagramNode(
                invWidth = invWidth,
                terminalHeight = invTerminalHeight,
                bodyHeight = invBodyHeight,
                isOnline = powerFlow.isOnline,
                statusText = statusText,
                statusColor = statusColor,
                timeText = timeText,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = inverterCenterY - invTotalHeight / 2f)
            )

            // Bottom-Left: Battery Node
            val isBatteryActive = powerFlow.isOnline && powerFlow.batteryPowerWatts != 0
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = bottomRowTop)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .onGloballyPositioned { batteryIconCoords = it },
                    contentAlignment = Alignment.Center
                ) {
                    val socPercent = powerFlow.batterySocPercent.coerceIn(0, 100)
                    val ringColor = when {
                        socPercent > 50 -> Color(0xFF00C853)
                        socPercent > 20 -> Color(0xFFFFB300)
                        else -> Color(0xFFD50000)
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 7.5f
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
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = formatWatts(powerFlow.batteryPowerWatts),
                    style = diagramLabelStyle,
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
                    style = diagramLabelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val batteryStatusText = when {
                    !isBatteryActive -> "Не работает"
                    powerFlow.isBatteryCharging -> "Заряжается"
                    else -> "Разряжается"
                }
                Text(
                    text = batteryStatusText,
                    style = diagramLabelStyle,
                    color = if (isBatteryActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom-Center: Generator Node
            val isGeneratorActive = powerFlow.isOnline && powerFlow.generatorRelayOn && powerFlow.generatorPowerWatts > 0
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = bottomRowTop)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.generator),
                    contentDescription = "Генератор",
                    tint = if (isGeneratorActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(58.dp)
                        .onGloballyPositioned { generatorIconCoords = it }
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (isGeneratorActive) {
                    Text(
                        text = formatWatts(powerFlow.generatorPowerWatts),
                        style = diagramLabelStyle,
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
                            style = diagramLabelStyle,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }


                if (powerFlow.generatorRelayOn) {
                    val runtimeSeconds = calculateGeneratorRuntimeSeconds(
                        generatorRunDurationSeconds = powerFlow.generatorRunDurationSeconds,
                        lastGeneratorOnTime = powerFlow.lastGeneratorOnTime,
                        inverterInternalTime = powerFlow.inverterInternalTime
                    )
                    if (!powerFlow.lastGeneratorOnTime.isNullOrBlank()) {
                        Text(
                            text = "Запуск:\n${formatGeneratorOnTimeInverterRelative(powerFlow.lastGeneratorOnTime, powerFlow.inverterInternalTime, runtimeSeconds)}",
                            style = diagramLabelStyle,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (runtimeSeconds == null) {
                        Text(
                            text = "Работает сейчас",
                            style = diagramLabelStyle,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (runtimeSeconds != null) {
                        Text(
                            text = "В работе: ${formatDurationSeconds(runtimeSeconds)}",
                            style = diagramLabelStyle,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            maxLines = 2,
                            overflow = TextOverflow.Clip
                        )
                    }
                } else if (!powerFlow.lastGeneratorOffTime.isNullOrBlank()) {
                    val timeAgoText = calculateTimeAgo(
                        currentTimeStr = powerFlow.inverterInternalTime,
                        lastOffTimeStr = powerFlow.lastGeneratorOffTime
                    )
                    Text(
                        text = "$timeAgoText\n${formatGeneratorOffTimeInverterRelative(powerFlow.lastGeneratorOffTime, powerFlow.inverterInternalTime)}",
                        style = diagramLabelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom-Right: Grid Node
            val isGridActive = powerFlow.gridPowerWatts != 0
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp, top = bottomRowTop)
                    .widthIn(min = 70.dp, max = bottomColumnMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.electricity),
                    contentDescription = "Сеть",
                    tint = if (isGridActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(58.dp)
                        .onGloballyPositioned { gridIconCoords = it }
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (isGridActive) {
                    Text(
                        text = formatWatts(powerFlow.gridPowerWatts),
                        style = diagramLabelStyle,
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
                            style = diagramLabelStyle,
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
                        style = diagramLabelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width

                    val inverterCenter = Offset(w * 0.50f, inverterCenterY.toPx())
                    val cornerRadius = 7.dp.toPx()
                    val isOnline = powerFlow.isOnline
                    val iconGap = 4.dp.toPx()

                    fun iconRect(coords: LayoutCoordinates?): Rect? {
                        val root = containerCoords
                        return if (root != null && coords != null && root.isAttached && coords.isAttached) {
                            root.localBoundingBoxOf(coords, clipBounds = false)
                        } else {
                            null
                        }
                    }

                    val pPanelRight = iconRect(panelIconCoords)?.let {
                        Offset(it.right + iconGap, it.center.y)
                    } ?: Offset(85.dp.toPx(), 49.dp.toPx())
                    val pLoadLeft = iconRect(loadIconCoords)?.let {
                        Offset(it.left - iconGap, it.center.y)
                    } ?: Offset(w - 85.dp.toPx(), 49.dp.toPx())
                    val pBatteryTop = iconRect(batteryIconCoords)?.let {
                        Offset(it.center.x, it.top - iconGap)
                    } ?: Offset(52.dp.toPx(), (bottomRowTop - 4.dp).toPx())
                    val pGridTop = iconRect(gridIconCoords)?.let {
                        Offset(it.center.x, it.top - iconGap)
                    } ?: Offset(w - 52.dp.toPx(), (bottomRowTop - 4.dp).toPx())
                    val pGeneratorTop = iconRect(generatorIconCoords)?.let {
                        Offset(it.center.x, it.top - iconGap)
                    } ?: Offset(w * 0.50f, (bottomRowTop - 4.dp).toPx())

                    val termH = invTerminalHeight.toPx()
                    val termW = invWidth.toPx() * 0.62f
                    val pinOffsetX = termW / 3f
                    val invHalfHeight = (invTotalHeight / 2f).toPx()
                    val invTopY = inverterCenter.y - invHalfHeight
                    val invBottomY = inverterCenter.y + invHalfHeight
                    val topPinY = invTopY + termH * 0.44f
                    val bottomPinY = invBottomY - termH * 0.44f
                    val arrowLength = 12.dp.toPx()
                    val topSideY = (pPanelRight.y + pLoadLeft.y) / 2f
                    val bottomMidY = (invBottomY + minOf(pBatteryTop.y, pGridTop.y)) / 2f

                    val pTl = Offset(inverterCenter.x - pinOffsetX, topPinY)
                    val pTr = Offset(inverterCenter.x + pinOffsetX, topPinY)
                    val pBl = Offset(inverterCenter.x - pinOffsetX, bottomPinY)
                    val pBc = Offset(inverterCenter.x, bottomPinY)
                    val pBr = Offset(inverterCenter.x + pinOffsetX, bottomPinY)

                    // 1. PV (right side) -> Top-Left Terminal
                    val isPvActive = isOnline && powerFlow.pvPowerWatts > 0
                    val pvPath = Path().apply {
                        moveTo(pPanelRight.x, topSideY)
                        lineTo(pTl.x - cornerRadius, topSideY)
                        quadraticTo(pTl.x, topSideY, pTl.x, topSideY + cornerRadius)
                        lineTo(pTl.x, pTl.y - arrowLength)
                    }
                    drawCurvedFlowPath(
                        path = pvPath,
                        color = if (isPvActive) activeColor else inactiveColor,
                        strokeWidth = if (isPvActive) 6f else 3f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = dashIntervals,
                            phase = if (isPvActive) dashOffset else 0f
                        ),
                        isActive = isPvActive,
                        arrowTip = pTl,
                        arrowDirection = ArrowDirection.DOWN
                    )

                    // 2. Top-Right Terminal -> Load (left side)
                    val isLoadActive = isOnline && powerFlow.loadPowerWatts > 0
                    val loadPath = Path().apply {
                        moveTo(pTr.x, pTr.y)
                        lineTo(pTr.x, topSideY + cornerRadius)
                        quadraticTo(pTr.x, topSideY, pTr.x + cornerRadius, topSideY)
                        lineTo(pLoadLeft.x - arrowLength, topSideY)
                    }
                    drawCurvedFlowPath(
                        path = loadPath,
                        color = if (isLoadActive) activeColor else inactiveColor,
                        strokeWidth = if (isLoadActive) 6f else 3f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = dashIntervals,
                            phase = if (isLoadActive) dashOffset else 0f
                        ),
                        isActive = isLoadActive,
                        arrowTip = pLoadLeft,
                        arrowDirection = ArrowDirection.RIGHT
                    )

                    // 3. Battery <-> Bottom-Left Terminal
                    val isBatteryActive = isOnline && powerFlow.batteryPowerWatts != 0
                    val isCharging = powerFlow.isBatteryCharging
                    val batPath = Path()
                    val batArrowTip: Offset
                    val batArrowDir: ArrowDirection

                    if (isCharging) {
                        val batBendY = bottomMidY
                        batPath.apply {
                            moveTo(pBl.x, pBl.y)
                            lineTo(pBl.x, batBendY - cornerRadius)
                            quadraticTo(pBl.x, batBendY, pBl.x - cornerRadius, batBendY)
                            lineTo(pBatteryTop.x + cornerRadius, batBendY)
                            quadraticTo(pBatteryTop.x, batBendY, pBatteryTop.x, batBendY + cornerRadius)
                            lineTo(pBatteryTop.x, pBatteryTop.y - arrowLength)
                        }
                        batArrowTip = pBatteryTop
                        batArrowDir = ArrowDirection.DOWN
                    } else {
                        val batBendY = bottomMidY
                        batPath.apply {
                            moveTo(pBatteryTop.x, pBatteryTop.y)
                            lineTo(pBatteryTop.x, batBendY + cornerRadius)
                            quadraticTo(pBatteryTop.x, batBendY, pBatteryTop.x + cornerRadius, batBendY)
                            lineTo(pBl.x - cornerRadius, batBendY)
                            quadraticTo(pBl.x, batBendY, pBl.x, batBendY - cornerRadius)
                            lineTo(pBl.x, pBl.y + arrowLength)
                        }
                        batArrowTip = pBl
                        batArrowDir = ArrowDirection.UP
                    }

                    drawCurvedFlowPath(
                        path = batPath,
                        color = if (isBatteryActive) activeColor else inactiveColor,
                        strokeWidth = if (isBatteryActive) 6f else 3f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = dashIntervals,
                            phase = if (isBatteryActive) dashOffset else 0f
                        ),
                        isActive = isBatteryActive,
                        arrowTip = batArrowTip,
                        arrowDirection = batArrowDir
                    )

                    // 4. Generator -> Bottom-Center Terminal
                    val isGeneratorActive =
                        isOnline && powerFlow.generatorRelayOn && powerFlow.generatorPowerWatts > 0
                    val genPath = Path().apply {
                        moveTo(pGeneratorTop.x, pGeneratorTop.y)
                        lineTo(pBc.x, pBc.y + arrowLength)
                    }
                    drawCurvedFlowPath(
                        path = genPath,
                        color = if (isGeneratorActive) activeColor else inactiveColor,
                        strokeWidth = if (isGeneratorActive) 6f else 3f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = dashIntervals,
                            phase = if (isGeneratorActive) dashOffset else 0f
                        ),
                        isActive = isGeneratorActive,
                        arrowTip = pBc,
                        arrowDirection = ArrowDirection.UP
                    )

                    // 5. Grid <-> Bottom-Right Terminal
                    val gridPower = powerFlow.gridPowerWatts
                    val isGridActive = isOnline && gridPower != 0
                    val gridPath = Path()
                    val gridArrowTip: Offset
                    val gridArrowDir: ArrowDirection

                    if (gridPower > 0) {
                        val gridBendY = bottomMidY
                        gridPath.apply {
                            moveTo(pBr.x, pBr.y)
                            lineTo(pBr.x, gridBendY - cornerRadius)
                            quadraticTo(pBr.x, gridBendY, pBr.x + cornerRadius, gridBendY)
                            lineTo(pGridTop.x - cornerRadius, gridBendY)
                            quadraticTo(pGridTop.x, gridBendY, pGridTop.x, gridBendY + cornerRadius)
                            lineTo(pGridTop.x, pGridTop.y - arrowLength)
                        }
                        gridArrowTip = pGridTop
                        gridArrowDir = ArrowDirection.DOWN
                    } else {
                        val gridBendY = bottomMidY
                        gridPath.apply {
                            moveTo(pGridTop.x, pGridTop.y)
                            lineTo(pGridTop.x, gridBendY + cornerRadius)
                            quadraticTo(pGridTop.x, gridBendY, pGridTop.x - cornerRadius, gridBendY)
                            lineTo(pBr.x + cornerRadius, gridBendY)
                            quadraticTo(pBr.x, gridBendY, pBr.x, gridBendY - cornerRadius)
                            lineTo(pBr.x, pBr.y + arrowLength)
                        }
                        gridArrowTip = pBr
                        gridArrowDir = ArrowDirection.UP
                    }

                    drawCurvedFlowPath(
                        path = gridPath,
                        color = if (isGridActive) activeColor else inactiveColor,
                        strokeWidth = if (isGridActive) 6f else 3f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = dashIntervals,
                            phase = if (isGridActive) dashOffset else 0f
                        ),
                        isActive = isGridActive,
                        arrowTip = gridArrowTip,
                        arrowDirection = gridArrowDir
                    )
                }
            }
        }

        if (showMeteoSection) {
            val hasMeteoParams = remember(showedMeteoParams) {
                showedMeteoParams.any { it.bindingParamDtos.isNotEmpty() }
            }
            if (hasMeteoParams) {
                Spacer(modifier = Modifier.height(8.dp))
                MeteoParamsSection(meteoDevices = showedMeteoParams)
            }
        }
    }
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

private enum class ArrowDirection { UP, DOWN, LEFT, RIGHT }

private fun DrawScope.drawCurvedFlowPath(
    path: Path,
    color: Color,
    strokeWidth: Float,
    pathEffect: PathEffect?,
    isActive: Boolean,
    arrowTip: Offset,
    arrowDirection: ArrowDirection
) {
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            pathEffect = pathEffect,
            cap = StrokeCap.Round
        )
    )

    val arrowLength = 12.dp.toPx()
    val arrowWidth = 10.dp.toPx()

    val arrowPath = Path().apply {
        when (arrowDirection) {
            ArrowDirection.RIGHT -> {
                moveTo(arrowTip.x, arrowTip.y)
                lineTo(arrowTip.x - arrowLength, arrowTip.y - arrowWidth / 2f)
                lineTo(arrowTip.x - arrowLength, arrowTip.y + arrowWidth / 2f)
                close()
            }

            ArrowDirection.LEFT -> {
                moveTo(arrowTip.x, arrowTip.y)
                lineTo(arrowTip.x + arrowLength, arrowTip.y - arrowWidth / 2f)
                lineTo(arrowTip.x + arrowLength, arrowTip.y + arrowWidth / 2f)
                close()
            }

            ArrowDirection.UP -> {
                moveTo(arrowTip.x, arrowTip.y)
                lineTo(arrowTip.x - arrowWidth / 2f, arrowTip.y + arrowLength)
                lineTo(arrowTip.x + arrowWidth / 2f, arrowTip.y + arrowLength)
                close()
            }

            ArrowDirection.DOWN -> {
                moveTo(arrowTip.x, arrowTip.y)
                lineTo(arrowTip.x - arrowWidth / 2f, arrowTip.y - arrowLength)
                lineTo(arrowTip.x + arrowWidth / 2f, arrowTip.y - arrowLength)
                close()
            }
        }
    }

    drawPath(
        path = arrowPath,
        color = color
    )
}

@Composable
private fun InverterDiagramNode(
    invWidth: Dp,
    terminalHeight: Dp,
    bodyHeight: Dp,
    isOnline: Boolean,
    statusText: String,
    statusColor: Color,
    timeText: String,
    modifier: Modifier = Modifier
) {
    val totalHeight = bodyHeight + terminalHeight * 2f
    val strokeColor = MaterialTheme.colorScheme.onSurface
    val fillColor = MaterialTheme.colorScheme.surface
    val onlineGreenColor = materialStatusGreen()
    val outerStroke = (invWidth * 0.025f).coerceIn(2.dp, 3.2.dp)
    val innerStroke = (invWidth * 0.018f).coerceIn(1.5.dp, 2.4.dp)

    Box(
        modifier = modifier.size(width = invWidth, height = totalHeight)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val termH = terminalHeight.toPx()
            val bodyH = bodyHeight.toPx()
            val outerStrokePx = outerStroke.toPx()
            val innerStrokePx = innerStroke.toPx()
            val halfStroke = outerStrokePx / 2f

            val termW = w * 0.62f
            val termLeft = (w - termW) / 2f
            val termCorner = w * 0.06f
            val bodyCorner = w * 0.08f
            val pinOuterR = minOf(termH * 0.24f, termW / 12f)
            val pinInnerR = pinOuterR * 0.38f

            // Top terminal block
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(termLeft, halfStroke),
                size = Size(termW, termH + termCorner),
                cornerRadius = CornerRadius(termCorner, termCorner)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(termLeft, halfStroke),
                size = Size(termW, termH + termCorner),
                cornerRadius = CornerRadius(termCorner, termCorner),
                style = Stroke(width = outerStrokePx)
            )
            for (div in 1..2) {
                val x = termLeft + termW * (div / 3f)
                drawLine(
                    color = strokeColor,
                    start = Offset(x, halfStroke),
                    end = Offset(x, termH),
                    strokeWidth = innerStrokePx
                )
            }
            for (pin in 0..2) {
                val cx = termLeft + termW * ((pin + 0.5f) / 3f)
                val cy = termH * 0.44f
                drawLine(
                    color = strokeColor,
                    start = Offset(cx, termH),
                    end = Offset(cx, cy),
                    strokeWidth = innerStrokePx
                )
                drawCircle(
                    color = strokeColor,
                    radius = pinOuterR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = fillColor,
                    radius = pinInnerR,
                    center = Offset(cx, cy)
                )
            }

            // Bottom terminal block
            val bottomTermTop = h - termH - termCorner
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(termLeft, bottomTermTop),
                size = Size(termW, termH + termCorner - halfStroke),
                cornerRadius = CornerRadius(termCorner, termCorner)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(termLeft, bottomTermTop),
                size = Size(termW, termH + termCorner - halfStroke),
                cornerRadius = CornerRadius(termCorner, termCorner),
                style = Stroke(width = outerStrokePx)
            )
            for (div in 1..2) {
                val x = termLeft + termW * (div / 3f)
                drawLine(
                    color = strokeColor,
                    start = Offset(x, h - termH),
                    end = Offset(x, h - halfStroke),
                    strokeWidth = innerStrokePx
                )
            }
            for (pin in 0..2) {
                val cx = termLeft + termW * ((pin + 0.5f) / 3f)
                val cy = h - termH * 0.44f
                drawLine(
                    color = strokeColor,
                    start = Offset(cx, h - termH),
                    end = Offset(cx, cy),
                    strokeWidth = innerStrokePx
                )
                drawCircle(
                    color = strokeColor,
                    radius = pinOuterR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = fillColor,
                    radius = pinInnerR,
                    center = Offset(cx, cy)
                )
            }

            // Main inverter body
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(halfStroke, termH),
                size = Size(w - outerStrokePx, bodyH),
                cornerRadius = CornerRadius(bodyCorner, bodyCorner)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(halfStroke, termH),
                size = Size(w - outerStrokePx, bodyH),
                cornerRadius = CornerRadius(bodyCorner, bodyCorner),
                style = Stroke(width = outerStrokePx)
            )
        }

        // Inner content: left display frame + right 3 labeled plates
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = invWidth * 0.075f,
                    end = invWidth * 0.075f,
                    top = terminalHeight + bodyHeight * 0.11f,
                    bottom = terminalHeight + bodyHeight * 0.11f
                ),
            horizontalArrangement = Arrangement.spacedBy(invWidth * 0.05f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusBgColor = if (isOnline) onlineGreenColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            val statusBorderColor = if (isOnline) onlineGreenColor else MaterialTheme.colorScheme.error

            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(statusBgColor, RoundedCornerShape(invWidth * 0.055f))
                    .border(
                        width = innerStroke,
                        color = statusBorderColor,
                        shape = RoundedCornerShape(invWidth * 0.055f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isOnline) "On" else "Off",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOnline) onlineGreenColor else MaterialTheme.colorScheme.error,
                    maxLines = 1
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(bodyHeight * 0.055f)
            ) {
                InverterLabelPlate(
                    text = "Инвертор",
                    textColor = MaterialTheme.colorScheme.onSurface,
                    borderColor = strokeColor,
                    borderWidth = innerStroke,
                    cornerRadius = invWidth * 0.035f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                InverterLabelPlate(
                    text = statusText,
                    textColor = statusColor,
                    borderColor = strokeColor,
                    borderWidth = innerStroke,
                    cornerRadius = invWidth * 0.035f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                InverterLabelPlate(
                    text = timeText,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    borderColor = strokeColor,
                    borderWidth = innerStroke,
                    cornerRadius = invWidth * 0.035f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InverterLabelPlate(
    text: String,
    textColor: Color,
    borderColor: Color,
    borderWidth: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(cornerRadius))
            .border(
                width = borderWidth,
                color = borderColor.copy(alpha = 0.85f),
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            lineHeight = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun getShortInverterStatusText(status: Int?): String = when (status) {
    0 -> "Ожидание"
    1 -> "Проверка"
    2 -> "В работе"
    3 -> "Внимание"
    4 -> "Ошибка"
    else -> "Неизвестно"
}

@Composable
private fun materialStatusGreen(): Color {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (isDark) statusGreenDark else statusGreenLight
}

@Composable
private fun getMaterialInverterStatusColor(status: Int?): Color = when (status) {
    0 -> MaterialTheme.colorScheme.onSurfaceVariant
    1 -> MaterialTheme.colorScheme.secondary
    2 -> materialStatusGreen()
    3 -> MaterialTheme.colorScheme.tertiary
    4 -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun formatShortInverterTime(timeStr: String?): String {
    if (timeStr.isNullOrBlank()) return "—"
    return try {
        val cleaned = timeStr.trim().replace("T", " ")
        val parts = cleaned.split(" ")
        if (parts.size >= 2) {
            val dateParts = parts[0].split("-")
            val timeParts = parts[1].split(":")
            if (dateParts.size == 3 && timeParts.size >= 2) {
                val year = dateParts[0].takeLast(2)
                val month = dateParts[1]
                val day = dateParts[2]
                val hour = timeParts[0]
                val minute = timeParts[1]
                return "$hour:$minute $day.$month.$year"
            }
        }
        val ldt = LocalDateTime.parse(timeStr.take(19))
        val day = ldt.day.toString().padStart(2, '0')
        val month = ldt.month.number.toString().padStart(2, '0')
        val year = ldt.year.toString().takeLast(2)
        val hour = ldt.hour.toString().padStart(2, '0')
        val minute = ldt.minute.toString().padStart(2, '0')
        "$hour:$minute $day.$month.$year"
    } catch (_: Exception) {
        timeStr
    }
}

@Preview
@Composable
fun PowerFlowDiagramOldPreview() {
    AppTheme {
        Surface(
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            PowerFlowDiagramOld(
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
                    inverterInternalTime = "2026-11-30T08:43:00",
                    generatorRelayOn = true,
                    isOnline = true,
                    batteryVoltage = 51.6,
                    lastGeneratorOnTime = "2026-11-30T03:18:00Z",
                    lastGeneratorOffTime = "2026-11-29T21:40:00Z",
                    generatorRunDurationSeconds = 1500,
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
