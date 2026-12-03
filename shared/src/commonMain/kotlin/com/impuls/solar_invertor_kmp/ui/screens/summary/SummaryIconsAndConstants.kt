package com.impuls.solar_invertor_kmp.ui.screens.summary

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

internal val PrimaryBlue = Color(0xFF0088FF)
internal val TextGray = Color(0xFF757575)
internal val BorderGray = Color(0xFFE0E0E0)

internal val ChecklistMenuIcon: ImageVector
    get() = ImageVector.Builder(
        name = "ChecklistMenu",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color(0xFF1C1B1F)),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 6f)
            lineTo(8f, 6f)
            moveTo(12f, 6f)
            lineTo(20f, 6f)
            moveTo(4f, 12f)
            lineTo(8f, 12f)
            moveTo(12f, 12f)
            lineTo(20f, 12f)
            moveTo(4f, 18f)
            lineTo(8f, 18f)
            moveTo(12f, 18f)
            lineTo(20f, 18f)
        }
    }.build()

internal val FilterIcon: ImageVector
    get() = ImageVector.Builder(
        name = "FilterIcon",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).apply {
        path(
            stroke = SolidColor(TextGray),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3f, 5f)
            lineTo(17f, 5f)
            moveTo(6f, 10f)
            lineTo(14f, 10f)
            moveTo(9f, 15f)
            lineTo(11f, 15f)
        }
    }.build()

internal val FullscreenIcon: ImageVector
    get() = ImageVector.Builder(
        name = "FullscreenIcon",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).apply {
        path(
            stroke = SolidColor(TextGray),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3f, 7f)
            lineTo(3f, 3f)
            lineTo(7f, 3f)
            moveTo(17f, 3f)
            lineTo(17f, 7f)
            moveTo(17f, 17f)
            lineTo(17f, 13f)
            moveTo(3f, 13f)
            lineTo(3f, 17f)
        }
    }.build()

internal val SolarIcon: ImageVector
    get() = ImageVector.Builder(
        name = "SolarIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(PrimaryBlue)
        ) {
            moveTo(4f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(16f)
            horizontalLineTo(4f)
            close()
            moveTo(6f, 6f)
            verticalLineTo(14f)
            horizontalLineTo(18f)
            verticalLineTo(6f)
            close()
        }
    }.build()

internal val LightbulbIcon: ImageVector
    get() = ImageVector.Builder(
        name = "LightbulbIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color(0xFFE53935))
        ) {
            moveTo(12f, 2f)
            arcTo(7f, 7f, 0f, false, false, 5f, 9f)
            quadTo(5f, 12f, 8f, 15f)
            lineTo(8f, 17f)
            lineTo(16f, 17f)
            lineTo(16f, 15f)
            quadTo(19f, 12f, 19f, 9f)
            arcTo(7f, 7f, 0f, false, false, 12f, 2f)
            close()
        }
    }.build()
