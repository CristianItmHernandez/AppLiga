package com.hograna.liga.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.hograna.liga.core.settings.AppSettings

private val DarkColorScheme = darkColorScheme(
    primary = GreenNeon,
    onPrimary = Background,
    primaryContainer = GreenDark,
    onPrimaryContainer = TextPrimary,
    secondary = GoldAccent,
    onSecondary = Background,
    secondaryContainer = SurfaceVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldAccent,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = TextPrimary,
    outline = TextDisabled
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1B8A4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E7EB),
    onSecondaryContainer = Color(0xFF111827),
    tertiary = Color(0xFFB45309),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = Color(0xFF4B5563),
    error = ErrorRed,
    onError = Color.White,
    outline = Color(0xFF9CA3AF)
)

@Composable
fun HogRanaTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val scheme = if (settings.isDarkMode) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = typographyFor(settings.fontFamily),
        content = content
    )
}
