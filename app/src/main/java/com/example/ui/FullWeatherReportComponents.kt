package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/**
 * Interactive Agri AI Card with custom tap scale micro-interaction.
 */
@Composable
fun InteractiveAgriAiCard(
    title: String,
    description: String,
    badgeText: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    iconBgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = tween(120),
        label = "card_scale"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .shadow(8.dp, RoundedCornerShape(22.dp), spotColor = contentColor.copy(alpha = 0.4f))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.5.dp, contentColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(contentColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Open Desk",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * Compact Weather Card showing temperature, forecast note, and humidity.
 */
@Composable
fun CompactWeatherCard(
    userLocation: String,
    weatherTemp: String,
    weatherAdvisory: String,
    isSunny: Boolean,
    isHindi: Boolean,
    onOpenFullWeatherReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayLocation = if (userLocation.isNotBlank() && userLocation != "Location Pending") userLocation else "Delhi-NCR APMC Region"
    val tempText = if (weatherTemp.isNotBlank()) weatherTemp else "38°C"
    val advisoryText = if (weatherAdvisory.isNotBlank()) weatherAdvisory else (if (isHindi) "शुष्क व गर्म हवाएं • कपास सिंचाई तुरंत करें" else "Dry & Hot Winds • Irrigate Cotton Immediately")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenFullWeatherReport() }
            .testTag("compact_weather_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 40.dp)
            ) {
                Text(
                    text = if (isHindi) "स्थानीय डेटा • क्षेत्रीय मौसम" else "LOCALIZED DATA • REGIONAL WEATHER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = displayLocation,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$tempText • $advisoryText",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Top Right Sun Icon
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = "Regional Weather Sun",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(34.dp)
            )
        }
    }
}

/** Alias for backward compatibility */
@Composable
fun DynamicWeatherCarouselBanner(
    userLocation: String,
    weatherTemp: String,
    weatherAdvisory: String,
    isSunny: Boolean,
    isHindi: Boolean,
    onOpenFullWeatherReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompactWeatherCard(
        userLocation = userLocation,
        weatherTemp = weatherTemp,
        weatherAdvisory = weatherAdvisory,
        isSunny = isSunny,
        isHindi = isHindi,
        onOpenFullWeatherReport = onOpenFullWeatherReport,
        modifier = modifier
    )
}

@Composable
private fun WeatherSlideLiveSummary(
    weatherTemp: String,
    weatherAdvisory: String,
    isSunny: Boolean,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = weatherTemp,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isSunny) "SUNNY ☀️" else "HUMID ☁️",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = weatherAdvisory,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "💧 Humidity: 68%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "💨 Wind: 14 km/h",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = if (isSunny) Icons.Outlined.WbSunny else Icons.Outlined.Cloud,
            contentDescription = null,
            tint = if (isSunny) Color(0xFFE5A93B) else MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(48.dp)
                .padding(start = 8.dp)
        )
    }
}

