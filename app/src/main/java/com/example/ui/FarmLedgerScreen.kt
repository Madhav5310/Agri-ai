package com.example.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FarmLedgerRecord
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmLedgerScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val records by viewModel.farmLedgerRecords.collectAsState()
    val context = LocalContext.current

    var selectedFilterSeason by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val seasons = listOf("All", "Rabi 2026", "Kharif 2026", "Zaid 2026")

    val filteredRecords = if (selectedFilterSeason == "All") {
        records
    } else {
        records.filter { it.season == selectedFilterSeason }
    }

    val totalExpense = filteredRecords.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }
    val totalIncome = filteredRecords.filter { it.entryType == "INCOME" }.sumOf { it.amount }
    val netProfit = totalIncome - totalExpense
    val roi = if (totalExpense > 0) ((netProfit / totalExpense) * 100).toInt() else 0

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "कृषि खाता" else "Farm Ledger",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Records : ${records.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("ledger_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            shareLedgerSummary(
                                context = context,
                                season = selectedFilterSeason,
                                income = totalIncome,
                                expense = totalExpense,
                                profit = netProfit,
                                roi = roi,
                                isHindi = isHindi
                            )
                        },
                        modifier = Modifier.testTag("ledger_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Ledger Summary",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("add_ledger_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    Text(
                        text = if (isHindi) "नया खर्च / बिक्री" else "Add Entry",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Season Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(seasons) { season ->
                        val isSelected = selectedFilterSeason == season
                        val displayLabel = when (season) {
                            "All" -> if (isHindi) "सभी" else "All"
                            "Rabi 2026" -> if (isHindi) "रबी 2026" else "Rabi 2026"
                            "Kharif 2026" -> if (isHindi) "खरीफ 2026" else "Kharif 2026"
                            "Zaid 2026" -> if (isHindi) "जायद 2026" else "Zaid 2026"
                            else -> season
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilterSeason = season },
                            label = { Text(displayLabel, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Summary Profit/Loss Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (netProfit >= 0) {
                            Color(0xFF1B5E20).copy(alpha = 0.08f)
                        } else {
                            Color(0xFFB71C1C).copy(alpha = 0.08f)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            if (netProfit >= 0) {
                                listOf(Color(0xFF2E7D32), Color(0xFF66BB6A))
                            } else {
                                listOf(Color(0xFFC62828), Color(0xFFEF5350))
                            }
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (netProfit >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                    contentDescription = null,
                                    tint = if (netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = if (isHindi) "शुद्ध कृषि लाभ / हानि (Net Profit)" else "Net Farm Profit / Loss",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                            ) {
                                Text(
                                    text = "ROI: ${if (roi >= 0) "+$roi%" else "$roi%"}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = (if (netProfit >= 0) "+ " else "- ") + currencyFormat.format(Math.abs(netProfit)),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isHindi) "कुल आमदनी (उपज बिक्री)" else "Total Income (Sales)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currencyFormat.format(totalIncome),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isHindi) "कुल लागत (खर्च)" else "Total Production Cost",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currencyFormat.format(totalExpense),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "खाता बही प्रविष्टियां (${filteredRecords.size})" else "Ledger Entries (${filteredRecords.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (filteredRecords.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearAllFarmLedgerRecords() }
                        ) {
                            Text(
                                text = if (isHindi) "सभी हटाएं" else "Clear All",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Entries List
            if (filteredRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (isHindi) "कोई प्रविष्टि नहीं मिली" else "No ledger records found",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isHindi) "नीचे दिए गए '+' बटन से अपना बीज, खाद, जुताई खर्च या मंडी बिक्री दर्ज करें।" else "Tap the '+' button below to log your seed, fertilizer, spray cost, or mandi sale.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.id }) { record ->
                    LedgerEntryCard(
                        record = record,
                        isHindi = isHindi,
                        onDelete = { viewModel.deleteFarmLedgerRecord(record.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    if (showAddDialog) {
        AddLedgerEntryDialog(
            isHindi = isHindi,
            onDismiss = { showAddDialog = false },
            onConfirm = { crop, season, type, category, amount, qty, rate, notes ->
                viewModel.addFarmLedgerRecord(
                    cropName = crop,
                    season = season,
                    entryType = type,
                    category = category,
                    amount = amount,
                    quantity = qty,
                    ratePerUnit = rate,
                    notes = notes
                )
                showAddDialog = false
            }
        )
    }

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
                    text = if (isHindi) "बहीखाता खाली करें?" else "Clear Farm Ledger?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isHindi)
                        "क्या आप सभी आय और खर्च के रिकॉर्ड हटाना चाहते हैं? इसके बाद आप अपनी नई फसल के हिसाब-किताब खुद दर्ज कर सकेंगे।"
                    else
                        "Do you want to clear all income and expense records? You can then track your actual crop expenses.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllFarmLedger()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isHindi) "हाँ, खाली करें" else "Yes, Clear")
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
fun LedgerEntryCard(
    record: FarmLedgerRecord,
    isHindi: Boolean,
    onDelete: () -> Unit
) {
    val isIncome = record.entryType == "INCOME"
    val formattedDate = remember(record.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.timestamp))
    }

    val categoryHindi = when (record.category) {
        "Seeds" -> "बीज (Seeds)"
        "Fertilizer" -> "उर्वरक / खाद (Fertilizer)"
        "Pesticides/Spray" -> "कीटनाशक / स्प्रे (Pesticide)"
        "Diesel/Tillage" -> "डीजल व जुताई (Diesel/Tillage)"
        "Labor" -> "मजदूरी (Labor)"
        "Harvesting" -> "कटाई व थ्रेसिंग (Harvesting)"
        "Irrigation" -> "सिंचाई (Irrigation)"
        "Transport" -> "मंडी ढुलाई (Transport)"
        "Mandi Crop Sale" -> "मंडी फसल बिक्री (Harvest Sale)"
        else -> record.category
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isIncome) Color(0xFF2E7D32).copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isIncome) Color(0xFF2E7D32).copy(alpha = 0.12f) else Color(0xFFC62828).copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Default.MonetizationOn else Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = if (isIncome) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isHindi) categoryHindi else record.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${record.cropName} • ${record.season}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (record.quantity.isNotBlank() || record.notes.isNotBlank()) {
                        Text(
                            text = listOf(record.quantity, record.notes).filter { it.isNotBlank() }.joinToString(" • "),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = (if (isIncome) "+ ₹" else "- ₹") + String.format(Locale.US, "%,.0f", record.amount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = if (isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddLedgerEntryDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (crop: String, season: String, type: String, category: String, amount: Double, qty: String, rate: Double, notes: String) -> Unit
) {
    var entryType by remember { mutableStateOf("EXPENSE") } // "EXPENSE" or "INCOME"
    var selectedCrop by remember { mutableStateOf("Wheat (गेहूं)") }
    var selectedSeason by remember { mutableStateOf("Rabi 2026") }
    var selectedCategory by remember { mutableStateOf("Fertilizer") }
    var amountText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    val crops = listOf("Wheat (गेहूं)", "Soybean (सोयाबीन)", "Rice (धान)", "Mustard (सरसों)", "Cotton (कपास)", "Gram (चना)", "Maize (मक्का)", "Tomato (टमाटर)", "Onion (प्याज)")
    val seasons = listOf("Rabi 2026", "Kharif 2026", "Zaid 2026")

    val expenseCategories = listOf(
        "Fertilizer" to if (isHindi) "खाद व उर्वरक" else "Fertilizer",
        "Seeds" to if (isHindi) "बीज" else "Seeds",
        "Pesticides/Spray" to if (isHindi) "कीटनाशक व स्प्रे" else "Pesticides/Spray",
        "Diesel/Tillage" to if (isHindi) "डीजल व जुताई" else "Diesel & Tillage",
        "Labor" to if (isHindi) "मजदूरी" else "Labor",
        "Harvesting" to if (isHindi) "कटाई व थ्रेसिंग" else "Harvesting",
        "Irrigation" to if (isHindi) "सिंचाई / बिजली" else "Irrigation",
        "Transport" to if (isHindi) "मंडी ढुलाई" else "Transport",
        "Other" to if (isHindi) "अन्य खर्च" else "Other"
    )

    val incomeCategories = listOf(
        "Mandi Crop Sale" to if (isHindi) "मंडी फसल बिक्री" else "Mandi Crop Sale",
        "Govt Subsidy" to if (isHindi) "सरकारी अनुदान/सब्सिडी" else "Govt Subsidy",
        "Other Income" to if (isHindi) "अन्य आय" else "Other Income"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isHindi) "नया खर्च या उपज बिक्री जोड़ें" else "Add Ledger Entry",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type Selector (Expense vs Income)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            entryType = "EXPENSE"
                            selectedCategory = "Fertilizer"
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (entryType == "EXPENSE") Color(0xFFC62828).copy(alpha = 0.12f) else Color.Transparent
                        ),
                        border = BorderStroke(
                            width = if (entryType == "EXPENSE") 2.dp else 1.dp,
                            color = if (entryType == "EXPENSE") Color(0xFFC62828) else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(
                            text = if (isHindi) "🔻 खर्च (Expense)" else "🔻 Expense",
                            color = if (entryType == "EXPENSE") Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (entryType == "EXPENSE") FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            entryType = "INCOME"
                            selectedCategory = "Mandi Crop Sale"
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (entryType == "INCOME") Color(0xFF2E7D32).copy(alpha = 0.12f) else Color.Transparent
                        ),
                        border = BorderStroke(
                            width = if (entryType == "INCOME") 2.dp else 1.dp,
                            color = if (entryType == "INCOME") Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(
                            text = if (isHindi) "🔺 आय (Income)" else "🔺 Income",
                            color = if (entryType == "INCOME") Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (entryType == "INCOME") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // Amount Field
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(if (isHindi) "कुल राशि (₹ Amount)*" else "Total Amount (₹)*") },
                    placeholder = { Text("e.g. 3500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Category Selection Chips
                Text(
                    text = if (isHindi) "श्रेणी (Category):" else "Category:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val activeCategories = if (entryType == "EXPENSE") expenseCategories else incomeCategories
                    items(activeCategories) { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                // Crop Selection Chips
                Text(
                    text = if (isHindi) "फसल (Crop):" else "Crop:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(crops) { crop ->
                        FilterChip(
                            selected = selectedCrop == crop,
                            onClick = { selectedCrop = crop },
                            label = { Text(crop, fontSize = 11.sp) }
                        )
                    }
                }

                // Quantity / Notes
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text(if (isHindi) "मात्रा (Quantity - optional)" else "Quantity (optional)") },
                    placeholder = { Text("e.g. 2 बोरी DAP / 20 क्विंटल") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text(if (isHindi) "टिप्पणी / विवरण (Notes)" else "Notes") },
                    placeholder = { Text("e.g. इंदौर मंडी में बिक्री @ ₹2500") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
                    if (parsedAmount > 0) {
                        onConfirm(
                            selectedCrop,
                            selectedSeason,
                            entryType,
                            selectedCategory,
                            parsedAmount,
                            quantityText,
                            0.0,
                            notesText
                        )
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isHindi) "सहेजें (Save)" else "Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}

fun shareLedgerSummary(
    context: Context,
    season: String,
    income: Double,
    expense: Double,
    profit: Double,
    roi: Int,
    isHindi: Boolean
) {
    try {
        val summary = buildString {
            append("🌾 *कृषि खाता बही सारांश (AgriAI Farm Ledger)*\n")
            append("📅 *सीज़न:* $season\n\n")
            append("🔺 *कुल उपज बिक्री (Total Income):* ₹${String.format(Locale.US, "%,.0f", income)}\n")
            append("🔻 *कुल लागत खर्च (Total Cost):* ₹${String.format(Locale.US, "%,.0f", expense)}\n")
            append("━━━━━━━━━━━━━━━━━━━━\n")
            if (profit >= 0) {
                append("💰 *शुद्ध मुनाफा (Net Profit):* +₹${String.format(Locale.US, "%,.0f", profit)}\n")
                append("📈 *ROI:* +$roi%\n\n")
            } else {
                append("⚠️ *शुद्ध घाटा (Net Loss):* -₹${String.format(Locale.US, "%,.0f", Math.abs(profit))}\n")
                append("📉 *ROI:* $roi%\n\n")
            }
            append("📱 *AgriAI - आधुनिक किसान साथी एप द्वारा तैयार*")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "खाता बही शेयर करें (Share Ledger)")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        android.util.Log.e("FarmLedger", "Error sharing ledger", e)
    }
}
