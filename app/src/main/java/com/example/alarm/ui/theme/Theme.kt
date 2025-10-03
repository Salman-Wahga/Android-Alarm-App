package com.example.alarm.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Gradient-inspired Aurora theme for a beautiful glassmorphic UI
private val GradientLightColors = lightColorScheme(
    primary = Color(0xFF7E5EFF),          // Start of gradient (violet)
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA685FF), // Gradient mid (purple)
    secondary = Color(0xFF4FD8E8),        // End of gradient (teal)
    onSecondary = Color(0xFF22223B),
    background = Color(0xFFF5F8FF),       // Ultra-light base
    onBackground = Color(0xFF23223B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF23223B),
    error = Color(0xFFFF647C),
    onError = Color.White,
    outline = Color(0xFFD6D9F5)
)

private val GradientDarkColors = darkColorScheme(
    primary = Color(0xFF70EBFD),          // Start of gradient (magenta)
    onPrimary = Color(0xFF18182A),
    primaryContainer = Color(0xFF9136FF), // Gradient mid (deep purple)
    secondary = Color(0xFF57E0CE),        // End of gradient (aqua)
    onSecondary = Color(0xFFEAFBFF),
    background = Color(0xFF18182A),
    onBackground = Color(0xFFEAEAFF),
    surface = Color(0xFF22223B).copy(alpha = 0.92f),
    onSurface = Color(0xFFEAEAFF),
    error = Color(0xFFFF647C),
    onError = Color(0xFF18182A),
    outline = Color(0xFF51427A)
)

@Composable
fun AlarmTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) GradientDarkColors else GradientLightColors
    MaterialTheme(colorScheme = colors, content = content)
}