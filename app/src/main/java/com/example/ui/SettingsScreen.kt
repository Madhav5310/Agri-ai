package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.viewmodel.AgriViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDeveloper: () -> Unit = {},
    onNavigateToLocationPicker: () -> Unit = {},
    onNavigateToLanguagePicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val priceAlertsEnabled by viewModel.priceAlertsEnabled.collectAsState()
    val weatherAlertsEnabled by viewModel.weatherAlertsEnabled.collectAsState()
    val diseaseAlertsEnabled by viewModel.diseaseAlertsEnabled.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val userProfileImageUri by viewModel.userProfileImageUri.collectAsState()

    var showEditNameDialog by remember { mutableStateOf(false) }
    var newFarmerName by remember { mutableStateOf("") }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var clearDataType by remember { mutableStateOf("ALL") } // "ALL", "INVENTORY", "DIARY", "LEDGER"
    var showAuthModal by remember { mutableStateOf(false) }
    var authIsSignUp by remember { mutableStateOf(false) }
    var authEmailInput by remember { mutableStateOf("") }
    var authNameInput by remember { mutableStateOf("") }
    var authPasswordInput by remember { mutableStateOf("") }
    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.setUserProfileImage(context, it)
        }
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { 
                    Text(
                        text = if (isHindi) "सेटिंग्स" else "Settings",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Section
            SettingsSection(title = if (isHindi) "प्रोफ़ाइल व खाता" else "Profile & Account") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), CircleShape)
                                    .clickable { photoPickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                if (userProfileImageUri != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(userProfileImageUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Profile Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = "Add Photo",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isLoggedIn && userName.isNotBlank()) userName else (if (isHindi) "किसान मित्र" else "Farmer Guest"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = {
                                            newFarmerName = userName
                                            showEditNameDialog = true
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Name",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = if (isLoggedIn && userEmail.isNotBlank()) userEmail else (if (isHindi) "अतिथि मोड • लॉगिन नहीं है" else "Guest Mode • Not logged in"),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = if (isHindi) "फोटो बदलने के लिए DP पर टैप करें" else "Tap avatar to change profile photo",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                )
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Real Email Sign In / Sign Up / Sign Out button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLoggedIn) {
                                Text(
                                    text = if (isHindi) "ईमेल खाता सक्रिय है" else "Email account connected",
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedButton(
                                    onClick = { viewModel.simulateSignOut() },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHindi) "लॉगआउट" else "Log Out", fontSize = 12.sp)
                                }
                            } else {
                                Text(
                                    text = if (isHindi) "डेटा सुरक्षित रखने हेतु लॉगिन करें" else "Sign in to backup your farm data",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        authIsSignUp = false
                                        showAuthModal = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHindi) "ईमेल लॉगिन" else "Email Sign In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Preferences Section
            SettingsSection(title = if (isHindi) "प्राथमिकताएं" else "Preferences") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.Language,
                            title = if (isHindi) "ऐप की भाषा" else "App Language",
                            subtitle = selectedLanguage,
                            onClick = onNavigateToLanguagePicker
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsItem(
                            icon = Icons.Default.LocationOn,
                            title = if (isHindi) "आपका स्थान" else "Your Location",
                            subtitle = userLocation,
                            onClick = onNavigateToLocationPicker
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsToggleItem(
                            icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            title = if (isHindi) "डार्क मोड" else "Dark Mode",
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) }
                        )
                    }
                }
            }

            // Notifications Section
            SettingsSection(title = if (isHindi) "नोटिफिकेशन" else "Notifications") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column {
                        SettingsToggleItem(
                            icon = Icons.Default.Notifications,
                            title = if (isHindi) "मंडी भाव अलर्ट" else "Mandi Price Alerts",
                            checked = priceAlertsEnabled,
                            onCheckedChange = { viewModel.setPriceAlertsEnabled(it) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsToggleItem(
                            icon = Icons.Default.Cloud,
                            title = if (isHindi) "मौसम अलर्ट" else "Weather Alerts",
                            checked = weatherAlertsEnabled,
                            onCheckedChange = { viewModel.setWeatherAlertsEnabled(it) }
                        )
                    }
                }
            }

            // Support & Developer Section
            SettingsSection(title = if (isHindi) "सहायता और डेवलपर" else "Support & Developer") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.Share,
                            title = if (isHindi) "ऐप साझा करें" else "Share App",
                            onClick = { /* Share logic */ }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsItem(
                            icon = Icons.Default.Star,
                            title = if (isHindi) "हमें रेट करें" else "Rate Us",
                            onClick = { /* Rate logic */ }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsItem(
                            icon = Icons.Default.Code,
                            title = if (isHindi) "डेवलपर प्रोफाइल" else "Developer Profiles",
                            subtitle = if (isHindi) "टीम से मिलें" else "Meet the team behind Agri AI",
                            onClick = onNavigateToDeveloper
                        )
                    }
                }
            }

            // Legal Section
            SettingsSection(title = if (isHindi) "कानूनी" else "Legal") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.Gavel,
                            title = if (isHindi) "गोपनीयता नीति" else "Privacy Policy",
                            onClick = { /* Privacy logic */ }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsItem(
                            icon = Icons.Default.Info,
                            title = if (isHindi) "नियम और शर्तें" else "Terms of Service",
                            onClick = { /* Terms logic */ }
                        )
                    }
                }
            }

            // Data Management & Reset Section (Real farmer controls)
            SettingsSection(title = if (isHindi) "डेटा प्रबंधन (Data Management)" else "Data Management") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.Storefront,
                            title = if (isHindi) "स्टॉक रजिस्टर खाली करें" else "Clear Farm Inventory",
                            subtitle = if (isHindi) "सभी खाद, बीज, दवा स्टॉक हटाएं" else "Wipe all stored inventory items",
                            onClick = {
                                clearDataType = "INVENTORY"
                                showClearDataDialog = true
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        SettingsItem(
                            icon = Icons.Default.ReceiptLong,
                            title = if (isHindi) "खर्च-आमदनी बहीखाता खाली करें" else "Clear Farm Ledger",
                            subtitle = if (isHindi) "सभी आय-व्यय रिकॉर्ड मिटाएं" else "Wipe all income & expense logs",
                            onClick = {
                                clearDataType = "LEDGER"
                                showClearDataDialog = true
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        SettingsItem(
                            icon = Icons.Default.MenuBook,
                            title = if (isHindi) "फसल डायरी खाली करें" else "Clear Crop Diary",
                            subtitle = if (isHindi) "सभी फील्ड नोट्स मिटाएं" else "Wipe all crop diary notes",
                            onClick = {
                                clearDataType = "DIARY"
                                showClearDataDialog = true
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        SettingsItem(
                            icon = Icons.Default.Delete,
                            title = if (isHindi) "सभी यूजर डेटा साफ़ करें (Clear All)" else "Clear All User Data",
                            subtitle = if (isHindi) "स्टॉक, बहीखाता, डायरी और स्कैन पूरी तरह खाली करें" else "Reset inventory, ledger, diary & scans to clean state",
                            onClick = {
                                clearDataType = "ALL"
                                showClearDataDialog = true
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Agri AI",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Version 2.4.0 (Stable)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "© 2026 Agri AI",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Edit Farmer Name Dialog
        if (showEditNameDialog) {
            AlertDialog(
                onDismissRequest = { showEditNameDialog = false },
                title = {
                    Text(
                        text = if (isHindi) "किसान का नाम बदलें" else "Edit Farmer Name",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isHindi) "अपना वास्तविक नाम या खेत का नाम दर्ज करें:" else "Enter your actual name or farm identifier:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = newFarmerName,
                            onValueChange = { newFarmerName = it },
                            placeholder = { Text(if (isHindi) "उदा. रामेश्वर पाटीदार" else "e.g. Rameshwar Patidar") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newFarmerName.isNotBlank()) {
                                viewModel.updateUserName(newFarmerName)
                            }
                            showEditNameDialog = false
                        }
                    ) {
                        Text(if (isHindi) "सुरक्षित करें" else "Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditNameDialog = false }) {
                        Text(if (isHindi) "रद्द करें" else "Cancel")
                    }
                }
            )
        }

        // Confirm Clear Data Dialog
        if (showClearDataDialog) {
            val titleText = when (clearDataType) {
                "INVENTORY" -> if (isHindi) "स्टॉक रजिस्टर खाली करें?" else "Clear Farm Inventory?"
                "LEDGER" -> if (isHindi) "बहीखाता खाली करें?" else "Clear Farm Ledger?"
                "DIARY" -> if (isHindi) "फसल डायरी खाली करें?" else "Clear Crop Diary?"
                else -> if (isHindi) "सारा डेटा खाली करें?" else "Clear All User Data?"
            }
            val bodyText = when (clearDataType) {
                "INVENTORY" -> if (isHindi)
                    "क्या आप सचमुच सारा स्टॉक डेटा हटाना चाहते हैं? इसके बाद आप अपना खुद का असली स्टॉक जोड़ सकेंगे।"
                else
                    "Are you sure you want to delete all inventory items? You can then add your own real stock."
                "LEDGER" -> if (isHindi)
                    "क्या आप सभी आय और व्यय प्रविष्टियां हटाना चाहते हैं?"
                else
                    "Are you sure you want to remove all income and expense records?"
                "DIARY" -> if (isHindi)
                    "क्या आप फसल डायरी के सभी फील्ड नोट्स हटाना चाहते हैं?"
                else
                    "Are you sure you want to remove all crop diary notes?"
                else -> if (isHindi)
                    "क्या आप स्टॉक, बहीखाता, डायरी और रोग स्कैन का सारा डेटा हटाकर ऐप को बिल्कुल नए, खाली रूप में शुरू करना चाहते हैं?"
                else
                    "Are you sure you want to clear all inventory, ledger, diary notes and scans to start completely fresh?"
            }

            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text(text = titleText, fontWeight = FontWeight.Bold) },
                text = { Text(text = bodyText, fontSize = 13.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            when (clearDataType) {
                                "INVENTORY" -> viewModel.clearAllFarmInventory()
                                "LEDGER" -> viewModel.clearAllFarmLedger()
                                "DIARY" -> viewModel.clearAllCropDiary()
                                "ALL" -> viewModel.resetAllUserData()
                            }
                            showClearDataDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(if (isHindi) "हाँ, खाली करें" else "Yes, Clear")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDataDialog = false }) {
                        Text(if (isHindi) "रद्द करें" else "Cancel")
                    }
                }
            )
        }

        // Email Sign In / Sign Up Dialog
        if (showAuthModal) {
            AlertDialog(
                onDismissRequest = { showAuthModal = false },
                icon = {
                    Icon(
                        imageVector = if (authIsSignUp) Icons.Default.PersonAdd else Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = if (authIsSignUp) 
                            (if (isHindi) "नया किसान खाता बनाएं" else "Create Farmer Account")
                        else 
                            (if (isHindi) "ईमेल से साइन इन करें" else "Sign In with Email"),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (authIsSignUp)
                                (if (isHindi) "अपने खेत का डेटा सुरक्षित रखने के लिए अपना विवरण दर्ज करें:" else "Enter details to register and securely sync farm records:")
                            else
                                (if (isHindi) "अपने पंजीकृत ईमेल और पासवर्ड से लॉगिन करें:" else "Enter your registered email and password:"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (authIsSignUp) {
                            OutlinedTextField(
                                value = authNameInput,
                                onValueChange = { authNameInput = it },
                                label = { Text(if (isHindi) "किसान का पूरा नाम" else "Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(Icons.Default.Person, null) }
                            )
                        }

                        OutlinedTextField(
                            value = authEmailInput,
                            onValueChange = { authEmailInput = it },
                            label = { Text(if (isHindi) "ईमेल पता (Email)" else "Email Address") },
                            placeholder = { Text("kisan@example.com") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Email, null) }
                        )

                        OutlinedTextField(
                            value = authPasswordInput,
                            onValueChange = { authPasswordInput = it },
                            label = { Text(if (isHindi) "पासवर्ड (कम से कम 6 अक्षर)" else "Password (min 6 chars)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Key, null) }
                        )

                        if (authError != null) {
                            Text(
                                text = authError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        TextButton(
                            onClick = { authIsSignUp = !authIsSignUp },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (authIsSignUp)
                                    (if (isHindi) "पहले से खाता है? लॉगिन करें" else "Already have an account? Sign In")
                                else
                                    (if (isHindi) "खाता नहीं है? नया बनाएं" else "New farmer? Create an account"),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (authIsSignUp) {
                                viewModel.simulateSignUp(
                                    email = authEmailInput.trim(),
                                    name = authNameInput.trim().ifBlank { "किसान मित्र" },
                                    pass = authPasswordInput.trim(),
                                    onSuccess = { showAuthModal = false }
                                )
                            } else {
                                viewModel.simulateSignIn(
                                    email = authEmailInput.trim(),
                                    pass = authPasswordInput.trim(),
                                    onSuccess = { showAuthModal = false }
                                )
                            }
                        },
                        enabled = !isAuthLoading && authEmailInput.isNotBlank() && authPasswordInput.length >= 6,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isAuthLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (authIsSignUp) 
                                    (if (isHindi) "खाता बनाएं" else "Create Account")
                                else 
                                    (if (isHindi) "साइन इन" else "Sign In")
                            )
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAuthModal = false }) {
                        Text(if (isHindi) "रद्द करें" else "Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 12.dp),
            letterSpacing = 1.sp
        )
        content()
    }
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { 
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            ) 
        },
        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(20.dp)) },
        modifier = Modifier.clickable { onClick() },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
fun SettingsToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
        leadingContent = { 
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            ) 
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        modifier = Modifier.clickable { onCheckedChange(!checked) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
