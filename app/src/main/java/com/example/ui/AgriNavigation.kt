package com.example.ui

import com.example.ui.components.AgriTopAppBar
import com.example.ui.components.AgriSplashScreen
import com.example.ui.components.SmartFertilizerCalculatorScreen
import com.example.ui.components.touchFeedback

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.filled.WarningAmber

import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.viewmodel.AgriViewModel
import kotlin.math.sin
import kotlin.math.cos

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object MarketBazaar : Screen("market_bazaar", "Market / Bazaar", Icons.Filled.Storefront, Icons.Outlined.Storefront)
    object DiseaseAi : Screen("disease", "Crops", Icons.Filled.Agriculture, Icons.Outlined.Agriculture)
    object Chat : Screen("chat", "Expert Chat", Icons.Filled.Forum, Icons.Outlined.Forum)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgriMainContainer(
    viewModel: AgriViewModel,
    modifier: Modifier = Modifier
) {
    var isSplashActive by remember { mutableStateOf(true) }

    val alerts by viewModel.hyperlocalAlerts.collectAsState()
    val unreadCount = alerts.count { !it.isRead }
    val isHindi by viewModel.isHindi.collectAsState()
    var showNotificationDialog by remember { mutableStateOf(false) }
    var isBarsVisible by remember { mutableStateOf(true) }

    val navController = rememberNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = navBackStackEntry?.destination?.route

    // Firebase state for Top bar profile avatar
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userProfileImageUri by viewModel.userProfileImageUri.collectAsState()

    // Determine initials
    val userInitials = if (isLoggedIn && userName.isNotBlank()) {
        val parts = userName.trim().split(" ")
        if (parts.size >= 2) {
            "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
        } else {
            userName.take(2).uppercase()
        }
    } else {
        "RK"
    }

    val navigationItems = listOf(
        Screen.Dashboard,
        Screen.MarketBazaar,
        Screen.DiseaseAi,
        Screen.Chat
    )

    val isOnboardingComplete by viewModel.isOnboardingComplete.collectAsState()

    val showBottomBar = currentRoute in navigationItems.map { it.route }
    val showTopBar = currentRoute in navigationItems.map { it.route }
    var selectedSchemeForDetail by remember { mutableStateOf<com.example.data.model.GovtSchemeInfo?>(null) }

    // High-performance nested scroll tracking for auto-hide bars
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Smooth sensitivity: Hide on deliberate downward scroll, restore on upward scroll
                if (available.y < -12f) {
                    if (isBarsVisible) isBarsVisible = false
                } else if (available.y > 16f) {
                    if (!isBarsVisible) isBarsVisible = true
                }
                return Offset.Zero
            }
        }
    }

    // Reset bar visibility on route change
    androidx.compose.runtime.LaunchedEffect(currentRoute) {
        isBarsVisible = true
    }

    // Fluid, smooth transitions with FastOutSlowInEasing for immersive edge-to-edge experience
    val barsAlpha by animateFloatAsState(
        targetValue = if (isBarsVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "barsAlpha"
    )

    val barsTranslationY by animateFloatAsState(
        targetValue = if (isBarsVisible) 0f else -130f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "barsTranslationY"
    )

    val bottomBarTranslationY by animateFloatAsState(
        targetValue = if (isBarsVisible) 0f else 180f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "bottomBarTranslationY"
    )

    val animatedTopPadding by animateDpAsState(
        targetValue = if (isBarsVisible && showTopBar && !isSplashActive && isOnboardingComplete) 80.dp else 0.dp,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "animatedTopPadding"
    )

    val animatedBottomPadding by animateDpAsState(
        targetValue = if (isBarsVisible && showBottomBar && !isSplashActive && isOnboardingComplete) 84.dp else 0.dp,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "animatedBottomPadding"
    )

    val isDark = isSystemInDarkTheme()
    val primaryGreen = Color(0xFF2E7D32)
    val darkGreen = Color(0xFF1B5E20)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(nestedScrollConnection)
    ) {
        // 1. Content layer (NavHost) - dynamically adjusts padding to fill the screen seamlessly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = animatedTopPadding, bottom = animatedBottomPadding)
        ) {
            if (isOnboardingComplete || isSplashActive) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route,
                        enterTransition = { fadeIn(animationSpec = tween(180)) + slideInHorizontally(initialOffsetX = { 50 }, animationSpec = tween(180)) },
                        exitTransition = { fadeOut(animationSpec = tween(150)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                        popExitTransition = { fadeOut(animationSpec = tween(150)) + slideOutHorizontally(targetOffsetX = { 50 }, animationSpec = tween(150)) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToPrices = {
                                    navController.navigate(Screen.MarketBazaar.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToDisease = {
                                    navController.navigate(Screen.DiseaseAi.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToPest = {
                                    navController.navigate("pest_management")
                                },
                                onNavigateToChat = {
                                    navController.navigate(Screen.Chat.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToAgronomyDesk = { navController.navigate("agronomy_desk") },
                                onNavigateToWeatherReport = { navController.navigate("full_weather_report") },
                                onNavigateToManageCrops = { navController.navigate("manage_crops") },
                                onNavigateToFertilizerCalculator = { navController.navigate("fertilizer_calculator") },
                                onNavigateToSchemeDetail = { scheme ->
                                    selectedSchemeForDetail = scheme
                                    navController.navigate("scheme_detail")
                                },
                                onNavigateToFarmLedger = { navController.navigate("farm_ledger") },
                                onNavigateToCropDiary = { navController.navigate("crop_diary") },
                                onNavigateToFarmInventory = { navController.navigate("farm_inventory") },
                                onNavigateToTankMix = { navController.navigate("tank_mix") }
                            )
                        }
                        composable(Screen.MarketBazaar.route) {
                            MarketBazaarScreen(
                                viewModel = viewModel,
                                onNavigateToReportRate = { navController.navigate("report_mandi_rate") },
                                onNavigateToCreatePost = { navController.navigate("create_community_post") }
                            )
                        }

                        composable(Screen.DiseaseAi.route) {
                            DiseaseAiScreen(viewModel = viewModel)
                        }
                        composable(Screen.Chat.route) {
                            ChatScreen(
                                viewModel = viewModel,
                                isBarsVisible = isBarsVisible,
                                onNavigateToAgronomyDesk = { navController.navigate("agronomy_desk") },
                                onNavigateToDisease = {
                                    navController.navigate(Screen.DiseaseAi.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable("pest_management") {
                            PestManagementScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToDeveloper = { navController.navigate("developer") },
                                onNavigateToLocationPicker = { navController.navigate("location_picker") },
                                onNavigateToLanguagePicker = { navController.navigate("language_picker") }
                            )
                        }
                        composable("developer") {
                            DeveloperScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("notifications") {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToPrices = {
                                    navController.navigate(Screen.MarketBazaar.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToDisease = {
                                    navController.navigate(Screen.DiseaseAi.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable("agronomy_desk") {
                            AgronomyDeskScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("manage_crops") {
                            ManageCropsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("full_weather_report") {
                            FullWeatherReportScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("fertilizer_calculator") {
                            SmartFertilizerCalculatorScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("scheme_detail") {
                            GovtSchemeDetailScreen(
                                scheme = selectedSchemeForDetail,
                                isHindi = isHindi,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("location_picker") {
                            LocationPickerScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("language_picker") {
                            LanguagePickerScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("create_community_post") {
                            AddCommunityPostScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("report_mandi_rate") {
                            ReportMandiRateScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("farm_ledger") {
                            FarmLedgerScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("crop_diary") {
                            CropDiaryScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("farm_inventory") {
                            FarmInventoryScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("tank_mix") {
                            TankMixCompatibilityScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                } else {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onFinished = { /* State updated in VM */ }
                    )
                }
            }

        // Custom High-Quality Dialog for alerts
        if (showNotificationDialog) {
            Dialog(
                onDismissRequest = { showNotificationDialog = false }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.96f)
                        .fillMaxHeight(0.78f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Alerts & Notifications",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hyperlocal updates for your farm",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            IconButton(onClick = { showNotificationDialog = false }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                .padding(vertical = 12.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Alert List
                        if (alerts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No recent alerts",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Mandi price spikes and unseasonal weather alerts will show up here.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(alerts) { alert ->
                                    val cardBg = if (alert.isRead) {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                    }
                                    
                                    val isWarning = alert.category.indexOf("Weather") >= 0 || alert.category.indexOf("Disease") >= 0
                                    val isPriceSpike = alert.category.indexOf("Spike") >= 0
                                    
                                    val icon = when {
                                        isWarning -> Icons.Filled.WarningAmber
                                        isPriceSpike -> Icons.Filled.TrendingUp
                                        else -> Icons.Filled.Info
                                    }
                                    
                                    val iconColor = when {
                                        isWarning -> Color(0xFFE65100)
                                        isPriceSpike -> Color(0xFF1B6D32)
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                    
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(cardBg)
                                            .clickable { viewModel.markAlertAsRead(alert.id) }
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(iconColor.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = iconColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = alert.title,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                
                                                if (!alert.isRead) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .background(Color(0xFFE65100), CircleShape)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = alert.message,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Bottom actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { viewModel.clearAlerts() },
                                modifier = Modifier.fillMaxWidth(0.6f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "Clear All Notifications",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Floating Animated Top App Bar Overlay
        if (showTopBar && !isSplashActive && isOnboardingComplete) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = barsAlpha
                        translationY = barsTranslationY
                    }
            ) {
                AgriTopAppBar(
                    isHindi = isHindi,
                    onToggleHindi = { viewModel.setHindi(it) },
                    unreadCount = unreadCount,
                    userInitials = userInitials,
                    userName = if (userName.isNotBlank()) userName else "Madhav Farmer",
                    userProfileImageUri = userProfileImageUri,
                    onNotificationClick = { navController.navigate("notifications") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToDeveloper = { navController.navigate("developer") }
                )
            }
        }

        // 3. Floating Animated Bottom Navigation Bar Overlay
        if (showBottomBar && !isSplashActive && isOnboardingComplete) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = barsAlpha
                        translationY = bottomBarTranslationY
                    }
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .testTag("bottom_nav")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navigationItems.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            val titleText = when (screen.route) {
                                "dashboard" -> if (isHindi) "मुख्यपृष्ठ" else "Home"
                                "market_bazaar" -> if (isHindi) "बाज़ार" else "Bazaar"
                                "disease" -> if (isHindi) "फसल डॉक्टर" else "Crops"
                                "chat" -> if (isHindi) "सलाहकार" else "Advisor"
                                else -> screen.title
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .touchFeedback(scaleDown = 0.92f) {
                                        if (currentRoute != screen.route) {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                    .testTag("nav_item_${screen.route}"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = isSelected,
                                    transitionSpec = {
                                        (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessHigh)) +
                                            scaleIn(initialScale = 0.85f)) togetherWith
                                            (fadeOut(animationSpec = tween(100)) + scaleOut(targetScale = 0.85f))
                                    },
                                    label = "nav_pill"
                                ) { targetSelected ->
                                    if (targetSelected) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.primary,
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
                                                        )
                                                    )
                                                )
                                                .padding(horizontal = 16.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = screen.selectedIcon,
                                                contentDescription = titleText,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = titleText,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .padding(10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = screen.unselectedIcon,
                                                contentDescription = titleText,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                                modifier = Modifier.size(22.dp)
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

        // Material 3 Expressive AgriAI Splash Overlay
        AnimatedVisibility(
            visible = isSplashActive,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            AgriSplashScreen(onFinished = { isSplashActive = false })
        }
    }
}

@Composable
fun SplashingLeafScreen(
    modifier: Modifier = Modifier,
    isDark: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_anim")
    
    // Continuous phase for wave & float animation
    val rawPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Pulse animation for outer aura rings
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Simulated progress state
    var progress by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val steps = 50
        for (i in 1..steps) {
            kotlinx.coroutines.delay(50)
            progress = i.toFloat() / steps
        }
    }

    val primaryGreen = Color(0xFF2E7D32)
    val darkGreen = Color(0xFF1B5E20)
    val goldAccent = Color(0xFFFFB300)

    // Rich background gradient
    val bgBrush = if (isDark) {
        Brush.radialGradient(
            colors = listOf(Color(0xFF143D1F), Color(0xFF0A1F11), Color(0xFF07120B)),
            radius = 1400f
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFFE8F5E9), Color(0xFFF1F8E9), Color(0xFFFFFFFF)),
            radius = 1400f
        )
    }

    val statusText = when {
        progress < 0.35f -> "🌱 मौसम व मंडी भाव सिंक हो रहे हैं..."
        progress < 0.70f -> "🌿 फसल सुरक्षा व मिट्टी डेस्क तैयार हो रहा है..."
        else -> "✨ तैयार है आपका कृषि सलाहकार..."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 48.dp, horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Central Branding & Animated Glass Shield Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(220.dp)
                ) {
                    // Outer Pulsing Glow Ring 1
                    Canvas(modifier = Modifier.size(190.dp * pulseScale)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primaryGreen.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                    }

                    // Outer Pulsing Glow Ring 2 (Gold Accent)
                    Canvas(modifier = Modifier.size(150.dp * (2.2f - pulseScale))) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(goldAccent.copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                    }

                    // Glassmorphic Elevated Center Emblem Shield
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(primaryGreen, darkGreen)
                                )
                            )
                            .border(
                                2.5.dp,
                                Brush.linearGradient(
                                    listOf(Color(0xFF81C784), goldAccent)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Leaf Wobble Icon
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = "AgriAI Logo",
                            tint = Color.White,
                            modifier = Modifier
                                .size(64.dp)
                                .graphicsLayer(
                                    rotationZ = kotlin.math.sin(rawPhase).toFloat() * 8f,
                                    scaleX = 1f + kotlin.math.sin(rawPhase * 2f).toFloat() * 0.05f,
                                    scaleY = 1f + kotlin.math.sin(rawPhase * 2f).toFloat() * 0.05f
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // App Title
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = if (isDark) Color.White else Color(0xFF1B3B22), fontWeight = FontWeight.ExtraBold)) {
                            append("Agri")
                        }
                        withStyle(style = SpanStyle(color = primaryGreen, fontWeight = FontWeight.ExtraBold)) {
                            append("AI")
                        }
                    },
                    fontSize = 38.sp,
                    letterSpacing = (-1).sp
                )

                // Subtitle Badge
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(primaryGreen.copy(alpha = 0.12f))
                        .border(1.dp, primaryGreen.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🌾 किसान मित्र • मंडी भाव, फसल सुरक्षा व सलाहकार",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryGreen
                    )
                }
            }

            // Bottom Progress Bar & Loading Status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color.White.copy(alpha = 0.85f) else Color(0xFF2E3D30)
                )

                // Modern Linear Progress Bar
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = primaryGreen,
                    trackColor = primaryGreen.copy(alpha = 0.18f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Credit
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(goldAccent)
                    )
                    Text(
                        text = "LIVE MANDI RATES • 15L SPRAY DOSAGE • 100% OFFLINE READY",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White.copy(alpha = 0.5f) else Color(0xFF687A6B),
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}
