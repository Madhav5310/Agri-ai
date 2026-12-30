package com.example.ui

import android.content.Context
import android.content.Intent
import com.example.ui.components.touchFeedback

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.MandiPrice
import com.example.ui.components.InteractiveMandiTrendGraph
import com.example.ui.components.KisanMitraHubCard
import com.example.ui.components.MandiPriceTargetTrackerCard
import com.example.ui.components.PersonalizedCropAdvisoryCard
import com.example.viewmodel.AgriViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MandiMarketScreen(
    viewModel: AgriViewModel,
    onNavigateToReportRate: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val prices by viewModel.mandiPrices.collectAsState()
    val selectedId by viewModel.selectedPriceId.collectAsState()
    val isRefreshing by viewModel.isPriceRefreshing.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val weatherTemp by viewModel.weatherTemp.collectAsState()
    val priceTargetAlerts by viewModel.priceTargetAlerts.collectAsState()
    val context = LocalContext.current

    val selectedPrice = prices.find { it.id == selectedId } ?: prices.firstOrNull()
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()

    // Filters state
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedCropFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMandiChip by remember { mutableStateOf("All Mandis") }

    // Alerted commodities set
    var alertCommodities by remember { mutableStateOf(setOf<String>()) }

    // Profit Calculator state
    var calcQuantity by remember { mutableFloatStateOf(25f) } // Quintals
    var transportRatePerKm by remember { mutableFloatStateOf(15f) } // ₹ per km per quintal

    // Price Report Modal State
    var showReportBottomSheet by remember { mutableStateOf(false) }
    var formCropName by remember { mutableStateOf("Soybean (सोयाबीन)") }
    var formMandiName by remember { mutableStateOf("") }
    var formStateName by remember { mutableStateOf("Madhya Pradesh") }
    var formCurrentPrice by remember { mutableStateOf("") }
    var formPriceChange by remember { mutableStateOf("150") }
    var formTrendDescription by remember { mutableStateOf("") }
    var formAiSuggestion by remember { mutableStateOf("Wait") }

    // Toast alert state
    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3500)
            toastMessage = null
        }
    }

    // Filtered commodity list
    val filteredPrices = remember(prices, selectedCategory, selectedCropFilter, searchQuery, selectedMandiChip) {
        prices.filter { item ->
            val matchesCrop = if (selectedCropFilter == "All") true else {
                item.cropName.contains(selectedCropFilter, ignoreCase = true)
            }

            val matchesCategory = when (selectedCategory) {
                "Vegetables", "सब्जियां" -> item.cropName.contains("Onion", true) || item.cropName.contains("Potato", true) || item.cropName.contains("Tomato", true) || item.cropName.contains("Garlic", true) || item.cropName.contains("Ginger", true) || item.cropName.contains("Chilli", true) || item.cropName.contains("Cauliflower", true) || item.cropName.contains("Brinjal", true) || item.cropName.contains("प्याज़", true) || item.cropName.contains("आलू", true) || item.cropName.contains("टमाटर", true) || item.cropName.contains("लहसुन", true) || item.cropName.contains("अदरक", true) || item.cropName.contains("मिर्च", true) || item.cropName.contains("गोभी", true) || item.cropName.contains("बैंगन", true)
                "Grains", "अनाज" -> item.cropName.contains("Wheat", true) || item.cropName.contains("Rice", true) || item.cropName.contains("Paddy", true) || item.cropName.contains("Maize", true) || item.cropName.contains("Jowar", true) || item.cropName.contains("Bajra", true) || item.cropName.contains("गेहूं", true) || item.cropName.contains("धान", true) || item.cropName.contains("चावल", true) || item.cropName.contains("मक्का", true) || item.cropName.contains("ज्वार", true) || item.cropName.contains("बाजरा", true)
                "Pulses", "दलहन" -> item.cropName.contains("Chana", true) || item.cropName.contains("Gram", true) || item.cropName.contains("Arhar", true) || item.cropName.contains("Toor", true) || item.cropName.contains("Tur", true) || item.cropName.contains("Moong", true) || item.cropName.contains("Urad", true) || item.cropName.contains("चना", true) || item.cropName.contains("अरहर", true) || item.cropName.contains("तूर", true) || item.cropName.contains("मूंग", true) || item.cropName.contains("उड़द", true)
                "Oilseeds", "तिलहन" -> item.cropName.contains("Soybean", true) || item.cropName.contains("Mustard", true) || item.cropName.contains("Sarson", true) || item.cropName.contains("Groundnut", true) || item.cropName.contains("Peanut", true) || item.cropName.contains("सोयाबीन", true) || item.cropName.contains("सरसों", true) || item.cropName.contains("मूंगफली", true)
                "Spices", "मसाले" -> item.cropName.contains("Turmeric", true) || item.cropName.contains("Haldi", true) || item.cropName.contains("Cumin", true) || item.cropName.contains("Jeera", true) || item.cropName.contains("Coriander", true) || item.cropName.contains("Dhaniya", true) || item.cropName.contains("हल्दी", true) || item.cropName.contains("जीरा", true) || item.cropName.contains("धनिया", true)
                "Cash Crops", "नगदी" -> item.cropName.contains("Cotton", true) || item.cropName.contains("Sugarcane", true) || item.cropName.contains("कपास", true) || item.cropName.contains("गन्ना", true)
                "Fruits", "फल" -> item.cropName.contains("Apple", true) || item.cropName.contains("Banana", true) || item.cropName.contains("Pomegranate", true) || item.cropName.contains("Mango", true) || item.cropName.contains("Anar", true) || item.cropName.contains("Aam", true) || item.cropName.contains("Kela", true) || item.cropName.contains("सेब", true) || item.cropName.contains("केला", true) || item.cropName.contains("अनार", true) || item.cropName.contains("आम", true)
                else -> true
            }

            val matchesSearch = searchQuery.isBlank() ||
                    item.cropName.contains(searchQuery, ignoreCase = true) ||
                    item.mandiName.contains(searchQuery, ignoreCase = true) ||
                    item.state.contains(searchQuery, ignoreCase = true)

            val matchesMandiChip = selectedMandiChip == "All Mandis" || item.mandiName.contains(selectedMandiChip.replace(" Mandi", "").replace(" APMC", ""), ignoreCase = true)

            matchesCrop && matchesCategory && matchesSearch && matchesMandiChip
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "मंडी भाव" else "Mandi Rates",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Rates : ${filteredPrices.size}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.refreshPrices() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(if (isHindi) "भाव खोजें..." else "Search rates...", fontSize = 13.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToReportRate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(bottom = 76.dp)
                    .testTag("report_mandi_price_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Text(
                        text = if (isHindi) "रिपोर्ट भाव" else "Report Rate",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category Quick Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val categories = if (isHindi) 
                    listOf("All", "अनाज", "सब्जियां", "दलहन", "तिलहन", "फल", "मसाले")
                else 
                    listOf("All", "Grains", "Vegetables", "Pulses", "Oilseeds", "Fruits", "Spices")
                
                items(categories) { cat ->
                    val isSel = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCategory = cat }
                    ) {
                        Text(
                            text = cat,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // 4. Featured Spotlight Card for Selected Commodity
            selectedPrice?.let { item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MandiCommodityHeroCard(
                        item = item,
                        isHindi = isHindi,
                        onSetAlert = { cropId ->
                            alertCommodities = if (alertCommodities.contains(cropId)) {
                                toastMessage = if (isHindi) "भाव अलर्ट बंद किया गया" else "Price alert turned off"
                                alertCommodities - cropId
                            } else {
                                toastMessage = if (isHindi) "भाव अलर्ट ऑन! भाव में बदलाव होने पर सूचना मिलेगी" else "Price alert activated for ${item.cropName}"
                                alertCommodities + cropId
                            }
                        },
                        isAlertSet = alertCommodities.contains(item.id)
                    )
                }
            }

            // Farmer Net Profit & Transport Calculator Card
            selectedPrice?.let { item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MandiNetProfitCalculatorCard(
                        cropName = item.cropName,
                        mandiName = item.mandiName,
                        currentPrice = item.currentPrice,
                        isHindi = isHindi,
                        quantity = calcQuantity,
                        onQuantityChanged = { calcQuantity = it },
                        transportRate = transportRatePerKm,
                        onTransportRateChanged = { transportRatePerKm = it }
                    )
                }
            }

            // All Live APMC Commodity Rates Section Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isHindi) "मंडी भाव तालिका" else "Mandi Rates",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "${filteredPrices.size} " + (if (isHindi) "फसलें" else "crops"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Commodity Rates Cards Grid/List
            if (filteredPrices.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FilterList, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                        Text(
                            text = if (isHindi) "कोई फसल नहीं मिली" else "No matching Mandi price records found",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isHindi) "कृपया खोज या फ़िल्टर बदलें" else "Try clearing your search query or choosing another category filter.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    filteredPrices.forEach { item ->
                        MandiPriceItemCard(
                            item = item,
                            isSelected = item.id == selectedPrice?.id,
                            isHindi = isHindi,
                            isAlertSet = alertCommodities.contains(item.id),
                            onSelect = { viewModel.selectPriceId(item.id) },
                            onToggleAlert = { cropId ->
                                alertCommodities = if (alertCommodities.contains(cropId)) {
                                    toastMessage = if (isHindi) "भाव अलर्ट बंद किया गया" else "Price alert turned off"
                                    alertCommodities - cropId
                                } else {
                                    toastMessage = if (isHindi) "भाव अलर्ट ऑन!" else "Price alert activated for ${item.cropName}"
                                    alertCommodities + cropId
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTabs(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    isHindi: Boolean
) {
    val categories = if (isHindi) {
        listOf("All" to "सभी 🌾", "Grains" to "अनाज 🌾", "Pulses" to "दलहन 🫘", "Vegetables" to "सब्जियां 🥦", "Oilseeds" to "तिलहन 🌻", "Spices" to "मसाले 🌶️", "Cash Crops" to "नगदी फसलें 🪙", "Fruits" to "फल 🍎")
    } else {
        listOf("All" to "All 🌾", "Grains" to "Cereals 🌾", "Pulses" to "Pulses 🫘", "Vegetables" to "Vegetables 🥦", "Oilseeds" to "Oilseeds 🌻", "Spices" to "Spices 🌶️", "Cash Crops" to "Cash Crops 🪙", "Fruits" to "Fruits 🍎")
    }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { (key, label) ->
            val isSel = selectedCategory == key || selectedCategory == label
            Surface(
                shape = CircleShape,
                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .touchFeedback(scaleDown = 0.92f) { onCategorySelected(key) }
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MandiCommodityHeroCard(
    item: MandiPrice,
    isHindi: Boolean,
    onSetAlert: (String) -> Unit,
    isAlertSet: Boolean
) {
    val isUp = item.priceChange >= 0
    val trendColor = if (isUp) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Crop & Mandi Name + Alert Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = getCropEmoji(item.cropName), fontSize = 22.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.cropName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                            Text(
                                text = "${item.mandiName}, ${item.state}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val context = LocalContext.current
                    IconButton(
                        onClick = {
                            shareMandiRate(context, item.cropName, item.mandiName, item.currentPrice, item.priceChange, isHindi)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Rate",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onSetAlert(item.id) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isAlertSet) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = if (isAlertSet) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = "Alert",
                            tint = if (isAlertSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Rate & Change Highlight Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isHindi) "वर्तमान मंडी भाव" else "Current APMC Rate",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "₹${item.currentPrice.toInt()}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/ ${if (isHindi) "क्विंटल" else "Qtl"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = trendColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, trendColor.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isUp) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${if (isUp) "+" else ""}₹${item.priceChange.toInt()} " + (if (isHindi) "आज" else "today"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = trendColor
                        )
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

            // AI Recommendation Banner & Prediction Targets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.ShowChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isHindi) "मंडी सलाह (Market Action):" else "Market Action Advice:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val adviceColor = when (item.aiSuggestion.lowercase()) {
                    "sell now", "बेचें" -> Color(0xFFC62828)
                    "wait", "रुके" -> Color(0xFF2E7D32)
                    else -> MaterialTheme.colorScheme.primary
                }

                Surface(
                    shape = CircleShape,
                    color = adviceColor,
                    contentColor = Color.White
                ) {
                    Text(
                        text = item.aiSuggestion.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // Price Targets (3-Day & 7-Day Target Badges)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TargetBox(
                    title = if (isHindi) "3-दिन लक्ष्य" else "3-Day Target",
                    price = "₹${item.p3Day.toInt()}",
                    modifier = Modifier.weight(1f)
                )
                TargetBox(
                    title = if (isHindi) "7-दिन लक्ष्य" else "7-Day Target",
                    price = "₹${item.p7Day.toInt()}",
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Trend Graph Canvas
            Text(
                text = if (isHindi) "7-दिवसीय मूल्य रुझान ग्राफ" else "7-Day Price Trajectory Chart",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val pricesList = remember(item) {
                val past = item.priceHistoryCsv.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                if (past.size >= 3) past else listOf(item.currentPrice - 200, item.currentPrice - 100, item.currentPrice, item.p3Day, item.p7Day)
            }

            MandiPriceCanvasGraph(
                prices = pricesList,
                lineColor = trendColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )

            // Market Note
            Text(
                text = "💡 ${item.trendDescription}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun TargetBox(
    title: String,
    price: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            Text(text = price, fontSize = 15.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MandiPriceCanvasGraph(
    prices: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (prices.size < 2) return

    val minVal = prices.minOrNull() ?: 1000.0
    val maxVal = prices.maxOrNull() ?: 5000.0
    val range = (maxVal - minVal).coerceAtLeast(1.0)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 20f

        val points = prices.mapIndexed { index, value ->
            val x = padding + (index.toFloat() / (prices.size - 1)) * (width - 2 * padding)
            val normalizedY = ((value - minVal) / range).toFloat()
            val y = height - padding - normalizedY * (height - 2 * padding)
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val p1 = points[i - 1]
                val p2 = points[i]
                val cx = (p1.x + p2.x) / 2
                cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(points.last().x, height - padding)
            lineTo(points.first().x, height - padding)
            close()
        }

        // Draw Fill Gradient
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), lineColor.copy(alpha = 0.01f))
            )
        )

        // Draw Path Stroke
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw Dots and Values
        points.forEachIndexed { index, pt ->
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
        }
    }
}

@Composable
private fun MandiNetProfitCalculatorCard(
    cropName: String,
    mandiName: String,
    currentPrice: Double,
    isHindi: Boolean,
    quantity: Float,
    onQuantityChanged: (Float) -> Unit,
    transportRate: Float,
    onTransportRateChanged: (Float) -> Unit
) {
    val grossRevenue = currentPrice * quantity
    val estimatedMandiFee = grossRevenue * 0.01 // 1% mandi cess
    val estimatedTransportCost = transportRate * quantity * 25 // 25 km avg distance
    val netEarnings = grossRevenue - estimatedMandiFee - estimatedTransportCost

    var isCalculatorExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { isCalculatorExpanded = !isCalculatorExpanded }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "शुद्ध कमाई कैलकुलेटर (${quantity.toInt()} Qtl)" else "Net Profit Calculator (${quantity.toInt()} Qtl)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cropName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "₹${netEarnings.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF2E7D32)
                    )
                    Icon(
                        imageVector = if (isCalculatorExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isCalculatorExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "मात्रा चुनें:" else "Select Quantity:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(10f, 25f, 50f, 100f).forEach { q ->
                                val isSel = quantity == q
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    contentColor = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onQuantityChanged(q) }
                                ) {
                                    Text(text = "${q.toInt()} Qtl", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = if (isHindi) "कुल बिक्री मूल्य:" else "Gross Revenue:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "₹${grossRevenue.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = if (isHindi) "परिवहन व मंडी शुल्क (~1%):" else "Transport & Mandi Fee (~1%):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "-₹${(estimatedMandiFee + estimatedTransportCost).toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }
    }
}

@Composable
private fun MandiPriceItemCard(
    item: MandiPrice,
    isSelected: Boolean,
    isHindi: Boolean,
    isAlertSet: Boolean,
    onSelect: () -> Unit,
    onToggleAlert: (String) -> Unit
) {
    val isUp = item.priceChange >= 0
    val trendColor = if (isUp) Color(0xFF2E7D32) else Color(0xFFC62828)
    var isExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onSelect() }
            .testTag("mandi_price_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Icon, Name, Mandi and Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = getCropEmoji(item.cropName), fontSize = 22.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.cropName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.mandiName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${item.currentPrice.toInt()}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = trendColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "${if (isUp) "+" else ""}₹${item.priceChange.toInt()} ${if (isUp) "▲" else "▼"}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = trendColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Quick Status Pill & "More Details" Toggle Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val adviceBg = when (item.aiSuggestion.lowercase()) {
                    "sell now", "बेचें" -> Color(0xFFC62828).copy(alpha = 0.12f)
                    "wait", "रुके" -> Color(0xFF2E7D32).copy(alpha = 0.12f)
                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                }
                val adviceColor = when (item.aiSuggestion.lowercase()) {
                    "sell now", "बेचें" -> Color(0xFFC62828)
                    "wait", "रुके" -> Color(0xFF2E7D32)
                    else -> MaterialTheme.colorScheme.primary
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = adviceBg
                ) {
                    Text(
                        text = "💡 ${item.aiSuggestion}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = adviceColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.clickable { isExpanded = !isExpanded }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isExpanded) (if (isHindi) "कम विवरण ▲" else "Less ▲") else (if (isHindi) "अधिक विवरण ▼" else "More Details ▼"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Expanded In-Depth Details Section
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // 3-Day & 7-Day Targets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TargetBox(
                            title = if (isHindi) "3-दिन लक्ष्य" else "3-Day Target",
                            price = "₹${item.p3Day.toInt()}",
                            modifier = Modifier.weight(1f)
                        )
                        TargetBox(
                            title = if (isHindi) "7-दिन लक्ष्य" else "7-Day Target",
                            price = "₹${item.p7Day.toInt()}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 7-Day Price Trajectory Chart
                    Text(
                        text = if (isHindi) "7-दिवसीय मूल्य रुझान ग्राफ" else "7-Day Price Trajectory Chart",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val pricesList = remember(item) {
                        val past = item.priceHistoryCsv.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                        if (past.size >= 3) past else listOf(item.currentPrice - 200, item.currentPrice - 100, item.currentPrice, item.p3Day, item.p7Day)
                    }

                    MandiPriceCanvasGraph(
                        prices = pricesList,
                        lineColor = trendColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    // Market Trend Insight Note
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = "💡 ${item.trendDescription}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    // Action buttons: Share & Set Alert
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                shareMandiRate(context, item.cropName, item.mandiName, item.currentPrice, item.priceChange, isHindi)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHindi) "शेयर करें" else "Share Rate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onToggleAlert(item.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAlertSet) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                                contentColor = if (isAlertSet) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(
                                if (isAlertSet) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Alert",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isAlertSet) (if (isHindi) "अलर्ट ऑन" else "Alert On") else (if (isHindi) "भाव अलर्ट" else "Set Alert"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getCropEmoji(cropName: String): String {
    val name = cropName.lowercase()
    return when {
        name.contains("onion") || name.contains("प्याज़") -> "🧅"
        name.contains("potato") || name.contains("आलू") -> "🥔"
        name.contains("tomato") || name.contains("टमाटर") -> "🍅"
        name.contains("garlic") || name.contains("लहसुन") -> "🧄"
        name.contains("ginger") || name.contains("adrak") || name.contains("अदरक") -> "🫚"
        name.contains("chilli") || name.contains("मिर्च") -> "🌶️"
        name.contains("cauliflower") || name.contains("गोभी") -> "🥦"
        name.contains("brinjal") || name.contains("eggplant") || name.contains("बैंगन") -> "🍆"
        name.contains("wheat") || name.contains("गेहूं") -> "🌾"
        name.contains("basmati") || name.contains("बासमती") || name.contains("rice") || name.contains("paddy") || name.contains("धान") || name.contains("चावल") -> "🍚"
        name.contains("maize") || name.contains("corn") || name.contains("मक्का") -> "🌽"
        name.contains("jowar") || name.contains("ज्वार") -> "🌾"
        name.contains("bajra") || name.contains("बाजरा") -> "🌾"
        name.contains("chana") || name.contains("gram") || name.contains("चना") -> "🫘"
        name.contains("arhar") || name.contains("toor") || name.contains("tur") || name.contains("तूर") || name.contains("अरहर") -> "🫘"
        name.contains("moong") || name.contains("मूंग") -> "🫘"
        name.contains("urad") || name.contains("उड़द") -> "🫘"
        name.contains("soybean") || name.contains("सोयाबीन") -> "🫘"
        name.contains("mustard") || name.contains("sarson") || name.contains("सरसों") -> "🌻"
        name.contains("groundnut") || name.contains("peanut") || name.contains("मूंगफली") -> "🥜"
        name.contains("turmeric") || name.contains("haldi") || name.contains("हल्दी") -> "🟡"
        name.contains("cumin") || name.contains("jeera") || name.contains("जीरा") -> "🟤"
        name.contains("coriander") || name.contains("dhaniya") || name.contains("धनिया") -> "🌿"
        name.contains("cotton") || name.contains("कपास") -> "☁️"
        name.contains("sugarcane") || name.contains("गन्ना") -> "🎋"
        name.contains("apple") || name.contains("सेब") -> "🍎"
        name.contains("banana") || name.contains("केला") -> "🍌"
        name.contains("pomegranate") || name.contains("anar") || name.contains("अनार") -> "🔴"
        name.contains("mango") || name.contains("alphonso") || name.contains("aam") || name.contains("आम") -> "🥭"
        else -> "🌱"
    }
}

private fun shareMandiRate(context: Context, cropName: String, mandiName: String, price: Number, change: Number, isHindi: Boolean) {
    val shareText = if (isHindi) {
        "🌾 Agri AI बाज़ार भाव अपडेट:\nफसल: $cropName\nमंडी: $mandiName\nवर्तमान भाव: ₹$price / क्विंटल\nबदलाव: ${if (change.toFloat() >= 0) "+$change%" else "$change%"}\n\nAgri AI ऐप से शेयर किया गया।"
    } else {
        "🌾 Agri AI Market Price Update:\nCrop: $cropName\nMandi: $mandiName\nCurrent Rate: ₹$price / Quintal\nChange: ${if (change.toFloat() >= 0) "+$change%" else "$change%"}\n\nShared via Agri AI App."
    }
    val intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(intent, if (isHindi) "बाज़ार भाव शेयर करें" else "Share Mandi Rate"))
}
