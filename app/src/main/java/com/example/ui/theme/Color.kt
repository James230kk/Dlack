package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DlackColorPalette(
    val void: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val outlineSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val platinum: Color,
    val indigo: Color,
    val indigoSoft: Color,
    val gold: Color,
    val goldSoft: Color,
    val rose: Color,
    val emerald: Color,
    val cyan: Color,
)

// Obsidian Void Dark Palette for Dlack
val DarkDlackPalette = DlackColorPalette(
    void = Color(0xFF050507),
    background = Color(0xFF07080B),
    surface = Color(0xFF0E1016),
    surfaceElevated = Color(0xFF151822),
    surfaceHigh = Color(0xFF1D2130),
    outline = Color(0xFF262B3B),
    outlineSoft = Color(0xFF191C26),
    textPrimary = Color(0xFFF5F6FA),
    textSecondary = Color(0xFFA2A8BC),
    textMuted = Color(0xFF666D82),
    platinum = Color(0xFFF0F2FF),
    indigo = Color(0xFF7B8CFF),
    indigoSoft = Color(0xFF232949),
    gold = Color(0xFFF5C86B),
    goldSoft = Color(0xFF332610),
    rose = Color(0xFFFF4D6D),
    emerald = Color(0xFF36D399),
    cyan = Color(0xFF38BDF8),
)

// Alabaster Light Palette for Dlack
val LightDlackPalette = DlackColorPalette(
    void = Color(0xFFFFFFFF),
    background = Color(0xFFF4F6FA),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFECEFF6),
    surfaceHigh = Color(0xFFE1E6F0),
    outline = Color(0xFFCFD6E4),
    outlineSoft = Color(0xFFE3E8F2),
    textPrimary = Color(0xFF10131C),
    textSecondary = Color(0xFF475066),
    textMuted = Color(0xFF6D768E),
    platinum = Color(0xFF111524),
    indigo = Color(0xFF4B5FE0),
    indigoSoft = Color(0xFFE2E6FF),
    gold = Color(0xFFB88414),
    goldSoft = Color(0xFFFFF3D6),
    rose = Color(0xFFE12D53),
    emerald = Color(0xFF0E9F6E),
    cyan = Color(0xFF0284C7),
)

val LocalDlackColors = staticCompositionLocalOf { DarkDlackPalette }
val LocalDlackDarkTheme = staticCompositionLocalOf { true }

// Theme-reactive tokens used across Dlack screens
val DlackVoid: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.void

val DlackBackground: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.background

val DlackSurface: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.surface

val DlackSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.surfaceElevated

val DlackSurfaceHigh: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.surfaceHigh

val DlackOutline: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.outline

val DlackOutlineSoft: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.outlineSoft

val DlackTextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.textPrimary

val DlackTextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.textSecondary

val DlackTextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.textMuted

val DlackPlatinum: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.platinum

val DlackIndigo: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.indigo

val DlackIndigoSoft: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.indigoSoft

val DlackGold: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.gold

val DlackGoldSoft: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.goldSoft

val DlackRose: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.rose

val DlackEmerald: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.emerald

val DlackCyan: Color
    @Composable @ReadOnlyComposable get() = LocalDlackColors.current.cyan

// Story/Post/Reel atmospheric palettes (indexed 0..7)
val DlackCardPalettes = listOf(
    listOf(Color(0xFF131628), Color(0xFF0A0B10)),
    listOf(Color(0xFF1D1530), Color(0xFF0B0A12)),
    listOf(Color(0xFF10242A), Color(0xFF080D11)),
    listOf(Color(0xFF2B1A16), Color(0xFF0D090A)),
    listOf(Color(0xFF17251E), Color(0xFF080E0B)),
    listOf(Color(0xFF252014), Color(0xFF0B0A08)),
    // Exclusive +Dlack Luxury Palettes (6..7)
    listOf(Color(0xFF473514), Color(0xFF140F07)),
    listOf(Color(0xFF2D2246), Color(0xFF0D0E18)),
)

val DlackRingBrushColors = listOf(
    Color(0xFF7B8CFF),
    Color(0xFF38BDF8),
    Color(0xFFF0F2FF),
)
