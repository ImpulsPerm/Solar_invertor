package com.impuls.solar_invertor_kmp.ui.screens.devices

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.MeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.MeteoParam
import com.impuls.solar_invertor_kmp.getPlatform
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme
import com.impuls.solar_invertor_kmp.ui.uikit.TopBarIcons
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.btn_cancel
import solar_invertor_kmp.shared.generated.resources.btn_create
import solar_invertor_kmp.shared.generated.resources.btn_save
import solar_invertor_kmp.shared.generated.resources.devices_add_inverter
import solar_invertor_kmp.shared.generated.resources.devices_edit_inverter
import solar_invertor_kmp.shared.generated.resources.devices_label_address
import solar_invertor_kmp.shared.generated.resources.devices_label_brand
import solar_invertor_kmp.shared.generated.resources.devices_label_device_id
import solar_invertor_kmp.shared.generated.resources.devices_label_ip_address
import solar_invertor_kmp.shared.generated.resources.devices_label_latitude
import solar_invertor_kmp.shared.generated.resources.devices_label_longitude
import solar_invertor_kmp.shared.generated.resources.devices_label_name
import solar_invertor_kmp.shared.generated.resources.devices_label_port
import solar_invertor_kmp.shared.generated.resources.devices_label_slave_id
import solar_invertor_kmp.shared.generated.resources.devices_meteo_binding
import solar_invertor_kmp.shared.generated.resources.devices_meteo_empty
import solar_invertor_kmp.shared.generated.resources.devices_meteo_search

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInverterDialog(
    inverterToEdit: InverterConfigDto?,
    allMeteoDevices: List<MeteoDeviceDto>,
    isMeteoLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (InverterConfigRequest) -> Unit,
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            AddEditInverterDialogContent(
                inverterToEdit = inverterToEdit,
                allMeteoDevices = allMeteoDevices,
                isMeteoLoading = isMeteoLoading,
                onDismiss = onDismiss,
                onSubmit = onSubmit,
            )
        }
    }
}

