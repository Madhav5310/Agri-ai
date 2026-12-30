package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CropDiaryNote
import com.example.ui.components.ImageUtils
import com.example.ui.components.touchFeedback
import com.example.viewmodel.AgriViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropDiaryScreen(
    viewModel: AgriViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi by viewModel.isHindi.collectAsState()
    val notes by viewModel.cropDiaryNotes.collectAsState()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedActivityFilter by remember { mutableStateOf("All") }
    var onlyImportant by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<CropDiaryNote?>(null) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val activityFilters = listOf(
        "All" to if (isHindi) "सभी" else "All",
        "Irrigation" to if (isHindi) "💧 सिंचाई" else "💧 Irrigation",
        "Fertilizer" to if (isHindi) "🌱 खाद/उर्वरक" else "🌱 Fertilizer",
        "Pesticide Spray" to if (isHindi) "🧪 स्प्रे" else "🧪 Spray",
        "Sowing" to if (isHindi) "🌾 बुवाई" else "🌾 Sowing",
        "Harvest" to if (isHindi) "🚜 कटाई" else "🚜 Harvest",
        "Observation" to if (isHindi) "🔍 निरीक्षण" else "🔍 Inspection"
    )

    val filteredNotes = notes.filter { note ->
        val matchesImportant = !onlyImportant || note.isImportant
        val matchesSearch = searchQuery.isBlank() ||
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true) ||
                note.cropName.contains(searchQuery, ignoreCase = true) ||
                note.fieldName.contains(searchQuery, ignoreCase = true)
        matchesImportant && matchesSearch
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isHindi) "डिजिटल डायरी" else "Digital Diary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Notes Saved : ${notes.size}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onlyImportant = !onlyImportant },
                        modifier = Modifier.touchFeedback()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (onlyImportant) Color(0xFFFFF9C4) else Color(0xFFFFFDE7).copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (onlyImportant) Color(0xFFFFB300) else Color(0xFFFFD54F).copy(alpha = 0.4f))
                        ) {
                            Box(
                                modifier = Modifier.padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (onlyImportant) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = "Filter Important",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("add_diary_note_fab")
                    .touchFeedback()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(
                        text = if (isHindi) "नया नोट लिखें" else "New Note",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar (Agri AI secondary business tone border, curved corners, clean outlined style)
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = if (isHindi) "नोट्स खोजें..." else "Search notes...",
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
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
                }
            }

            // Notes List
            if (filteredNotes.isEmpty()) {
                item {
                    EmptyCropDiaryView(isHindi = isHindi, onAddClick = { showAddSheet = true })
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        CropDiaryNoteCard(
                            note = note,
                            isHindi = isHindi,
                            onShare = {
                                shareNoteText(context, note, isHindi)
                            },
                            onDelete = {
                                noteToDelete = note
                            }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Delete Confirmation Dialog
    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = {
                Text(
                    text = if (isHindi) "नोट हटाएं?" else "Delete Note?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isHindi)
                        "क्या आप वाकई '${note.title}' नोट को डायरी से हटाना चाहते हैं?"
                    else
                        "Are you sure you want to permanently delete '${note.title}' from your diary?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCropDiaryNote(note.id)
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isHindi) "हटाएं" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }

    // Add Note Sheet
    if (showAddSheet) {
        AddCropDiaryNoteSheet(
            isHindi = isHindi,
            onDismiss = { showAddSheet = false },
            onSave = { title, content, cropName, fieldName, activityType, isImportant, imageBase64 ->
                viewModel.addCropDiaryNote(
                    title = title,
                    content = content,
                    cropName = cropName,
                    fieldName = fieldName,
                    activityType = activityType,
                    isImportant = isImportant,
                    imageBase64 = imageBase64
                )
                showAddSheet = false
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
                    text = if (isHindi) "फसल डायरी खाली करें?" else "Clear Crop Diary?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isHindi)
                        "क्या आप डायरी के सभी फील्ड नोट्स और गतिविधियों को हटाना चाहते हैं? इसके बाद आप अपनी नई फसल के नोट्स खुद लिख सकेंगे।"
                    else
                        "Do you want to clear all crop diary notes? You can then start writing your own authentic field notes.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllCropDiary()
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
fun CropDiarySummaryBanner(
    totalNotes: Int,
    importantCount: Int,
    isHindi: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "डिजिटल खेत डायरी" else "Digital Farm Journal",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isHindi)
                        "बुवाई, सिंचाई, खाद व स्प्रे का रिकॉर्ड रखें। यह ऑफलाइन सुरक्षित रहता है।"
                    else
                        "Log watering, fertilizing, sprays, and crop milestones. Saved securely offline.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    lineHeight = 16.sp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$totalNotes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isHindi) "कुल नोट्स" else "Entries",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (importantCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$importantCount",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = if (isHindi) "जरूरी" else "Starred",
                                fontSize = 10.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CropDiaryNoteCard(
    note: CropDiaryNote,
    isHindi: Boolean,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val dateStr = remember(note.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(note.timestamp))
    }
    val noteBitmap = remember(note.imageBase64) {
        ImageUtils.base64ToBitmap(note.imageBase64)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            1.dp,
            if (note.isImportant) Color(0xFFFFB300).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Shining Star (if important) & Date (removed clutter tags as requested)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (note.isImportant) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Starred Note",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Text(
                    text = dateStr,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = note.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Content
            Text(
                text = note.content,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 19.sp
            )

            // Attached Photo Preview
            noteBitmap?.let { bmp ->
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Attached field photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Meta tags: Crop Name & Field Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Grass,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = note.cropName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = note.fieldName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action Buttons: Share and Delete
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(34.dp)
                        .touchFeedback()
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(34.dp)
                        .touchFeedback()
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddCropDiaryNoteSheet(
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        content: String,
        cropName: String,
        fieldName: String,
        activityType: String,
        isImportant: Boolean,
        imageBase64: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedActivity by remember { mutableStateOf("Irrigation") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var cropName by remember { mutableStateOf("Wheat (गेहूं)") }
    var fieldName by remember { mutableStateOf("उत्तरी खेत (Khasra 12)") }
    var isImportant by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageBase64 by remember { mutableStateOf<String?>(null) }
    var hasError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            selectedImageBase64 = ImageUtils.uriToBase64(context, uri)
        }
    }

    val activities = listOf(
        "Irrigation" to (if (isHindi) "💧 सिंचाई" else "💧 Irrigation"),
        "Fertilizer" to (if (isHindi) "🌱 खाद/उर्वरक" else "🌱 Fertilizer"),
        "Pesticide Spray" to (if (isHindi) "🧪 स्प्रे" else "🧪 Spray"),
        "Sowing" to (if (isHindi) "🌾 बुवाई" else "🌾 Sowing"),
        "Harvest" to (if (isHindi) "🚜 कटाई" else "🚜 Harvest"),
        "Observation" to (if (isHindi) "🔍 निरीक्षण" else "🔍 Inspection")
    )

    val popularCrops = listOf(
        "Wheat (गेहूं)",
        "Soybean (सोयाबीन)",
        "Mustard (सरसों)",
        "Garlic (लहसुन)",
        "Onion (प्याज़)",
        "Cotton (कपास)",
        "Gram (चना)",
        "Potato (आलू)"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title Row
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
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHindi) "नया खेत कार्य नोट दर्ज करें" else "Log Field Activity",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Activity Type Selector
            Text(
                text = if (isHindi) "कार्य का प्रकार चुनें:" else "Select Activity Type:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activities.forEach { (key, label) ->
                    val isSelected = selectedActivity == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedActivity = key },
                        label = { Text(text = label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Crop Selector Chips
            Text(
                text = if (isHindi) "फसल चुनें:" else "Select Crop:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(popularCrops) { crop ->
                    val isSelected = cropName == crop
                    FilterChip(
                        selected = isSelected,
                        onClick = { cropName = crop },
                        label = { Text(text = crop, fontSize = 12.sp) }
                    )
                }
            }

            // Field Name / Khasra No
            OutlinedTextField(
                value = fieldName,
                onValueChange = { fieldName = it },
                label = { Text(if (isHindi) "खेत का नाम / खसरा नं." else "Field Name / Plot No.") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (hasError) hasError = false
                },
                label = { Text(if (isHindi) "शीर्षक (Title) *" else "Title *") },
                placeholder = {
                    Text(
                        if (isHindi) "उदा. यूरिया व नैनो डीएपी का पहला छिड़काव" else "e.g. 1st Urea top-dressing & irrigation"
                    )
                },
                isError = hasError && title.isBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Content
            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    if (hasError) hasError = false
                },
                label = { Text(if (isHindi) "विस्तृत विवरण / प्रेक्षण (Details) *" else "Details & Observations *") },
                placeholder = {
                    Text(
                        if (isHindi) "मात्रा, पानी का समय, मजदूरों की संख्या या कीट स्थिति लिखें..." else "Note down quantity, watering hours, pest status, etc."
                    )
                },
                isError = hasError && content.isBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5
            )

            // Real Photo Attachment Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = if (selectedImageBase64 != null)
                                    (if (isHindi) "फोटो संलग्न है ✓" else "Photo Attached ✓")
                                else
                                    (if (isHindi) "खेत / फसल की फोटो जोड़ें" else "Attach Field Photo"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selectedImageBase64 != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHindi) "गैलरी से वास्तविक फोटो चुनें" else "Pick real photo from gallery",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (selectedImageBase64 != null) {
                        OutlinedButton(
                            onClick = {
                                selectedImageUri = null
                                selectedImageBase64 = null
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isHindi) "हटाएं" else "Remove", fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isHindi) "चुनें" else "Pick", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Important Checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isImportant = !isImportant },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = isImportant,
                    onCheckedChange = { isImportant = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFFB300))
                )
                Text(
                    text = if (isHindi) "महत्वपूर्ण नोट के रूप में चिह्नित करें (Mark as Starred)" else "Mark as High Priority / Starred",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (hasError) {
                Text(
                    text = if (isHindi) "कृपया शीर्षक और विवरण दोनों भरें।" else "Please fill both title and details.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            // Save Button
            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        hasError = true
                    } else {
                        onSave(
                            title,
                            content,
                            cropName,
                            fieldName,
                            selectedActivity,
                            isImportant,
                            selectedImageBase64
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_crop_diary_note_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Done, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "डायरी में सुरक्षित करें" else "Save to Farm Diary",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EmptyCropDiaryView(
    isHindi: Boolean,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Book,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = if (isHindi) "कोई नोट नहीं मिला" else "No Notes Found",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = if (isHindi)
                    "खेत व फसल का विवरण सुरक्षित रखें।"
                else
                    "Keep your farm field records safe.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "नया नोट लिखें" else "New Note")
            }
        }
    }
}

private fun getActivityVisuals(activityType: String, isHindi: Boolean): Triple<String, Color, ImageVector> {
    return when (activityType.lowercase()) {
        "irrigation" -> Triple(
            if (isHindi) "सिंचाई (Irrigation)" else "Irrigation",
            Color(0xFF0288D1),
            Icons.Default.WaterDrop
        )
        "fertilizer" -> Triple(
            if (isHindi) "खाद/उर्वरक (Fertilizer)" else "Fertilizer",
            Color(0xFF2E7D32),
            Icons.Default.Eco
        )
        "pesticide spray" -> Triple(
            if (isHindi) "कीटनाशक स्प्रे (Spray)" else "Pesticide Spray",
            Color(0xFFE65100),
            Icons.Default.Science
        )
        "sowing" -> Triple(
            if (isHindi) "बुवाई (Sowing)" else "Sowing",
            Color(0xFF8D6E63),
            Icons.Default.Grass
        )
        "harvest" -> Triple(
            if (isHindi) "कटाई (Harvest)" else "Harvest",
            Color(0xFFF57F17),
            Icons.Default.Agriculture
        )
        else -> Triple(
            if (isHindi) "खेत निरीक्षण (Inspection)" else "Field Inspection",
            Color(0xFF5C6BC0),
            Icons.Default.FilterList
        )
    }
}

private fun shareNoteText(context: Context, note: CropDiaryNote, isHindi: Boolean) {
    try {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(note.timestamp))
        val text = buildString {
            append("🌾 *AgriAI - कृषि डायरी नोट*\n\n")
            append("📌 *${note.title}*\n")
            append("🏷️ फसल: ${note.cropName} | खेत: ${note.fieldName}\n")
            append("📅 दिनांक: $dateStr\n")
            append("⚙️ कार्य: ${note.activityType}\n\n")
            append("📝 विवरण:\n${note.content}\n\n")
            append("📱 _AgriAI किसान मित्र से दर्ज_")
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, if (isHindi) "खेत नोट साझा करें" else "Share Farm Note")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        // Handled safely
    }
}
