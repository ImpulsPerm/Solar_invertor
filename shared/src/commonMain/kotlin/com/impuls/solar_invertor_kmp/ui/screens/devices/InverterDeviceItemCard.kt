package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDeviceStatusDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_delete
import solar_invertor_kmp.shared.generated.resources.devices_status_offline
import solar_invertor_kmp.shared.generated.resources.devices_status_online
import solar_invertor_kmp.shared.generated.resources.invertor
import solar_invertor_kmp.shared.generated.resources.users_edit_user

@Composable
fun InverterDeviceItemCard(
    device: InverterDeviceStatusDto,
    isAdmin: Boolean,
    isNotificationsEnabled: Boolean = true,
    onNotificationClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val onlineColor = Color(0xFF2E7D32)
    val offlineColor = MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Device Icon Frame
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.invertor),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Content Column spanning the remaining width (under right action icons too)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Top Row inside content: Title & Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = device.name.ifBlank { "Инвертор ${device.deviceId}" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Status Badge
                        val statusBg = if (device.isOnline) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        val statusColor = if (device.isOnline) onlineColor else offlineColor

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (device.isOnline) stringResource(Res.string.devices_status_online) else stringResource(Res.string.devices_status_offline),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }

                        // Brand Tag on a new line
                        if (device.brand.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = device.brand,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Action Buttons (top right)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = onNotificationClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (isNotificationsEnabled) {
                                Text("🔔", fontSize = 15.sp)
                            } else {
                                Icon(
                                    imageVector = TopBarIcons.BellOffIcon,
                                    contentDescription = "Уведомления отключены",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = onEditClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = TopBarIcons.EditIcon,
                                    contentDescription = stringResource(Res.string.users_edit_user),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = TopBarIcons.TrashIcon,
                                    contentDescription = stringResource(Res.string.btn_delete),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Serial Number & IP details - spans full width under the right action icons!
                val detailsText = "SN: ${device.deviceId}" + if (device.ipAddress.isNotBlank()) " | IP: ${device.ipAddress}" else ""
                Text(
                    text = detailsText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    softWrap = true
                )
            }
        }
    }
}

@Preview
@Composable
fun InverterDeviceItemCardOnlinePreview() {
    AppTheme {
        InverterDeviceItemCard(
            device = InverterDeviceStatusDto(
                deviceId = "2604031464",
                name = "Инвертор 1",
                brand = "Deye",
                ipAddress = "192.168.1.100",
                isOnline = true
            ),
            isAdmin = true,
            onEditClick = {},
            onDeleteClick = {},
            onClick = {}
        )
    }
}

@Preview
@Composable
fun InverterDeviceItemCardOnlineNightPreview() {
    AppTheme(
        darkTheme = true
    ) {
        InverterDeviceItemCard(
            device = InverterDeviceStatusDto(
                deviceId = "2604031464",
                name = "Инвертор 1",
                brand = "Deye",
                ipAddress = "192.168.1.100",
                isOnline = true
            ),
            isAdmin = true,
            onEditClick = {},
            onDeleteClick = {},
            onClick = {}
        )
    }
}

@Preview
@Composable
fun InverterDeviceItemCardOfflinePreview() {
    AppTheme {
        InverterDeviceItemCard(
            device = InverterDeviceStatusDto(
                deviceId = "2604031465",
                name = "Резервный инвертор",
                brand = "Deye",
                ipAddress = "192.168.1.101",
                isOnline = false
            ),
            isAdmin = false,
            isNotificationsEnabled = false,
            onEditClick = {},
            onDeleteClick = {},
            onClick = {}
        )
    }
}
