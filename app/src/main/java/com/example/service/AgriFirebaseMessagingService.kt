package com.example.service

import android.content.Context
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log

/**
 * Service to receive Firebase Cloud Messaging (FCM) real-time push payloads
 * for location-based extreme weather warnings (e.g. Heavy Rain, Heat Waves).
 */
class AgriFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("AgriFCMService", "From: ${message.from}")

        // Check if message contains a data payload.
        if (message.data.isNotEmpty()) {
            onMessageReceived(
                context = this,
                data = message.data,
                notificationTitle = message.notification?.title,
                notificationBody = message.notification?.body
            )
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("AgriFCMService", "Refreshed token: $token")
    }

    companion object {
        fun onMessageReceived(
            context: Context,
            data: Map<String, String>,
            notificationTitle: String? = null,
            notificationBody: String? = null
        ) {
            val location = data["location"] ?: "Your Area"
            val title = notificationTitle ?: data["title"] ?: "Extreme Weather Alert"
            val body = notificationBody ?: data["body"] ?: "Heavy rainfall or extreme temperature event detected."
            val eventType = data["event_type"] ?: "HEAVY_RAIN"

            Log.d("AgriFCMService", "FCM Push received for location $location: $title - $body")

            ExtremeWeatherNotificationManager.dispatchWeatherPushNotification(
                context = context,
                title = title,
                message = body,
                location = location,
                eventType = eventType
            )
        }
    }
}
