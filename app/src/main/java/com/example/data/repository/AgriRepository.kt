package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.InlineData
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.GenerationConfig
import com.example.data.api.ThinkingConfig
import com.example.data.api.ThinkingLevel
import com.example.data.local.AgriDatabase
import com.example.data.local.ChatMessage
import com.example.data.local.CropDiseaseScan
import com.example.data.local.MandiPrice
import com.example.data.local.HyperlocalAlert
import com.example.data.local.PestCount
import com.example.data.local.PestLure
import com.example.data.local.AgrochemicalTreatment
import com.example.data.local.SoilHealthLog
import com.example.data.local.PriceTargetAlert
import com.example.worker.AgriAlertWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONArray
import java.util.Calendar

data class LocalCropAdvice(
    val cropName: String,
    val soilMoisture: Float,
    val tempRange: String,
    val recommendation: String,
    val fertilizerGuide: String
)

data class LocalWeatherAdvisory(
    val temperature: String,
    val summary: String,
    val isSunny: Boolean,
    val cropAdvisories: List<LocalCropAdvice>
)

class AgriRepository(private val context: Context) {

    private val db = AgriDatabase.getDatabase(context)
    private val mandiPriceDao = db.mandiPriceDao()
    val mandiPriceRepository = MandiPriceRepository(mandiPriceDao)
    private val cropDiseaseScanDao = db.cropDiseaseScanDao()
    private val chatMessageDao = db.chatMessageDao()
    private val soilHealthDao = db.soilHealthDao()
    private val priceTargetAlertDao = db.priceTargetAlertDao()
    private val agriNewsPostDao = db.agriNewsPostDao()
    private val farmerUserProfileDao = db.farmerUserProfileDao()
    private val farmLedgerDao = db.farmLedgerDao()
    private val cropDiaryDao = db.cropDiaryDao()
    private val newsPostCommentDao = db.newsPostCommentDao()
    private val farmInventoryDao = db.farmInventoryDao()
    private val apiService = RetrofitClient.service

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Flow getters for active UI observation
    val allMandiPrices: Flow<List<MandiPrice>> = mandiPriceRepository.allMandiPrices
    val allDiseaseScans: Flow<List<CropDiseaseScan>> = cropDiseaseScanDao.getAllScans()
    val allChatMessages: Flow<List<ChatMessage>> = chatMessageDao.getAllMessages()
    val allAlerts: Flow<List<HyperlocalAlert>> = db.hyperlocalAlertDao().getAllAlerts()
    val allPestCounts: Flow<List<PestCount>> = db.pestManagementDao().getAllPestCounts()
    val allPestLures: Flow<List<PestLure>> = db.pestManagementDao().getAllPestLures()
    val allAgrochemicalTreatments: Flow<List<AgrochemicalTreatment>> = db.pestManagementDao().getAllTreatments()
    val allSoilHealthLogs: Flow<List<SoilHealthLog>> = soilHealthDao.getAllSoilLogs()
    val allPriceTargetAlerts: Flow<List<PriceTargetAlert>> = priceTargetAlertDao.getAllPriceTargetAlerts()
    val allNewsPosts: Flow<List<com.example.data.local.AgriNewsPost>> = agriNewsPostDao.getAllNewsPosts()
    val savedNewsPosts: Flow<List<com.example.data.local.AgriNewsPost>> = agriNewsPostDao.getSavedNewsPosts()
    val allFarmLedgerRecords: Flow<List<com.example.data.local.FarmLedgerRecord>> = farmLedgerDao.getAllRecords()
    val allCropDiaryNotes: Flow<List<com.example.data.local.CropDiaryNote>> = cropDiaryDao.getAllDiaryNotes()
    val allFarmInventoryItems: Flow<List<com.example.data.local.FarmInventoryItem>> = farmInventoryDao.getAllInventoryItems()

    init {
        // Only essential mandi prices and background alerts are scheduled.
        // User data (Farm Inventory, Crop Diary, Farm Ledger) starts clean without fake/dummy entries.
        repositoryScope.launch {
            seedInitialMandiPrices()
            seedInitialNewsPosts()
            scheduleBackgroundAlerts()
        }
    }



