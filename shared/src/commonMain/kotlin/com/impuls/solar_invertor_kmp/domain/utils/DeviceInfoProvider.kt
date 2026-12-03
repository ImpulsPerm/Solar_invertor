package com.impuls.solar_invertor_kmp.domain.utils

import com.impuls.solar_invertor_kmp.data.remote.dto.DevicePlatform

interface DeviceInfoProvider {
    val deviceId: String
    val appVersion: String
    val locale: String
    val platform: DevicePlatform
}
