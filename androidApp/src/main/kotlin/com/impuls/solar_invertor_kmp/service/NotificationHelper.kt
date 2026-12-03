package com.impuls.solar_invertor_kmp.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.impuls.solar_invertor_kmp.MainActivity
import com.impuls.solar_invertor_kmp.R
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationEvent
import com.impuls.solar_invertor_kmp.domain.notification.PushNotificationManager
import org.koin.mp.KoinPlatform.getKoin

object NotificationHelper {

    const val CHANNEL_ID = "solar_alerts"

    fun handleIncomingPush(
        context: Context,
        title: String,
        body: String,
        data: Map<String, String>,
        tag: String
    ) {
        createNotificationChannel(context)

        try {
            val pushNotificationManager: PushNotificationManager = getKoin().get()
            pushNotificationManager.postNotification(
                PushNotificationEvent(
                    title = title,
                    body = body,
                    type = data["type"] ?: "",
                    inverterId = data["inverterId"]
                )
            )
        } catch (e: Exception) {
            Log.e(tag, "Error posting push to PushNotificationManager", e)
        }

        showNotification(context, title, body, data)
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        data: Map<String, String>
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        val requestCode = System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(requestCode, notificationBuilder.build())
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Solar Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления об авариях и статусе инвертора"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
