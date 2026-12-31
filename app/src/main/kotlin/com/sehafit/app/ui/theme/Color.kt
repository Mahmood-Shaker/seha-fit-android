package com.sehafit.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.sehafit.app.model.AppThemePreset

// Semantic chart / macro accents
val ProteinColor = Color(0xFF0E7C66)
val CarbsColor = Color(0xFFE07A22)
val FatColor = Color(0xFF7B61FF)
val WaterColor = Color(0xFF0284C7)
val BurnColor = Color(0xFF16A34A)

data class ThemeSwatch(
    val primaryPreview: Color,
    val accentPreview: Color
)

fun AppThemePreset.previewSwatch(): ThemeSwatch = when (this) {
    AppThemePreset.EMERALD -> ThemeSwatch(Color(0xFF0E7C66), Color(0xFF34D399))
    AppThemePreset.OCEAN -> ThemeSwatch(Color(0xFF0B63B8), Color(0xFF38BDF8))
    AppThemePreset.SUNSET -> ThemeSwatch(Color(0xFFD9531E), Color(0xFFF59E0B))
    AppThemePreset.ROYAL -> ThemeSwatch(Color(0xFF6741D9), Color(0xFFA78BFA))
    AppThemePreset.ROSE -> ThemeSwatch(Color(0xFFC2255C), Color(0xFFFB7185))
}