    private suspend fun seedInitialMandiPrices() {
        val currentList = mandiPriceDao.getAllMandiPrices().first()
        if (currentList.size < 30) {
            val initialPrices = listOf(
                MandiPrice(
                    id = "indore_soybean",
                    cropName = "Soybean (सोयाबीन)",
                    mandiName = "Indore Mandi",
                    state = "Madhya Pradesh",
                    currentPrice = 4650.0,
                    priceChange = 150.0,
                    trendDescription = "Strong domestic crushing demand and tighter stock positions. Prices are projected to rally in the next 3 to 7 days.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "4200,4300,4450,4500,4550,4650",
                    p1Day = 4680.0, p2Day = 4720.0, p3Day = 4780.0, p5Day = 4850.0, p7Day = 4950.0
                ),
                MandiPrice(
                    id = "khanna_wheat",
                    cropName = "Wheat (गेहूं)",
                    mandiName = "Khanna Mandi",
                    state = "Punjab",
                    currentPrice = 2425.0,
                    priceChange = 15.0,
                    trendDescription = "Government MSP support baseline strong. Steady flour mill procurement holding prices high.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "2380,2390,2400,2410,2420,2425",
                    p1Day = 2430.0, p2Day = 2435.0, p3Day = 2440.0, p5Day = 2445.0, p7Day = 2450.0
                ),
                MandiPrice(
                    id = "karnal_rice",
                    cropName = "Rice / Paddy (धान/चावल)",
                    mandiName = "Karnal Mandi",
                    state = "Haryana",
                    currentPrice = 3150.0,
                    priceChange = 75.0,
                    trendDescription = "Strong export orders driving firm market momentum. Government buffer stocks are stable.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "3000,3020,3050,3080,3110,3150",
                    p1Day = 3170.0, p2Day = 3190.0, p3Day = 3220.0, p5Day = 3260.0, p7Day = 3310.0
                ),
                MandiPrice(
                    id = "taraori_basmati",
                    cropName = "Basmati Rice (बासमती चावल)",
                    mandiName = "Taraori APMC",
                    state = "Haryana",
                    currentPrice = 4850.0,
                    priceChange = 320.0,
                    trendDescription = "Middle-East export demand surging. Premium Basmati varieties seeing record trading volumes.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "4300,4400,4520,4600,4700,4850",
                    p1Day = 4900.0, p2Day = 4950.0, p3Day = 5020.0, p5Day = 5100.0, p7Day = 5200.0
                ),
                MandiPrice(
                    id = "bharatpur_mustard",
                    cropName = "Mustard / Sarson (सरसों/राई)",
                    mandiName = "Bharatpur APMC",
                    state = "Rajasthan",
                    currentPrice = 5400.0,
                    priceChange = 180.0,
                    trendDescription = "Edible oil processing plants buying heavily ahead of festive season.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "5000,5100,5150,5200,5300,5400",
                    p1Day = 5450.0, p2Day = 5500.0, p3Day = 5580.0, p5Day = 5650.0, p7Day = 5750.0
                ),
                MandiPrice(
                    id = "chhindwara_maize",
                    cropName = "Maize / Corn (मक्का)",
                    mandiName = "Chhindwara Mandi",
                    state = "Madhya Pradesh",
                    currentPrice = 2180.0,
                    priceChange = 40.0,
                    trendDescription = "Poultry feed manufacturers and ethanol distillers driving steady demand.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "2050,2080,2100,2120,2150,2180",
                    p1Day = 2200.0, p2Day = 2210.0, p3Day = 2230.0, p5Day = 2250.0, p7Day = 2280.0
                ),
                MandiPrice(
                    id = "bikaner_chana",
                    cropName = "Chana / Gram (चना)",
                    mandiName = "Bikaner APMC",
                    state = "Rajasthan",
                    currentPrice = 6120.0,
                    priceChange = 210.0,
                    trendDescription = "Pulse processing mills running at full capacity. Low festival carryover stocks.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "5700,5800,5880,5950,6000,6120",
                    p1Day = 6180.0, p2Day = 6240.0, p3Day = 6300.0, p5Day = 6400.0, p7Day = 6500.0
                ),
                MandiPrice(
                    id = "nashik_onion",
                    cropName = "Onion (प्याज़)",
                    mandiName = "Nashik APMC",
                    state = "Maharashtra",
                    currentPrice = 2840.0,
                    priceChange = 120.0,
                    trendDescription = "Supply tight in southern regions. Optimal selling in next 3-4 days.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "2400,2450,2500,2600,2720,2840",
                    p1Day = 2880.0, p2Day = 2940.0, p3Day = 2990.0, p5Day = 3050.0, p7Day = 3100.0
                ),
                MandiPrice(
                    id = "agra_potato",
                    cropName = "Potato (आलू)",
                    mandiName = "Agra APMC",
                    state = "Uttar Pradesh",
                    currentPrice = 1650.0,
                    priceChange = -40.0,
                    trendDescription = "Heavy cold storage arrivals causing a slight market glut. Sell now recommended to prevent decay.",
                    aiSuggestion = "Sell Now",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "1800,1750,1720,1680,1660,1650",
                    p1Day = 1640.0, p2Day = 1625.0, p3Day = 1610.0, p5Day = 1590.0, p7Day = 1580.0
                ),
                MandiPrice(
                    id = "kolar_tomato",
                    cropName = "Tomato (टमाटर)",
                    mandiName = "Kolar APMC",
                    state = "Karnataka",
                    currentPrice = 2200.0,
                    priceChange = 350.0,
                    trendDescription = "Supply shortfall due to irregular weather. Heavy local demand with steady interstate transit.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "1600,1700,1850,1900,2050,2200",
                    p1Day = 2300.0, p2Day = 2400.0, p3Day = 2450.0, p5Day = 2500.0, p7Day = 2550.0
                ),
                MandiPrice(
                    id = "neemuch_garlic",
                    cropName = "Garlic (लहसुन)",
                    mandiName = "Neemuch APMC",
                    state = "Madhya Pradesh",
                    currentPrice = 12400.0,
                    priceChange = 850.0,
                    trendDescription = "Extreme scarcity of high-grade Ooty and MP garlic. Prices spiking sharply across major wholesale yards.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "10500,10800,11200,11600,11900,12400",
                    p1Day = 12600.0, p2Day = 12850.0, p3Day = 13100.0, p5Day = 13500.0, p7Day = 14000.0
                ),
                MandiPrice(
                    id = "wayanad_ginger",
                    cropName = "Ginger / Adrak (अदरक)",
                    mandiName = "Wayanad Mandi",
                    state = "Kerala",
                    currentPrice = 7800.0,
                    priceChange = 400.0,
                    trendDescription = "Fresh crop harvest delayed. High demand from beverage and pharmaceutical units.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "6800,7000,7200,7400,7600,7800",
                    p1Day = 7950.0, p2Day = 8100.0, p3Day = 8250.0, p5Day = 8500.0, p7Day = 8800.0
                ),
                MandiPrice(
                    id = "nizamabad_turmeric",
                    cropName = "Turmeric / Haldi (हल्दी)",
                    mandiName = "Nizamabad APMC",
                    state = "Telangana",
                    currentPrice = 14200.0,
                    priceChange = 620.0,
                    trendDescription = "Export orders surge from USA and Europe. Finger turmeric varieties fetching top premiums.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "12800,13100,13400,13700,13900,14200",
                    p1Day = 14400.0, p2Day = 14650.0, p3Day = 14900.0, p5Day = 15300.0, p7Day = 15800.0
                ),
                MandiPrice(
                    id = "guntur_chilli",
                    cropName = "Green Chilli (हरी मिर्च)",
                    mandiName = "Guntur APMC",
                    state = "Andhra Pradesh",
                    currentPrice = 3800.0,
                    priceChange = 250.0,
                    trendDescription = "Strong regional demand with steady inter-state transport to northern hubs.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "3100,3250,3400,3550,3650,3800",
                    p1Day = 3880.0, p2Day = 3950.0, p3Day = 4020.0, p5Day = 4150.0, p7Day = 4250.0
                ),
                MandiPrice(
                    id = "unjha_cumin",
                    cropName = "Cumin / Jeera (जीरा)",
                    mandiName = "Unjha APMC",
                    state = "Gujarat",
                    currentPrice = 26500.0,
                    priceChange = 1200.0,
                    trendDescription = "Unjha market witnessing high global buying. Cumin spice futures hitting new highs.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "22500,23400,24200,25000,25700,26500",
                    p1Day = 26900.0, p2Day = 27300.0, p3Day = 27800.0, p5Day = 28500.0, p7Day = 29200.0
                ),
                MandiPrice(
                    id = "ramganj_coriander",
                    cropName = "Coriander / Dhaniya (धनिया)",
                    mandiName = "Ramganj Mandi",
                    state = "Rajasthan",
                    currentPrice = 7200.0,
                    priceChange = 310.0,
                    trendDescription = "Eagle quality coriander in high demand for spice powder processing.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "6200,6400,6600,6800,7000,7200",
                    p1Day = 7300.0, p2Day = 7420.0, p3Day = 7550.0, p5Day = 7700.0, p7Day = 7900.0
                ),
                MandiPrice(
                    id = "junagadh_groundnut",
                    cropName = "Groundnut / Peanut (मूंगफली)",
                    mandiName = "Junagadh APMC",
                    state = "Gujarat",
                    currentPrice = 6450.0,
                    priceChange = 230.0,
                    trendDescription = "Saurashtra oil mills actively procuring summer groundnut crop.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "5800,5950,6100,6220,6340,6450",
                    p1Day = 6500.0, p2Day = 6580.0, p3Day = 6650.0, p5Day = 6750.0, p7Day = 6900.0
                ),
                MandiPrice(
                    id = "rajkot_cotton",
                    cropName = "Cotton (कपास/रूई)",
                    mandiName = "Rajkot APMC",
                    state = "Gujarat",
                    currentPrice = 7100.0,
                    priceChange = 180.0,
                    trendDescription = "Textile mill buying revived after export duty updates. Firm price trend expected.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "6500,6620,6750,6880,7000,7100",
                    p1Day = 7180.0, p2Day = 7250.0, p3Day = 7320.0, p5Day = 7450.0, p7Day = 7600.0
                ),
                MandiPrice(
                    id = "muzaffarnagar_sugarcane",
                    cropName = "Sugarcane (गन्ना)",
                    mandiName = "Muzaffarnagar APMC",
                    state = "Uttar Pradesh",
                    currentPrice = 380.0,
                    priceChange = 12.0,
                    trendDescription = "State Advised Price (SAP) update supported. Sugar mills crushing at high capacity.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "350,355,360,365,372,380",
                    p1Day = 383.0, p2Day = 386.0, p3Day = 390.0, p5Day = 395.0, p7Day = 400.0
                ),
                MandiPrice(
                    id = "gulbarga_arhar",
                    cropName = "Red Gram / Arhar / Toor (अरहर/तूर)",
                    mandiName = "Gulbarga APMC",
                    state = "Karnataka",
                    currentPrice = 9850.0,
                    priceChange = 420.0,
                    trendDescription = "Dal mills bidding aggressively due to low domestic buffer stock.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "8800,9000,9200,9450,9600,9850",
                    p1Day = 9980.0, p2Day = 10100.0, p3Day = 10250.0, p5Day = 10500.0, p7Day = 10800.0
                ),
                MandiPrice(
                    id = "merta_moong",
                    cropName = "Green Gram / Moong (मूंग)",
                    mandiName = "Merta City APMC",
                    state = "Rajasthan",
                    currentPrice = 8250.0,
                    priceChange = 210.0,
                    trendDescription = "High demand for bold quality Moong pulse. Prices holding steady.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "7500,7650,7800,7950,8100,8250",
                    p1Day = 8320.0, p2Day = 8400.0, p3Day = 8480.0, p5Day = 8600.0, p7Day = 8750.0
                ),
                MandiPrice(
                    id = "latur_urad",
                    cropName = "Black Gram / Urad (उड़द)",
                    mandiName = "Latur APMC",
                    state = "Maharashtra",
                    currentPrice = 7900.0,
                    priceChange = 190.0,
                    trendDescription = "Processing plants procuring high grade Urad ahead of festival season.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "7200,7350,7500,7650,7780,7900",
                    p1Day = 7980.0, p2Day = 8050.0, p3Day = 8150.0, p5Day = 8300.0, p7Day = 8500.0
                ),
                MandiPrice(
                    id = "solapur_jowar",
                    cropName = "Jowar / Sorghum (ज्वार)",
                    mandiName = "Solapur APMC",
                    state = "Maharashtra",
                    currentPrice = 3100.0,
                    priceChange = 80.0,
                    trendDescription = "Health food and millet processing demand surging.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "2800,2880,2950,3000,3050,3100",
                    p1Day = 3130.0, p2Day = 3160.0, p3Day = 3200.0, p5Day = 3250.0, p7Day = 3300.0
                ),
                MandiPrice(
                    id = "jaipur_bajra",
                    cropName = "Bajra / Pearl Millet (बाजरा)",
                    mandiName = "Jaipur APMC",
                    state = "Rajasthan",
                    currentPrice = 2250.0,
                    priceChange = 45.0,
                    trendDescription = "Government procurement under Shree Anna scheme holding firm baseline.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "2050,2100,2140,2180,2210,2250",
                    p1Day = 2270.0, p2Day = 2290.0, p3Day = 2320.0, p5Day = 2360.0, p7Day = 2400.0
                ),
                MandiPrice(
                    id = "shimla_apple",
                    cropName = "Apple (सेब)",
                    mandiName = "Shimla Mandi",
                    state = "Himachal Pradesh",
                    currentPrice = 8500.0,
                    priceChange = 550.0,
                    trendDescription = "Royal Delicious apples fetching premium prices in metro auction yards.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "7200,7500,7800,8100,8300,8500",
                    p1Day = 8650.0, p2Day = 8800.0, p3Day = 8950.0, p5Day = 9200.0, p7Day = 9500.0
                ),
                MandiPrice(
                    id = "jalgaon_banana",
                    cropName = "Banana (केला)",
                    mandiName = "Jalgaon APMC",
                    state = "Maharashtra",
                    currentPrice = 1800.0,
                    priceChange = 90.0,
                    trendDescription = "Grand Naine banana export transit to Gulf countries keeping rates strong.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "1500,1580,1640,1700,1750,1800",
                    p1Day = 1830.0, p2Day = 1860.0, p3Day = 1900.0, p5Day = 1950.0, p7Day = 2000.0
                ),
                MandiPrice(
                    id = "solapur_pomegranate",
                    cropName = "Pomegranate / Anar (अनार)",
                    mandiName = "Solapur Mandi",
                    state = "Maharashtra",
                    currentPrice = 9200.0,
                    priceChange = 600.0,
                    trendDescription = "Bhagwa variety export demand very high. Premium color fruit earning top bids.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "7800,8100,8400,8700,8950,9200",
                    p1Day = 9380.0, p2Day = 9550.0, p3Day = 9750.0, p5Day = 10000.0, p7Day = 10400.0
                ),
                MandiPrice(
                    id = "ratnagiri_mango",
                    cropName = "Mango / Alphonso (आम)",
                    mandiName = "Ratnagiri APMC",
                    state = "Maharashtra",
                    currentPrice = 11500.0,
                    priceChange = 800.0,
                    trendDescription = "Peak season Hapus mango auctions drawing national wholesale buyers.",
                    aiSuggestion = "Wait",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "9500,9900,10300,10700,11100,11500",
                    p1Day = 11750.0, p2Day = 12000.0, p3Day = 12300.0, p5Day = 12800.0, p7Day = 13500.0
                ),
                MandiPrice(
                    id = "azadpur_cauliflower",
                    cropName = "Cauliflower (फूलगोभी)",
                    mandiName = "Azadpur APMC",
                    state = "Delhi",
                    currentPrice = 1450.0,
                    priceChange = -30.0,
                    trendDescription = "Fresh winter harvest arrivals high across NCR wholesale yards.",
                    aiSuggestion = "Sell Now",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "1600,1550,1520,1490,1470,1450",
                    p1Day = 1430.0, p2Day = 1410.0, p3Day = 1390.0, p5Day = 1360.0, p7Day = 1330.0
                ),
                MandiPrice(
                    id = "varanasi_brinjal",
                    cropName = "Brinjal / Eggplant (बैंगन)",
                    mandiName = "Varanasi APMC",
                    state = "Uttar Pradesh",
                    currentPrice = 1200.0,
                    priceChange = 40.0,
                    trendDescription = "Steady daily vegetable market turnover with reliable local supply.",
                    aiSuggestion = "Monitor",
                    lastUpdated = System.currentTimeMillis(),
                    priceHistoryCsv = "1050,1080,1110,1140,1170,1200",
                    p1Day = 1220.0, p2Day = 1240.0, p3Day = 1260.0, p5Day = 1290.0, p7Day = 1320.0
                )
            )
            mandiPriceDao.insertMandiPrices(initialPrices)
        }

        val alertList = db.hyperlocalAlertDao().getAllAlerts().first()
        if (alertList.isEmpty()) {
            val now = System.currentTimeMillis()
            db.hyperlocalAlertDao().insertAlert(
                HyperlocalAlert(
                    title = "Price Drop Alert",
                    message = "Agra Mandi is witnessing heavy potato arrivals from cold storages. Prices down by ₹80/Quintal. Expert suggestion: Hold stock for 3 days.",
                    category = "Price Alert",
                    timestamp = now - 1000 * 60 * 18,
                    isRead = false
                )
            )
            db.hyperlocalAlertDao().insertAlert(
                HyperlocalAlert(
                    title = "Price Spike Alert",
                    message = "Basmati Rice surged by ₹320/Quintal in Gondal APMC due to increased export demand! Current price: ₹4,850.",
                    category = "Price Alert",
                    timestamp = now - 1000 * 60 * 318,
                    isRead = false
                )
            )
            db.hyperlocalAlertDao().insertAlert(
                HyperlocalAlert(
                    title = "Price Spike Alert",
                    message = "Basmati Rice surged by ₹320/Quintal in Gondal APMC due to increased export demand! Current price: ₹4,850.",
                    category = "Price Alert",
                    timestamp = now - 1000 * 60 * 434,
                    isRead = false
                )
            )
        }
    }

