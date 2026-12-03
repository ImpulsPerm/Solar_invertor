package com.impuls.solar_invertor_kmp

import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationEvent
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

object IosPushNotificationBridge : KoinComponent {

    fun handleRemoteNotification(title: String, body: String, type: String = "", inverterId: String? = null) {
        try {
            val pushNotificationManager: PushNotificationManager = get()
            val event = PushNotificationEvent(
                title = title,
                body = body,
                type = type,
                inverterId = inverterId
            )
            pushNotificationManager.postNotification(event)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
