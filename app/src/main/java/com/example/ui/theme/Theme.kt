package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = DarkOnSurface,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    secondary = DarkPrimary,
    tertiary = AppleGreen
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = LightOnSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    secondary = LightPrimary,
    tertiary = AppleGreen
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: AppleAccent = AppleAccent.BLUE,
    content: @Composable () -> Unit
) {
    val primaryColor = if (darkTheme) accent.darkColor else accent.lightColor
    val colorScheme = if (darkTheme) {
        DarkColorScheme.copy(
            primary = primaryColor,
            secondary = primaryColor
        )
    } else {
        LightColorScheme.copy(
            primary = primaryColor,
            secondary = primaryColor
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
