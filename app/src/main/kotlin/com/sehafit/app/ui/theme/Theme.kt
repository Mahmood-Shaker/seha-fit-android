package com.sehafit.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sehafit.app.model.AppThemePreset
import com.sehafit.app.model.ThemeAppearanceMode

private fun emeraldLight() = lightColorScheme(
    primary = Color(0xFF0E7C66),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F3DF),
    onPrimaryContainer = Color(0xFF002119),
    secondary = Color(0xFF4A635D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8E0),
    onSecondaryContainer = Color(0xFF06201A),
    tertiary = Color(0xFFE07A22),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC2),
    onTertiaryContainer = Color(0xFF2D1600),
    background = Color(0xFFF4FAF8),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE3EFEA)
)

private fun emeraldDark() = darkColorScheme(
    primary = Color(0xFF6CD9BC),
    onPrimary = Color(0xFF00382C),
    primaryContainer = Color(0xFF005141),
    onPrimaryContainer = Color(0xFFA7F3DF),
    secondary = Color(0xFFB1CCC4),
    onSecondary = Color(0xFF1C352F),
    secondaryContainer = Color(0xFF334B45),
    onSecondaryContainer = Color(0xFFCDE8E0),
    tertiary = Color(0xFFFFB77C),
    onTertiary = Color(0xFF4B2700),
    tertiaryContainer = Color(0xFF6B3A00),
    onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF0E1513),
    surface = Color(0xFF161F1C),
    surfaceVariant = Color(0xFF212E2A)
)

private fun oceanLight() = lightColorScheme(
    primary = Color(0xFF0B63B8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E8FF),
    onPrimaryContainer = Color(0xFF001D38),
    secondary = Color(0xFF48607A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E4F7),
    onSecondaryContainer = Color(0xFF0B1E31),
    tertiary = Color(0xFF0E8A8A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC4F1F1),
    onTertiaryContainer = Color(0xFF002020),
    background = Color(0xFFF4F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE2ECF6)
)

private fun oceanDark() = darkColorScheme(
    primary = Color(0xFF82C5FF),
    onPrimary = Color(0xFF00325B),
    primaryContainer = Color(0xFF004982),
    onPrimaryContainer = Color(0xFFD1E8FF),
    secondary = Color(0xFFB7C9E0),
    onSecondary = Color(0xFF203347),
    secondaryContainer = Color(0xFF34495E),
    onSecondaryContainer = Color(0xFFD5E4F7),
    tertiary = Color(0xFF7BE0E0),
    onTertiary = Color(0xFF003737),
    tertiaryContainer = Color(0xFF004F4F),
    onTertiaryContainer = Color(0xFFC4F1F1),
    background = Color(0xFF0C1219),
    surface = Color(0xFF131C26),
    surfaceVariant = Color(0xFF1E2B38)
)

private fun sunsetLight() = lightColorScheme(
    primary = Color(0xFFD9531E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCD),
    onPrimaryContainer = Color(0xFF3B1000),
    secondary = Color(0xFF77574B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBCE),
    onSecondaryContainer = Color(0xFF2C160D),
    tertiary = Color(0xFFB7791F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE7B8),
    onTertiaryContainer = Color(0xFF2B1900),
    background = Color(0xFFFFF8F5),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF6E6DF)
)

private fun sunsetDark() = darkColorScheme(
    primary = Color(0xFFFFB599),
    onPrimary = Color(0xFF5D1D00),
    primaryContainer = Color(0xFF852D06),
    onPrimaryContainer = Color(0xFFFFDBCD),
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A20),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = Color(0xFFF5C86B),
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = Color(0xFF604100),
    onTertiaryContainer = Color(0xFFFFE7B8),
    background = Color(0xFF18110E),
    surface = Color(0xFF231915),
    surfaceVariant = Color(0xFF332520)
)

private fun royalLight() = lightColorScheme(
    primary = Color(0xFF6741D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8DEFF),
    onPrimaryContainer = Color(0xFF21005E),
    secondary = Color(0xFF605A73),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6DFF9),
    onSecondaryContainer = Color(0xFF1C182D),
    tertiary = Color(0xFFC22578),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E8),
    onTertiaryContainer = Color(0xFF3B0020),
    background = Color(0xFFF8F6FD),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECE6F7)
)

private fun royalDark() = darkColorScheme(
    primary = Color(0xFFCBB9FF),
    onPrimary = Color(0xFF370E91),
    primaryContainer = Color(0xFF4E27B5),
    onPrimaryContainer = Color(0xFFE8DEFF),
    secondary = Color(0xFFCAC2DC),
    onSecondary = Color(0xFF322D43),
    secondaryContainer = Color(0xFF48435B),
    onSecondaryContainer = Color(0xFFE6DFF9),
    tertiary = Color(0xFFFFAED0),
    onTertiary = Color(0xFF600637),
    tertiaryContainer = Color(0xFF831850),
    onTertiaryContainer = Color(0xFFFFD8E8),
    background = Color(0xFF12101A),
    surface = Color(0xFF1B1826),
    surfaceVariant = Color(0xFF292438)
)

private fun roseLight() = lightColorScheme(
    primary = Color(0xFFC2255C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E3),
    onPrimaryContainer = Color(0xFF3E001A),
    secondary = Color(0xFF74565F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E3),
    onSecondaryContainer = Color(0xFF2B151D),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE5BD),
    onTertiaryContainer = Color(0xFF2D1600),
    background = Color(0xFFFFF7F9),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF6E3E8)
)

private fun roseDark() = darkColorScheme(
    primary = Color(0xFFFFB0C8),
    onPrimary = Color(0xFF65002B),
    primaryContainer = Color(0xFF8E0F40),
    onPrimaryContainer = Color(0xFFFFD9E3),
    secondary = Color(0xFFE2BDC7),
    onSecondary = Color(0xFF422932),
    secondaryContainer = Color(0xFF5A3F48),
    onSecondaryContainer = Color(0xFFFFD9E3),
    tertiary = Color(0xFFFFC170),
    onTertiary = Color(0xFF492900),
    tertiaryContainer = Color(0xFF683C00),
    onTertiaryContainer = Color(0xFFFFE5BD),
    background = Color(0xFF191114),
    surface = Color(0xFF24191D),
    surfaceVariant = Color(0xFF34242A)
)

fun resolveColorScheme(preset: AppThemePreset, darkTheme: Boolean): ColorScheme = when (preset) {
    AppThemePreset.EMERALD -> if (darkTheme) emeraldDark() else emeraldLight()
    AppThemePreset.OCEAN -> if (darkTheme) oceanDark() else oceanLight()
    AppThemePreset.SUNSET -> if (darkTheme) sunsetDark() else sunsetLight()
    AppThemePreset.ROYAL -> if (darkTheme) royalDark() else royalLight()
    AppThemePreset.ROSE -> if (darkTheme) roseDark() else roseLight()
}

@Composable
fun SehaFitTheme(
    themePreset: AppThemePreset = AppThemePreset.EMERALD,
    appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (appearanceMode) {
        ThemeAppearanceMode.SYSTEM -> isSystemInDarkTheme()
        ThemeAppearanceMode.LIGHT -> false
        ThemeAppearanceMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = resolveColorScheme(themePreset, isDark),
        typography = Typography,
        content = content
    )
}