@Composable
private fun WeatherSlideHourlyForecast(
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "⏰ घंटेवार बारिश एवं तापमान अनुमान" else "⏰ 24-Hour Precipitation & Temperature Timeline",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isHindi) "विस्तृत ➔" else "Detailed ➔",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(
                Triple("Now", "32°C", "10% 💧"),
                Triple("2 PM", "34°C", "15% 💧"),
                Triple("5 PM", "31°C", "25% 🌧️"),
                Triple("8 PM", "28°C", "40% 🌧️"),
                Triple("11 PM", "25°C", "10% 🌙")
            ).forEach { (time, temp, rain) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(text = time, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = temp, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text(text = rain, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun WeatherSlideSprayAdvisor(
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2E7D32)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Grass,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isHindi) "🌱 कृषि वैज्ञानिक स्प्रे एवं सिंचाई सलाह" else "🌱 Agronomist Field Spray Advisor",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
            Text(
                text = if (isHindi) "उत्तम स्प्रे समय: सुबह 07:00 - 10:00 (कम हवा व नमी)" else "Best Spray Window: 07:00 AM - 10:00 AM (Low wind)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isHindi) "मृदा नमी: 58% (सामान्य जड़ें)" else "Soil Moisture: 58% (Optimal hydration)",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeatherSlideAirSolarHealth(
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0288D1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Air,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isHindi) "🍃 वायु गुणवत्ता एवं सौर कृषि सूचकांक" else "🍃 Air Quality & Solar Farming Index",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0288D1)
            )
            Text(
                text = if (isHindi) "वायु गुणवत्ता: 78 AQI (संतोषजनक कार्य स्थितियां)" else "AQI Index: 78 (Satisfactory for field work)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isHindi) "यूवी इंडेक्स: 6 (मध्यम) • सूर्योदय 05:42 AM" else "UV Index: 6 (Moderate) • Sunrise: 05:42 AM",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Full Detailed Weather Report Modal / Dialog.
 * Opens when tapping on Weather banner or 'Full Report'.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FullWeatherReportDialog(
    currentLocation: String,
    onLocationSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    var activeLocation by remember { mutableStateOf(currentLocation) }
    var isRefreshing by remember { mutableStateOf(false) }

    val locationsList = listOf(
        "Delhi-NCR APMC Region",
        "Kolar APMC Tomato Belt",
        "Punjab Wheat Belt",
        "Indore Soy Mandi Region",
        "Nashik Onion Belt",
        "Pune Agricultural Market"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Header with Close Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isHindi) "🌤️ पूर्ण मौसम रिपोर्ट एवं कृषि सलाह" else "🌤️ Full Weather Report & Field Advisor",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isHindi) "उपग्रह मौसम विश्लेषण" else "Satellite Regional Weather Analysis",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Location Switcher Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isHindi) "📍 कृषि मंडी क्षेत्र बदलें:" else "📍 Select APMC Farming Region:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(locationsList) { loc ->
                            val isSel = activeLocation == loc
                            val chipBg = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            val chipText = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(chipBg)
                                    .clickable {
                                        activeLocation = loc
                                        onLocationSelected(loc)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = loc,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = chipText
                                )
                            }
                        }
                    }
                }

                // Main Hero Temperature Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = activeLocation,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isHindi) "5 मिनट पहले अपडेट • मौसम रडार" else "Updated 5 mins ago • Weather Radar",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE5A93B))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "MOSTLY SUNNY ☀️",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "32°C",
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Feels like 34°C • Min 24°C / Max 36°C",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Icon(
                                imageVector = Icons.Outlined.WbSunny,
                                contentDescription = "Sunny",
                                tint = Color(0xFFE5A93B),
                                modifier = Modifier.size(58.dp)
                            )
                        }
                    }
                }

                // 8 Key Agricultural Metrics Grid
                Text(
                    text = if (isHindi) "📊 विस्तृत कृषि मौसम संकेतक" else "📊 Comprehensive Agricultural Weather Metrics",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricBox(
                            title = if (isHindi) "नमी (Humidity)" else "Humidity",
                            value = "68%",
                            status = "Optimal",
                            icon = Icons.Default.WaterDrop,
                            color = Color(0xFF0288D1),
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricBox(
                            title = if (isHindi) "हवा की गति (Wind)" else "Wind Speed",
                            value = "14 km/h",
                            status = "SW Breeze",
                            icon = Icons.Default.Air,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricBox(
                            title = if (isHindi) "बारिश का जोखिम" else "Rain Risk",
                            value = "15%",
                            status = "Low Chance",
                            icon = Icons.Default.Opacity,
                            color = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricBox(
                            title = if (isHindi) "यूवी इंडेक्स (UV)" else "UV Index",
                            value = "6 / 10",
                            status = "Moderate",
                            icon = Icons.Outlined.LightMode,
                            color = Color(0xFFE65100),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WeatherMetricBox(
                            title = if (isHindi) "वायु गुणवत्ता (AQI)" else "Air Quality AQI",
                            value = "78 AQI",
                            status = "Satisfactory",
                            icon = Icons.Default.CompassCalibration,
                            color = Color(0xFF00897B),
                            modifier = Modifier.weight(1f)
                        )
                        WeatherMetricBox(
                            title = if (isHindi) "मृदा नमी (Soil)" else "Soil Moisture",
                            value = "58%",
                            status = "Good Root Hydration",
                            icon = Icons.Default.Grass,
                            color = Color(0xFF689F38),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 24-Hour Forecast Horizontal Row
                Text(
                    text = if (isHindi) "⏱️ २४ घंटे का मौसम चक्र" else "⏱️ 24-Hour Weather Forecast",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val hourlyData = listOf(
                        WeatherHourlyData("Now", "32°C", "10%", Icons.Outlined.WbSunny),
                        WeatherHourlyData("1 PM", "34°C", "15%", Icons.Outlined.WbSunny),
                        WeatherHourlyData("3 PM", "35°C", "20%", Icons.Outlined.CloudQueue),
                        WeatherHourlyData("5 PM", "32°C", "30%", Icons.Outlined.Cloud),
                        WeatherHourlyData("7 PM", "29°C", "40%", Icons.Outlined.Thunderstorm),
                        WeatherHourlyData("9 PM", "27°C", "15%", Icons.Outlined.CloudQueue),
                        WeatherHourlyData("11 PM", "25°C", "5%", Icons.Outlined.WbSunny)
                    )

                    items(hourlyData) { data ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = data.time, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Icon(imageVector = data.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                Text(text = data.temp, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(text = "💧 ${data.rain}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // 7-Day Extended Forecast Table
                Text(
                    text = if (isHindi) "📅 ७ दिवसीय साप्ताहिक मौसम अनुमान" else "📅 7-Day Extended Forecast",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple("Today", "Mostly Sunny", "24°C - 36°C"),
                            Triple("Tomorrow", "Scattered Showers", "22°C - 31°C"),
                            Triple("Wednesday", "Heavy Thunderstorm", "20°C - 28°C"),
                            Triple("Thursday", "Partly Cloudy", "23°C - 33°C"),
                            Triple("Friday", "Clear Skies", "25°C - 35°C"),
                            Triple("Saturday", "Humid Breeze", "24°C - 34°C"),
                            Triple("Sunday", "Light Drizzle", "22°C - 30°C")
                        ).forEachIndexed { idx, (day, cond, range) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = day, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = cond, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                                Text(text = range, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }
                            if (idx < 6) Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }

                // Agronomist Field Recommendations Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isHindi) "कृषि वैज्ञानिक की खास सलाह" else "AGRONOMIST FIELD ADVISORY",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = if (isHindi)
                                "1. कीटनाशक एवं कवकनाशी स्प्रे के लिए सुबह 7 से 10 बजे का समय सबसे उपयुक्त है।\n2. बुधवार को भारी बारिश की संभावना है, अतः टमाटर एवं कंद फसलों में जल निकासी तैयार रखें।\n3. पकी हुई सरसों व गेहूं की कटाई के बाद फसल को तिरपाल से ढकें।"
                            else
                                "1. Ideal pesticide spray window is 07:00 AM - 10:00 AM before wind speed increases.\n2. Rain expected Wednesday; clear drainage channels for tomato & tuber fields.\n3. Cover harvested mustard & grain heaps securely during evening hours.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isHindi) "पूर्ण मौसम जानकारी प्राप्त हुई ✓" else "CLOSE DETAILED REPORT ✓",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricBox(
    title: String,
    value: String,
    status: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                Text(text = status, fontSize = 8.sp, color = color, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class WeatherHourlyData(val time: String, val temp: String, val rain: String, val icon: ImageVector)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FullWeatherReportScreen(
    viewModel: com.example.viewmodel.AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()

    androidx.compose.material3.Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "पूर्ण मौसम रिपोर्ट" else "Full Weather Report",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isHindi) "उपग्रह कृषि मौसम विश्लेषण" else "Satellite Agricultural Weather Analysis",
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
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            FullWeatherReportDialog(
                currentLocation = userLocation,
                onLocationSelected = { newLoc -> viewModel.setUserLocation(newLoc) },
                onDismiss = onNavigateBack,
                isHindi = isHindi
            )
        }
    }
}

