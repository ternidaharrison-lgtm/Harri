package com.aquasmart.iot.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aquasmart.iot.R
import com.aquasmart.iot.ui.dashboard.DashboardActivity

object NotificationHelper {
    const val CHANNEL_ID_TEMPERATURE = "temperature_alerts"
    const val CHANNEL_ID_DEVICE = "device_status"
    const val NOTIFICATION_ID_TEMP = 1001
    const val NOTIFICATION_ID_DEVICE = 1002

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val tempChannel = NotificationChannel(
                CHANNEL_ID_TEMPERATURE,
                "Temperature Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for abnormal water temperature"
                enableVibration(true)
            }

            val deviceChannel = NotificationChannel(
                CHANNEL_ID_DEVICE,
                "Device Status",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "ESP32 device connection status updates"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(tempChannel)
            manager.createNotificationChannel(deviceChannel)
        }
    }

    fun showTemperatureAlert(context: Context, title: String, message: String) {
        val intent = Intent(context, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_TEMPERATURE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TEMP, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun showDeviceStatusNotification(context: Context, deviceName: String, isOnline: Boolean) {
        val status = if (isOnline) "Online" else "Offline"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_DEVICE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Device Status Update")
            .setContentText("$deviceName is now $status")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DEVICE, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }
}
