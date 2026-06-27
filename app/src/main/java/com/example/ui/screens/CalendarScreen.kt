package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.NumberFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

import com.example.util.Localization

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: MainViewModel,
    onNavigateToAddEdit: () -> Unit
) {
    val taskMarkings by viewModel.taskMarkings.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()

    // Force filtering to Kalender date
    LaunchedEffect(selectedDate) {
        viewModel.selectedFilter.value = "Kalender"
    }

    var currentCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    val monthYearFormat = remember(lang) { SimpleDateFormat("MMMM yyyy", Localization.getLocale(lang)) }

    // Calendar Calculations
    val daysInMonth = currentCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = remember(currentCalendar) {
        val cal = currentCalendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        // Adjust start of week (Sunday is 1, Monday is 2, etc.)
        // We want Monday as index 0, Tuesday as 1, ... Sunday as 6
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 6 else dow - 2
    }

    val daysList = remember(currentCalendar, daysInMonth, firstDayOfWeek) {
        val list = mutableListOf<CalendarDate?>()
        // Padding for empty start of month
        repeat(firstDayOfWeek) {
            list.add(null)
        }
        // Days of month
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (i in 1..daysInMonth) {
            val cal = currentCalendar.clone() as Calendar
            cal.set(Calendar.DAY_OF_MONTH, i)
            val dateStr = sdf.format(cal.time)
            list.add(CalendarDate(day = i, dateString = dateStr))
        }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = Localization.getString("calendar_title", lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Calendar Header (Month Switcher)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newCal = currentCalendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, -1)
                            currentCalendar = newCal
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Default.KeyboardArrowLeft, contentDescription = Localization.getString("prev_month", lang))
                    }

                    Text(
                        text = monthYearFormat.format(currentCalendar.time),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    IconButton(
                        onClick = {
                            val newCal = currentCalendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, 1)
                            currentCalendar = newCal
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Default.KeyboardArrowRight, contentDescription = Localization.getString("next_month", lang))
                    }
                }
            }

            // 2. Weekdays Header
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    val weekdays = when (lang) {
                        "en" -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
                        "ko" -> listOf("월", "화", "수", "목", "금", "토", "일")
                        else -> listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                    }
                    weekdays.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            // 3. Calendar Grid (Sleek Apple layout)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    AnimatedContent(
                        targetState = daysList,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)).togetherWith(fadeOut(animationSpec = tween(180)))
                        },
                        label = "calendar_grid_transition"
                    ) { currentDays ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            // Chunk the days into weeks of 7
                            val weeks = currentDays.chunked(7)
                            weeks.forEach { week ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    week.forEach { item ->
                                        if (item != null) {
                                            val isSelected = item.dateString == selectedDate
                                            val hasTasks = taskMarkings.containsKey(item.dateString) && taskMarkings[item.dateString]!!.isNotEmpty()

                                            val cellBgColor by animateColorAsState(
                                                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                animationSpec = tween(200),
                                                label = "calendar_cell_bg"
                                            )
                                            val cellContentColor by animateColorAsState(
                                                targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                                animationSpec = tween(200),
                                                label = "calendar_cell_content"
                                            )
                                            val cellScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.05f else 1f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                                label = "calendar_cell_scale"
                                            )

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .scale(cellScale)
                                                    .clip(CircleShape)
                                                    .background(cellBgColor)
                                                    .clickable {
                                                        viewModel.selectedDate.value = item.dateString
                                                    },
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = item.day.toString(), fontFamily = NumberFontFamily,
                                                    color = cellContentColor,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 14.sp
                                                )

                                                if (hasTasks) {
                                                    // Task indicator dot
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                                                            )
                                                            .padding(top = 2.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Selected date Header and tasks count
            item {
                val formattedSelectedDate = remember(selectedDate, lang) {
                    try {
                        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)
                        SimpleDateFormat("EEEE, d MMMM yyyy", Localization.getLocale(lang)).format(parsed)
                    } catch (e: Exception) {
                        selectedDate
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = Localization.getString("calendar_agenda", lang),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = formattedSelectedDate,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "${filteredTasks.size} ${Localization.getString("tasks_unit", lang)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 5. Tasks on selected date
            if (filteredTasks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🍃", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Localization.getString("calendar_no_tasks", lang),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            items(filteredTasks, key = { it.id }) { task ->
                SwipeToDeleteTaskRow(
                    task = task,
                    onCompletedToggle = { viewModel.toggleTaskCompleted(task) },
                    onEditClick = {
                        viewModel.startEditingTask(task)
                        onNavigateToAddEdit()
                    },
                    onDeleteClick = { viewModel.deleteTask(task) },
                    lang = lang,
                    modifier = Modifier.animateItem()
                )
            }

            // Scroll spacer
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

data class CalendarDate(
    val day: Int,
    val dateString: String
)
