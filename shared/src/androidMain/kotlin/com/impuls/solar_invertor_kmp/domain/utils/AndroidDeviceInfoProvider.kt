package com.impuls.solar_invertor_kmp.domain.utils

import android.content.Context
import android.provider.Settings
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.impuls.solar_invertor_kmp.data.remote.dto.DevicePlatform
import java.util.Locale

class AndroidDeviceInfoProvider(
    private val context: Context
) : DeviceInfoProvider {

    override val deviceId: String
        get() = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        } catch (e: Exception) {
            "unknown"
        }

    override val appVersion: String
        get() = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.001"
        } catch (e: Exception) {
            "1.001"
        }

    override val locale: String
        get() = try {
            Locale.getDefault().language.ifBlank { "ru" }
        } catch (e: Exception) {
            "ru"
        }

    override val platform: DevicePlatform
        get() {
            val isGmsAvailable = try {
                GoogleApiAvailability.getInstance()
                    .isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
            } catch (_: Throwable) {
                false
            }

            val manufacturer = android.os.Build.MANUFACTURER ?: ""
            val brand = android.os.Build.BRAND ?: ""
            val isHuaweiOrHonor = manufacturer.contains("huawei", ignoreCase = true) ||
                    brand.contains("huawei", ignoreCase = true) ||
                    brand.contains("honor", ignoreCase = true)

            return if (isHuaweiOrHonor && !isGmsAvailable) {
                DevicePlatform.HUAWEI
            } else {
                DevicePlatform.ANDROID
            }
        }
}
