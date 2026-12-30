package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.viewmodel.AgriViewModel
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: AgriViewModel,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })

    // User profile state
    val initialUserName by viewModel.userName.collectAsState()
    val profileImageUri by viewModel.userProfileImageUri.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    var name by remember {
        mutableStateOf(if (initialUserName.contains("किसान मित्र") || initialUserName.isBlank()) "" else initialUserName)
    }
    var farmSizePreset by remember { mutableStateOf("5 एकड़ (5 Acres)") }
    var primaryGoal by remember { mutableStateOf("मंडी मुनाफा") }
    var location by remember { mutableStateOf("Indore Soy Mandi Region, MP") }
    var selectedCrops by remember {
        mutableStateOf(setOf("Wheat (गेहूं)", "Soybean (सोयाबीन)", "Mustard (सरसों)", "Garlic (लहसुन)"))
    }

    val stepTitles = if (isHindi) {
        listOf(
            "चरण 1/4 • कृषि समाधान",
            "चरण 2/4 • किसान पहचान व रकबा",
            "चरण 3/4 • मंडी व मिट्टी ज़ोन",
            "चरण 4/4 • आपकी मुख्य फसलें"
        )
    } else {
        listOf(
            "Step 1/4 • Smart Farming Solutions",
            "Step 2/4 • Farmer Profile & Acreage",
            "Step 3/4 • Mandi & Soil Region",
            "Step 4/4 • Your Active Crops"
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.setUserProfileImage(context, it)
        }
    }

    // Animated completion progress (0.25 to 1.0)
    val animatedProgress by animateFloatAsState(
        targetValue = (pagerState.currentPage + 1) / 4f,
        animationSpec = spring(stiffness = 300f),
        label = "onboarding_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("onboarding_screen")
    ) {
        // Dynamic Animated Botanical Particle Backdrop
        AnimatedBotanicalBackdrop(
            tintColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Top Bar: Step Label + Animated Progress Line + Language Toggle + Direct Skip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = stepTitles.getOrElse(pagerState.currentPage) { stepTitles.first() },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick 1-tap Language Switch Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            onClick = { viewModel.setHindi(!isHindi) },
                            modifier = Modifier.testTag("onboarding_lang_toggle")
                        ) {
                            Text(
                                text = if (isHindi) "English" else "हिन्दी",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        // Skip to Farm Desk
                        TextButton(
                            onClick = {
                                val finalFarmerName = name.ifBlank { if (isHindi) "किसान मित्र" else "Farmer Friend" }
                                viewModel.completeOnboarding(finalFarmerName, location, selectedCrops)
                                onFinished()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("onboarding_skip_btn")
                        ) {
                            Text(
                                text = if (isHindi) "सीधे शुरू करें" else "Skip",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Smooth Progress Bar
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }

            // 2. Main Pager View
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                userScrollEnabled = true
            ) { page ->
                when (page) {
                    0 -> WelcomeSolutionsPage(isHindi = isHindi)
                    1 -> FarmerProfilePage(
                        name = name,
                        onNameChange = { name = it },
                        farmSizePreset = farmSizePreset,
                        onFarmSizeChange = { farmSizePreset = it },
                        primaryGoal = primaryGoal,
                        onGoalChange = { primaryGoal = it },
                        profileImageUri = profileImageUri,
                        onPickPhoto = { photoPickerLauncher.launch("image/*") },
                        isHindi = isHindi
                    )
                    2 -> MandiRegionPage(
                        selectedLocation = location,
                        onLocationChange = { location = it },
                        isHindi = isHindi
                    )
                    3 -> ActiveCropsPage(
                        selectedCrops = selectedCrops,
                        onCropsChange = { selectedCrops = it },
                        isHindi = isHindi
                    )
                }
            }

            // 3. Bottom Navigation Controls with Animated Indicators & Dynamic CTA
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                tonalElevation = 3.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedIconButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(40.dp))
                    }

                    // Modern Animated Expanding Pill Indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pagerState.pageCount) { iteration ->
                            val isCurrent = pagerState.currentPage == iteration
                            val pillWidth by animateFloatAsState(
                                targetValue = if (isCurrent) 26f else 8f,
                                animationSpec = spring(stiffness = 400f),
                                label = "pill_w"
                            )
                            val pillColor by animateColorAsState(
                                targetValue = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                label = "pill_c"
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(pillColor)
                                    .height(7.dp)
                                    .width(pillWidth.dp)
                            )
                        }
                    }

                    // Next / Complete Onboarding Action Button
                    val isLastPage = pagerState.currentPage == pagerState.pageCount - 1
                    Button(
                        onClick = {
                            if (!isLastPage) {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            } else {
                                val finalFarmerName = name.ifBlank { if (isHindi) "किसान मित्र" else "Farmer Friend" }
                                viewModel.completeOnboarding(finalFarmerName, location, selectedCrops)
                                onFinished()
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("onboarding_next_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 22.dp)
                    ) {
                        Text(
                            text = if (isLastPage)
                                (if (isHindi) "खेती शुरू करें ✨" else "Launch Desk ✨")
                            else
                                (if (isHindi) "आगे बढ़ें" else "Next"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastPage) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated Canvas Botanical Backdrop with subtle floating leaf and pollen particles
 */
@Composable
private fun AnimatedBotanicalBackdrop(
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backdrop_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft organic floating curves
        val path = Path().apply {
            moveTo(0f, h * 0.15f + sin(phase) * 18f)
            cubicTo(
                w * 0.3f, h * 0.10f + sin(phase + 1f) * 22f,
                w * 0.7f, h * 0.22f + sin(phase + 2f) * 25f,
                w, h * 0.16f + sin(phase + 3f) * 18f
            )
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        drawPath(
            path = path,
            color = tintColor.copy(alpha = 0.04f)
        )

        // Floating floating dew/sprout circles
        val particles = listOf(
            Offset(w * 0.15f, h * 0.18f + sin(phase) * 15f) to 6.dp.toPx(),
            Offset(w * 0.85f, h * 0.25f + sin(phase + 1.5f) * 18f) to 9.dp.toPx(),
            Offset(w * 0.75f, h * 0.65f + sin(phase + 3f) * 20f) to 5.dp.toPx(),
            Offset(w * 0.20f, h * 0.75f + sin(phase + 4f) * 14f) to 7.dp.toPx()
        )

        particles.forEach { (pos, r) ->
            drawCircle(
                color = tintColor.copy(alpha = 0.08f),
                radius = r,
                center = pos
            )
        }
    }
}

/**
 * STEP 1: Welcome & Core Agronomy Solutions (With Animated Hero & Floating Cards)
 */
@Composable
private fun WelcomeSolutionsPage(isHindi: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_floating")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    val solutions = listOf(
        SolutionCardData(
            icon = Icons.Default.Medication,
            titleHi = "15L स्प्रे पंप व प्रति एकड़ खुराक",
            titleEn = "15L Spray Pump & Dosage",
            descHi = "पीलापन, झुलसा और इल्ली के लिए प्रति टंकी सटीक दवा व जैविक घोल।",
            descEn = "Exact per-tank chemical & organic doses for blight, thrips & borers.",
            badgeHi = "सटीक मात्रा",
            badgeEn = "Exact Dose",
            accent = Color(0xFFC62828)
        ),
        SolutionCardData(
            icon = Icons.Default.Storefront,
            titleHi = "मंडी भाड़ा व शुद्ध मुनाफा हिसाब",
            titleEn = "Mandi Net Profit Calculator",
            descHi = "ट्रॉली भाड़ा और हम्माली काटकर जानें कहाँ बेचने पर ज़्यादा मुनाफा मिलेगा।",
            descEn = "Compare nearby APMC auction rates after deducting freight & hammali.",
            badgeHi = "शुद्ध बचत",
            badgeEn = "Net Profit",
            accent = Color(0xFF1B6D32)
        ),
        SolutionCardData(
            icon = Icons.Default.Science,
            titleHi = "बुआई से कटाई NPK व खाद टाइमटेबल",
            titleEn = "Stage-wise NPK & Basal Timetable",
            descHi = "DAP, यूरिया, पोटाश व 19:19:19 स्प्रे का फसल की अवस्था अनुसार सही समय।",
            descEn = "Stage-by-stage DAP, Urea, Potash & water-soluble foliar timetable.",
            badgeHi = "उर्वरक चार्ट",
            badgeEn = "Fertilizer Chart",
            accent = Color(0xFFD97706)
        ),
        SolutionCardData(
            icon = Icons.Default.Eco,
            titleHi = "दैनिक मौसम रडार व फसल डॉक्टर",
            titleEn = "Weather Alerts & AI Crop Doctor",
            descHi = "ओलावृष्टि, आंधी की 24 घंटे पूर्व चेतावनी और पत्ते की फ़ोटो से बीमारी जांच।",
            descEn = "Advance storm alerts and instant leaf disease diagnostic scan.",
            badgeHi = "24h अलर्ट",
            badgeEn = "24h Alerts",
            accent = Color(0xFF0F766E)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Farmer Card with Floating Motion
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, floatOffset.dp.roundToPx()) },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = R.drawable.onboarding_welcome_farmer_1785951902156,
                    contentDescription = null,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isHindi)
                            "सटीक कृषि खुराक व मंडी मुनाफा"
                        else
                            "Precision Doses & Mandi Profit",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 21.sp
                    )
                    Text(
                        text = if (isHindi)
                            "बिना किसी जटिल भाषा के — अपने रकबे और नजदीकी मंडी के अनुसार सीधा समाधान पाएं।"
                        else
                            "Simple, field-tested calculators calibrated to your acreage and local APMC.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = if (isHindi) "आपको मिलने वाले 4 मुख्य कृषि समाधान:" else "4 Core Practical Solutions for You:",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )

        solutions.forEach { item ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, item.accent.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = item.accent.copy(alpha = 0.12f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isHindi) item.titleHi else item.titleEn,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = item.accent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (isHindi) item.badgeHi else item.badgeEn,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = item.accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isHindi) item.descHi else item.descEn,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private data class SolutionCardData(
    val icon: ImageVector,
    val titleHi: String,
    val titleEn: String,
    val descHi: String,
    val descEn: String,
    val badgeHi: String,
    val badgeEn: String,
    val accent: Color
)

/**
 * STEP 2: Farmer Profile & Acreage (Optimized: Removed all fake test authentication forms)
 */
@Composable
private fun FarmerProfilePage(
    name: String,
    onNameChange: (String) -> Unit,
    farmSizePreset: String,
    onFarmSizeChange: (String) -> Unit,
    primaryGoal: String,
    onGoalChange: (String) -> Unit,
    profileImageUri: String?,
    onPickPhoto: () -> Unit,
    isHindi: Boolean
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val acreageOptions = listOf(
        "1-2 एकड़ (Small)",
        "5 एकड़ (5 Acres)",
        "10 एकड़ (10 Acres)",
        "15+ एकड़ (Large)"
    )

    val goalOptions = listOf(
        "मंडी मुनाफा" to "📈 अधिकतम मंडी भाव",
        "दवा व स्प्रे" to "🛡️ सटीक स्प्रे व रोग रोकथाम",
        "खाद बचत" to "🧪 खाद व NPK बचत"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isHindi) "किसान प्रोफाइल व खेत का रकबा" else "Farmer Profile & Farm Area",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = if (isHindi)
                "अपना नाम और रकबा दर्ज करें ताकि खाद, बीज व स्प्रे कैलकुलेटर आपके खेत के अनुसार सही मात्रा बताएं।"
            else
                "Set your name and cultivated area to personalize crop dosage calculators.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Animated Profile Picture Container with Pulse Ring
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable { onPickPhoto() }
                .testTag("onboarding_avatar_picker"),
            contentAlignment = Alignment.Center
        ) {
            if (profileImageUri != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(profileImageUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Add Photo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isHindi) "फ़ोटो जोड़ें" else "Add Photo",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Name Text Field
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(if (isHindi) "किसान का नाम" else "Farmer Full Name") },
            placeholder = { Text(if (isHindi) "उदा. रामेश्वर पाटीदार" else "e.g. Rameshwar Patidar") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        // Acreage Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isHindi) "कुल खेती का रकबा (एकड़ में):" else "Cultivated Farm Size (Acres):",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    acreageOptions.forEach { option ->
                        val isSel = farmSizePreset == option
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(
                                1.dp,
                                if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            onClick = { onFarmSizeChange(option) }
                        ) {
                            Text(
                                text = option,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Primary Farming Focus Selector (High personalization)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isHindi) "आपकी मुख्य प्राथमिकता क्या है?" else "What is your main farming priority?",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    goalOptions.forEach { (key, label) ->
                        val isSel = primaryGoal == key
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            ),
                            onClick = { onGoalChange(key) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isSel) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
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

/**
 * STEP 3: Mandi Region & Soil Zone
 */
@Composable
private fun MandiRegionPage(
    selectedLocation: String,
    onLocationChange: (String) -> Unit,
    isHindi: Boolean
) {
    val scrollState = rememberScrollState()

    val weatherPresets = listOf(
        WeatherRegionPreset("Indore Soy Mandi Region, MP", "29°C", "काली मालवा मिट्टी • सामान्य हवा", "सोयाबीन, गेहूं व चना"),
        WeatherRegionPreset("Nashik Onion Market, Maharashtra", "27°C", "मध्यम काली मिट्टी • आंशिक बादल", "प्याज़, टमाटर व अंगूर"),
        WeatherRegionPreset("Kolar APMC Tomato Belt, Karnataka", "26°C", "लाल दोमट मिट्टी • हल्की नमी", "टमाटर, मिर्च व सब्जी"),
        WeatherRegionPreset("Punjab Wheat Belt, Khanna APMC", "24°C", "उपजाऊ जलोढ़ मिट्टी • साफ आसमान", "गेहूं, धान व सरसों"),
        WeatherRegionPreset("Delhi-NCR APMC Region", "31°C", "दोमट मिट्टी • सामान्य तापमान", "सब्जी, गेहूं व धान"),
        WeatherRegionPreset("Jaipur Grain Market, Rajasthan", "32°C", "रेतीली दोमट मिट्टी • शुष्क हवा", "सरसों, बाजरा व चना"),
        WeatherRegionPreset("Rajkot Cotton APMC, Gujarat", "30°C", "सौराष्ट्र काली मिट्टी • तेज धूप", "कपास, मूंगफली व जीरा"),
        WeatherRegionPreset("Mandsaur Garlic Mandi, MP", "28°C", "गहरी काली मिट्टी • साफ मौसम", "लहसुन, प्याज़ व धनिया")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = R.drawable.onboarding_weather_location_1785951923664,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )

        Text(
            text = if (isHindi) "मंडी क्षेत्र व मिट्टी ज़ोन चुनें" else "Choose Your Mandi & Soil Zone",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = if (isHindi)
                "आपके क्षेत्र के अनुसार ही नजदीकी मंडी के ताज़ा नीलामी भाव और स्प्रे मौसम की सलाह तैयार की जाएगी।"
            else
                "Local APMC auction prices and safe spray hours are calibrated to this region.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = selectedLocation,
            onValueChange = onLocationChange,
            label = { Text(if (isHindi) "कृषि क्षेत्र / नजदीकी मंडी" else "Active APMC Region") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary) }
        )

        Text(
            text = if (isHindi) "प्रमुख कृषि व मंडी क्षेत्र (टैप करें):" else "Recommended APMC Belts (Tap to pick):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.Start)
        )

        weatherPresets.forEach { preset ->
            val isSelected = selectedLocation.equals(preset.locationName, ignoreCase = true)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLocationChange(preset.locationName) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else
                        MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 0.5.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = preset.locationName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${preset.weatherDesc} • ${preset.cropBelt}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = preset.temperature,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class WeatherRegionPreset(
    val locationName: String,
    val temperature: String,
    val weatherDesc: String,
    val cropBelt: String
)

/**
 * STEP 4: Active Crops Page (Interactive Grid & Animated Live Counter)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveCropsPage(
    selectedCrops: Set<String>,
    onCropsChange: (Set<String>) -> Unit,
    isHindi: Boolean
) {
    val allCrops = listOf(
        "Wheat (गेहूं)" to "🌾",
        "Soybean (सोयाबीन)" to "🌱",
        "Mustard (सरसों)" to "🟡",
        "Garlic (लहसुन)" to "🧄",
        "Onion (प्याज़)" to "🧅",
        "Chana (चना)" to "🫘",
        "Tomato (टमाटर)" to "🍅",
        "Potato (आलू)" to "🥔",
        "Cotton (कपास)" to "🌿",
        "Rice / Paddy (धान)" to "🍚",
        "Maize (मक्का)" to "🌽",
        "Chilli (मिर्च)" to "🌶️"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AsyncImage(
            model = R.drawable.onboarding_crops_selection_1785951937324,
            contentDescription = null,
            modifier = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop
        )

        Text(
            text = if (isHindi) "अपनी मुख्य फसलें चुनें" else "Select Your Active Crops",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = if (isHindi)
                "चयनित फसलों के लिए आज के मंडी भाव, 15L पंप स्प्रे खुराक और खाद कैलकुलेटर आपके होमपेज पर पिन रहेंगे।"
            else
                "Selected crops will be pinned to your Mandi Rate board, 15L spray dosage builder, and fertilizer calculator.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // FlowRow of Crops with Icons/Emojis
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allCrops.forEach { (crop, emoji) ->
                val isSelected = selectedCrops.contains(crop)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val current = selectedCrops.toMutableSet()
                        if (isSelected && current.size > 1) {
                            current.remove(crop)
                        } else {
                            current.add(crop)
                        }
                        onCropsChange(current)
                    },
                    label = {
                        Text(
                            text = "$emoji $crop",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.padding(horizontal = 3.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else null
                )
            }
        }

        // Live Selected Crops Summary Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isHindi)
                        "${selectedCrops.size} फसलें चुनी गईं — मंडी भाव, खाद और स्प्रे कैलकुलेटर तैयार हैं!"
                    else
                        "${selectedCrops.size} crops selected — Mandi prices, fertilizers & spray doses are configured!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
