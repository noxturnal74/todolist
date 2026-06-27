package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.*
import com.example.ui.screens.*
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val isDarkMode by mainViewModel.isDarkMode.collectAsStateWithLifecycle()
            val accentColor by mainViewModel.accentColor.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkMode, accent = accentColor) {
                val rootNavController = rememberNavController()

                NavHost(
                    navController = rootNavController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Splash Screen
                    composable("splash") {
                        SplashScreen(
                            onNavigateToHome = {
                                rootNavController.navigate("main_flow") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 2. Main Flow (Dashboard + Bottom Nav tabs)
                    composable("main_flow") {
                        MainFlowScreen(
                            viewModel = mainViewModel,
                            onNavigateToAddEdit = {
                                rootNavController.navigate("add_edit")
                            },
                            onNavigateToAiAssistant = {
                                rootNavController.navigate("ai_assistant")
                            }
                        )
                    }

                    // 3. Add/Edit Screen
                    composable("add_edit") {
                        AddEditTaskScreen(
                            viewModel = mainViewModel,
                            onNavigateBack = {
                                rootNavController.popBackStack()
                            }
                        )
                    }

                    // 4. AI Assistant Screen
                    composable("ai_assistant") {
                        AiAssistantScreen(
                            viewModel = mainViewModel,
                            onNavigateBack = {
                                rootNavController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainFlowScreen(
    viewModel: MainViewModel,
    onNavigateToAddEdit: () -> Unit,
    onNavigateToAiAssistant: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    val lang by viewModel.language.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .shadow(8.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                val tabs = listOf(
                    NavigationTabItem(
                        tab = MainTab.HOME,
                        label = com.example.util.Localization.getString("nav_home", lang),
                        selectedIcon = Icons.Filled.Home,
                        unselectedIcon = Icons.Outlined.Home,
                        tag = "tab_home"
                    ),
                    NavigationTabItem(
                        tab = MainTab.CALENDAR,
                        label = com.example.util.Localization.getString("nav_calendar", lang),
                        selectedIcon = Icons.Filled.CalendarMonth,
                        unselectedIcon = Icons.Outlined.CalendarMonth,
                        tag = "tab_calendar"
                    ),
                    NavigationTabItem(
                        tab = MainTab.STATISTICS,
                        label = com.example.util.Localization.getString("nav_statistics", lang),
                        selectedIcon = Icons.Filled.BarChart,
                        unselectedIcon = Icons.Outlined.BarChart,
                        tag = "tab_statistics"
                    ),
                    NavigationTabItem(
                        tab = MainTab.PROFILE,
                        label = com.example.util.Localization.getString("nav_profile", lang),
                        selectedIcon = Icons.Filled.Person,
                        unselectedIcon = Icons.Outlined.Person,
                        tag = "tab_profile"
                    )
                )

                tabs.forEach { item ->
                    val isSelected = selectedTab == item.tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = item.tab },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val targetIndex = targetState.ordinal
                    val initialIndex = initialState.ordinal
                    if (targetIndex > initialIndex) {
                        (slideInHorizontally { width -> (width * 0.15f).toInt() } + fadeIn(animationSpec = androidx.compose.animation.core.tween(300))).togetherWith(
                            slideOutHorizontally { width -> -(width * 0.15f).toInt() } + fadeOut(animationSpec = androidx.compose.animation.core.tween(250))
                        )
                    } else {
                        (slideInHorizontally { width -> -(width * 0.15f).toInt() } + fadeIn(animationSpec = androidx.compose.animation.core.tween(300))).togetherWith(
                            slideOutHorizontally { width -> (width * 0.15f).toInt() } + fadeOut(animationSpec = androidx.compose.animation.core.tween(250))
                        )
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "tab_transition",
                modifier = Modifier.fillMaxSize()
            ) { targetTab ->
                when (targetTab) {
                    MainTab.HOME -> {
                        HomeDashboardScreen(
                            viewModel = viewModel,
                            onNavigateToAddEdit = onNavigateToAddEdit,
                            onNavigateToAiAssistant = onNavigateToAiAssistant
                        )
                    }
                    MainTab.CALENDAR -> {
                        CalendarScreen(
                            viewModel = viewModel,
                            onNavigateToAddEdit = onNavigateToAddEdit
                        )
                    }
                    MainTab.STATISTICS -> {
                        StatisticsScreen(
                            viewModel = viewModel
                        )
                    }
                    MainTab.PROFILE -> {
                        ProfileScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

enum class MainTab {
    HOME, CALENDAR, STATISTICS, PROFILE
}

data class NavigationTabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)
