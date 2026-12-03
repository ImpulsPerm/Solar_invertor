package com.impuls.solar_invertor_kmp.domain.utils

import com.impuls.solar_invertor_kmp.data.remote.dto.DevicePlatform

class WebDeviceInfoProvider : DeviceInfoProvider {
    override val deviceId: String = "web_device"
    override val appVersion: String = "1.001"
    override val locale: String = "ru"
    override val platform: DevicePlatform = DevicePlatform.WEB
}
