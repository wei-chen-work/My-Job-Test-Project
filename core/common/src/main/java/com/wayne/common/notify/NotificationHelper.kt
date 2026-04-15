package com.wayne.common.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** 系統通知 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // Location Service 通知
        private const val LOCATION_CHANNEL_ID = "location_channel"
        private const val LOCATION_CHANNEL_NAME = "定位服務"
        private const val LOCATION_NOTIFICATION_ID = 1

        // FCM 通知
        private const val FCM_CHANNEL_ID = "fcm_channel"
        private const val FCM_CHANNEL_NAME = "推播訊息"
        private const val FCM_NOTIFICATION_ID = 2
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createNotificationChannel() {
        // 定位服務通知頻道
        val locationChannel = NotificationChannel(
            LOCATION_CHANNEL_ID,
            LOCATION_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableLights(false)
            enableVibration(false)
        }

        // FCM 推播通知頻道
        val fcmChannel = NotificationChannel(
            FCM_CHANNEL_ID,
            FCM_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableLights(true)
            enableVibration(true)
        }

        notificationManager.createNotificationChannel(locationChannel)
        notificationManager.createNotificationChannel(fcmChannel)
    }

    fun buildLocationNotification(
        contentText: String,
        @DrawableRes smallIcon: Int
    ): Notification {
        return NotificationCompat.Builder(context, LOCATION_CHANNEL_ID)
            .setContentTitle(LOCATION_CHANNEL_NAME)
            .setContentText(contentText)
            .setSmallIcon(smallIcon)
            .setOngoing(true)
            .build()
    }

    fun buildFcmNotification(
        title: String,
        body: String,
        @DrawableRes smallIcon: Int
    ): Notification {
        return NotificationCompat.Builder(context, FCM_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(smallIcon)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    fun updateLocationNotification(notification: Notification) {
        notificationManager.notify(LOCATION_NOTIFICATION_ID, notification)
    }

    fun showFcmNotification(notification: Notification) {
        notificationManager.notify(FCM_NOTIFICATION_ID, notification)
    }
}