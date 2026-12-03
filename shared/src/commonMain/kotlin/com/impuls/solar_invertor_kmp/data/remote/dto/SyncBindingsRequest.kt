package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncBindingsRequest(
    val bindings: List<BindingRequest>,
)

@Serializable
data class BindingRequest(
    @SerialName("meteoDeviceId")
    val meteoDeviceId: Long,
    @SerialName("paramId")
    val paramId: Long,
)
