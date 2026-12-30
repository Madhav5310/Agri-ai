package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun AgriTopAppBar(
    isHindi: Boolean,
    onToggleHindi: (Boolean) -> Unit,
    unreadCount: Int,
    userInitials: String,
    userName: String = "Madhav Farmer",
    userProfileImageUri: String? = null,
    onNotificationClick: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDeveloper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // Primary Colors
    val primaryGreen = Color(0xFF2E7D32)
    val darkGreen = Color(0xFF1B5E20)
    val vibrantGreen = Color(0xFF00E676)
    val goldenAmber = Color(0xFFFFC107)

    // 1. Dynamic Brand Icons (Tractor, Leaf, AI Chat) changing over long intervals
    val brandIcons = remember {
        listOf(
            Icons.Default.Agriculture,  // Tractor icon
            Icons.Default.Eco,          // Leaf logo icon
            Icons.Default.AutoAwesome   // AI Chat / Sparkles icon
        )
    }
    var currentIconIndex by remember { mutableIntStateOf(0) }

    // Logo Animation States (Sway & Rotation)
    val leafOffsetX = remember { Animatable(0f) }
    val leafRotation = remember { Animatable(0f) }

    // Dynamic icon rotation after a long time interval (30 seconds)
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(30_000L) // Long interval: changes every 30 seconds
            scope.launch {
                leafRotation.animateTo(360f, animationSpec = tween(500, easing = FastOutSlowInEasing))
                leafRotation.snapTo(0f)
            }
            currentIconIndex = (currentIconIndex + 1) % brandIcons.size
        }
    }

    // 2. Text Animation States (stored as float pixel offset)
    val textOffsetY = remember { Animatable(0f) }
    val textGradientProgress = remember { Animatable(0f) }
    val textTranslationX = remember { Animatable(0f) }
    val textScale = remember { Animatable(1f) }
    val textRotation = remember { Animatable(0f) }

    // 3. Notification Animation States (stored as float pixel offset)
    val bellBounceY = remember { Animatable(0f) }
    val bellRotation = remember { Animatable(0f) }
    val badgePulseScale = remember { Animatable(1f) }

    // 4. Avatar Animation States
    val avatarScale = remember { Animatable(1f) }
    var showProfileDropdown by remember { mutableStateOf(false) }

    // Surface Container with curved modern bottom edge and subtle accent border
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.Transparent,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT BRANDING: AgriAI Logo + Text (Clean flat branding with interactive animation)
            val triggerLogoAnimation = {
                scope.launch {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    leafOffsetX.animateTo(-8f, animationSpec = tween(90, easing = FastOutSlowInEasing))
                    leafOffsetX.animateTo(8f, animationSpec = tween(130, easing = FastOutSlowInEasing))
                    leafOffsetX.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                scope.launch {
                    leafRotation.animateTo(360f, animationSpec = tween(420, easing = FastOutSlowInEasing))
                    leafRotation.snapTo(0f)
                }
                // Animate "Agri AI" text: gentle horizontal wave, subtle scale pulse and spring return
                scope.launch {
                    textTranslationX.animateTo(9f, animationSpec = tween(110, easing = FastOutSlowInEasing))
                    textTranslationX.animateTo(-3f, animationSpec = tween(90, easing = FastOutSlowInEasing))
                    textTranslationX.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                }
                scope.launch {
                    textScale.animateTo(1.10f, animationSpec = tween(110, easing = FastOutSlowInEasing))
                    textScale.animateTo(0.97f, animationSpec = tween(90, easing = FastOutSlowInEasing))
                    textScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))
                }
                scope.launch {
                    textRotation.animateTo(2f, animationSpec = tween(100))
                    textRotation.animateTo(-1f, animationSpec = tween(100))
                    textRotation.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                currentIconIndex = (currentIconIndex + 1) % brandIcons.size
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        triggerLogoAnimation()
                    }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            ) {
                AnimatedContent(
                    targetState = brandIcons[currentIconIndex],
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.8f)) togetherWith
                            (fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.8f))
                    },
                    label = "brand_icon_transition"
                ) { iconVector ->
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "Agri AI Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(26.dp)
                            .graphicsLayer {
                                translationX = leafOffsetX.value.dp.toPx()
                                rotationZ = leafRotation.value
                            }
                    )
                }
                Text(
                    text = "Agri AI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.2.sp,
                    modifier = Modifier.graphicsLayer {
                        translationX = textTranslationX.value.dp.toPx()
                        scaleX = textScale.value
                        scaleY = textScale.value
                        rotationZ = textRotation.value
                    }
                )
            }

            // RIGHT ACTIONS: Language Pill, Bell Notification & RK Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Language Toggle Capsule (🇮🇳 हिं / 🇬🇧 EN)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .touchFeedback(scaleDown = 0.92f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleHindi(!isHindi)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🇮🇳 हिं",
                            fontSize = 10.sp,
                            fontWeight = if (isHindi) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isHindi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(10.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Text(
                            text = "EN",
                            fontSize = 10.sp,
                            fontWeight = if (!isHindi) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (!isHindi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }

                // Notification Bell Icon with Refined Badge
                Box(
                    modifier = Modifier.wrapContentSize()
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                            .touchFeedback(scaleDown = 0.90f) {
                                onNotificationClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Refined Material 3 Badge (Displayed only when unread alerts exist)
                    if (unreadCount > 0) {
                        val badgeText = if (unreadCount > 99) "99+" else "$unreadCount"
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-2).dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface) // Anti-collision outer ring
                                .padding(2.dp)
                                .background(Color(0xFFE53935), CircleShape)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // RK Avatar Circle with Profile Dropdown Menu
                Box {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .touchFeedback(scaleDown = 0.90f) {
                                showProfileDropdown = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (userProfileImageUri != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                    .data(userProfileImageUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = if (userInitials.isNotBlank() && userInitials.length <= 2) userInitials else "RK",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    // Google First-Party Style Profile Dropdown Card
                    DropdownMenu(
                        expanded = showProfileDropdown,
                        onDismissRequest = { showProfileDropdown = false },
                        modifier = Modifier
                            .width(260.dp)
                            .background(
                                MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        // User Profile Header Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(primaryGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                if (userProfileImageUri != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                            .data(userProfileImageUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Profile",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = userInitials,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = userName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )

                            Text(
                                text = if (isHindi) "सत्यापित किसान सदस्य" else "Verified Kisan Mitr Member",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = primaryGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        // Dropdown Items
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = primaryGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "सेटिंग्स और प्रोफाइल" else "Settings & Profile",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showProfileDropdown = false
                                onNavigateToSettings()
                            }
                        )
                    }
                }
            }
        }
    }
}
