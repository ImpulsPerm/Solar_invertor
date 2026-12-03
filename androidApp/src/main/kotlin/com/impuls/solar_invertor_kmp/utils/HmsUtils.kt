package com.impuls.solar_invertor_kmp.utils

import android.content.Context
import android.util.Log
import com.huawei.agconnect.AGConnectInstance
import com.huawei.agconnect.AGConnectOptionsBuilder
import com.huawei.hms.aaid.HmsInstanceId
import com.huawei.hms.api.ConnectionResult
import com.huawei.hms.api.HuaweiApiAvailability
import com.impuls.solar_invertor_kmp.data.remote.dto.FcmTokenRegisterRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.PushProvider
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

fun saveAndProcessHmsToken(token: String) {
    if (token.isBlank()) return
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val tokenRepository: TokenRepository = getKoin().get()
            tokenRepository.saveFcmPushToken(token)

            if (tokenRepository.getCurrentTokenPair() != null) {
                sendHmsTokenToBackend(token)
            }
        } catch (e: Exception) {
            Log.e("HMS CHECK1111", "Error saving/processing HMS token", e)
        }
    }
}

fun sendHmsTokenToBackend(token: String) {
    if (token.isBlank()) return
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val fcmRepository: FcmRepository = getKoin().get()
            val deviceInfoProvider: DeviceInfoProvider = getKoin().get()

            val request = FcmTokenRegisterRequest(
                token = token,
                provider = PushProvider.HMS,
                platform = deviceInfoProvider.platform,
                deviceId = deviceInfoProvider.deviceId,
                appVersion = deviceInfoProvider.appVersion,
                locale = deviceInfoProvider.locale
            )

            when (val result = fcmRepository.registerFcmToken(request)) {
                is Result.Success -> Log.d("HMS CHECK1111", "Successfully registered HMS token on backend")
                is Result.Error -> Log.e("HMS CHECK1111", "Failed to register HMS token on backend: ${result.error}")
            }
        } catch (e: Exception) {
            Log.e("HMS CHECK1111", "Error sending HMS token to backend", e)
        }
    }
}

fun isHmsAvailable(context: Context): Boolean {
    return try {
        val resultCode = HuaweiApiAvailability.getInstance().isHuaweiMobileServicesAvailable(context)
        resultCode == ConnectionResult.SUCCESS
    } catch (e: Exception) {
        false
    }
}

fun initHmsPush(context: Context) {
    if (!isHmsAvailable(context)) {
        Log.d("HMS CHECK1111", "HMS Core is not available on this device. Skipping HMS Push init.")
        return
    }

    CoroutineScope(Dispatchers.IO).launch {
        try {
            try {
                val inputStream = context.assets.open("agconnect-services.json")
                val builder = AGConnectOptionsBuilder()
                builder.inputStream = inputStream
                AGConnectInstance.initialize(context, builder)
                Log.d("HMS CHECK1111", "AGConnectInstance initialized successfully from assets")
            } catch (e: Throwable) {
                Log.w("HMS CHECK1111", "AGConnect init note: ${e.message}")
            }

            val appId = "119553667"
            Log.d("HMS CHECK1111", "Requesting HMS token for appId: $appId...")

            var token = try {
                HmsInstanceId.getInstance(context).getToken(appId, "HCM")
            } catch (e: Throwable) {
                Log.w("HMS CHECK1111", "getToken with 'HCM' thrown exception: ${e.message}")
                ""
            }

            if (token.isNullOrBlank()) {
                token = try {
                    HmsInstanceId.getInstance(context).getToken(appId, null)
                } catch (e: Throwable) {
                    Log.w("HMS CHECK1111", "getToken with null scope thrown exception: ${e.message}")
                    ""
                }
            }

            if (token.isNullOrBlank()) {
                token = try {
                    HmsInstanceId.getInstance(context).getToken(null, null)
                } catch (e: Throwable) {
                    ""
                }
            }

            Log.d("HMS CHECK1111", "HMS Token final result received: '$token'")

            if (!token.isNullOrBlank()) {
                saveAndProcessHmsToken(token)
            } else {
                Log.w("HMS CHECK1111", "HMS Token returned empty! Check if SHA-256 for current build keystore (debug or release) is added in AppGallery Connect for appId 119553667.")
            }
        } catch (e: Throwable) {
            Log.e("HMS CHECK1111", "Fetching HMS token failed: ${e.message}", e)
        }
    }
}
