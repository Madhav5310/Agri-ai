package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartFertilizerCalculatorDialog(
    isHindi: Boolean,
    myCrops: Set<String>,
    initialCrop: String = "Wheat",
    initialAcres: Int = 2,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var selectedCrop by remember { mutableStateOf(if (myCrops.contains(initialCrop)) initialCrop else myCrops.firstOrNull() ?: initialCrop) }
    var acresCount by remember { mutableIntStateOf(initialAcres) }

    // Soil & Agronomic Parameters
    var soilType by remember { mutableStateOf("loam") } // loam, sandy, clay, red
    var soilPh by remember { mutableStateOf("normal") } // acidic, normal, alkaline
    var organicCarbon by remember { mutableStateOf("medium") } // low, medium, high
    var organicMode by remember { mutableStateOf(false) }

    val selectedDeficiencies = remember { mutableStateListOf<String>() }
    val selectedMicronutrients = remember { mutableStateListOf("Z", "S") }

    // Tab state inside detail dialog: "CALCULATOR", "SCHEDULE", "ORGANIC"
    var activeTab by remember { mutableStateOf("CALCULATOR") }

    val availableCrops = if (myCrops.isNotEmpty()) myCrops.toList() else listOf("Wheat", "Soybean", "Mustard", "Garlic", "Tomato", "Cotton", "Rice", "Onion", "Potato")

    val cropList = availableCrops.map { cropName ->
        val label = when {
            cropName.contains("Wheat", ignoreCase = true) || cropName.contains("गेहूं", ignoreCase = true) -> if (isHindi) "🌾 गेहूं" else "🌾 Wheat"
            cropName.contains("Soybean", ignoreCase = true) || cropName.contains("सोयाबीन", ignoreCase = true) -> if (isHindi) "🫘 सोयाबीन" else "🫘 Soybean"
            cropName.contains("Mustard", ignoreCase = true) || cropName.contains("सरसों", ignoreCase = true) -> if (isHindi) "🌻 सरसों" else "🌻 Mustard"
            cropName.contains("Garlic", ignoreCase = true) || cropName.contains("लहसुन", ignoreCase = true) -> if (isHindi) "🧄 लहसुन" else "🧄 Garlic"
            cropName.contains("Tomato", ignoreCase = true) || cropName.contains("टमाटर", ignoreCase = true) -> if (isHindi) "🍅 टमाटर" else "🍅 Tomato"
            cropName.contains("Cotton", ignoreCase = true) || cropName.contains("कपास", ignoreCase = true) -> if (isHindi) "🧶 कपास" else "🧶 Cotton"
            cropName.contains("Rice", ignoreCase = true) || cropName.contains("धान", ignoreCase = true) -> if (isHindi) "🌾 धान" else "🌾 Rice"
            cropName.contains("Onion", ignoreCase = true) || cropName.contains("प्याज", ignoreCase = true) -> if (isHindi) "🧅 प्याज" else "🧅 Onion"
            cropName.contains("Potato", ignoreCase = true) || cropName.contains("आलू", ignoreCase = true) -> if (isHindi) "🥔 आलू" else "🥔 Potato"
            else -> "🌱 $cropName"
        }
        cropName to label
    }

    // Agronomic Base Recommendations per Acre (Urea 45kg, DAP 50kg, MOP 50kg)
    val baseFormula = when {
        selectedCrop.contains("Wheat", ignoreCase = true) || selectedCrop.contains("गेहूं", ignoreCase = true) -> Triple(2.0, 1.0, 0.5)
        selectedCrop.contains("Soybean", ignoreCase = true) || selectedCrop.contains("सोयाबीन", ignoreCase = true) -> Triple(0.5, 1.0, 0.5)
        selectedCrop.contains("Mustard", ignoreCase = true) || selectedCrop.contains("सरसों", ignoreCase = true) -> Triple(1.5, 1.0, 0.5)
        selectedCrop.contains("Garlic", ignoreCase = true) || selectedCrop.contains("लहसुन", ignoreCase = true) -> Triple(2.5, 1.5, 1.0)
        selectedCrop.contains("Tomato", ignoreCase = true) || selectedCrop.contains("टमाटर", ignoreCase = true) -> Triple(3.0, 1.5, 1.0)
        selectedCrop.contains("Cotton", ignoreCase = true) || selectedCrop.contains("कपास", ignoreCase = true) -> Triple(2.5, 1.5, 1.0)
        selectedCrop.contains("Rice", ignoreCase = true) || selectedCrop.contains("धान", ignoreCase = true) -> Triple(2.5, 1.2, 0.5)
        selectedCrop.contains("Onion", ignoreCase = true) || selectedCrop.contains("प्याज", ignoreCase = true) -> Triple(2.0, 1.0, 0.5)
        selectedCrop.contains("Potato", ignoreCase = true) || selectedCrop.contains("आलू", ignoreCase = true) -> Triple(3.0, 1.5, 1.5)
        else -> Triple(2.0, 1.0, 0.5)
    }

    // Agronomic Adjustments
    var ureaMultiplier = 1.0
    var dapMultiplier = 1.0
    var mopMultiplier = 1.0

    // 1. Soil Texture
    when (soilType) {
        "sandy" -> ureaMultiplier *= 1.15
        "clay" -> {
            dapMultiplier *= 0.90
            mopMultiplier *= 0.90
        }
        "red" -> dapMultiplier *= 1.10
    }

    // 2. Organic Carbon
    when (organicCarbon) {
        "low" -> ureaMultiplier *= 1.10
        "high" -> ureaMultiplier *= 0.90
    }

    // 3. Organic Mode (-20% Chemical NPK requirement)
    if (organicMode) {
        ureaMultiplier *= 0.80
        dapMultiplier *= 0.80
        mopMultiplier *= 0.80
    }

    val finalUreaBags = baseFormula.first * ureaMultiplier * acresCount
    val finalDapBags = baseFormula.second * dapMultiplier * acresCount
    val finalMopBags = baseFormula.third * mopMultiplier * acresCount

    val totalUreaStr = "%.1f".format(finalUreaBags).removeSuffix(".0")
    val totalDapStr = "%.1f".format(finalDapBags).removeSuffix(".0")
    val totalMopStr = "%.1f".format(finalMopBags).removeSuffix(".0")

    // Prices
    val ureaBagPrice = 266.50
    val dapBagPrice = 1350.00
    val mopBagPrice = 1700.00

    val ureaCost = finalUreaBags * ureaBagPrice
    val dapCost = finalDapBags * dapBagPrice
    val mopCost = finalMopBags * mopBagPrice

    // Micronutrient costs
    var micronutrientCost = 0.0
    if (selectedMicronutrients.contains("Z")) micronutrientCost += 750.0 * acresCount // Zinc 10kg
    if (selectedMicronutrients.contains("S")) micronutrientCost += 360.0 * acresCount // Sulphur 3kg
    if (selectedMicronutrients.contains("B")) micronutrientCost += 280.0 * acresCount // Boron 1kg

    val totalChemicalCost = ureaCost + dapCost + mopCost + micronutrientCost

    val primaryGreen = Color(0xFF2E7D32)
    val darkGreen = Color(0xFF1B5E20)
    val vibrantOrange = Color(0xFFE65100)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Modal Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(primaryGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = primaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isHindi) "🧪 स्मार्ट खाद व पोषण कैलकुलेटर" else "🧪 Smart Fertilizer & Nutrition Engine",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "मृदा स्वास्थ्य, NPK सन्तुलन एवं सटीक लागत सलाह" else "Soil-specific NPK calculation & cost estimator",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Tabs Header inside Dialog
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "CALCULATOR" to if (isHindi) "🧮 खाद कैलकुलेटर" else "🧮 Calculator",
                    "SCHEDULE" to if (isHindi) "📅 खाद देने का समय" else "📅 Application Schedule",
                    "ORGANIC" to if (isHindi) "🌿 जैविक खाद मॉडल" else "🌿 Bio & Organic"
                ).forEach { (tabKey, tabLabel) ->
                    val isTabSelected = activeTab == tabKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isTabSelected) primaryGreen else Color.Transparent)
                            .clickable { activeTab = tabKey }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isTabSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            when (activeTab) {
                "CALCULATOR" -> {
                    // TAB 1: Smart Fertilizer Calculation Engine

                    // 1. Crop Selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "१. फसल का चुनाव करें:" else "1. Select Crop:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cropList) { (key, label) ->
                                val isSelected = selectedCrop == key
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCrop = key },
                                    label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = primaryGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // 2. Acreage Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "२. खेत का क्षेत्रफल:" else "2. Farm Area (Acres):",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { if (acresCount > 1) acresCount-- },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove, 
                                    contentDescription = "Decrease", 
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = "$acresCount ${if (isHindi) "एकड़" else "Acre(s)"}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            IconButton(
                                onClick = { if (acresCount < 50) acresCount++ },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add, 
                                    contentDescription = "Increase", 
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Acre Quick Presets
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(1, 2, 5, 10, 20).forEach { preset ->
                            val isSelected = acresCount == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) primaryGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .border(1.dp, if (isSelected) primaryGreen else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { acresCount = preset }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset ${if (isHindi) "एकड़" else "Acre"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) primaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 3. Advanced Soil Health Adjustments (Soil Type & pH)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) "🧪 मृदा परीक्षण एवं मिट्टी का प्रकार (Soil Health):" else "🧪 Soil Test & Texture Adjustments:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )

                        // Soil Type
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = if (isHindi) "मिट्टी का प्रकार:" else "Soil Type:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    Triple("loam", "🌾 दोमट", "🌾 Loam"),
                                    Triple("sandy", "⏳ रेतीली", "⏳ Sandy"),
                                    Triple("clay", "🪨 काली/चिकनी", "🪨 Clay"),
                                    Triple("red", "🔴 लाल", "🔴 Red Soil")
                                ).forEach { (type, lblHi, lblEn) ->
                                    val isSel = soilType == type
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) primaryGreen else MaterialTheme.colorScheme.surface)
                                            .clickable { soilType = type }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = if (isHindi) lblHi else lblEn, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        // Soil Organic Carbon
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = if (isHindi) "जैविक कार्बन (Organic Carbon %):" else "Soil Organic Carbon (%):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    Triple("low", if (isHindi) "कम (< 0.5%)" else "Low (<0.5%)", "+10% Urea"),
                                    Triple("medium", if (isHindi) "मध्यम (0.5-0.75%)" else "Normal (0.5-0.75%)", "Standard"),
                                    Triple("high", if (isHindi) "उच्च (> 0.75%)" else "High (>0.75%)", "-10% Urea")
                                ).forEach { (carbonKey, carbonLabel, badgeText) ->
                                    val isSel = organicCarbon == carbonKey
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) primaryGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                                            .border(1.dp, if (isSel) primaryGreen else Color.Transparent, RoundedCornerShape(8.dp))
                                            .clickable { organicCarbon = carbonKey }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(text = carbonLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSel) primaryGreen else MaterialTheme.colorScheme.onSurface)
                                            Text(text = badgeText, fontSize = 9.sp, color = if (isSel) primaryGreen else Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Micronutrient Add-ons (Zinc, Sulphur, Boron)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "⚡ जरूरी सूक्ष्म पोषक तत्व (Micronutrients):" else "⚡ Essential Micronutrient Add-ons:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple("Z", if (isHindi) "जिंक सल्फेट (21%)" else "Zinc Sulphate 21%", "10 kg/acre"),
                                Triple("S", if (isHindi) "सल्फर (90% WDG)" else "Sulphur 90% WDG", "3 kg/acre"),
                                Triple("B", if (isHindi) "बोरोन (20%)" else "Boron 20%", "1 kg/acre")
                            ).forEach { (code, name, dose) ->
                                val isChecked = selectedMicronutrients.contains(code)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isChecked) primaryGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(1.dp, if (isChecked) primaryGreen else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (isChecked) selectedMicronutrients.remove(code) else selectedMicronutrients.add(code)
                                        }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isChecked) primaryGreen else MaterialTheme.colorScheme.onSurface)
                                        Text(text = dose, fontSize = 9.sp, color = if (isChecked) darkGreen else Color.Gray)
                                    }
                                }
                            }
                        }
                    }

                    // 5. Final Bag Calculation & Cost Summary Cards
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isHindi) "📊 आवश्यक खाद बोरी एवं अनुमानित लागत:" else "📊 Required Fertilizer Bags & Estimated Cost:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Urea
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(1.2.dp, Color(0xFFA5D6A7))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = if (isHindi) "यूरिया (Urea)" else "Urea", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = "$totalUreaStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B5E20))
                                    Text(text = "(45 kg/bag)", fontSize = 9.sp, color = Color(0xFF2E7D32))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "₹${String.format("%,.0f", ureaCost)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                                }
                            }

                            // DAP
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFF3E0),
                                border = BorderStroke(1.2.dp, Color(0xFFFFCC80))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = if (isHindi) "डीएपी (DAP)" else "DAP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = "$totalDapStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFFE65100))
                                    Text(text = "(50 kg/bag)", fontSize = 9.sp, color = Color(0xFFF57C00))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "₹${String.format("%,.0f", dapCost)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                }
                            }

                            // MOP
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFE3F2FD),
                                border = BorderStroke(1.2.dp, Color(0xFF90CAF9))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = if (isHindi) "पोटाश (MOP)" else "MOP (Potash)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = "$totalMopStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF0D47A1))
                                    Text(text = "(50 kg/bag)", fontSize = 9.sp, color = Color(0xFF1565C0))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "₹${String.format("%,.0f", mopCost)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                                }
                            }
                        }

                        // Total Price Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = primaryGreen.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, primaryGreen.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isHindi) "💰 कुल रासायनिक + सूक्ष्म पोषक खर्च:" else "💰 Total Chemical & Nutrient Cost:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkGreen
                                    )
                                    Text(
                                        text = if (isHindi) "भारत सरकार नियंत्रित MRP पर आधारित" else "Based on Govt. Subsidized MRP rates",
                                        fontSize = 10.sp,
                                        color = primaryGreen
                                    )
                                }
                                Text(
                                    text = "₹${String.format("%,.2f", totalChemicalCost)}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = primaryGreen
                                )
                            }
                        }
                    }
                }

                "SCHEDULE" -> {
                    // TAB 2: Stage-wise Fertilizer & Foliar Application Timeline
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isHindi) "📅 फसल की अवस्था अनुसार सही खाद शेड्यूल:" else "📅 Stage-wise Application Schedule:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )

                        // Timeline Items
                        val stages = listOf(
                            Triple(
                                if (isHindi) "१. बुवाई के समय (Basal Dose)" else "1. At Sowing (Basal Dose)",
                                if (isHindi) "100% डीएपी (DAP) + 100% पोटाश (MOP) + 25% यूरिया + जिंक सल्फेट मिट्टी में मिलाएं।" else "Mix 100% DAP + 100% MOP + 25% Urea + Zinc Sulphate in soil before sowing.",
                                Color(0xFFE8F5E9)
                            ),
                            Triple(
                                if (isHindi) "२. प्रथम सिंचाई/कल्ले (20-25 दिन)" else "2. First Irrigation / Tillering (20-25 Days)",
                                if (isHindi) "45% यूरिया की टॉप ड्रेसिंग करें + नैनो यूरिया (5ml/L) का छिड़काव।" else "Top dress 45% Urea + Foliar spray of Nano Urea (5ml/L).",
                                Color(0xFFFFF3E0)
                            ),
                            Triple(
                                if (isHindi) "३. द्वितीय सिंचाई/गांठ (40-45 दिन)" else "3. Second Top Dressing (40-45 Days)",
                                if (isHindi) "शेष 30% यूरिया का प्रयोग करें + 19:19:19 घुलनशील खाद का स्प्रे।" else "Apply remaining 30% Urea + Spray NPK 19:19:19 (5g/L).",
                                Color(0xFFE3F2FD)
                            ),
                            Triple(
                                if (isHindi) "४. दाना भराव अवस्था (60-70 दिन)" else "4. Grain Filling Stage (60-70 Days)",
                                if (isHindi) "0:52:34 या 13:0:45 पोटाश युक्त फोलियर स्प्रे से दाने में चमक और वजन बढ़ता है।" else "Spray 0:52:34 or 13:0:45 for maximum grain shine and bold weight.",
                                Color(0xFFF3E5F5)
                            )
                        )

                        stages.forEach { (title, desc, color) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = color,
                                border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = primaryGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(text = desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "ORGANIC" -> {
                    // TAB 3: Organic & Bio-Fertilizer Integration Model
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = primaryGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, primaryGreen.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Spa, contentDescription = null, tint = primaryGreen)
                                    Text(
                                        text = if (isHindi) "जैविक व जीवाणु खाद मॉडल (Save 20-25% Money)" else "Integrated Bio & Organic Fertilizer Model",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = darkGreen
                                    )
                                }
                                Text(
                                    text = if (isHindi)
                                        "देशी गोबर खाद, वर्मीकंपोस्ट और पीएसबी/एज़ोटोबैक्टर बैक्टीरिया के उपयोग से रासायनिक खाद की खपत 20-25% तक कम होती है तथा मिट्टी की जल धारण क्षमता दोगुनी होती है।"
                                    else
                                        "Integrating FYM/Compost with Bio-agents (Azotobacter & PSB) cuts chemical fertilizer requirements by 20-25% and doubles soil organic carbon.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Organic Recommendations per acre
                        val organicItems = listOf(
                            if (isHindi) "💩 सड़ी हुई गोबर खाद (FYM): 3 से 4 ट्रॉली/एकड़ (बुवाई से 20 दिन पूर्व)" else "💩 Well-rotted FYM/Compost: 3-4 Trolleys/acre",
                            if (isHindi) "🪱 वर्मीकंपोस्ट (केंचुआ खाद): 8 से 10 क्विंटल/एकड़" else "🪱 Vermicompost: 8-10 Quintal/acre",
                            if (isHindi) "🧫 एजोटोबैक्टर / पीएसबी कल्चर: 200 ग्राम प्रति एकड़ बीज उपचार" else "🧫 Azotobacter / PSB Culture: 200g/acre seed treatment",
                            if (isHindi) "🍄 माइकोराइजा (VAM): 4 किग्रा/एकड़ (जड़ों के बेहतर विकास हेतु)" else "🍄 Mycorrhiza (VAM): 4 kg/acre for root branching"
                        )

                        organicItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        Toast.makeText(
                            context,
                            if (isHindi) "खाद योजना व्हाट्सएप पर शेयर की गई!" else "Fertilizer Schedule Shared!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isHindi) "शेयर करें" else "Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartFertilizerCalculatorScreen(
    viewModel: com.example.viewmodel.AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val myCrops by viewModel.myCrops.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "स्मार्ट खाद व पोषण कैलकुलेटर" else "Smart Fertilizer Calculator",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isHindi) "सटीक एनपीके और बोरी गणना" else "Exact NPK & Bag Requirement Engine",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SmartFertilizerCalculatorDialog(
                isHindi = isHindi,
                myCrops = myCrops,
                onDismiss = onNavigateBack
            )
        }
    }
}

