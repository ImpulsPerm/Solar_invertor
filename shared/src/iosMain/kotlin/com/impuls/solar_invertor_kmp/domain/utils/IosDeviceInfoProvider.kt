package com.impuls.solar_invertor_kmp.domain.utils

import com.impuls.solar_invertor_kmp.data.remote.dto.DevicePlatform
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.UIKit.UIDevice

class IosDeviceInfoProvider : DeviceInfoProvider {
    override val deviceId: String
        get() = UIDevice.currentDevice.identifierForVendor?.UUIDString ?: "ios_unknown_device"

    override val appVersion: String
        get() = (NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String) ?: "1.010"

    override val locale: String
        get() = NSLocale.currentLocale.languageCode ?: "en"

    override val platform: DevicePlatform
        get() = DevicePlatform.IOS
}
