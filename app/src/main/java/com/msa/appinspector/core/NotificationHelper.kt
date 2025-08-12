package com.msa.appinspector.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.msa.appinspector.MainActivity
import com.msa.appinspector.R

/**
 * کمک‌کننده برای مدیریت نوتیفیکیشن‌ها
 *
 * این کلاس روش‌هایی برای ایجاد و نمایش نوتیفیکیشن‌ها فراهم می‌کند.
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val NOTIFICATION_ID_LOG_SERVICE = 1
        const val NOTIFICATION_ID_LOG_ALERT = 2
    }

    private val notificationManager = NotificationManagerCompat.from(context)

    /**
     * ایجاد کانال‌های نوتیفیکیشن
     */
    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // کانال برای سرویس لاگینگ
            val logServiceChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_LOG_SERVICE,
                context.getString(R.string.log_service_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.log_service_channel_desc)
            }

            // کانال برای هشدارهای لاگ
            val logAlertChannel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_LOG_ALERTS,
                context.getString(R.string.log_alerts_channel),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.log_alerts_channel_desc)
            }

            // ایجاد کانال‌ها
            notificationManager.createNotificationChannel(logServiceChannel)
            notificationManager.createNotificationChannel(logAlertChannel)
        }
    }

    /**
     * نمایش نوتیفیکیشن برای سرویس لاگینگ
     */
    fun showLogServiceNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_LOG_SERVICE)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle(context.getString(R.string.log_service_running))
            .setContentText(context.getString(R.string.log_service_notification))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_LOG_SERVICE, notification)
    }

    /**
     * پنهان کردن نوتیفیکیشن سرویس لاگینگ
     */
    fun hideLogServiceNotification() {
        notificationManager.cancel(NOTIFICATION_ID_LOG_SERVICE)
    }

    /**
     * نمایش نوتیفیکیشن هشدار لاگ
     */
    fun showLogAlertNotification(logMessage: String, packageName: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("selected_package", packageName)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_LOG_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.log_alert))
            .setContentText(logMessage)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_LOG_ALERT, notification)
    }

    /**
     * بررسی می‌کند که آیا نوتیفیکیشن‌ها فعال هستند یا خیر
     */
    fun areNotificationsEnabled(): Boolean {
        return notificationManager.areNotificationsEnabled()
    }

    /**
     * بررسی می‌کند که آیا کانال نوتیفیکیشن خاصی فعال است یا خیر
     */
    fun isNotificationChannelEnabled(channelId: String): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(channelId)
            channel?.importance != NotificationManager.IMPORTANCE_NONE
        } else {
            areNotificationsEnabled()
        }
    }
}