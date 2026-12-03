package com.impuls.solar_invertor_kmp.ui.screens.inverter

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

@Composable
fun LoadingBoxIllustration(
    modifier: Modifier = Modifier
) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val boxTop = height * 0.45f
            val boxBottom = height * 0.75f
            val boxLeft = width * 0.28f
            val boxRight = width * 0.72f
            val boxCenter = width * 0.5f

            val boxPath = Path().apply {
                moveTo(boxCenter, boxTop + 15.dp.toPx())
                lineTo(boxRight, boxTop)
                lineTo(boxRight, boxBottom - 15.dp.toPx())
                lineTo(boxCenter, boxBottom)
                lineTo(boxLeft, boxBottom - 15.dp.toPx())
                lineTo(boxLeft, boxTop)
                close()
            }
            drawPath(path = boxPath, color = surfaceColor)
            drawPath(path = boxPath, color = outlineColor, style = Stroke(width = 1.5f.dp.toPx()))

            val planePath = Path().apply {
                moveTo(width * 0.58f, height * 0.25f)
                lineTo(width * 0.42f, height * 0.35f)
                lineTo(width * 0.48f, height * 0.35f)
                lineTo(width * 0.50f, height * 0.42f)
                lineTo(width * 0.53f, height * 0.35f)
                close()
            }
            drawPath(path = planePath, color = primaryContainerColor)
            drawPath(path = planePath, color = primaryColor, style = Stroke(width = 1.5f.dp.toPx()))
        }
    }
}

@Preview
@Composable
fun LoadingBoxIllustrationPreview() {
    AppTheme {
        LoadingBoxIllustration(modifier = Modifier.size(160.dp))
    }
}
