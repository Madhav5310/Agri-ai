package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatMessage
import com.example.ui.components.FormattedAiMessageContent
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AdvisorCropOption(
    val id: String,
    val labelHi: String,
    val labelEn: String,
    val queryNameHi: String,
    val queryNameEn: String
)

data class FeaturePackCardItem(
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val badgeHi: String,
    val badgeEn: String,
    val promptHi: String,
    val promptEn: String,
    val icon: ImageVector,
    val accentColor: Color
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: AgriViewModel,
    isBarsVisible: Boolean = true,
    onNavigateToAgronomyDesk: () -> Unit = {},
    onNavigateToDisease: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isHindi by viewModel.isHindi.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val weatherTemp by viewModel.weatherTemp.collectAsState()
    val isWeatherSunny by viewModel.isWeatherSunny.collectAsState()

    val messages by viewModel.chatMessages.collectAsState()
    val isSending by viewModel.isChatSending.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Selected crop context for tailored prescriptions
    val cropOptions = remember {
        listOf(
            AdvisorCropOption("wheat", "गेहूं", "Wheat", "गेहूं", "Wheat"),
            AdvisorCropOption("soybean", "सोयाबीन", "Soybean", "सोयाबीन", "Soybean"),
            AdvisorCropOption("tomato", "टमाटर", "Tomato", "टमाटर", "Tomato"),
            AdvisorCropOption("onion", "प्याज़", "Onion", "प्याज़", "Onion"),
            AdvisorCropOption("rice", "धान", "Paddy", "धान", "Paddy"),
            AdvisorCropOption("mustard", "सरसों", "Mustard", "सरसों", "Mustard"),
            AdvisorCropOption("cotton", "कपास", "Cotton", "कपास", "Cotton"),
            AdvisorCropOption("chilli", "मिर्च", "Chilli", "मिर्च", "Chilli")
        )
    }
    var selectedCrop by remember { mutableStateOf(cropOptions.first()) }
    var selectedPackIndex by remember { mutableIntStateOf(0) }
    var showDosageBuilderInChat by remember { mutableStateOf(false) }
    var showVoiceQuickSheet by remember { mutableStateOf(false) }
    var savedMessageIds by remember { mutableStateOf(setOf<Long>()) }

    // Speech recognizer launcher with graceful fallback sheet
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                textInput = spoken
            }
        }
    }

    // Android TextToSpeech engine for voice playback
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var currentlySpeakingId by remember { mutableStateOf<Long?>(null) }

    DisposableEffect(context, selectedLanguage) {
        var speech: TextToSpeech? = null
        speech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val ttsLocale = when {
                    selectedLanguage.contains("Punjabi", ignoreCase = true) -> Locale("pa", "IN")
                    selectedLanguage.contains("Marathi", ignoreCase = true) -> Locale("mr", "IN")
                    selectedLanguage.contains("Gujarati", ignoreCase = true) -> Locale("gu", "IN")
                    selectedLanguage.contains("Telugu", ignoreCase = true) -> Locale("te", "IN")
                    selectedLanguage.contains("Tamil", ignoreCase = true) -> Locale("ta", "IN")
                    selectedLanguage.contains("Kannada", ignoreCase = true) -> Locale("kn", "IN")
                    selectedLanguage.contains("Bengali", ignoreCase = true) -> Locale("bn", "IN")
                    selectedLanguage.contains("Odia", ignoreCase = true) -> Locale("or", "IN")
                    selectedLanguage.startsWith("English", ignoreCase = true) -> Locale("en", "IN")
                    else -> Locale("hi", "IN")
                }
                speech?.language = ttsLocale
            }
        }
        ttsEngine = speech
        onDispose {
            speech?.stop()
            speech?.shutdown()
        }
    }

    val speakText: (Long, String) -> Unit = { id, text ->
        if (currentlySpeakingId == id) {
            ttsEngine?.stop()
            currentlySpeakingId = null
        } else {
            ttsEngine?.stop()
            currentlySpeakingId = id
            val cleanText = text.replace(Regex("[*#_`~•]"), "")
            ttsEngine?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "agri_advisor_$id")
        }
    }

    // Scroll to bottom whenever messages list updates or isSending changes
    LaunchedEffect(messages.size, isSending) {
        if (messages.isNotEmpty() || isSending) {
            val target = if (isSending) messages.size else messages.size - 1
            if (target >= 0) {
                listState.animateScrollToItem(target)
            }
        }
    }

    // Dynamic Feature Packs tailored to the selected crop
    val featurePacks = remember(selectedCrop, isHindi, userLocation) {
        val cHi = selectedCrop.queryNameHi
        val cEn = selectedCrop.queryNameEn
        val regionShort = userLocation.split(",").firstOrNull()?.trim() ?: "स्थानीय मंडी"

        listOf(
            // Pack 0: रोग व 15L दवा खुराक (Pest & Disease Dosage Pack)
            listOf(
                FeaturePackCardItem(
                    titleHi = "$cHi में पीलापन व पत्तों के धब्बे",
                    titleEn = "$cEn Yellowing & Leaf Blight Cure",
                    subtitleHi = "15L स्प्रे पंप और प्रति एकड़ फफूंदनाशी व टॉनिक की सटीक मात्रा",
                    subtitleEn = "Exact 15L knapsack tank & per-acre fungicide + foliar dose",
                    badgeHi = "15L पंप + 1 एकड़ चार्ट",
                    badgeEn = "15L Tank + Per Acre",
                    promptHi = "$cHi की फसल में पीलापन और पत्तों के धब्बे रोकने के लिए 15 लीटर पंप और प्रति एकड़ की सटीक दवा व मात्रा बताओ",
                    promptEn = "Give exact 15L tank and per-acre medicine dosage for yellowing and leaf spots in $cEn",
                    icon = Icons.Default.Medication,
                    accentColor = Color(0xFFC62828)
                ),
                FeaturePackCardItem(
                    titleHi = "$cHi में इल्ली, तना छेदक व सुंडी",
                    titleEn = "$cEn Caterpillar & Stem Borer Control",
                    subtitleHi = "कोराजन / एमामेक्टिन की प्रति टंकी खुराक और छिड़काव सावधानी",
                    subtitleEn = "Coragen / Emamectin per-tank dose and safe spray timing",
                    badgeHi = "कीट नियंत्रण खुराक",
                    badgeEn = "Borer & Pest Dose",
                    promptHi = "$cHi में इल्ली और छेदक कीट नियंत्रण के लिए रासायनिक दवा और 15 लीटर पंप की सटीक मात्रा बताओ",
                    promptEn = "Exact chemical and organic dosage per 15L pump for caterpillar and borer control in $cEn",
                    icon = Icons.Default.BugReport,
                    accentColor = Color(0xFFD84315)
                ),
                FeaturePackCardItem(
                    titleHi = "$cHi में माहू, थ्रिप्स व सफेद मक्खी",
                    titleEn = "$cEn Thrips, Aphids & Whitefly Guard",
                    subtitleHi = "पत्ती मरोड़ (चुर्रा-मुर्रा) और रसचूसक कीटों का रासायनिक व नीम तेल उपाय",
                    subtitleEn = "Leaf curl & sucking pest control with systemic & neem oil doses",
                    badgeHi = "रसचूसक सुरक्षा",
                    badgeEn = "Sucking Pest Guard",
                    promptHi = "$cHi में थ्रिप्स, माहू और पत्ती मरोड़ रोकने की दवा और 15L पंप में मात्रा बताओ",
                    promptEn = "Give exact 15L pump dosage for thrips, aphids, and leaf curl control in $cEn",
                    icon = Icons.Default.Spa,
                    accentColor = Color(0xFF2E7D32)
                )
            ),
            // Pack 1: खाद व ग्रोथ शेड्यूल (NPK & Nutrition Pack)
            listOf(
                FeaturePackCardItem(
                    titleHi = "$cHi बुआई से कटाई तक खाद चार्ट",
                    titleEn = "$cEn Sowing-to-Harvest Fertilizer Schedule",
                    subtitleHi = "DAP, यूरिया, पोटाश (MOP) और जिंक की प्रति एकड़ किस्तवार मात्रा",
                    subtitleEn = "Split schedule of DAP, Urea, MOP & Zinc per acre by crop stage",
                    badgeHi = "DAP • यूरिया • पोटाश",
                    badgeEn = "DAP • Urea • MOP",
                    promptHi = "$cHi की फसल में बुआई से कटाई तक DAP, यूरिया और पोटाश खाद की प्रति एकड़ सटीक मात्रा बताओ",
                    promptEn = "Complete per-acre DAP, Urea, and MOP fertilizer schedule from sowing to harvest for $cEn",
                    icon = Icons.Default.Science,
                    accentColor = Color(0xFFD97706)
                ),
                FeaturePackCardItem(
                    titleHi = "कल्ले फुटाव व जड़ विकास बूस्टर (25-40 दिन)",
                    titleEn = "Tillering & Root Growth Booster (25-40 Days)",
                    subtitleHi = "NPK 19:19:19, चेलेटेड जिंक और सागरिका का 15L पंप घोल",
                    subtitleEn = "NPK 19:19:19, Chelated Zinc & seaweed extract per 15L pump",
                    badgeHi = "NPK 19:19:19 + जिंक",
                    badgeEn = "NPK 19:19:19 + Zinc",
                    promptHi = "$cHi में अधिक कल्ले और फुटाव बढ़ाने के लिए NPK 19:19:19 और जिंक खाद की 15L पंप में मात्रा बताओ",
                    promptEn = "Exact 15L tank foliar spray of NPK 19:19:19 and Zinc to boost tillering and root growth in $cEn",
                    icon = Icons.Default.Eco,
                    accentColor = Color(0xFF1B6D32)
                ),
                FeaturePackCardItem(
                    titleHi = "फूल, फली व दाना/कंद वजन बूस्टर (00:52:34 / 00:00:50)",
                    titleEn = "Flowering & Grain/Bulb Weight Booster",
                    subtitleHi = "फूल झड़ने से रोकने और दाने में चमक-वजन बढ़ाने का स्प्रे सूत्र",
                    subtitleEn = "Prevent flower drop and maximize grain/bulb weight with Boron & Potash",
                    badgeHi = "00:52:34 + बोरॉन",
                    badgeEn = "00:52:34 + Boron",
                    promptHi = "$cHi में फूल आने और दाना/कंद बड़ा करने के लिए 00:52:34, 00:00:50 और बोरॉन खाद की मात्रा बताओ",
                    promptEn = "Exact dosage of 00:52:34, 00:00:50, and Boron to prevent flower drop and increase yield weight in $cEn",
                    icon = Icons.Default.Agriculture,
                    accentColor = Color(0xFF0F766E)
                )
            ),
            // Pack 2: मंडी मुनाफा व भाड़ा (Mandi Net Profit Pack)
            listOf(
                FeaturePackCardItem(
                    titleHi = "$regionShort मंडी शुद्ध मुनाफा व भाड़ा हिसाब",
                    titleEn = "$regionShort Mandi Net Profit & Freight Calc",
                    subtitleHi = "ट्रॉली भाड़ा, हम्माली और तुलाई घटाकर 50 क्विंटल पर असली बचत",
                    subtitleEn = "Net in-hand profit for 50 quintals after deducting trolley freight & hammali",
                    badgeHi = "भाड़ा व बचत गणना",
                    badgeEn = "Net Profit Calc",
                    promptHi = "$regionShort मंडी में $cHi बेचने पर ट्रॉली भाड़ा और हम्माली घटाकर शुद्ध मुनाफा और बेचने का सही समय बताओ",
                    promptEn = "Calculate net profit after transport freight and hammali for selling $cEn at $regionShort Mandi",
                    icon = Icons.Default.Storefront,
                    accentColor = Color(0xFF1B6D32)
                ),
                FeaturePackCardItem(
                    titleHi = "नमी कटौती से बचाव व ग्रेडिंग प्रीमियम",
                    titleEn = "Moisture Deduction Check & Grading Premium",
                    subtitleHi = "मंडी नीलामी में ₹150-₹300/क्विंटल ऊंचा भाव पाने के व्यावहारिक नियम",
                    subtitleEn = "Practical steps to earn ₹150-₹300/qtl extra premium in APMC auction",
                    badgeHi = "+₹200/क्विंटल प्रीमियम",
                    badgeEn = "+₹200/Qtl Premium",
                    promptHi = "मंडी में $cHi का ₹200 प्रति क्विंटल अधिक भाव पाने के लिए नमी और ग्रेडिंग का सही तरीका बताओ",
                    promptEn = "How to prepare moisture and grading for $cEn to get top auction price in APMC mandi",
                    icon = Icons.Default.Calculate,
                    accentColor = Color(0xFF0F766E)
                ),
                FeaturePackCardItem(
                    titleHi = "हार्वेस्टर कटाई व ड्रोन स्प्रे की प्रचलित दरें",
                    titleEn = "Combine Harvester & Drone Spray Rates",
                    subtitleHi = "प्रति एकड़ कटाई, थ्रेशर और ड्रोन छिड़काव का सही बाजार किराया",
                    subtitleEn = "Standard per-acre charges for combine harvesting, threshing & drone spray",
                    badgeHi = "यंत्र किराया दरें",
                    badgeEn = "Rental Benchmarks",
                    promptHi = "$cHi की कटाई के लिए हार्वेस्टर, रोटावेटर और ड्रोन स्प्रे का प्रति एकड़ अनुमानित किराया क्या है?",
                    promptEn = "What is the standard per-acre rate for combine harvester, rotavator, and drone spray for $cEn?",
                    icon = Icons.Default.Agriculture,
                    accentColor = Color(0xFFD97706)
                )
            ),
            // Pack 3: सिंचाई, मिट्टी व योजनाएं (Water, Soil & KCC Pack)
            listOf(
                FeaturePackCardItem(
                    titleHi = "$cHi की मुख्य सिंचाई अवस्थाएं व समय",
                    titleEn = "$cEn Critical Irrigation Stages & Timing",
                    subtitleHi = "किस दिन पानी देने से पैदावार सबसे अधिक बढ़ती है और कब पानी रोकें",
                    subtitleEn = "Exact days after sowing when irrigation is critical for maximum yield",
                    badgeHi = "सिंचाई समय-सारणी",
                    badgeEn = "Irrigation Timetable",
                    promptHi = "$cHi की फसल में बुआई से कटाई तक सिंचाई किन-किन दिनों पर करनी चाहिए और कब पानी नहीं देना चाहिए?",
                    promptEn = "What are the critical irrigation stages by days after sowing for $cEn crop?",
                    icon = Icons.Default.WaterDrop,
                    accentColor = Color(0xFF0288D1)
                ),
                FeaturePackCardItem(
                    titleHi = "मिट्टी pH सुधार: जिप्सम, चूना व जीवामृत",
                    titleEn = "Soil pH Cure: Gypsum, Lime & Jeevamrut",
                    subtitleHi = "क्षारीय/उसरीली मिट्टी सुधारने और जमीन भुरभुरी बनाने का तरीका",
                    subtitleEn = "Reclaim alkaline/saline soil and boost organic carbon & earthworms",
                    badgeHi = "मृदा स्वास्थ्य सुधार",
                    badgeEn = "Soil Reclamation",
                    promptHi = "खेत की मिट्टी सुधारने और pH संतुलित करने के लिए प्रति एकड़ जिप्सम, चूना और जीवामृत की मात्रा बताओ",
                    promptEn = "Exact per-acre dosage of Gypsum, Lime, and Jeevamrut to correct soil pH and improve soil health",
                    icon = Icons.Default.Spa,
                    accentColor = Color(0xFF2E7D32)
                ),
                FeaturePackCardItem(
                    titleHi = "KCC ऋण (4% ब्याज), PM-Kisan व फसल बीमा क्लेम",
                    titleEn = "KCC Loan (4%), PM-Kisan & Crop Insurance Claim",
                    subtitleHi = "जरूरी कागजात, 72-घंटे बीमा नुकसान शिकायत और सब्सिडी प्रक्रिया",
                    subtitleEn = "Required land records, 72-hour crop loss claim & bank subsidy steps",
                    badgeHi = "सरकारी योजना गाइड",
                    badgeEn = "KCC & Bima Guide",
                    promptHi = "PM-Kisan, किसान क्रेडिट कार्ड (KCC) और फसल बीमा नुकसान मुआवजे के लिए जरूरी दस्तावेज व प्रक्रिया बताओ",
                    promptEn = "Explain required documents and claim process for KCC 4% loan, PM-Kisan, and Fasal Bima Yojana",
                    icon = Icons.Default.CheckCircle,
                    accentColor = Color(0xFF0F766E)
                )
            )
        )
    }

    // Contextual follow-up chips when conversation is active
    val followUpChips = remember(selectedCrop, isHindi) {
        val cHi = selectedCrop.queryNameHi
        val cEn = selectedCrop.queryNameEn
        if (isHindi) listOf(
            "🧪 15L पंप में कितनी मात्रा मिलाएं?" to "$cHi के लिए 15 लीटर स्प्रे पंप में दवा और खाद मिलाने की सटीक मात्रा और क्रम (Tank Mix) बताओ",
            "🌿 कम खर्च वाला जैविक उपाय" to "$cHi में कीट व रोग रोकथाम के लिए नीम तेल, जीवामृत और ट्राइकोडर्मा का जैविक उपाय बताओ",
            "💧 अगली सिंचाई व यूरिया कब दें?" to "$cHi की फसल में सिंचाई करने का सही समय और सिंचाई के साथ कौन सी खाद देनी चाहिए?",
            "💰 मंडी में अभी बेचें या रोकें?" to "$cHi का मंडी भाव और भाड़ा घटाकर अभी बेचने या 7 दिन रोकने का हिसाब बताओ"
        ) else listOf(
            "🧪 Exact 15L Pump Tank-Mix" to "Give exact 15-liter spray pump dosage and safe mixing order for $cEn",
            "🌿 Low-Cost Organic Remedy" to "Give organic treatment using Neem Oil, Trichoderma, and Jeevamrut for $cEn",
            "💧 Next Irrigation & Urea Stage" to "When is the next critical irrigation stage and top-dressing fertilizer dose for $cEn?",
            "💰 Sell Today vs Hold Analysis" to "Calculate mandi net profit after freight and whether to sell or hold $cEn"
        )
    }

    val soothingBgBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(soothingBgBrush)
    ) {
        // Subtle ambient botanical line art in the top background for a soothing, organic atmosphere
        SoothingBotanicalBackdrop(
            tintColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Intentional Live Farm Context Header Strip
            KrishiAdvisorHeaderCard(
                isHindi = isHindi,
                userLocation = userLocation,
                weatherTemp = weatherTemp,
                isWeatherSunny = isWeatherSunny,
                hasMessages = messages.isNotEmpty(),
                showDosageBuilder = showDosageBuilderInChat,
                onToggleDosageBuilder = { showDosageBuilderInChat = !showDosageBuilderInChat },
                onOpenFieldDesk = onNavigateToAgronomyDesk,
                onOpenLeafScanner = onNavigateToDisease,
                onClearHistory = {
                    viewModel.clearChatHistory()
                    Toast.makeText(
                        context,
                        if (isHindi) "बातचीत साफ़ की गई" else "Conversation cleared",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            // 2. Main Content Area (Clean Centered Logo OR Active Chat Stream)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty() && !isSending) {
                    // ULTRA-CLEAN IDLE STATE: Only center logo and smooth empty canvas
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.size(120.dp)
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "कृषि विशेषज्ञ AI" else "Agri Expert AI",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White.copy(alpha = 0.12f),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = if (isHindi) "फसल रोग, खाद या मंडी भाव पूछें" else "Ask about crop diseases, dosage or rates",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.08f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Collapsible Dosage Builder inside active chat when toggled
                        AnimatedVisibility(
                            visible = showDosageBuilderInChat,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ActiveCropSelectorStrip(
                                    crops = cropOptions,
                                    selectedCrop = selectedCrop,
                                    onSelectCrop = { selectedCrop = it },
                                    isHindi = isHindi
                                )
                                InteractiveDosageBuilderCard(
                                    selectedCrop = selectedCrop,
                                    isHindi = isHindi,
                                    onSendBuiltPrompt = { prompt ->
                                        showDosageBuilderInChat = false
                                        viewModel.sendChatMessage(prompt)
                                    }
                                )
                            }
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(messages, key = { it.id }) { message ->
                                val isSavedInDiary = savedMessageIds.contains(message.id)
                                ChatBubble(
                                    message = message,
                                    isHindi = isHindi,
                                    isSpeaking = currentlySpeakingId == message.id,
                                    isSavedInDiary = isSavedInDiary,
                                    onSpeakToggle = { speakText(message.id, message.text) },
                                    onSaveToDiary = {
                                        val cropLabel = if (isHindi) selectedCrop.labelHi else selectedCrop.labelEn
                                        viewModel.addCropDiaryNote(
                                            title = if (isHindi) "$cropLabel — कृषि परामर्श व खुराक" else "$cropLabel — Agronomy Prescription",
                                            content = message.text.replace("**", ""),
                                            cropName = cropLabel,
                                            fieldName = userLocation.split(",").firstOrNull()?.trim() ?: "Main Field",
                                            activityType = if (isHindi) "स्प्रे व खाद नोट" else "Spray & Dose Note",
                                            isImportant = true
                                        )
                                        savedMessageIds = savedMessageIds + message.id
                                        Toast.makeText(
                                            context,
                                            if (isHindi) "फसल डायरी में सुरक्षित किया गया!" else "Saved to Crop Diary!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onShare = {
                                        try {
                                            val cleanShare = message.text.replace("**", "*")
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "🌾 *किसान कृषि परामर्श (${selectedCrop.labelHi})*\n\n$cleanShare"
                                                )
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    shareIntent,
                                                    if (isHindi) "परामर्श साझा करें" else "Share Prescription"
                                                )
                                            )
                                        } catch (_: Exception) {
                                        }
                                    },
                                    onCopy = {
                                        clipboardManager.setText(AnnotatedString(message.text.replace("**", "")))
                                        Toast.makeText(
                                            context,
                                            if (isHindi) "कॉपी हो गया!" else "Copied!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                            if (isSending) {
                                item {
                                    ThinkingBubble(
                                        isHindi = isHindi,
                                        cropName = if (isHindi) selectedCrop.labelHi else selectedCrop.labelEn
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Contextual Follow-Up Strip (When conversation is active)
            if (messages.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                ) {
                    items(followUpChips) { (title, prompt) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.touchFeedback {
                                viewModel.sendChatMessage(prompt)
                            }
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            val animatedBottomPadding by animateDpAsState(
                targetValue = if (isBarsVisible) 84.dp else 16.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
                label = "animatedBottomPadding"
            )

            // 4. Intentional, Floating Input Composer Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = animatedBottomPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 8.dp,
                    tonalElevation = 3.dp,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Quick Dosage Builder Toggle Button
                        IconButton(
                            onClick = {
                                if (messages.isEmpty()) {
                                    Toast.makeText(
                                        context,
                                        if (isHindi) "अपना सवाल पूछें" else "Please ask your question",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    showDosageBuilderInChat = !showDosageBuilderInChat
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showDosageBuilderInChat)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (showDosageBuilderInChat)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Text Input Field (Transparent Container)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        ) {
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                placeholder = {
                                    Text(
                                        text = if (isHindi) "अपना सवाल लिखें..." else "Type your question...",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_text_input"),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                singleLine = false,
                                maxLines = 4,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Send,
                                    keyboardType = KeyboardType.Text
                                ),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (textInput.isNotBlank() && !isSending) {
                                            viewModel.sendChatMessage(textInput)
                                            textInput = ""
                                        }
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    cursorColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        // Send / Mic Action
                        if (textInput.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    if (!isSending) {
                                        viewModel.sendChatMessage(textInput)
                                        textInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("chat_send_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    try {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isHindi) "hi-IN" else "en-IN")
                                        }
                                        speechLauncher.launch(intent)
                                    } catch (e: Exception) {
                                        showVoiceQuickSheet = true
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }



        // Soothing Voice & Spoken Query Preset Bottom Sheet (when mic tapped on device/emulator without mic hardware)
        if (showVoiceQuickSheet) {
            ModalBottomSheet(
                onDismissRequest = { showVoiceQuickSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                val cHi = selectedCrop.queryNameHi
                val cEn = selectedCrop.queryNameEn
                val spokenQueries = if (isHindi) listOf(
                    "$cHi में 15 लीटर पंप के हिसाब से पीलापन और झुलसा की दवा बताओ",
                    "$cHi में अधिक कल्ले और फुटाव के लिए कौन सी खाद डालें?",
                    "$cHi में इल्ली और थ्रिप्स नियंत्रण की सटीक मात्रा क्या है?",
                    "आज नजदीकी मंडी में भाड़ा घटाकर $cHi बेचने पर कितना शुद्ध मुनाफा मिलेगा?",
                    "खेत की मिट्टी सुधारने के लिए जिप्सम और जीवामृत का प्रयोग कैसे करें?",
                    "किसान क्रेडिट कार्ड (KCC) और फसल बीमा क्लेम की प्रक्रिया क्या है?"
                ) else listOf(
                    "Give exact 15-liter spray pump medicine dosage for yellowing and blight in $cEn",
                    "Which fertilizer and foliar spray boosts tillering and root growth in $cEn?",
                    "Exact per-acre dosage for caterpillar and thrips control in $cEn",
                    "Calculate net profit after transport freight for selling $cEn in local mandi",
                    "How to apply Gypsum and Jeevamrut per acre to improve soil health?",
                    "Explain documents and process for KCC 4% loan and crop insurance claim"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = if (isHindi) "सीधे पूछें (${selectedCrop.labelHi})" else "Quick Voice Queries (${selectedCrop.labelEn})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isHindi) "एक टैप में अपना सवाल भेजें" else "Tap any question to ask immediately",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { showVoiceQuickSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    spokenQueries.forEach { q ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            onClick = {
                                showVoiceQuickSheet = false
                                viewModel.sendChatMessage(q)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = q,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
        }
    }
}
    }
}
}


@Composable
fun SoothingBotanicalBackdrop(
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Gentle organic arc curves evoking terraced farm fields and morning breeze
        val path1 = Path().apply {
            moveTo(0f, h * 0.65f)
            cubicTo(w * 0.3f, h * 0.35f, w * 0.7f, h * 0.85f, w, h * 0.45f)
        }
        val path2 = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.35f, h * 0.55f, w * 0.65f, h * 0.95f, w, h * 0.68f)
        }

        drawPath(path = path1, color = tintColor, style = Stroke(width = 2.dp.toPx()))
        drawPath(path = path2, color = tintColor.copy(alpha = tintColor.alpha * 0.7f), style = Stroke(width = 1.5.dp.toPx()))
        drawCircle(
            color = tintColor,
            radius = 90.dp.toPx(),
            center = Offset(w * 0.88f, h * 0.22f)
        )
    }
}

@Composable
fun KrishiAdvisorHeaderCard(
    isHindi: Boolean,
    userLocation: String,
    weatherTemp: String,
    isWeatherSunny: Boolean,
    hasMessages: Boolean,
    showDosageBuilder: Boolean,
    onToggleDosageBuilder: () -> Unit,
    onOpenFieldDesk: () -> Unit,
    onOpenLeafScanner: () -> Unit,
    onClearHistory: () -> Unit
) {
    val shortLocation = remember(userLocation) {
        userLocation.split(",").firstOrNull()?.trim()?.ifBlank { "Indore APMC" } ?: "Indore APMC"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 2.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "कृषि व मंडी परामर्श केंद्र" else "Agronomy & Mandi Desk",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$shortLocation • $weatherTemp",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Right-side intentional utilities
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Spray condition pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isWeatherSunny) Icons.Default.WbSunny else Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isHindi) "स्प्रे अनुकूल" else "Spray Safe",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (hasMessages) {
                        IconButton(
                            onClick = onClearHistory,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                                .testTag("chat_clear_history_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = if (isHindi) "इतिहास हटाएं" else "Clear Chat",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // Quick utility action pills (Field Soil Desk + Leaf Scanner)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    onClick = onOpenFieldDesk,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_open_field_desk_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "मिट्टी नमी व खाद चार्ट" else "Soil & Stage Chart",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    onClick = onOpenLeafScanner,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_open_leaf_scanner_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "पत्ती फोटो रोग जांच" else "Leaf Photo Check",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCropSelectorStrip(
    crops: List<AdvisorCropOption>,
    selectedCrop: AdvisorCropOption,
    onSelectCrop: (AdvisorCropOption) -> Unit,
    isHindi: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "1. अपनी फसल चुनें (सटीक खुराक के लिए):" else "1. Select Your Crop for Exact Dosage:",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isHindi) "चयनित: ${selectedCrop.labelHi}" else "Active: ${selectedCrop.labelEn}",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(crops, key = { it.id }) { crop ->
                val isSelected = crop.id == selectedCrop.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.outlineVariant
                    ),
                    onClick = { onSelectCrop(crop) },
                    modifier = Modifier.testTag("chat_crop_chip_${crop.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Eco,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHindi) crop.labelHi else crop.labelEn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveDosageBuilderCard(
    selectedCrop: AdvisorCropOption,
    isHindi: Boolean,
    onSendBuiltPrompt: (String) -> Unit
) {
    val tankOptions = remember(isHindi) {
        if (isHindi) listOf("15L स्प्रे पंप", "1 एकड़ (150L)", "2.5 एकड़", "5 एकड़")
        else listOf("15L Spray Pump", "1 Acre (150L)", "2.5 Acres", "5 Acres")
    }
    val issueOptions = remember(isHindi) {
        if (isHindi) listOf(
            "पीलापन व कल्ले फुटाव",
            "इल्ली व छेदक रोकथाम",
            "माहू / थ्रिप्स / मक्खी",
            "झुलसा व फफूंद सुरक्षा",
            "फूल व दाना वजन (0:52:34)"
        ) else listOf(
            "Yellowing & Tillering",
            "Caterpillar & Borer",
            "Thrips, Aphids & Whitefly",
            "Blight & Fungal Guard",
            "Flowering & Grain Weight"
        )
    }

    var selectedTank by remember(isHindi) { mutableStateOf(tankOptions.first()) }
    var selectedIssue by remember(isHindi) { mutableStateOf(issueOptions.first()) }

    val cName = if (isHindi) selectedCrop.queryNameHi else selectedCrop.queryNameEn
    val builtPrompt = if (isHindi) {
        "$cName की फसल में $selectedTank के हिसाब से '$selectedIssue' के लिए सटीक दवा व खाद की मात्रा और छिड़काव का तरीका बताओ"
    } else {
        "For $cName crop ($selectedTank), give exact medicine and fertilizer dosage for '$selectedIssue' with spray instructions"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("interactive_dosage_builder_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "15L पंप व रकबा खुराक कैलकुलेटर" else "15L Pump & Acreage Dosage Builder",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "बिना टाइप किए अपनी टंकी या खेत के हिसाब से दवा मात्रा निकालें" else "Calculate exact tank-mix or per-acre dose without typing",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Tank / Land size selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tankOptions.forEach { tank ->
                    val isSel = selectedTank == tank
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            1.dp,
                            if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        onClick = { selectedTank = tank }
                    ) {
                        Text(
                            text = tank,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Issue / Symptom selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                issueOptions.forEach { issue ->
                    val isSel = selectedIssue == issue
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            1.dp,
                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        onClick = { selectedIssue = issue }
                    ) {
                        Text(
                            text = issue,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Action Button
            Button(
                onClick = { onSendBuiltPrompt(builtPrompt) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("dosage_builder_submit_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi)
                        "${selectedCrop.labelHi} ($selectedTank) की सटीक खुराक देखें"
                    else
                        "Get ${selectedCrop.labelEn} ($selectedTank) Exact Dose",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun KrishiFeaturePacksSection(
    selectedCrop: AdvisorCropOption,
    selectedPackIndex: Int,
    onSelectPackIndex: (Int) -> Unit,
    packs: List<List<FeaturePackCardItem>>,
    isHindi: Boolean,
    onSelectFeatureCard: (String) -> Unit
) {
    val packTabs = remember(isHindi) {
        if (isHindi) listOf(
            "🌿 रोग व दवा खुराक",
            "🧪 खाद व ग्रोथ शेड्यूल",
            "⚖️ मंडी शुद्ध मुनाफा",
            "💧 सिंचाई, मिट्टी व KCC"
        ) else listOf(
            "🌿 Pest & Blight Dose",
            "🧪 NPK & Basal Schedule",
            "⚖️ Mandi Net Profit",
            "💧 Water, Soil & KCC"
        )
    }

    val activeCards = packs.getOrElse(selectedPackIndex) { packs.first() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "2. कृषि समाधान पैक (${selectedCrop.labelHi}):" else "2. Agronomy Feature Packs (${selectedCrop.labelEn}):",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isHindi) "सीधा समाधान चुनें" else "Tap to calculate",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Pack Filter Tabs
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(packTabs) { index, tabTitle ->
                val isSelected = selectedPackIndex == index
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    onClick = { onSelectPackIndex(index) },
                    modifier = Modifier.testTag("feature_pack_tab_$index")
                ) {
                    Text(
                        text = tabTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Pack Cards
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            activeCards.forEachIndexed { idx, card ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, card.accentColor.copy(alpha = 0.24f)),
                    onClick = {
                        onSelectFeatureCard(if (isHindi) card.promptHi else card.promptEn)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_pack_card_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = card.accentColor.copy(alpha = 0.12f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = card.icon,
                                    contentDescription = null,
                                    tint = card.accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isHindi) card.titleHi else card.titleEn,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = card.accentColor.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isHindi) card.badgeHi else card.badgeEn,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = card.accentColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (isHindi) card.subtitleHi else card.subtitleEn,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = card.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    isHindi: Boolean,
    isSpeaking: Boolean,
    isSavedInDiary: Boolean = false,
    onSpeakToggle: () -> Unit,
    onSaveToDiary: () -> Unit = {},
    onShare: () -> Unit = {},
    onCopy: () -> Unit
) {
    val alignEnd = message.isUser
    val bubbleBg = if (alignEnd)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.surface
    val textColor = if (alignEnd)
        MaterialTheme.colorScheme.onPrimary
    else
        MaterialTheme.colorScheme.onSurface
    val elevation = if (alignEnd) 2.dp else 1.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        if (!alignEnd) {
            Surface(
                modifier = Modifier
                    .padding(end = 10.dp, top = 4.dp)
                    .size(34.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = if (alignEnd) 300.dp else 348.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (alignEnd) 20.dp else 6.dp,
                    bottomEnd = if (alignEnd) 6.dp else 20.dp
                ),
                color = bubbleBg,
                shadowElevation = elevation,
                border = if (alignEnd) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    FormattedAiMessageContent(
                        rawText = message.text,
                        isUser = alignEnd,
                        textColor = textColor
                    )
                }
            }

            // Intentional Action Bar below message
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )

                if (!alignEnd) {
                    // 1. Listen / Speak Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSpeaking)
                            MaterialTheme.colorScheme.tertiaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        onClick = onSpeakToggle
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VolumeUp,
                                contentDescription = "Speak",
                                tint = if (isSpeaking) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isSpeaking)
                                    (if (isHindi) "रोकें" else "Stop")
                                else
                                    (if (isHindi) "सुनें" else "Listen"),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSpeaking) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // 2. Save to Crop Diary Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSavedInDiary)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        onClick = onSaveToDiary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isSavedInDiary) Icons.Default.BookmarkAdded else Icons.Default.BookmarkBorder,
                                contentDescription = "Save to Diary",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isSavedInDiary)
                                    (if (isHindi) "डायरी में सेव" else "Saved")
                                else
                                    (if (isHindi) "डायरी में जोड़ें" else "Save to Diary"),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // 3. Share Button
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        onClick = onShare,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    // 4. Copy Button
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        onClick = onCopy,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThinkingBubble(
    isHindi: Boolean = true,
    cropName: String = "फसल"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            modifier = Modifier
                .padding(end = 10.dp, top = 4.dp)
                .size(34.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Text(
                    text = if (isHindi)
                        "$cropName के लिए प्रति एकड़ व 15L पंप खुराक निकाली जा रही है..."
                    else
                        "Calculating exact 15L tank & per-acre dosage for $cropName...",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = alpha)
                )
            }
        }
    }
}
