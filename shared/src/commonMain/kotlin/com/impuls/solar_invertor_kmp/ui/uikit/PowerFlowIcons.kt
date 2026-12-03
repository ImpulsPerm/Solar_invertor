package com.impuls.solar_invertor_kmp.ui.uikit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object PowerFlowIcons {

    private var _solarPanel: ImageVector? = null
    val SolarPanel: ImageVector
        get() {
            if (_solarPanel != null) return _solarPanel!!
            _solarPanel = ImageVector.Builder(
                name = "SolarPanel",
                defaultWidth = 48.dp,
                defaultHeight = 48.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 1.6f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    // Top-Left Panel & Stand
                    moveTo(1.5f, 1.5f); horizontalLineTo(9.5f); verticalLineTo(7.5f); horizontalLineTo(1.5f); close()
                    moveTo(4.16f, 1.5f); verticalLineTo(7.5f)
                    moveTo(6.83f, 1.5f); verticalLineTo(7.5f)
                    moveTo(1.5f, 3.5f); horizontalLineTo(9.5f)
                    moveTo(1.5f, 5.5f); horizontalLineTo(9.5f)
                    moveTo(4.5f, 7.5f); verticalLineTo(9.5f); horizontalLineTo(6.5f); verticalLineTo(7.5f)

                    // Top-Right Panel & Stand
                    moveTo(14.5f, 1.5f); horizontalLineTo(22.5f); verticalLineTo(7.5f); horizontalLineTo(14.5f); close()
                    moveTo(17.16f, 1.5f); verticalLineTo(7.5f)
                    moveTo(19.83f, 1.5f); verticalLineTo(7.5f)
                    moveTo(14.5f, 3.5f); horizontalLineTo(22.5f)
                    moveTo(14.5f, 5.5f); horizontalLineTo(22.5f)
                    moveTo(17.5f, 7.5f); verticalLineTo(9.5f); horizontalLineTo(19.5f); verticalLineTo(7.5f)

                    // Bottom-Left Panel & Stand
                    moveTo(1.5f, 13.5f); horizontalLineTo(9.5f); verticalLineTo(19.5f); horizontalLineTo(1.5f); close()
                    moveTo(4.16f, 13.5f); verticalLineTo(19.5f)
                    moveTo(6.83f, 13.5f); verticalLineTo(19.5f)
                    moveTo(1.5f, 15.5f); horizontalLineTo(9.5f)
                    moveTo(1.5f, 17.5f); horizontalLineTo(9.5f)
                    moveTo(4.5f, 19.5f); verticalLineTo(21.5f); horizontalLineTo(6.5f); verticalLineTo(19.5f)

                    // Bottom-Right Panel & Stand
                    moveTo(14.5f, 13.5f); horizontalLineTo(22.5f); verticalLineTo(19.5f); horizontalLineTo(14.5f); close()
                    moveTo(17.16f, 13.5f); verticalLineTo(19.5f)
                    moveTo(19.83f, 13.5f); verticalLineTo(19.5f)
                    moveTo(14.5f, 15.5f); horizontalLineTo(22.5f)
                    moveTo(14.5f, 17.5f); horizontalLineTo(22.5f)
                    moveTo(17.5f, 19.5f); verticalLineTo(21.5f); horizontalLineTo(19.5f); verticalLineTo(19.5f)

                    // Center Sun Node
                    moveTo(10f, 12f)
                    arcTo(2f, 2f, 0f, true, true, 14f, 12f)
                    arcTo(2f, 2f, 0f, true, true, 10f, 12f)
                    close()

                    // Cardinal Sun Rays
                    moveTo(12f, 8.5f); verticalLineTo(9.8f)
                    moveTo(12f, 14.2f); verticalLineTo(15.5f)
                    moveTo(8.5f, 12f); horizontalLineTo(9.8f)
                    moveTo(14.2f, 12f); horizontalLineTo(15.5f)
                }
            }.build()
            return _solarPanel!!
        }

    fun getInverterBox(boxColor: Color): ImageVector {
        return ImageVector.Builder(
            name = "InverterBox_${boxColor.hashCode()}",
            defaultWidth = 48.dp,
            defaultHeight = 48.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF333333)),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top Pins with Circle Nodes
                moveTo(7.5f, 6.5f); verticalLineTo(3f); arcTo(0.8f, 0.8f, 0f, true, true, 7.5f, 1.4f); arcTo(0.8f, 0.8f, 0f, true, true, 7.5f, 3f)
                moveTo(12f, 6.5f); verticalLineTo(3f); arcTo(0.8f, 0.8f, 0f, true, true, 12f, 1.4f); arcTo(0.8f, 0.8f, 0f, true, true, 12f, 3f)
                moveTo(16.5f, 6.5f); verticalLineTo(3f); arcTo(0.8f, 0.8f, 0f, true, true, 16.5f, 1.4f); arcTo(0.8f, 0.8f, 0f, true, true, 16.5f, 3f)

                // Top Pin Rack Frame
                moveTo(5.5f, 1.5f); horizontalLineTo(18.5f); verticalLineTo(6.5f); horizontalLineTo(5.5f); close()
                moveTo(10f, 1.5f); verticalLineTo(6.5f)
                moveTo(14f, 1.5f); verticalLineTo(6.5f)

                // Bottom Pins with Circle Nodes
                moveTo(7.5f, 17.5f); verticalLineTo(21f); arcTo(0.8f, 0.8f, 0f, true, true, 7.5f, 22.6f); arcTo(0.8f, 0.8f, 0f, true, true, 7.5f, 21f)
                moveTo(12f, 17.5f); verticalLineTo(21f); arcTo(0.8f, 0.8f, 0f, true, true, 12f, 22.6f); arcTo(0.8f, 0.8f, 0f, true, true, 12f, 21f)
                moveTo(16.5f, 17.5f); verticalLineTo(21f); arcTo(0.8f, 0.8f, 0f, true, true, 16.5f, 22.6f); arcTo(0.8f, 0.8f, 0f, true, true, 16.5f, 21f)

                // Bottom Pin Rack Frame
                moveTo(5.5f, 17.5f); horizontalLineTo(18.5f); verticalLineTo(22.5f); horizontalLineTo(5.5f); close()
                moveTo(10f, 17.5f); verticalLineTo(22.5f)
                moveTo(14f, 17.5f); verticalLineTo(22.5f)

                // Main Rounded Body
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                curveTo(20.6f, 6.5f, 21.5f, 7.4f, 21.5f, 8.5f)
                verticalLineTo(15.5f)
                curveTo(21.5f, 16.6f, 20.6f, 17.5f, 19.5f, 17.5f)
                horizontalLineTo(4.5f)
                curveTo(3.4f, 17.5f, 2.5f, 16.6f, 2.5f, 15.5f)
                verticalLineTo(8.5f)
                curveTo(2.5f, 7.4f, 3.4f, 6.5f, 4.5f, 6.5f)
                close()

                // Display Screen (Left)
                moveTo(5f, 8.5f)
                horizontalLineTo(12f)
                curveTo(12.5f, 8.5f, 13f, 9f, 13f, 9.5f)
                verticalLineTo(14.5f)
                curveTo(13f, 15f, 12.5f, 15.5f, 12f, 15.5f)
                horizontalLineTo(5f)
                curveTo(4.5f, 15.5f, 4f, 15f, 4f, 14.5f)
                verticalLineTo(9.5f)
                curveTo(4f, 9f, 4.5f, 8.5f, 5f, 8.5f)
                close()

                // Vent Slots (Right)
                moveTo(14.5f, 8.5f); horizontalLineTo(19.5f); verticalLineTo(10.2f); horizontalLineTo(14.5f); close()
                moveTo(14.5f, 11.2f); horizontalLineTo(19.5f); verticalLineTo(12.8f); horizontalLineTo(14.5f); close()
                moveTo(14.5f, 13.8f); horizontalLineTo(19.5f); verticalLineTo(15.5f); horizontalLineTo(14.5f); close()
            }
        }.build()
    }

    val InverterBox: ImageVector
        get() = getInverterBox(Color(0xFF26A69A))

    private var _batteryUnit: ImageVector? = null
    val BatteryUnit: ImageVector
        get() {
            if (_batteryUnit != null) return _batteryUnit!!
            _batteryUnit = ImageVector.Builder(
                name = "BatteryUnit",
                defaultWidth = 48.dp,
                defaultHeight = 48.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    // Top Terminals
                    moveTo(4f, 1.8f); horizontalLineTo(8.5f); verticalLineTo(4f); horizontalLineTo(4f); close()
                    moveTo(15.5f, 1.8f); horizontalLineTo(20f); verticalLineTo(4f); horizontalLineTo(15.5f); close()

                    // Top Rim Bar
                    moveTo(1f, 4f); horizontalLineTo(23f); verticalLineTo(6.5f); horizontalLineTo(1f); close()

                    // Main Battery Body
                    moveTo(2.5f, 6.5f); horizontalLineTo(21.5f); verticalLineTo(19.5f); horizontalLineTo(2.5f); close()

                    // Bottom Base Bar
                    moveTo(1f, 19.5f); horizontalLineTo(23f); verticalLineTo(22.2f); horizontalLineTo(1f); close()

                    // Minus (-) Symbol on left
                    moveTo(5f, 13f); horizontalLineTo(8f)

                    // Plus (+) Symbol on right
                    moveTo(16.5f, 13f); horizontalLineTo(19.5f)
                    moveTo(18f, 11.5f); verticalLineTo(14.5f)

                    // Central Bold Lightning Bolt
                    moveTo(13f, 8.5f)
                    lineTo(9.5f, 13.5f)
                    horizontalLineTo(12f)
                    lineTo(11f, 18.5f)
                    lineTo(15f, 12f)
                    horizontalLineTo(12.5f)
                    close()
                }
            }.build()
            return _batteryUnit!!
        }

    private var _houseUnit: ImageVector? = null
    val HouseUnit: ImageVector
        get() {
            if (_houseUnit != null) return _houseUnit!!
            _houseUnit = ImageVector.Builder(
                name = "HouseUnit",
                defaultWidth = 48.dp,
                defaultHeight = 48.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    // Central Power Plug Prongs
                    moveTo(9f, 4.5f); verticalLineTo(8f)
                    moveTo(15f, 4.5f); verticalLineTo(8f)

                    // Plug Head & Body
                    moveTo(7f, 8f)
                    horizontalLineTo(17f)
                    curveTo(17.5f, 8f, 18f, 8.5f, 18f, 9f)
                    verticalLineTo(10f)
                    curveTo(18f, 12.5f, 16f, 15f, 13.5f, 15.5f)
                    verticalLineTo(22f)
                    moveTo(10.5f, 15.5f)
                    verticalLineTo(22f)
                    moveTo(6f, 10f)
                    curveTo(6f, 12.5f, 8f, 15f, 10.5f, 15.5f)
                    moveTo(6f, 10f)
                    verticalLineTo(9f)
                    curveTo(6f, 8.5f, 6.5f, 8f, 7f, 8f)

                    // Horizontal Grip Lines on Plug
                    moveTo(9.5f, 11.5f); horizontalLineTo(14.5f)
                    moveTo(9.5f, 13.2f); horizontalLineTo(14.5f)

                    // Inner Arc around plug
                    moveTo(4.5f, 12f)
                    arcTo(7.5f, 7.5f, 0f, true, true, 19.5f, 12f)

                    // Outer Arc around left & bottom
                    moveTo(1.5f, 12f)
                    arcTo(10.5f, 10.5f, 0f, false, false, 12f, 22.5f)
                    arcTo(10.5f, 10.5f, 0f, false, false, 22f, 14f)

                    // Top-Right Lightning Bolt
                    moveTo(21.5f, 1f)
                    lineTo(17f, 8.5f)
                    horizontalLineTo(20f)
                    lineTo(17.5f, 14.5f)
                    lineTo(22.5f, 5.5f)
                    horizontalLineTo(19.5f)
                    close()

                    // Sparkle pluses bottom left
                    moveTo(5.5f, 16.5f); horizontalLineTo(7.5f)
                    moveTo(6.5f, 15.5f); verticalLineTo(17.5f)

                    moveTo(2.5f, 19.5f); horizontalLineTo(4.5f)
                    moveTo(3.5f, 18.5f); verticalLineTo(20.5f)
                }
            }.build()
            return _houseUnit!!
        }

    private var _generatorUnit: ImageVector? = null
    val GeneratorUnit: ImageVector
        get() {
            if (_generatorUnit != null) return _generatorUnit!!
            _generatorUnit = ImageVector.Builder(
                name = "GeneratorUnit",
                defaultWidth = 48.dp,
                defaultHeight = 48.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    // Outer Frame
                    moveTo(1.5f, 6.5f)
                    horizontalLineTo(22.5f)
                    verticalLineTo(20f)
                    horizontalLineTo(1.5f)
                    close()

                    // Bottom Base
                    moveTo(1.5f, 21.5f); horizontalLineTo(22.5f)

                    // Top Fuel Cap
                    moveTo(4.5f, 3.5f); horizontalLineTo(9.5f); verticalLineTo(6.5f); horizontalLineTo(4.5f); close()
                    moveTo(6f, 6.5f); verticalLineTo(5f)
                    moveTo(8f, 6.5f); verticalLineTo(5f)

                    // Top Right Exhaust Pipe
                    moveTo(18f, 6.5f); verticalLineTo(3.5f); curveTo(18f, 2f, 19.5f, 2f, 21f, 2f); lineTo(22.5f, 3.5f)

                    // Vertical Internal Divider Door
                    moveTo(13f, 6.5f); verticalLineTo(20f)

                    // Door Hinges
                    moveTo(13f, 9.5f); horizontalLineTo(14f)
                    moveTo(13f, 17f); horizontalLineTo(14f)

                    // Left Engine Top Section
                    moveTo(3f, 8.5f); horizontalLineTo(11.5f); verticalLineTo(12.5f); horizontalLineTo(3f); close()
                    moveTo(4.5f, 10f); horizontalLineTo(6f)

                    // Left Engine Bottom Section
                    moveTo(3f, 13.5f); horizontalLineTo(11.5f); verticalLineTo(18f); horizontalLineTo(3f); close()
                    moveTo(4.5f, 15.5f); horizontalLineTo(10f)

                    // Right Control Door Lightning
                    moveTo(17f, 9.5f)
                    lineTo(14.5f, 13.5f)
                    horizontalLineTo(17f)
                    lineTo(16f, 17.5f)
                    lineTo(19f, 12.5f)
                    horizontalLineTo(16.5f)
                    close()
                }
            }.build()
            return _generatorUnit!!
        }

    private var _gridUnit: ImageVector? = null
    val GridUnit: ImageVector
        get() {
            if (_gridUnit != null) return _gridUnit!!
            _gridUnit = ImageVector.Builder(
                name = "GridUnit",
                defaultWidth = 48.dp,
                defaultHeight = 48.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 1.6f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    // Left Tower
                    moveTo(1.5f, 21.5f); lineTo(5f, 2.5f); horizontalLineTo(7f); lineTo(10.5f, 21.5f)
                    moveTo(1f, 6.5f); horizontalLineTo(11f)
                    moveTo(0.5f, 10.5f); horizontalLineTo(11.5f)
                    moveTo(0.5f, 14.5f); horizontalLineTo(11.5f)
                    // Hanging insulators on Left Tower
                    moveTo(1f, 6.5f); verticalLineTo(8f)
                    moveTo(11f, 6.5f); verticalLineTo(8f)
                    moveTo(0.5f, 10.5f); verticalLineTo(12f)
                    moveTo(11.5f, 10.5f); verticalLineTo(12f)
                    moveTo(0.5f, 14.5f); verticalLineTo(16f)
                    moveTo(11.5f, 14.5f); verticalLineTo(16f)
                    // X-bracing on Left Tower
                    moveTo(4.5f, 6.5f); lineTo(7.5f, 10.5f); moveTo(7.5f, 6.5f); lineTo(4.5f, 10.5f)
                    moveTo(3.8f, 10.5f); lineTo(8.2f, 14.5f); moveTo(8.2f, 10.5f); lineTo(3.8f, 14.5f)
                    moveTo(3f, 14.5f); lineTo(9f, 21.5f); moveTo(9f, 14.5f); lineTo(3f, 21.5f)

                    // Right Tower
                    moveTo(13.5f, 21.5f); lineTo(17f, 2.5f); horizontalLineTo(19f); lineTo(22.5f, 21.5f)
                    moveTo(13f, 6.5f); horizontalLineTo(23f)
                    moveTo(12.5f, 10.5f); horizontalLineTo(23.5f)
                    moveTo(12.5f, 14.5f); horizontalLineTo(23.5f)
                    // Hanging insulators on Right Tower
                    moveTo(13f, 6.5f); verticalLineTo(8f)
                    moveTo(23f, 6.5f); verticalLineTo(8f)
                    moveTo(12.5f, 10.5f); verticalLineTo(12f)
                    moveTo(23.5f, 10.5f); verticalLineTo(12f)
                    moveTo(12.5f, 14.5f); verticalLineTo(16f)
                    moveTo(23.5f, 14.5f); verticalLineTo(16f)
                    // X-bracing on Right Tower
                    moveTo(16.5f, 6.5f); lineTo(19.5f, 10.5f); moveTo(19.5f, 6.5f); lineTo(16.5f, 10.5f)
                    moveTo(15.8f, 10.5f); lineTo(20.2f, 14.5f); moveTo(20.2f, 10.5f); lineTo(15.8f, 14.5f)
                    moveTo(15f, 14.5f); lineTo(21f, 21.5f); moveTo(21f, 14.5f); lineTo(15f, 21.5f)

                    // Ground Base Line
                    moveTo(0.5f, 21.5f); horizontalLineTo(23.5f)
                }
            }.build()
            return _gridUnit!!
        }

    private var _sunWeather: ImageVector? = null
    val SunWeather: ImageVector
        get() {
            if (_sunWeather != null) return _sunWeather!!
            _sunWeather = ImageVector.Builder(
                name = "SunWeather",
                defaultWidth = 36.dp,
                defaultHeight = 36.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color(0xFFFBC02D))) {
                    moveTo(12f, 7f)
                    arcTo(5f, 5f, 0f, true, true, 12f, 17f)
                    arcTo(5f, 5f, 0f, true, true, 12f, 7f)
                    close()

                    moveTo(12f, 1f); verticalLineTo(4f)
                    moveTo(12f, 20f); verticalLineTo(23f)
                    moveTo(4.22f, 4.22f); lineTo(6.34f, 6.34f)
                    moveTo(17.66f, 17.66f); lineTo(19.78f, 19.78f)
                    moveTo(1f, 12f); horizontalLineTo(4f)
                    moveTo(20f, 12f); horizontalLineTo(23f)
                    moveTo(4.22f, 19.78f); lineTo(6.34f, 17.66f)
                    moveTo(17.66f, 6.34f); lineTo(19.78f, 4.22f)
                }
            }.build()
            return _sunWeather!!
        }
}
