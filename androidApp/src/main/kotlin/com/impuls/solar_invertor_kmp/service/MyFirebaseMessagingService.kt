package com.impuls.solar_invertor_kmp.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.impuls.solar_invertor_kmp.utils.saveAndProcessFcmToken

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Solar Invertor"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Новое событие"

        NotificationHelper.handleIncomingPush(
            context = this,
            title = title,
            body = body,
            data = remoteMessage.data,
            tag = "FCM CHECK"
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM CHECK", "New FCM token generated: $token")
        saveAndProcessFcmToken(token)
    }
}
