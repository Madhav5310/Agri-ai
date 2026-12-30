package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StateCropData
import com.example.viewmodel.AgriViewModel

@Composable
fun IndiaMarketLiveContent(
    viewModel: AgriViewModel,
    modifier: Modifier = Modifier
) {
    val liveState by viewModel.indiaMarketLiveState.collectAsState()
    val isHindi by viewModel.isHindi.collectAsState()
    val myCrops by viewModel.myCrops.collectAsState()
    
    var selectedState by remember { mutableStateOf<StateCropData?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = if (isHindi) "भारत लाइव फसल वितरण" else "India Live Crop Distribution",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "देशभर में कौन क्या उगा रहा है - लाइव डेटा" else "Real-time insights into what farmers are growing nationwide",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Summary Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = if (isHindi) "सक्रिय किसान" else "Active Farmers",
                value = "${liveState.totalFarmersActive}+",
                icon = Icons.Default.Group,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = if (isHindi) "टॉप फसल" else "Top Crop",
                value = liveState.topGrowingCrop,
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )
        }

        // Map Legend
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    label = if (isHindi) "मेरी फसलें" else "My Crops"
                )
                LegendItem(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    label = if (isHindi) "अन्य प्रमुख फसलें" else "Other Crops"
                )
            }
        }

        // India Map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            IndiaMapComponent(
                statesData = liveState.statesData,
                selectedCrops = myCrops,
                onStateClick = { selectedState = it },
                modifier = Modifier.fillMaxWidth(0.9f)
            )
        }

        // State Detail Card
        AnimatedVisibility(visible = selectedState != null) {
            selectedState?.let { state ->
                StateDetailCard(
                    state = state,
                    isHindi = isHindi,
                    onDismiss = { selectedState = null }
                )
            }
        }

        if (selectedState == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isHindi) "किसी राज्य पर क्लिक करें और वहां की लाइव जानकारी देखें" else "Tap on a state to see detailed live agricultural stats",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StateDetailCard(
    state: StateCropData,
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = state.stateName, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = if (isHindi) "लाइव एग्री रिपोर्ट्स 2025" else "Live Agri Reports 2025", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.Agriculture, contentDescription = "Close", tint = MaterialTheme.colorScheme.primary)
                }
            }
            
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailItem(
                    label = if (isHindi) "प्रमुख फसल" else "Primary Crop",
                    value = state.primaryCrop,
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    label = if (isHindi) "दूसरी फसल" else "Secondary Crop",
                    value = state.secondaryCrop,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailItem(
                    label = if (isHindi) "खेती का रकबा" else "Cultivation Area",
                    value = state.cultivationArea,
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    label = if (isHindi) "अनुमानित उत्पादन" else "Prod. Estimate",
                    value = state.productionEstimate,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(text = if (isHindi) "अभी कितने लोग उगा रहे हैं:" else "Farmers currently growing:", fontSize = 12.sp)
                }
                Text(text = "${state.farmersGrowing}+", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
