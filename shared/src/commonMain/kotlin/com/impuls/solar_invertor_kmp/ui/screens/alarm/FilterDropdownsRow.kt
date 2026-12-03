package com.impuls.solar_invertor_kmp.ui.screens.alarm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

val ArrowDownIcon: ImageVector
    get() = ImageVector.Builder(
        name = "ArrowDown",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        path(
            fill = SolidColor(Color(0xFF666666))
        ) {
            moveTo(4f, 6f)
            lineTo(12f, 6f)
            lineTo(8f, 10f)
            close()
        }
    }.build()

val CheckIcon: ImageVector
    get() = ImageVector.Builder(
        name = "CheckIcon",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).apply {
        path(
            stroke = SolidColor(Color(0xFF1976D2)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 10f)
            lineTo(8f, 14f)
            lineTo(16f, 6f)
        }
    }.build()

@Composable
fun FilterDropdownsRow(
    uiState: AlarmsUiState,
    onAction: (AlarmsUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayDeviceText = if (uiState.deviceId.isNotEmpty()) {
        "Инвертор(${uiState.deviceId})"
    } else {
        "Инвертор"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Device Selector Dropdown
        Box(modifier = Modifier.weight(1f)) {
            DropdownButton(
                text = displayDeviceText,
                onClick = { onAction(AlarmsUiAction.ToggleDeviceDropdown(!uiState.isDeviceDropdownOpen)) }
            )
            DropdownMenu(
                expanded = uiState.isDeviceDropdownOpen,
                onDismissRequest = { onAction(AlarmsUiAction.ToggleDeviceDropdown(false)) }
            ) {
                if (uiState.devicesList.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text(displayDeviceText, color = MaterialTheme.colorScheme.primary) },
                        onClick = { onAction(AlarmsUiAction.ToggleDeviceDropdown(false)) }
                    )
                } else {
                    uiState.devicesList.forEach { dev ->
                        val devText = "Инвертор(${dev.deviceId})"
                        val isSelected = dev.deviceId == uiState.deviceId
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = devText,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = CheckIcon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            onClick = { onAction(AlarmsUiAction.OnDeviceChanged(dev.deviceId)) }
                        )
                    }
                }
            }
        }

        // Level Selector Dropdown
        Box(modifier = Modifier.weight(1f)) {
            DropdownButton(
                text = uiState.selectedLevel.title,
                onClick = { onAction(AlarmsUiAction.ToggleLevelDropdown(!uiState.isLevelDropdownOpen)) }
            )
            DropdownMenu(
                expanded = uiState.isLevelDropdownOpen,
                onDismissRequest = { onAction(AlarmsUiAction.ToggleLevelDropdown(false)) }
            ) {
                AlarmLevel.entries.forEach { level ->
                    val isSelected = level == uiState.selectedLevel
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = level.title,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = CheckIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onClick = { onAction(AlarmsUiAction.OnLevelChanged(level)) }
                    )
                }
            }
        }
    }
}

@Composable
fun DropdownButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Icon(
                imageVector = ArrowDownIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Preview
@Composable
fun FilterDropdownsRowPreview() {
    AppTheme {
        FilterDropdownsRow(
            uiState = AlarmsUiState(
                deviceId = "2604031464",
                selectedLevel = AlarmLevel.ALL,
                devicesList = listOf(
                    InverterDeviceStatusDto("2604031464", "Инвертор 1", "Deye", "192.168.1.100", true)
                )
            ),
            onAction = {}
        )
    }
}
