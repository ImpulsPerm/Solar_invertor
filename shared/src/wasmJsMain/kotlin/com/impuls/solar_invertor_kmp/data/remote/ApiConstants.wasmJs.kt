package com.impuls.solar_invertor_kmp.data.remote

import web.window.window

actual fun getPlatformBaseUrl(): String {
    val hostname = try {
        val host = window.location.hostname
        if (host.isNotBlank() && host != "localhost" && host != "127.0.0.1") {
            host
        } else {
            "77.236.64.205"
        }
    } catch (_: Exception) {
        "77.236.64.205"
    }
    return "http://$hostname:10001/api"
}
