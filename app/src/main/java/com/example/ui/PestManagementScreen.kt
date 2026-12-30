package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PestCount
import com.example.data.local.PestLure
import com.example.data.local.AgrochemicalTreatment
import com.example.ui.components.SoilHealthLoggerCard
import com.example.viewmodel.AgriViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PestManagementScreen(viewModel: AgriViewModel, onNavigateBack: () -> Unit) {
    val pestCounts by viewModel.pestCounts.collectAsState()
    val pestLures by viewModel.pestLures.collectAsState()
    val treatments by viewModel.agrochemicalTreatments.collectAsState()
    val soilHealthLogs by viewModel.soilHealthLogs.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("Pest Count", "Lures", "Treatments", "Soil Health")

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isSyncingAll by viewModel.isSyncingAll.collectAsState()
    val unsyncedCount = pestCounts.count { !it.isSynced } + pestLures.count { !it.isSynced } + treatments.count { !it.isSynced }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F4))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(36.dp).testTag("pest_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF1B5E20)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "कीट व उपचार नियंत्रण" else "Pest & Treatment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = "Reports : ${pestCounts.size + treatments.size}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
            Icon(
                imageVector = Icons.Default.BugReport,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(32.dp)
            )
        }

        if (isLoggedIn && unsyncedCount > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = Color(0xFFEF6C00),
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Offline Outbox Queue",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "You have $unsyncedCount offline report(s) pending. Sync to Cloud.",
                                fontSize = 10.sp,
                                color = Color(0xFF5D4037)
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.syncPendingLogs() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp),
                        enabled = !isSyncingAll
                    ) {
                        if (isSyncingAll) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Text("Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Tabs Row
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.White,
            contentColor = Color(0xFF1B5E20),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .shadow(1.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    modifier = Modifier.testTag("pest_tab_$index")
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = if (activeTab == index) Color(0xFF1B5E20) else Color.Gray
                    )
                }
            }
        }

        // Display current active tab screen
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> PestCountTab(
                    pestCounts = pestCounts,
                    onAddCount = { type, count, area, notes ->
                        viewModel.addPestCount(type, count, area, notes)
                    },
                    onDeleteCount = { id -> viewModel.deletePestCount(id) }
                )
                1 -> LuresTab(
                    pestLures = pestLures,
                    onAddLure = { type, area, notes ->
                        viewModel.addPestLure(type, area, notes)
                    },
                    onUpdateStatus = { id, status ->
                        viewModel.updateLureStatus(id, status)
                    },
                    onDeleteLure = { id -> viewModel.deletePestLure(id) }
                )
                2 -> TreatmentsTab(
                    treatments = treatments,
                    onAddTreatment = { chem, target, dosage, area, notes ->
                        viewModel.addAgrochemicalTreatment(chem, target, dosage, area, notes)
                    },
                    onDeleteTreatment = { id -> viewModel.deleteAgrochemicalTreatment(id) }
                )
                3 -> SoilHealthLoggerCard(
                    isHindi = isHindi,
                    soilLogs = soilHealthLogs,
                    onSaveLog = { name, ph, n, m, oc ->
                        viewModel.addSoilHealthLog(name, ph, n, m, oc)
                    },
                    onDeleteLog = { id ->
                        viewModel.deleteSoilHealthLog(id)
                    }
                )
            }

        }
    }
}

