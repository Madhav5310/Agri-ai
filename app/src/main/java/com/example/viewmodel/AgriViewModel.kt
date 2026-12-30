package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatMessage
import com.example.data.local.CropDiseaseScan
import com.example.data.local.MandiPrice
import com.example.data.local.HyperlocalAlert
import com.example.data.local.PestCount
import com.example.data.local.PestLure
import com.example.data.local.AgrochemicalTreatment
import com.example.data.local.SoilHealthLog
import com.example.data.local.PriceTargetAlert
import com.example.data.repository.AgriRepository
import com.example.data.repository.FirebaseSyncManager
import com.example.data.repository.FarmerAuthResult
import com.example.data.model.StateCropData
import com.example.data.model.IndiaMarketLiveState
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CropAdvisoryData(
    val soilMoisture: Float,
    val tempRange: String,
    val recommendation: String,
    val fertilizerGuide: String
)

class AgriViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AgriRepository(application)
    val firebaseSyncManager = FirebaseSyncManager(application)

    // Reactive streams from Database
    val mandiPrices: StateFlow<List<MandiPrice>> = repository.allMandiPrices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diseaseScans: StateFlow<List<CropDiseaseScan>> = repository.allDiseaseScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hyperlocalAlerts: StateFlow<List<HyperlocalAlert>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pestCounts: StateFlow<List<PestCount>> = repository.allPestCounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pestLures: StateFlow<List<PestLure>> = repository.allPestLures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agrochemicalTreatments: StateFlow<List<AgrochemicalTreatment>> = repository.allAgrochemicalTreatments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val soilHealthLogs: StateFlow<List<SoilHealthLog>> = repository.allSoilHealthLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priceTargetAlerts: StateFlow<List<PriceTargetAlert>> = repository.allPriceTargetAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsPosts: StateFlow<List<com.example.data.local.AgriNewsPost>> = repository.allNewsPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedNewsPosts: StateFlow<List<com.example.data.local.AgriNewsPost>> = repository.savedNewsPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmLedgerRecords: StateFlow<List<com.example.data.local.FarmLedgerRecord>> = repository.allFarmLedgerRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cropDiaryNotes: StateFlow<List<com.example.data.local.CropDiaryNote>> = repository.allCropDiaryNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmInventoryItems: StateFlow<List<com.example.data.local.FarmInventoryItem>> = repository.allFarmInventoryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())




    private val prefs = application.getSharedPreferences("agri_ai_prefs", Context.MODE_PRIVATE)

    private val _isOnboardingComplete = MutableStateFlow(prefs.getBoolean("is_onboarding_complete", false))
    val isOnboardingComplete: StateFlow<Boolean> = _isOnboardingComplete.asStateFlow()

    fun completeOnboarding(name: String, location: String, crops: Set<String>) {
        viewModelScope.launch {
            _userName.value = name
            _userLocation.value = location
            _myCrops.value = crops
            
            prefs.edit()
                .putString("user_name", name)
                .putString("user_location", location)
                .putStringSet("my_crops", crops)
                .putBoolean("is_onboarding_complete", true)
                .apply()
            
            _isOnboardingComplete.value = true
            fetchDynamicWeatherAndAdvisory(location)
        }
    }

    fun updateOnboardingName(name: String) {
        _userName.value = name
    }

    fun updateOnboardingLocation(location: String) {
        _userLocation.value = location
    }

    fun updateOnboardingCrops(crops: Set<String>) {
        _myCrops.value = crops
    }

    // Personalized Farmer Crops State ("मेरी पसंदीदा फसलें")
    private val _myCrops = MutableStateFlow<Set<String>>(
        setOf("Wheat (गेहूं)", "Soybean (सोयाबीन)", "Mustard / Sarson (सरसों/राई)", "Garlic (लहसुन)", "Onion (प्याज़)", "Chana / Gram (चना)")
    )
    val myCrops: StateFlow<Set<String>> = _myCrops.asStateFlow()

    fun updateMyCrops(crops: List<String>) {
        _myCrops.value = crops.toSet()
    }

    fun toggleMyCrop(cropName: String) {
        val current = _myCrops.value.toMutableSet()
        if (current.contains(cropName)) {
            current.remove(cropName)
        } else {
            current.add(cropName)
        }
        _myCrops.value = current
    }

    // UI States
    private val _selectedPriceId = MutableStateFlow("indore_soybean")
    val selectedPriceId: StateFlow<String> = _selectedPriceId.asStateFlow()

    private val _isPriceRefreshing = MutableStateFlow(false)
    val isPriceRefreshing: StateFlow<Boolean> = _isPriceRefreshing.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _activeScanResult = MutableStateFlow<CropDiseaseScan?>(null)
    val activeScanResult: StateFlow<CropDiseaseScan?> = _activeScanResult.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    // --- Settings, Location & Firebase Auth Simulation States ---
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isHindi = MutableStateFlow(true)
    val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

    private val _userLocation = MutableStateFlow(prefs.getString("user_location", null) ?: "Delhi-NCR APMC Region")
    val userLocation: StateFlow<String> = _userLocation.asStateFlow()

    // Dynamic Weather and Location Advisories
    private val _weatherTemp = MutableStateFlow("32°C")
    val weatherTemp: StateFlow<String> = _weatherTemp.asStateFlow()

    private val _weatherAdvisory = MutableStateFlow("Mostly Humid • Good conditions for general harvesting")
    val weatherAdvisory: StateFlow<String> = _weatherAdvisory.asStateFlow()

    private val _isWeatherSunny = MutableStateFlow(true)
    val isWeatherSunny: StateFlow<Boolean> = _isWeatherSunny.asStateFlow()

    private val _cropAdvisoryMap = MutableStateFlow<Map<String, CropAdvisoryData>>(emptyMap())
    val cropAdvisoryMap: StateFlow<Map<String, CropAdvisoryData>> = _cropAdvisoryMap.asStateFlow()

    private val _isAdvisoryLoading = MutableStateFlow(false)
    val isAdvisoryLoading: StateFlow<Boolean> = _isAdvisoryLoading.asStateFlow()

    // India Market Live State
    private val _indiaMarketLiveState = MutableStateFlow(IndiaMarketLiveState())
    val indiaMarketLiveState: StateFlow<IndiaMarketLiveState> = _indiaMarketLiveState.asStateFlow()

    init {
        fetchDynamicWeatherAndAdvisory(_userLocation.value)
        refreshIndiaMarketLive()
    }

    private val _priceAlertsEnabled = MutableStateFlow(true)
    val priceAlertsEnabled: StateFlow<Boolean> = _priceAlertsEnabled.asStateFlow()

    private val _weatherAlertsEnabled = MutableStateFlow(true)
    val weatherAlertsEnabled: StateFlow<Boolean> = _weatherAlertsEnabled.asStateFlow()

    private val _diseaseAlertsEnabled = MutableStateFlow(true)
    val diseaseAlertsEnabled: StateFlow<Boolean> = _diseaseAlertsEnabled.asStateFlow()

    // FCM Extreme Weather Real-time Push Notification States
    private val _isWeatherPushConfirmed = MutableStateFlow(true)
    val isWeatherPushConfirmed: StateFlow<Boolean> = _isWeatherPushConfirmed.asStateFlow()

    private val _subscribedPushLocation = MutableStateFlow("Indore, Madhya Pradesh")
    val subscribedPushLocation: StateFlow<String> = _subscribedPushLocation.asStateFlow()

    private val _fcmDeviceToken = MutableStateFlow("fcm_token_kisaan_" + System.currentTimeMillis().toString().takeLast(6))
    val fcmDeviceToken: StateFlow<String> = _fcmDeviceToken.asStateFlow()

    // Firebase Auth States (Instant Access Guest Mode Enabled - No Sign-Up Required)
    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userEmail = MutableStateFlow("farmer.guest@agriai.org")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString("user_name", null)?.takeIf { it.isNotBlank() } ?: "किसान मित्र (Farmer)")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userUid = MutableStateFlow("kisan_instant_access_guest")
    val userUid: StateFlow<String> = _userUid.asStateFlow()

    private val _userProfileImageUri = MutableStateFlow(prefs.getString("user_profile_image", null))
    val userProfileImageUri: StateFlow<String?> = _userProfileImageUri.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isSyncingAll = MutableStateFlow(false)
    val isSyncingAll: StateFlow<Boolean> = _isSyncingAll.asStateFlow()

    // Real Firebase API Key and Project ID States for Admin Dashboard control
    private val _firebaseApiKey = MutableStateFlow(firebaseSyncManager.apiKey)
    val firebaseApiKey: StateFlow<String> = _firebaseApiKey.asStateFlow()

    private val _firebaseProjectId = MutableStateFlow(firebaseSyncManager.projectId)
    val firebaseProjectId: StateFlow<String> = _firebaseProjectId.asStateFlow()

    // Cloud fetched Admin Data States
    private val _adminFarmers = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val adminFarmers: StateFlow<List<Map<String, Any>>> = _adminFarmers.asStateFlow()

    private val _adminPestCounts = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val adminPestCounts: StateFlow<List<Map<String, Any>>> = _adminPestCounts.asStateFlow()

    private val _adminDiseaseScans = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val adminDiseaseScans: StateFlow<List<Map<String, Any>>> = _adminDiseaseScans.asStateFlow()

    private val _isAdminFetching = MutableStateFlow(false)
    val isAdminFetching: StateFlow<Boolean> = _isAdminFetching.asStateFlow()

    // Language Pack States
    private val _selectedLanguage = MutableStateFlow("Hindi (हिन्दी)")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _downloadedLanguages = MutableStateFlow(setOf("Hindi (हिन्दी)", "English"))
    val downloadedLanguages: StateFlow<Set<String>> = _downloadedLanguages.asStateFlow()

    private val _isDownloadingLanguage = MutableStateFlow(false)
    val isDownloadingLanguage: StateFlow<Boolean> = _isDownloadingLanguage.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _downloadingLangName = MutableStateFlow("")
    val downloadingLangName: StateFlow<String> = _downloadingLangName.asStateFlow()

    // Actions
    fun selectPriceId(id: String) {
        _selectedPriceId.value = id
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setHindi(enabled: Boolean) {
        _isHindi.value = enabled
        if (enabled) {
            if (_selectedLanguage.value.startsWith("English", ignoreCase = true)) {
                _selectedLanguage.value = "Hindi (हिन्दी)"
            }
        } else {
            _selectedLanguage.value = "English"
        }
    }

    fun selectLanguage(langName: String, onComplete: () -> Unit = {}) {
        _selectedLanguage.value = langName
        _downloadedLanguages.value = _downloadedLanguages.value + langName
        if (langName.startsWith("English", ignoreCase = true)) {
            _isHindi.value = false
        } else {
            _isHindi.value = true
        }
        onComplete()
    }

    fun downloadLanguagePack(langName: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isDownloadingLanguage.value = true
            _downloadingLangName.value = langName
            _downloadProgress.value = 0f

            for (i in 1..20) {
                kotlinx.coroutines.delay(80)
                _downloadProgress.value = i / 20f
            }

            _downloadedLanguages.value = _downloadedLanguages.value + langName
            _selectedLanguage.value = langName
            _isDownloadingLanguage.value = false
            onComplete()
        }
    }

    fun refreshData() {
        fetchDynamicWeatherAndAdvisory(_userLocation.value)
    }

    fun setUserLocation(location: String) {
        _userLocation.value = location
        fetchDynamicWeatherAndAdvisory(location)
    }

    fun fetchDynamicWeatherAndAdvisory(location: String) {
        viewModelScope.launch {
            _isAdvisoryLoading.value = true
            try {
                val data = repository.getDynamicWeatherAndAdvisory(location)
                _weatherTemp.value = data.temperature
                _weatherAdvisory.value = data.summary
                _isWeatherSunny.value = data.isSunny
                
                val map = data.cropAdvisories.associate { advice ->
                    advice.cropName to CropAdvisoryData(
                        soilMoisture = advice.soilMoisture,
                        tempRange = advice.tempRange,
                        recommendation = advice.recommendation,
                        fertilizerGuide = advice.fertilizerGuide
                    )
                }
                _cropAdvisoryMap.value = map
                
                // Also trigger dynamic APMC price updates based on location!
                repository.fetchAndInsertDynamicMandiPrices(location)
            } catch (e: Exception) {
                Log.e("AgriViewModel", "Error fetching dynamic weather/advisory", e)
            } finally {
                _isAdvisoryLoading.value = false
            }
        }
    }

    fun setPriceAlertsEnabled(enabled: Boolean) {
        _priceAlertsEnabled.value = enabled
    }

    fun setWeatherAlertsEnabled(enabled: Boolean) {
        _weatherAlertsEnabled.value = enabled
    }

    fun setDiseaseAlertsEnabled(enabled: Boolean) {
        _diseaseAlertsEnabled.value = enabled
    }

    fun confirmWeatherPushSubscription(confirmed: Boolean, location: String) {
        _isWeatherPushConfirmed.value = confirmed
        _subscribedPushLocation.value = location.ifBlank { _userLocation.value }
    }

    fun triggerSimulatedExtremeWeatherPush(
        context: Context,
        eventType: String = "HEAVY_RAIN",
        customMessage: String? = null
    ) {
        val targetLocation = _subscribedPushLocation.value.ifBlank { _userLocation.value }
        
        val (title, defaultMsg) = when (eventType) {
            "HEAVY_RAIN" -> Pair(
                if (_isHindi.value) "भारी बारिश व अतिवृष्टि चेतावनी" else "Severe Heavy Rainfall Warning",
                if (_isHindi.value) "अगले 12-24 घंटों में 80mm+ मूसलाधार बारिश का अनुमान है। कटी हुई फसल सुरक्षित स्थान पर रखें और खेत से निकासी नालियां साफ रखें।"
                else "Heavy downpour (80mm+) expected in the next 12-24 hours. Cover harvested crops and ensure clear drainage channels."
            )
            "HEAT_WAVE" -> Pair(
                if (_isHindi.value) "भीषण लू व तापमान वृद्धि चेतावनी" else "Extreme Heat Wave Advisory",
                if (_isHindi.value) "तापमान 43°C पार होने की संभावना है। मूंग, तिल व सब्जी फसलों की शाम को हल्की सिंचाई करें ताकि फूल व फल झड़ने से बचें।"
                else "Temperature expected to cross 43°C. Apply light evening irrigation to standing crops to prevent flower dropping."
            )
            "HAILSTORM" -> Pair(
                if (_isHindi.value) "ओलावृष्टि एवं तेज आंधी चेतावनी" else "Hailstorm & Squall Alert",
                if (_isHindi.value) "तेज हवाओं (50-60 किमी/घंटा) के साथ ओले गिरने का अलर्ट जारी। नए बागानों और बेलदार सब्जियों को सुरक्षा जाल से ढकें।"
                else "Hailstorm with squally winds (50-60 km/h) forecasted. Protect high-value horticulture and fruit trees."
            )
            "FROST" -> Pair(
                if (_isHindi.value) "पाला व शीत लहर चेतावनी" else "Severe Frost & Cold Wave Alert",
                if (_isHindi.value) "रात का तापमान 3°C से नीचे गिर सकता है। फसलों को पाले से बचाने के लिए हल्की सिंचाई करें और खेत के किनारे धुआं करें।"
                else "Night temperatures dropping below 3°C. Irrigate standing crops and burn dried weed heaps around boundaries to ward off frost."
            )
            else -> Pair(
                if (_isHindi.value) "आपातकालीन मौसम चेतावनी" else "Emergency Weather Alert",
                if (_isHindi.value) "खराब मौसम की चेतावनी आपके पंजीकृत क्षेत्र $targetLocation के लिए जारी की गई है।"
                else "Severe weather alert issued for your registered location: $targetLocation."
            )
        }

        val finalMsg = customMessage ?: defaultMsg

        com.example.service.ExtremeWeatherNotificationManager.dispatchWeatherPushNotification(
            context = context,
            title = title,
            message = finalMsg,
            location = targetLocation,
            eventType = eventType
        )
    }

    // Update Firebase credentials
    fun updateFirebaseConfig(apiKey: String, projectId: String) {
        firebaseSyncManager.apiKey = apiKey
        firebaseSyncManager.projectId = projectId
        _firebaseApiKey.value = apiKey
        _firebaseProjectId.value = projectId
    }

    // Fetch cloud data for the Admin Panel
    fun fetchAdminData() {
        viewModelScope.launch {
            _isAdminFetching.value = true
            try {
                _adminFarmers.value = firebaseSyncManager.fetchAllFarmers()
                _adminPestCounts.value = firebaseSyncManager.fetchAllPestCountsCloud()
                _adminDiseaseScans.value = firebaseSyncManager.fetchAllDiseaseScansCloud()
            } catch (e: Exception) {
                Log.e("AgriViewModel", "Failed fetching admin cloud lists", e)
            } finally {
                _isAdminFetching.value = false
            }
        }
    }

    // Integrated Firebase Sign Up
    fun simulateSignUp(email: String, name: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || name.isBlank() || pass.length < 6) {
            _authError.value = "Enter valid email, name and minimum 6 character password."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            when (val result = firebaseSyncManager.registerFarmer(email, name, pass)) {
                is FarmerAuthResult.Success -> {
                    _isLoggedIn.value = true
                    _userEmail.value = result.email
                    _userName.value = result.name
                    _userUid.value = result.uid
                    _isAuthLoading.value = false
                    onSuccess()
                    
                    // Trigger initial sync of existing data if needed
                    triggerInitialCloudSync(result.uid)
                }
                is FarmerAuthResult.Failure -> {
                    _authError.value = result.message
                    _isAuthLoading.value = false
                }
            }
        }
    }

    // Integrated Firebase Sign In
    fun simulateSignIn(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.length < 6) {
            _authError.value = "Enter valid email and minimum 6 character password."
            return
        }
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            when (val result = firebaseSyncManager.loginFarmer(email, pass)) {
                is FarmerAuthResult.Success -> {
                    _isLoggedIn.value = true
                    _userEmail.value = result.email
                    _userName.value = result.name
                    _userUid.value = result.uid
                    _isAuthLoading.value = false
                    onSuccess()
                    
                    // Trigger initial sync of existing data
                    triggerInitialCloudSync(result.uid)
                }
                is FarmerAuthResult.Failure -> {
                    _authError.value = result.message
                    _isAuthLoading.value = false
                }
            }
        }
    }

    fun simulateSignOut() {
        _isLoggedIn.value = false
        _userEmail.value = ""
        _userName.value = ""
        _userUid.value = ""
        _authError.value = null
    }

    fun setUserProfileImage(context: android.content.Context, uri: android.net.Uri?) {
        viewModelScope.launch(Dispatchers.IO) {
            if (uri == null) {
                _userProfileImageUri.value = null
                prefs.edit().remove("user_profile_image").apply()
                return@launch
            }

            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val file = java.io.File(context.filesDir, "profile_image.jpg")
                val outputStream = java.io.FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val savedPath = file.absolutePath
                _userProfileImageUri.value = savedPath
                prefs.edit().putString("user_profile_image", savedPath).apply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Helper to upload existing local logs to Firebase upon logging in
    private fun triggerInitialCloudSync(uid: String) {
        viewModelScope.launch {
            try {
                // Sync all current pest counts
                pestCounts.value.forEach { count ->
                    firebaseSyncManager.syncPestCount(uid, count)
                }
                // Sync all current disease scans
                diseaseScans.value.forEach { scan ->
                    firebaseSyncManager.syncDiseaseScan(uid, scan)
                }
                // Sync all lures
                pestLures.value.forEach { lure ->
                    firebaseSyncManager.syncPestLure(uid, lure)
                }
                // Sync treatments
                agrochemicalTreatments.value.forEach { tx ->
                    firebaseSyncManager.syncTreatment(uid, tx)
                }
            } catch (e: Exception) {
                Log.e("AgriViewModel", "Initial sync failed", e)
            }
        }
    }

    fun refreshIndiaMarketLive() {
        viewModelScope.launch {
            // Generating accurate 2025-26 Advance Estimates inspired data
            val states = listOf(
                StateCropData("Uttar Pradesh", "UP", "Wheat (गेहूं)", "Rice (चावल)", 12500, "9.8M Ha", "38.2 LMT", "Rabi"),
                StateCropData("Madhya Pradesh", "MP", "Soybean (सोयाबीन)", "Wheat (गेहूं)", 8400, "5.4M Ha", "12.1 LMT", "Kharif"),
                StateCropData("Punjab", "PB", "Rice (चावल)", "Wheat (गेहूं)", 6200, "3.2M Ha", "18.5 LMT", "Kharif"),
                StateCropData("Rajasthan", "RJ", "Mustard (सरसों)", "Bajra (बाजरा)", 7100, "4.1M Ha", "6.4 LMT", "Rabi"),
                StateCropData("Gujarat", "GJ", "Groundnut (मूंगफली)", "Cotton (कपास)", 5800, "2.8M Ha", "4.2 LMT", "Kharif"),
                StateCropData("Maharashtra", "MH", "Sugarcane (गन्ना)", "Soybean (सोयाबीन)", 9200, "4.5M Ha", "115.0 LMT", "Cash Crop"),
                StateCropData("West Bengal", "WB", "Rice (धान)", "Jute (जूट)", 10500, "5.2M Ha", "16.8 LMT", "Kharif"),
                StateCropData("Bihar", "BR", "Maize (मक्का)", "Rice (धान)", 4500, "2.1M Ha", "3.2 LMT", "Rabi"),
                StateCropData("Karnataka", "KA", "Coffee", "Maize (मक्का)", 3800, "1.5M Ha", "2.1 LMT", "Plantation"),
                StateCropData("Andhra Pradesh", "AP", "Chilli (मिर्च)", "Rice (धान)", 4200, "1.8M Ha", "1.5 LMT", "Spices"),
                StateCropData("Haryana", "HR", "Wheat (गेहूं)", "Rice (चावल)", 3500, "1.2M Ha", "12.4 LMT", "Rabi")
            )
            
            _indiaMarketLiveState.value = IndiaMarketLiveState(
                lastUpdated = System.currentTimeMillis(),
                statesData = states,
                topGrowingCrop = "Rice (चावल)",
                totalFarmersActive = states.sumOf { it.farmersGrowing }
            )
        }
    }
    fun refreshPrices() {
        viewModelScope.launch {
            _isPriceRefreshing.value = true
            // 1. Fetch from Firebase Firestore if configured
            if (firebaseSyncManager.isFirebaseConfigured) {
                try {
                    val cloudPrices = firebaseSyncManager.fetchMandiPricesCloud()
                    if (cloudPrices.isNotEmpty()) {
                        for (price in cloudPrices) {
                            repository.addOrUpdateMandiPrice(price)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AgriViewModel", "Error fetching cloud prices", e)
                }
            }
            // 2. Perform dynamic AI APMC price fetch based on user location setting
            repository.fetchAndInsertDynamicMandiPrices(_userLocation.value)
            _isPriceRefreshing.value = false
        }
    }

    fun reportDailyMandiPrice(
        cropName: String,
        mandiName: String,
        state: String,
        currentPrice: Double,
        priceChange: Double,
        trendDescription: String,
        aiSuggestion: String,
        priceHistoryCsv: String,
        p3Day: Double,
        p7Day: Double
    ) {
        viewModelScope.launch {
            val id = "mandi_" + mandiName.lowercase().replace(" ", "_") + "_" + cropName.lowercase().split(" ")[0].replace(" ", "_")
            val newPrice = com.example.data.local.MandiPrice(
                id = id,
                cropName = cropName,
                mandiName = mandiName,
                state = state,
                currentPrice = currentPrice,
                priceChange = priceChange,
                trendDescription = trendDescription,
                aiSuggestion = aiSuggestion,
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = priceHistoryCsv,
                p1Day = currentPrice + (priceChange * 0.4),
                p2Day = currentPrice + (priceChange * 0.8),
                p3Day = p3Day,
                p5Day = currentPrice + (priceChange * 1.8),
                p7Day = p7Day
            )
            repository.addOrUpdateMandiPrice(newPrice)
            
            // Sync newly reported price to Firebase Firestore
            if (firebaseSyncManager.isFirebaseConfigured) {
                firebaseSyncManager.syncMandiPriceCloud(newPrice)
            }
            
            _selectedPriceId.value = id
        }
    }

    fun scanCrop(base64Image: String, cropHint: String = "") {
        viewModelScope.launch {
            _isScanning.value = true
            _activeScanResult.value = null
            var result = repository.analyzeCropDisease(base64Image, cropHint)
            _activeScanResult.value = result
            _isScanning.value = false
            
            // Sync disease scan to Firebase if logged in
            if (_isLoggedIn.value) {
                val success = firebaseSyncManager.syncDiseaseScan(_userUid.value, result)
                if (success) {
                    repository.insertCropDiseaseScan(result.copy(isSynced = true))
                    _activeScanResult.value = result.copy(isSynced = true)
                }
            }
        }
    }

    fun clearActiveScan() {
        _activeScanResult.value = null
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isChatSending.value = true
            repository.sendChatMessage(text)
            _isChatSending.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun deleteScan(id: Long) {
        viewModelScope.launch {
            repository.deleteScan(id)
            if (_activeScanResult.value?.id == id) {
                _activeScanResult.value = null
            }
        }
    }

    fun clearAllScans() {
        viewModelScope.launch {
            repository.clearAllScans()
            _activeScanResult.value = null
        }
    }

    fun insertCropDiseaseScan(scan: CropDiseaseScan) {
        viewModelScope.launch {
            repository.insertCropDiseaseScan(scan)
        }
    }

    fun triggerImmediateAlert(title: String = "AgriAI Notification", message: String = "A new agricultural advisory is available for your region.") {
        viewModelScope.launch {
            repository.triggerImmediateAlert(title, message)
        }
    }

    fun markAlertAsRead(id: Long) {
        viewModelScope.launch {
            repository.markAlertAsRead(id)
        }
    }

    fun deleteAlertById(id: Long) {
        viewModelScope.launch {
            repository.deleteAlertById(id)
        }
    }

    fun markAllAlertsAsRead() {
        viewModelScope.launch {
            repository.markAllAlertsAsRead()
        }
    }

    fun clearAlerts() {
        viewModelScope.launch {
            repository.clearAlerts()
        }
    }

    fun sendPushTestNotification(context: android.content.Context, customTitle: String? = null, customMessage: String? = null) {
        val isHindiVal = _isHindi.value
        val title = customTitle ?: if (isHindiVal) "🚨 किसान मित्र पुश चेतावनी" else "🚨 Kisan Mitr Live Push Alert"
        val body = customMessage ?: if (isHindiVal) 
            "आपकी कृषि क्षेत्र के लिए मौसम व मंडी भाव अपडेट! गेहूं और सरसों मंडी भाव में रु 250 की तेजी।"
            else "Weather & Mandi updates for your farm zone! Wheat and Mustard Mandi prices surged by ₹250."
        com.example.service.ExtremeWeatherNotificationManager.dispatchSystemPushNotification(
            context = context,
            title = title,
            message = body,
            category = if (isHindiVal) "पुश अलर्ट" else "Push Alert"
        )
    }

    // Pest Management operations
    fun addPestCount(pestType: String, count: Int, area: String, notes: String) {
        viewModelScope.launch {
            var entry = PestCount(
                pestType = pestType,
                count = count,
                date = System.currentTimeMillis(),
                areaName = area,
                notes = notes,
                isSynced = false
            )
            // Save locally and capture database ID
            val localId = repository.insertPestCount(entry)
            entry = entry.copy(id = localId)
            
            // Sync with Firebase if logged in
            if (_isLoggedIn.value) {
                val success = firebaseSyncManager.syncPestCount(_userUid.value, entry)
                if (success) {
                    repository.insertPestCount(entry.copy(isSynced = true))
                }
            }
        }
    }

    fun deletePestCount(id: Long) {
        viewModelScope.launch {
            repository.deletePestCount(id)
        }
    }

    fun addPestLure(lureType: String, area: String, notes: String) {
        viewModelScope.launch {
            var entry = PestLure(
                lureType = lureType,
                installationDate = System.currentTimeMillis(),
                status = "Active",
                areaName = area,
                notes = notes,
                isSynced = false
            )
            val localId = repository.insertPestLure(entry)
            entry = entry.copy(id = localId)
            
            // Sync with Firebase if logged in
            if (_isLoggedIn.value) {
                val success = firebaseSyncManager.syncPestLure(_userUid.value, entry)
                if (success) {
                    repository.insertPestLure(entry.copy(isSynced = true))
                }
            }
        }
    }

    fun updateLureStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updatePestLureStatus(id, status)
            // Optionally sync change to Firebase if logged in
            if (_isLoggedIn.value) {
                // Find local item and re-sync
                val currentLure = pestLures.value.find { it.id == id }
                if (currentLure != null) {
                    firebaseSyncManager.syncPestLure(_userUid.value, currentLure.copy(status = status, isSynced = true))
                }
            }
        }
    }

    fun deletePestLure(id: Long) {
        viewModelScope.launch {
            repository.deletePestLure(id)
        }
    }

    fun addAgrochemicalTreatment(chemicalName: String, targetPest: String, dosage: String, area: String, notes: String) {
        viewModelScope.launch {
            var entry = AgrochemicalTreatment(
                chemicalName = chemicalName,
                targetPest = targetPest,
                dosage = dosage,
                areaTreated = area,
                dateApplied = System.currentTimeMillis(),
                notes = notes,
                isSynced = false
            )
            val localId = repository.insertAgrochemicalTreatment(entry)
            entry = entry.copy(id = localId)
            
            // Sync with Firebase if logged in
            if (_isLoggedIn.value) {
                val success = firebaseSyncManager.syncTreatment(_userUid.value, entry)
                if (success) {
                    repository.insertAgrochemicalTreatment(entry.copy(isSynced = true))
                }
            }
        }
    }

    fun deleteAgrochemicalTreatment(id: Long) {
        viewModelScope.launch {
            repository.deleteAgrochemicalTreatment(id)
        }
    }

    fun syncPendingLogs() {
        if (!_isLoggedIn.value) return
        val uid = _userUid.value
        if (uid.isBlank()) return

        viewModelScope.launch {
            _isSyncingAll.value = true
            try {
                // 1. Pest Counts
                val unsyncedCounts = repository.getUnsyncedPestCounts()
                unsyncedCounts.forEach { count ->
                    val success = firebaseSyncManager.syncPestCount(uid, count)
                    if (success) {
                        repository.insertPestCount(count.copy(isSynced = true))
                    }
                }

                // 2. Pest Lures
                val unsyncedLures = repository.getUnsyncedPestLures()
                unsyncedLures.forEach { lure ->
                    val success = firebaseSyncManager.syncPestLure(uid, lure)
                    if (success) {
                        repository.insertPestLure(lure.copy(isSynced = true))
                    }
                }

                // 3. Treatments
                val unsyncedTreatments = repository.getUnsyncedTreatments()
                unsyncedTreatments.forEach { tx ->
                    val success = firebaseSyncManager.syncTreatment(uid, tx)
                    if (success) {
                        repository.insertAgrochemicalTreatment(tx.copy(isSynced = true))
                    }
                }

                // 4. Disease Scans
                val unsyncedScans = repository.getUnsyncedDiseaseScans()
                unsyncedScans.forEach { scan ->
                    val success = firebaseSyncManager.syncDiseaseScan(uid, scan)
                    if (success) {
                        repository.insertCropDiseaseScan(scan.copy(isSynced = true))
                    }
                }
            } catch (e: Exception) {
                Log.e("AgriViewModel", "Batch sync failed", e)
            } finally {
                _isSyncingAll.value = false
            }
        }
    }

    fun addSoilHealthLog(
        fieldName: String,
        phValue: Double,
        nitrogenKgHa: Double,
        moisturePercent: Double,
        organicCarbonPercent: Double = 0.5
    ) {
        viewModelScope.launch {
            val phCategory = when {
                phValue < 6.0 -> "Acidic"
                phValue > 7.5 -> "Alkaline"
                else -> "Ideal"
            }

            val (tipHi, tipEn) = generateSoilTips(phValue, nitrogenKgHa, moisturePercent, organicCarbonPercent)

            val newLog = SoilHealthLog(
                fieldName = fieldName.ifBlank { "Main Farm Field" },
                phValue = phValue,
                nitrogenKgHa = nitrogenKgHa,
                moisturePercent = moisturePercent,
                organicCarbonPercent = organicCarbonPercent,
                phCategory = phCategory,
                aiTipHindi = tipHi,
                aiTipEnglish = tipEn,
                timestamp = System.currentTimeMillis()
            )
            repository.insertSoilHealthLog(newLog)
        }
    }

    fun deleteSoilHealthLog(id: Long) {
        viewModelScope.launch {
            repository.deleteSoilHealthLog(id)
        }
    }

    private fun generateSoilTips(
        ph: Double,
        nitrogen: Double,
        moisture: Double,
        organicCarbon: Double
    ): Pair<String, String> {
        val phTipEn = when {
            ph < 6.0 -> "• Soil is Acidic (pH $ph). Apply Agricultural Lime (calcium carbonate) @ 2-3 quintal/acre prior to sowing to optimize P & K uptake."
            ph > 7.5 -> "• Soil is Alkaline (pH $ph). Apply Gypsum @ 3-5 quintal/acre and organic compost to mobilize fixed Zinc and Iron micronutrients."
            else -> "• Soil pH is Optimal ($ph). Excellent balanced condition for major cereal, pulse, and cash crops."
        }

        val phTipHi = when {
            ph < 6.0 -> "• मिट्टी अम्लीय है (pH $ph)। बुआई से पहले चूना (2-3 कुंतल/एकड़) मिलाकर फास्फोरस व पोटाश की उपलब्धता बढ़ाएं।"
            ph > 7.5 -> "• मिट्टी क्षारीय है (pH $ph)। जिप्सम (3-5 कुंतल/एकड़) और गोबर खाद का प्रयोग करके जस्ता (Zinc) और लोहे की कमी दूर करें।"
            else -> "• मिट्टी का pH उत्तम है ($ph)। फसलों के लिए संतुलित व अनुकूल स्थिति है।"
        }

        val nTipEn = when {
            nitrogen < 120 -> "• Nitrogen is Low (${nitrogen.toInt()} kg/ha). Apply Neem-Coated Urea in split doses and incorporate legume crop rotation."
            nitrogen > 280 -> "• Nitrogen is High (${nitrogen.toInt()} kg/ha). Reduce synthetic nitrogen to prevent excessive foliage and pest attacks."
            else -> "• Nitrogen is Moderate (${nitrogen.toInt()} kg/ha). Maintain balanced NPK fertilizer schedule."
        }

        val nTipHi = when {
            nitrogen < 120 -> "• नाइट्रोजन कम है (${nitrogen.toInt()} किग्रा/हे.)। नीम कोटेड यूरिया को 2-3 किस्तों में दें और दलहनी फसलें उगाएं।"
            nitrogen > 280 -> "• नाइट्रोजन अधिक है (${nitrogen.toInt()} किग्रा/हे.)। यूरिया की मात्रा कम करें ताकि कीटों का हमला न हो।"
            else -> "• नाइट्रोजन का स्तर सामान्य है (${nitrogen.toInt()} किग्रा/हे.)। संतुलित उर्वरक मात्रा बनाए रखें।"
        }

        val mTipEn = when {
            moisture < 25 -> "• Soil Moisture is Low (${moisture.toInt()}%). Schedule drip irrigation and apply organic mulching to preserve humidity."
            moisture > 60 -> "• Soil Moisture is High (${moisture.toInt()}%). Risk of root rot and fungal infection. Clear drainage channels immediately."
            else -> "• Soil Moisture is Optimal (${moisture.toInt()}%). Ideal condition for root expansion and nutrient transport."
        }

        val mTipHi = when {
            moisture < 25 -> "• नमी कम है (${moisture.toInt()}%)। तुरंत हल्की सिंचाई या ड्रिप चलाएं और मल्चिंग से नमी सुरक्षित रखें।"
            moisture > 60 -> "• नमी अत्यधिक है (${moisture.toInt()}%)। जलभराव से जड़ सड़न का खतरा है। तुरंत जल निकासी का प्रबंध करें।"
            else -> "• नमी पर्याप्त है (${moisture.toInt()}%)। जड़ों द्वारा पोषण अवशोषण के लिए आदर्श नमी है।"
        }

        val englishTips = "$phTipEn\n$nTipEn\n$mTipEn"
        val hindiTips = "$phTipHi\n$nTipHi\n$mTipHi"

        return Pair(hindiTips, englishTips)
    }

    // --- Crop Price Target Alert Methods ---
    fun addPriceTargetAlert(
        cropName: String,
        mandiName: String,
        targetPrice: Double,
        condition: String = "GREATER_THAN_EQUAL"
    ) {
        viewModelScope.launch {
            val alert = PriceTargetAlert(
                cropName = cropName,
                mandiName = mandiName,
                targetPrice = targetPrice,
                condition = condition,
                isActive = true,
                isTriggered = false
            )
            repository.insertPriceTargetAlert(alert)
        }
    }

    fun deletePriceTargetAlert(id: Long) {
        viewModelScope.launch {
            repository.deletePriceTargetAlert(id)
        }
    }

    fun triggerSimulatedMandiPricePush(
        context: Context,
        alert: PriceTargetAlert,
        simulatedPrice: Double? = null
    ) {
        viewModelScope.launch {
            val currentPrice = simulatedPrice ?: (alert.targetPrice + 120.0)
            val isHindiMode = _isHindi.value
            
            val title = if (isHindiMode) 
                "💰 मंडी भाव अलर्ट: ${alert.cropName}" 
            else 
                "💰 Mandi Price Alert: ${alert.cropName}"

            val conditionDesc = if (alert.condition == "GREATER_THAN_EQUAL") {
                if (isHindiMode) "लक्ष्य सीमा (₹${alert.targetPrice.toInt()}/क्विंटल) को पार कर गया!" 
                else "crossed your target threshold of ₹${alert.targetPrice.toInt()}/Q!"
            } else {
                if (isHindiMode) "लक्ष्य सीमा (₹${alert.targetPrice.toInt()}/क्विंटल) से नीचे आ गया!" 
                else "dropped below your target threshold of ₹${alert.targetPrice.toInt()}/Q!"
            }

            val message = if (isHindiMode) {
                "${alert.mandiName} में ${alert.cropName} का ताजा भाव ₹${currentPrice.toInt()}/क्विंटल पर पहुंचा। यह आपके $conditionDesc निर्णय लें!"
            } else {
                "Latest price of ${alert.cropName} at ${alert.mandiName} reached ₹${currentPrice.toInt()}/Q, which $conditionDesc Take action now!"
            }

            com.example.service.ExtremeWeatherNotificationManager.dispatchWeatherPushNotification(
                context = context,
                title = title,
                message = message,
                location = alert.mandiName,
                eventType = "PRICE_ALERT"
            )

            repository.markPriceTargetAlertTriggered(alert.id)
        }
    }

    // --- Community Chaupal & News Methods ---
    fun addCommunityNewsPost(
        title: String,
        content: String,
        category: String,
        cropTag: String,
        authorName: String = "",
        authorLocation: String = "",
        imageBase64: String? = null
    ) = createCommunityPost(title, content, category, cropTag, authorName, authorLocation, imageBase64)

    fun createCommunityPost(
        title: String,
        content: String,
        category: String,
        cropTag: String,
        authorName: String = "",
        authorLocation: String = "",
        imageBase64: String? = null
    ) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            val author = if (authorName.isNotBlank()) authorName else if (_userName.value.isNotBlank()) _userName.value else "किसान मित्र (Kisan User)"
            val location = if (authorLocation.isNotBlank()) authorLocation else _userLocation.value
            
            var post = com.example.data.local.AgriNewsPost(
                title = title,
                content = content,
                authorName = author,
                authorLocation = location,
                category = category,
                cropTag = cropTag,
                imageBase64 = imageBase64,
                timestamp = System.currentTimeMillis(),
                likesCount = 0,
                commentsCount = 0,
                isSynced = false
            )
            val insertedId = repository.insertNewsPost(post)
            post = post.copy(id = insertedId)

            // Sync with cloud if logged in
            if (_isLoggedIn.value) {
                val success = firebaseSyncManager.syncCommunityPost(post)
                if (success) {
                    repository.insertNewsPost(post.copy(isSynced = true))
                }
            }
        }
    }

    fun toggleLikePost(postId: Long, currentIsLiked: Boolean, currentLikes: Int) {
        viewModelScope.launch {
            repository.toggleLikeNewsPost(postId, !currentIsLiked, currentLikes)
        }
    }

    fun toggleSavePost(postId: Long, currentIsSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveNewsPost(postId, !currentIsSaved)
        }
    }

    fun deleteNewsPost(postId: Long) {
        viewModelScope.launch {
            repository.deleteNewsPost(postId)
        }
    }

    fun sharePostWithOthers(context: Context, post: com.example.data.local.AgriNewsPost) {
        try {
            val shareText = "🌾 *${post.title}*\n\n${post.content}\n\n— *${post.authorName}* (${post.authorLocation})\n\n📱 *AgriAI - किसान मित्र एप से साझा किया गया*"
            val sendIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val shareIntent = android.content.Intent.createChooser(sendIntent, "किसान साथी को शेयर करें (Share with Farmers)")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Log.e("AgriViewModel", "Error sharing post", e)
        }
    }

    // --- Farm Ledger Operations (कृषि खाता बही) ---
    fun addFarmLedgerRecord(
        cropName: String,
        season: String,
        entryType: String,
        category: String,
        amount: Double,
        quantity: String,
        ratePerUnit: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val record = com.example.data.local.FarmLedgerRecord(
                cropName = cropName,
                season = season,
                entryType = entryType,
                category = category,
                amount = amount,
                quantity = quantity,
                ratePerUnit = ratePerUnit,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            repository.insertFarmLedgerRecord(record)
        }
    }

    fun deleteFarmLedgerRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteFarmLedgerRecord(id)
        }
    }

    fun clearAllFarmLedgerRecords() {
        viewModelScope.launch {
            repository.clearAllFarmLedgerRecords()
        }
    }

    // --- Crop Diary Operations (फसल डायरी) ---
    fun addCropDiaryNote(
        title: String,
        content: String,
        cropName: String,
        fieldName: String,
        activityType: String,
        isImportant: Boolean,
        imageBase64: String? = null
    ) {
        viewModelScope.launch {
            val note = com.example.data.local.CropDiaryNote(
                title = title.trim(),
                content = content.trim(),
                cropName = cropName.trim(),
                fieldName = fieldName.trim(),
                activityType = activityType,
                isImportant = isImportant,
                imageBase64 = imageBase64,
                timestamp = System.currentTimeMillis()
            )
            repository.insertCropDiaryNote(note)
        }
    }

    fun updateCropDiaryNote(note: com.example.data.local.CropDiaryNote) {
        viewModelScope.launch {
            repository.updateCropDiaryNote(note)
        }
    }

    fun deleteCropDiaryNote(id: Long) {
        viewModelScope.launch {
            repository.deleteCropDiaryNote(id)
        }
    }

    // --- Community Comments Operations (किसान चौपाल टिप्पणियां) ---
    fun getCommentsForPost(postId: Long): kotlinx.coroutines.flow.Flow<List<com.example.data.local.NewsPostComment>> {
        return repository.getCommentsForPost(postId)
    }

    fun addCommentToPost(
        postId: Long,
        commentText: String,
        authorName: String = "",
        authorLocation: String = ""
    ) {
        if (commentText.isBlank()) return
        viewModelScope.launch {
            val actualAuthor = if (authorName.isNotBlank()) authorName else _userName.value.ifBlank { "किसान साथी" }
            val actualLocation = if (authorLocation.isNotBlank()) authorLocation else _userLocation.value.ifBlank { "मंडी क्षेत्र" }
            val comment = com.example.data.local.NewsPostComment(
                postId = postId,
                authorName = actualAuthor,
                authorLocation = actualLocation,
                commentText = commentText.trim(),
                timestamp = System.currentTimeMillis()
            )
            repository.insertNewsPostComment(comment)
        }
    }

    fun deleteComment(commentId: Long, postId: Long) {
        viewModelScope.launch {
            repository.deleteNewsPostComment(commentId, postId)
        }
    }

    // --- Real Mandi Rate Reporting with Room Injection ---
    fun reportMandiPrice(
        cropName: String,
        mandiName: String,
        currentPrice: Double,
        notes: String,
        state: String = ""
    ) {
        viewModelScope.launch {
            val safeState = if (state.isNotBlank()) state else _userLocation.value.ifBlank { "Local Mandi" }
            val cleanCrop = cropName.trim()
            val id = "user_reported_${cleanCrop.lowercase().replace(" ", "_")}_${System.currentTimeMillis()}"
            val price = MandiPrice(
                id = id,
                cropName = "$cleanCrop (किसान रिपोर्ट)",
                mandiName = mandiName.trim(),
                state = safeState,
                currentPrice = currentPrice,
                priceChange = 0.0,
                trendDescription = "किसान द्वारा सत्यापित आज का लाइव भाव: ${notes.ifBlank { "ताज़ा नीलामी दर" }}",
                aiSuggestion = "Monitor",
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = "${(currentPrice * 0.95).toInt()},${(currentPrice * 0.98).toInt()},${currentPrice.toInt()}",
                p1Day = currentPrice,
                p2Day = currentPrice,
                p3Day = currentPrice,
                p5Day = currentPrice,
                p7Day = currentPrice
            )
            repository.insertMandiPrice(price)
        }
    }

    // --- Farm Stock Register / Inventory Operations ---
    fun addFarmInventoryItem(
        itemName: String,
        category: String,
        quantity: Double,
        unit: String,
        minThreshold: Double,
        purchasePrice: Double,
        purchaseDate: String,
        expiryDate: String,
        expiryTimestamp: Long,
        storageLocation: String,
        companyOrBrand: String,
        notes: String
    ) {
        viewModelScope.launch {
            val item = com.example.data.local.FarmInventoryItem(
                itemName = itemName.trim(),
                category = category,
                quantity = quantity,
                unit = unit,
                minThresholdQuantity = minThreshold,
                purchasePrice = purchasePrice,
                purchaseDate = purchaseDate,
                expiryDate = expiryDate,
                expiryTimestamp = expiryTimestamp,
                storageLocation = storageLocation.trim(),
                companyOrBrand = companyOrBrand.trim(),
                notes = notes.trim()
            )
            repository.insertFarmInventoryItem(item)
        }
    }

    fun updateFarmInventoryItem(item: com.example.data.local.FarmInventoryItem) {
        viewModelScope.launch {
            repository.updateFarmInventoryItem(item)
        }
    }

    fun updateFarmInventoryQuantity(id: Long, newQuantity: Double) {
        viewModelScope.launch {
            val safeQuantity = if (newQuantity < 0.0) 0.0 else newQuantity
            repository.updateFarmInventoryQuantity(id, safeQuantity)
        }
    }

    fun deleteFarmInventoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteFarmInventoryItem(id)
        }
    }

    fun clearAllFarmInventory() {
        viewModelScope.launch {
            repository.clearAllFarmInventory()
        }
    }

    fun clearAllCropDiary() {
        viewModelScope.launch {
            repository.clearAllCropDiary()
        }
    }

    fun clearAllFarmLedger() {
        viewModelScope.launch {
            repository.clearAllFarmLedgerRecords()
        }
    }

    fun resetAllUserData() {
        viewModelScope.launch {
            repository.clearAllUserData()
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            val cleanName = name.trim()
            if (cleanName.isNotBlank()) {
                _userName.value = cleanName
                prefs.edit().putString("user_name", cleanName).apply()
            }
        }
    }

    // Factory to construct the ViewModel with Application context


    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AgriViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AgriViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
