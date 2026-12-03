package com.impuls.solar_invertor_kmp.domain.notification

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.time.Clock

enum class NotificationLevel {
    CRITICAL,
    WARNING,
    INFO
}

data class PushNotificationEvent(
    val title: String,
    val body: String,
    val type: String = "",
    val inverterId: String? = null,
    val timestamp: Long = Clock.System.now().toEpochMilliseconds(),
) {
    val level: NotificationLevel
        get() = when (type.uppercase()) {
            "FAULT", "CRITICAL", "BATTERY_CRITICAL", "TEMP_CRITICAL" -> NotificationLevel.CRITICAL
            "WARNING", "BATTERY_LOW", "TEMP_WARN", "OFFLINE" -> NotificationLevel.WARNING
            else -> NotificationLevel.INFO
        }
}

class PushNotificationManager {
    private val _notifications = MutableSharedFlow<PushNotificationEvent>(extraBufferCapacity = 10)
    val notifications: SharedFlow<PushNotificationEvent> = _notifications.asSharedFlow()

    fun postNotification(event: PushNotificationEvent) {
        _notifications.tryEmit(event)
    }
}
