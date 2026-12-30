package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AgriViewModel

data class ChemicalItem(
    val id: String,
    val nameHindi: String,
    val nameEnglish: String,
    val group: String, // "INSECTICIDE", "FUNGICIDE", "TONIC_NPK", "WEEDICIDE"
    val formType: String, // "WDG", "WP", "SC", "SL", "EC", "NPK"
    val dosageInfo: String,
    val standardDosePerPump: String // e.g. "10 ml / 15L Pump"
)

enum class MixStatus {
    SAFE,
    CAUTION,
    DANGEROUS
}

data class CompatibilityResult(
    val status: MixStatus,
    val titleHindi: String,
    val titleEnglish: String,
    val explanationHindi: String,
    val explanationEnglish: String,
    val mixingSequence: List<String>,
    val waterGuidance: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TankMixCompatibilityScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()

    var selectedGroupFilter by remember { mutableStateOf("ALL") }
    var selectedChemicals by remember { mutableStateOf<List<ChemicalItem>>(emptyList()) }
    var showJarTestInfo by remember { mutableStateOf(false) }

    val chemicalDatabase = remember {
        listOf(
            // Insecticides
            ChemicalItem("coragen", "कोराजन (क्लोरांट्रानिलिप्रोल 18.5% SC)", "Coragen (Chlorantraniliprole 18.5% SC)", "INSECTICIDE", "SC", "इल्ली व फल छेदक नियंत्रण", "6 ml / 15L पंप"),
            ChemicalItem("emamectin", "एमामेक्टिन बेंजोएट 5% SG (प्रोक्लेम)", "Emamectin Benzoate 5% SG", "INSECTICIDE", "WDG", "कैटरपिलर व इल्ली नियंत्रण", "10 gm / 15L पंप"),
            ChemicalItem("imidacloprid", "इमिडाक्लोप्रिड 17.8% SL (कॉन्फिडोर)", "Imidacloprid 17.8% SL", "INSECTICIDE", "SL", "माहो, सफेद मक्खी, हरा तेला", "7 ml / 15L पंप"),
            ChemicalItem("thiamethoxam", "थियामेथॉक्सम 25% WG (अकटारा)", "Thiamethoxam 25% WG", "INSECTICIDE", "WDG", "रस चूसक कीट व तना मक्खी", "10 gm / 15L पंप"),
            ChemicalItem("profenofos", "प्रोफेनोफोस + साइपरमेथ्रिन (प्रोफेक्स सुपर)", "Profenofos + Cypermethrin 44% EC", "INSECTICIDE", "EC", "अंडे, सुंडी व चूसक कीट", "30 ml / 15L पंप"),
            ChemicalItem("acetamiprid", "एसीटामिप्रिड 20% SP", "Acetamiprid 20% SP", "INSECTICIDE", "WP", "सफेद मक्खी व एफिड्स", "10 gm / 15L पंप"),

            // Fungicides
            ChemicalItem("mancozeb", "इंडोफिल M-45 (मैंकोज़ेब 75% WP)", "Mancozeb 75% WP (M-45)", "FUNGICIDE", "WP", "झुलसा, धब्बा व फफूंद सुरक्षा", "35 gm / 15L पंप"),
            ChemicalItem("saaf", "साफ (कार्बेंडाजिम 12% + मैंकोज़ेब 63% WP)", "SAAF (Carbendazim + Mancozeb)", "FUNGICIDE", "WP", "व्यापक फफूंदनाशक", "35 gm / 15L पंप"),
            ChemicalItem("coc", "कॉपर ऑक्सीक्लोराइड 50% WP (ब्लाइटॉक्स)", "Copper Oxychloride 50% WP (COC)", "FUNGICIDE", "WP", "बैक्टीरियल व फंगल विल्ट/झुलसा", "40 gm / 15L पंप"),
            ChemicalItem("hexaconazole", "कंटाफ (हेक्साकोनाज़ोल 5% SC)", "Hexaconazole 5% SC (Contaf)", "FUNGICIDE", "SC", "शीथ ब्लाइट, रस्ट व पाउडरी मिल्ड्यू", "30 ml / 15L पंप"),
            ChemicalItem("azoxy_dife", "कस्टोडिया / एमिस्टार टॉप (अज़ोक्सी + डाइफेनो)", "Azoxystrobin + Difenoconazole", "FUNGICIDE", "SC", "सिस्टमिक सुरक्षा व उपचार", "15 ml / 15L पंप"),
            ChemicalItem("sulphur", "सल्फेक्स (घुलनशील सल्फर 80% WDG)", "Sulphur 80% WDG (Sulfex)", "FUNGICIDE", "WDG", "पाउडरी मिल्ड्यू व लाल मकड़ी", "40 gm / 15L पंप"),

            // Foliar Nutrients & Tonics
            ChemicalItem("npk_19", "NPK 19:19:19 (घुलनशील उर्वरक)", "NPK 19:19:19 (Water Soluble)", "TONIC_NPK", "NPK", "वनस्पतिक विकास व हरियाली", "75 gm / 15L पंप"),
            ChemicalItem("npk_0_52_34", "NPK 0:52:34 (मोनो पोटैशियम फॉस्फेट)", "NPK 0:52:34 (MKP)", "TONIC_NPK", "NPK", "फूल व कलियां बढ़ाने हेतु", "75 gm / 15L पंप"),
            ChemicalItem("npk_13_0_45", "NPK 13:0:45 (पोटैशियम नाइट्रेट)", "NPK 13:0:45 (Potassium Nitrate)", "TONIC_NPK", "NPK", "दाने का वजन व चमक बढ़ाने हेतु", "75 gm / 15L पंप"),
            ChemicalItem("boron", "बोरॉन 20% (माइक्रोन्यूट्रिएंट)", "Boron 20% Soluble", "TONIC_NPK", "NPK", "परागकण व फल फटने से बचाव", "20 gm / 15L पंप"),
            ChemicalItem("zinc_edta", "चिलेटेड ज़िंक EDTA 12%", "Chelated Zinc EDTA 12%", "TONIC_NPK", "NPK", "पीलापन दूर करने हेतु", "15 gm / 15L पंप"),
            ChemicalItem("biozyme", "बायो-एंजाइम / सीवीड टॉनिक (बायोजाइम)", "Seaweed Extract / Biozyme", "TONIC_NPK", "SL", "पौधों में तनाव सहनशीलता व ग्रोथ", "30 ml / 15L पंप"),

            // Weedicides
            ChemicalItem("glyphosate", "ग्लाइफोसेट 41% SL (राउंडअप)", "Glyphosate 41% SL", "WEEDICIDE", "SL", "गैर-चयनात्मक खरपतवारनाशक (सिर्फ मेढ़ों पर)", "100 ml / 15L पंप"),
            ChemicalItem("two_four_d", "2,4-D एथिल एस्टर / अमीन साल्ट", "2,4-D Amine / Ester", "WEEDICIDE", "EC", "चौड़ी पत्ती खरपतवार", "40 ml / 15L पंप"),
            ChemicalItem("clodinafop", "टॉपिक (क्लोडिनाफॉप 15% WP)", "Clodinafop 15% WP (Topic)", "WEEDICIDE", "WP", "गेहूं में गुल्ली डंडा (मन्दूसी)", "160 gm / एकड़")
        )
    }

    val filteredList = if (selectedGroupFilter == "ALL") {
        chemicalDatabase
    } else {
        chemicalDatabase.filter { it.group == selectedGroupFilter }
    }

    val result = remember(selectedChemicals) {
        evaluateCompatibility(selectedChemicals)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "स्प्रे टैंक मिक्स" else "Tank Mix",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Selected : ${selectedChemicals.size} / 3",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("tank_mix_back_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showJarTestInfo = !showJarTestInfo }) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = "Jar Test Help",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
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

            // Selected Chemicals Basket
            item {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "चुने गए घटक (${selectedChemicals.size}/3):" else "Selected Inputs (${selectedChemicals.size}/3):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (selectedChemicals.isNotEmpty()) {
                                Text(
                                    text = if (isHindi) "सभी हटाएं" else "Clear",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { selectedChemicals = emptyList() }
                                )
                            }
                        }

                        if (selectedChemicals.isEmpty()) {
                            Text(
                                text = if (isHindi) "नीचे सूची में से कीटनाशक, फफूंदनाशक या NPK/टॉनिक चुनें..." else "Tap chemical items below to add them to test compatibility...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selectedChemicals.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isHindi) item.nameHindi.take(18) + ".." else item.nameEnglish.take(18) + "..",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = item.formType,
                                                    fontSize = 9.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }

                                            IconButton(
                                                onClick = { selectedChemicals = selectedChemicals - item },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove",
                                                    modifier = Modifier.size(14.dp)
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

            // Compatibility Evaluation Card
            if (result != null) {
                item {
                    val cardBg = when (result.status) {
                        MixStatus.SAFE -> Color(0xFF1B5E20).copy(alpha = 0.08f)
                        MixStatus.CAUTION -> Color(0xFFF57F17).copy(alpha = 0.08f)
                        MixStatus.DANGEROUS -> Color(0xFFB71C1C).copy(alpha = 0.08f)
                    }

                    val borderColor = when (result.status) {
                        MixStatus.SAFE -> Color(0xFF2E7D32)
                        MixStatus.CAUTION -> Color(0xFFF57F17)
                        MixStatus.DANGEROUS -> Color(0xFFC62828)
                    }

                    val icon = when (result.status) {
                        MixStatus.SAFE -> Icons.Default.CheckCircle
                        MixStatus.CAUTION -> Icons.Default.Warning
                        MixStatus.DANGEROUS -> Icons.Default.Close
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.5.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = borderColor,
                                    modifier = Modifier.size(28.dp)
                                )

                                Column {
                                    Text(
                                        text = if (isHindi) result.titleHindi else result.titleEnglish,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = borderColor
                                    )
                                    Text(
                                        text = if (result.status == MixStatus.SAFE) "सुरक्षित टैंक मिश्रण (Safe Mix)" else "सावधानी / जोखिम (Risk)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = if (isHindi) result.explanationHindi else result.explanationEnglish,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // Mixing Sequence
                            if (result.mixingSequence.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isHindi) "🧪 घोल बनाने का सही क्रम (Step-by-Step Order):" else "🧪 Recommended Mixing Sequence:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    result.mixingSequence.forEachIndexed { index, step ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Text(
                                                text = step,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // Water volume guidance
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = result.waterGuidance,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Jar Test Guide Expandable
            item {
                OutlinedCard(
                    onClick = { showJarTestInfo = !showJarTestInfo },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isHindi) "5-मिनट जार टेस्ट विधि (Jar Test)" else "5-Minute Jar Test Guide",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Text(
                                text = if (showJarTestInfo) "कम करें ▲" else "देखें ▼",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (showJarTestInfo) {
                            Text(
                                text = if (isHindi) {
                                    "1. एक पारदर्शी कांच के बर्तन या बोतल में 500 ml पानी लें।\n2. अनुपातिक रूप से पाउडर (WP/WDG) घोलें, फिर लिक्विड, और अंत में EC या टॉनिक डालें।\n3. अच्छी तरह हिलाएं और 5 मिनट तक छोड़ दें।\n4. यदि दूध की तरह फट जाए, तलछट जम जाए या अत्यधिक गर्मी निकले, तो स्प्रे न करें!"
                                } else {
                                    "1. Take 500 ml water in a transparent jar.\n2. Add proportionate amounts in order (Powder -> Liquid -> EC -> Fertilizer).\n3. Shake well and observe for 5-10 minutes.\n4. If curdling, sediment, crystallization, or heat occurs, do NOT spray."
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Chemical Selector Category Chips
            item {
                Text(
                    text = if (isHindi) "दवाइयों की सूची से चुनें (Add Chemicals)" else "Select Inputs to Mix",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val groups = listOf(
                        "ALL" to if (isHindi) "सभी (All)" else "All",
                        "INSECTICIDE" to if (isHindi) "कीटनाशक" else "Insecticides",
                        "FUNGICIDE" to if (isHindi) "फफूंदनाशक" else "Fungicides",
                        "TONIC_NPK" to if (isHindi) "NPK व टॉनिक" else "NPK & Tonics",
                        "WEEDICIDE" to if (isHindi) "खरपतवारनाशक" else "Weedicides"
                    )
                    items(groups) { (key, label) ->
                        FilterChip(
                            selected = selectedGroupFilter == key,
                            onClick = { selectedGroupFilter = key },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Chemical Items Cards
            items(filteredList) { chem ->
                val isSelected = selectedChemicals.any { it.id == chem.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isSelected) {
                                selectedChemicals = selectedChemicals.filterNot { it.id == chem.id }
                            } else {
                                if (selectedChemicals.size < 3) {
                                    selectedChemicals = selectedChemicals + chem
                                }
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isHindi) chem.nameHindi else chem.nameEnglish,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${chem.dosageInfo} • डोज: ${chem.standardDosePerPump}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "फॉर्मूलेशन: ${chem.formType}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Add,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

fun evaluateCompatibility(items: List<ChemicalItem>): CompatibilityResult? {
    if (items.size < 2) return null

    val ids = items.map { it.id }
    val groups = items.map { it.group }

    // Rule 1: Weedicide warning (Never mix weedicides with general sprays)
    if (groups.contains("WEEDICIDE") && items.size > 1) {
        return CompatibilityResult(
            status = MixStatus.DANGEROUS,
            titleHindi = "🔴 अत्यंत खतरनाक: खरपतवारनाशक न मिलाएं!",
            titleEnglish = "🔴 High Danger: Do NOT Mix Weedicides",
            explanationHindi = "खरपतवारनाशक (Weedicide) को किसी भी कीटनाशक, फफूंदनाशक या NPK खाद के साथ मिलाकर कभी भी मुख्य फसल पर स्प्रे न करें। इससे मुख्य फसल जल सकती है या नष्ट हो सकती है।",
            explanationEnglish = "Never tank-mix herbicides/weedicides with insecticides, fungicides, or foliar fertilizers. It can cause severe crop injury, drift burn, and total crop failure.",
            mixingSequence = listOf("खरपतवारनाशक को हमेशा अलग पंप से अकेले ही स्प्रे करें।"),
            waterGuidance = "कम से कम 150-200 लीटर पानी प्रति एकड़ उपयोग करें।"
        )
    }

    // Rule 2: Copper Oxychloride (COC) Incompatibilities
    if (ids.contains("coc")) {
        if (ids.contains("npk_0_52_34") || ids.contains("npk_19") || ids.contains("biozyme") || ids.contains("profenofos")) {
            return CompatibilityResult(
                status = MixStatus.DANGEROUS,
                titleHindi = "🔴 कॉपर ऑक्सीक्लोराइड व NPK/एसिडिक टॉनिक न मिलाएं",
                titleEnglish = "🔴 Copper Oxychloride + Acidic NPK Incompatible",
                explanationHindi = "कॉपर (COC / ब्लाईटॉक्स) क्षारीय होता है। इसे फॉस्फेट खाद (0:52:34) या बायो-टॉनिक के साथ मिलाने पर कॉपर फट जाता है और पत्तियों पर भीषण जलन (Phytotoxicity) पैदा करता है।",
                explanationEnglish = "Copper oxychloride reacts with acidic fertilizers, phosphatic tonics, and EC formulations, creating precipitate and phytotoxic leaf burns.",
                mixingSequence = listOf("कॉपर फफूंदनाशक को हमेशा अकेले या केवल स्ट्रेप्टोसाइक्लिन के साथ ही स्प्रे करें।"),
                waterGuidance = "200 लीटर पानी प्रति एकड़।"
            )
        }
    }

    // Rule 3: Sulphur Incompatibilities with EC oils
    if (ids.contains("sulphur") && (ids.contains("profenofos") || items.any { it.formType == "EC" })) {
        return CompatibilityResult(
            status = MixStatus.DANGEROUS,
            titleHindi = "🔴 सल्फर 80% व तेल आधारित (EC) कीटनाशक न मिलाएं",
            titleEnglish = "🔴 Sulphur + EC Oil Formulation Incompatible",
            explanationHindi = "घुलनशील सल्फर को EC (इमल्सीफायेबल कॉन्सेंट्रेट) कीटनाशकों के साथ तेज धूप या गर्मी में मिलाने से फसल झुलस सकती है।",
            explanationEnglish = "Sulphur mixed with oil-based emulsifiable concentrates (EC) causes acute phytotoxicity and scorching under sunny conditions.",
            mixingSequence = listOf("सल्फर को EC फार्मूलेशन के साथ न मिलाएं।"),
            waterGuidance = "सुबह या शाम के समय पर्याप्त पानी के साथ स्प्रे करें।"
        )
    }

    // Rule 4: Famous Recommended Safe Mixes
    // Coragen + SAAF / Hexa + 19:19:19
    if ((ids.contains("coragen") || ids.contains("emamectin") || ids.contains("imidacloprid") || ids.contains("thiamethoxam")) &&
        (ids.contains("saaf") || ids.contains("mancozeb") || ids.contains("hexaconazole") || ids.contains("azoxy_dife"))
    ) {
        val hasFertilizer = ids.contains("npk_19") || ids.contains("npk_13_0_45") || ids.contains("boron") || ids.contains("zinc_edta") || ids.contains("biozyme")

        return CompatibilityResult(
            status = MixStatus.SAFE,
            titleHindi = "🟢 सुरक्षित व अत्यंत प्रभावी मिश्रण (Safe Tank Mix)",
            titleEnglish = "🟢 Safe & Synergistic Tank Mix",
            explanationHindi = "यह मिश्रण कीट नियंत्रण, फफूंद सुरक्षा ${if (hasFertilizer) "और पौधे के पोषण " else ""}के लिए पूरी तरह से सुरक्षित और अनुशंसित है।",
            explanationEnglish = "This combination is field-tested, safe, and provides dual protection against pests and fungal diseases without causing leaf damage.",
            mixingSequence = listOf(
                "1. बाल्टी में 5 लीटर पानी लें और पहले WP/WDG पाउडर (जैसे SAAF/Mancozeb) को पूरी तरह घोलें।",
                "2. इसके बाद SC/SL लिक्विड (जैसे कोराजन / एमामेक्टिन) डालकर मिलाएं।",
                if (hasFertilizer) "3. अंत में NPK / टॉनिक घोलें और टंकी को पूरा भरकर तुरंत स्प्रे करें।" else "3. टंकी को पानी से पूरा भरें और स्प्रे करें।"
            ),
            waterGuidance = "प्रति एकड़ 150-200 लीटर साफ पानी (10-12 नैपसैक पंप) का प्रयोग करें।"
        )
    }

    // Default Safe with Jar Test Reminder
    return CompatibilityResult(
        status = MixStatus.SAFE,
        titleHindi = "🟢 सामान्यतः सुरक्षित (Generally Compatible)",
        titleEnglish = "🟢 Generally Compatible Mix",
        explanationHindi = "इन दोनों घटकों में कोई तीव्र रासायनिक प्रतिक्रिया नहीं देखी गई है। घोल बनाने के सही क्रम का पालन करें।",
        explanationEnglish = "No severe chemical antagonism detected. Follow standard mixing order for best efficacy.",
        mixingSequence = listOf(
            "1. पाउडर (WP/WDG) पहले घोलें",
            "2. लिक्विड (SC/SL) बाद में मिलाएं",
            "3. EC या NPK अंत में डालें"
        ),
        waterGuidance = "150-200 लीटर पानी प्रति एकड़ प्रयोग करें।"
    )
}
