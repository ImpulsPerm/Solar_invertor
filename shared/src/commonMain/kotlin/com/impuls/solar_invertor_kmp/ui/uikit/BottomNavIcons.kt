package com.impuls.solar_invertor_kmp.ui.uikit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object BottomNavIcons {

    private var _homeFilled: ImageVector? = null
    val HomeFilled: ImageVector
        get() {
            if (_homeFilled != null) return _homeFilled!!
            _homeFilled = ImageVector.Builder(
                name = "HomeFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color(0xFF1976D2))) {
                    moveTo(12f, 2f)
                    curveTo(11.3f, 2f, 10.6f, 2.4f, 10.1f, 3f)
                    lineTo(2.8f, 9.8f)
                    curveTo(2.1f, 10.4f, 2f, 11.3f, 2.5f, 12f)
                    curveTo(3f, 12.7f, 3.9f, 12.9f, 4.6f, 12.3f)
                    lineTo(5f, 11.9f)
                    verticalLineTo(19.5f)
                    curveTo(5f, 20.9f, 6.1f, 22f, 7.5f, 22f)
                    horizontalLineTo(9.5f)
                    verticalLineTo(15.5f)
                    curveTo(9.5f, 14.1f, 10.6f, 13f, 12f, 13f)
                    curveTo(13.4f, 13f, 14.5f, 14.1f, 14.5f, 15.5f)
                    verticalLineTo(22f)
                    horizontalLineTo(16.5f)
                    curveTo(17.9f, 22f, 19f, 20.9f, 19f, 19.5f)
                    verticalLineTo(11.9f)
                    lineTo(19.4f, 12.3f)
                    curveTo(20.1f, 12.9f, 21f, 12.7f, 21.5f, 12f)
                    curveTo(22f, 11.3f, 21.9f, 10.4f, 21.2f, 9.8f)
                    lineTo(13.9f, 3f)
                    curveTo(13.5f, 2.4f, 12.8f, 2f, 12f, 2f)
                    close()
                }
            }.build()
            return _homeFilled!!
        }

    private var _homeOutlined: ImageVector? = null
    val HomeOutlined: ImageVector
        get() {
            if (_homeOutlined != null) return _homeOutlined!!
            _homeOutlined = ImageVector.Builder(
                name = "HomeOutlined",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color(0xFF757575))) {
                    moveTo(12f, 2f)
                    curveTo(11.3f, 2f, 10.6f, 2.4f, 10.1f, 3f)
                    lineTo(2.8f, 9.8f)
                    curveTo(2.1f, 10.4f, 2f, 11.3f, 2.5f, 12f)
                    curveTo(3f, 12.7f, 3.9f, 12.9f, 4.6f, 12.3f)
                    lineTo(5f, 11.9f)
                    verticalLineTo(19.5f)
                    curveTo(5f, 20.9f, 6.1f, 22f, 7.5f, 22f)
                    horizontalLineTo(9.5f)
                    verticalLineTo(15.5f)
                    curveTo(9.5f, 14.1f, 10.6f, 13f, 12f, 13f)
                    curveTo(13.4f, 13f, 14.5f, 14.1f, 14.5f, 15.5f)
                    verticalLineTo(22f)
                    horizontalLineTo(16.5f)
                    curveTo(17.9f, 22f, 19f, 20.9f, 19f, 19.5f)
                    verticalLineTo(11.9f)
                    lineTo(19.4f, 12.3f)
                    curveTo(20.1f, 12.9f, 21f, 12.7f, 21.5f, 12f)
                    curveTo(22f, 11.3f, 21.9f, 10.4f, 21.2f, 9.8f)
                    lineTo(13.9f, 3f)
                    curveTo(13.5f, 2.4f, 12.8f, 2f, 12f, 2f)
                    close()
                }
            }.build()
            return _homeOutlined!!
        }

    private var _deviceIcon: ImageVector? = null
    val DeviceIcon: ImageVector
        get() {
            if (_deviceIcon != null) return _deviceIcon!!
            _deviceIcon = ImageVector.Builder(
                name = "DeviceIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                // Tier 1 (top)
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(2.5f, 2.5f)
                    horizontalLineTo(16f)
                    curveTo(17f, 2.5f, 17.5f, 3.2f, 17.5f, 4f)
                    verticalLineTo(7.5f)
                    curveTo(17.5f, 8.3f, 17f, 9f, 16f, 9f)
                    horizontalLineTo(2.5f)
                    curveTo(2f, 9f, 1.5f, 8.3f, 1.5f, 7.5f)
                    verticalLineTo(4f)
                    curveTo(1.5f, 3.2f, 2f, 2.5f, 2.5f, 2.5f)
                    close()

                    moveTo(17.5f, 2.5f)
                    horizontalLineTo(21.5f)
                    curveTo(22f, 2.5f, 22.5f, 3.2f, 22.5f, 4f)
                    verticalLineTo(7.5f)
                    curveTo(22.5f, 8.3f, 22f, 9f, 21.5f, 9f)
                    horizontalLineTo(17.5f)

                    // Details inside top tier
                    moveTo(3.5f, 4.5f)
                    horizontalLineTo(10f)

                    moveTo(3.5f, 7f)
                    horizontalLineTo(7f)

                    // 'A' letter in right block
                    moveTo(19.2f, 7.5f)
                    lineTo(20f, 4f)
                    lineTo(20.8f, 7.5f)
                    moveTo(19.5f, 6.2f)
                    horizontalLineTo(20.5f)
                }

                // Tier 2 (middle)
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(2.5f, 9.8f)
                    horizontalLineTo(16f)
                    curveTo(17f, 9.8f, 17.5f, 10.5f, 17.5f, 11.3f)
                    verticalLineTo(14.8f)
                    curveTo(17.5f, 15.6f, 17f, 16.3f, 16f, 16.3f)
                    horizontalLineTo(2.5f)
                    curveTo(2f, 16.3f, 1.5f, 15.6f, 1.5f, 14.8f)
                    verticalLineTo(11.3f)
                    curveTo(1.5f, 10.5f, 2f, 9.8f, 2.5f, 9.8f)
                    close()

                    moveTo(17.5f, 9.8f)
                    horizontalLineTo(21.5f)
                    curveTo(22f, 9.8f, 22.5f, 10.5f, 22.5f, 11.3f)
                    verticalLineTo(14.8f)
                    curveTo(22.5f, 15.6f, 22f, 16.3f, 21.5f, 16.3f)
                    horizontalLineTo(17.5f)

                    // Details inside middle tier
                    moveTo(3.5f, 11.8f)
                    horizontalLineTo(11f)

                    moveTo(3.5f, 14.3f)
                    horizontalLineTo(8f)

                    // 'B' letter in right block
                    moveTo(19.3f, 11f)
                    horizontalLineTo(20.5f)
                    curveTo(21f, 11f, 21f, 12.2f, 20.5f, 12.2f)
                    horizontalLineTo(19.3f)
                    horizontalLineTo(20.6f)
                    curveTo(21.1f, 12.2f, 21.1f, 13.5f, 20.6f, 13.5f)
                    horizontalLineTo(19.3f)
                    verticalLineTo(11f)
                }

                // Tier 3 (bottom)
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(2.5f, 17.1f)
                    horizontalLineTo(16f)
                    curveTo(17f, 17.1f, 17.5f, 17.8f, 17.5f, 18.6f)
                    verticalLineTo(21.5f)
                    horizontalLineTo(1.5f)
                    verticalLineTo(18.6f)
                    curveTo(1.5f, 17.8f, 2f, 17.1f, 2.5f, 17.1f)
                    close()

                    moveTo(17.5f, 17.1f)
                    horizontalLineTo(21.5f)
                    curveTo(22f, 17.1f, 22.5f, 17.8f, 22.5f, 18.6f)
                    verticalLineTo(21.5f)
                    horizontalLineTo(17.5f)

                    // Details inside bottom tier
                    moveTo(3.5f, 19f)
                    horizontalLineTo(12f)

                    // 'C' letter in right block
                    moveTo(21f, 18.5f)
                    curveTo(19.5f, 18.5f, 19.5f, 20.8f, 21f, 20.8f)
                }
            }.build()
            return _deviceIcon!!
        }

    private var _summaryIcon: ImageVector? = null
    val SummaryIcon: ImageVector
        get() {
            if (_summaryIcon != null) return _summaryIcon!!
            _summaryIcon = ImageVector.Builder(
                name = "SummaryIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                // Window Frame & Charts
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(2.5f, 3f)
                    horizontalLineTo(21.5f)
                    curveTo(22f, 3f, 22.5f, 3.5f, 22.5f, 4f)
                    verticalLineTo(12f)

                    moveTo(22.5f, 12f)
                    verticalLineTo(16.5f)
                    curveTo(22.5f, 17.2f, 22f, 17.5f, 21.5f, 17.5f)
                    horizontalLineTo(12.5f)

                    moveTo(2.5f, 3f)
                    verticalLineTo(16.5f)
                    curveTo(2.5f, 17.2f, 3f, 17.5f, 3.5f, 17.5f)
                    horizontalLineTo(12.5f)

                    // Line chart top right
                    moveTo(10f, 9.5f)
                    lineTo(12.5f, 6.5f)
                    lineTo(15.5f, 8.5f)
                    lineTo(19.5f, 4.5f)

                    // Chart point dots
                    moveTo(12.5f, 6.5f)
                    lineTo(12.5f, 6.6f)
                    moveTo(15.5f, 8.5f)
                    lineTo(15.5f, 8.6f)
                    moveTo(19.5f, 4.5f)
                    lineTo(19.5f, 4.6f)

                    // Bars bottom left
                    moveTo(4.5f, 16f)
                    verticalLineTo(13.5f)

                    moveTo(7f, 16f)
                    verticalLineTo(11.5f)

                    moveTo(9.5f, 16f)
                    verticalLineTo(10f)

                    // Top left menu lines
                    moveTo(4.5f, 6f)
                    horizontalLineTo(8f)

                    moveTo(4.5f, 8f)
                    horizontalLineTo(8f)
                }

                // Gear / Badge circle
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(17.5f, 12.5f)
                    arcTo(4.5f, 4.5f, 0f, true, true, 17.5f, 21.5f)
                    arcTo(4.5f, 4.5f, 0f, true, true, 17.5f, 12.5f)
                    close()

                    moveTo(17.5f, 15.5f)
                    arcTo(1.5f, 1.5f, 0f, true, true, 17.5f, 18.5f)
                    arcTo(1.5f, 1.5f, 0f, true, true, 17.5f, 15.5f)
                    close()

                    // Gear teeth marks
                    moveTo(17.5f, 12.5f)
                    lineTo(17.5f, 13.5f)
                    moveTo(17.5f, 20.5f)
                    lineTo(17.5f, 21.5f)
                    moveTo(13f, 17f)
                    lineTo(14f, 17f)
                    moveTo(21f, 17f)
                    lineTo(22f, 17f)
                }
            }.build()
            return _summaryIcon!!
        }

    private var _menuIcon: ImageVector? = null
    val MenuIcon: ImageVector
        get() {
            if (_menuIcon != null) return _menuIcon!!
            _menuIcon = ImageVector.Builder(
                name = "MenuIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF757575)),
                    strokeLineWidth = 3.2f,
                    strokeLineCap = StrokeCap.Round
                ) {
                    moveTo(3f, 5.5f)
                    horizontalLineTo(21f)

                    moveTo(3f, 12f)
                    horizontalLineTo(21f)

                    moveTo(3f, 18.5f)
                    horizontalLineTo(21f)
                }
            }.build()
            return _menuIcon!!
        }
}
