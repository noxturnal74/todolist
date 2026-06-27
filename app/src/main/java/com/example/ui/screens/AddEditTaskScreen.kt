package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.getCategoryIconAndColor
import com.example.ui.theme.*
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Mic

import com.example.util.Localization

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val editingTask by viewModel.editingTask.collectAsState()
    val isEditMode = editingTask != null
    val prefilledTitle by viewModel.prefilledTitle.collectAsState()
    val lang by viewModel.language.collectAsState()

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    // Form States
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pribadi") }
    var priority by remember { mutableStateOf("Sedang") }
    var dueDate by remember { mutableStateOf("") }
    var dueTime by remember { mutableStateOf("") }

    val defaultCategories = remember {
        listOf("Kuliah", "Kerja", "Gym", "Belajar", "Ibadah", "Pribadi", "Belanja", "Kesehatan", "Lainnya")
    }
    var customCategoriesList by remember {
        mutableStateOf(defaultCategories)
    }

    // Speech-to-Text State and Activity Launcher
    var activeVoiceFieldIsTitle by remember { mutableStateOf(true) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val spokenText = results[0]
                if (spokenText.trim().isNotEmpty()) {
                    val capitalized = spokenText.trim().replaceFirstChar { 
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
                    }
                    if (activeVoiceFieldIsTitle) {
                        title = capitalized
                    } else {
                        description = if (description.isEmpty()) capitalized else "$description $capitalized"
                    }
                }
            }
        }
    }

    val startVoiceInput = { forTitle: Boolean ->
        activeVoiceFieldIsTitle = forTitle
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Localization.getLocale(lang).toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (forTitle) Localization.getString("prompt_dictate_title", lang) else Localization.getString("prompt_dictate_desc", lang))
        }
        try {
            voiceLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, Localization.getString("toast_voice_not_supported", lang), Toast.LENGTH_SHORT).show()
        }
    }

    // Prepopulate form if in edit mode or prefilled from home dictation
    LaunchedEffect(editingTask, prefilledTitle) {
        if (isEditMode && editingTask != null) {
            val task = editingTask!!
            title = task.title
            description = task.description
            category = task.category
            priority = task.priority
            dueDate = task.dueDate
            dueTime = task.dueTime
            
            if (task.category.isNotEmpty() && task.category !in customCategoriesList) {
                customCategoriesList = customCategoriesList + task.category
            }
        } else {
            // Set defaults for fresh task, using prefilled title if present
            title = prefilledTitle
            description = ""
            category = "Pribadi"
            priority = "Sedang"
            dueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            dueTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            customCategoriesList = defaultCategories
            if (prefilledTitle.isNotEmpty()) {
                viewModel.clearPrefilledTitle()
            }
        }
    }

    // Set up standard system pickers
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dueDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    var showTimePicker by remember { mutableStateOf(false) }

    val priorities = listOf("Tinggi", "Sedang", "Rendah")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) Localization.getString("task_form_edit_title", lang) else Localization.getString("task_form_add_title", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = Localization.getString("btn_cancel", lang))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Voice Input Hint Banner (Premium Notion-like vibe)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = AppleTeal.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎙️", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = Localization.getString("task_form_banner", lang),
                        fontSize = 12.sp,
                        color = AppleTeal,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(Localization.getString("task_form_title_label", lang)) },
                trailingIcon = {
                    IconButton(
                        onClick = { startVoiceInput(true) },
                        modifier = Modifier.testTag("mic_title_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = Localization.getString("task_form_mic_title", lang),
                            tint = AppleTeal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(Localization.getString("task_form_desc_label", lang)) },
                trailingIcon = {
                    IconButton(
                        onClick = { startVoiceInput(false) },
                        modifier = Modifier.testTag("mic_desc_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = Localization.getString("task_form_mic_desc", lang),
                            tint = AppleTeal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("task_desc_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )

            // Date and Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Date Picker Field
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(Localization.getString("task_form_date_label", lang)) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.clickable { datePickerDialog.show() }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { datePickerDialog.show() },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                // Time Picker Field
                OutlinedTextField(
                    value = dueTime,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(Localization.getString("task_form_time_label", lang)) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.clickable { showTimePicker = true }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTimePicker = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Kategori Selector Grid/Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = Localization.getString("category_label", lang),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val columns = 3
                    val chunked = customCategoriesList.chunked(columns)
                    for (colIndex in 0 until columns) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            chunked.forEach { rowItems ->
                                if (colIndex < rowItems.size) {
                                    val cat = rowItems[colIndex]
                                    CategoryPill(
                                        name = cat,
                                        isSelected = category == cat,
                                        lang = lang,
                                        onClick = { category = cat }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                var newCustomCategoryText by remember { mutableStateOf("") }
                val isDark = isSystemInDarkTheme()

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = Localization.getString("custom_category_label", lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                color = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (newCustomCategoryText.isEmpty()) {
                                Text(
                                    text = Localization.getString("custom_category_placeholder", lang),
                                    fontSize = 14.sp,
                                    color = if (isDark) Color.Gray else Color(0xFF8E8E93)
                                )
                            }
                            BasicTextField(
                                value = newCustomCategoryText,
                                onValueChange = { newCustomCategoryText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_category_input"),
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                            )
                        }

                        if (newCustomCategoryText.trim().isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    val trimmed = newCustomCategoryText.trim()
                                    if (trimmed.isNotEmpty() && trimmed !in customCategoriesList) {
                                        customCategoriesList = customCategoriesList + trimmed
                                        category = trimmed
                                        newCustomCategoryText = ""
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("custom_category_submit")
                            ) {
                                Text(
                                    text = Localization.getString("custom_category_btn", lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Prioritas Selector Row
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = Localization.getString("priority_label", lang),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priorities.forEach { p ->
                        val isSelected = priority == p
                        val activeColor = when (p) {
                            "Tinggi" -> PriorityHigh
                            "Sedang" -> PriorityMedium
                            "Rendah" -> PriorityLow
                            else -> Color.Gray
                        }
                        val localizedP = when (p) {
                            "Tinggi" -> Localization.getString("priority_high", lang)
                            "Sedang" -> Localization.getString("priority_medium", lang)
                            "Rendah" -> Localization.getString("priority_low", lang)
                            else -> p
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) activeColor else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else activeColor.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { priority = p }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (isSelected) Color.White else activeColor,
                                            shape = CircleShape
                                        )
                                )
                                Text(
                                    text = localizedP,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button (Elegant premium Apple full-width pill)
            Button(
                onClick = {
                    if (title.trim().isNotEmpty()) {
                        if (isEditMode) {
                            viewModel.saveEditedTask(title, description, category, priority, dueDate, dueTime)
                        } else {
                            viewModel.insertTask(title, description, category, priority, dueDate, dueTime)
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(4.dp, RoundedCornerShape(28.dp))
                    .testTag("save_task_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(28.dp),
                enabled = title.trim().isNotEmpty()
            ) {
                Text(
                    text = if (isEditMode) Localization.getString("task_form_btn_save_changes", lang) else Localization.getString("task_form_btn_save_new", lang),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showTimePicker) {
        val (initialHour, initialMinute) = remember(dueTime) {
            val parts = dueTime.split(":")
            if (parts.size == 2) {
                val h = parts[0].toIntOrNull() ?: 12
                val m = parts[1].toIntOrNull() ?: 0
                Pair(h, m)
            } else {
                Pair(12, 0)
            }
        }
        val timeState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showTimePicker = false }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(16.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (lang == "id") "Atur Waktu Pengingat" else "Set Reminder Time",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TimePicker(
                        state = timeState
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showTimePicker = false }
                        ) {
                            Text(
                                text = if (lang == "id") "Batal" else "Cancel",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                dueTime = String.format("%02d:%02d", timeState.hour, timeState.minute)
                                showTimePicker = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (lang == "id") "Pilih" else "Select",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryPill(
    name: String,
    isSelected: Boolean,
    lang: String,
    onClick: () -> Unit
) {
    val (icon, color) = getCategoryIconAndColor(name)
    val localizedName = when (name) {
        "Kuliah" -> Localization.getString("category_college", lang)
        "Kerja" -> Localization.getString("category_work", lang)
        "Gym" -> Localization.getString("category_gym", lang)
        "Belajar" -> Localization.getString("category_study", lang)
        "Ibadah" -> Localization.getString("category_worship", lang)
        "Pribadi" -> Localization.getString("category_personal", lang)
        "Belanja" -> Localization.getString("category_shopping", lang)
        "Kesehatan" -> Localization.getString("category_health", lang)
        "Lainnya" -> Localization.getString("category_others", lang)
        else -> name
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) color else MaterialTheme.colorScheme.surface
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = icon, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = localizedName,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}
