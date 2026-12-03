package com.impuls.solar_invertor_kmp.data.remote

expect fun getPlatformBaseUrl(): String

object ApiConstants {
    val BASE_URL: String
        get() = getPlatformBaseUrl()
}
