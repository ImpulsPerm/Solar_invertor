package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserCreateRequest(
    val username: String,
    val email: String,
    val password: String,
    @SerialName("is_disabled") val isDisabled: Boolean = false,
    val role: String = "USER",
)
