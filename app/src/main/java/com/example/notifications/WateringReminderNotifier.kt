package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object WateringReminderNotifier {

    private const val CHANNEL_ID = "vriksha_watering_reminders"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Plant Watering & Rain Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily watering reminders and rain-skip weather alerts for your garden"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun sendSmartCareNotification(
        context: Context,
        cityName: String,
        isRaining: Boolean,
        indoorDueCount: Int,
        outdoorSkippedCount: Int,
        outdoorDueCount: Int
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        ensureChannel(context)

        val title: String
        val body: String
        if (isRaining) {
            title = "Rain in $cityName — Outdoor Watering Skipped"
            body = if (indoorDueCount > 0) {
                "Natural rain covers $outdoorSkippedCount outdoor plant(s). Only $indoorDueCount indoor plant(s) need watering today."
            } else {
                "Rain is nourishing your $outdoorSkippedCount outdoor plant(s) today — no manual watering needed!"
            }
        } else {
            val totalDue = indoorDueCount + outdoorDueCount
            title = "Vriksha Care Reminder ($cityName)"
            body = if (totalDue > 0) {
                "$totalDue plant(s) are ready for watering today. Check soil moisture before watering."
            } else {
                "All your plants are hydrated today! Tap to log growth or explore care tips."
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.vriksha_app_icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }
}
