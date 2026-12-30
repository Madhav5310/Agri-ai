package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mandi_prices")
data class MandiPrice(
    @PrimaryKey val id: String, // e.g. "nashik_onion"
    val cropName: String,
    val mandiName: String,
    val state: String = "MP",
    val currentPrice: Double,
    val priceChange: Double,
    val trendDescription: String = "Upward trend",
    val aiSuggestion: String = "Hold", // "Wait", "Sell Now", "Monitor"
    val lastUpdated: Long = System.currentTimeMillis(),
    // Historical/Prediction price points (for graphing)
    val priceHistoryCsv: String = "4500,4600,4700,4850", // "2400,2450,2500,2600,2720,2840"
    val p1Day: Double = currentPrice,
    val p2Day: Double = currentPrice,
    val p3Day: Double = currentPrice,
    val p5Day: Double = currentPrice,
    val p7Day: Double = currentPrice
)

@Entity(tableName = "crop_disease_scans")
data class CropDiseaseScan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val botanicalName: String = "",
    val imageBase64: String?, // Store thumbnail Base64 directly in DB for instant offline-first rendering
    val diseaseName: String,
    val severity: String, // "Mild", "Moderate", "Severe", "Non-Plant"
    val healthScore: String = "85%",
    val hindiExplanation: String,
    val englishExplanation: String,
    val treatmentHindi: String,
    val treatmentEnglish: String,
    val scanDate: Long,
    val isSynced: Boolean = false,
    val isPlant: Boolean = true,
    val leafQualityDetails: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)

@Entity(tableName = "hyperlocal_alerts")
data class HyperlocalAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String, // "Price Alert", "Weather Hazard", "Disease Outbreak"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "pest_counts")
data class PestCount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pestType: String, // "Fall Army Worm" or "Yellow Stem Borer"
    val count: Int,
    val date: Long,
    val areaName: String,
    val notes: String,
    val isSynced: Boolean = false
)

@Entity(tableName = "pest_lures")
data class PestLure(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lureType: String, // e.g. "FAW Pheromone Lure", "YSB Pheromone Lure"
    val installationDate: Long,
    val status: String, // "Active", "Needs Replacement", "Replaced"
    val areaName: String,
    val notes: String,
    val isSynced: Boolean = false
)

@Entity(tableName = "agrochemical_treatments")
data class AgrochemicalTreatment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chemicalName: String,
    val targetPest: String,
    val dosage: String,
    val areaTreated: String,
    val dateApplied: Long,
    val notes: String,
    val isSynced: Boolean = false
)

@Entity(tableName = "soil_health_logs")
data class SoilHealthLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fieldName: String,
    val phValue: Double,
    val nitrogenKgHa: Double,
    val moisturePercent: Double,
    val organicCarbonPercent: Double = 0.5,
    val phCategory: String, // "Acidic", "Ideal", "Alkaline"
    val aiTipHindi: String,
    val aiTipEnglish: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "price_target_alerts")
data class PriceTargetAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val mandiName: String,
    val targetPrice: Double,
    val condition: String = "GREATER_THAN_EQUAL", // "GREATER_THAN_EQUAL" or "LESS_THAN_EQUAL"
    val isActive: Boolean = true,
    val isTriggered: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val lastTriggeredTimestamp: Long = 0L
)

@Entity(tableName = "agri_news_posts")
data class AgriNewsPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val authorName: String,
    val authorLocation: String,
    val category: String = "General News", // "General News", "Govt Scheme", "Crop Advice", "Mandi Update", "Community"
    val cropTag: String = "All Crops",
    val imageResName: String? = null,
    val imageBase64: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val commentsCount: Int = 0,
    val isSynced: Boolean = false
)

@Entity(tableName = "farmer_user_profiles")
data class FarmerUserProfile(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String = "",
    val state: String = "Madhya Pradesh",
    val district: String = "Indore",
    val villageTehsil: String = "",
    val primaryCrops: String = "Wheat, Soybean",
    val landSizeAcres: Double = 5.0,
    val registeredDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "farm_ledger_records")
data class FarmLedgerRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val season: String = "Rabi 2026", // "Rabi 2026", "Kharif 2026", "Zaid 2026"
    val entryType: String, // "EXPENSE" or "INCOME"
    val category: String, // "Seeds", "Fertilizer", "Pesticides/Spray", "Diesel/Tillage", "Labor", "Harvesting", "Irrigation", "Transport", "Mandi Crop Sale", "Other"
    val amount: Double,
    val quantity: String = "", // e.g. "2 Bags", "50 Quintal", "20 Litre"
    val ratePerUnit: Double = 0.0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "crop_diary_notes")
data class CropDiaryNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val cropName: String = "Wheat (गेहूं)",
    val fieldName: String = "Main Field (खेत 1)",
    val activityType: String = "General", // "Irrigation", "Fertilizer", "Pesticide Spray", "Sowing", "Harvest", "Observation"
    val timestamp: Long = System.currentTimeMillis(),
    val isImportant: Boolean = false,
    val imageBase64: String? = null
)

@Entity(tableName = "news_post_comments")
data class NewsPostComment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorName: String,
    val authorLocation: String = "Farmer",
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "farm_inventory_items")
data class FarmInventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val category: String = "Fertilizer", // "Fertilizer", "Pesticide", "Seed", "Fungicide", "Bio/Organic", "Equipment"
    val quantity: Double = 1.0,
    val unit: String = "Bags (बोरी)", // "Bags (बोरी)", "Kg (किलो)", "Liters (लीटर)", "Packets (पैकेट)", "Bottles (बोतल)"
    val minThresholdQuantity: Double = 1.0,
    val purchasePrice: Double = 0.0,
    val purchaseDate: String = "",
    val expiryDate: String = "",
    val expiryTimestamp: Long = 0L,
    val storageLocation: String = "घर का गोदाम",
    val companyOrBrand: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)







