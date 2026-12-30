package com.example.data.model

data class SowingHarvestScheduleItem(
    val id: String,
    val cropNameEn: String,
    val cropNameHi: String,
    val category: String, // "Kharif", "Rabi", "Zaid"
    val iconName: String = "Agriculture",
    val sowingMonths: List<Int>, // 1..12
    val harvestingMonths: List<Int>, // 1..12
    val sowingPeriodTextEn: String,
    val sowingPeriodTextHi: String,
    val harvestPeriodTextEn: String,
    val harvestPeriodTextHi: String,
    val durationDays: String,
    val seedRateEn: String,
    val seedRateHi: String,
    val fertilizerScheduleEn: String,
    val fertilizerScheduleHi: String,
    val suitableStates: List<String>,
    val keyAdviceEn: String,
    val keyAdviceHi: String,
    val targetMarketPriceEstimate: String = "₹4,200 - ₹5,100 / Qtl"
)

data class PricePoint30Days(
    val dayIndex: Int,
    val dateLabel: String,
    val price: Double,
    val volumeQuintals: Int
)

data class CropTrendData30Days(
    val cropKey: String,
    val cropNameEn: String,
    val cropNameHi: String,
    val mandiNameEn: String,
    val mandiNameHi: String,
    val currentPrice: Double,
    val price30DaysAgo: Double,
    val highestPrice: Double,
    val lowestPrice: Double,
    val avgPrice: Double,
    val percentChange: Double,
    val aiOutlookEn: String,
    val aiOutlookHi: String,
    val points: List<PricePoint30Days>,
    val predictedPoints: List<PricePoint30Days> = emptyList()
)

data class GovtSchemeInfo(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val badgeEn: String,
    val badgeHi: String,
    val benefitEn: String,
    val benefitHi: String,
    val eligibilityEn: String,
    val eligibilityHi: String,
    val portalName: String = "pmkisan.gov.in",
    val category: String = "Govt Scheme", // "Yuva & Startup", "Cash & Insurance", "Machinery & Solar", "Press News"
    val stepsEn: List<String> = emptyList(),
    val stepsHi: List<String> = emptyList(),
    val requiredDocsEn: List<String> = emptyList(),
    val requiredDocsHi: List<String> = emptyList(),
    val pressNewsSource: String = "The Hindu / PIB National Agri Desk",
    val newsDate: String = "August 2026",
    val polishedNewsSummaryEn: String = "",
    val polishedNewsSummaryHi: String = ""
)
