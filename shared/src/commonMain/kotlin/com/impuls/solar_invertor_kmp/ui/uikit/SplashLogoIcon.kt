package com.impuls.solar_invertor_kmp.ui.uikit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val SplashLogoIcon: ImageVector
    get() = ImageVector.Builder(
        name = "SplashLogoIcon",
        defaultWidth = 160.dp,
        defaultHeight = 160.dp,
        viewportWidth = 160f,
        viewportHeight = 160f
    ).apply {
        // 1. Sun & Sunrays
        path(fill = SolidColor(Color(0xFFFFB300))) {
            moveTo(80f, 35f)
            arcTo(18f, 18f, 0f, isMoreThanHalf = true, isPositiveArc = true, 80f, 71f)
            arcTo(18f, 18f, 0f, isMoreThanHalf = true, isPositiveArc = true, 80f, 35f)
            close()
        }
        path(
            stroke = SolidColor(Color(0xFFFFC107)),
            strokeLineWidth = 3.5f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(80f, 18f); lineTo(80f, 27f)
            moveTo(105f, 28f); lineTo(98f, 35f)
            moveTo(115f, 53f); lineTo(106f, 53f)
            moveTo(55f, 28f); lineTo(62f, 35f)
            moveTo(45f, 53f); lineTo(54f, 53f)
        }

        // 2. Solar Panel
        path(fill = SolidColor(Color(0xFF1565C0))) {
            moveTo(28f, 85f)
            lineTo(132f, 85f)
            lineTo(144f, 125f)
            lineTo(16f, 125f)
            close()
        }
        // Solar Panel Grid Lines
        path(
            stroke = SolidColor(Color(0xFF90CAF9)),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(24f, 98f); lineTo(136f, 98f)
            moveTo(20f, 111f); lineTo(140f, 111f)

            moveTo(54f, 85f); lineTo(46f, 125f)
            moveTo(80f, 85f); lineTo(80f, 125f)
            moveTo(106f, 85f); lineTo(114f, 125f)
        }

        // 3. Smart Inverter Unit
        path(fill = SolidColor(Color(0xFF1976D2))) {
            moveTo(50f, 125f)
            horizontalLineTo(110f)
            verticalLineTo(154f)
            horizontalLineTo(50f)
            close()
        }
        // Inverter Display Screen
        path(fill = SolidColor(Color(0xFF0D47A1))) {
            moveTo(60f, 132f)
            horizontalLineTo(100f)
            verticalLineTo(147f)
            horizontalLineTo(60f)
            close()
        }
        // LED Green Light Indicator
        path(fill = SolidColor(Color(0xFF00E676))) {
            moveTo(66f, 139f)
            arcTo(2.5f, 2.5f, 0f, true, true, 66f, 134f)
            arcTo(2.5f, 2.5f, 0f, true, true, 66f, 139f)
            close()
        }

        // 4. Energy Lightning Bolt Accent
        path(fill = SolidColor(Color(0xFFFFD54F))) {
            moveTo(82f, 60f)
            lineTo(72f, 80f)
            lineTo(81f, 80f)
            lineTo(76f, 100f)
            lineTo(90f, 76f)
            lineTo(81f, 76f)
            close()
        }
    }.build()
