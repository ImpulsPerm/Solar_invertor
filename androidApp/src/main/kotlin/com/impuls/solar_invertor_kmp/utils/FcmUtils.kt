package com.impuls.solar_invertor_kmp.utils

import android.content.Context
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.messaging.FirebaseMessaging
import com.impuls.solar_invertor_kmp.data.remote.dto.FcmTokenRegisterRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.determinePushProvider
import com.impuls.solar_invertor_kmp.domain.repository.FcmRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.utils.DeviceInfoProvider
import com.impuls.solar_invertor_kmp.domain.utils.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

fun isGmsAvailable(context: Context): Boolean {
    return try {
        val resultCode = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        Log.d("HMS CHECK1111", "Google Play Services resultCode: $resultCode")
        resultCode == ConnectionResult.SUCCESS
    } catch (e: Throwable) {
        Log.d("HMS CHECK1111", "isGooglePlayServicesAvailable exception: ${e.message}")
        false
    }
}

fun initPushServices(context: Context) {
    if (isGmsAvailable(context)) {
        Log.d("HMS CHECK1111", "Device has Google Play Services (GMS). Initializing FCM Push.")
        initFcmPush(context)
    } else if (isHmsAvailable(context)) {
        Log.d("HMS CHECK1111", "Device does not have GMS, but HMS Core is available. Initializing HMS Push.")
        initHmsPush(context)
    } else {
        Log.w("HMS CHECK1111", "Neither GMS nor HMS Core is available on this device. Skipping Push init.")
    }
}

fun initFcmPush(context: Context) {
    try {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("HMS CHECK1111", "Fetching FCM token failed", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d("HMS CHECK1111", "FCM Token: $token")
            saveAndProcessFcmToken(token)
        }
    } catch (e: Throwable) {
        Log.e("HMS CHECK1111", "Error initializing FCM Push: ${e.message}", e)
    }
}

fun saveAndProcessFcmToken(token: String) {
    if (token.isBlank()) return
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val tokenRepository: TokenRepository = getKoin().get()
            tokenRepository.saveFcmPushToken(token)

            if (tokenRepository.getCurrentTokenPair() != null) {
                sendFcmTokenToBackend(token)
            }
        } catch (e: Throwable) {
            Log.e("HMS CHECK1111", "Error saving/processing FCM token", e)
        }
    }
}

fun sendFcmTokenToBackend(token: String) {
    if (token.isBlank()) return
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val fcmRepository: FcmRepository = getKoin().get()
            val deviceInfoProvider: DeviceInfoProvider = getKoin().get()

            val provider = determinePushProvider(token, deviceInfoProvider.platform)

            val request = FcmTokenRegisterRequest(
                token = token,
                provider = provider,
                platform = deviceInfoProvider.platform,
                deviceId = deviceInfoProvider.deviceId,
                appVersion = deviceInfoProvider.appVersion,
                locale = deviceInfoProvider.locale
            )

            when (val result = fcmRepository.registerFcmToken(request)) {
                is Result.Success -> Log.d("HMS CHECK1111", "Successfully registered $provider token on backend")
                is Result.Error -> Log.e("HMS CHECK1111", "Failed to register $provider token on backend: ${result.error}")
            }
        } catch (e: Throwable) {
            Log.e("HMS CHECK1111", "Error sending token to backend", e)
        }
    }
}