// ------------------- TAB 1: PEST COUNT MONITORING -------------------
@Composable
fun PestCountTab(
    pestCounts: List<PestCount>,
    onAddCount: (String, Int, String, String) -> Unit,
    onDeleteCount: (Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }

    var pestType by remember { mutableStateOf("Fall Army Worm") }
    var countStr by remember { mutableStateOf("") }
    var areaName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val pestTypes = listOf("Fall Army Worm", "Yellow Stem Borer")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pest summary cards (FAW & YSB average or high counts)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val fawRecent = pestCounts.filter { it.pestType == "Fall Army Worm" }.take(3)
                val fawAvg = if (fawRecent.isNotEmpty()) fawRecent.map { it.count }.average().toInt() else 0
                val fawMax = if (fawRecent.isNotEmpty()) fawRecent.maxOf { it.count } else 0

                val ysbRecent = pestCounts.filter { it.pestType == "Yellow Stem Borer" }.take(3)
                val ysbAvg = if (ysbRecent.isNotEmpty()) ysbRecent.map { it.count }.average().toInt() else 0
                val ysbMax = if (ysbRecent.isNotEmpty()) ysbRecent.maxOf { it.count } else 0

                // FAW Status card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (fawMax >= 10) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = null,
                                tint = if (fawMax >= 10) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Fall Army Worm",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (fawMax >= 10) Color(0xFFC62828) else Color(0xFF1B5E20)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (pestCounts.none { it.pestType == "Fall Army Worm" }) "No Data" else "$fawAvg/Trap (avg)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF212121)
                        )
                        Text(
                            text = if (fawMax >= 10) "🚨 HIGH INFESTATION" else "✓ Low Risk",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (fawMax >= 10) Color(0xFFD32F2F) else Color(0xFF4CAF50)
                        )
                    }
                }

                // YSB Status card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (ysbMax >= 15) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Grass,
                                contentDescription = null,
                                tint = if (ysbMax >= 15) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Yellow Stem Borer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (ysbMax >= 15) Color(0xFFC62828) else Color(0xFF1B5E20)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (pestCounts.none { it.pestType == "Yellow Stem Borer" }) "No Data" else "$ysbAvg/Trap (avg)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF212121)
                        )
                        Text(
                            text = if (ysbMax >= 15) "🚨 HIGH INFESTATION" else "✓ Low Risk",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (ysbMax >= 15) Color(0xFFD32F2F) else Color(0xFF4CAF50)
                        )
                    }
                }
            }
        }

        // Custom drawn visual stats comparison
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Trap Catch Level Visualizer (Max vs Threshold)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val maxFaw = pestCounts.filter { it.pestType == "Fall Army Worm" }.maxOfOrNull { it.count } ?: 0
                    val maxYsb = pestCounts.filter { it.pestType == "Yellow Stem Borer" }.maxOfOrNull { it.count } ?: 0

                    // FAW bar (Threshold is 10)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Fall Army Worm (Max: $maxFaw)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("Threshold: 10", fontSize = 10.sp, color = Color.Gray)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE2E8F0))
                        ) {
                            val pct = (maxFaw.toFloat() / 20f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .background(if (maxFaw >= 10) Color(0xFFE53935) else Color(0xFF4CAF50))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // YSB bar (Threshold is 15)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Yellow Stem Borer (Max: $maxYsb)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("Threshold: 15", fontSize = 10.sp, color = Color.Gray)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE2E8F0))
                        ) {
                            val pct = (maxYsb.toFloat() / 30f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .background(if (maxYsb >= 15) Color(0xFFE53935) else Color(0xFF4CAF50))
                            )
                        }
                    }
                }
            }
        }

        // Toggle Expandable Add Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.animateContentSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showForm = !showForm }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AddCircle,
                                contentDescription = null,
                                tint = Color(0xFF1B5E20),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Log New Trap Count Observations",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                        Icon(
                            imageVector = if (showForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }

                    if (showForm) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Divider(color = Color(0xFFF1F5F9))
                            Text("Pest Type", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pestTypes.forEach { type ->
                                    FilterChip(
                                        selected = pestType == type,
                                        onClick = { pestType = type },
                                        label = { Text(type, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFE8F5E9),
                                            selectedLabelColor = Color(0xFF1B5E20)
                                        ),
                                        modifier = Modifier.testTag("pest_chip_$type")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = countStr,
                                onValueChange = { countStr = it },
                                label = { Text("Pest Count (Trapped)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pest_count_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            OutlinedTextField(
                                value = areaName,
                                onValueChange = { areaName = it },
                                label = { Text("Area Name (e.g. North Plot, Row 15)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pest_area_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Notes / Observations") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pest_notes_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            Button(
                                onClick = {
                                    val count = countStr.toIntOrNull() ?: 0
                                    if (areaName.isNotBlank() && count >= 0) {
                                        onAddCount(pestType, count, areaName, notes)
                                        countStr = ""
                                        areaName = ""
                                        notes = ""
                                        showForm = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_pest_count"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Submit Log", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // List heading
        item {
            Text(
                "Observation Logs History",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF33691E),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (pestCounts.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "No observations logged yet. Tap 'Log New Trap Count Observations' to start tracking.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        items(pestCounts) { item ->
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(item.date))
            val isHigh = (item.pestType == "Fall Army Worm" && item.count >= 10) || 
                         (item.pestType == "Yellow Stem Borer" && item.count >= 15)

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp, 
                        if (isHigh) Color(0xFFEF5350).copy(alpha = 0.5f) else Color(0xFFE2E8F0), 
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (item.pestType == "Fall Army Worm") Icons.Default.BugReport else Icons.Default.Grass,
                                contentDescription = null,
                                tint = if (isHigh) Color(0xFFE53935) else Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.pestType,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isHigh) Color(0xFFC62828) else Color(0xFF1B5E20)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Area: ${item.areaName}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF424242))
                        if (item.notes.isNotBlank()) {
                            Text("Notes: ${item.notes}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(dateStr, fontSize = 9.sp, color = Color.LightGray)
                            SyncStatusBadge(isSynced = item.isSynced)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isHigh) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${item.count} Trapped",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isHigh) Color(0xFFC62828) else Color(0xFF1B5E20)
                            )
                        }
                        IconButton(onClick = { onDeleteCount(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 2: PEST LURES MANAGEMENT -------------------
@Composable
fun LuresTab(
    pestLures: List<PestLure>,
    onAddLure: (String, String, String) -> Unit,
    onUpdateStatus: (Long, String) -> Unit,
    onDeleteLure: (Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }

    var lureType by remember { mutableStateOf("FAW Pheromone Lure") }
    var areaName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val lureTypes = listOf("FAW Pheromone Lure", "YSB Pheromone Lure")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick tips banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFFFA000))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Lure Tips: Pheromone lures should be replaced every 30-45 days for maximum trapping efficiency. Always mark a lure 'Replaced' when installing a fresh one.",
                        fontSize = 11.sp,
                        color = Color(0xFF5D4037),
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Toggle Expandable Add Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.animateContentSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showForm = !showForm }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AddBox,
                                contentDescription = null,
                                tint = Color(0xFF1B5E20),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Deploy / Register New Pest Lure",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                        Icon(
                            imageVector = if (showForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }

                    if (showForm) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Divider(color = Color(0xFFF1F5F9))
                            Text("Lure / Trap Type", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                lureTypes.forEach { type ->
                                    FilterChip(
                                        selected = lureType == type,
                                        onClick = { lureType = type },
                                        label = { Text(type, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFE8F5E9),
                                            selectedLabelColor = Color(0xFF1B5E20)
                                        ),
                                        modifier = Modifier.testTag("lure_chip_$type")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = areaName,
                                onValueChange = { areaName = it },
                                label = { Text("Trap Location / Field Name") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lure_area_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Special Deployment Notes") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lure_notes_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            Button(
                                onClick = {
                                    if (areaName.isNotBlank()) {
                                        onAddLure(lureType, areaName, notes)
                                        areaName = ""
                                        notes = ""
                                        showForm = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_lure"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Deploy Lure", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // Active Lures List heading
        item {
            Text(
                "Installed Pheromone Traps & Lures",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF33691E),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (pestLures.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "No active pheromone lures tracked currently. Deploy one to monitor trapping efficiency.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        items(pestLures) { item ->
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.installationDate))
            val daysDiff = ((System.currentTimeMillis() - item.installationDate) / (1000 * 60 * 60 * 24)).toInt()
            
            val isExpired = daysDiff >= 30 && item.status == "Active"
            val displayStatus = if (isExpired) "Needs Replacement" else item.status

            val statusBgColor = when (displayStatus) {
                "Active" -> Color(0xFFE8F5E9)
                "Replaced" -> Color(0xFFE1F5FE)
                else -> Color(0xFFFFEBEE) // Needs Replacement / Expired
            }

            val statusTextColor = when (displayStatus) {
                "Active" -> Color(0xFF2E7D32)
                "Replaced" -> Color(0xFF0288D1)
                else -> Color(0xFFC62828)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp, 
                        if (isExpired) Color(0xFFEF5350) else Color(0xFFE2E8F0), 
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = if (isExpired) Color(0xFFE53935) else Color(0xFF4CAF50),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.lureType,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF212121)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Field: ${item.areaName}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF424242))
                            Text("Deployed: $dateStr ($daysDiff days active)", fontSize = 11.sp, color = Color.Gray)
                            if (item.notes.isNotBlank()) {
                                Text("Notes: ${item.notes}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            SyncStatusBadge(isSynced = item.isSynced)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusBgColor)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                displayStatus,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusTextColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (displayStatus != "Replaced") {
                                Button(
                                    onClick = { onUpdateStatus(item.id, "Replaced") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("✓ Mark Replaced", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (displayStatus == "Active" && isExpired) {
                                Button(
                                    onClick = { onUpdateStatus(item.id, "Needs Replacement") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("⚠️ Flag Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        IconButton(onClick = { onDeleteLure(item.id) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}

// ------------------- TAB 3: AGROCHEMICAL TREATMENT -------------------
@Composable
fun TreatmentsTab(
    treatments: List<AgrochemicalTreatment>,
    onAddTreatment: (String, String, String, String, String) -> Unit,
    onDeleteTreatment: (Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }

    var chemName by remember { mutableStateOf("") }
    var targetPest by remember { mutableStateOf("Fall Army Worm") }
    var dosage by remember { mutableStateOf("") }
    var areaTreated by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val pestOptions = listOf("Fall Army Worm", "Yellow Stem Borer", "Both", "Other")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Suggested Treatments panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFF1B5E20), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Official Agri-Treatment Guidance", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Fall Army Worm: Spray Chlorantraniliprole 18.5% SC @ 0.4 ml/L of water or Emamectin Benzoate 5% SG @ 0.4 g/L.",
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Yellow Stem Borer: Apply Cartap Hydrochloride 4G granules @ 10 kg/acre or Spray Flubendiamide 39.35% SC @ 50 ml/acre.",
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Toggle Expandable Add Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.animateContentSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showForm = !showForm }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = Color(0xFF1B5E20),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Report New Chemical Treatment",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                        Icon(
                            imageVector = if (showForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }

                    if (showForm) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Divider(color = Color(0xFFF1F5F9))
                            OutlinedTextField(
                                value = chemName,
                                onValueChange = { chemName = it },
                                label = { Text("Chemical / Product Name (e.g. Coragen)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("treatment_chem_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            Text("Target Pest", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pestOptions.take(2).forEach { option ->
                                    FilterChip(
                                        selected = targetPest == option,
                                        onClick = { targetPest = option },
                                        label = { Text(option, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFE8F5E9),
                                            selectedLabelColor = Color(0xFF1B5E20)
                                        ),
                                        modifier = Modifier.testTag("treatment_chip_$option")
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pestOptions.drop(2).forEach { option ->
                                    FilterChip(
                                        selected = targetPest == option,
                                        onClick = { targetPest = option },
                                        label = { Text(option, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFE8F5E9),
                                            selectedLabelColor = Color(0xFF1B5E20)
                                        ),
                                        modifier = Modifier.testTag("treatment_chip_$option")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = dosage,
                                onValueChange = { dosage = it },
                                label = { Text("Dosage (e.g. 0.4 ml per Litre, 80g/acre)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("treatment_dosage_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            OutlinedTextField(
                                value = areaTreated,
                                onValueChange = { areaTreated = it },
                                label = { Text("Area Treated (e.g. Plot C, 1.5 Acres)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("treatment_area_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Special Remarks / Weather condition") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("treatment_notes_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF1B5E20),
                                    focusedLabelColor = Color(0xFF1B5E20)
                                )
                            )

                            Button(
                                onClick = {
                                    if (chemName.isNotBlank() && dosage.isNotBlank() && areaTreated.isNotBlank()) {
                                        onAddTreatment(chemName, targetPest, dosage, areaTreated, notes)
                                        chemName = ""
                                        dosage = ""
                                        areaTreated = ""
                                        notes = ""
                                        showForm = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_treatment"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Submit Treatment Report", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // Treatment Log heading
        item {
            Text(
                "Agrochemical Treatment Log History",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF33691E),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (treatments.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "No agrochemical treatments logged yet. Tap 'Report New Chemical Treatment' to keep a history of chemical applications.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        items(treatments) { item ->
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(item.dateApplied))
            
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = Color(0xFF0288D1),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.chemicalName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color(0xFF212121)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Target: ${item.targetPest}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Text("Area: ${item.areaTreated} • Dosage: ${item.dosage}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF424242))
                        if (item.notes.isNotBlank()) {
                            Text("Remarks: ${item.notes}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(dateStr, fontSize = 9.sp, color = Color.LightGray)
                            SyncStatusBadge(isSynced = item.isSynced)
                        }
                    }

                    IconButton(onClick = { onDeleteTreatment(item.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SyncStatusBadge(isSynced: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSynced) Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (isSynced) Icons.Default.CloudDone else Icons.Default.CloudQueue,
            contentDescription = null,
            tint = if (isSynced) Color(0xFF2E7D32) else Color(0xFFEF6C00),
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = if (isSynced) "Synced" else "Offline Pending",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSynced) Color(0xFF2E7D32) else Color(0xFFEF6C00)
        )
    }
}
