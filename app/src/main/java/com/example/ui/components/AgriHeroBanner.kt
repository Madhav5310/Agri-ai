package com.example.ui.components

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.HyperlocalAlert
import com.example.data.local.MandiPrice
import com.example.ui.speakAudio
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BannerPriority {
    CRITICAL_ALERT,
    MARKET_OPPORTUNITY,
    WEATHER_ADVISORY,
    DAILY_INSIGHT
}

data class StackWidgetData(
    val badgeText: String,
    val badgeColor: Color,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val gradientColors: List<Color>,
    val ctaText: String,
    val imageRes: Int? = null,
    val onClick: () -> Unit
)

@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun AgriHeroBanner(
    isHindi: Boolean,
    userName: String = "Sahil",
    userLocation: String,
    weatherTemp: String,
    weatherAdvisory: String,
    isSunny: Boolean,
    unreadAlerts: List<HyperlocalAlert>,
    mandiPrices: List<MandiPrice>,
    onPrimaryCtaClick: (BannerPriority) -> Unit,
    onNavigateToPrices: () -> Unit,
    onNavigateToDisease: () -> Unit,
    onAlertClick: () -> Unit,
    onSyncClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Greeting string
    val greetingStr = remember(isHindi, userName) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> if (isHindi) "सुप्रभात, $userName" else "Good Morning, $userName"
            hour < 17 -> if (isHindi) "नमस्कार, $userName" else "Good Afternoon, $userName"
            else -> if (isHindi) "शुभ संध्या, $userName" else "Good Evening, $userName"
        }
    }

    val currentDateStr = remember {
        val sdf = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        sdf.format(Date())
    }

    // Stacked Widget Cards list with Greeting as the first card
    val topPrice = remember(mandiPrices) { mandiPrices.maxByOrNull { it.priceChange } }
    val marketTitle = remember(topPrice, isHindi) {
        if (topPrice != null && topPrice.priceChange > 0) {
            "${topPrice.cropName} +₹${topPrice.priceChange.toInt()} वृद्धि"
        } else if (topPrice != null) {
            "${topPrice.cropName} ₹${topPrice.currentPrice.toInt()}/क्विंटल"
        } else {
            if (isHindi) "स्थानीय मंडियों के ताज़ा भाव" else "Local APMC Mandi Rates"
        }
    }
    val marketSubtitle = remember(topPrice, isHindi) {
        if (topPrice != null) {
            "${topPrice.mandiName} • ${if (isHindi) "आज की दर" else "Today's rate"}"
        } else {
            if (isHindi) "सोयाबीन, गेहूं, कपास व धान की दरें" else "Rates for soybean, wheat, cotton & paddy"
        }
    }

    val stackWidgets = remember(isHindi, greetingStr, userLocation, currentDateStr, weatherTemp, weatherAdvisory, unreadAlerts, marketTitle, marketSubtitle) {
        listOf(
            // 1. GOOD MORNING / GREETING & WEATHER CARD (First Card)
            StackWidgetData(
                badgeText = if (isHindi) "आज का स्वागत" else "Daily Overview",
                badgeColor = Color(0xFF81C784),
                title = greetingStr,
                subtitle = "${if (userLocation.isNotBlank()) userLocation else "Indore, MP"} • $currentDateStr • ${if (weatherTemp.isNotBlank()) weatherTemp else "38°C"}",
                icon = if (isSunny) Icons.Default.WbSunny else Icons.Default.Cloud,
                gradientColors = listOf(Color(0xFF0F381A), Color(0xFF1B6D32)),
                ctaText = if (isHindi) "आज का हाल देखें ➔" else "View Summary ➔",
                imageRes = R.drawable.img_agri_banner,
                onClick = { onPrimaryCtaClick(BannerPriority.WEATHER_ADVISORY) }
            ),
            // 2. WEATHER ALERT (Human language, no "Weather Advisory" label)
            StackWidgetData(
                badgeText = if (isHindi) "मौसम अपडेट" else "Weather Update",
                badgeColor = Color(0xFF80CBC4),
                title = if (weatherAdvisory.isNotBlank()) weatherAdvisory else "मौसम शुष्क • फसल सिंचाई सुझाव",
                subtitle = if (isHindi) "कपास व गेहूं फसल में हल्की सिंचाई का समय" else "Apply light irrigation for cotton & wheat crops",
                icon = Icons.Default.Cloud,
                gradientColors = listOf(Color(0xFF0D3320), Color(0xFF14532D)),
                ctaText = if (isHindi) "मौसम विवरण ➔" else "Full Weather ➔",
                imageRes = R.drawable.img_wheat_plant,
                onClick = { onPrimaryCtaClick(BannerPriority.WEATHER_ADVISORY) }
            ),
            // 3. MARKET TRENDS
            StackWidgetData(
                badgeText = if (isHindi) "मंडी ताज़ा भाव" else "Mandi Rates",
                badgeColor = Color(0xFFFFD54F),
                title = marketTitle,
                subtitle = marketSubtitle,
                icon = Icons.Default.TrendingUp,
                gradientColors = listOf(Color(0xFF003822), Color(0xFF0D5235)),
                ctaText = if (isHindi) "भाव देखें ➔" else "Check Rates ➔",
                imageRes = R.drawable.img_rice_plant,
                onClick = onNavigateToPrices
            ),
            // 4. CROP HEALTH DIAGNOSIS
            StackWidgetData(
                badgeText = if (isHindi) "फसल जाँच" else "Crop Doctor",
                badgeColor = Color(0xFF90CAF9),
                title = if (isHindi) "पत्तियों में बीमारी की तुरंत फोटो लें" else "Take leaf photo for crop diagnosis",
                subtitle = if (isHindi) "सटीक बीमारी पहचान व सही कीटनाशक जानकारी" else "Instant disease identification & remedy",
                icon = Icons.Default.PhotoCamera,
                gradientColors = listOf(Color(0xFF1B4332), Color(0xFF2D6A4F)),
                ctaText = if (isHindi) "स्कैन करें ➔" else "Scan Leaf ➔",
                imageRes = R.drawable.img_cotton_plant,
                onClick = onNavigateToDisease
            ),
            // 5. KISAN SUBSIDIES
            StackWidgetData(
                badgeText = if (isHindi) "सरकारी योजना" else "Kisan Subsidy",
                badgeColor = Color(0xFFFFB74D),
                title = if (isHindi) "PM-किसान योजना व कृषि यंत्र सब्सिडी" else "PM-Kisan & Machinery Subsidy",
                subtitle = if (isHindi) "सोलर पंप और थ्रेशर पर 80% सब्सिडी आवेदन" else "Apply for solar pumps & machines at 80% subsidy",
                icon = Icons.Default.AccountBalance,
                gradientColors = listOf(Color(0xFF332005), Color(0xFF5C380C)),
                ctaText = if (isHindi) "योजना देखें ➔" else "Check Scheme ➔",
                imageRes = R.drawable.img_tomato_plant,
                onClick = onAlertClick
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { stackWidgets.size })

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Stackable Android Phone Style Widget Container with Page Indicators
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 0.dp),
                pageSpacing = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val item = stackWidgets[page]
                StackWidgetCard(widget = item)
            }

            // Sleek Dot Indicator Bar (Stackable Widget Page Indicator)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    stackWidgets.indices.forEach { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (isSelected) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StackWidgetCard(
    widget: StackWidgetData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .touchFeedback(scaleDown = 0.96f) { widget.onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = widget.gradientColors.first()),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background Image if available
            if (widget.imageRes != null) {
                AsyncImage(
                    model = widget.imageRes,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Dark gradient scrim overlay to make text pop & legibility 100%
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                widget.gradientColors.first().copy(alpha = if (widget.imageRes != null) 0.80f else 1f),
                                widget.gradientColors.last().copy(alpha = if (widget.imageRes != null) 0.88f else 1f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Clean subtle icon (removed AI-ish bordered badge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = widget.icon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Middle: Title & Subtitle
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = widget.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = widget.subtitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bottom Row: CTA Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = widget.ctaText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = widget.badgeColor
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDockChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.touchFeedback(scaleDown = 0.92f) { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
