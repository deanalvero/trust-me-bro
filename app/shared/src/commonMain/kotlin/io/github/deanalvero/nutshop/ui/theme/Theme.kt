package io.github.deanalvero.nutshop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF7A4A1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC2),
    secondary = Color(0xFF6B5D3F),
    background = Color(0xFFFFF8F2),
    surface = Color(0xFFFFF8F2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF2B98A),
    onPrimary = Color(0xFF4A2800),
    primaryContainer = Color(0xFF603A12),
    secondary = Color(0xFFD7C4A0),
    background = Color(0xFF1C1611),
    surface = Color(0xFF1C1611)
)

@Composable
fun NutshopTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
