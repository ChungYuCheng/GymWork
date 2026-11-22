package com.gymwork.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0B1220)
val Surface1 = Color(0xFF141D2F)
val Surface2 = Color(0xFF1C2740)
val Accent = Color(0xFF4FC3F7)
val Good = Color(0xFF66BB6A)
val Warn = Color(0xFFFFB74D)

private val scheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF00121C),
    secondary = Good,
    tertiary = Warn,
    background = Bg,
    onBackground = Color(0xFFE6EAF2),
    surface = Surface1,
    onSurface = Color(0xFFE6EAF2),
    surfaceVariant = Surface2,
    onSurfaceVariant = Color(0xFFA9B4C8),
    surfaceContainer = Surface1,
    surfaceContainerHigh = Surface2,
    surfaceContainerHighest = Color(0xFF243150),
    outline = Color(0xFF3A4766),
)

@Composable
fun GymTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
