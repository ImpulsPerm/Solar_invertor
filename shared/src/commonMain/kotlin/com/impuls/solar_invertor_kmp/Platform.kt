package com.impuls.solar_invertor_kmp

interface Platform {
    val name: String
    val isHuaweiDevice: Boolean get() = false
}

expect fun getPlatform(): Platform
