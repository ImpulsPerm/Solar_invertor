package com.impuls.solar_invertor_kmp.service

import android.util.Log
import com.huawei.hms.push.HmsMessageService
import com.huawei.hms.push.RemoteMessage
import com.impuls.solar_invertor_kmp.utils.saveAndProcessHmsToken

class MyHmsMessagingService : HmsMessageService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage?) {
        super.onMessageReceived(remoteMessage)
        if (remoteMessage == null) return

        val title = remoteMessage.notification?.title
            ?: remoteMessage.dataOfMap["title"]
            ?: "Solar Invertor"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.dataOfMap["body"]
            ?: "Новое событие"

        NotificationHelper.handleIncomingPush(
            context = this,
            title = title,
            body = body,
            data = remoteMessage.dataOfMap ?: emptyMap(),
            tag = "HMS CHECK"
        )
    }

    override fun onNewToken(token: String?) {
        super.onNewToken(token)
        Log.d("HMS CHECK", "onNewToken callback from HMS Core: '$token'")
        if (!token.isNullOrBlank()) {
            saveAndProcessHmsToken(token)
        }
    }
}
