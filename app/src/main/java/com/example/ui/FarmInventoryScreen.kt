package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.FarmInventoryItem
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmInventoryScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val inventoryItems by viewModel.farmInventoryItems.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") } // "All", "Low Stock", "Expiring Soon", "Expired"

    var showAddItemSheet by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<FarmInventoryItem?>(null) }
    var itemToDelete by remember { mutableStateOf<FarmInventoryItem?>(null) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val currentTime = System.currentTimeMillis()
    val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000L

    // Metrics calculations
    val totalItemsCount = inventoryItems.size
    val totalEstValue = inventoryItems.sumOf { it.purchasePrice }
    val lowStockCount = inventoryItems.count { it.quantity <= it.minThresholdQuantity }
    val expiringSoonCount = inventoryItems.count {
        it.expiryTimestamp > currentTime && it.expiryTimestamp <= (currentTime + thirtyDaysMillis)
    }
    val expiredCount = inventoryItems.count {
        it.expiryTimestamp in 1..currentTime
    }

    // Filter items
    val filteredItems = inventoryItems.filter { item ->
        val matchesSearch = searchQuery.isBlank() ||
                item.itemName.contains(searchQuery, ignoreCase = true) ||
                item.companyOrBrand.contains(searchQuery, ignoreCase = true) ||
                item.storageLocation.contains(searchQuery, ignoreCase = true) ||
                item.notes.contains(searchQuery, ignoreCase = true)

        val matchesCategory = selectedCategoryFilter == "All" || item.category.equals(selectedCategoryFilter, ignoreCase = true)

        val matchesStatus = when (selectedStatusFilter) {
            "Low Stock" -> item.quantity <= item.minThresholdQuantity
            "Expiring Soon" -> item.expiryTimestamp > currentTime && item.expiryTimestamp <= (currentTime + thirtyDaysMillis)
            "Expired" -> item.expiryTimestamp in 1..currentTime
            else -> true
        }

        matchesSearch && matchesCategory && matchesStatus
    }

    val categories = listOf(
        "All" to if (isHindi) "सभी" else "All",
        "Fertilizer" to if (isHindi) "उर्वरक/खाद" else "Fertilizer",
        "Pesticide" to if (isHindi) "कीटनाशक" else "Pesticide",
        "Seed" to if (isHindi) "बीज" else "Seeds",
        "Fungicide" to if (isHindi) "फफूंदनाशक" else "Fungicide",
        "Bio/Organic" to if (isHindi) "जैविक/टॉनिक" else "Bio/Tonic"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "कृषि स्टॉक" else "Farm Inventory",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Items Stored : ${inventoryItems.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("inventory_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddItemSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("add_inventory_item_fab")
                    .touchFeedback()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "नया स्टॉक जोड़ें" else "Add Stock",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp)
        ) {
            // KPI Summary Dashboard Card
            item {
                InventoryKpiDashboardCard(
                    isHindi = isHindi,
                    totalItems = totalItemsCount,
                    totalValue = totalEstValue,
                    lowStockCount = lowStockCount,
                    expiringCount = expiringSoonCount,
                    expiredCount = expiredCount,
                    onSelectStatus = { selectedStatusFilter = it }
                )
            }

            // Search and Status Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inventory_search_bar"),
                        placeholder = {
                            Text(
                                text = if (isHindi) "स्टॉक खोजें..." else "Search inventory...",
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        singleLine = true
                    )

                    // Category Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { (catKey, catLabel) ->
                            val isSelected = selectedCategoryFilter == catKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategoryFilter = catKey },
                                label = { Text(catLabel, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    // Status Filters Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val statusList = listOf(
                            "All" to if (isHindi) "सभी स्थिति" else "All Status",
                            "Low Stock" to if (isHindi) "⚠️ कम स्टॉक ($lowStockCount)" else "⚠️ Low Stock ($lowStockCount)",
                            "Expiring Soon" to if (isHindi) "⏳ जल्द एक्सपायर ($expiringSoonCount)" else "⏳ Expiring Soon ($expiringSoonCount)",
                            "Expired" to if (isHindi) "❌ एक्सपायर ($expiredCount)" else "❌ Expired ($expiredCount)"
                        )
                        items(statusList) { (stKey, stLabel) ->
                            val isSelected = selectedStatusFilter == stKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatusFilter = stKey },
                                label = { Text(stLabel, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (stKey) {
                                        "Low Stock" -> Color(0xFFFFF3E0)
                                        "Expiring Soon" -> Color(0xFFFFFDE7)
                                        "Expired" -> Color(0xFFFFEBEE)
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    selectedLabelColor = when (stKey) {
                                        "Low Stock" -> Color(0xFFE65100)
                                        "Expiring Soon" -> Color(0xFFF57F17)
                                        "Expired" -> Color(0xFFC62828)
                                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                )
                            )
                        }
                    }
                }
            }

            // Inventory Item Count Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "उपलब्ध स्टॉक सामग्री (${filteredItems.size})" else "Stock Inventory Items (${filteredItems.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (selectedCategoryFilter != "All" || selectedStatusFilter != "All" || searchQuery.isNotBlank()) {
                        Text(
                            text = if (isHindi) "फ़िल्टर हटाएं" else "Reset Filters",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                selectedCategoryFilter = "All"
                                selectedStatusFilter = "All"
                                searchQuery = ""
                            }
                        )
                    }
                }
            }

            // Items List or Empty State
            if (filteredItems.isEmpty()) {
                item {
                    InventoryEmptyStateCard(
                        isHindi = isHindi,
                        onAddClick = { showAddItemSheet = true }
                    )
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    FarmInventoryItemCard(
                        item = item,
                        isHindi = isHindi,
                        onQuickQuantityChange = { delta ->
                            viewModel.updateFarmInventoryQuantity(item.id, item.quantity + delta)
                        },
                        onEditClick = { itemToEdit = item },
                        onDeleteClick = { itemToDelete = item }
                    )
                }
            }
        }
    }

    // Add Stock Item Bottom Sheet
    if (showAddItemSheet) {
        AddOrEditInventorySheet(
            isHindi = isHindi,
            existingItem = null,
            onDismiss = { showAddItemSheet = false },
            onSave = { name, cat, qty, unit, minTh, price, pDate, expDate, expTs, location, brand, notes ->
                viewModel.addFarmInventoryItem(
                    itemName = name,
                    category = cat,
                    quantity = qty,
                    unit = unit,
                    minThreshold = minTh,
                    purchasePrice = price,
                    purchaseDate = pDate,
                    expiryDate = expDate,
                    expiryTimestamp = expTs,
                    storageLocation = location,
                    companyOrBrand = brand,
                    notes = notes
                )
                showAddItemSheet = false
            }
        )
    }

    // Edit Stock Item Bottom Sheet
    itemToEdit?.let { editingItem ->
        AddOrEditInventorySheet(
            isHindi = isHindi,
            existingItem = editingItem,
            onDismiss = { itemToEdit = null },
            onSave = { name, cat, qty, unit, minTh, price, pDate, expDate, expTs, location, brand, notes ->
                viewModel.updateFarmInventoryItem(
                    editingItem.copy(
                        itemName = name,
                        category = cat,
                        quantity = qty,
                        unit = unit,
                        minThresholdQuantity = minTh,
                        purchasePrice = price,
                        purchaseDate = pDate,
                        expiryDate = expDate,
                        expiryTimestamp = expTs,
                        storageLocation = location,
                        companyOrBrand = brand,
                        notes = notes
                    )
                )
                itemToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    itemToDelete?.let { deletingItem ->
        Dialog(onDismissRequest = { itemToDelete = null }) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "स्टॉक रिकॉर्ड हटाएं?" else "Delete Stock Item?",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (isHindi)
                            "क्या आप '${deletingItem.itemName}' को स्टॉक रजिस्टर से हटाना चाहते हैं?"
                        else
                            "Are you sure you want to remove '${deletingItem.itemName}' from your inventory register?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { itemToDelete = null }) {
                            Text(text = if (isHindi) "रद्द करें" else "Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.deleteFarmInventoryItem(deletingItem.id)
                                itemToDelete = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(text = if (isHindi) "हटाएं" else "Delete")
                        }
                    }
                }
            }
        }
    }

    // Clear All Inventory Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = if (isHindi) "सभी स्टॉक रिकॉर्ड हटाएं?" else "Clear All Inventory?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isHindi)
                        "क्या आप स्टॉक रजिस्टर का पूरा डेटा हटाना चाहते हैं? इसके बाद आप अपनी असली बोरियां, बीज और दवाइयां जोड़ सकते हैं।"
                    else
                        "Do you want to clear all inventory items? You can then add your own genuine fertilizers, seeds, and pesticides.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllFarmInventory()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isHindi) "हाँ, सब खाली करें" else "Yes, Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun InventoryKpiDashboardCard(
    isHindi: Boolean,
    totalItems: Int,
    totalValue: Double,
    lowStockCount: Int,
    expiringCount: Int,
    expiredCount: Int,
    onSelectStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E7D32).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isHindi) "गोदाम स्टॉक सारांश" else "Inventory Stock Overview",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "घर व खेत में उपलब्ध कृषि आदान" else "Farm inputs available on-premise",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "₹${"%,.0f".format(totalValue)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(12.dp))

            // 3 Actionable KPI Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Total Items
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectStatus("All") },
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$totalItems",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "कुल सामग्री" else "Total Items",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 2. Low Stock
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectStatus("Low Stock") },
                    color = if (lowStockCount > 0) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$lowStockCount",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (lowStockCount > 0) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "कम स्टॉक" else "Low Stock",
                            fontSize = 10.sp,
                            fontWeight = if (lowStockCount > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (lowStockCount > 0) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 3. Expiring / Expired
                val riskCount = expiringCount + expiredCount
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectStatus(if (expiredCount > 0) "Expired" else "Expiring Soon") },
                    color = if (riskCount > 0) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$riskCount",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (riskCount > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "एक्सपायरी अलर्ट" else "Expiry Risk",
                            fontSize = 10.sp,
                            fontWeight = if (riskCount > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (riskCount > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryAlertCalloutBanner(
    isHindi: Boolean,
    expiredCount: Int,
    expiringCount: Int,
    lowStockCount: Int,
    onFilterLow: () -> Unit,
    onFilterExpiring: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFFF57F17),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isHindi) "⚠️ किसान स्टॉक चेतावनी (Action Required)" else "⚠️ Inventory Alert (Action Required)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val alertText = buildString {
                if (expiredCount > 0) {
                    append(if (isHindi) "• $expiredCount दवा/खाद की एक्सपायरी निकल चुकी है, इसका उपयोग न करें।\n" else "• $expiredCount chemical(s) expired, do not use on crops.\n")
                }
                if (expiringCount > 0) {
                    append(if (isHindi) "• $expiringCount कीटनाशक/बीज अगले 30 दिनों में एक्सपायर होने वाले हैं!\n" else "• $expiringCount item(s) expiring within 30 days, prioritize use!\n")
                }
                if (lowStockCount > 0) {
                    append(if (isHindi) "• $lowStockCount आवश्यक आदान का स्टॉक न्यूनतम सीमा से नीचे है, समय पर खरीदारी करें।" else "• $lowStockCount item(s) critically low, reorder in time.")
                }
            }.trimEnd()

            Text(
                text = alertText,
                fontSize = 12.sp,
                color = Color(0xFF5D4037),
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (expiringCount > 0 || expiredCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFCDD2),
                        modifier = Modifier.clickable { onFilterExpiring() }
                    ) {
                        Text(
                            text = if (isHindi) "एक्सपायरी सूची देखें →" else "View Expiring →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB71C1C),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (lowStockCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFE082),
                        modifier = Modifier.clickable { onFilterLow() }
                    ) {
                        Text(
                            text = if (isHindi) "कम स्टॉक सूची देखें →" else "View Low Stock →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FarmInventoryItemCard(
    item: FarmInventoryItem,
    isHindi: Boolean,
    onQuickQuantityChange: (Double) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTime = System.currentTimeMillis()
    val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000L

    val isExpired = item.expiryTimestamp in 1..currentTime
    val isExpiringSoon = !isExpired && item.expiryTimestamp > currentTime && item.expiryTimestamp <= (currentTime + thirtyDaysMillis)
    val isLowStock = item.quantity <= item.minThresholdQuantity

    val categoryColor = when (item.category.lowercase()) {
        "fertilizer" -> Color(0xFF2E7D32)
        "pesticide" -> Color(0xFFC2185B)
        "seed" -> Color(0xFFE65100)
        "fungicide" -> Color(0xFF1565C0)
        else -> Color(0xFF6A1B9A)
    }

    val categoryLabel = when (item.category.lowercase()) {
        "fertilizer" -> if (isHindi) "उर्वरक/खाद" else "Fertilizer"
        "pesticide" -> if (isHindi) "कीटनाशक" else "Pesticide"
        "seed" -> if (isHindi) "बीज" else "Seed"
        "fungicide" -> if (isHindi) "फफूंदनाशक" else "Fungicide"
        else -> if (isHindi) "जैविक/अन्य" else "Bio/Other"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isExpired -> Color(0xFFFFF5F5)
                isExpiringSoon -> Color(0xFFFFFDF0)
                isLowStock -> Color(0xFFFFF8F0)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.dp,
            when {
                isExpired -> Color(0xFFEF5350)
                isExpiringSoon -> Color(0xFFFFCA28)
                isLowStock -> Color(0xFFFFB74D)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category Badge + Item Name + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = categoryColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = categoryLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (item.companyOrBrand.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = item.companyOrBrand,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Item Title
            Text(
                text = item.itemName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quantity & Quick Adjuster Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isHindi) "वर्तमान उपलब्ध मात्रा:" else "Current Stock Available:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (item.quantity % 1.0 == 0.0) "${item.quantity.toInt()}" else "%.1f".format(item.quantity),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isLowStock) Color(0xFFE65100) else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.unit,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }

                    // Quick Step +/- Buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onQuickQuantityChange(-1.0) },
                            enabled = item.quantity > 0.0,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .touchFeedback()
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Deduct 1", modifier = Modifier.size(16.dp))
                        }

                        IconButton(
                            onClick = { onQuickQuantityChange(1.0) },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .touchFeedback()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add 1", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Status Badges (Low Stock / Expiry)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Expiry Badge
                if (item.expiryDate.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isExpired -> Color(0xFFFFCDD2)
                            isExpiringSoon -> Color(0xFFFFF9C4)
                            else -> Color(0xFFE8F5E9)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    isExpired -> Icons.Default.ErrorOutline
                                    isExpiringSoon -> Icons.Default.HourglassBottom
                                    else -> Icons.Default.CheckCircle
                                },
                                contentDescription = null,
                                tint = when {
                                    isExpired -> Color(0xFFC62828)
                                    isExpiringSoon -> Color(0xFFF57F17)
                                    else -> Color(0xFF2E7D32)
                                },
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isExpired -> if (isHindi) "❌ एक्सपायर: ${item.expiryDate}" else "❌ Expired: ${item.expiryDate}"
                                    isExpiringSoon -> if (isHindi) "⏳ जल्द एक्सपायर: ${item.expiryDate}" else "⏳ Expiring Soon: ${item.expiryDate}"
                                    else -> if (isHindi) "✓ सुरक्षित: ${item.expiryDate}" else "✓ Valid: ${item.expiryDate}"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isExpired -> Color(0xFFC62828)
                                    isExpiringSoon -> Color(0xFFF57F17)
                                    else -> Color(0xFF2E7D32)
                                }
                            )
                        }
                    }
                }

                // Low Stock Badge
                if (isLowStock) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFE0B2)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isHindi) "⚠️ कम स्टॉक" else "⚠️ Low Stock",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Metadata Row: Storage Location & Purchase Cost
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = item.storageLocation.ifBlank { if (isHindi) "घर का गोदाम" else "Farm Storage" },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (item.purchasePrice > 0.0) {
                    Text(
                        text = if (isHindi) "लागत: ₹${"%,.0f".format(item.purchasePrice)}" else "Cost: ₹${"%,.0f".format(item.purchasePrice)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Notes / Remarks if available
            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "📝 ${item.notes}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun InventoryEmptyStateCard(
    isHindi: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = if (isHindi) "कोई स्टॉक रिकॉर्ड नहीं मिला" else "No Stock Items Found",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (isHindi)
                    "घर पर रखी खाद की बोरियों, बीज या कीटनाशक दवाओं को दर्ज करें ताकि समय पर एक्सपायरी व कम स्टॉक की सूचना मिले।"
                else
                    "Add fertilizers, seed bags or chemicals stored at home to track quantities and expiry alerts.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isHindi) "पहला स्टॉक जोड़ें" else "Add First Item")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddOrEditInventorySheet(
    isHindi: Boolean,
    existingItem: FarmInventoryItem?,
    onDismiss: () -> Unit,
    onSave: (
        itemName: String,
        category: String,
        quantity: Double,
        unit: String,
        minThreshold: Double,
        purchasePrice: Double,
        purchaseDate: String,
        expiryDate: String,
        expiryTimestamp: Long,
        storageLocation: String,
        companyOrBrand: String,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var itemName by remember { mutableStateOf(existingItem?.itemName ?: "") }
    var category by remember { mutableStateOf(existingItem?.category ?: "Fertilizer") }
    var quantityText by remember { mutableStateOf(existingItem?.quantity?.let { if (it % 1.0 == 0.0) "${it.toInt()}" else "$it" } ?: "1") }
    var unit by remember { mutableStateOf(existingItem?.unit ?: "Bags (बोरी)") }
    var minThresholdText by remember { mutableStateOf(existingItem?.minThresholdQuantity?.let { if (it % 1.0 == 0.0) "${it.toInt()}" else "$it" } ?: "1") }
    var purchasePriceText by remember { mutableStateOf(existingItem?.purchasePrice?.let { if (it > 0) "${it.toInt()}" else "" } ?: "") }
    var expiryDateText by remember { mutableStateOf(existingItem?.expiryDate ?: "") }
    var expiryTimestamp by remember { mutableStateOf(existingItem?.expiryTimestamp ?: 0L) }
    var storageLocation by remember { mutableStateOf(existingItem?.storageLocation ?: if (isHindi) "घर का गोदाम" else "Home Storage") }
    var companyOrBrand by remember { mutableStateOf(existingItem?.companyOrBrand ?: "") }
    var notes by remember { mutableStateOf(existingItem?.notes ?: "") }
    var showError by remember { mutableStateOf(false) }

    val quickItemsByCat = when (category) {
        "Fertilizer" -> listOf("इफको यूरिया (Neem Coated)", "डीएपी 18:46:00 (DAP)", "एनपीके 19:19:19", "पोटाश (MOP)", "जिंक सल्फेट 33%", "बेंटोनाइट सल्फर 90%")
        "Pesticide" -> listOf("कोराजन (Coragen 18.5%)", "क्लोरोपायरीफॉस 50%", "इमिडाक्लोप्रिड 17.8%", "नीम तेल (10000 PPM)", "एलिमेंटल स्प्रे")
        "Seed" -> listOf("श्रीराम सुपर 303 गेहूं", "गेहूं HD-3086", "सोयाबीन JS-2034", "सरसों पायनियर 45S46", "चना JG-11")
        "Fungicide" -> listOf("साफ फफूंदनाशक (Saaf)", "टेबुकोनाज़ोल", "कॉपर ऑक्सीक्लोराइड", "कार्बेंडाजिम 50% WP")
        else -> listOf("जीवामृत", "बायो-जाइम टॉनिक", "वेस्ट डीकंपोजर", "सागरिका इफको")
    }

    val availableUnits = listOf("Bags (बोरी)", "Kg (किलो)", "Liters (लीटर)", "Packets (पैकेट)", "Bottles (बोतल)")

    val popularStoragePlaces = listOf(
        if (isHindi) "घर का गोदाम" else "Home Storage",
        if (isHindi) "खेत का कमरा" else "Farm Room",
        if (isHindi) "दवा पेटी (अलमारी)" else "Cabinet/Locker",
        if (isHindi) "खुला शेड" else "Open Shed"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingItem == null) {
                        if (isHindi) "📦 नया स्टॉक दर्ज करें" else "📦 Add Stock Item"
                    } else {
                        if (isHindi) "✏️ स्टॉक विवरण बदलें" else "✏️ Edit Stock Item"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

            // Category Selection Chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isHindi) "श्रेणी चुनें (Category) *" else "Select Category *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cats = listOf(
                        "Fertilizer" to if (isHindi) "उर्वरक/खाद" else "Fertilizer",
                        "Pesticide" to if (isHindi) "कीटनाशक" else "Pesticide",
                        "Seed" to if (isHindi) "बीज" else "Seed",
                        "Fungicide" to if (isHindi) "फफूंदनाशक" else "Fungicide",
                        "Bio/Organic" to if (isHindi) "जैविक/टॉनिक" else "Bio/Tonic"
                    )
                    items(cats) { (catKey, catLabel) ->
                        val isSelected = category == catKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { category = catKey },
                            label = { Text(catLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Quick Preset Suggestions
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isHindi) "लोकप्रिय सामग्री (टैप करें):" else "Popular Items (Tap to auto-fill):",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickItemsByCat.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.clickable {
                                itemName = preset
                                if (preset.contains("IFFCO", ignoreCase = true)) companyOrBrand = "IFFCO"
                                if (preset.contains("कोराजन", ignoreCase = true)) {
                                    companyOrBrand = "Bayer"
                                    unit = "Bottles (बोतल)"
                                }
                                if (preset.contains("साफ", ignoreCase = true)) {
                                    companyOrBrand = "UPL"
                                    unit = "Packets (पैकेट)"
                                }
                            }
                        ) {
                            Text(
                                text = "+ $preset",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Item Name TextField
            OutlinedTextField(
                value = itemName,
                onValueChange = {
                    itemName = it
                    if (showError) showError = false
                },
                label = { Text(if (isHindi) "सामग्री का नाम (उदा. यूरिया / कोराजन) *" else "Item Name *") },
                isError = showError && itemName.isBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Quantity & Unit in Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text(if (isHindi) "मात्रा *" else "Quantity *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = if (isHindi) "इकाई (Unit):" else "Unit:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(availableUnits) { u ->
                            val isSelected = unit == u
                            FilterChip(
                                selected = isSelected,
                                onClick = { unit = u },
                                label = { Text(u.substringBefore(" "), fontSize = 10.sp) }
                            )
                        }
                    }
                }
            }

            // Minimum Threshold & Purchase Price in Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = minThresholdText,
                    onValueChange = { minThresholdText = it },
                    label = { Text(if (isHindi) "कम स्टॉक सीमा" else "Low Stock Limit") },
                    placeholder = { Text("1.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = purchasePriceText,
                    onValueChange = { purchasePriceText = it },
                    label = { Text(if (isHindi) "कुल लागत (₹)" else "Purchase Cost (₹)") },
                    placeholder = { Text("उदा. 1350") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Expiry Date Field & Quick Expiry Presets
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = expiryDateText,
                    onValueChange = { expiryDateText = it },
                    label = { Text(if (isHindi) "एक्सपायरी तारीख (Expiry Date)" else "Expiry Date") },
                    placeholder = { Text("उदा. 30 Dec 2027") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = if (isHindi) "त्वरित एक्सपायरी चुनें:" else "Quick Expiry Presets:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val presets = listOf(
                        "+1 महीना" to 30,
                        "+6 महीने" to 180,
                        "+1 वर्ष" to 365,
                        "+2 वर्ष" to 730
                    )
                    presets.forEach { (label, days) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.clickable {
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, days)
                                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                expiryDateText = sdf.format(cal.time)
                                expiryTimestamp = cal.timeInMillis
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Storage Location with chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = storageLocation,
                    onValueChange = { storageLocation = it },
                    label = { Text(if (isHindi) "रखने का स्थान (Storage Location)" else "Storage Location") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    popularStoragePlaces.forEach { place ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.clickable { storageLocation = place }
                        ) {
                            Text(
                                text = place,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Company or Brand & Notes
            OutlinedTextField(
                value = companyOrBrand,
                onValueChange = { companyOrBrand = it },
                label = { Text(if (isHindi) "कंपनी / ब्रांड (उदा. IFFCO, Bayer, UPL)" else "Company / Brand") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (isHindi) "अतिरिक्त टिप्पणी / प्रयोग निर्देश" else "Notes / Application Dosage") },
                placeholder = { Text(if (isHindi) "उदा. 45 kg बैग, बुवाई के 25 दिन बाद छिड़कें" else "e.g. Apply 2ml/Ltr for stem borer") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            if (showError) {
                Text(
                    text = if (isHindi) "कृपया सामग्री का नाम भरें।" else "Please enter item name.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            // Submit Button
            Button(
                onClick = {
                    if (itemName.isNotBlank()) {
                        val parsedQuantity = quantityText.toDoubleOrNull() ?: 1.0
                        val parsedMinTh = minThresholdText.toDoubleOrNull() ?: 1.0
                        val parsedPrice = purchasePriceText.toDoubleOrNull() ?: 0.0

                        // Calculate timestamp if not manually chosen from preset
                        var finalExpTs = expiryTimestamp
                        if (finalExpTs == 0L && expiryDateText.isNotBlank()) {
                            try {
                                val parsed = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).parse(expiryDateText.trim())
                                if (parsed != null) finalExpTs = parsed.time
                            } catch (e: Exception) {
                                // Default roughly 1 year ahead if unparseable
                                finalExpTs = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000L)
                            }
                        }

                        val nowStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

                        onSave(
                            itemName,
                            category,
                            parsedQuantity,
                            unit,
                            parsedMinTh,
                            parsedPrice,
                            existingItem?.purchaseDate ?: nowStr,
                            expiryDateText,
                            finalExpTs,
                            storageLocation,
                            companyOrBrand,
                            notes
                        )
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_inventory_item_btn")
                    .touchFeedback(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (existingItem == null) {
                        if (isHindi) "स्टॉक रजिस्टर में सुरक्षित करें" else "Save to Inventory"
                    } else {
                        if (isHindi) "परिवर्तन सहेजें" else "Save Changes"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
