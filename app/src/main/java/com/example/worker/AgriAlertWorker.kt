package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.AgriDatabase
import com.example.data.local.HyperlocalAlert
import java.util.UUID

class AgriAlertWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("AgriAlertWorker", "Agri background alert check started...")
        val db = AgriDatabase.getDatabase(applicationContext)
        val alertDao = db.hyperlocalAlertDao()
        val priceDao = db.mandiPriceDao()

        // 1. Choose a high quality realistic agricultural alert
        val alerts = listOf(
            Triple(
                "Price Spike Alert",
                "basmati_gondal",
                "Basmati Rice surged by ₹320/Quintal in Gondal APMC due to increased export demand! Current price: ₹4,850."
            ),
            Triple(
                "Weather Hazard",
                "weather_rain",
                "Alert for Rajasthan & Punjab: Heavy unseasonal rainfall and hailstorms expected in the next 24 hours. Cover harvested Wheat and protect Mustard pods."
            ),
            Triple(
                "Disease Outbreak",
                "disease_tomato",
                "Tomato Late Blight reported in surrounding villages near Kolar Mandi. Check your crops immediately and spray Copper Oxychloride if spots appear."
            ),
            Triple(
                "Price Drop Alert",
                "agra_potato",
                "Agra Mandi is witnessing heavy potato arrivals from cold storages. Prices down by ₹80/Quintal. Expert suggestion: Sell Now to avoid decay."
            ),
            Triple(
                "Mandi News",
                "mandi_nashik",
                "Nashik Onion market prices stabilizing. Quality sorting can fetch up to ₹3,200/Quintal today."
            )
        )

        // Select a random alert
        val selected = alerts.random()
        val category = selected.first
        val message = selected.third

        val alertEntity = HyperlocalAlert(
            title = category,
            message = message,
            category = category,
            isRead = false,
            timestamp = System.currentTimeMillis()
        )

        try {
            // Save to database
            alertDao.insertAlert(alertEntity)

            // Trigger local system notification ("Push Alert")
            showNotification(category, message)

            // Simulate updating mandi prices with some variation
            simulatePriceChangeFromWorker(priceDao)

            Log.d("AgriAlertWorker", "Agri background alert fired successfully!")
            return Result.success()
        } catch (e: Exception) {
            Log.e("AgriAlertWorker", "Error in AgriAlertWorker", e)
            return Result.retry()
        }
    }

    private suspend fun simulatePriceChangeFromWorker(priceDao: com.example.data.local.MandiPriceDao) {
        try {
            val currentList = listOfNotNull(
                priceDao.getMandiPriceById("nashik_onion"),
                priceDao.getMandiPriceById("agra_potato"),
                priceDao.getMandiPriceById("kolar_tomato"),
                priceDao.getMandiPriceById("khanna_wheat"),
                priceDao.getMandiPriceById("gondal_cotton")
            )
            if (currentList.isNotEmpty()) {
                val updated = currentList.map { item ->
                    val pct = (-15..25).random() / 1000.0
                    val delta = (item.currentPrice * pct).toInt().toDouble()
                    val newPrice = item.currentPrice + delta
                    val newHistory = item.priceHistoryCsv.split(",").toMutableList().apply {
                        removeAt(0)
                        add(newPrice.toInt().toString())
                    }.joinToString(",")

                    item.copy(
                        currentPrice = newPrice,
                        priceChange = delta,
                        lastUpdated = System.currentTimeMillis(),
                        priceHistoryCsv = newHistory,
                        aiSuggestion = if (delta > 40) "Wait" else if (delta < -20) "Sell Now" else "Monitor"
                    )
                }
                priceDao.insertMandiPrices(updated)
            }
        } catch (e: Exception) {
            Log.e("AgriAlertWorker", "Failed to update prices inside worker", e)
        }
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "agri_alerts_channel"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Hyperlocal Agri Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Critical Mandi Price updates, weather warnings, and local disease alerts for farmers"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat) // Standard built-in android notification icon for robust fallback
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(UUID.randomUUID().hashCode(), builder.build())
    }
}
