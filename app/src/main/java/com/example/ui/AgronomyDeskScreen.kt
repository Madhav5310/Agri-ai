package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AgriViewModel

data class FieldStagePrescription(
    val stageTitleHi: String,
    val stageTitleEn: String,
    val basalDoseHi: String,
    val basalDoseEn: String,
    val foliar15LPumpHi: String,
    val foliar15LPumpEn: String,
    val pestGuardHi: String,
    val pestGuardEn: String,
    val irrigationNoteHi: String,
    val irrigationNoteEn: String,
    val dripHoursPerAcre: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgronomyDeskScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToChat: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    val isHindi by viewModel.isHindi.collectAsState()
    val cropAdvisoryMap by viewModel.cropAdvisoryMap.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val weatherTemp by viewModel.weatherTemp.collectAsState()

    val crops = remember {
        listOf(
            Triple("Wheat", "गेहूं", "Wheat"),
            Triple("Soybean", "सोयाबीन", "Soybean"),
            Triple("Tomato", "टमाटर", "Tomato"),
            Triple("Onion", "प्याज़", "Onion"),
            Triple("Rice", "धान", "Paddy"),
            Triple("Cotton", "कपास", "Cotton"),
            Triple("Mustard", "सरसों", "Mustard"),
            Triple("Garlic", "लहसुन", "Garlic")
        )
    }

    var selectedCropKey by remember { mutableStateOf("Wheat") }
    var selectedStageIndex by remember { mutableIntStateOf(1) }
    var farmAcres by remember { mutableIntStateOf(2) }
    var irrigationMethodIndex by remember { mutableIntStateOf(0) } // 0: Drip, 1: Sprinkler, 2: Flood
    var isSavedToDiary by remember(selectedCropKey, selectedStageIndex) { mutableStateOf(false) }

    val selectedCropTriple = crops.find { it.first == selectedCropKey } ?: crops.first()
    val activeLocation = if (userLocation.isNotBlank()) userLocation else "Indore APMC Region, MP"

    val stageLabels = remember(isHindi) {
        if (isHindi) listOf(
            "1. बुआई व जड़ (0-25 दिन)",
            "2. कल्ले व फुटाव (25-50 दिन)",
            "3. फूल व फलन (50-80 दिन)",
            "4. दाना भराव (80+ दिन)"
        ) else listOf(
            "1. Sowing & Root (0-25d)",
            "2. Tillering & Veg (25-50d)",
            "3. Flowering & Pod (50-80d)",
            "4. Grain/Bulb Fill (80+d)"
        )
    }

    val liveCropAdvice = cropAdvisoryMap[selectedCropKey]
    val soilMoisture = liveCropAdvice?.soilMoisture ?: when (selectedCropKey) {
        "Wheat" -> 0.68f
        "Soybean" -> 0.58f
        "Tomato" -> 0.52f
        "Onion" -> 0.55f
        "Rice" -> 0.84f
        "Cotton" -> 0.42f
        "Mustard" -> 0.61f
        else -> 0.56f
    }

    val prescription = remember(selectedCropKey, selectedStageIndex) {
        getStagePrescriptionForCrop(selectedCropKey, selectedStageIndex)
    }

    val soothingBg = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.20f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "खेत व मिट्टी स्वास्थ्य केंद्र" else "Field & Soil Health Desk",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isHindi) "नमी, सिंचाई समय और 15L पंप खुराक चार्ट" else "Moisture, Pump Runtime & 15L Tank Schedule",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(soothingBg)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Live Field Telemetry & Spray Weather Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier.size(46.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Spa,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "लाइव खेत परिस्थिति व स्प्रे विंडो" else "Live Field Telemetry & Spray Window",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = activeLocation,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = weatherTemp,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // 3 Telemetry Pills (Soil Moisture, Wind Speed, Spray Suitability)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryStatPill(
                                label = if (isHindi) "जड़ क्षेत्र नमी" else "Root Moisture",
                                value = "${(soilMoisture * 100).toInt()}%",
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStatPill(
                                label = if (isHindi) "हवा की गति" else "Wind Speed",
                                value = if (isHindi) "9 किमी/घंटा" else "9 km/h",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStatPill(
                                label = if (isHindi) "स्प्रे समय" else "Spray Window",
                                value = if (isHindi) "सुबह व शाम" else "Safe Now",
                                accentColor = Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Crop Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "1. अपनी फसल चुनें:" else "1. Select Crop:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(crops, key = { it.first }) { (key, nameHi, nameEn) ->
                            val isSel = selectedCropKey == key
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                onClick = { selectedCropKey = key },
                                modifier = Modifier.testTag("ai_suite_crop_$key")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isHindi) nameHi else nameEn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Crop Growth Stage Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "2. फसल की वर्तमान अवस्था चुनें:" else "2. Select Crop Growth Stage:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(stageLabels) { idx, label ->
                            val isSel = selectedStageIndex == idx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel)
                                    MaterialTheme.colorScheme.secondaryContainer
                                else
                                    MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                onClick = { selectedStageIndex = idx },
                                modifier = Modifier.testTag("ai_suite_stage_$idx")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSel) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Feature Pack A: Stage-Wise Basal, 15L Pump Foliar & Pest Guard Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi)
                                        "${selectedCropTriple.second} — ${prescription.stageTitleHi}"
                                    else
                                        "${selectedCropTriple.third} — ${prescription.stageTitleEn}",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isHindi)
                                        "जमीन से खाद, 15L स्प्रे टंकी घोल और कीट सुरक्षा"
                                    else
                                        "Basal dose, 15L spray pump mix & preventive pest guard",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Soil Moisture Bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "वर्तमान मिट्टी नमी स्तर:" else "Current Soil Moisture Level:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${(soilMoisture * 100).toInt()}% (${
                                        if (soilMoisture < 0.45f) (if (isHindi) "सिंचाई आवश्यक" else "Needs Water")
                                        else (if (isHindi) "संतुलित नमी" else "Balanced")
                                    })",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (soilMoisture < 0.45f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { soilMoisture },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = if (soilMoisture < 0.45f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Basal Fertilizer Section
                        PrescriptionRowBlock(
                            icon = Icons.Default.Science,
                            accentColor = Color(0xFFD97706),
                            title = if (isHindi) "जमीन से खाद (प्रति एकड़ खुराक):" else "Soil Basal / Top-Dressing (Per Acre):",
                            body = if (isHindi) prescription.basalDoseHi else prescription.basalDoseEn
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // 15L Spray Pump Section
                        PrescriptionRowBlock(
                            icon = Icons.Default.Eco,
                            accentColor = Color(0xFF1B6D32),
                            title = if (isHindi) "15-लीटर स्प्रे पंप घोल (पर्णीय पोषण):" else "15-Liter Knapsack Spray Tank Mix:",
                            body = if (isHindi) prescription.foliar15LPumpHi else prescription.foliar15LPumpEn
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Pest & Disease Guard Section
                        PrescriptionRowBlock(
                            icon = Icons.Default.Medication,
                            accentColor = Color(0xFFC62828),
                            title = if (isHindi) "रोग व कीट सुरक्षा (15L पंप मात्रा):" else "Preventive Pest & Disease Guard (15L Tank):",
                            body = if (isHindi) prescription.pestGuardHi else prescription.pestGuardEn
                        )
                    }
                }

                // 5. Feature Pack B: Interactive Irrigation Motor Runtime Calculator
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(0xFF0288D1).copy(alpha = 0.25f))
                ) {
                    val methodMultiplier = when (irrigationMethodIndex) {
                        0 -> 1.0f // Drip
                        1 -> 1.35f // Sprinkler
                        else -> 1.85f // Flood
                    }
                    val totalHours = (prescription.dripHoursPerAcre * farmAcres * methodMultiplier)
                    val formattedHours = String.format(java.util.Locale.US, "%.1f", totalHours)

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF0288D1).copy(alpha = 0.12f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.WaterDrop,
                                            contentDescription = null,
                                            tint = Color(0xFF0288D1),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "सिंचाई मोटर समय कैलकुलेटर" else "Irrigation Pump Runtime Calculator",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isHindi) prescription.irrigationNoteHi else prescription.irrigationNoteEn,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Acreage Stepper + Irrigation Method Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "खेत का रकबा:" else "Field Area:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    onClick = { if (farmAcres > 1) farmAcres-- },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("ai_suite_acre_minus")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = if (isHindi) "$farmAcres एकड़" else "$farmAcres Acres",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    onClick = { if (farmAcres < 50) farmAcres++ },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("ai_suite_acre_plus")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Increase",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val methods = if (isHindi) {
                            listOf("💧 ड्रिप (Drip)", "🚿 स्प्रिंकलर", "🌊 खुला पानी (Flood)")
                        } else {
                            listOf("💧 Drip Line", "🚿 Sprinkler", "🌊 Flood Furrow")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            methods.forEachIndexed { idx, mLabel ->
                                val isSel = irrigationMethodIndex == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel)
                                        Color(0xFF0288D1).copy(alpha = 0.14f)
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) Color(0xFF0288D1) else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    onClick = { irrigationMethodIndex = idx },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = mLabel,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) Color(0xFF0288D1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0288D1).copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHindi)
                                        "$farmAcres एकड़ के लिए अनुशंसित मोटर समय:"
                                    else
                                        "Recommended Pump Runtime ($farmAcres Acres):",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isHindi) "$formattedHours घंटे" else "$formattedHours hrs",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0288D1)
                                )
                            }
                        }
                    }
                }

                // 6. Intentional Action Buttons (Save to Crop Diary + Ask in Advisor Chat)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cropTitle = if (isHindi) selectedCropTriple.second else selectedCropTriple.third
                            val stageTitle = if (isHindi) prescription.stageTitleHi else prescription.stageTitleEn
                            val body = if (isHindi) {
                                "जमीन खाद: ${prescription.basalDoseHi}\n15L पंप स्प्रे: ${prescription.foliar15LPumpHi}\nकीट सुरक्षा: ${prescription.pestGuardHi}"
                            } else {
                                "Basal: ${prescription.basalDoseEn}\n15L Tank: ${prescription.foliar15LPumpEn}\nPest Guard: ${prescription.pestGuardEn}"
                            }
                            viewModel.addCropDiaryNote(
                                title = "$cropTitle — $stageTitle",
                                content = body,
                                cropName = cropTitle,
                                fieldName = "$farmAcres Acres • ${activeLocation.split(",").firstOrNull() ?: "Main Field"}",
                                activityType = if (isHindi) "खाद व सिंचाई शेड्यूल" else "Stage Schedule",
                                isImportant = true
                            )
                            isSavedToDiary = true
                            Toast.makeText(
                                context,
                                if (isHindi) "यह शेड्यूल फसल डायरी में सेव हो गया!" else "Schedule saved to Crop Diary!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("ai_suite_save_diary_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = if (isSavedToDiary) Icons.Default.BookmarkAdded else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSavedToDiary)
                                (if (isHindi) "डायरी में सेव है" else "Saved in Diary")
                            else
                                (if (isHindi) "डायरी में सेव करें" else "Save to Diary"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            val prompt = if (isHindi) {
                                "${selectedCropTriple.second} की '${prescription.stageTitleHi}' अवस्था में $farmAcres एकड़ के लिए खाद और 15L पंप स्प्रे की पूरी जानकारी बताओ"
                            } else {
                                "Give detailed $farmAcres-acre fertilizer and 15L spray schedule for ${selectedCropTriple.third} at '${prescription.stageTitleEn}' stage"
                            }
                            viewModel.sendChatMessage(prompt)
                            onNavigateToChat()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("ai_suite_ask_chat_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "परामर्श चैट में पूछें" else "Ask in Advisor Chat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TelemetryStatPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrescriptionRowBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accentColor.copy(alpha = 0.12f),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
            Text(
                text = body,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun getStagePrescriptionForCrop(cropKey: String, stageIndex: Int): FieldStagePrescription {
    return when (stageIndex) {
        0 -> FieldStagePrescription(
            stageTitleHi = "बुआई व जड़ विकास (0-25 दिन)",
            stageTitleEn = "Sowing & Root Establishment (0-25 Days)",
            basalDoseHi = "50 किग्रा DAP + 25 किग्रा MOP (पोटाश) + 1 किग्रा ट्राइकोडर्मा विरिडी (गोबर खाद में मिलाकर) प्रति एकड़।",
            basalDoseEn = "50 kg DAP + 25 kg MOP (Potash) + 1 kg Trichoderma viride enriched in FYM per acre.",
            foliar15LPumpHi = "ह्यूमिक एसिड 98% (30 ग्राम प्रति 15L पंप) या NPK 19:19:19 (60 ग्राम/15L पंप) जड़ मजबूत करने हेतु।",
            foliar15LPumpEn = "Humic Acid 98% (30g per 15L tank) or NPK 19:19:19 (60g/15L tank) for strong root zone.",
            pestGuardHi = "बीज उपचार: कार्बेन्डाजिम + मैंकोजेब (2.5 ग्राम/किग्रा बीज); दीमक व जड़ कीट हेतु क्लोरपायरीफॉस 20% EC।",
            pestGuardEn = "Seed treatment with Carbendazim + Mancozeb (2.5g/kg seed); Chlorpyriphos 20% EC against root grubs.",
            irrigationNoteHi = "अंकुरण व CRI जड़ अवस्था के लिए हल्की नमी बनाए रखें; जलभराव न होने दें।",
            irrigationNoteEn = "Maintain gentle root-zone moisture for germination and crown root initiation.",
            dripHoursPerAcre = 1.5f
        )
        1 -> FieldStagePrescription(
            stageTitleHi = "कल्ले व वानस्पतिक फुटाव (25-50 दिन)",
            stageTitleEn = "Tillering & Vegetative Growth (25-50 Days)",
            basalDoseHi = "45 किग्रा नीम-कोटेड यूरिया + 10 किग्रा जिंक सल्फेट (21%) + 5 किग्रा बायो-जाइम दानेदार प्रति एकड़।",
            basalDoseEn = "45 kg Neem-Coated Urea + 10 kg Zinc Sulphate (21%) + 5 kg Seaweed Granules per acre.",
            foliar15LPumpHi = "NPK 19:19:19 (75 ग्राम प्रति 15L पंप) + चेलेटेड जिंक EDTA (15 ग्राम/15L पंप) + सागरिका (30 ml/15L पंप)।",
            foliar15LPumpEn = "NPK 19:19:19 (75g per 15L pump) + Chelated Zinc EDTA (15g/15L pump) + Seaweed Liquid (30ml/15L).",
            pestGuardHi = "रसचूसक कीट (माहू/थ्रिप्स) सुरक्षा: इमिडाक्लोप्रिड 17.8% SL (7 ml/15L पंप) या नीम तेल 10000 PPM (45 ml/15L पंप)।",
            pestGuardEn = "Sucking pest guard: Imidacloprid 17.8% SL (7ml/15L pump) or Neem Oil 10000 PPM (45ml/15L pump).",
            irrigationNoteHi = "कल्ले फूटते समय मध्यम सिंचाई करें; खाद देने के तुरंत बाद हल्का पानी चलाएं।",
            irrigationNoteEn = "Apply moderate irrigation during active branching/tillering immediately after top-dressing.",
            dripHoursPerAcre = 2.2f
        )
        2 -> FieldStagePrescription(
            stageTitleHi = "फूल व फल/फली बनना (50-80 दिन)",
            stageTitleEn = "Flowering & Pod/Fruit Setting (50-80 Days)",
            basalDoseHi = "25 किग्रा कैल्शियम नाइट्रेट + 3 किग्रा सल्फर डब्ल्यूडीजी (80%) प्रति एकड़ सिंचाई के साथ।",
            basalDoseEn = "25 kg Calcium Nitrate + 3 kg Sulphur 80% WDG per acre via irrigation water.",
            foliar15LPumpHi = "NPK 00:52:34 (75 ग्राम प्रति 15L पंप) + घुलनशील बोरॉन 20% (15 ग्राम/15L पंप) फूल झड़ना रोकने हेतु।",
            foliar15LPumpEn = "NPK 00:52:34 (75g per 15L pump) + Solubor Boron 20% (15g/15L pump) to prevent flower drop.",
            pestGuardHi = "इल्ली व झुलसा सुरक्षा: एमामेक्टिन बेंजोएट 5% SG (8 ग्राम/15L पंप) + एजोक्सीस्ट्रोबिन + टेबुकोनाजोल (15 ml/15L पंप)।",
            pestGuardEn = "Borer & blight guard: Emamectin Benzoate 5% SG (8g/15L) + Azoxystrobin + Tebuconazole (15ml/15L).",
            irrigationNoteHi = "फूल अवस्था में नमी की कमी न होने दें, अन्यथा फूल और छोटी फलियां झड़ सकती हैं।",
            irrigationNoteEn = "Avoid moisture stress during flowering to prevent premature flower and pod shedding.",
            dripHoursPerAcre = 2.6f
        )
        else -> FieldStagePrescription(
            stageTitleHi = "दाना/कंद भराव व पकाव (80+ दिन)",
            stageTitleEn = "Grain/Bulb Filling & Maturity (80+ Days)",
            basalDoseHi = "इस अवस्था में जमीन से यूरिया (नाइट्रोजन) बिल्कुल न दें; केवल पोटाश पूर्ति पर ध्यान दें।",
            basalDoseEn = "Stop all soil Nitrogen/Urea applications at this stage; focus strictly on Potash translocation.",
            foliar15LPumpHi = "NPK 00:00:50 (75 ग्राम प्रति 15L पंप) या NPK 13:00:45 (75 ग्राम/15L पंप) दाने में चमक और वजन बढ़ाने हेतु।",
            foliar15LPumpEn = "NPK 00:00:50 (75g per 15L pump) or Potassium Nitrate 13:00:45 (75g/15L) for grain luster & weight.",
            pestGuardHi = "पछेती रतुआ / बदरा सुरक्षा: प्रोपिकोनाजोल 25% EC (15 ml प्रति 15L पंप); कटाई से 15 दिन पूर्व स्प्रे बंद करें।",
            pestGuardEn = "Late rust/blight guard: Propiconazole 25% EC (15ml per 15L pump); observe 15-day pre-harvest interval.",
            irrigationNoteHi = "तेज हवा चलने पर सिंचाई न करें (फसल गिरने का डर); कटाई/खुदाई से 12 दिन पहले पानी बंद करें।",
            irrigationNoteEn = "Avoid irrigation during high winds to prevent lodging; stop water 12 days before harvest.",
            dripHoursPerAcre = 1.8f
        )
    }
}
