package com.impuls.solar_invertor_kmp.ui.uikit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object TopBarIcons {

    private var _swapIcon: ImageVector? = null
    val SwapIcon: ImageVector
        get() {
            if (_swapIcon != null) return _swapIcon!!
            _swapIcon = ImageVector.Builder(
                name = "SwapIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(12f, 2f)
                    arcTo(10f, 10f, 0f, true, true, 12f, 22f)
                    arcTo(10f, 10f, 0f, true, true, 12f, 2f)
                    close()

                    moveTo(8f, 9.5f)
                    horizontalLineTo(15.5f)
                    moveTo(13.5f, 7.5f)
                    lineTo(16f, 9.5f)
                    lineTo(13.5f, 11.5f)

                    moveTo(16f, 14.5f)
                    horizontalLineTo(8.5f)
                    moveTo(10.5f, 12.5f)
                    lineTo(8f, 14.5f)
                    lineTo(10.5f, 16.5f)
                }
            }.build()
            return _swapIcon!!
        }

    private var _plusIcon: ImageVector? = null
    val PlusIcon: ImageVector
        get() {
            if (_plusIcon != null) return _plusIcon!!
            _plusIcon = ImageVector.Builder(
                name = "PlusIcon",
                defaultWidth = 28.dp,
                defaultHeight = 28.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 2.5f,
                    strokeLineCap = StrokeCap.Round
                ) {
                    moveTo(12f, 4f)
                    verticalLineTo(20f)
                    moveTo(4f, 12f)
                    horizontalLineTo(20f)
                }
            }.build()
            return _plusIcon!!
        }

    private var _closeIcon: ImageVector? = null
    val CloseIcon: ImageVector
        get() {
            if (_closeIcon != null) return _closeIcon!!
            _closeIcon = ImageVector.Builder(
                name = "CloseIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF333333)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round
                ) {
                    moveTo(18f, 6f)
                    lineTo(6f, 18f)
                    moveTo(6f, 6f)
                    lineTo(18f, 18f)
                }
            }.build()
            return _closeIcon!!
        }

    private var _trashIcon: ImageVector? = null
    val TrashIcon: ImageVector
        get() {
            if (_trashIcon != null) return _trashIcon!!
            _trashIcon = ImageVector.Builder(
                name = "TrashIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFFE53935)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(3f, 6f)
                    horizontalLineTo(21f)

                    moveTo(19f, 6f)
                    verticalLineTo(19f)
                    curveTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
                    horizontalLineTo(7f)
                    curveTo(5.9f, 21f, 5f, 20.1f, 5f, 19f)
                    verticalLineTo(6f)

                    moveTo(8f, 6f)
                    verticalLineTo(4f)
                    curveTo(8f, 3.5f, 8.5f, 3f, 9f, 3f)
                    horizontalLineTo(15f)
                    curveTo(15.5f, 3f, 16f, 3.5f, 16f, 4f)
                    verticalLineTo(6f)

                    moveTo(10f, 11f)
                    verticalLineTo(16f)

                    moveTo(14f, 11f)
                    verticalLineTo(16f)
                }
            }.build()
            return _trashIcon!!
        }

    private var _chevronUpIcon: ImageVector? = null
    val ChevronUpIcon: ImageVector
        get() {
            if (_chevronUpIcon != null) return _chevronUpIcon!!
            _chevronUpIcon = ImageVector.Builder(
                name = "ChevronUpIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF616161)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(18f, 15f)
                    lineTo(12f, 9f)
                    lineTo(6f, 15f)
                }
            }.build()
            return _chevronUpIcon!!
        }

    private var _chevronDownIcon: ImageVector? = null
    val ChevronDownIcon: ImageVector
        get() {
            if (_chevronDownIcon != null) return _chevronDownIcon!!
            _chevronDownIcon = ImageVector.Builder(
                name = "ChevronDownIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF616161)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(6f, 9f)
                    lineTo(12f, 15f)
                    lineTo(18f, 9f)
                }
            }.build()
            return _chevronDownIcon!!
        }

    private var _editIcon: ImageVector? = null
    val EditIcon: ImageVector
        get() {
            if (_editIcon != null) return _editIcon!!
            _editIcon = ImageVector.Builder(
                name = "EditIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF1976D2)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(11f, 4f)
                    horizontalLineTo(4f)
                    arcTo(2f, 2f, 0f, false, false, 2f, 6f)
                    verticalLineTo(20f)
                    arcTo(2f, 2f, 0f, false, false, 4f, 22f)
                    horizontalLineTo(18f)
                    arcTo(2f, 2f, 0f, false, false, 20f, 20f)
                    verticalLineTo(13f)

                    moveTo(18.5f, 2.5f)
                    arcTo(2.121f, 2.121f, 0f, false, true, 21.5f, 5.5f)
                    lineTo(12f, 15f)
                    lineTo(8f, 16f)
                    lineTo(9f, 12f)
                    lineTo(18.5f, 2.5f)
                    close()
                }
            }.build()
            return _editIcon!!
        }

    private var _bellIcon: ImageVector? = null
    val BellIcon: ImageVector
        get() {
            if (_bellIcon != null) return _bellIcon!!
            _bellIcon = ImageVector.Builder(
                name = "BellIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF616161)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(18f, 8f)
                    arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                    curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                    horizontalLineTo(21f)
                    curveTo(21f, 17f, 18f, 15f, 18f, 8f)

                    moveTo(13.73f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 10.27f, 21f)
                }
            }.build()
            return _bellIcon!!
        }

    private var _bellOffIcon: ImageVector? = null
    val BellOffIcon: ImageVector
        get() {
            if (_bellOffIcon != null) return _bellOffIcon!!
            _bellOffIcon = ImageVector.Builder(
                name = "BellOffIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF9E9E9E)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(13.73f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 10.27f, 21f)

                    moveTo(18.63f, 13f)
                    curveTo(19f, 14.5f, 21f, 17f, 21f, 17f)
                    horizontalLineTo(7f)

                    moveTo(10.26f, 5.2f)
                    arcTo(6f, 6f, 0f, false, true, 18f, 8f)
                    curveTo(18f, 9.6f, 18.3f, 11f, 18.63f, 12f)

                    moveTo(6.34f, 6.34f)
                    curveTo(6.12f, 6.87f, 6f, 7.42f, 6f, 8f)
                    curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                    horizontalLineTo(5f)

                    moveTo(2f, 2f)
                    lineTo(22f, 22f)
                }
            }.build()
            return _bellOffIcon!!
        }

    private var _searchIcon: ImageVector? = null
    val SearchIcon: ImageVector
        get() {
            if (_searchIcon != null) return _searchIcon!!
            _searchIcon = ImageVector.Builder(
                name = "SearchIcon",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF616161)),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                ) {
                    moveTo(11f, 19f)
                    arcTo(8f, 8f, 0f, true, false, 11f, 3f)
                    arcTo(8f, 8f, 0f, true, false, 11f, 19f)
                    close()

                    moveTo(21f, 21f)
                    lineTo(16.65f, 16.65f)
                }
            }.build()
            return _searchIcon!!
        }
}
