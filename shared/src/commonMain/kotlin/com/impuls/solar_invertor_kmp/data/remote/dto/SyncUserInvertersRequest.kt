package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncUserInvertersRequest(
    @SerialName("device_ids")
    val deviceIds: List<String>
)
