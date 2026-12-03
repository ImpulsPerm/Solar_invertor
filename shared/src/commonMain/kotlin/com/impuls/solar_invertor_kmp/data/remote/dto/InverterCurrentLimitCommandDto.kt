package com.impuls.solar_invertor_kmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class InverterCurrentLimitCommandDto(
    val amperes: Int,
)
