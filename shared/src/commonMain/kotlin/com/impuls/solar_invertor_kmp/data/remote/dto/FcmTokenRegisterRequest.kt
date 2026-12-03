package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FcmTokenRegisterRequest(
    @SerialName("token") val token: String,
    @SerialName("provider") val provider: PushProvider = PushProvider.FCM,
    @SerialName("platform") val platform: DevicePlatform = DevicePlatform.ANDROID,
    @SerialName("deviceId") val deviceId: String,
    @SerialName("appVersion") val appVersion: String,
    @SerialName("locale") val locale: String,
)
