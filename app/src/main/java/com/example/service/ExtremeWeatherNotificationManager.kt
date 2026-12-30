package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.local.AgriDatabase
import com.example.data.local.HyperlocalAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

object ExtremeWeatherNotificationManager {

    const val CHANNEL_ID = "extreme_weather_push_alerts"
    const val CHANNEL_NAME = "Extreme Weather Real-time Alerts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = notificationManager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Urgent Push Notifications for Heavy Rain, Heat Waves, Hailstorms and Frost warnings based on farmer location"
                    enableLights(true)
                    lightColor = Color.RED
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 400, 200, 400)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }
    }

    fun dispatchWeatherPushNotification(
        context: Context,
        title: String,
        message: String,
        location: String,
        eventType: String = "HEAVY_RAIN"
    ) {
        dispatchSystemPushNotification(
            context = context,
            title = "⚠️ $title",
            message = "[$location] $message",
            category = "Weather Push Alert"
        )
    }

    fun dispatchSystemPushNotification(
        context: Context,
        title: String,
        message: String,
        category: String = "General Alert"
    ) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = UUID.randomUUID().hashCode()

        try {
            notificationManager.notify(notificationId, builder.build())
            Log.d("ExtremeWeatherPush", "Push notification dispatched successfully: $title")
        } catch (e: Exception) {
            Log.e("ExtremeWeatherPush", "Error posting notification: ${e.message}", e)
        }

        // Save to local database so farmer sees it in App Alerts list
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AgriDatabase.getDatabase(context.applicationContext)
                val alert = HyperlocalAlert(
                    title = title,
                    message = message,
                    category = category,
                    isRead = false,
                    timestamp = System.currentTimeMillis()
                )
                db.hyperlocalAlertDao().insertAlert(alert)
            } catch (e: Exception) {
                Log.e("ExtremeWeatherPush", "Error saving alert to DB: ${e.message}")
            }
        }
    }
}
