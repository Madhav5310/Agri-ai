package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GovtSchemeInfo
import com.example.data.repository.CropAdvisoryDataProvider
import com.example.ui.components.AgriHeroBanner
import com.example.ui.components.BannerPriority
import com.example.ui.components.SmartFertilizerCalculatorDialog
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: AgriViewModel,
    onNavigateToPrices: () -> Unit,
    onNavigateToDisease: () -> Unit,
    onNavigateToPest: () -> Unit,
    onNavigateToChat: () -> Unit = {},
    onNavigateToAgronomyDesk: () -> Unit = {},
    onNavigateToWeatherReport: () -> Unit = {},
    onNavigateToManageCrops: () -> Unit = {},
    onNavigateToFertilizerCalculator: () -> Unit = {},
    onNavigateToSchemeDetail: (GovtSchemeInfo?) -> Unit = {},
    onNavigateToFarmLedger: () -> Unit = {},
    onNavigateToCropDiary: () -> Unit = {},
    onNavigateToFarmInventory: () -> Unit = {},
    onNavigateToTankMix: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val prices by viewModel.mandiPrices.collectAsState()
    val alerts by viewModel.hyperlocalAlerts.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val currentUserName by viewModel.userName.collectAsState()
    val myCrops by viewModel.myCrops.collectAsState()
    val weatherAdvisoryText by viewModel.weatherAdvisory.collectAsState()
    val weatherTempText by viewModel.weatherTemp.collectAsState()
    val isWeatherSunnyValue by viewModel.isWeatherSunny.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    val scrollState = rememberScrollState()
    var showOnlyMyCrops by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Dynamic Hero Banner with Weather, Alerts & Primary CTA
        AgriHeroBanner(
            isHindi = isHindi,
            userName = if (currentUserName.isNotBlank()) currentUserName else (if (isHindi) "किसान मित्र" else "Farmer Friend"),
            userLocation = if (userLocation.isNotBlank()) userLocation else "Delhi-NCR APMC Region",
            weatherTemp = if (weatherTempText.isNotBlank()) weatherTempText else "38°C",
            weatherAdvisory = if (weatherAdvisoryText.isNotBlank()) weatherAdvisoryText else "Dry & Hot Winds • Irrigate Cotton Immediately",
            isSunny = isWeatherSunnyValue,
            unreadAlerts = alerts,
            mandiPrices = prices,
            onPrimaryCtaClick = { priority ->
                when (priority) {
                    BannerPriority.CRITICAL_ALERT -> onNavigateToDisease()
                    BannerPriority.MARKET_OPPORTUNITY -> onNavigateToPrices()
                    BannerPriority.WEATHER_ADVISORY -> onNavigateToWeatherReport()
                    BannerPriority.DAILY_INSIGHT -> onNavigateToAgronomyDesk()
                }
            },
            onNavigateToPrices = onNavigateToPrices,
            onNavigateToDisease = onNavigateToDisease,
            onAlertClick = { onNavigateToWeatherReport() },
            onSyncClick = { viewModel.refreshData() }
        )

        // 2. Smart Farmer Dock (2x2 Farm Management Grid) - Primary Elegant Toolset
        SmartKrishiToolkitRow(
            isHindi = isHindi,
            onNavigateToFarmLedger = onNavigateToFarmLedger,
            onNavigateToCropDiary = onNavigateToCropDiary,
            onNavigateToFarmInventory = onNavigateToFarmInventory,
            onNavigateToTankMix = onNavigateToTankMix
        )

        // 4. Clean Horizontal Market Highlights Carousel
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Markets",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) "🌾 बाजार भाव" else "🌾 Market Rates",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (showOnlyMyCrops) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showOnlyMyCrops = !showOnlyMyCrops }
                    ) {
                        Text(
                            text = if (isHindi) "⭐ मेरी फसलें (${myCrops.size})" else "⭐ My Crops (${myCrops.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showOnlyMyCrops) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateToManageCrops() }
                    ) {
                        Text(
                            text = if (isHindi) "⚙️ चुनें" else "⚙️ Edit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = if (isHindi) "सभी ➔" else "All ➔",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { onNavigateToPrices() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            val highlightPrices = remember(prices, myCrops, showOnlyMyCrops) {
                if (showOnlyMyCrops && myCrops.isNotEmpty()) {
                    prices.filter { myCrops.contains(it.cropName) }
                } else {
                    // Prioritize pinned crops first, then top market rates
                    val pinned = prices.filter { myCrops.contains(it.cropName) }
                    val others = prices.filterNot { myCrops.contains(it.cropName) }
                    (pinned + others).take(8)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(highlightPrices, key = { it.id }) { price ->
                    val isPinned = myCrops.contains(price.cropName)
                    val isUp = price.priceChange >= 0
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                viewModel.selectPriceId(price.id)
                                onNavigateToPrices()
                            },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Row 1: Hero Price + Trend Badge (TOP HIERARCHY as requested)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "₹${price.currentPrice.toInt()}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "/ Qtl",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isUp) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                ) {
                                    Text(
                                        text = "${if (isUp) "+" else ""}${price.priceChange.toInt()}${if (isUp) "▲" else "▼"}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isUp) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Row 2: Crop Name
                            Text(
                                text = price.cropName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Row 3: Mandi Name & Action Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = price.mandiName,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = if (isHindi) "विवरण →" else "Details →",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Crop Reminders Widget
        CropScheduleReminderWidget(
            isHindi = isHindi,
            onNavigateToCropDiary = onNavigateToCropDiary
        )

        // 6. Smart Fertilizer & Soil Nutrition Calculator Widget
        FertilizerCalculatorWidget(
            isHindi = isHindi,
            myCrops = myCrops,
            onNavigateToFertilizerCalculator = onNavigateToFertilizerCalculator
        )

        // 7. Government Schemes & Subsidies Section
        GovtSchemesSection(
            isHindi = isHindi,
            onNavigateToSchemeDetail = onNavigateToSchemeDetail
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Utility functions for Audio TTS Reader & WhatsApp Quick Share
fun shareToWhatsApp(context: Context, text: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(sendIntent)
    } catch (e: Exception) {
        val chooser = Intent.createChooser(Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }, "Share Advisory via")
        context.startActivity(chooser)
    }
}

private var globalTts: TextToSpeech? = null
fun speakAudio(context: Context, text: String) {
    if (globalTts == null) {
        globalTts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                globalTts?.language = Locale("hi", "IN")
                globalTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "KisanMitraTTS")
            }
        }
    } else {
        globalTts?.stop()
        globalTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "KisanMitraTTS")
    }
}

data class UserReminderItem(
    val id: String = System.currentTimeMillis().toString() + (0..99).random(),
    val dayText: String,
    val title: String,
    val statusText: String,
    var isDone: Boolean = false
)

@Composable
fun CropScheduleReminderWidget(
    isHindi: Boolean,
    onNavigateToCropDiary: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("crop_user_reminders_prefs", Context.MODE_PRIVATE) }

    fun saveReminders(list: List<UserReminderItem>) {
        val encoded = list.joinToString(";;;") { "${it.id}:::${it.dayText}:::${it.title}:::${it.statusText}:::${it.isDone}" }
        prefs.edit().putString("saved_reminders_data", encoded).apply()
    }

    fun loadReminders(): List<UserReminderItem> {
        val raw = prefs.getString("saved_reminders_data", null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(";;;").mapNotNull { entry ->
            val parts = entry.split(":::")
            if (parts.size >= 5) {
                UserReminderItem(
                    id = parts[0],
                    dayText = parts[1],
                    title = parts[2],
                    statusText = parts[3],
                    isDone = parts[4].toBoolean()
                )
            } else null
        }
    }

    var reminders by remember { mutableStateOf(loadReminders()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with proper weight so button is never squished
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "📅 फसल रिमाइंडर्स" else "📅 Crop Reminders",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "समय पर सिंचाई व स्प्रे का रिमाइंडर रखें" else "Timely alerts for irrigation & sprays",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = if (isHindi) "जोड़ें" else "Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            if (reminders.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "No reminders",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = if (isHindi) "कोई सक्रिय फसल रिमाइंडर नहीं है" else "No active crop reminders",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = if (isHindi) "रिमाइंडर जोड़ें" else "Add Reminder", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onNavigateToCropDiary,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Article, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = if (isHindi) "खेत डायरी" else "Field Diary", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminders.forEach { item ->
                        CropReminderItem(
                            item = item,
                            isHindi = isHindi,
                            onToggle = {
                                val updated = reminders.map { if (it.id == item.id) it.copy(isDone = !it.isDone) else it }
                                reminders = updated
                                saveReminders(updated)
                            },
                            onDelete = {
                                val updated = reminders.filter { it.id != item.id }
                                reminders = updated
                                saveReminders(updated)
                            },
                            onSpeak = {
                                speakAudio(context, if (isHindi) "${item.dayText} का रिमाइंडर: ${item.title}" else "Reminder for ${item.dayText}: ${item.title}")
                            },
                            onShare = {
                                shareToWhatsApp(context, "🌾 *Kisan Mitra Reminder*: ${item.title} (${item.dayText}) - ${item.statusText}!")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var titleInput by remember { mutableStateOf("") }
        var dayInput by remember { mutableStateOf(if (isHindi) "15वां दिन" else "Day 15") }
        var statusInput by remember { mutableStateOf(if (isHindi) "आज देय" else "Due Today") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = if (isHindi) "नया फसल रिमाइंडर जोड़ें" else "Add Crop Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text(text = if (isHindi) "कार्य का नाम (जैसे: सिंचाई)" else "Task Name (e.g. Irrigation)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dayInput,
                        onValueChange = { dayInput = it },
                        label = { Text(text = if (isHindi) "दिन/समय (जैसे: 25वां दिन)" else "Day/Timing (e.g. Day 25)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = statusInput,
                        onValueChange = { statusInput = it },
                        label = { Text(text = if (isHindi) "स्थिति (जैसे: आगामी)" else "Status (e.g. Upcoming)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            val updated = reminders + UserReminderItem(
                                dayText = dayInput,
                                title = titleInput,
                                statusText = statusInput,
                                isDone = false
                            )
                            reminders = updated
                            saveReminders(updated)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(text = if (isHindi) "जोड़ें" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(text = if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun CropReminderItem(
    item: UserReminderItem,
    isHindi: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onSpeak: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(14.dp),
        color = if (item.isDone) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (item.isDone) Color(0xFFA5D6A7) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (item.isDone) Color(0xFF2E7D32) else Color(0xFFE65100)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isDone) Icons.Default.CheckCircle else Icons.Default.AccessTime,
                    contentDescription = "Status",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.dayText} • ${item.statusText}",
                    fontSize = 10.sp,
                    color = if (item.isDone) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen Audio",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color(0xFF128C7E),
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FertilizerCalculatorWidget(
    isHindi: Boolean,
    myCrops: Set<String>,
    onNavigateToFertilizerCalculator: () -> Unit = {}
) {
    var showFullCalculatorDialog by remember { mutableStateOf(false) }

    val availableCrops = if (myCrops.isNotEmpty()) myCrops.toList() else listOf("Wheat", "Soybean", "Mustard", "Garlic", "Tomato")
    var selectedCrop by remember(myCrops) { mutableStateOf(myCrops.firstOrNull() ?: "Wheat") }
    var acresCount by remember { mutableIntStateOf(2) }

    val cropList = availableCrops.map { cropName ->
        val label = when {
            cropName.contains("Wheat", ignoreCase = true) || cropName.contains("गेहूं", ignoreCase = true) -> if (isHindi) "🌾 गेहूं" else "🌾 Wheat"
            cropName.contains("Soybean", ignoreCase = true) || cropName.contains("सोयाबीन", ignoreCase = true) -> if (isHindi) "🫘 सोयाबीन" else "🫘 Soybean"
            cropName.contains("Mustard", ignoreCase = true) || cropName.contains("सरसों", ignoreCase = true) -> if (isHindi) "🌻 सरसों" else "🌻 Mustard"
            cropName.contains("Garlic", ignoreCase = true) || cropName.contains("लहसुन", ignoreCase = true) -> if (isHindi) "🧄 लहसुन" else "🧄 Garlic"
            cropName.contains("Tomato", ignoreCase = true) || cropName.contains("टमाटर", ignoreCase = true) -> if (isHindi) "🍅 टमाटर" else "🍅 Tomato"
            else -> "🌱 $cropName"
        }
        cropName to label
    }

    val baseFormula = when {
        selectedCrop.contains("Wheat", ignoreCase = true) || selectedCrop.contains("गेहूं", ignoreCase = true) -> Triple(2.0, 1.0, 0.5)
        selectedCrop.contains("Soybean", ignoreCase = true) || selectedCrop.contains("सोयाबीन", ignoreCase = true) -> Triple(0.5, 1.0, 0.5)
        selectedCrop.contains("Mustard", ignoreCase = true) || selectedCrop.contains("सरसों", ignoreCase = true) -> Triple(1.5, 1.0, 0.5)
        selectedCrop.contains("Garlic", ignoreCase = true) || selectedCrop.contains("लहसुन", ignoreCase = true) -> Triple(2.5, 1.5, 1.0)
        selectedCrop.contains("Tomato", ignoreCase = true) || selectedCrop.contains("टमाटर", ignoreCase = true) -> Triple(3.0, 1.5, 1.0)
        else -> Triple(2.0, 1.0, 0.5)
    }

    val finalUreaBags = baseFormula.first * acresCount
    val finalDapBags = baseFormula.second * acresCount
    val finalMopBags = baseFormula.third * acresCount

    val totalUreaStr = "%.1f".format(finalUreaBags).removeSuffix(".0")
    val totalDapStr = "%.1f".format(finalDapBags).removeSuffix(".0")
    val totalMopStr = "%.1f".format(finalMopBags).removeSuffix(".0")

    val totalFertilizerCost = (finalUreaBags * 266.50) + (finalDapBags * 1350.00) + (finalMopBags * 1700.00)
    val primaryGreen = Color(0xFF2E7D32)

    if (showFullCalculatorDialog) {
        SmartFertilizerCalculatorDialog(
            isHindi = isHindi,
            myCrops = myCrops,
            initialCrop = selectedCrop,
            initialAcres = acresCount,
            onDismiss = { showFullCalculatorDialog = false }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with weighted left side so badge never overflows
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(primaryGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = primaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "🧪 खाद व पोषण कैलकुलेटर" else "🧪 Fertilizer Calculator",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "यूरिया, डीएपी, पोटाश व लागत अनुमान" else "Urea, DAP, Potash & cost estimate",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = primaryGreen.copy(alpha = 0.12f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigateToFertilizerCalculator() }
                ) {
                    Text(
                        text = if (isHindi) "विस्तार ➔" else "Full Plan ➔",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // 1. Crop Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isHindi) "१. फसल चुनें:" else "1. Select Crop:",
                    fontSize = 12.sp,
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
                            label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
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
                    text = if (isHindi) "२. खेत का क्षेत्रफल:" else "2. Farm Area:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { if (acresCount > 1) acresCount-- },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = "$acresCount ${if (isHindi) "एकड़" else "Acre(s)"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = { if (acresCount < 50) acresCount++ },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 3. Quick Summary Bag Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = if (isHindi) "यूरिया" else "Urea", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        Text(text = "$totalUreaStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B5E20), maxLines = 1)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF3E0),
                    border = BorderStroke(1.dp, Color(0xFFFFCC80))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = if (isHindi) "डीएपी" else "DAP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        Text(text = "$totalDapStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFFE65100), maxLines = 1)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE3F2FD),
                    border = BorderStroke(1.dp, Color(0xFF90CAF9))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = if (isHindi) "पोटाश" else "Potash", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                        Text(text = "$totalMopStr ${if (isHindi) "बोरी" else "Bags"}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF0D47A1), maxLines = 1)
                    }
                }
            }

            // Total Cost Preview & Open Sheet Button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = primaryGreen.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, primaryGreen.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isHindi) "अनुमानित कुल लागत:" else "Estimated Cost:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )
                        Text(
                            text = "₹${String.format("%,.0f", totalFertilizerCost)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryGreen
                        )
                    }

                    Button(
                        onClick = { onNavigateToFertilizerCalculator() },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isHindi) "सटीक शेड्यूल देखें 🧪" else "View Full Plan 🧪",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GovtSchemesSection(
    isHindi: Boolean,
    onNavigateToSchemeDetail: (GovtSchemeInfo?) -> Unit = {}
) {
    val context = LocalContext.current
    val allSchemes = remember { CropAdvisoryDataProvider.GOVT_SCHEMES_LIST }

    var selectedCategory by remember { mutableStateOf("All") }
    var expandedSchemeId by remember { mutableStateOf<String?>(null) }
    var showAllSchemesDialog by remember { mutableStateOf(false) }
    val checkedDocsMap = remember { mutableStateMapOf<String, Boolean>() }

    val categories = listOf(
        "All" to if (isHindi) "🌟 सभी योजनाएं" else "🌟 All Schemes",
        "Yuva & Startup" to if (isHindi) "🧑‍🌾 युवा एग्री-उद्यमी" else "🧑‍🌾 Youth & AIF",
        "Cash & Insurance" to if (isHindi) "💸 पीएम-किसान व बीमा" else "💸 PM-Kisan & Bima",
        "Machinery & Solar" to if (isHindi) "🚜 यंत्र व सोलर" else "🚜 Machinery & Solar"
    )

    val filteredSchemes = remember(selectedCategory) {
        allSchemes.filter { scheme ->
            (selectedCategory == "All") || (scheme.category == selectedCategory)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFF1565C0).copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Main Header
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1565C0).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "📜 सरकारी कृषि योजनाएं" else "📜 Sarkari Krishi Schemes",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "पीएम-किसान, फसल बीमा व सब्सिडी पोर्टल" else "Verified PM-Kisan, crop insurance & subsidies",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { (catKey, catLabel) ->
                    val isSelected = selectedCategory == catKey
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = catKey },
                        label = {
                            Text(
                                text = catLabel,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Top 3 Schemes on Dashboard
            val topSchemes = remember(filteredSchemes) { filteredSchemes.take(3) }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topSchemes.forEach { scheme ->
                    val isExpanded = expandedSchemeId == scheme.id

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF1565C0).copy(alpha = 0.1f),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Text(
                                        text = "📰 ${scheme.pressNewsSource}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1565C0),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF1B5E20).copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isHindi) scheme.badgeHi else scheme.badgeEn,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1B5E20),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (isHindi) scheme.titleHi else scheme.titleEn,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "🎯 ${if (isHindi) "लाभ:" else "Benefit:"} ${if (isHindi) scheme.benefitHi else scheme.benefitEn}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        expandedSchemeId = if (isExpanded) null else scheme.id
                                    },
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isExpanded)
                                                (if (isHindi) "संक्षिप्त करें" else "Show Less")
                                            else
                                                (if (isHindi) "दस्तावेज व प्रक्रिया" else "Docs & Steps"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onNavigateToSchemeDetail(scheme) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) "पूरा विवरण" else "Details",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                                    val docList = if (isHindi) scheme.requiredDocsHi else scheme.requiredDocsEn
                                    if (docList.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = if (isHindi) "📋 आवश्यक दस्तावेज:" else "📋 Required Documents:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            docList.forEach { doc ->
                                                val key = "${scheme.id}_$doc"
                                                val isChecked = checkedDocsMap[key] ?: false
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(if (isChecked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface)
                                                        .clickable { checkedDocsMap[key] = !isChecked }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(if (isChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (isChecked) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = doc,
                                                        fontSize = 11.sp,
                                                        color = if (isChecked) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF1565C0),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    try {
                                                        val url = if (scheme.portalName.startsWith("http")) scheme.portalName else "https://${scheme.portalName}"
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.OpenInNew,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (isHindi) "पोर्टल खोलें (${scheme.portalName})" else "Open Portal (${scheme.portalName})",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Button to View All Schemes inside Modal Dialog
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1565C0).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF1565C0).copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAllSchemesDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = null,
                                tint = Color(0xFF1565C0),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isHindi) "सभी ${filteredSchemes.size} सरकारी योजनाएं देखें" else "View All ${filteredSchemes.size} Government Schemes",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1565C0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAllSchemesDialog) {
        AlertDialog(
            onDismissRequest = { showAllSchemesDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = Color(0xFF1565C0)
                    )
                    Text(
                        text = if (isHindi) "सभी सरकारी योजनाएं (${filteredSchemes.size})" else "All Government Schemes (${filteredSchemes.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Box(modifier = Modifier.fillMaxHeight(0.75f)) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredSchemes) { scheme ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (isHindi) scheme.titleHi else scheme.titleEn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🎯 ${if (isHindi) scheme.benefitHi else scheme.benefitEn}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            showAllSchemesDialog = false
                                            onNavigateToSchemeDetail(scheme)
                                        },
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) "पूर्ण विवरण खोलें" else "Open Details",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllSchemesDialog = false }) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        )
    }
}

@Composable
fun SmartKrishiToolkitRow(
    isHindi: Boolean,
    onNavigateToFarmLedger: () -> Unit,
    onNavigateToCropDiary: () -> Unit,
    onNavigateToFarmInventory: () -> Unit,
    onNavigateToTankMix: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isHindi) "🍎 क्विक फार्म डॉक" else "🍎 Quick Farm Dock",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (isHindi) "त्वरित टूल्स" else "Quick Tools",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Apple-style Sleek 2x2 Farm Dock with responsive weight
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DockPillTile(
                    title = if (isHindi) "फसल डायरी" else "Crop Diary",
                    subtitle = if (isHindi) "खाता व नोट्स" else "Notes & Log",
                    icon = Icons.Default.Article,
                    iconTint = Color(0xFFE65100),
                    iconBgColor = Color(0xFFE65100).copy(alpha = 0.12f),
                    onClick = onNavigateToCropDiary,
                    testTag = "toolkit_crop_diary_btn",
                    modifier = Modifier.weight(1f)
                )

                DockPillTile(
                    title = if (isHindi) "बही खाता" else "Farm Ledger",
                    subtitle = if (isHindi) "आय-व्यय" else "Profit/Loss",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = Color(0xFF2E7D32),
                    iconBgColor = Color(0xFF2E7D32).copy(alpha = 0.12f),
                    onClick = onNavigateToFarmLedger,
                    testTag = "toolkit_farm_ledger_btn",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DockPillTile(
                    title = if (isHindi) "स्प्रे गाइड" else "Spray Mix",
                    subtitle = if (isHindi) "15L घोल टैंक" else "15L Tank Mix",
                    icon = Icons.Default.Science,
                    iconTint = Color(0xFF1565C0),
                    iconBgColor = Color(0xFF1565C0).copy(alpha = 0.12f),
                    onClick = onNavigateToTankMix,
                    testTag = "toolkit_tank_mix_btn",
                    modifier = Modifier.weight(1f)
                )

                DockPillTile(
                    title = if (isHindi) "स्टॉक रजिस्टर" else "Stock Log",
                    subtitle = if (isHindi) "खाद व बीज" else "Fertilizer/Seed",
                    icon = Icons.Default.Inventory2,
                    iconTint = Color(0xFF6A1B9A),
                    iconBgColor = Color(0xFF6A1B9A).copy(alpha = 0.12f),
                    onClick = onNavigateToFarmInventory,
                    testTag = "toolkit_farm_inventory_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun DockPillTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(18.dp))
            .touchFeedback(scaleDown = 0.94f) { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MinimalServiceTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    iconBgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .touchFeedback(scaleDown = 0.95f) { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