@Composable
fun AddEditInverterDialogContent(
    inverterToEdit: InverterConfigDto?,
    allMeteoDevices: List<MeteoDeviceDto>,
    isMeteoLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (InverterConfigRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHuawei = remember { getPlatform().isHuaweiDevice }

    val isEditMode = inverterToEdit != null

    var selectedBindings by remember(inverterToEdit) {
        mutableStateOf(
            inverterToEdit?.bindings?.map {
                BindingRequest(it.meteoDeviceId, it.paramId)
            }?.toSet() ?: emptySet()
        )
    }

    var expandedDeviceIds by remember { mutableStateOf(emptySet<Int>()) }
    var meteoSearchQuery by remember { mutableStateOf("") }
    var searchFieldTopPx by remember { mutableStateOf(0) }
    val dialogScrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val filteredMeteoDevices = remember(allMeteoDevices, meteoSearchQuery, selectedBindings) {
        val query = meteoSearchQuery.trim().lowercase()
        val filtered = if (query.isEmpty()) {
            allMeteoDevices
        } else {
            allMeteoDevices.filter { device ->
                device.name.lowercase().contains(query)
            }
        }
        filtered.sortedByDescending { device ->
            device.meteoParams.any { param ->
                selectedBindings.contains(BindingRequest(device.id.toLong(), param.id.toLong()))
            }
        }
    }

    val onToggleParamBinding = { meteoDeviceId: Long, paramId: Long ->
        val req = BindingRequest(meteoDeviceId, paramId)
        selectedBindings = if (selectedBindings.contains(req)) {
            selectedBindings - req
        } else {
            selectedBindings + req
        }
    }

    var name by remember { mutableStateOf(inverterToEdit?.name ?: "") }
    var deviceId by remember { mutableStateOf(inverterToEdit?.deviceId ?: "") }
    var brand by remember { mutableStateOf(inverterToEdit?.brand ?: "Deye") }
    var ipAddress by remember { mutableStateOf(inverterToEdit?.ipAddress ?: "") }
    var portText by remember { mutableStateOf(inverterToEdit?.port?.toString() ?: "502") }
    var slaveIdText by remember { mutableStateOf(inverterToEdit?.slaveId?.toString() ?: "1") }
    var address by remember { mutableStateOf(inverterToEdit?.address ?: "") }
    var latitudeText by remember { mutableStateOf(inverterToEdit?.latitude?.toString() ?: "0.0") }
    var longitudeText by remember { mutableStateOf(inverterToEdit?.longitude?.toString() ?: "0.0") }

    val isInputValid = name.isNotBlank() && deviceId.isNotBlank() && ipAddress.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxWidth()
            //.then(if (isHuawei) Modifier.imePadding() else Modifier)
            .padding(16.dp)
    ) {
        Text(
            text = if (isEditMode) stringResource(Res.string.devices_edit_inverter) else stringResource(
                Res.string.devices_add_inverter
            ),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(dialogScrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.devices_label_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deviceId,
                onValueChange = { deviceId = it },
                label = { Text(stringResource(Res.string.devices_label_device_id)) },
                singleLine = true,
                enabled = !isEditMode,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text(stringResource(Res.string.devices_label_brand)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ipAddress,
                onValueChange = { ipAddress = it },
                label = { Text(stringResource(Res.string.devices_label_ip_address)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = portText,
                    onValueChange = { portText = it },
                    label = { Text(stringResource(Res.string.devices_label_port)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = slaveIdText,
                    onValueChange = { slaveIdText = it },
                    label = { Text(stringResource(Res.string.devices_label_slave_id)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(Res.string.devices_label_address)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = latitudeText,
                    onValueChange = { latitudeText = it },
                    label = { Text(stringResource(Res.string.devices_label_latitude)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = longitudeText,
                    onValueChange = { longitudeText = it },
                    label = { Text(stringResource(Res.string.devices_label_longitude)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Meteo Devices Binding Section
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.devices_meteo_binding),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (isMeteoLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            } else if (allMeteoDevices.isEmpty()) {
                Text(
                    text = stringResource(Res.string.devices_meteo_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                OutlinedTextField(
                    value = meteoSearchQuery,
                    onValueChange = { meteoSearchQuery = it },
                    label = { Text(stringResource(Res.string.devices_meteo_search)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coordinates ->
                            searchFieldTopPx =
                                (dialogScrollState.value + coordinates.positionInParent().y).toInt()
                        }
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                coroutineScope.launch {
                                    dialogScrollState.animateScrollTo(searchFieldTopPx)
                                }
                            }
                        }
                )

                Spacer(modifier = Modifier.height(4.dp))

                val meteoScrollState = rememberScrollState()

                val extraImePadding = calculateImPaddings(isHuawei)



                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!isHuawei) Modifier.imePadding() else Modifier)
                        .padding(bottom = extraImePadding)
                        .heightIn(max = 240.dp)
                        .verticalScroll(meteoScrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filteredMeteoDevices.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.devices_meteo_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        filteredMeteoDevices.forEach { device ->
                            key(device.id) {
                                val isExpanded = expandedDeviceIds.contains(device.id)
                                val selectedCount = device.meteoParams.count { param ->
                                    selectedBindings.contains(
                                        BindingRequest(
                                            device.id.toLong(),
                                            param.id.toLong()
                                        )
                                    )
                                }
                                val hasSelectedParams = selectedCount > 0

                                val cardBgColor = if (hasSelectedParams) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }

                                val cardBorder = if (hasSelectedParams) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }

                                val titleColor = if (hasSelectedParams) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                                    border = cardBorder
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedDeviceIds = if (isExpanded) {
                                                        expandedDeviceIds - device.id
                                                    } else {
                                                        expandedDeviceIds + device.id
                                                    }
                                                }
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = device.name.ifBlank { "Метеостанция #${device.id}" },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = titleColor
                                                )
                                                if (hasSelectedParams) {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                                    ) {
                                                        Text(
                                                            text = "✓ $selectedCount",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(
                                                                horizontal = 6.dp,
                                                                vertical = 2.dp
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            Icon(
                                                imageVector = if (isExpanded) TopBarIcons.ChevronUpIcon else TopBarIcons.ChevronDownIcon,
                                                contentDescription = if (isExpanded) "Свернуть" else "Развернуть",
                                                tint = if (hasSelectedParams) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        AnimatedVisibility(
                                            visible = isExpanded,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp)
                                                    .padding(bottom = 8.dp)
                                            ) {
                                                device.meteoParams.forEach { param ->
                                                    val bindingReq = BindingRequest(
                                                        device.id.toLong(),
                                                        param.id.toLong()
                                                    )
                                                    val isChecked =
                                                        selectedBindings.contains(bindingReq)
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .clickable {
                                                                onToggleParamBinding(
                                                                    device.id.toLong(),
                                                                    param.id.toLong()
                                                                )
                                                            }
                                                            .padding(
                                                                vertical = 2.dp,
                                                                horizontal = 4.dp
                                                            ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Checkbox(
                                                            checked = isChecked,
                                                            onCheckedChange = {
                                                                onToggleParamBinding(
                                                                    device.id.toLong(),
                                                                    param.id.toLong()
                                                                )
                                                            }
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        val paramLabel =
                                                            if (param.label.isNotBlank()) " (${param.label})" else ""
                                                        Text(
                                                            text = "${param.name}$paramLabel",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.btn_cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val port = portText.toIntOrNull() ?: 502
                    val slaveId = slaveIdText.toIntOrNull() ?: 1
                    val lat = latitudeText.toDoubleOrNull() ?: 0.0
                    val lon = longitudeText.toDoubleOrNull() ?: 0.0
                    val config = InverterConfigRequest(
                        deviceId = deviceId.trim(),
                        brand = brand.ifBlank { "Deye" },
                        ipAddress = ipAddress.trim(),
                        port = port,
                        slaveId = slaveId,
                        name = name.trim(),
                        address = address.trim(),
                        latitude = lat,
                        longitude = lon,
                        bindings = selectedBindings.toList()
                    )
                    onSubmit(config)
                },
                enabled = isInputValid
            ) {
                Text(if (isEditMode) stringResource(Res.string.btn_save) else stringResource(Res.string.btn_create))
            }
        }
    }
}

@Preview
@Composable
fun AddInverterDialogPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            AddEditInverterDialogContent(
                inverterToEdit = null,
                allMeteoDevices = listOf(
                    MeteoDeviceDto(
                        id = 1,
                        name = "Метеостанция «Север»",
                        key = "meteo_01",
                        lastUpdate = "2026-10-26T15:00:00",
                        meteoParams = listOf(
                            MeteoParam(
                                id = 101,
                                idDevice = 1,
                                idUnit = 2,
                                name = "Температура",
                                label = "°C",
                                classIcon = "wi-thermometer",
                                value = "-18.5"
                            ),
                            MeteoParam(
                                id = 102,
                                idDevice = 1,
                                idUnit = 3,
                                name = "Влажность",
                                label = "%",
                                classIcon = "wi-humidity",
                                value = "78"
                            )
                        )
                    )
                ),
                isMeteoLoading = false,
                onDismiss = {},
                onSubmit = {}
            )
        }
    }
}

@Preview
@Composable
fun EditInverterDialogPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            AddEditInverterDialogContent(
                inverterToEdit = InverterConfigDto(
                    deviceId = "2604031464",
                    brand = "Deye",
                    ipAddress = "192.168.1.100",
                    port = 502,
                    slaveId = 1,
                    name = "Основной Инвертор",
                    address = "ул. Солнечная, д. 10",
                    latitude = 55.7558,
                    longitude = 37.6173
                ),
                allMeteoDevices = listOf(
                    MeteoDeviceDto(
                        id = 1,
                        name = "Метеостанция «Север»",
                        key = "meteo_01",
                        lastUpdate = "2026-10-26T15:00:00",
                        meteoParams = listOf(
                            MeteoParam(
                                id = 101,
                                idDevice = 1,
                                idUnit = 2,
                                name = "Температура",
                                label = "°C",
                                classIcon = "wi-thermometer",
                                value = "-18.5"
                            )
                        )
                    )
                ),
                isMeteoLoading = false,
                onDismiss = {},
                onSubmit = {}
            )
        }
    }
}
