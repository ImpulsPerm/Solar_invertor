package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserEditRequest(
    val username: String? = null,
    val email: String? = null,
    val password: String? = null,
    @SerialName("is_disabled") val isDisabled: Boolean? = null,
    val role: String? = null,
)
