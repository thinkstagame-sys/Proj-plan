package com.projecthub.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF3F51D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E6FF),
    onPrimaryContainer = Color(0xFF0B1470),
    secondary = Color(0xFF12A594),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3F4EE),
    onSecondaryContainer = Color(0xFF00382F),
    tertiary = Color(0xFF7B4DDB),
    background = Color(0xFFF4F6FC),
    onBackground = Color(0xFF1A1C25),
    surface = Color.White,
    onSurface = Color(0xFF1A1C25),
    surfaceVariant = Color(0xFFE3E6F3),
    onSurfaceVariant = Color(0xFF454859)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA5AEFF),
    onPrimary = Color(0xFF0B1470),
    primaryContainer = Color(0xFF26307F),
    onPrimaryContainer = Color(0xFFDFE2FF),
    secondary = Color(0xFF5FD8C6),
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF0F4F46),
    onSecondaryContainer = Color(0xFFCFF5EE),
    tertiary = Color(0xFFCDB5FF),
    background = Color(0xFF11131B),
    onBackground = Color(0xFFE3E4EE),
    surface = Color(0xFF1B1E2A),
    onSurface = Color(0xFFE3E4EE),
    surfaceVariant = Color(0xFF33374A),
    onSurfaceVariant = Color(0xFFC5C8DB)
)

@Composable
fun ProjectHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}
