package com.impuls.solar_invertor_kmp.ui.screens.alarm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

private val PrimaryBlue = Color(0xFF1976D2)
private val TextGray = Color(0xFF757575)

@Composable
fun EmptyAlarmsState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SleepingBellIllustration(modifier = Modifier.size(180.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Нет активных ошибок",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
            color = TextGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SleepingBellIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val bellColor = Color(0xFFF2F4F7)
            val eyeColor = Color(0xFFB0BEC5)

            // Bell Body Path
            val bellPath = Path().apply {
                val bellBottom = height * 0.65f
                moveTo(width * 0.5f, height * 0.32f)
                cubicTo(
                    width * 0.68f, height * 0.36f,
                    width * 0.72f, height * 0.54f,
                    width * 0.75f, bellBottom
                )
                quadraticTo(width * 0.5f, bellBottom + 10.dp.toPx(), width * 0.25f, bellBottom)
                cubicTo(
                    width * 0.28f, height * 0.54f,
                    width * 0.32f, height * 0.36f,
                    width * 0.5f, height * 0.32f
                )
                close()
            }
            drawPath(path = bellPath, color = bellColor)

            // Bell Clapper
            drawCircle(
                color = Color(0xFFE0E0E0),
                radius = 8.dp.toPx(),
                center = Offset(width * 0.5f, height * 0.68f)
            )

            // Sleeping Eyes (- -)
            val leftEyePath = Path().apply {
                moveTo(width * 0.42f, height * 0.50f)
                quadraticTo(width * 0.45f, height * 0.53f, width * 0.48f, height * 0.50f)
            }
            drawPath(leftEyePath, color = eyeColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            val rightEyePath = Path().apply {
                moveTo(width * 0.52f, height * 0.50f)
                quadraticTo(width * 0.55f, height * 0.53f, width * 0.58f, height * 0.50f)
            }
            drawPath(rightEyePath, color = eyeColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            // Nose dot
            drawCircle(
                color = eyeColor,
                radius = 2.dp.toPx(),
                center = Offset(width * 0.5f, height * 0.55f)
            )
        }

        // Floating Z Z Z text
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 28.dp, end = 32.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "Z",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = "Z",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(start = 6.dp)
                )
                Text(
                    text = "Z",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun EmptyAlarmsStatePreview() {
    AppTheme {
        EmptyAlarmsState()
    }
}
