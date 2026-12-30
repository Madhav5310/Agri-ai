package com.example.ui

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HyperlocalAlert
import com.example.viewmodel.AgriViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPrices: () -> Unit,
    onNavigateToDisease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isHindi by viewModel.isHindi.collectAsState()
    val alerts by viewModel.hyperlocalAlerts.collectAsState()

    // Alert Notification Preferences State
    val weatherAlertsEnabled by viewModel.weatherAlertsEnabled.collectAsState()
    val priceAlertsEnabled by viewModel.priceAlertsEnabled.collectAsState()
    val diseaseAlertsEnabled by viewModel.diseaseAlertsEnabled.collectAsState()

    // Local UI States
    var selectedCategory by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var showPreferencesSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var selectedAlertDetail by remember { mutableStateOf<HyperlocalAlert?>(null) }

    // Text To Speech Setup for Indian Farmers
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var currentlySpeakingAlertId by remember { mutableStateOf<Long?>(null) }

    DisposableEffect(context) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = if (isHindi) Locale("hi", "IN") else Locale.ENGLISH
                val result = ttsEngine?.setLanguage(locale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsEngine?.language = Locale.ENGLISH
                }
            }
        }
        ttsEngine = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val playTtsAudio: (HyperlocalAlert) -> Unit = { alert ->
        if (currentlySpeakingAlertId == alert.id) {
            ttsEngine?.stop()
            currentlySpeakingAlertId = null
        } else {
            ttsEngine?.stop()
            val textToSpeak = "${alert.title}. ${alert.message}"
            ttsEngine?.let { engine ->
                if (isHindi) engine.language = Locale("hi", "IN") else engine.language = Locale.ENGLISH
                engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "ALERT_${alert.id}")
                currentlySpeakingAlertId = alert.id
            }
        }
    }

    val shareAlertText: (HyperlocalAlert) -> Unit = { alert ->
        val shareBody = if (isHindi) {
            "🚨 *कृषि सूचना: ${alert.title}*\n\n${alert.message}\n\n📍 श्रेणी: ${alert.category}\n- Agri AI"
        } else {
            "🚨 *Agri Alert: ${alert.title}*\n\n${alert.message}\n\n📍 Category: ${alert.category}\n- Agri AI"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, alert.title)
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(Intent.createChooser(intent, if (isHindi) "सूचना शेयर करें" else "Share Alert via"))
    }

    // Filter Logic
    val unreadCount = remember(alerts) { alerts.count { !it.isRead } }

    val filteredAlerts = remember(alerts, selectedCategory, searchQuery) {
        alerts.filter { alert ->
            val matchesCategory = when (selectedCategory) {
                "ALL" -> true
                "UNREAD" -> !alert.isRead
                "WEATHER" -> alert.category.contains("Weather", ignoreCase = true) || alert.title.contains("Weather", ignoreCase = true) || alert.title.contains("मौसम", ignoreCase = true)
                "MANDI" -> alert.category.contains("Price", ignoreCase = true) || alert.category.contains("Mandi", ignoreCase = true) || alert.title.contains("मंडी", ignoreCase = true) || alert.title.contains("Spike", ignoreCase = true)
                "DISEASE" -> alert.category.contains("Disease", ignoreCase = true) || alert.title.contains("Disease", ignoreCase = true) || alert.title.contains("रोग", ignoreCase = true) || alert.title.contains("कीट", ignoreCase = true)
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) true else {
                alert.title.contains(searchQuery, ignoreCase = true) ||
                        alert.message.contains(searchQuery, ignoreCase = true) ||
                        alert.category.contains(searchQuery, ignoreCase = true)
            }

            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isHindi) "सूचनाएं" else "Notifications",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (unreadCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(start = 2.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "$unreadCount नई" else "$unreadCount new",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("notification_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // Search Toggle Icon
                    IconButton(
                        onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) searchQuery = ""
                        },
                        modifier = Modifier.testTag("notification_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search",
                            tint = if (isSearchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Preferences / Settings Bottom Sheet
                    IconButton(
                        onClick = { showPreferencesSheet = true },
                        modifier = Modifier.testTag("notification_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Notification Preferences",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Overflow Menu
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false }
                        ) {
                            if (unreadCount > 0) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DoneAll,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (isHindi) "सभी पढ़े चिन्हित करें" else "Mark all as read",
                                                fontSize = 13.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        viewModel.markAllAlertsAsRead()
                                        Toast.makeText(
                                            context,
                                            if (isHindi) "सभी सूचनाएं पढ़ी गईं" else "All marked as read",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }

                            DropdownMenuItem(
                                text = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isHindi) "डेमो अलर्ट टेस्ट करें" else "Send test alert",
                                            fontSize = 13.sp
                                        )
                                    }
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    viewModel.sendPushTestNotification(
                                        context = context,
                                        customTitle = if (isHindi) "📈 सोयाबीन भाव उछाल (+₹120)" else "📈 Soybean Price Surge (+₹120)",
                                        customMessage = if (isHindi) "इंदौर व गोंडल मंडी में ताजा भाव ₹4,780/क्विंटल पहुंचा। मांग में वृद्धि।" else "Indore & Gondal Mandi price reached ₹4,780/Qtl. High buyer demand."
                                    )
                                    Toast.makeText(
                                        context,
                                        if (isHindi) "🔔 फोन स्टेटस बार पर टेस्ट अलर्ट भेजा गया" else "🔔 Test alert sent to status bar",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )

                            if (alerts.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteSweep,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (isHindi) "सभी सूचनाएं हटाएं" else "Clear all alerts",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        viewModel.clearAlerts()
                                        Toast.makeText(
                                            context,
                                            if (isHindi) "सभी सूचनाएं साफ़ कर दी गईं" else "All alerts cleared",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.testTag("notifications_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Expandable Minimal Search Field
            AnimatedVisibility(
                visible = isSearchActive,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = if (isHindi) "अलर्ट, फसल या मंडी खोजें..." else "Search alerts, crops, mandis...",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("notification_search_input")
                        )
                    }
                }
            }

            // 2. Minimal Segmented Category Filter Pill Strip
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filterTabs = listOf(
                        FilterTabItem("ALL", if (isHindi) "सभी" else "All", alerts.size),
                        FilterTabItem("UNREAD", if (isHindi) "अपठित" else "Unread", unreadCount),
                        FilterTabItem("MANDI", if (isHindi) "📈 मंडी" else "📈 Mandi", null),
                        FilterTabItem("WEATHER", if (isHindi) "⛈️ मौसम" else "⛈️ Weather", null),
                        FilterTabItem("DISEASE", if (isHindi) "🌾 रोग" else "🌾 Disease", null)
                    )

                    items(filterTabs) { tab ->
                        val isSelected = selectedCategory == tab.id
                        val backgroundColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            label = "tab_bg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "tab_text"
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = backgroundColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = tab.id }
                                .testTag("filter_tab_${tab.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = textColor
                                )
                                if (tab.count != null && tab.count > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) Color.White.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = "${tab.count}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
            )

            // 3. Notifications List Feed or Clean Minimal Empty State
            if (filteredAlerts.isEmpty()) {
                MinimalEmptyAlertsView(
                    isHindi = isHindi,
                    isSearching = searchQuery.isNotEmpty(),
                    onResetSearch = {
                        searchQuery = ""
                        selectedCategory = "ALL"
                    },
                    onSendTestAlert = {
                        viewModel.sendPushTestNotification(
                            context = context,
                            customTitle = if (isHindi) "⛈️ तेज आंधी व वर्षा चेतावनी" else "⛈️ Squall & Rain Alert",
                            customMessage = if (isHindi) "अगले 24 घंटों में 35-45 किमी/घंटा तेज हवाएं संभावित। फसल में सिंचाई रोकें।" else "Squall 35-45 km/h predicted in 24 hrs. Postpone spray and field irrigation."
                        )
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredAlerts,
                        key = { it.id }
                    ) { alert ->
                        MinimalNotificationCard(
                            alert = alert,
                            isHindi = isHindi,
                            isSpeaking = currentlySpeakingAlertId == alert.id,
                            onPlayTts = { playTtsAudio(alert) },
                            onShare = { shareAlertText(alert) },
                            onToggleRead = {
                                if (alert.isRead) {
                                    // already read, keep read
                                } else {
                                    viewModel.markAlertAsRead(alert.id)
                                }
                            },
                            onClick = {
                                viewModel.markAlertAsRead(alert.id)
                                selectedAlertDetail = alert
                            },
                            onDismiss = {
                                if (currentlySpeakingAlertId == alert.id) {
                                    ttsEngine?.stop()
                                    currentlySpeakingAlertId = null
                                }
                                viewModel.deleteAlertById(alert.id)
                                Toast.makeText(
                                    context,
                                    if (isHindi) "सूचना हटाई गई" else "Alert dismissed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }
    }

    // 4. Alert Preferences / Control Bottom Sheet
    if (showPreferencesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPreferencesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            NotificationPreferencesContent(
                isHindi = isHindi,
                weatherAlertsEnabled = weatherAlertsEnabled,
                priceAlertsEnabled = priceAlertsEnabled,
                diseaseAlertsEnabled = diseaseAlertsEnabled,
                onToggleWeather = { viewModel.setWeatherAlertsEnabled(it) },
                onTogglePrice = { viewModel.setPriceAlertsEnabled(it) },
                onToggleDisease = { viewModel.setDiseaseAlertsEnabled(it) },
                onSendTestNotification = {
                    viewModel.sendPushTestNotification(context)
                    Toast.makeText(
                        context,
                        if (isHindi) "🔔 टेस्ट अलर्ट फोन स्टेटस बार पर भेजा गया" else "🔔 Test alert sent to status bar",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onClose = { showPreferencesSheet = false }
            )
        }
    }

    // 5. Rich Detail Bottom Sheet on Click
    selectedAlertDetail?.let { alert ->
        ModalBottomSheet(
            onDismissRequest = { selectedAlertDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AlertDetailSheetContent(
                alert = alert,
                isHindi = isHindi,
                isSpeaking = currentlySpeakingAlertId == alert.id,
                onPlayTts = { playTtsAudio(alert) },
                onShare = { shareAlertText(alert) },
                onDelete = {
                    if (currentlySpeakingAlertId == alert.id) {
                        ttsEngine?.stop()
                        currentlySpeakingAlertId = null
                    }
                    viewModel.deleteAlertById(alert.id)
                    selectedAlertDetail = null
                    Toast.makeText(context, if (isHindi) "हटाया गया" else "Deleted", Toast.LENGTH_SHORT).show()
                },
                onNavigateAction = {
                    selectedAlertDetail = null
                    if (alert.category.contains("Price", ignoreCase = true) || alert.category.contains("Mandi", ignoreCase = true)) {
                        onNavigateToPrices()
                    } else if (alert.category.contains("Disease", ignoreCase = true)) {
                        onNavigateToDisease()
                    }
                }
            )
        }
    }
}

private data class FilterTabItem(
    val id: String,
    val label: String,
    val count: Int?
)

/**
 * Ultra-minimalist, sleek notification card with:
 * - Subtle M3 surface and 0.5dp border
 * - Glowing unread dot indicator
 * - 1-tap Voice Audio (TTS)
 * - 1-tap WhatsApp Share
 * - Smooth swipe to dismiss
 */
@Composable
fun MinimalNotificationCard(
    alert: HyperlocalAlert,
    isHindi: Boolean,
    isSpeaking: Boolean,
    onPlayTts: () -> Unit,
    onShare: () -> Unit,
    onToggleRead: () -> Unit,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }

    val isWarning = alert.category.contains("Weather", ignoreCase = true) || alert.category.contains("Disease", ignoreCase = true)
    val isPrice = alert.category.contains("Price", ignoreCase = true) || alert.category.contains("Mandi", ignoreCase = true)

    val icon: ImageVector = when {
        alert.category.contains("Weather", ignoreCase = true) -> Icons.Default.WbSunny
        isPrice -> Icons.Default.TrendingUp
        alert.category.contains("Disease", ignoreCase = true) -> Icons.Default.Eco
        else -> Icons.Default.NotificationsActive
    }

    val themeColor = when {
        alert.category.contains("Weather", ignoreCase = true) -> Color(0xFFE65100) // Amber orange
        isPrice -> Color(0xFF2E7D32) // Emerald Green
        alert.category.contains("Disease", ignoreCase = true) -> Color(0xFFD32F2F) // Crimson
        else -> Color(0xFF1976D2) // Blue
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
    ) {
        // Red Dismiss Background reveal during drag
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = if (offsetX > 0) Arrangement.Start else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isHindi) "हटाएं" else "Delete",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Foreground Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        offsetX += delta
                    },
                    onDragStopped = {
                        if (offsetX.absoluteValue > dismissThresholdPx) {
                            onDismiss()
                        } else {
                            offsetX = 0f
                        }
                    }
                )
                .clickable { onClick() }
                .testTag("notification_card_${alert.id}"),
            shape = RoundedCornerShape(16.dp),
            color = if (!alert.isRead) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (!alert.isRead) 1.dp else 0.5.dp,
                color = if (!alert.isRead) {
                    themeColor.copy(alpha = 0.4f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header Row: Category Badge + Timestamp + Unread Dot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = themeColor.copy(alpha = 0.12f),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = alert.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatTimestamp(alert.timestamp, isHindi),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )

                        if (!alert.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(themeColor, CircleShape)
                            )
                        }
                    }
                }

                // Title
                Text(
                    text = alert.title,
                    fontSize = 14.sp,
                    fontWeight = if (!alert.isRead) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Message snippet
                Text(
                    text = alert.message,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Minimal Action Strip: [🔊 सुनें] [📲 शेयर] [✓ पढ़ा]
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                    modifier = Modifier.padding(top = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // TTS Audio Play/Stop Button
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSpeaking) themeColor.copy(alpha = 0.15f) else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPlayTts() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read Aloud",
                                    tint = if (isSpeaking) themeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isSpeaking) (if (isHindi) "रोकें" else "Stop") else (if (isHindi) "सुनें" else "Listen"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSpeaking) themeColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // WhatsApp Share Action
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onShare() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isHindi) "शेयर" else "Share",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Mark as read pill if unread
                    if (!alert.isRead) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleRead() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Mark Read",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isHindi) "पढ़ा" else "Read",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Minimal Clean Empty State
 */
@Composable
private fun MinimalEmptyAlertsView(
    isHindi: Boolean,
    isSearching: Boolean,
    onResetSearch: () -> Unit,
    onSendTestAlert: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Search else Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isSearching) {
                    if (isHindi) "कोई परिणाम नहीं मिला" else "No matching alerts"
                } else {
                    if (isHindi) "सब कुछ सामान्य है" else "All Caught Up"
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isSearching) {
                    if (isHindi) "कृपया अन्य शब्द से खोजें या फ़िल्टर साफ़ करें।" else "Try searching with different keywords or clear filters."
                } else {
                    if (isHindi)
                        "आपके क्षेत्र व खेत के लिए इस समय कोई नई मौसम, मंडी या रोग चेतावनी नहीं है।"
                    else
                        "No urgent weather hazards, mandi price fluctuations, or crop alerts right now."
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isSearching) {
                OutlinedButton(
                    onClick = onResetSearch,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = if (isHindi) "फ़िल्टर हटाएं" else "Clear Filter", fontSize = 12.sp)
                }
            } else {
                Button(
                    onClick = onSendTestAlert,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "टेस्ट अलर्ट भेजकर देखें" else "Send Test Alert",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Modern Notification Preferences Modal Sheet
 */
@Composable
private fun NotificationPreferencesContent(
    isHindi: Boolean,
    weatherAlertsEnabled: Boolean,
    priceAlertsEnabled: Boolean,
    diseaseAlertsEnabled: Boolean,
    onToggleWeather: (Boolean) -> Unit,
    onTogglePrice: (Boolean) -> Unit,
    onToggleDisease: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isHindi) "अलर्ट प्राथमिकताएं" else "Alert Preferences",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isHindi) "चुनें कि कौन-से कृषि अपडेट्स आपको मिलें" else "Choose which farming alerts you receive",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

        // Toggle 1: Extreme Weather
        PreferenceToggleItem(
            icon = Icons.Default.WbSunny,
            iconColor = Color(0xFFE65100),
            title = if (isHindi) "मौसम एवं वर्षा चेतावनियां" else "Severe Weather Advisories",
            subtitle = if (isHindi) "ओलावृष्टि, तेज आंधी, शीत लहर व भारी बारिश के पूर्व अलर्ट" else "Advance warnings for storms, hail, frost & heavy rain",
            checked = weatherAlertsEnabled,
            onCheckedChange = onToggleWeather
        )

        // Toggle 2: Mandi Price Spikes
        PreferenceToggleItem(
            icon = Icons.Default.TrendingUp,
            iconColor = Color(0xFF2E7D32),
            title = if (isHindi) "मंडी भाव में उछाल व उतार-चढ़ाव" else "Mandi Price Volatility",
            subtitle = if (isHindi) "सोयाबीन, गेहूं, चना आदि में भारी भाव बदलाव पर तुरंत सूचना" else "Immediate alerts on sharp price surges or drops",
            checked = priceAlertsEnabled,
            onCheckedChange = onTogglePrice
        )

        // Toggle 3: Pest & Disease Outbreaks
        PreferenceToggleItem(
            icon = Icons.Default.Eco,
            iconColor = Color(0xFFD32F2F),
            title = if (isHindi) "फसल रोग व कीट प्रकोप" else "Pest & Crop Disease Outbreaks",
            subtitle = if (isHindi) "आसपास के खेतों में फॉल आर्मीवर्म व तना छेदक के प्रकोप की सूचना" else "Real-time alerts for local pest lures & fungal attacks",
            checked = diseaseAlertsEnabled,
            onCheckedChange = onToggleDisease
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Action Button: Send Test Status Bar Push
        OutlinedButton(
            onClick = onSendTestNotification,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isHindi) "सिस्टम पुश नोटिफिकेशन टेस्ट करें" else "Test System Push Notification",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PreferenceToggleItem(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

/**
 * Detailed Alert Bottom Sheet
 */
@Composable
private fun AlertDetailSheetContent(
    alert: HyperlocalAlert,
    isHindi: Boolean,
    isSpeaking: Boolean,
    onPlayTts: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onNavigateAction: () -> Unit
) {
    val isWarning = alert.category.contains("Weather", ignoreCase = true) || alert.category.contains("Disease", ignoreCase = true)
    val isPrice = alert.category.contains("Price", ignoreCase = true) || alert.category.contains("Mandi", ignoreCase = true)

    val themeColor = when {
        alert.category.contains("Weather", ignoreCase = true) -> Color(0xFFE65100)
        isPrice -> Color(0xFF2E7D32)
        alert.category.contains("Disease", ignoreCase = true) -> Color(0xFFD32F2F)
        else -> Color(0xFF1976D2)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Category Pill & Timestamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = themeColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = alert.category,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = formatTimestamp(alert.timestamp, isHindi),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Title
        Text(
            text = alert.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Message
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = alert.message,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(14.dp)
            )
        }

        // Actionable Kisan Advice Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = themeColor.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isHindi) "किसान मित्र की सलाह" else "Kisan Mitr Recommendation",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                }

                val advisory = when {
                    isPrice -> if (isHindi)
                        "मंडी में भाव ऊंचे रहने पर निकटतम केंद्र पर लॉट बुक करें अथवा न्यूनतम समर्थन मूल्य का मिलान करें।"
                    else
                        "Mandi price is favorable. Check nearby mandis and lock in dispatch before supply peaks."
                    isWarning -> if (isHindi)
                        "खेत में जल निकास नालियां साफ़ रखें तथा तेज हवा/बारिश के दौरान कोई भी रासायनिक छिड़काव न करें।"
                    else
                        "Clear field drainage trenches and suspend chemical foliar spraying during inclement weather."
                    else -> if (isHindi)
                        "नियमित फसल निगरानी रखें एवं किसी भी लक्षण पर तुरंत AI रोग स्कैनर से जांच करें।"
                    else
                        "Maintain routine crop telemetry and scan leaves with the Disease AI diagnostic tool."
                }

                Text(
                    text = advisory,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Voice TTS & Share Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onPlayTts,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSpeaking) (if (isHindi) "रोकें" else "Stop") else (if (isHindi) "पूरी सलाह सुनें" else "Listen Audio"),
                    fontSize = 12.sp
                )
            }

            OutlinedButton(
                onClick = onShare,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "व्हाट्सएप शेयर" else "Share Alert",
                    fontSize = 12.sp
                )
            }
        }

        // Primary Contextual Action Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = if (isHindi) "हटाएं" else "Delete", fontSize = 12.sp)
            }

            Button(
                onClick = onNavigateAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier.weight(1f)
            ) {
                val btnLabel = when {
                    isPrice -> if (isHindi) "मंडी बाज़ार देखें" else "Open Mandi Bazaar"
                    alert.category.contains("Disease", ignoreCase = true) -> if (isHindi) "फसल डॉक्टर खोलें" else "Open Crop Doctor"
                    else -> if (isHindi) "समझ आ गया" else "Got It"
                }
                Text(text = btnLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long, isHindi: Boolean): String {
    if (timestamp <= 0) return if (isHindi) "अभी" else "Just now"
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 2 -> if (isHindi) "अभी" else "Just now"
        minutes < 60 -> if (isHindi) "${minutes}m पहले" else "${minutes}m ago"
        hours < 24 -> if (isHindi) "${hours}h पहले" else "${hours}h ago"
        days < 7 -> if (isHindi) "${days}d पहले" else "${days}d ago"
        else -> {
            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}
