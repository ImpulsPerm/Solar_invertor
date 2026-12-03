package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
enum class PushProvider {
    FCM,
    HMS,
    APNS,
    WEBPUSH
}

fun determinePushProvider(token: String?, platform: DevicePlatform? = null): PushProvider {
    if (token.isNullOrBlank()) return PushProvider.FCM

    val trimmed = token.trim()
    if (trimmed.endsWith("RU01", ignoreCase = true) ||
        trimmed.endsWith("CN01", ignoreCase = true) ||
        trimmed.endsWith("DE01", ignoreCase = true) ||
        trimmed.endsWith("SG01", ignoreCase = true) ||
        trimmed.endsWith("LA01", ignoreCase = true) ||
        trimmed.endsWith("AF01", ignoreCase = true) ||
        trimmed.startsWith("086") ||
        (trimmed.length > 80 && trimmed.contains("000000"))
    ) {
        return PushProvider.HMS
    }

    if (platform == DevicePlatform.HUAWEI) {
        return PushProvider.HMS
    }

    return PushProvider.FCM
}
