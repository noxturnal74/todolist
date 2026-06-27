package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.util.Localization
import com.example.R
import com.example.ui.theme.AppleTeal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SafeEaseOutBack = Easing { fraction ->
    if (fraction >= 0.99f) {
        1f
    } else {
        try {
            EaseOutBack.transform(fraction)
        } catch (e: IllegalArgumentException) {
            1f
        }
    }
}

@Composable
fun SplashScreen(onNavigateToHome: () -> Unit) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("sehari_hari_ku_prefs", Context.MODE_PRIVATE) }
    val currentLang = remember { sharedPrefs.getString("language", "id") ?: "id" }

    // Animation States
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.7f) }

    LaunchedEffect(Unit) {
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(1000, easing = SafeEaseOutBack)
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(1000, easing = SafeEaseOutBack)
            )
        }
        delay(2000)
        onNavigateToHome()
    }

    val isDark = isSystemInDarkTheme()
    val bgGradient = remember(isDark) {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF141416), Color(0xFF1C1C1E))
            } else {
                listOf(Color(0xFFFFFFFF), Color(0xFFF2F5F8))
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
        ) {
            Box(
                modifier = Modifier
                    .shadow(12.dp, CircleShape)
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("splash_logo"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.custom_app_logo),
                    contentDescription = "Logo Aplikasi",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "To Do",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = Localization.getString("splash_tagline", currentLang),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                letterSpacing = 0.2.sp
            )
        }
    }
}
