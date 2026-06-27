package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleTeal
import com.example.ui.theme.NumberFontFamily
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

import com.example.util.Localization

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: MainViewModel) {
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()

    // 1. Overall Task Counters
    val totalTasks = allTasks.size
    val completedTasks = allTasks.count { it.isCompleted }
    val remainingTasks = totalTasks - completedTasks
    val completionRate = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat()) * 100f else 0f

    // 2. Weekly Data Calculation (Last 7 days)
    val weeklyData = remember(allTasks, lang) {
        val list = mutableListOf<DayProgress>()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val labelFormat = SimpleDateFormat("EEE", Localization.getLocale(lang))
        val cal = Calendar.getInstance()

        // Loop last 7 days backwards, then reverse to order oldest -> newest
        val temp = mutableListOf<DayProgress>()
        for (i in 0..6) {
            val dateStr = sdf.format(cal.time)
            val dayLabel = labelFormat.format(cal.time)
            val dayTasks = allTasks.filter { it.dueDate == dateStr }
            temp.add(DayProgress(dayLabel, dayTasks.count { it.isCompleted }, dayTasks.size))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        temp.reverse()
        temp
    }

    // 3. Monthly Data Calculation (4 weeks)
    val monthlyData = remember(allTasks, lang) {
        val list = mutableListOf<WeekProgress>()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (w in 3 downTo 0) {
            val weekCalStart = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -(w * 7 + 6)) }
            val weekCalEnd = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -(w * 7)) }
            val startStr = sdf.format(weekCalStart.time)
            val endStr = sdf.format(weekCalEnd.time)

            val weekTasks = allTasks.filter { it.dueDate in startStr..endStr }
            val label = "${Localization.getString("stats_week_label_prefix", lang)} ${4 - w}"
            list.add(WeekProgress(label, weekTasks.count { it.isCompleted }, weekTasks.size))
        }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = Localization.getString("stats_screen_title", lang),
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Sleek summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = Localization.getString("stats_total_tasks", lang),
                    value = totalTasks.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = Localization.getString("stats_completed", lang),
                    value = completedTasks.toString(),
                    color = AppleGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = Localization.getString("stats_remaining", lang),
                    value = remainingTasks.toString(),
                    color = AppleTeal,
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. Completion rate card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(24.dp)),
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
                    // Left circle
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { completionRate / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = AppleGreen,
                            strokeWidth = 8.dp,
                            trackColor = AppleGreen.copy(alpha = 0.15f),
                        )
                        Text(
                            text = "${completionRate.toInt()}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column {
                        Text(
                            text = Localization.getString("stats_completion_rate", lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = Localization.getString("stats_completion_rate_desc", lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // 3. Weekly Bar Chart
            ChartSection(
                title = Localization.getString("stats_weekly_chart_title", lang),
                subtitle = Localization.getString("stats_weekly_chart_desc", lang),
                chartData = weeklyData.map { ChartBarItem(label = it.label, completed = it.completed, total = it.total) }
            )

            // 4. Monthly Bar Chart
            ChartSection(
                title = Localization.getString("stats_monthly_chart_title", lang),
                subtitle = Localization.getString("stats_monthly_chart_desc", lang),
                chartData = monthlyData.map { ChartBarItem(label = it.label, completed = it.completed, total = it.total) }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.shadow(1.dp, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                fontFamily = NumberFontFamily,
                color = color
            )
        }
    }
}

@Composable
fun ChartSection(
    title: String,
    subtitle: String,
    chartData: List<ChartBarItem>
) {
    var startAnim by remember { mutableStateOf(false) }
    val progressAnim by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "chart_bars_rise"
    )

    LaunchedEffect(Unit) {
        startAnim = true
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            val primaryColor = MaterialTheme.colorScheme.primary
            // Custom Elegant Canvas Bar Chart drawing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val barCount = chartData.size
                    val spacing = 24.dp.toPx()
                    val totalSpacing = spacing * (barCount - 1)
                    val barWidth = (width - totalSpacing) / barCount

                    val maxVal = (chartData.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)

                    chartData.forEachIndexed { idx, item ->
                        val left = idx * (barWidth + spacing)
                        val right = left + barWidth

                        // Draw background full bar representing total
                        val totalHeight = if (item.total > 0) (item.total.toFloat() / maxVal) * height * progressAnim else 0f
                        if (totalHeight > 0f) {
                            drawRoundRect(
                                color = Color.Gray.copy(alpha = 0.1f),
                                topLeft = Offset(left, height - totalHeight),
                                size = Size(barWidth, totalHeight),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }

                        // Draw foreground active bar representing completed
                        val completedHeight = if (item.completed > 0) (item.completed.toFloat() / maxVal) * height * progressAnim else 0f
                        if (completedHeight > 0f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(primaryColor, AppleGreen)
                                ),
                                topLeft = Offset(left, height - completedHeight),
                                size = Size(barWidth, completedHeight),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // X-Axis labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                chartData.forEach { item ->
                    Text(
                        text = item.label,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

// Intermediary Data holders
data class DayProgress(val label: String, val completed: Int, val total: Int)
data class WeekProgress(val label: String, val completed: Int, val total: Int)
data class ChartBarItem(val label: String, val completed: Int, val total: Int)
