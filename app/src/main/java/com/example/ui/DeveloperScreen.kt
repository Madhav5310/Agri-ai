package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.viewmodel.AgriViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeveloperScreen(
    viewModel: AgriViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isHindi by viewModel.isHindi.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val pagerState = rememberPagerState(pageCount = { 2 })

    // Immersive background brush
    val backgroundBrush = if (isDarkMode) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F2027),
                Color(0xFF203A43),
                Color(0xFF2C5364)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE8F5E9),
                Color(0xFFF1F8E9),
                Color(0xFFE0F2F1)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Decorative ambient glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = (-50).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x401B5E20),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 80.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x3000897B),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Immersive Header Bar with "Meet the Developer" in cursive handwriting
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBack()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            CircleShape
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "Meet the Developer",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Cursive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.width(44.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main View Pager (Swipe right / left)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> {
                        // Developer 1: Madhav Meena
                        ImmersiveDeveloperCard(
                            name = "Madhav Meena",
                            role = if (isHindi) "मुख्य एंड्रॉइड और विशेषज्ञ आर्किटेक्ट" else "LEAD ANDROID & EXPERT ARCHITECT",
                            bio = if (isHindi) {
                                "नमस्ते! मैं माधव मीणा हूँ, Agri AI का लीड आर्किटेक्ट। जेटपैक कम्पोज़, रूम डीबी, वर्क मैनेजर और फायरबेस के साथ इस शक्तिशाली ऐप को बनाया गया है ताकि किसानों को सटीक मंडी भाव व फसल परामर्श आसानी से मिल सके।"
                            } else {
                                "Hi! I am Madhav Meena, Lead Developer & Architect of Agri AI. Built with Jetpack Compose, Room DB, WorkManager, and Firebase to empower Indian farmers with instant price intelligence and smart crop diagnostics."
                            },
                            imageRes = R.drawable.madhav_dev,
                            accentColor = Color(0xFF2E7D32),
                            isHindi = isHindi
                        ) {
                            // Madhav Social Links (GitHub using custom icon)
                            SocialDrawableLinkButton(
                                iconRes = R.drawable.github_invertocat_white,
                                label = "GitHub Profile",
                                backgroundColor = Color(0xFF181717),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Madhav5310")))
                                }
                            )
                        }
                    }
                    1 -> {
                        // Developer 2: Sahil Wadhwani
                        ImmersiveDeveloperCard(
                            name = "Sahil Wadhwani",
                            role = if (isHindi) "सॉफ्टवेयर डेवलपर" else "SOFTWARE DEVELOPER",
                            bio = if (isHindi) {
                                "नमस्ते, मैं साहिल हूँ। एआई और लोक-कल्याणकारी तकनीक निर्माण का उत्साही। मुझे जटिल विचारों को सहज, उपयोगी एवं किसान-हितैषी तकनीकी समाधानों में बदलना पसंद है।"
                            } else {
                                "Hi, I'm Sahil. Passionate about building technology that truly empowers people. I enjoy turning complex ideas into seamless, user-focused digital solutions with real-world impact."
                            },
                            imageRes = R.drawable.dev,
                            accentColor = Color(0xFF00897B),
                            isHindi = isHindi
                        ) {
                            // Sahil Social Links (GitHub, Instagram, Website text)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SocialDrawableLinkButton(
                                        iconRes = R.drawable.github_invertocat_white,
                                        label = "GitHub",
                                        backgroundColor = Color(0xFF181717),
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Sahil-dev7")))
                                        }
                                    )

                                    SocialDrawableLinkButton(
                                        iconRes = R.drawable.instagram_logo_transparent_6b90,
                                        label = "Instagram",
                                        backgroundColor = Color(0xFFE1306C),
                                        gradientBrush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF833AB4),
                                                Color(0xFFFD1D1D),
                                                Color(0xFFFCAF45)
                                            )
                                        ),
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/__sahil_.27")))
                                        }
                                    )
                                }

                                // Simple normal clickable website text link
                                Text(
                                    text = "Sahilw.pages.dev",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sahilw.pages.dev")))
                                        }
                                        .padding(vertical = 4.dp, horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Dot Page Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp, top = 8.dp)
            ) {
                repeat(2) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (isSelected) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun ImmersiveDeveloperCard(
    name: String,
    role: String,
    bio: String,
    imageRes: Int,
    accentColor: Color,
    isHindi: Boolean,
    socialSection: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Avatar with double glowing border
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accentColor.copy(alpha = 0.3f), Color.Transparent)
                            )
                        )
                        .padding(4.dp)
                        .border(3.dp, accentColor, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 24.sp
                    ),
                    textAlign = TextAlign.Center
                )

                // Role Pill Badge
                Surface(
                    modifier = Modifier.padding(top = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = role,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Spacer(modifier = Modifier.height(18.dp))

                // Bio
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Social Section
                socialSection()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SocialDrawableLinkButton(
    iconRes: Int,
    label: String,
    backgroundColor: Color,
    gradientBrush: Brush? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (gradientBrush == null) backgroundColor else Color.Transparent,
        shadowElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (gradientBrush != null) Modifier.background(gradientBrush) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}
