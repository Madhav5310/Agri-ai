package com.example.data.model

data class StateCropData(
    val stateName: String,
    val stateCode: String,
    val primaryCrop: String,
    val secondaryCrop: String,
    val farmersGrowing: Int, // Number of farmers currently growing this
    val cultivationArea: String, // e.g. "1.2M Hectares"
    val productionEstimate: String, // e.g. "12.4 LMT"
    val cropType: String // e.g. "Kharif" or "Rabi"
)

data class IndiaMarketLiveState(
    val lastUpdated: Long = System.currentTimeMillis(),
    val statesData: List<StateCropData> = emptyList(),
    val topGrowingCrop: String = "",
    val totalFarmersActive: Int = 0
)
