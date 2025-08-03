package com.example.mugmood.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF6F4E37),      // coffee brown
    onPrimary = Color.White,
    secondary = Color(0xFFE0C097),
    background = Color(0xFFFFF8F0),
    surface = Color.White,
    error = Color(0xFFB00020)
)

@Composable
fun MugMoodTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography(),
        shapes = Shapes(),
        content = content
    )
}
