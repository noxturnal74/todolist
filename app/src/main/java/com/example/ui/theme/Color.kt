package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Mode Apple Theme
val LightPrimary = Color(0xFF007AFF)       // Apple Blue
val LightBackground = Color(0xFFF5F5F7)    // Apple Light Gray Background
val LightSurface = Color(0xFFFFFFFF)       // White Card
val LightOnBackground = Color(0xFF1C1C1E)  // iOS Dark Text
val LightOnSurface = Color(0xFF1C1C1E)     // iOS Dark Text

// Dark Mode Apple Theme
val DarkPrimary = Color(0xFF0A84FF)        // Apple Dark Blue Accent
val DarkBackground = Color(0xFF1C1C1E)     // iOS System Background Black
val DarkSurface = Color(0xFF2C2C2E)        // iOS Secondary System Grouped Background
val DarkOnBackground = Color(0xFFF5F5F7)   // Soft White Text
val DarkOnSurface = Color(0xFFFFFFFF)      // Pure White Text

// Other custom UI colors
val AppleGreen = Color(0xFF34C759)
val AppleOrange = Color(0xFFFF9500)
val AppleRed = Color(0xFFFF3B30)
val ApplePurple = Color(0xFFAF52DE)
val AppleYellow = Color(0xFFFFCC00)
val AppleTeal = Color(0xFF30B0C7)

val PriorityHigh = Color(0xFFFF3B30)
val PriorityMedium = Color(0xFFFF9500)
val PriorityLow = Color(0xFF34C759)

enum class AppleAccent(
    val key: String,
    val lightColor: Color,
    val darkColor: Color,
    val labelKey: String
) {
    BLUE("blue", Color(0xFF007AFF), Color(0xFF0A84FF), "accent_blue"),
    PURPLE("purple", Color(0xFF9856E2), Color(0xFFBF5AF2), "accent_purple"),
    TEAL("teal", Color(0xFF00C7BE), Color(0xFF30B0C7), "accent_teal"),
    GREEN("green", Color(0xFF34C759), Color(0xFF30D158), "accent_green"),
    ORANGE("orange", Color(0xFFFF9500), Color(0xFFFF9F0A), "accent_orange"),
    RED("red", Color(0xFFFF3B30), Color(0xFFFF453A), "accent_red"),
    PINK("pink", Color(0xFFFF2D55), Color(0xFFFF375F), "accent_pink");

    companion object {
        fun fromKey(key: String): AppleAccent {
            return values().find { it.key == key } ?: BLUE
        }
    }
}
