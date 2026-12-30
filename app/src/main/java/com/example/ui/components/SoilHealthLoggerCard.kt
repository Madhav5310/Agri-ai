package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SoilHealthLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SoilHealthLoggerCard(
    isHindi: Boolean,
    soilLogs: List<SoilHealthLog>,
    onSaveLog: (fieldName: String, ph: Double, nitrogen: Double, moisture: Double, oc: Double) -> Unit,
    onDeleteLog: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var fieldName by remember { mutableStateOf("") }
    var phValue by remember { mutableStateOf(6.8f) }
    var nitrogenValue by remember { mutableStateOf(140f) } // kg/ha
    var moistureValue by remember { mutableStateOf(35f) } // %
    var ocValue by remember { mutableStateOf(0.55f) } // % Organic Carbon
    var showSuccessBanner by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    // Derive instant pH category color & status text
    val phCategory = when {
        phValue < 6.0f -> if (isHindi) "अम्लीय (Acidic)" else "Acidic"
        phValue > 7.5f -> if (isHindi) "क्षारीय (Alkaline)" else "Alkaline"
        else -> if (isHindi) "उत्तम/संतुलित (Optimal)" else "Optimal"
    }

    val phColor = when {
        phValue < 6.0f -> Color(0xFFF57C00) // Orange
        phValue > 7.5f -> Color(0xFFD32F2F) // Red
        else -> Color(0xFF2E7D32) // Green
    }

    // Dynamic Live AI Soil Doctor Advice preview
    val liveAiTip = remember(phValue, nitrogenValue, moistureValue, isHindi) {
        val phTip = when {
            phValue < 6.0f -> if (isHindi) "• मिट्टी अम्लीय (pH ${String.format(Locale.getDefault(), "%.1f", phValue)}) है। फास्फोरस ग्रहण करने के लिए बुआई से पूर्व चूना (2-3 कुंतल/एकड़) मिलाएं।"
                             else "• Acidic soil (pH ${String.format(Locale.getDefault(), "%.1f", phValue)}). Apply Agricultural Lime @ 2-3 q/acre before sowing to boost Phosphorous uptake."
            phValue > 7.5f -> if (isHindi) "• मिट्टी क्षारीय (pH ${String.format(Locale.getDefault(), "%.1f", phValue)}) है। जस्ता (Zinc) व लोहा सुधारने के लिए जिप्सम (3-5 कुंतल/एकड़) का प्रयोग करें।"
                             else "• Alkaline soil (pH ${String.format(Locale.getDefault(), "%.1f", phValue)}). Apply Gypsum @ 3-5 q/acre and compost to mobilize fixed Zinc/Iron."
            else -> if (isHindi) "• मिट्टी का pH (${String.format(Locale.getDefault(), "%.1f", phValue)}) उत्तम है। अधिकांश गेहूं, चना व मक्का फसलों के लिए उपयुक्त है।"
                    else "• Optimal soil pH (${String.format(Locale.getDefault(), "%.1f", phValue)}). Ideal for most cereal, pulse & commercial crops."
        }

        val nTip = when {
            nitrogenValue < 120f -> if (isHindi) "• नाइट्रोजन स्तर कम (${nitrogenValue.toInt()} kg/ha) है। नीम कोटेड यूरिया को 2-3 किस्तों में दें।"
                                    else "• Low Nitrogen (${nitrogenValue.toInt()} kg/ha). Apply Neem-Coated Urea in split doses & adopt legume rotation."
            nitrogenValue > 280f -> if (isHindi) "• नाइट्रोजन अधिक (${nitrogenValue.toInt()} kg/ha) है। यूरिया कम करें ताकि कीट प्रकोप न बढ़े।"
                                    else "• High Nitrogen (${nitrogenValue.toInt()} kg/ha). Reduce synthetic nitrogen to avoid foliage overgrowth and pest magnet."
            else -> if (isHindi) "• नाइट्रोजन स्तर मध्यम (${nitrogenValue.toInt()} kg/ha) है। अनुशंसित संतुलित खुराक दें।"
                    else "• Moderate Nitrogen (${nitrogenValue.toInt()} kg/ha). Follow recommended balanced NPK dosage."
        }

        val mTip = when {
            moistureValue < 25f -> if (isHindi) "• नमी कम (${moistureValue.toInt()}%) है। हल्की ड्रिप सिंचाई करें और मल्चिंग से पानी बचाएं।"
                                   else "• Low Soil Moisture (${moistureValue.toInt()}%). Schedule drip irrigation & straw mulching to conserve moisture."
            moistureValue > 60f -> if (isHindi) "• नमी अधिक (${moistureValue.toInt()}%) है। जल निकासी (Drainage) नाली साफ करें।"
                                   else "• High Moisture (${moistureValue.toInt()}%). Risk of root rot. Ensure field drainage channels are clear."
            else -> if (isHindi) "• नमी उपयुक्त (${moistureValue.toInt()}%) है। पोषण अवशोषण के लिए अनुकूल वातावरण है।"
                    else "• Optimal Soil Moisture (${moistureValue.toInt()}%). Excellent condition for microbial activity & nutrient uptake."
        }

        "$phTip\n$nTip\n$mTip"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("soil_health_logger_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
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
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isHindi) "मृदा स्वास्थ्य लॉग व विशेषज्ञ सलाह" else "Soil Health Logger & Expert Advisor",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "pH, नाइट्रोजन व नमी जांचें और सुधार टिप्स पाएं" else "Log pH, Nitrogen, Moisture & get Expert Soil Tips",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (soilLogs.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showHistory = !showHistory }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (showHistory) {
                                    if (isHindi) "इनपुट" else "Logger"
                                } else {
                                    if (isHindi) "रिकॉर्ड्स (${soilLogs.size})" else "Logs (${soilLogs.size})"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showSuccessBanner,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFF81C784)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32)
                        )
                        Text(
                            text = if (isHindi) "मृदा स्वास्थ्य लॉग सफलतापूर्वक सहेजा गया!" else "Soil Health Log Saved Successfully!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }

            if (!showHistory) {
                // Soil Type Preset Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isHindi) "त्वरित मृदा प्रकार प्रीसेट (Quick Presets):" else "Quick Soil Presets:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        fieldName = "Black Cotton Field"
                                        phValue = 7.8f
                                        nitrogenValue = 110f
                                        moistureValue = 40f
                                        ocValue = 0.45f
                                    }
                            ) {
                                Text(
                                    text = if (isHindi) "काली कपास मिट्टी" else "Black Cotton Soil",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        fieldName = "Alluvial Sandy Field"
                                        phValue = 6.8f
                                        nitrogenValue = 160f
                                        moistureValue = 30f
                                        ocValue = 0.60f
                                    }
                            ) {
                                Text(
                                    text = if (isHindi) "जलोढ़ रेतीली मिट्टी" else "Alluvial Sandy Soil",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        fieldName = "Red Acidic Hill Soil"
                                        phValue = 5.4f
                                        nitrogenValue = 90f
                                        moistureValue = 22f
                                        ocValue = 0.35f
                                    }
                            ) {
                                Text(
                                    text = if (isHindi) "लाल अम्लीय मिट्टी" else "Red Acidic Soil",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Field Name Input
                OutlinedTextField(
                    value = fieldName,
                    onValueChange = { fieldName = it },
                    label = {
                        Text(
                            text = if (isHindi) "खेत/प्लॉट का नाम (जैसे: उत्तर खेत #1)" else "Field/Plot Name (e.g. North Plot #1)",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Landscape, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                // Parameter 1: Soil pH Slider & Gauge
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = phColor, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isHindi) "मिट्टी pH स्तर (Soil pH):" else "Soil pH Level:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = phColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", phValue)} - $phCategory",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = phColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Slider(
                        value = phValue,
                        onValueChange = { phValue = it },
                        valueRange = 4.0f..9.5f,
                        steps = 54, // 0.1 increments
                        colors = SliderDefaults.colors(
                            thumbColor = phColor,
                            activeTrackColor = phColor,
                            inactiveTrackColor = phColor.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("4.0 (Very Acidic)", fontSize = 10.sp, color = Color(0xFFF57C00))
                        Text("7.0 (Neutral)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("9.5 (Highly Alkaline)", fontSize = 10.sp, color = Color(0xFFD32F2F))
                    }
                }

                // Parameter 2: Available Nitrogen (N) Level
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Grass, contentDescription = null, tint = Color(0xFF1B5E20), modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isHindi) "उपलब्ध नाइट्रोजन (N):" else "Available Nitrogen (N):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val nStatus = when {
                            nitrogenValue < 120f -> if (isHindi) "कम (<120 kg/ha)" else "Low (<120 kg/ha)"
                            nitrogenValue > 280f -> if (isHindi) "अत्यधिक (>280 kg/ha)" else "High (>280 kg/ha)"
                            else -> if (isHindi) "पर्याप्त (120-280 kg/ha)" else "Optimal (120-280 kg/ha)"
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${nitrogenValue.toInt()} kg/ha ($nStatus)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Slider(
                        value = nitrogenValue,
                        onValueChange = { nitrogenValue = it },
                        valueRange = 50f..350f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF2E7D32),
                            activeTrackColor = Color(0xFF2E7D32),
                            inactiveTrackColor = Color(0xFF2E7D32).copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Parameter 3: Soil Moisture (%)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isHindi) "मृदा नमी प्रतिशत (Moisture %):" else "Soil Moisture Level (%):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFE1F5FE)
                        ) {
                            Text(
                                text = "${moistureValue.toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0288D1),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Slider(
                        value = moistureValue,
                        onValueChange = { moistureValue = it },
                        valueRange = 10f..80f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF0288D1),
                            activeTrackColor = Color(0xFF0288D1),
                            inactiveTrackColor = Color(0xFF0288D1).copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // AI Soil Improvement Tips Live Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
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
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isHindi) "मृदा डॉक्टर विश्लेषण व सुधार सुझाव:" else "Soil Doctor Improvement Advisory:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Text(
                            text = liveAiTip,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )
                    }
                }

                // Save Log Button
                Button(
                    onClick = {
                        onSaveLog(
                            fieldName,
                            phValue.toDouble(),
                            nitrogenValue.toDouble(),
                            moistureValue.toDouble(),
                            ocValue.toDouble()
                        )
                        showSuccessBanner = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_soil_log_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White)
                        Text(
                            text = if (isHindi) "मृदा परीक्षण लॉग सहेजें" else "Save Soil Health Log",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            } else {
                // Soil Test History Records List
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "पिछले मृदा परीक्षण रिकॉर्ड:" else "Recorded Soil Tests History:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (soilLogs.isEmpty()) {
                        Text(
                            text = if (isHindi) "अभी कोई सहेजा हुआ मृदा परीक्षण रिकॉर्ड नहीं है।" else "No soil test records saved yet.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        soilLogs.take(5).forEach { log ->
                            val dateStr = remember(log.timestamp) {
                                SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(log.timestamp))
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = log.fieldName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = dateStr,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeleteLog(log.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color(0xFFD32F2F),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(shape = CircleShape, color = Color(0xFFE8F5E9)) {
                                            Text(
                                                text = "pH: ${log.phValue} (${log.phCategory})",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2E7D32),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Surface(shape = CircleShape, color = Color(0xFFE1F5FE)) {
                                            Text(
                                                text = "N: ${log.nitrogenKgHa.toInt()} kg/ha",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0288D1),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Surface(shape = CircleShape, color = Color(0xFFFFF3E0)) {
                                            Text(
                                                text = "Moisture: ${log.moisturePercent.toInt()}%",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE65100),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isHindi) log.aiTipHindi else log.aiTipEnglish,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(8.dp)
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
}