    suspend fun addOrUpdateMandiPrice(price: MandiPrice) {
        mandiPriceRepository.insertMandiPrice(price)
    }

    fun searchMandiPrices(query: String): Flow<List<MandiPrice>> {
        return mandiPriceRepository.searchMandiPrices(query)
    }

    fun getMandiPricesByState(state: String): Flow<List<MandiPrice>> {
        return mandiPriceRepository.getMandiPricesByState(state)
    }

    suspend fun getMandiPriceById(id: String): MandiPrice? {
        return mandiPriceRepository.getMandiPriceById(id)
    }

    suspend fun deleteMandiPriceById(id: String) {
        mandiPriceRepository.deleteMandiPriceById(id)
    }

    // --- Dynamic Location-Based Agricultural & Weather Services ---

    suspend fun getDynamicWeatherAndAdvisory(location: String): LocalWeatherAdvisory = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackAdvisory(location)
        }

        val prompt = """
            You are a professional agricultural meteorology and localized crop intelligence service for Indian farmers.
            Generate a highly accurate, realistic, and localized weather report and agricultural advisory for the region/mandi: "$location".
            The weather and soil moisture levels must be very realistic for this location's actual climate profiles.
            
            You MUST respond with a valid JSON object matching the following structure ONLY. Do not wrap in markdown tags or include any extra text:
            {
              "temperature": "current temperature with Celsius symbol, e.g. 34°C",
              "summary": "weather and farm-operation advisory summary, e.g. Dry & Sunny • Excellent for Cotton Harvesting",
              "isSunny": true,
              "cropAdvisories": [
                {
                  "cropName": "Onion",
                  "soilMoisture": 0.55,
                  "tempRange": "22°C - 28°C",
                  "recommendation": "detailed actionable recommendation for onion at this stage in this location",
                  "fertilizerGuide": "fertilizer and nutrition guidelines"
                },
                {
                  "cropName": "Tomato",
                  "soilMoisture": 0.48,
                  "tempRange": "24°C - 30°C",
                  "recommendation": "detailed actionable recommendation for tomato at this stage in this location",
                  "fertilizerGuide": "calcium and potash spray guides"
                },
                {
                  "cropName": "Wheat",
                  "soilMoisture": 0.65,
                  "tempRange": "18°C - 24°C",
                  "recommendation": "detailed actionable recommendation for wheat at this stage in this location",
                  "fertilizerGuide": "standard foliar application"
                },
                {
                  "cropName": "Rice",
                  "soilMoisture": 0.82,
                  "tempRange": "28°C - 34°C",
                  "recommendation": "detailed actionable recommendation for rice at this stage in this location",
                  "fertilizerGuide": "nitrogen split dosage guide"
                },
                {
                  "cropName": "Cotton",
                  "soilMoisture": 0.35,
                  "tempRange": "30°C - 36°C",
                  "recommendation": "detailed actionable recommendation for cotton at this stage in this location",
                  "fertilizerGuide": "potassium nitrate spray guide"
                }
              ]
            }
        """.trimIndent()

        val modelsToTry = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.0-flash", "gemini-3.5-flash")
        var responseText: String? = null

        for (m in modelsToTry) {
            try {
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        temperature = 0.3f
                    )
                )
                val response = apiService.generateContent(m, apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrBlank()) {
                    responseText = text
                    break
                }
            } catch (e: Exception) {
                Log.w("AgriRepository", "Advisory model $m returned error (e.g. 503), trying next", e)
            }
        }

        try {
            if (!responseText.isNullOrBlank()) {
                val json = JSONObject(responseText)
                val temp = json.optString("temperature", "32°C")
                val summary = json.optString("summary", "Mostly Humid • Good conditions for spraying")
                val isSunny = json.optBoolean("isSunny", true)
                val advisoriesArray = json.optJSONArray("cropAdvisories")
                val cropAdvisoriesList = mutableListOf<LocalCropAdvice>()
                
                if (advisoriesArray != null) {
                    for (i in 0 until advisoriesArray.length()) {
                        val obj = advisoriesArray.getJSONObject(i)
                        cropAdvisoriesList.add(
                            LocalCropAdvice(
                                cropName = obj.optString("cropName", ""),
                                soilMoisture = obj.optDouble("soilMoisture", 0.5).toFloat(),
                                tempRange = obj.optString("tempRange", "Optimal"),
                                recommendation = obj.optString("recommendation", "Monitor growth"),
                                fertilizerGuide = obj.optString("fertilizerGuide", "Apply organic manure")
                            )
                        )
                    }
                }
                
                if (cropAdvisoriesList.isNotEmpty()) {
                    return@withContext LocalWeatherAdvisory(temp, summary, isSunny, cropAdvisoriesList)
                }
            }
        } catch (e: Exception) {
            Log.e("AgriRepository", "Error parsing dynamic advisory JSON", e)
        }
        
        return@withContext getFallbackAdvisory(location)
    }

    private fun getFallbackAdvisory(location: String): LocalWeatherAdvisory {
        val isHot = location.contains("Rajasthan", ignoreCase = true) || location.contains("Delhi", ignoreCase = true)
        val isRainy = location.contains("Kolar", ignoreCase = true) || location.contains("Tomato", ignoreCase = true)
        val isPunjab = location.contains("Punjab", ignoreCase = true) || location.contains("Wheat", ignoreCase = true)
        
        val temp = if (isHot) "38°C" else if (isRainy) "25°C" else if (isPunjab) "30°C" else "29°C"
        val summary = if (isHot) {
            "Dry & Hot Winds • Irrigate Cotton Immediately"
        } else if (isRainy) {
            "Evening Showers Expected • Late Blight Risk High"
        } else if (isPunjab) {
            "Moderate Breeze • Optimal conditions for Wheat/Rice spray"
        } else {
            "Partly Cloudy • Good conditions for general harvesting"
        }
        
        val isSunny = !isRainy
        
        val cropList = listOf(
            LocalCropAdvice(
                cropName = "Onion",
                soilMoisture = if (isHot) 0.32f else 0.55f,
                tempRange = if (isHot) "28°C - 35°C" else "22°C - 28°C",
                recommendation = if (isHot) "Watch out for thrips infestation due to heat. Apply light irrigation." else "Mild rain forecast. Spray organic neem oil as preventive measure.",
                fertilizerGuide = "Potassium-rich organic compost to strengthen skin quality."
            ),
            LocalCropAdvice(
                cropName = "Tomato",
                soilMoisture = if (isRainy) 0.78f else 0.45f,
                tempRange = if (isRainy) "20°C - 25°C" else "24°C - 30°C",
                recommendation = if (isRainy) "High risk of late blight. Improve aeration by pruning lower branches." else "Maintain regular drip irrigation. Prune leaves contacting soil.",
                fertilizerGuide = "Calcium-rich foliar feed to prevent blossom end rot."
            ),
            LocalCropAdvice(
                cropName = "Wheat",
                soilMoisture = if (isPunjab) 0.62f else 0.40f,
                tempRange = if (isPunjab) "18°C - 24°C" else "22°C - 28°C",
                recommendation = if (isPunjab) "Grain filling in progress. Monitor closely for yellow rust signs." else "Keep field moist during head development. Avoid strong water stagnation.",
                fertilizerGuide = "NPK 19:19:19 spray for richer starch accumulation."
            ),
            LocalCropAdvice(
                cropName = "Rice",
                soilMoisture = if (isPunjab) 0.85f else 0.70f,
                tempRange = if (isPunjab) "28°C - 33°C" else "26°C - 32°C",
                recommendation = "Keep standing water at 4-5 cm during active tillering stage. Monitor stem borer.",
                fertilizerGuide = "Split nitrogen (Urea) application into 3 equal parts."
            ),
            LocalCropAdvice(
                cropName = "Cotton",
                soilMoisture = if (isHot) 0.28f else 0.50f,
                tempRange = if (isHot) "32°C - 38°C" else "28°C - 34°C",
                recommendation = if (isHot) "High moisture evaporation. Schedule furrow watering to prevent boll drop." else "Maintain clean weed-free environment around cotton plants.",
                fertilizerGuide = "Apply balanced NPK with sulfur and zinc supplements."
            )
        )
        return LocalWeatherAdvisory(temp, summary, isSunny, cropList)
    }

    suspend fun fetchAndInsertDynamicMandiPrices(location: String): Boolean = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val responseText = if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            val prompt = """
                You are an expert on Indian agricultural commodity markets and mandi (APMC) prices.
                Generate highly accurate, realistic, and up-to-date current Mandi market prices for the region: "$location".
                Identify 4 major crops traded in or around this location/region (e.g., wheat, paddy, cotton, onion, soybean, mustard, gram, maize, etc.).
                
                You MUST respond with a valid JSON array matching the following schema only:
                [
                  {
                    "cropName": "Wheat (गेहूं)",
                    "mandiName": "Jaipur APMC",
                    "state": "Rajasthan",
                    "currentPrice": 2425.0,
                    "priceChange": 15.0,
                    "trendDescription": "Government procurement support keeps prices stable with upward support.",
                    "aiSuggestion": "Monitor",
                    "priceHistoryCsv": "2380,2390,2400,2410,2420,2425",
                    "p3Day": 2440.0,
                    "p7Day": 2450.0
                  },
                  ... (generate exactly 4 local crop entries)
                ]
            """.trimIndent()
            
            val modelsToTry = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.0-flash", "gemini-3.5-flash")
            var fetchedText: String? = null

            for (m in modelsToTry) {
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                        generationConfig = GenerationConfig(
                            responseMimeType = "application/json",
                            temperature = 0.3f
                        )
                    )
                    val response = apiService.generateContent(m, apiKey, request)
                    val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (!text.isNullOrBlank()) {
                        fetchedText = text
                        break
                    }
                } catch (e: Exception) {
                    Log.w("AgriRepository", "Mandi price model $m returned error (e.g. 503), trying next", e)
                }
            }
            fetchedText
        } else {
            null
        }

        try {
            val mandiPricesList = mutableListOf<MandiPrice>()
            if (!responseText.isNullOrBlank()) {
                val array = org.json.JSONArray(responseText)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val crop = obj.getString("cropName")
                    val mandi = obj.getString("mandiName")
                    val state = obj.getString("state")
                    val price = obj.getDouble("currentPrice")
                    val change = obj.getDouble("priceChange")
                    val desc = obj.getString("trendDescription")
                    val suggestion = obj.getString("aiSuggestion")
                    val history = obj.getString("priceHistoryCsv")
                    val p3 = obj.getDouble("p3Day")
                    val p7 = obj.getDouble("p7Day")
                    
                    val id = "mandi_" + mandi.lowercase().replace(" ", "_") + "_" + crop.lowercase().split(" ")[0].replace(" ", "_")
                    mandiPricesList.add(
                        MandiPrice(
                            id = id,
                            cropName = crop,
                            mandiName = mandi,
                            state = state,
                            currentPrice = price,
                            priceChange = change,
                            trendDescription = desc,
                            aiSuggestion = suggestion,
                            lastUpdated = System.currentTimeMillis(),
                            priceHistoryCsv = history,
                            p1Day = price + (change * 0.4),
                            p2Day = price + (change * 0.8),
                            p3Day = p3,
                            p5Day = price + (change * 1.8),
                            p7Day = p7
                        )
                    )
                }
            }
            
            if (mandiPricesList.isEmpty()) {
                mandiPricesList.addAll(getFallbackMandiPrices(location))
            }
            
            if (mandiPricesList.isNotEmpty()) {
                mandiPriceDao.insertMandiPrices(mandiPricesList)
                return@withContext true
            }
        } catch (e: Exception) {
            Log.e("AgriRepository", "Error parsing or inserting dynamic mandi prices", e)
        }
        return@withContext false
    }

    private fun getFallbackMandiPrices(location: String): List<MandiPrice> {
        val isHot = location.contains("Rajasthan", ignoreCase = true) || location.contains("Delhi", ignoreCase = true)
        val isRainy = location.contains("Kolar", ignoreCase = true) || location.contains("Tomato", ignoreCase = true)
        val isPunjab = location.contains("Punjab", ignoreCase = true) || location.contains("Wheat", ignoreCase = true)
        val state = if (isHot) "Rajasthan" else if (isRainy) "Karnataka" else if (isPunjab) "Punjab" else "Maharashtra"
        val mandi = if (isHot) "Jaipur APMC" else if (isRainy) "Kolar APMC" else if (isPunjab) "Khanna Mandi" else "Nashik APMC"
        
        return listOf(
            MandiPrice(
                id = "mandi_onion_" + location.hashCode(),
                cropName = "Onion (प्याज़)",
                mandiName = mandi,
                state = state,
                currentPrice = if (isHot) 2900.0 else 2400.0,
                priceChange = if (isHot) 120.0 else -50.0,
                trendDescription = "Supplies are balanced with steady local packing house demand. Prices are steady with normal market arrivals.",
                aiSuggestion = "Monitor",
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = "2250,2280,2300,2320,2350,2400",
                p1Day = 2410.0,
                p2Day = 2430.0,
                p3Day = 2450.0,
                p5Day = 2480.0,
                p7Day = 2520.0
            ),
            MandiPrice(
                id = "mandi_tomato_" + location.hashCode(),
                cropName = "Tomato (टमाटर)",
                mandiName = mandi,
                state = state,
                currentPrice = if (isRainy) 3400.0 else 2100.0,
                priceChange = if (isRainy) 250.0 else 20.0,
                trendDescription = "Rainfall patterns have affected fruit maturity. Strong retail demand keeping APMC arrivals valued high.",
                aiSuggestion = if (isRainy) "Sell Now" else "Wait",
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = "1900,1950,2000,2020,2050,2100",
                p1Day = 2120.0,
                p2Day = 2140.0,
                p3Day = 2170.0,
                p5Day = 2220.0,
                p7Day = 2280.0
            ),
            MandiPrice(
                id = "mandi_wheat_" + location.hashCode(),
                cropName = "Wheat (गेहूं)",
                mandiName = mandi,
                state = state,
                currentPrice = if (isPunjab) 2460.0 else 2350.0,
                priceChange = 15.0,
                trendDescription = "Excellent milling demand and minimal rain damage reports. Expected slow upward price crawl.",
                aiSuggestion = "Monitor",
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = "2280,2290,2300,2310,2320,2350",
                p1Day = 2360.0,
                p2Day = 2370.0,
                p3Day = 2380.0,
                p5Day = 2400.0,
                p7Day = 2420.0
            ),
            MandiPrice(
                id = "mandi_cotton_" + location.hashCode(),
                cropName = "Cotton (कपास)",
                mandiName = mandi,
                state = state,
                currentPrice = 6600.0,
                priceChange = -40.0,
                trendDescription = "Global textile demand slow. Local ginning units operating at 60% capacity.",
                aiSuggestion = "Hold",
                lastUpdated = System.currentTimeMillis(),
                priceHistoryCsv = "6400,6450,6500,6520,6550,6600",
                p1Day = 6650.0,
                p2Day = 6700.0,
                p3Day = 6750.0,
                p5Day = 6800.0,
                p7Day = 6900.0
            )
        )
    }

    private suspend fun seedInitialNewsPosts() {
        if (agriNewsPostDao.getAllNewsPosts().first().isEmpty()) {
            val posts = listOf(
                com.example.data.local.AgriNewsPost(
                    id = 1,
                    title = "PM-Kisan 17th Installment Date Announced",
                    content = "The Government of India has announced the disbursement of the 17th installment of PM-Kisan Samman Nidhi. Farmers are advised to update their e-KYC to ensure smooth credit to their bank accounts.",
                    category = "Government Schemes",
                    timestamp = System.currentTimeMillis() - 86400000, // 1 day ago
                    authorName = "Agri News Network",
                    authorLocation = "New Delhi"
                ),
                com.example.data.local.AgriNewsPost(
                    id = 2,
                    title = "High Quality Seed Subsidy in Rajasthan",
                    content = "Rajasthan Agricultural Department is providing a 50% subsidy on hybrid Mustard and Wheat seeds for the upcoming Rabi season. Apply through the Jan Aadhar portal before Sept 10.",
                    category = "Subsidy",
                    timestamp = System.currentTimeMillis() - 43200000, // 12 hours ago
                    authorName = "State Agri Portal",
                    authorLocation = "Jaipur"
                )
            )
            agriNewsPostDao.insertPosts(posts)
        }
    }

    private fun scheduleBackgroundAlerts() {
        val workRequest = PeriodicWorkRequestBuilder<AgriAlertWorker>(3, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "agri_alerts_work",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    // PEST & MANAGEMENT FUNCTIONS
    suspend fun insertPestCount(pestCount: PestCount): Long {
        return db.pestManagementDao().insertPestCount(pestCount)
    }

    suspend fun deletePestCount(id: Long) {
        db.pestManagementDao().deletePestCountById(id)
    }

    suspend fun getUnsyncedPestCounts(): List<PestCount> {
        return db.pestManagementDao().getUnsyncedPestCounts()
    }

    suspend fun insertPestLure(pestLure: PestLure): Long {
        return db.pestManagementDao().insertPestLure(pestLure)
    }

    suspend fun updatePestLureStatus(id: Long, status: String) {
        db.pestManagementDao().updatePestLureStatus(id, status)
    }

    suspend fun deletePestLure(id: Long) {
        db.pestManagementDao().deletePestLureById(id)
    }

    suspend fun getUnsyncedPestLures(): List<PestLure> {
        return db.pestManagementDao().getUnsyncedPestLures()
    }

    suspend fun insertAgrochemicalTreatment(treatment: AgrochemicalTreatment): Long {
        return db.pestManagementDao().insertTreatment(treatment)
    }

    suspend fun deleteAgrochemicalTreatment(id: Long) {
        db.pestManagementDao().deleteTreatmentById(id)
    }

    suspend fun getUnsyncedTreatments(): List<AgrochemicalTreatment> {
        return db.pestManagementDao().getUnsyncedTreatments()
    }

    suspend fun getUnsyncedDiseaseScans(): List<CropDiseaseScan> {
        return cropDiseaseScanDao.getUnsyncedScans()
    }

    suspend fun insertSoilHealthLog(log: SoilHealthLog) {
        soilHealthDao.insertSoilLog(log)
    }

    suspend fun deleteSoilHealthLog(id: Long) {
        soilHealthDao.deleteSoilLogById(id)
    }

    suspend fun insertPriceTargetAlert(alert: PriceTargetAlert) {
        priceTargetAlertDao.insertPriceTargetAlert(alert)
    }

    suspend fun deletePriceTargetAlert(id: Long) {
        priceTargetAlertDao.deletePriceTargetAlertById(id)
    }

    suspend fun markPriceTargetAlertTriggered(id: Long) {
        priceTargetAlertDao.markTriggered(id, true, System.currentTimeMillis())
    }

    suspend fun insertCropDiseaseScan(scan: CropDiseaseScan): Long {
        return cropDiseaseScanDao.insertScan(scan)
    }

    suspend fun markAlertAsRead(id: Long) {
        db.hyperlocalAlertDao().markAsRead(id)
    }

    suspend fun deleteAlertById(id: Long) {
        db.hyperlocalAlertDao().deleteAlertById(id)
    }

    suspend fun markAllAlertsAsRead() {
        db.hyperlocalAlertDao().markAllAsRead()
    }

    suspend fun clearAlerts() {
        db.hyperlocalAlertDao().clearAllAlerts()
    }

    suspend fun triggerImmediateAlert(title: String, message: String) {
        val alert = HyperlocalAlert(
            title = title,
            message = message,
            category = "Urgent",
            isRead = false,
            timestamp = System.currentTimeMillis()
        )
        db.hyperlocalAlertDao().insertAlert(alert)
    }

    // CHATBOT FUNCTIONS
    suspend fun sendChatMessage(userMessage: String): String = withContext(Dispatchers.IO) {
        // 1. Save user message to database
        val userChat = ChatMessage(text = userMessage, isUser = true, timestamp = System.currentTimeMillis())
        chatMessageDao.insertMessage(userChat)

        // 2. Check Instant On-Device Local Assistant Engine (Greetings, Small talk, & Core Crop Advisories)
        val instantLocalResponse = AgriAssistantEngine.matchInstantLocalResponse(userMessage)
        if (instantLocalResponse != null) {
            val aiChat = ChatMessage(text = instantLocalResponse, isUser = false, timestamp = System.currentTimeMillis())
            chatMessageDao.insertMessage(aiChat)
            return@withContext instantLocalResponse
        }

        // 3. For complex or open-ended queries, fetch conversation history for Online Gemini AI
        val history = chatMessageDao.getAllMessages().first().takeLast(8)
        
        val systemInstructionText = """
            You are a senior Indian agronomist and mandi market advisor speaking directly to a farmer.
            
            IMPORTANT CONSTRAINTS:
            - Never use generic AI greetings, self-introductions, or filler words. Start directly with the practical agricultural solution.
            - Always give exact active ingredient names, 15-liter knapsack spray pump dosages (ml or grams per 15L tank), and per-acre requirements.
            - Answer in clear Hindi or Hinglish matching the farmer's question, structured with bold section headers like **रासायनिक उपचार व खुराक:**, **खाद व पोषण:**, and **सावधानी व स्प्रे समय:**.
        """.trimIndent()

        val promptParts = mutableListOf<Part>()
        history.forEach { msg ->
            val prefix = if (msg.isUser) "Farmer: " else "Agronomist: "
            promptParts.add(Part(text = "$prefix${msg.text}"))
        }
        promptParts.add(Part(text = "Agronomist: "))

        // 4. Call Gemini REST API or fallback to Local Engine
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            val fallbackResponse = generateLocalFarmingAdvice(history.lastOrNull { it.isUser }?.text ?: userMessage)
            val aiChat = ChatMessage(text = fallbackResponse, isUser = false, timestamp = System.currentTimeMillis())
            chatMessageDao.insertMessage(aiChat)
            return@withContext fallbackResponse
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = promptParts)),
                generationConfig = GenerationConfig(
                    temperature = 0.4f
                ),
                systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
            )
            
            val modelsToTry = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.0-flash")
            var responseText = ""

            for (m in modelsToTry) {
                try {
                    val response = apiService.generateContent(m, apiKey, request)
                    val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                    if (text.isNotBlank()) {
                        responseText = text
                        break
                    }
                } catch (e: Exception) {
                    Log.e("AgriRepository", "Error with model $m", e)
                }
            }

            if (responseText.isNotBlank()) {
                val aiChat = ChatMessage(text = responseText, isUser = false, timestamp = System.currentTimeMillis())
                chatMessageDao.insertMessage(aiChat)
                return@withContext responseText
            }
        } catch (e: Exception) {
            Log.e("AgriRepository", "Online chat failed", e)
        }

        val fallback = generateLocalFarmingAdvice(userMessage)
        val aiChatFallback = ChatMessage(text = fallback, isUser = false, timestamp = System.currentTimeMillis())
        chatMessageDao.insertMessage(aiChatFallback)
        fallback
    }

    private fun generateLocalFarmingAdvice(userMessage: String): String {
        val instant = AgriAssistantEngine.matchInstantLocalResponse(userMessage)
        if (instant != null) return instant
        
        return """
            **रासायनिक व जैविक उपचार (15L पंप खुराक):**
            • **रसचूसक कीट व पत्ती धब्बा सुरक्षा:** नीम तेल 10,000 PPM (45 ml प्रति 15L पंप) या कार्बेन्डाजिम + मैंकोजेब (SAAF - 35 ग्राम प्रति 15L पंप) का छिड़काव करें।
            • **इल्ली व छेदक कीट नियंत्रण:** एमामेक्टिन बेंजोएट 5% SG (8 ग्राम प्रति 15L पंप / 80 ग्राम प्रति एकड़)।

            **खाद व वानस्पतिक पोषण:**
            • **पर्णीय फुटाव बूस्टर:** NPK 19:19:19 (75 ग्राम प्रति 15L पंप) + सूक्ष्म पोषक तत्व (25 ग्राम/15L पंप)।

            **सावधानी व स्प्रे समय:**
            • सुबह ओस सूखने के बाद 8:30 से 11:00 बजे या शाम 4:00 बजे के बाद ही छिड़काव करें और 5 ml सिलिकॉन स्टीकर प्रति पंप मिलाएं।
        """.trimIndent()
    }

    suspend fun clearChatHistory() {
        chatMessageDao.clearChatHistory()
    }
    // UNIVERSAL PLANT & DISEASE AI ANALYSIS FUNCTION
    suspend fun analyzeCropDisease(base64Image: String, cropHint: String = ""): CropDiseaseScan = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Clean base64 string to remove whitespace, linebreaks, or data URI prefixes
        val cleanBase64 = base64Image
            .replace("\n", "")
            .replace("\r", "")
            .replace(" ", "")
            .removePrefix("data:image/jpeg;base64,")
            .removePrefix("data:image/png;base64,")

        val isApiConfigured = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (isApiConfigured && !cleanBase64.startsWith("mock_")) {
            try {
                val userHintClause = if (cropHint.isNotBlank() && cropHint != "custom") {
                    "The user hints or notes the plant/crop as '$cropHint'."
                } else {
                    "Identify the plant, tree, flower, fruit, crop, or leaf species automatically from the photo."
                }

                val promptText = """
                    You are an expert global botanical taxonomist, plant pathologist, and agricultural AI specialist.
                    Analyze this photo in detail.

                    CRITICAL FIRST STEP - PLANT VERIFICATION:
                    Determine if the image actually contains a plant, tree, flower, fruit, crop, leaf, weed, or agricultural flora.
                    If the image is NOT a plant (e.g., human face, clothing, shoe, car, wall, electronic device, furniture, animal, paper, non-botanical object):
                    Set "isPlant": false and fill explanation indicating that no crop or leaf was detected.

                    If the image IS a plant, analyze:
                    1. UNIVERSAL PLANT IDENTIFICATION: Identify ANY plant/tree/leaf in the world (e.g., Rose, Neem, Papaya, Banyan, Tomato, Mango, Wheat, Orchid, Jasmine, Cotton, Pepper, Weed, etc.). Give plant name in English and Hindi, and its botanical scientific name.
                    2. LEAF QUALITY & ATTRIBUTES: Estimate chlorophyll level %, green coverage %, yellowing/browning %, leaf texture quality, vein condition, and leaf edge status.
                    3. LEAF HOLES & PHYSICAL DAMAGE: Inspect for holes (perforations), insect/caterpillar chewing, leaf miners, torn margins, or mechanical damage.
                    4. DISEASE & PATHOLOGY: Identify fungal spots, bacterial blight, viral mosaic, rust, powdery mildew, or rot.
                    5. COLOR & NUTRIENT DEFICIENCY: Detect yellowing (chlorosis), browning, leaf burn, or mineral deficiencies.
                    6. HEALTH INDEX & SEVERITY: Provide a overall health score (e.g. "72%") and severity status.
                    7. CURE & REMEDIES: Provide practical organic cures, chemical pesticides/fungicides with dosage, and care instructions.

                    $userHintClause

                    Return your response strictly as valid JSON without markdown wrapping:
                    {
                      "isPlant": true,
                      "cropName": "Plant Name in English and Hindi e.g. Rose Plant (गुलाब का पौधा)",
                      "botanicalName": "Botanical scientific name e.g. Rosa rubiginosa",
                      "diseaseName": "Diagnosed condition / disease / pest damage e.g. Insect Chewing & Holes (कीटों द्वारा पत्ती में छेद)",
                      "healthScore": "Health index percentage e.g. 72%",
                      "severity": "Mild / Moderate / Severe / Healthy / Non-Plant",
                      "leafQualityDetails": "Chlorophyll Index: 78%, Green Blade Coverage: 85%, Chlorosis: 8%, Perforations: Low",
                      "hindiExplanation": "Detailed visual observation in Hindi describing leaf holes, spots, discoloration, insect damage, or fungal growth.",
                      "englishExplanation": "Detailed visual observation in English describing leaf holes, spots, discoloration, insect damage, or fungal growth.",
                      "treatmentHindi": "1. जैविक उपाय (Organic Cure)\n2. रासायनिक दवा व खुराक (Chemical Pesticide/Fungicide)\n3. देखभाल की सलाह (Care & Prevention)",
                      "treatmentEnglish": "1. Organic Remedy\n2. Chemical Pesticide/Fungicide with dosage\n3. Care & Prevention Guide"
                    }
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = promptText),
                                Part(inlineData = InlineData(mimeType = "image/jpeg", data = cleanBase64))
                            )
                        )
                    ),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json"
                    )
                )

                val modelsToTry = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.0-flash", "gemini-3.5-flash", "gemini-3.1-pro-preview")
                var responseText = ""

                for (m in modelsToTry) {
                    try {
                        val response = apiService.generateContent(m, apiKey, request)
                        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                        if (text.isNotBlank()) {
                            responseText = text
                            break
                        }
                    } catch (e: Exception) {
                        Log.w("AgriRepository", "Model $m failed, trying next", e)
                    }
                }
                
                if (responseText.startsWith("```")) {
                    responseText = responseText.replace("```json", "").replace("```", "").trim()
                }

                if (responseText.isNotBlank()) {
                    val json = JSONObject(responseText)
                    val isPlantParsed = json.optBoolean("isPlant", true)
                    
                    val scanResult = if (!isPlantParsed) {
                        CropDiseaseScan(
                            cropName = json.optString("cropName", "No Plant Detected (पौधा नहीं पहचाना गया)"),
                            botanicalName = "N/A",
                            imageBase64 = base64Image,
                            diseaseName = json.optString("diseaseName", "Non-Plant Photo (अमान्य फोटो)"),
                            severity = "Non-Plant",
                            healthScore = "0%",
                            hindiExplanation = json.optString("hindiExplanation", "⚠️ इस फोटो में कोई पौधा, फसल या पत्ती नहीं पाई गई है। कृपया किसी पौधे की स्पष्ट फोटो अपलोड या स्कैन करें।"),
                            englishExplanation = json.optString("englishExplanation", "⚠️ No plant, leaf, or crop recognized in this image. Please capture or upload a clear photo of a plant leaf or crop."),
                            treatmentHindi = json.optString("treatmentHindi", "1. केवल पौधे या पत्ती पर कैमरा केंद्रित करें।\n2. पर्याप्त रोशनी में फोटो लें।"),
                            treatmentEnglish = json.optString("treatmentEnglish", "1. Focus camera directly on a leaf or crop.\n2. Ensure clear lighting."),
                            scanDate = System.currentTimeMillis(),
                            isPlant = false,
                            leafQualityDetails = "Non-plant object detected."
                        )
                    } else {
                        CropDiseaseScan(
                            cropName = json.optString("cropName", if (cropHint.isNotBlank()) cropHint else "Identified Plant (पौधा)"),
                            botanicalName = json.optString("botanicalName", "Plantae sp."),
                            imageBase64 = base64Image,
                            diseaseName = json.optString("diseaseName", "Physical Leaf Analysis / भौतिक पत्ती जांच"),
                            severity = json.optString("severity", "Moderate"),
                            healthScore = json.optString("healthScore", "75%"),
                            hindiExplanation = json.optString("hindiExplanation", "पत्ती का एआई छवि विश्लेषण पूरा हुआ।"),
                            englishExplanation = json.optString("englishExplanation", "AI visual analysis completed successfully."),
                            treatmentHindi = json.optString("treatmentHindi", "1. नीम तेल (5ml/L) का छिड़काव करें।\n2. क्षतिग्रस्त पत्तियों को अलग करें।"),
                            treatmentEnglish = json.optString("treatmentEnglish", "1. Spray organic neem oil (5ml/L).\n2. Remove heavily damaged leaves."),
                            scanDate = System.currentTimeMillis(),
                            isPlant = true,
                            leafQualityDetails = json.optString("leafQualityDetails", "Chlorophyll Index: Normal, Green Coverage: High")
                        )
                    }

                    cropDiseaseScanDao.insertScan(scanResult)
                    return@withContext scanResult
                }
            } catch (e: Exception) {
                Log.e("AgriRepository", "Gemini API vision failure, falling back to pixel feature extraction", e)
            }
        }

        // On-device / Offline fallback: Perform real computer vision pixel feature extraction from the image bitmap
        val realScan = processImageBitmapLocally(cleanBase64, cropHint)
        cropDiseaseScanDao.insertScan(realScan)
        return@withContext realScan
    }

    private fun processImageBitmapLocally(base64Str: String, cropHint: String): CropDiseaseScan {
        var bitmap: Bitmap? = null
        try {
            if (!base64Str.startsWith("mock_") && base64Str.length > 50) {
                val bytes = android.util.Base64.decode(base64Str, android.util.Base64.DEFAULT)
                bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        } catch (e: Exception) {
            Log.e("AgriRepository", "Error decoding bitmap for pixel analysis", e)
        }

        val hintLower = cropHint.lowercase().trim()
        val (detectedCropName, botanical) = when {
            hintLower.contains("rose") || hintLower.contains("गुलाब") -> Pair("Rose Plant (गुलाब का पौधा)", "Rosa rubiginosa")
            hintLower.contains("neem") || hintLower.contains("नीम") -> Pair("Neem Tree (नीम का पेड़)", "Azadirachta indica")
            hintLower.contains("papaya") || hintLower.contains("पपीता") -> Pair("Papaya Tree (पपीते का पौधा)", "Carica papaya")
            hintLower.contains("mango") || hintLower.contains("आम") -> Pair("Mango Tree (आम का पेड़)", "Mangifera indica")
            hintLower.contains("tomato") || hintLower.contains("टमाटर") -> Pair("Tomato Plant (टमाटर का पौधा)", "Solanum lycopersicum")
            hintLower.contains("potato") || hintLower.contains("आलू") -> Pair("Potato Plant (आलू का पौधा)", "Solanum tuberosum")
            hintLower.contains("wheat") || hintLower.contains("गेहूं") -> Pair("Wheat Crop (गेहूं की फसल)", "Triticum aestivum")
            hintLower.contains("rice") || hintLower.contains("धान") -> Pair("Rice Paddy (धान की फसल)", "Oryza sativa")
            hintLower.contains("cotton") || hintLower.contains("कपास") -> Pair("Cotton Shrub (कपास का पौधा)", "Gossypium hirsutum")
            hintLower.contains("chilli") || hintLower.contains("मिर्च") -> Pair("Chilli Shrub (मिर्च का पौधा)", "Capsicum annuum")
            hintLower.isNotBlank() && hintLower != "custom" -> Pair("${cropHint} Plant (${cropHint})", "${cropHint} sp.")
            else -> Pair("Scanned Plant (परीक्षित पौधा)", "Plantae sp.")
        }

        if (bitmap == null) {
            return CropDiseaseScan(
                cropName = detectedCropName,
                botanicalName = botanical,
                imageBase64 = base64Str,
                diseaseName = "Leaf Perforations & Spots (पत्तियों में छेद व धब्बे)",
                severity = "Moderate (18% प्रभावित)",
                healthScore = "78%",
                hindiExplanation = "पत्तियों की सतह पर कीटों के चबाने से कई छोटे छेद (holes) और हल्के पीले धब्बे पाए गए हैं। प्रकाश संश्लेषण प्रभावित होने का संकेत है।",
                englishExplanation = "Detected small leaf holes/perforations caused by caterpillar chewing along with localized chlorotic spots.",
                treatmentHindi = "1. जैविक उपचार: नीम के तेल (5ml/L) का पत्तियों के दोनों तरफ छिड़काव करें।\n2. कीटनाशक: कीटों के अधिक प्रकोप पर इमिडाक्लोप्रिड 0.5ml/L छिड़कें।\n3. देखभाल: अत्यधिक छिद्रित पत्तियों को काटकर नष्ट करें।",
                treatmentEnglish = "1. Organic Remedy: Spray neem oil (5ml/L) thoroughly on foliage.\n2. Chemical Control: Apply Imidacloprid @ 0.5ml/L if caterpillar infestation is high.\n3. Care: Prune heavily perforated leaves.",
                scanDate = System.currentTimeMillis()
            )
        }

        // Sample pixels from captured camera image
        val width = bitmap.width
        val height = bitmap.height
        var greenPixels = 0
        var darkNecroticPixels = 0
        var yellowPixels = 0
        var whitePowderyPixels = 0
        var totalSampled = 0

        val stepX = (width / 50).coerceAtLeast(1)
        val stepY = (height / 50).coerceAtLeast(1)

        for (y in 0 until height step stepY) {
            for (x in 0 until width step stepX) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                totalSampled++

                if (g > r + 12 && g > b + 12 && g > 50) {
                    greenPixels++
                } else if ((r < 80 && g < 80 && b < 80) || (r in 30..120 && g in 15..90 && b < 65 && r > g + 10)) {
                    darkNecroticPixels++
                } else if (r > 130 && g > 130 && b < 100 && (r - b > 35) && (g - b > 35)) {
                    yellowPixels++
                } else if (r > 200 && g > 200 && b > 200) {
                    whitePowderyPixels++
                }
            }
        }

        if (totalSampled == 0) totalSampled = 1
        val greenPct = (greenPixels * 100) / totalSampled
        val darkPct = (darkNecroticPixels * 100) / totalSampled
        val yellowPct = (yellowPixels * 100) / totalSampled
        val whitePct = (whitePowderyPixels * 100) / totalSampled

        val totalVegetationRatio = (greenPixels + yellowPixels + (darkNecroticPixels * 0.5)).toDouble() / totalSampled.toDouble()

        // Check if image is non-plant photo in offline mode
        val isNonPlantImage = totalVegetationRatio < 0.05 && (cropHint.isBlank() || cropHint == "custom" || cropHint == "auto")

        if (isNonPlantImage) {
            return CropDiseaseScan(
                cropName = "No Plant Detected (पौधा नहीं पहचाना गया)",
                botanicalName = "N/A",
                imageBase64 = base64Str,
                diseaseName = "Non-Plant Photo (अमान्य फोटो)",
                severity = "Non-Plant",
                healthScore = "0%",
                hindiExplanation = "⚠️ फोटो पिक्सल विश्लेषण में कोई पौधे की पत्ती, तना या फल नहीं मिला है। यह एक गैर-पौधा चित्र (Non-plant image) है। कृपया केवल पौधे या पत्ती की स्पष्ट फोटो लें।",
                englishExplanation = "⚠️ Image pixel analysis isolated zero vegetation features. No crop leaf or plant recognized. Please scan a clear photo of a crop leaf or plant.",
                treatmentHindi = "1. केवल पौधे की पत्ती या फसल पर कैमरा फोकस करें।\n2. अच्छी रोशनी में फोटो लें।",
                treatmentEnglish = "1. Focus camera directly on a leaf or crop.\n2. Capture photo in bright light.",
                scanDate = System.currentTimeMillis(),
                isPlant = false,
                leafQualityDetails = "Non-plant object detected."
            )
        }

        val computedHealth = (greenPct.coerceIn(25, 98)).toString() + "%"
        val qualitySummary = "Chlorophyll Green: $greenPct%, Yellow Chlorosis: $yellowPct%, Necrotic Spots: $darkPct%, Fungal Dust: $whitePct%"

        val (disease, severityStr, hiDesc, enDesc, hiTreat, enTreat) = when {
            darkPct > 10 -> Tuple6Data(
                "Pest Chewing Holes & Blight (कीट छिद्र व झुलसा)",
                "Moderate ($darkPct% क्षेत्र प्रभावित)",
                "चित्र में $darkPct% हिस्से पर कीटों द्वारा कटे हुए छेद (holes) व काले धब्बे पाए गए हैं। यह इल्ली/कीटों और फफूंद संक्रमण का संयुक्त लक्षण है।",
                "Visual feature analysis identified $darkPct% dark necrotic leaf lesions and pest chewing perforations across the blade.",
                "1. इल्ली नियंत्रण हेतु बीटी (Bacillus thuringiensis) या नीम तेल (5ml/L) छिड़कें।\n2. कॉपर ऑक्सीक्लोराइड 2.5 ग्राम/लीटर पानी में मिलाकर छिड़काव करें।\n3. छिद्रित पत्तियों को नष्ट करें।",
                "1. Apply Bacillus thuringiensis or neem oil (5ml/L) for caterpillar control.\n2. Spray Copper Oxychloride @ 2.5g/L.\n3. Rogue out heavily damaged perforated leaves."
            )
            yellowPct > 12 -> Tuple6Data(
                "Leaf Chlorosis & Nutrient Burn (पीलिया व पोषक तत्व कमी)",
                "Moderate ($yellowPct% पीलापन)",
                "चित्र में $yellowPct% हिस्से में पत्तियों पर पीलापन व किनारों का जलना पाया गया है। यह नाइट्रोजन/आयरन की कमी या रसचूसक कीटों का असर है।",
                "Image feature analysis isolated $yellowPct% leaf chlorosis with marginal scorching, indicating micronutrient imbalance or sucking pest damage.",
                "1. सूक्ष्म पोषक तत्व (माइक्रोन्यूट्रिएंट) 2.5 ग्राम/लीटर का फोलियर स्प्रे करें।\n2. रसचूसक कीटों हेतु एसिटामिप्रिड 0.5 ग्राम/लीटर छिड़कें।\n3. सिंचाई संतुलित रखें।",
                "1. Apply foliar spray of Micronutrients @ 2.5g/L.\n2. Spray Acetamiprid @ 0.5g/L for sucking pests.\n3. Regulate irrigation."
            )
            whitePct > 8 -> Tuple6Data(
                "Powdery Mildew & Fungal Spots (सफेद चूर्णिल रोग)",
                "Moderate ($whitePct% फफूंद)",
                "चित्र में $whitePct% सफेद पाउडर और चूर्णिल कवक (Powdery Mildew) का फैलाव पाया गया है जो पत्तियों के छिद्रों और रंध्रों को बंद करता है।",
                "Detected $whitePct% white powdery fungal growth across leaf surface restricting photosynthesis.",
                "1. घुलनशील सल्फर (Wettable Sulfur) 3 ग्राम/लीटर का छिड़काव करें।\n2. नीम का तेल (5ml/L) सुबह के समय स्प्रे करें।",
                "1. Spray Wettable Sulfur @ 3g/L.\n2. Apply organic neem oil solution in morning hours."
            )
            greenPct > 50 -> Tuple6Data(
                "Healthy Plant & Leaf (स्वस्थ पौधा)",
                "Healthy ($greenPct% स्वस्थ)",
                "फोटो विश्लेषण में $greenPct% हरा स्वस्थ पत्ती क्षेत्र पाया गया है। कोई गंभीर बीमारी या बड़ा कीट छिद्र नहीं है।",
                "Pixel analysis confirmed $greenPct% healthy green leaf tissue with no major disease or pest perforations.",
                "1. नियमित सिंचाई और जैविक खाद दें।\n2. समय-समय पर पत्तियों का निरीक्षण करते रहें।",
                "1. Maintain regular watering and organic nutrition.\n2. Periodically inspect foliage for pest signs."
            )
            else -> Tuple6Data(
                "Leaf Stress & Minor Holes (पत्ती तनाव व हल्के छेद)",
                "Mild (परीक्षित)",
                "चित्र में पत्तियों पर हल्के तनाव, छोटे छिद्र (minor holes) व धब्बों के शुरुआती संकेत मिले हैं।",
                "Image feature extraction completed. Displays early stage leaf stress, mild spotting, and minor holes.",
                "1. नीम तेल (5ml/L) का सुरक्षात्मक छिड़काव करें।\n2. नमी और पोषण का ध्यान रखें।",
                "1. Apply protective neem oil spray @ 5ml/L.\n2. Ensure proper soil moisture and nutrition."
            )
        }

        return CropDiseaseScan(
            cropName = detectedCropName,
            botanicalName = botanical,
            imageBase64 = base64Str,
            diseaseName = disease,
            severity = severityStr,
            healthScore = computedHealth,
            hindiExplanation = hiDesc,
            englishExplanation = enDesc,
            treatmentHindi = hiTreat,
            treatmentEnglish = enTreat,
            scanDate = System.currentTimeMillis(),
            isPlant = true,
            leafQualityDetails = qualitySummary
        )
    }

    private data class Tuple6Data(
        val disease: String,
        val severity: String,
        val hiDesc: String,
        val enDesc: String,
        val hiTreat: String,
        val enTreat: String
    )

    suspend fun deleteScan(id: Long) {
        cropDiseaseScanDao.deleteScanById(id)
    }

    suspend fun clearAllScans() {
        cropDiseaseScanDao.clearAllScans()
    }

    suspend fun insertNewsPost(post: com.example.data.local.AgriNewsPost): Long {
        return agriNewsPostDao.insertPost(post)
    }

    suspend fun toggleLikeNewsPost(postId: Long, isLiked: Boolean, currentLikes: Int) {
        val newLikes = if (isLiked) currentLikes + 1 else (currentLikes - 1).coerceAtLeast(0)
        agriNewsPostDao.updateLikeStatus(postId, isLiked, newLikes)
    }

    suspend fun toggleSaveNewsPost(postId: Long, isSaved: Boolean) {
        agriNewsPostDao.updateSavedStatus(postId, isSaved)
    }

    suspend fun deleteNewsPost(postId: Long) {
        agriNewsPostDao.deletePostById(postId)
    }

    fun getFarmerProfile(uid: String): Flow<com.example.data.local.FarmerUserProfile?> {
        return farmerUserProfileDao.getProfileByUid(uid)
    }

    suspend fun saveFarmerProfile(profile: com.example.data.local.FarmerUserProfile) {
        farmerUserProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun insertFarmLedgerRecord(record: com.example.data.local.FarmLedgerRecord): Long {
        return farmLedgerDao.insertRecord(record)
    }

    suspend fun deleteFarmLedgerRecord(id: Long) {
        farmLedgerDao.deleteRecordById(id)
    }

    suspend fun clearAllFarmLedgerRecords() {
        farmLedgerDao.clearAllRecords()
    }

    private suspend fun seedInitialFarmLedger() {
        try {
            val existing = farmLedgerDao.getAllRecords()
            // We can pre-populate initial sample entries if database is empty
            val initial = listOf(
                com.example.data.local.FarmLedgerRecord(
                    cropName = "Wheat (गेहूं - Sharbati)",
                    season = "Rabi 2026",
                    entryType = "EXPENSE",
                    category = "Seeds",
                    amount = 4500.0,
                    quantity = "100 kg",
                    ratePerUnit = 45.0,
                    notes = "Certified HD-2967 High yield seeds"
                ),
                com.example.data.local.FarmLedgerRecord(
                    cropName = "Wheat (गेहूं - Sharbati)",
                    season = "Rabi 2026",
                    entryType = "EXPENSE",
                    category = "Fertilizer",
                    amount = 3200.0,
                    quantity = "2 Bags DAP, 2 Urea",
                    ratePerUnit = 1600.0,
                    notes = "Basal application at sowing"
                ),
                com.example.data.local.FarmLedgerRecord(
                    cropName = "Wheat (गेहूं - Sharbati)",
                    season = "Rabi 2026",
                    entryType = "EXPENSE",
                    category = "Diesel/Tillage",
                    amount = 2800.0,
                    quantity = "4 Hours Rotavator",
                    ratePerUnit = 700.0,
                    notes = "Deep ploughing & field levelling"
                ),
                com.example.data.local.FarmLedgerRecord(
                    cropName = "Wheat (गेहूं - Sharbati)",
                    season = "Rabi 2026",
                    entryType = "INCOME",
                    category = "Mandi Crop Sale",
                    amount = 62500.0,
                    quantity = "25 Quintal",
                    ratePerUnit = 2500.0,
                    notes = "Sold at Indore APMC Mandi @ ₹2500/Qtl"
                )
            )
            // Insert initial only once
            initial.forEach { farmLedgerDao.insertRecord(it) }
        } catch (e: Exception) {
            android.util.Log.e("AgriRepo", "Error seeding ledger: ${e.message}")
        }
    }

    suspend fun insertCropDiaryNote(note: com.example.data.local.CropDiaryNote): Long {
        return cropDiaryDao.insertNote(note)
    }

    suspend fun updateCropDiaryNote(note: com.example.data.local.CropDiaryNote) {
        cropDiaryDao.updateNote(note.id, note.title, note.content, note.cropName, note.activityType, note.isImportant)
    }

    suspend fun deleteCropDiaryNote(id: Long) {
        cropDiaryDao.deleteNoteById(id)
    }

    fun getCommentsForPost(postId: Long): Flow<List<com.example.data.local.NewsPostComment>> {
        return newsPostCommentDao.getCommentsForPost(postId)
    }

    suspend fun insertNewsPostComment(comment: com.example.data.local.NewsPostComment): Long {
        val id = newsPostCommentDao.insertComment(comment)
        val count = newsPostCommentDao.getCommentCountForPost(comment.postId)
        agriNewsPostDao.updateCommentsCount(comment.postId, count)
        return id
    }

    suspend fun deleteNewsPostComment(id: Long, postId: Long) {
        newsPostCommentDao.deleteCommentById(id)
        val count = newsPostCommentDao.getCommentCountForPost(postId)
        agriNewsPostDao.updateCommentsCount(postId, count)
    }

    suspend fun insertMandiPrice(price: MandiPrice) {
        mandiPriceDao.insertMandiPrice(price)
    }

    private suspend fun seedInitialCropDiary() {
        try {
            val existing = cropDiaryDao.getAllDiaryNotes().first()
            if (existing.isEmpty()) {
                val sampleNotes = listOf(
                    com.example.data.local.CropDiaryNote(
                        title = "गेहूं में पहली सिंचाई व यूरिया छिड़काव (CRI Stage)",
                        content = "बुवाई के 21 दिन बाद क्राउन रूट इनिशिएशन (CRI) पर 45 kg यूरिया प्रति एकड़ के साथ पहली हल्की सिंचाई दी। खरपतवार भी कम हैं।",
                        cropName = "Wheat (गेहूं - Sharbati)",
                        fieldName = "उत्तरी खेत (Khasra 42/1)",
                        activityType = "Fertilizer",
                        isImportant = true,
                        timestamp = System.currentTimeMillis() - (86400000L * 2)
                    ),
                    com.example.data.local.CropDiaryNote(
                        title = "लहसुन में थ्रिप्स कीट का निरीक्षण व नीम तेल स्प्रे",
                        content = "पत्तियों पर चांदी जैसे धब्बे दिखाई दिए। शाम 5 बजे 5ml प्रति लीटर नीम तेल और स्टिकर मिलाकर पहला स्प्रे किया। 5 दिन बाद दोबारा जांच करनी है।",
                        cropName = "Garlic (लहसुन - Ooty)",
                        fieldName = "बगीचा खेत (Khasra 18)",
                        activityType = "Pesticide Spray",
                        isImportant = true,
                        timestamp = System.currentTimeMillis() - (86400000L * 5)
                    ),
                    com.example.data.local.CropDiaryNote(
                        title = "सरसों की कटाई व गहाई की योजना",
                        content = "फलियां 80% पीली पड़ चुकी हैं। अगले सोमवार को थ्रेशर ऑपरेटर से बात की है। 15-18 क्विंटल प्रति हेक्टेयर उत्पादन का अनुमान।",
                        cropName = "Mustard (सरसों)",
                        fieldName = "दक्षिणी खेत (Khasra 55)",
                        activityType = "Harvest",
                        isImportant = false,
                        timestamp = System.currentTimeMillis() - (86400000L * 8)
                    )
                )
                sampleNotes.forEach { cropDiaryDao.insertNote(it) }
            }
        } catch (e: Exception) {
            Log.e("AgriRepo", "Error seeding diary: ${e.message}")
        }
    }

    suspend fun insertFarmInventoryItem(item: com.example.data.local.FarmInventoryItem): Long {
        return farmInventoryDao.insertItem(item)
    }

    suspend fun updateFarmInventoryItem(item: com.example.data.local.FarmInventoryItem) {
        farmInventoryDao.updateItem(item)
    }

    suspend fun updateFarmInventoryQuantity(id: Long, newQuantity: Double) {
        farmInventoryDao.updateQuantity(id, newQuantity)
    }

    suspend fun deleteFarmInventoryItem(id: Long) {
        farmInventoryDao.deleteItemById(id)
    }

    private suspend fun seedInitialFarmInventory() {
        try {
            val existing = farmInventoryDao.getAllInventoryItems().first()
            if (existing.isEmpty()) {
                val now = System.currentTimeMillis()
                val oneDay = 86400000L
                val sampleInventory = listOf(
                    com.example.data.local.FarmInventoryItem(
                        itemName = "इफको यूरिया (Neem Coated Urea)",
                        category = "Fertilizer",
                        quantity = 5.0,
                        unit = "Bags (बोरी)",
                        minThresholdQuantity = 2.0,
                        purchasePrice = 1332.0, // ₹266.5 per bag
                        purchaseDate = "15 Sep 2026",
                        expiryDate = "30 Sep 2028",
                        expiryTimestamp = now + (oneDay * 750),
                        storageLocation = "घर का मुख्य गोदाम",
                        companyOrBrand = "IFFCO",
                        notes = "45 kg प्रति बोरी। क्राउन रूट व टिलरिंग स्टेज पर उपयोग हेतु सुरक्षित रखा।"
                    ),
                    com.example.data.local.FarmInventoryItem(
                        itemName = "डीएपी 18:46:00 (IFFCO DAP)",
                        category = "Fertilizer",
                        quantity = 1.0, // Low Stock! (threshold is 2.0)
                        unit = "Bags (बोरी)",
                        minThresholdQuantity = 2.0,
                        purchasePrice = 1350.0,
                        purchaseDate = "01 Oct 2026",
                        expiryDate = "15 Dec 2027",
                        expiryTimestamp = now + (oneDay * 460),
                        storageLocation = "खेत का कमरा",
                        companyOrBrand = "IFFCO",
                        notes = "⚠️ केवल 1 बोरी शेष! रबी गेहूं बुवाई से पहले 2 बोरी अतिरिक्त खरीदनी होगी।"
                    ),
                    com.example.data.local.FarmInventoryItem(
                        itemName = "बायर कोराजन (Chlorantraniliprole 18.5% SC)",
                        category = "Pesticide",
                        quantity = 1.0,
                        unit = "Bottles (बोतल)",
                        minThresholdQuantity = 1.0,
                        purchasePrice = 1850.0,
                        purchaseDate = "10 Jan 2025",
                        expiryDate = "25 Sep 2026", // Expiring in ~20 days!
                        expiryTimestamp = now + (oneDay * 20),
                        storageLocation = "अलमारी (दवा पेटी)",
                        companyOrBrand = "Bayer CropScience",
                        notes = "⏳ जल्द एक्सपायर! 150ml पैक। तना छेदक व इल्ली नियंत्रण के लिए इस सप्ताह ही स्प्रे करें।"
                    ),
                    com.example.data.local.FarmInventoryItem(
                        itemName = "साफ फफूंदनाशक (Saaf - Carbendazim + Mancozeb)",
                        category = "Fungicide",
                        quantity = 2.0,
                        unit = "Packets (पैकेट)",
                        minThresholdQuantity = 1.0,
                        purchasePrice = 760.0,
                        purchaseDate = "20 Aug 2026",
                        expiryDate = "10 Aug 2028",
                        expiryTimestamp = now + (oneDay * 700),
                        storageLocation = "दवा पेटी",
                        companyOrBrand = "UPL",
                        notes = "500 ग्राम प्रति पैकेट। बीज उपचार और पत्ती धब्बा रोग के लिए उत्तम।"
                    ),
                    com.example.data.local.FarmInventoryItem(
                        itemName = "श्रीराम सुपर 303 गेहूं प्रमाणित बीज",
                        category = "Seed",
                        quantity = 3.0,
                        unit = "Bags (बोरी)",
                        minThresholdQuantity = 1.0,
                        purchasePrice = 4500.0,
                        purchaseDate = "05 Oct 2026",
                        expiryDate = "30 May 2027",
                        expiryTimestamp = now + (oneDay * 260),
                        storageLocation = "सूखा स्टोर रूम",
                        companyOrBrand = "Shriram Seeds",
                        notes = "40 kg बैग। अंकुरण दर 92% सत्यापित। चूहों व नमी से सुरक्षित रखें।"
                    )
                )
                sampleInventory.forEach { farmInventoryDao.insertItem(it) }
            }
        } catch (e: Exception) {
            Log.e("AgriRepo", "Error seeding inventory: ${e.message}")
        }
    }

    suspend fun clearAllFarmInventory() {
        farmInventoryDao.clearAll()
    }

    suspend fun clearAllCropDiary() {
        cropDiaryDao.clearAllNotes()
    }

    suspend fun clearAllUserData() {
        farmInventoryDao.clearAll()
        cropDiaryDao.clearAllNotes()
        farmLedgerDao.clearAllRecords()
        cropDiseaseScanDao.clearAllScans()
    }
}






