package com.impuls.solar_invertor_kmp.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingMeteoDeviceDto
import com.impuls.solar_invertor_kmp.data.remote.dto.BindingParamDto
import com.impuls.solar_invertor_kmp.ui.theme.AppTheme

@Composable
fun MeteoParamsSection(
    meteoDevices: List<BindingMeteoDeviceDto>,
    modifier: Modifier = Modifier
) {
    val activeDevices = remember(meteoDevices) {
        meteoDevices.filter { it.bindingParamDtos.isNotEmpty() }
    }

    if (activeDevices.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        activeDevices.forEach { device ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌤️",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = device.name.ifBlank { "Метеопараметры" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val params = device.bindingParamDtos
                    val chunkedParams = params.chunked(2)

                    chunkedParams.forEachIndexed { index, rowParams ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowParams.forEach { param ->
                                MeteoParamItemCard(
                                    param = param,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowParams.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeteoParamItemCard(
    param: BindingParamDto,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = getParamIcon(param),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                val unitLabel = getUnitLabel(param)
                val valueText = if (unitLabel.isNotBlank()) "${param.value} $unitLabel" else param.value
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (param.label.isNotBlank()) {
                    Text(
                        text = param.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

fun getUnitLabel(param: BindingParamDto): String {
    return when (param.idUnit) {
        2 -> "°C"
        3 -> "%"
        4 -> "мм.рт.ст."
        5 -> "м"
        6 -> "в"
        else -> ""
    }
}

fun getParamIcon(param: BindingParamDto): String {
    val nameLower = param.name.lowercase()
    val classIconLower = param.classIcon.lowercase()
    val labelLower = param.label.lowercase()

    return when {
        param.idUnit == 2 || nameLower.contains("темп") || labelLower.contains("°c") || classIconLower.contains("temp") || classIconLower.contains("thermometer") -> "🌡️"
        param.idUnit == 3 || nameLower.contains("влажн") || labelLower.contains("%") || classIconLower.contains("humidity") -> "💧"
        param.idUnit == 4 || nameLower.contains("давл") || classIconLower.contains("barometer") || classIconLower.contains("pressure") -> "⏱️"
        param.idUnit == 5 || nameLower.contains("ветер") || nameLower.contains("скорост") || classIconLower.contains("wind") -> "💨"
        param.idUnit == 6 || nameLower.contains("солн") || nameLower.contains("инсол") || nameLower.contains("излуч") || classIconLower.contains("sun") -> "☀️"
        nameLower.contains("дожд") || nameLower.contains("осад") || classIconLower.contains("rain") -> "🌧️"
        else -> "📊"
    }
}

@Preview
@Composable
fun MeteoParamsSectionPreview() {
    AppTheme {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            MeteoParamsSection(
                meteoDevices = listOf(
                    BindingMeteoDeviceDto(
                        id = 1,
                        name = "Метеостанция «Север»",
                        key = "meteo_01",
                        inBinding = true,
                        bindingParamDtos = listOf(
                            BindingParamDto(
                                id = 101,
                                idDevice = 1,
                                idUnit = 2,
                                name = "Температура воздуха",
                                label = "°C",
                                value = "-18.5",
                                classIcon = "wi-thermometer",
                                inBinding = true
                            ),
                            BindingParamDto(
                                id = 102,
                                idDevice = 1,
                                idUnit = 3,
                                name = "Влажность",
                                label = "%",
                                value = "78",
                                classIcon = "wi-humidity",
                                inBinding = true
                            )
                        )
                    )
                )
            )
        }
    }
}

@Preview
@Composable
fun MeteoParamItemCardPreview() {
    AppTheme {
        Surface(
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            MeteoParamItemCard(
                param = BindingParamDto(
                    id = 101,
                    idDevice = 1,
                    idUnit = 2,
                    name = "Температура воздуха",
                    label = "°C",
                    value = "-18.5",
                    classIcon = "wi-thermometer",
                    inBinding = true
                )
            )
        }
    }
}
