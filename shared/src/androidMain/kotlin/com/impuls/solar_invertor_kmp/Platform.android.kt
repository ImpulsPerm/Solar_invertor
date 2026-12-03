package com.impuls.solar_invertor_kmp

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val isHuaweiDevice: Boolean
        get() {
            val m = Build.MANUFACTURER ?: ""
            val b = Build.BRAND ?: ""
            return m.contains("huawei", ignoreCase = true) ||
                    b.contains("huawei", ignoreCase = true) ||
                    b.contains("honor", ignoreCase = true)
        }
}

actual fun getPlatform(): Platform = AndroidPlatform()
