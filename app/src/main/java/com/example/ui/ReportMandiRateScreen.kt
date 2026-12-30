package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportMandiRateScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val userName by viewModel.userName.collectAsState()

    var cropName by remember { mutableStateOf("Wheat (गेहूं)") }
    var pricePerQuintal by remember { mutableStateOf("") }
    var mandiName by remember { mutableStateOf(userLocation.ifEmpty { "Indore APMC Mandi" }) }
    var qualityGrade by remember { mutableStateOf("Grade A (उत्तम)") }
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val popularCrops = listOf(
        "Wheat (गेहूं)",
        "Soybean (सोयाबीन)",
        "Mustard (सरसों)",
        "Garlic (लहसुन)",
        "Onion (प्याज)",
        "Cotton (कपास)",
        "Gram (चना)",
        "Potato (आलू)"
    )

    val qualityGrades = listOf(
        "Grade A (उत्तम)" to if (isHindi) "उत्तम (Grade A)" else "Grade A (Super)",
        "FAQ (मध्यम)" to if (isHindi) "मध्यम (FAQ)" else "FAQ (Medium)",
        "Lower (साधारण)" to if (isHindi) "साधारण (Fair)" else "Fair (Lower)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "मंडी लाइव भाव दर्ज करें" else "Report Live Mandi Rate",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isHindi) "सत्यापित भाव सीधे डेटाबेस में जुड़ेंगे" else "Directly updates live mandi prices",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = {
                            val priceVal = pricePerQuintal.toDoubleOrNull() ?: 0.0
                            if (priceVal > 0 && cropName.isNotBlank() && mandiName.isNotBlank()) {
                                val fullNotes = "${qualityGrade} • ${notes.ifBlank { "मंडी नीलामी में सत्यापित दर" }}"
                                // 1. Save directly into live Mandi Price Room Table!
                                viewModel.reportMandiPrice(
                                    cropName = cropName,
                                    mandiName = mandiName,
                                    currentPrice = priceVal,
                                    notes = fullNotes,
                                    state = userLocation
                                )
                                // 2. Also publish to community feed for fellow farmers!
                                viewModel.addCommunityNewsPost(
                                    title = if (isHindi)
                                        "मंडी लाइव रिपोर्ट: $cropName @ ₹${priceVal.toInt()}/क्विंटल ($mandiName)"
                                    else
                                        "Live Mandi Rate: $cropName @ ₹${priceVal.toInt()}/Qtl ($mandiName)",
                                    content = if (isHindi)
                                        "आज $mandiName में $cropName की नीलामी ₹${priceVal.toInt()} प्रति क्विंटल रही। गुणवत्ता: $qualityGrade। टिप्पणी: ${notes.ifBlank { "मंडी में अच्छी आवक दर्ज की गई।" }}"
                                    else
                                        "Live auction rate for $cropName at $mandiName recorded at ₹${priceVal.toInt()} per quintal. Quality: $qualityGrade. Notes: ${notes.ifBlank { "Steady arrivals recorded." }}",
                                    category = "Mandi Update",
                                    cropTag = cropName.takeWhile { it != ' ' && it != '(' },
                                    authorName = if (userName.isNotBlank()) userName else "किसान साथी",
                                    authorLocation = mandiName
                                )
                                onNavigateBack()
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_mandi_rate_button")
                            .touchFeedback(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (isHindi) "मंडी डेटाबेस में सबमिट करें" else "Submit Verified Mandi Rate",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live verification banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = if (isHindi) "किसान-सत्यापित मंडी भाव (Crowdsourced)" else "Farmer-Verified Live Prices",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isHindi)
                                "आपके द्वारा दर्ज भाव ऐप की लाइव मंडी सूची और साथी किसानों के साथ तुरंत साझा किए जाएंगे।"
                            else
                                "Rates you submit update the live app mandi catalog and community feed immediately.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Quick crop selector chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHindi) "फसल चुनें:" else "Select Crop:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(popularCrops) { crop ->
                        val isSelected = cropName == crop
                        FilterChip(
                            selected = isSelected,
                            onClick = { cropName = crop },
                            label = { Text(crop, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Price Field
            OutlinedTextField(
                value = pricePerQuintal,
                onValueChange = {
                    pricePerQuintal = it
                    if (showError) showError = false
                },
                label = { Text(if (isHindi) "आज का भाव (रु / क्विंटल) *" else "Today's Rate (₹ / Quintal) *") },
                placeholder = { Text("उदा. 2450") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = showError && (pricePerQuintal.toDoubleOrNull() ?: 0.0) <= 0,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Mandi Name Field
            OutlinedTextField(
                value = mandiName,
                onValueChange = {
                    mandiName = it
                    if (showError) showError = false
                },
                label = { Text(if (isHindi) "मंडी का नाम / APMC *" else "Mandi / APMC Name *") },
                placeholder = { Text("उदा. इंदौर APMC मंडी / नीमच मंडी") },
                isError = showError && mandiName.isBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Quality Grade Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHindi) "गुणवत्ता ग्रेड (Quality Grade):" else "Quality Grade:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    qualityGrades.forEach { (gradeKey, gradeLabel) ->
                        val isSelected = qualityGrade == gradeKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { qualityGrade = gradeKey },
                            label = { Text(gradeLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }

            // Notes / Remarks Field
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (isHindi) "अतिरिक्त प्रेक्षण / आवक स्थिति" else "Arrival & Quality Notes") },
                placeholder = {
                    Text(
                        if (isHindi)
                            "उदा. सुपर क्वालिटी सॉर्टेड माल, 15000 बोरी आवक, दाम में तेजी"
                        else
                            "e.g. High arrival, premium moisture content, strong bidding"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            if (showError) {
                Text(
                    text = if (isHindi) "कृपया सही भाव (₹/क्विंटल) और मंडी का नाम भरें।" else "Please enter a valid rate and mandi name.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
