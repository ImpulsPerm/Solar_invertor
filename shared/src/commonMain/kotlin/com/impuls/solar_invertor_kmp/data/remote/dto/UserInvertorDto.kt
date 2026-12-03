package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserInvertorDto(
    val id: Long? = null,
    @SerialName("user_id")
    val userId: String,
    @SerialName("invertor_id")
    val invertorId: String,
)
