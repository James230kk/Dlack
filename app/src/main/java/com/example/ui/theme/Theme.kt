package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalDlackLanguage

private val DlackDarkColorScheme = darkColorScheme(
    primary = DarkDlackPalette.platinum,
    onPrimary = DarkDlackPalette.void,
    primaryContainer = DarkDlackPalette.indigoSoft,
    onPrimaryContainer = DarkDlackPalette.platinum,
    secondary = DarkDlackPalette.indigo,
    onSecondary = DarkDlackPalette.void,
    secondaryContainer = DarkDlackPalette.surfaceElevated,
    onSecondaryContainer = DarkDlackPalette.textPrimary,
    tertiary = DarkDlackPalette.gold,
    onTertiary = DarkDlackPalette.void,
    tertiaryContainer = DarkDlackPalette.goldSoft,
    onTertiaryContainer = DarkDlackPalette.gold,
    background = DarkDlackPalette.background,
    onBackground = DarkDlackPalette.textPrimary,
    surface = DarkDlackPalette.surface,
    onSurface = DarkDlackPalette.textPrimary,
    surfaceVariant = DarkDlackPalette.surfaceElevated,
    onSurfaceVariant = DarkDlackPalette.textSecondary,
    surfaceContainerLowest = DarkDlackPalette.void,
    surfaceContainerLow = DarkDlackPalette.background,
    surfaceContainer = DarkDlackPalette.surface,
    surfaceContainerHigh = DarkDlackPalette.surfaceElevated,
    surfaceContainerHighest = DarkDlackPalette.surfaceHigh,
    outline = DarkDlackPalette.outline,
    outlineVariant = DarkDlackPalette.outlineSoft,
    error = DarkDlackPalette.rose,
    onError = DarkDlackPalette.void,
)

private val DlackLightColorScheme = lightColorScheme(
    primary = LightDlackPalette.platinum,
    onPrimary = LightDlackPalette.void,
    primaryContainer = LightDlackPalette.indigoSoft,
    onPrimaryContainer = LightDlackPalette.platinum,
    secondary = LightDlackPalette.indigo,
    onSecondary = LightDlackPalette.void,
    secondaryContainer = LightDlackPalette.surfaceElevated,
    onSecondaryContainer = LightDlackPalette.textPrimary,
    tertiary = LightDlackPalette.gold,
    onTertiary = LightDlackPalette.void,
    tertiaryContainer = LightDlackPalette.goldSoft,
    onTertiaryContainer = LightDlackPalette.gold,
    background = LightDlackPalette.background,
    onBackground = LightDlackPalette.textPrimary,
    surface = LightDlackPalette.surface,
    onSurface = LightDlackPalette.textPrimary,
    surfaceVariant = LightDlackPalette.surfaceElevated,
    onSurfaceVariant = LightDlackPalette.textSecondary,
    surfaceContainerLowest = LightDlackPalette.void,
    surfaceContainerLow = LightDlackPalette.background,
    surfaceContainer = LightDlackPalette.surface,
    surfaceContainerHigh = LightDlackPalette.surfaceElevated,
    surfaceContainerHighest = LightDlackPalette.surfaceHigh,
    outline = LightDlackPalette.outline,
    outlineVariant = LightDlackPalette.outlineSoft,
    error = LightDlackPalette.rose,
    onError = LightDlackPalette.void,
)

private val DlackShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DlackTheme(
    darkTheme: Boolean = true,
    isEnglish: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkDlackPalette else LightDlackPalette
    val colorScheme = if (darkTheme) DlackDarkColorScheme else DlackLightColorScheme
    val layoutDirection = if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl
    val languageCode = if (isEnglish) "en" else "ar"
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalDlackLanguage provides languageCode,
        LocalDlackColors provides palette,
        LocalDlackDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DlackTypography,
            shapes = DlackShapes,
            content = content,
        )
    }
}
