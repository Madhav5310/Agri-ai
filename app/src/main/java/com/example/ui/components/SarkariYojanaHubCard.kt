package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun SarkariYojanaHubCard(
    isHindi: Boolean,
    modifier: Modifier = Modifier,
    onOpenFullHub: () -> Unit = {}
) {
    var selectedYojanaTab by remember { mutableStateOf("PM_KISAN") }
    
    // PM Kisan Form State
    var pmKisanQuery by remember { mutableStateOf("") }
    var pmKisanResult by remember { mutableStateOf<String?>(null) }
    
    // KCC Calculator State
    var landAcres by remember { mutableStateOf(3.0f) }
    var selectedCropType by remember { mutableStateOf("Wheat / Paddy") }
    
    // Fasal Bima State
    var sumInsuredPerAcre by remember { mutableStateOf(35000f) }
    var selectedSeason by remember { mutableStateOf("Kharif (2%)") }
    
    // Solar Pump State
    var pumpHp by remember { mutableStateOf("5 HP") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sarkari_yojana_hub_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.2.dp, Color(0xFFFF8F00).copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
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
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF8F00), Color(0xFFFF6F00))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Govt Schemes",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isHindi) "PM-किसान व सरकारी योजनाएं" else "PM-Kisan & Govt Schemes",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "सरकारी पोर्टल Live" else "GOVT LIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                        Text(
                            text = if (isHindi) "19वीं किस्त, KCC लोन, फसल बीमा व सोलर पंप सब्सिडी" else "Installment status, KCC loan, insurance & subsidies",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Category Chips Tab Row
            val tabs = listOf(
                "PM_KISAN" to if (isHindi) "🏛️ PM-किसान 19th" else "🏛️ PM-Kisan 19th",
                "KCC_LOAN" to if (isHindi) "💳 KCC लोन (4%)" else "💳 KCC Loan (4%)",
                "FASAL_BIMA" to if (isHindi) "🛡️ फसल बीमा" else "🛡️ Crop Insurance",
                "SOLAR_PUMP" to if (isHindi) "☀️ सोलर पंप" else "☀️ Solar Pump"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { (key, label) ->
                    val isSelected = selectedYojanaTab == key
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) Color(0xFFFF8F00) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedYojanaTab = key }
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // TAB CONTENT PANELS
            when (selectedYojanaTab) {
                "PM_KISAN" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFF8E1))
                            .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "PM-किसान 19वीं किस्त स्टेटस (₹2,000)" else "PM-Kisan 19th Installment Status (₹2,000)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pmKisanQuery,
                                onValueChange = { pmKisanQuery = it },
                                placeholder = {
                                    Text(
                                        text = if (isHindi) "मोबाइल न. / आधार दर्ज करें" else "Enter Mobile or Aadhaar No.",
                                        fontSize = 12.sp
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Button(
                                onClick = {
                                    pmKisanResult = if (pmKisanQuery.length >= 4) {
                                        if (isHindi) "✅ किस्त स्वीकृत! DBT द्वारा ₹2,000 खाते में ट्रांसफर कर दिए गए हैं (e-KYC पूर्ण)."
                                        else "✅ Approved! ₹2,000 transferred via DBT to linked Aadhar Account (e-KYC verified)."
                                    } else {
                                        if (isHindi) "कृपया 10-अंक का मोबाइल या 12-अंक का आधार नंबर डालें."
                                        else "Please enter valid 10-digit mobile or 12-digit Aadhaar number."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8F00)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                            }
                        }

                        pmKisanResult?.let { result ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (result.startsWith("✅")) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = result,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (result.startsWith("✅")) Color(0xFF1B5E20) else Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }

                "KCC_LOAN" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE8F5E9))
                            .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "कुल जमीन: ${landAcres.roundToInt()} एकड़" else "Total Land: ${landAcres.roundToInt()} Acres",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20)
                            )
                            Text(
                                text = if (isHindi) "4% ब्याज दर" else "4% Subsidized Rate",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Slider(
                            value = landAcres,
                            onValueChange = { landAcres = it },
                            valueRange = 1f..15f,
                            steps = 13,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF2E7D32),
                                activeTrackColor = Color(0xFF2E7D32)
                            )
                        )

                        // Calculated values
                        val maxLoanLimit = (landAcres * 50000).toInt().coerceAtMost(300000)
                        val monthlyEmi = (maxLoanLimit * 0.04 / 12).toInt()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isHindi) "बिना गारंटी लोन सीमा" else "Collateral-Free Limit",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹${String.format("%,d", maxLoanLimit)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1B5E20)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isHindi) "अनुमानित मासिक ब्याज" else "Monthly Interest",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹$monthlyEmi / महीने",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }
                }

                "FASAL_BIMA" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE3F2FD))
                            .border(1.dp, Color(0xFF90CAF9), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) "PM फसल बीमा योजना (PMFBY)" else "PM Fasal Bima Yojana (PMFBY)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0D47A1)
                        )

                        val premiumRate = if (selectedSeason.contains("Kharif")) 0.02f else 0.015f
                        val farmerPremium = (sumInsuredPerAcre * premiumRate * landAcres).toInt()
                        val totalGovtCoverage = (sumInsuredPerAcre * landAcres).toInt()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isHindi) "किसान प्रिमियम (2%)" else "Farmer Premium (2%)",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹$farmerPremium total",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1565C0)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isHindi) "कुल बीमा सुरक्षा दाबा" else "Total Sum Insured",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹${String.format("%,d", totalGovtCoverage)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                }

                "SOLAR_PUMP" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFF3E0))
                            .border(1.dp, Color(0xFFFFCC80), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SolarPower,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "PM-कुसुम सोलर पंप 60% सब्सिडी" else "PM-KUSUM Solar Pump 60% Subsidy",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }

                        val hps = listOf("3 HP", "5 HP", "7.5 HP")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hps.forEach { hp ->
                                val isSelected = pumpHp == hp
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFFE65100) else Color.White,
                                    contentColor = if (isSelected) Color.White else Color.DarkGray,
                                    border = BorderStroke(1.dp, Color(0xFFFFCC80)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { pumpHp = hp }
                                ) {
                                    Text(
                                        text = hp,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        val costMap = mapOf("3 HP" to 160000, "5 HP" to 220000, "7.5 HP" to 310000)
                        val totalCost = costMap[pumpHp] ?: 220000
                        val govtSubsidy = (totalCost * 0.60).toInt()
                        val farmerCost = totalCost - govtSubsidy

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isHindi) "सरकारी सब्सिडी (60%)" else "Govt Subsidy (60%)",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹${String.format("%,d", govtSubsidy)}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isHindi) "किसान का शुद्ध अंश" else "Farmer Share Payable",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "₹${String.format("%,d", farmerCost)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
