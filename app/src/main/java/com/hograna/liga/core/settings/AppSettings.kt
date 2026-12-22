package com.hograna.liga.core.settings

enum class AppFontFamily(val displayName: String) {
    SANS_SERIF("Sans Serif"),
    SPORTS_CONDENSED("Deportiva"),
    SERIF("Clásica Serif"),
    MONOSPACE("Monospace")
}

data class AppSettings(
    val isDarkMode: Boolean = true,
    val fontFamily: AppFontFamily = AppFontFamily.SANS_SERIF,
    val matchPosterBackgroundUri: String? = null,
    val matchPosterPreset: String = "STADIUM"
)
