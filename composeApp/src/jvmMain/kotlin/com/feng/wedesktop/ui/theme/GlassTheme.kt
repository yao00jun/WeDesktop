package com.feng.wedesktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GlassPrimary = Color(0xFF7B8CDE)
val GlassSecondary = Color(0xFF9B8FC0)
val GlassBackground = Color(0xFF0D0F1A)
val GlassSurface = Color(0xFF161828)
val GlassOnPrimary = Color.White
val GlassOnBackground = Color(0xFFE8EAFF)
val GlassOnSurface = Color(0xFFCDD0F0)

private val GlassDarkColorScheme = darkColorScheme(
    primary = GlassPrimary,
    secondary = GlassSecondary,
    background = GlassBackground,
    surface = GlassSurface,
    onPrimary = GlassOnPrimary,
    onBackground = GlassOnBackground,
    onSurface = GlassOnSurface,
    onSurfaceVariant = Color(0xFF9BA0C0),
    outline = Color(0xFF3A3F6B),
    primaryContainer = Color(0xFF2A2F5A),
    onPrimaryContainer = Color(0xFFBEC4FF),
    surfaceVariant = Color(0xFF1E2240),
    error = Color(0xFFFF6B8A),
    onError = Color.White,
)

@Composable
fun GlassAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassDarkColorScheme,
        content = content
    )
}
