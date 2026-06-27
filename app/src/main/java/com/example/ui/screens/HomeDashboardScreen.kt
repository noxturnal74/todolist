package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Task
import com.example.ui.components.ConfettiCelebration
import com.example.ui.components.ProgressRing
import com.example.ui.components.getCategoryIconAndColor
import com.example.ui.components.FormattedResponseText
import com.example.ui.theme.*
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    viewModel: MainViewModel,
    onNavigateToAddEdit: () -> Unit,
    onNavigateToAiAssistant: () -> Unit
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val todayStats by viewModel.todayStats.collectAsStateWithLifecycle()
    val streakCount by viewModel.streakCount.collectAsStateWithLifecycle()
    val currentFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedSortOption by viewModel.selectedSortOption.collectAsStateWithLifecycle()

    var showConfetti by remember { mutableStateOf(false) }
    var taskListForReordering by remember(filteredTasks) { mutableStateOf(filteredTasks) }
    var draggingId by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current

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
                    viewModel.stopEditingTask()
                    viewModel.setPrefilledTitle(capitalized)
                    onNavigateToAddEdit()
                }
            }
        }
    }

    val startVoiceInput = {
        val voiceLang = when (lang) {
            "en" -> "en-US"
            "zh" -> "zh-CN"
            "ko" -> "ko-KR"
            else -> "id-ID"
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLang)
            putExtra(RecognizerIntent.EXTRA_PROMPT, com.example.util.Localization.getString("voice_dictation_prompt", lang))
        }
        try {
            voiceLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, com.example.util.Localization.getString("voice_dictation_fallback", lang), Toast.LENGTH_SHORT).show()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val csvContent = generateCsvContent(filteredTasks, lang)
                    outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(
                    context,
                    com.example.util.Localization.getString("export_success", lang),
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    context,
                    com.example.util.Localization.getString("export_failed", lang) + ": ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Observe confetti trigger from viewmodel
    LaunchedEffect(Unit) {
        viewModel.confettiTrigger.collect {
            showConfetti = true
        }
    }

    // Get current date string with language locale
    val currentDateStr = remember(lang) {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", com.example.util.Localization.getLocale(lang))
        sdf.format(Date())
    }

    val selectedDateLabel = remember(selectedDate, lang) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrowStr = sdf.format(cal.time)
        
        val displaySdf = SimpleDateFormat("EEEE, d MMMM", com.example.util.Localization.getLocale(lang))
        
        try {
            val parsed = sdf.parse(selectedDate)
            val formatted = parsed?.let { displaySdf.format(it) } ?: selectedDate
            
            when (selectedDate) {
                todayStr -> "${com.example.util.Localization.getString("filter_today", lang)} ($formatted)"
                tomorrowStr -> "${com.example.util.Localization.getString("filter_tomorrow", lang)} ($formatted)"
                else -> formatted
            }
        } catch (e: Exception) {
            selectedDate
        }
    }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formattedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                viewModel.selectedDate.value = formattedDate
                viewModel.selectedFilter.value = "Kalender"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val shiftDate = { days: Int ->
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val date = sdf.parse(selectedDate) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, days)
            }
            viewModel.selectedDate.value = sdf.format(cal.time)
            viewModel.selectedFilter.value = "Kalender"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val avatarType by viewModel.avatarType.collectAsStateWithLifecycle()
    val avatarEmoji by viewModel.avatarEmoji.collectAsStateWithLifecycle()
    val customProfileImageUrl by viewModel.customProfileImageUrl.collectAsStateWithLifecycle()

    val bgGradient = remember(isDark) {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF141416), Color(0xFF1C1C1E))
            } else {
                listOf(Color(0xFFFFFFFF), Color(0xFFF2F5F8))
            }
        )
    }

    var defaultResolvedUrl by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val resolvedUrl = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val connection = java.net.URL("https://ibb.co.com/bjHfyqFc").openConnection() as java.net.HttpURLConnection
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                if (connection.responseCode == 200) {
                    val html = connection.inputStream.bufferedReader().use { it.readText() }
                    val ogImagePattern = java.util.regex.Pattern.compile("<meta\\s+property=\"og:image\"\\s+content=\"([^\"]+)\"")
                    val ogMatcher = ogImagePattern.matcher(html)
                    if (ogMatcher.find()) {
                        ogMatcher.group(1)
                    } else {
                        val iIbbPattern = java.util.regex.Pattern.compile("https://i\\.ibb\\.co/[^\"'\\s]+")
                        val ibbMatcher = iIbbPattern.matcher(html)
                        if (ibbMatcher.find()) {
                            ibbMatcher.group(0)
                        } else null
                    }
                } else null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
        defaultResolvedUrl = resolvedUrl
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    // Header with Avatar and Greeting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${com.example.util.Localization.getString("greeting", lang)} $userName 👋",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground,
                                letterSpacing = (-0.5).sp
                            )
                            
                            // Combined Date and dynamic progress subtitle
                            val totalTasks = filteredTasks.size
                            val completedTasks = filteredTasks.count { it.isCompleted }
                            val progressText = if (totalTasks > 0) {
                                val completedWord = if (lang == "id") "Selesai" else if (lang == "zh") "已完成" else if (lang == "ko") "완료" else "Completed"
                                " • $completedTasks/$totalTasks $completedWord"
                            } else {
                                ""
                            }
                            
                            Text(
                                text = "$currentDateStr$progressText",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Streak display
                            if (streakCount > 0) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AppleOrange.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🔥 $streakCount",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = AppleOrange
                                    )
                                }
                            }

                            // Export CSV button
                            IconButton(
                                onClick = {
                                    if (filteredTasks.isEmpty()) {
                                        Toast.makeText(
                                            context,
                                            com.example.util.Localization.getString("export_no_tasks", lang),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        exportLauncher.launch("agenda_backup_${selectedDate}.csv")
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSystemInDarkTheme()) Color(0xFF2C2C2E) else Color(0xFFF2F5F8))
                                    .testTag("export_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = com.example.util.Localization.getString("export_tooltip", lang),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Circular Profile Photo Avatar
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .shadow(2.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDark) Color(0xFF2C2C2E) else Color.White
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (avatarType) {
                                    "emoji" -> {
                                        Text(
                                            text = avatarEmoji,
                                            fontSize = 20.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    "custom_url" -> {
                                        if (customProfileImageUrl.isNotEmpty()) {
                                            coil.compose.AsyncImage(
                                                model = customProfileImageUrl,
                                                contentDescription = "Foto Profil Beranda Kustom",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Text(
                                                text = userName.take(1).uppercase(),
                                                color = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                    else -> { // "default"
                                        if (defaultResolvedUrl != null) {
                                            coil.compose.AsyncImage(
                                                model = defaultResolvedUrl,
                                                contentDescription = "Foto Profil Beranda Default",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = R.drawable.custom_app_logo),
                                                contentDescription = "Foto Profil Fallback",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Sleek full-width animated progress bar at the bottom edge of topBar
                    val totalTasks = filteredTasks.size
                    val completedTasks = filteredTasks.count { it.isCompleted }
                    val progressFraction = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat()) else 0f
                    
                    val animatedProgress by animateFloatAsState(
                        targetValue = progressFraction,
                        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                        label = "top_bar_progress_animation"
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(
                                color = if (isSystemInDarkTheme()) Color(0xFF2C2C2E) else Color(0xFFE5E5EA),
                                shape = CircleShape
                            )
                            .testTag("summary_progress_bar")
                    ) {
                        if (animatedProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = animatedProgress)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                AppleTeal
                                            )
                                        ),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Speech-to-Text Dictate FAB
                    FloatingActionButton(
                        onClick = { startVoiceInput() },
                        containerColor = AppleTeal,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .testTag("voice_task_fab")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Dikte Tugas", modifier = Modifier.size(26.dp))
                    }

                    FloatingActionButton(
                        onClick = {
                            viewModel.stopEditingTask() // Clear editing state for fresh add
                            onNavigateToAddEdit()
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .testTag("add_task_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Tugas", modifier = Modifier.size(28.dp))
                    }
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Apple Fitness Style Progress Widget
                item {
                    AppleFitnessProgressWidget(
                        stats = todayStats,
                        quote = viewModel.dailyQuote,
                        lang = lang
                    )
                }

                // 2. Search Bar
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input"),
                            placeholder = { Text(com.example.util.Localization.getString("search_placeholder", lang), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.searchQuery.value = "" },
                                        modifier = Modifier.testTag("search_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear Search",
                                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )

                        if (searchQuery.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(com.example.util.Localization.getString("search_results_found", lang), taskListForReordering.size),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = com.example.util.Localization.getString("search_clear_btn", lang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { viewModel.searchQuery.value = "" }
                                        .padding(vertical = 4.dp, horizontal = 8.dp)
                                        .testTag("search_clear_text_button")
                                )
                            }
                        }
                    }
                }

                // 2.5. AI Assistant Quick Entry Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToAiAssistant() }
                            .shadow(1.dp, RoundedCornerShape(16.dp))
                            .testTag("ai_assistant_entry_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🧠", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = com.example.util.Localization.getString("ai_assistant_card_title", lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = com.example.util.Localization.getString("ai_assistant_card_desc", lang),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                    lineHeight = 16.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Buka Asisten AI",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            )
                        }
                    }
                }

                // 3. Filter Segmented Control
                item {
                    FilterTabs(
                        selectedFilter = currentFilter,
                        onFilterSelected = { filter ->
                            viewModel.selectedFilter.value = filter
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            when (filter) {
                                "Hari ini" -> {
                                    viewModel.selectedDate.value = sdf.format(Date())
                                }
                                "Besok" -> {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.DAY_OF_YEAR, 1)
                                    viewModel.selectedDate.value = sdf.format(cal.time)
                                }
                            }
                        },
                        lang = lang
                    )
                }

                // 3.5. Interactive Day Navigation & Date Picker Bar
                item {
                    DayNavigationBar(
                        selectedDateLabel = selectedDateLabel,
                        onPrevDayClick = { shiftDate(-1) },
                        onNextDayClick = { shiftDate(1) },
                        onPickDateClick = { datePickerDialog.show() },
                        isDark = isDark,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // 3.6. Apple-style Quick Add Input Box
                item {
                    AppleQuickAddInput(
                        lang = lang,
                        onAddTask = { title ->
                            viewModel.insertTask(
                                title = title,
                                description = "Quick Task",
                                category = "Lainnya",
                                priority = "Sedang",
                                dueDate = selectedDate,
                                dueTime = "12:00"
                            )
                        }
                    )
                }

                // 4. Tasks list header
                item {
                    val localizedFilterName = when (currentFilter) {
                        "Hari ini" -> com.example.util.Localization.getString("filter_today", lang)
                        "Besok" -> com.example.util.Localization.getString("filter_tomorrow", lang)
                        "Minggu ini" -> com.example.util.Localization.getString("filter_this_week", lang)
                        "Semua" -> com.example.util.Localization.getString("filter_all", lang)
                        "Arsip" -> com.example.util.Localization.getString("filter_archive", lang)
                        "Kalender" -> {
                            try {
                                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)
                                if (parsed != null) {
                                    val displaySdf = SimpleDateFormat("EEEE, d MMMM", com.example.util.Localization.getLocale(lang))
                                    displaySdf.format(parsed)
                                } else selectedDate
                            } catch (e: Exception) {
                                selectedDate
                            }
                        }
                        else -> currentFilter
                    }
                    var sortExpanded by remember { mutableStateOf(false) }
                    val activeSortLabel = remember(selectedSortOption, lang) {
                        when (selectedSortOption) {
                            "manual" -> com.example.util.Localization.getString("sort_manual", lang)
                            "creation_desc" -> com.example.util.Localization.getString("sort_creation_desc", lang)
                            "creation_asc" -> com.example.util.Localization.getString("sort_creation_asc", lang)
                            "priority_desc" -> com.example.util.Localization.getString("sort_priority_desc", lang)
                            "priority_asc" -> com.example.util.Localization.getString("sort_priority_asc", lang)
                            "alphabetical_asc" -> com.example.util.Localization.getString("sort_alpha_asc", lang)
                            "alphabetical_desc" -> com.example.util.Localization.getString("sort_alpha_desc", lang)
                            else -> com.example.util.Localization.getString("sort_manual", lang)
                        }
                    }
                    val sortOptions = listOf(
                        "manual" to com.example.util.Localization.getString("sort_manual", lang),
                        "creation_desc" to com.example.util.Localization.getString("sort_creation_desc", lang),
                        "creation_asc" to com.example.util.Localization.getString("sort_creation_asc", lang),
                        "priority_desc" to com.example.util.Localization.getString("sort_priority_desc", lang),
                        "priority_asc" to com.example.util.Localization.getString("sort_priority_asc", lang),
                        "alphabetical_asc" to com.example.util.Localization.getString("sort_alpha_asc", lang),
                        "alphabetical_desc" to com.example.util.Localization.getString("sort_alpha_desc", lang)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Agenda Title and Total Count badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${com.example.util.Localization.getString("tasks_header_prefix", lang)} $localizedFilterName",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            
                            // Count Badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${filteredTasks.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Right: Sort Dropdown Trigger Pill
                        Box {
                            Surface(
                                onClick = { sortExpanded = true },
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sort_dropdown_trigger")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sort,
                                        contentDescription = com.example.util.Localization.getString("sort_by", lang),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = activeSortLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = sortExpanded,
                                onDismissRequest = { sortExpanded = false },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                sortOptions.forEach { (optionKey, optionLabel) ->
                                    val isSelected = selectedSortOption == optionKey
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Spacer(modifier = Modifier.size(16.dp))
                                                }
                                                Text(
                                                    text = optionLabel,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        },
                                        onClick = {
                                            viewModel.selectedSortOption.value = optionKey
                                            sortExpanded = false
                                        },
                                        modifier = Modifier.testTag("sort_option_$optionKey")
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Empty State
                if (filteredTasks.isEmpty()) {
                    item {
                        val isEmptyArchive = currentFilter == "Arsip"
                        val isSearching = searchQuery.isNotEmpty()

                        AppleEmptyState(
                            lang = lang,
                            onCreateTaskClick = {
                                if (isSearching) {
                                    viewModel.searchQuery.value = ""
                                } else {
                                    viewModel.stopEditingTask()
                                    onNavigateToAddEdit()
                                }
                            },
                            title = when {
                                isSearching -> com.example.util.Localization.getString("search_no_results_title", lang)
                                isEmptyArchive -> com.example.util.Localization.getString("empty_archive_title", lang)
                                else -> com.example.util.Localization.getString("empty_tasks_title", lang)
                            },
                            subtitle = when {
                                isSearching -> com.example.util.Localization.getString("search_no_results_sub", lang)
                                isEmptyArchive -> com.example.util.Localization.getString("empty_archive_subtitle", lang)
                                else -> com.example.util.Localization.getString("empty_tasks_subtitle", lang)
                            },
                            showCta = isSearching || !isEmptyArchive,
                            ctaText = if (isSearching) {
                                com.example.util.Localization.getString("search_clear_btn", lang)
                            } else {
                                com.example.util.Localization.getString("empty_tasks_cta", lang)
                            },
                            ctaIcon = if (isSearching) Icons.Default.Clear else Icons.Default.Add,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }

                // 6. List Items
                items(taskListForReordering, key = { it.id }) { task ->
                    var offsetY by remember { mutableStateOf(0f) }
                    val isDraggingThis = draggingId == task.id
                    val isManualSort = selectedSortOption == "manual"
                    var itemHeightPx by remember { mutableStateOf(0f) }

                    val dragModifier = if (isManualSort) {
                        Modifier
                            .zIndex(if (isDraggingThis) 2f else 1f)
                            .offset { IntOffset(0, offsetY.roundToInt()) }
                            .scale(if (isDraggingThis) 1.04f else 1f)
                            .shadow(
                                elevation = if (isDraggingThis) 12.dp else 0.dp,
                                shape = RoundedCornerShape(20.dp),
                                clip = false
                            )
                            .onSizeChanged { size ->
                                itemHeightPx = size.height.toFloat()
                            }
                            .pointerInput(task.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingId = task.id
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        offsetY += dragAmount.y
                                        
                                        val currentIndex = taskListForReordering.indexOf(task)
                                        if (currentIndex != -1) {
                                            val threshold = itemHeightPx / 2f
                                            if (offsetY > threshold && currentIndex < taskListForReordering.lastIndex) {
                                                // Swap with item below
                                                val newList = taskListForReordering.toMutableList()
                                                val temp = newList[currentIndex]
                                                newList[currentIndex] = newList[currentIndex + 1]
                                                newList[currentIndex + 1] = temp
                                                
                                                taskListForReordering = newList
                                                offsetY -= itemHeightPx
                                            } else if (offsetY < -threshold && currentIndex > 0) {
                                                // Swap with item above
                                                val newList = taskListForReordering.toMutableList()
                                                val temp = newList[currentIndex]
                                                newList[currentIndex] = newList[currentIndex - 1]
                                                newList[currentIndex - 1] = temp
                                                
                                                taskListForReordering = newList
                                                offsetY += itemHeightPx
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        draggingId = null
                                        offsetY = 0f
                                        viewModel.updateTasksPositions(taskListForReordering)
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        offsetY = 0f
                                    }
                                )
                            }
                    } else {
                        Modifier
                    }

                    SwipeToDeleteTaskRow(
                        task = task,
                        onCompletedToggle = { viewModel.toggleTaskCompleted(task) },
                        onEditClick = {
                            viewModel.startEditingTask(task)
                            onNavigateToAddEdit()
                        },
                        onDeleteClick = { viewModel.deleteTask(task) },
                        lang = lang,
                        modifier = Modifier
                            .animateItem()
                            .then(dragModifier),
                        isManualSort = isManualSort
                    )
                }

                // Padding bottom for scrolling
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // Beautiful Confetti Explosion
        ConfettiCelebration(
            trigger = showConfetti,
            onAnimationEnd = { showConfetti = false }
        )
    }
}

@Composable
fun AppleFitnessProgressWidget(
    stats: com.example.viewmodel.TodayStats,
    quote: String,
    lang: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Progress ring
            ProgressRing(
                progress = stats.progress,
                modifier = Modifier.size(90.dp),
                strokeWidth = 10.dp,
                ringColor = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(20.dp))

            // Right: Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.example.util.Localization.getString("dashboard_today_activity", lang),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "${(stats.progress * 100).toInt()}%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = NumberFontFamily,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = " " + com.example.util.Localization.getString("completed_suffix", lang),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${stats.completed}/${stats.total}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NumberFontFamily,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                    Text(
                        text = " " + com.example.util.Localization.getString("tasks_completed_prefix", lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

                Spacer(modifier = Modifier.height(6.dp))

                // Custom Indonesian Quote of the day
                Text(
                    text = "\"$quote\"",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun FilterTabs(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    lang: String
) {
    val filters = remember(selectedFilter, lang) {
        val list = mutableListOf(
            "Hari ini" to com.example.util.Localization.getString("filter_today", lang),
            "Besok" to com.example.util.Localization.getString("filter_tomorrow", lang),
            "Minggu ini" to com.example.util.Localization.getString("filter_this_week", lang),
            "Semua" to com.example.util.Localization.getString("filter_all", lang),
            "Arsip" to com.example.util.Localization.getString("filter_archive", lang)
        )
        if (selectedFilter == "Kalender") {
            list.add(0, "Kalender" to com.example.util.Localization.getString("nav_calendar", lang))
        }
        list
    }

    ScrollableTabRow(
        selectedTabIndex = filters.indexOfFirst { it.first == selectedFilter }.coerceAtLeast(0),
        edgePadding = 0.dp,
        containerColor = Color.Transparent,
        divider = {},
        indicator = {}
    ) {
        filters.forEach { (filterKey, filterLabel) ->
            val isSelected = filterKey == selectedFilter
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    )
                    .clickable { onFilterSelected(filterKey) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filterLabel,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    onCompletedToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    lang: String,
    modifier: Modifier = Modifier,
    isManualSort: Boolean = false
) {
    val (catIcon, catColor) = getCategoryIconAndColor(task.category)
    val priorityColor = when (task.priority) {
        "Tinggi" -> PriorityHigh
        "Sedang" -> PriorityMedium
        "Rendah" -> PriorityLow
        else -> Color.Gray
    }
    val isDark = isSystemInDarkTheme()

    val localizedCategory = when (task.category) {
        "Kuliah" -> com.example.util.Localization.getString("category_college", lang)
        "Kerja" -> com.example.util.Localization.getString("category_work", lang)
        "Gym" -> com.example.util.Localization.getString("category_gym", lang)
        "Belajar" -> com.example.util.Localization.getString("category_study", lang)
        "Ibadah" -> com.example.util.Localization.getString("category_worship", lang)
        "Pribadi" -> com.example.util.Localization.getString("category_personal", lang)
        "Belanja" -> com.example.util.Localization.getString("category_shopping", lang)
        "Kesehatan" -> com.example.util.Localization.getString("category_health", lang)
        "Lainnya" -> com.example.util.Localization.getString("category_others", lang)
        else -> task.category
    }

    val localizedPriority = when (task.priority) {
        "Tinggi" -> com.example.util.Localization.getString("priority_high", lang)
        "Sedang" -> com.example.util.Localization.getString("priority_medium", lang)
        "Rendah" -> com.example.util.Localization.getString("priority_low", lang)
        else -> task.priority
    }

    // Tactile checkmark animations
    val checkBgColor by animateColorAsState(
        targetValue = if (task.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(220),
        label = "check_bg_color"
    )
    val checkBorderColor by animateColorAsState(
        targetValue = if (task.isCompleted) Color.Transparent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
        animationSpec = tween(220),
        label = "check_border_color"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 1.1f else 0.8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "check_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .shadow(
                elevation = if (isDark) 0.dp else 2.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            )
            .then(
                if (isDark) {
                    Modifier.border(1.dp, Color(0xFF3A3A3C), RoundedCornerShape(20.dp))
                } else Modifier
            )
            .clickable { onEditClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Visual accent line/strip on the left of each task to represent its priority at a glance
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .matchParentSize()
                    .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                    .background(priorityColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            // Custom circular checkmark button
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .scale(if (task.isCompleted) checkScale else 1f)
                    .clip(CircleShape)
                    .background(checkBgColor)
                    .border(1.dp, checkBorderColor, CircleShape)
                    .clickable { onCompletedToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Selesai",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp).scale(checkScale)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text contents
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onBackground,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )

                if (task.description.isNotEmpty()) {
                    var expanded by remember { mutableStateOf(false) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                    ) {
                        if (expanded) {
                            FormattedResponseText(
                                text = task.description,
                                textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        } else {
                            Text(
                                text = task.description,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                maxLines = 1,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tags Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(catColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$catIcon $localizedCategory",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = catColor
                        )
                    }

                    // Priority Badge with subtle indicator dot
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(priorityColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(priorityColor, shape = CircleShape)
                        )
                        Text(
                            text = localizedPriority,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = priorityColor
                        )
                    }

                    // Time / Alarm Badge with active notification bell icon
                    val hasReminder = task.dueTime.isNotEmpty()
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (hasReminder && !task.isCompleted) {
                                    AppleTeal.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (hasReminder && !task.isCompleted) Icons.Default.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = "Reminder Active",
                            modifier = Modifier.size(12.dp),
                            tint = if (hasReminder && !task.isCompleted) AppleTeal else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                        Text(
                            text = task.dueTime,
                            fontSize = 11.sp,
                            color = if (hasReminder && !task.isCompleted) AppleTeal else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action delete button (Sleek Apple Red trash)
            IconButton(
                onClick = { onDeleteClick() },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Hapus Tugas",
                    tint = AppleRed.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isManualSort) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Geser untuk Mengatur Urutan",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    modifier = Modifier
                        .size(24.dp)
                        .padding(end = 4.dp)
                )
            }
        }
        } // Closing Box Scope
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteTaskRow(
    task: Task,
    onCompletedToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    lang: String,
    modifier: Modifier = Modifier,
    isManualSort: Boolean = false
) {
    val currentOnDeleteClick by rememberUpdatedState(onDeleteClick)
    val currentOnCompletedToggle by rememberUpdatedState(onCompletedToggle)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.EndToStart -> {
                    currentOnDeleteClick()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    currentOnCompletedToggle()
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = !isManualSort,
        enableDismissFromEndToStart = !isManualSort,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.EndToStart -> AppleRed
                    SwipeToDismissBoxValue.StartToEnd -> AppleGreen
                    else -> Color.Transparent
                },
                animationSpec = tween(150),
                label = "dismiss_bg_color"
            )
            val scale by animateFloatAsState(
                targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1.2f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
                label = "dismiss_icon_scale"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(color)
                    .padding(horizontal = 24.dp),
                contentAlignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selesai",
                        tint = Color.White,
                        modifier = Modifier.scale(scale)
                    )
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = Color.White,
                        modifier = Modifier.scale(scale)
                    )
                }
            }
        },
        content = {
            TaskCard(
                task = task,
                onCompletedToggle = onCompletedToggle,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                lang = lang,
                modifier = Modifier,
                isManualSort = isManualSort
            )
        },
        modifier = modifier
    )
}

@Composable
fun AppleEmptyState(
    lang: String,
    onCreateTaskClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = com.example.util.Localization.getString("empty_tasks_title", lang),
    subtitle: String = com.example.util.Localization.getString("empty_tasks_subtitle", lang),
    showCta: Boolean = true,
    ctaText: String = com.example.util.Localization.getString("empty_tasks_cta", lang),
    ctaIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Add
) {
    // Elegant pulsing and floating animation for the Apple visual theme
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("apple_empty_state_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Apple-style glowing native custom illustration
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .offset(y = floatAnim.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer glowing circle
                Box(
                    modifier = Modifier
                        .size(120.dp * pulseScale)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Inner soft-blurred background card
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.05f)
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Polished centered physical checklist checkmark disc
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color.White, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Small elegant sparkles around the main checkmark
                Text(
                    text = "✨",
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 10.dp, y = 10.dp)
                        .scale(pulseScale)
                )

                Text(
                    text = "🌱",
                    fontSize = 16.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-10).dp, y = (-6).dp)
                        .scale(2f - pulseScale)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Friendly headings and prompt
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            if (showCta) {
                Spacer(modifier = Modifier.height(24.dp))

                // Apple-style Pill CTA button
                Button(
                    onClick = onCreateTaskClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 1.dp,
                        pressedElevation = 3.dp
                    ),
                    modifier = Modifier.testTag("empty_state_add_task_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = ctaIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = ctaText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayNavigationBar(
    selectedDateLabel: String,
    onPrevDayClick: () -> Unit,
    onNextDayClick: () -> Unit,
    onPickDateClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("day_navigation_bar"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Chevron button
            IconButton(
                onClick = onPrevDayClick,
                modifier = Modifier.testTag("prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Hari Sebelumnya",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Central Date Label
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onPickDateClick() }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedDateLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
            }

            // Right Chevron button
            IconButton(
                onClick = onNextDayClick,
                modifier = Modifier.testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Hari Berikutnya",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

private fun generateCsvContent(tasks: List<Task>, lang: String): String {
    val headers = when (lang) {
        "en" -> listOf("ID", "Title", "Description", "Category", "Priority", "Due Date", "Due Time", "Completed")
        "zh" -> listOf("编号", "标题", "描述", "分类", "优先级", "到期日期", "到期时间", "是否完成")
        "ko" -> listOf("ID", "제목", "설명", "카테고리", "우선순위", "마감 날짜", "마감 시간", "완료 여부")
        else -> listOf("ID", "Judul", "Deskripsi", "Kategori", "Prioritas", "Tenggat Tanggal", "Tenggat Waktu", "Selesai")
    }
    
    val csv = StringBuilder()
    csv.append(headers.joinToString(","))
    csv.append("\n")
    
    for (task in tasks) {
        val row = listOf(
            task.id.toString(),
            escapeCsvValue(task.title),
            escapeCsvValue(task.description),
            escapeCsvValue(task.category),
            escapeCsvValue(task.priority),
            escapeCsvValue(task.dueDate),
            escapeCsvValue(task.dueTime),
            if (task.isCompleted) "Yes" else "No"
        )
        csv.append(row.joinToString(","))
        csv.append("\n")
    }
    return csv.toString()
}

private fun escapeCsvValue(value: String): String {
    val escaped = value.replace("\"", "\"\"")
    return if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\"")) {
        "\"$escaped\""
    } else {
        escaped
    }
}

@Composable
private fun AppleQuickAddInput(
    lang: String,
    onAddTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = if (isDark) 0.dp else 2.dp,
                shape = RoundedCornerShape(26.dp),
                clip = false
            )
            .background(
                color = if (isDark) Color(0xFF1C1C1E) else Color.White,
                shape = RoundedCornerShape(26.dp)
            )
            .border(
                width = 1.dp,
                color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA),
                shape = RoundedCornerShape(26.dp)
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left decorative thin circle (Apple-inspired checkbox)
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    shape = CircleShape
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Center Input field
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (text.isEmpty()) {
                Text(
                    text = com.example.util.Localization.getString("quick_add_placeholder", lang),
                    fontSize = 14.sp,
                    color = if (isDark) Color.Gray else Color(0xFF8E8E93)
                )
            }
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_add_input_field"),
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (text.trim().isNotEmpty()) {
                            onAddTask(text.trim())
                            text = ""
                            focusManager.clearFocus()
                        }
                    }
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right Action Button (Animated Apple iMessage style Send/Add button)
        AnimatedVisibility(
            visible = text.trim().isNotEmpty(),
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            IconButton(
                onClick = {
                    if (text.trim().isNotEmpty()) {
                        onAddTask(text.trim())
                        text = ""
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("quick_add_submit_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Submit",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}




