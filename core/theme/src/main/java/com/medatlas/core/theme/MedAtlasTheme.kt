package com.medatlas.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0D6E6E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB8F1E6),
    onPrimaryContainer = Color(0xFF00201D),
    secondary = Color(0xFF2E8B8B),
    onSecondary = Color.White,
    tertiary = Color(0xFF2ECC9A),
    onTertiary = Color.White,
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE7ECEF),
    onSurfaceVariant = Color(0xFF566065),
    outline = Color(0xFFB7C1C5),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4ECDC4),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFB8F1E6),
    secondary = Color(0xFF4FC3C3),
    tertiary = Color(0xFF2ECC9A),
    background = Color(0xFF0F1416),
    onBackground = Color(0xFFE1E3E5),
    surface = Color(0xFF1A2023),
    onSurface = Color(0xFFE1E3E5),
    surfaceVariant = Color(0xFF2A3236),
    onSurfaceVariant = Color(0xFFBFC8CC),
    outline = Color(0xFF5A6469),
)

@Composable
fun MedAtlasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
