package com.impuls.solar_invertor_kmp.ui.screens.inverter

import com.impuls.solar_invertor_kmp.data.remote.dto.InverterDashboardDto
import com.impuls.solar_invertor_kmp.domain.utils.formatDateTimeToHhMmDdMmYyyy

data class KeyValueMetric(
    val label: String,
    val value: String
)

data class DashboardSectionData(
    val title: String,
    val metrics: List<KeyValueMetric>
)

fun buildDashboardSections(
    dto: InverterDashboardDto?,
    inverterId: String,
    electricityGenTitle: String,
    basicInfoTitle: String,
    versionInfoTitle: String,
    stateTitle: String,
    gridTitle: String,
    consumptionTitle: String,
    batteryTitle: String,
    generatorTitle: String,
    temperatureTitle: String,
    upsTitle: String
): List<DashboardSectionData> {
    val list = mutableListOf<DashboardSectionData>()

    val basic = dto?.basicInfo
    val version = dto?.versionInfo
    val state = dto?.state
    val grid = dto?.gridStatus
    val consumption = dto?.consumptionStatus
    val battery = dto?.batteryStatus
    val generator = dto?.generator
    val temperature = dto?.temperatureStatus
    val ups = dto?.upsLoad

    val snValue = basic?.serialNumber ?: inverterId.ifEmpty { "—" }

    // 0. Electricity Generation
    list.add(
        DashboardSectionData(
            title = electricityGenTitle,
            metrics = emptyList()
        )
    )

    // 1. Basic Information
    list.add(
        DashboardSectionData(
            title = basicInfoTitle,
            metrics = listOf(
                KeyValueMetric("SN:", snValue),
                KeyValueMetric("Тип инвертора:", basic?.inverterType ?: "—"),
                KeyValueMetric("Общие настройки:", basic?.generalSettings ?: "—"),
                KeyValueMetric("Тип напряжения АКБ:", basic?.batteryVoltageType ?: "—"),
                KeyValueMetric("IMEI:", basic?.imei ?: "—"),
                KeyValueMetric("Номинальная мощность:", "${basic?.ratedPowerKw ?: "—"} кВт"),
                KeyValueMetric("Системное время:", formatDateTimeToHhMmDdMmYyyy(basic?.systemTime))
            )
        )
    )

    // 2. Version Information
    list.add(
        DashboardSectionData(
            title = versionInfoTitle,
            metrics = listOf(
                KeyValueMetric("Версия протокола:", version?.protocolVersion ?: "—"),
                KeyValueMetric("Версия DSP:", version?.dspVersion ?: "—"),
                KeyValueMetric("Версия материнской платы:", version?.mainBoardVersion ?: "—"),
                KeyValueMetric("Версия HMI:", version?.hmiVersion ?: "—"),
                KeyValueMetric("Версия литиевой АКБ:", version?.lithiumBatteryVersion ?: "—")
            )
        )
    )

    // 3. State
    if (state != null) {
        list.add(
            DashboardSectionData(
                title = stateTitle,
                metrics = listOf(
                    KeyValueMetric("Код статуса:", "${state.inverterStatusCode ?: "—"}"),
                    KeyValueMetric("Текст статуса:", state.inverterStatusText ?: "—"),
                    KeyValueMetric("Реле сети замкнуто:", if (state.gridRelayClosed == true) "Да" else "Нет"),
                    KeyValueMetric("Статус реле сети:", state.gridRelayStatusText ?: "—")
                )
            )
        )
    }

    // 4. Grid Status
    list.add(
        DashboardSectionData(
            title = gridTitle,
            metrics = listOf(
                KeyValueMetric("Статус сети:", grid?.gridStatusText ?: "—"),
                KeyValueMetric("Тип сети:", grid?.gridType ?: "—"),
                KeyValueMetric("Напряжение сети L1:", "${grid?.gridVoltageL1 ?: "—"} В"),
                KeyValueMetric("Ток сети:", "${grid?.gridCurrentA ?: "—"} А"),
                KeyValueMetric("Частота сети:", "${grid?.gridFrequencyHz ?: "—"} Гц"),
                KeyValueMetric("Общая мощность сети:", "${grid?.totalGridPowerWatts?.toInt() ?: "—"} Вт"),
                KeyValueMetric("Мощность внешнего CT:", "${grid?.externalCtPowerWatts?.toInt() ?: "—"} Вт"),
                KeyValueMetric("Внутренняя мощность:", "${grid?.internalPowerWatts?.toInt() ?: "—"} Вт"),
                KeyValueMetric("Дневная закупка энергии:", "${grid?.dailyEnergyPurchasedKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Суммарная закупка энергии:", "${grid?.cumulativeEnergyPurchasedKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Дневная отдача в сеть:", "${grid?.dailyGridFeedInKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Суммарная отдача в сеть:", "${grid?.cumulativeGridFeedInKwh ?: "—"} кВт·ч")
            )
        )
    )

    // 5. Consumption Status
    list.add(
        DashboardSectionData(
            title = consumptionTitle,
            metrics = listOf(
                KeyValueMetric("Напряжение нагрузки L1:", "${consumption?.loadVoltageL1 ?: "—"} В"),
                KeyValueMetric("Общая мощность потребления:", "${consumption?.totalConsumptionPowerWatts?.toInt() ?: "—"} Вт"),
                KeyValueMetric("Дневное потребление:", "${consumption?.dailyConsumptionKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Суммарное потребление:", "${consumption?.cumulativeConsumptionKwh ?: "—"} кВт·ч")
            )
        )
    )

    // 6. Battery Status
    list.add(
        DashboardSectionData(
            title = batteryTitle,
            metrics = listOf(
                KeyValueMetric("Статус АКБ:", battery?.batteryStatusText ?: "—"),
                KeyValueMetric("Тип АКБ:", battery?.batteryType ?: "—"),
                KeyValueMetric("Режим АКБ:", battery?.batteryMode ?: "—"),
                KeyValueMetric("Напряжение АКБ:", "${battery?.batteryVoltage ?: "—"} В"),
                KeyValueMetric("Ток АКБ:", "${battery?.batteryCurrent ?: "—"} А"),
                KeyValueMetric("Мощность АКБ:", "${battery?.batteryPowerWatts?.toInt() ?: "—"} Вт"),
                KeyValueMetric("Заряд (SoC):", "${battery?.batterySocPercent?.toInt() ?: "—"} %"),
                KeyValueMetric("Номинальная емкость:", "${battery?.batteryRatedCapacityAh?.toInt() ?: "—"} А·ч"),
                KeyValueMetric("Дневная энергия заряда:", "${battery?.dailyChargingEnergyKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Общая энергия заряда:", "${battery?.totalChargingEnergyKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Дневная энергия разряда:", "${battery?.dailyDischargingEnergyKwh ?: "—"} кВт·ч"),
                KeyValueMetric("Общая энергия разряда:", "${battery?.totalDischargingEnergyKwh ?: "—"} кВт·ч")
            )
        )
    )

    // 7. Generator
    if (generator != null) {
        list.add(
            DashboardSectionData(
                title = generatorTitle,
                metrics = listOf(
                    KeyValueMetric("Реле включено:", if (generator.relayOn == true) "Вкл" else "Выкл"),
                    KeyValueMetric("Дневное время работы:", "${generator.dailyRunTimeHours ?: "—"} ч"),
                    KeyValueMetric("Напряжение:", "${generator.voltageV ?: "—"} В"),
                    KeyValueMetric("Частота:", "${generator.frequencyHz ?: "—"} Гц"),
                    KeyValueMetric("Мощность:", "${generator.powerWatts?.toInt() ?: "—"} Вт"),
                    KeyValueMetric("Дневная выработка:", "${generator.dailyProductionKwh ?: "—"} кВт·ч"),
                    KeyValueMetric("Общая выработка:", "${generator.totalProductionKwh ?: "—"} кВт·ч")
                )
            )
        )
    }

    // 8. Temperature
    list.add(
        DashboardSectionData(
            title = temperatureTitle,
            metrics = listOf(
                KeyValueMetric("Температура АКБ:", "${temperature?.batteryTemperatureC ?: "—"} °C"),
                KeyValueMetric("Температура DC:", "${temperature?.dcTemperatureC ?: "—"} °C"),
                KeyValueMetric("Температура AC:", "${temperature?.acTemperatureC ?: "—"} °C")
            )
        )
    )

    // 9. UPS Load
    list.add(
        DashboardSectionData(
            title = upsTitle,
            metrics = listOf(
                KeyValueMetric("Мощность нагрузки ИБП:", "${ups?.upsLoadPowerWatts?.toInt() ?: "—"} Вт")
            )
        )
    )

    return list
}
