package com.example.nexus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun NexusTheme(
    content: @Composable () -> Unit
) {
    // Read from ThemeManager — recomposes when accent changes
    val accent = ThemeManager.currentAccent

    val dynamicScheme = lightColorScheme(
        primary = accent.primary,
        secondary = TextSecondary,
        tertiary = accent.tertiary,
        background = BackgroundLight,
        surface = SurfaceWhite,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onTertiary = Color.White,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
    )

    MaterialTheme(
        colorScheme = dynamicScheme,
        typography = Typography,
        content = content
    )
}