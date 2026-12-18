package com.flowtechai.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FlowColorPalette(
    val isDark: Boolean,
    val bgDeep: Color,
    val bgSurface: Color,
    val bgCard: Color,
    val bgCardHighlight: Color,
    val bgGradientTop: Color,
    val bgGradientMid: Color,
    val bgGradientBottom: Color,
    val cardBgStart: Color,
    val cardBgEnd: Color,
    val cardHighlightStart: Color,
    val cardHighlightEnd: Color,
    val accentBlue: Color,
    val accentIndigo: Color,
    val accentPurple: Color,
    val accentCyan: Color,
    val profitGreen: Color,
    val warningAmber: Color,
    val dangerRose: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val glassBorder: Color,
    val glassBorderBright: Color,
    val divider: Color,
    val track: Color,
    val onAccent: Color,
    val shadowColor: Color
)

val DarkFlowColors = FlowColorPalette(
    isDark = true,
    bgDeep = Color(0xFF070B19),
    bgSurface = Color(0xFF0F162D),
    bgCard = Color(0xFF151E3C),
    bgCardHighlight = Color(0xFF1E2952),
    bgGradientTop = Color(0xFF070B19),
    bgGradientMid = Color(0xFF0E1330),
    bgGradientBottom = Color(0xFF090D1F),
    cardBgStart = Color(0xB8141D3B),
    cardBgEnd = Color(0xB8111630),
    cardHighlightStart = Color(0xCC1E2654),
    cardHighlightEnd = Color(0xCC261B4D),
    accentBlue = Color(0xFF38BDF8),
    accentIndigo = Color(0xFF6366F1),
    accentPurple = Color(0xFFA855F7),
    accentCyan = Color(0xFF22D3EE),
    profitGreen = Color(0xFF10B981),
    warningAmber = Color(0xFFF59E0B),
    dangerRose = Color(0xFFF43F5E),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    glassBorder = Color(0x336366F1),
    glassBorderBright = Color(0x5538BDF8),
    divider = Color(0x14FFFFFF),
    track = Color(0x14FFFFFF),
    onAccent = Color(0xFF070B19),
    shadowColor = Color.Transparent
)

val LightFlowColors = FlowColorPalette(
    isDark = false,
    bgDeep = Color(0xFFF1F5F9),
    bgSurface = Color(0xFFFFFFFF),
    bgCard = Color(0xFFE2E8F0),
    bgCardHighlight = Color(0xFFE0E7FF),
    bgGradientTop = Color(0xFFF8FAFC),
    bgGradientMid = Color(0xFFEEF2FF),
    bgGradientBottom = Color(0xFFF1F5F9),
    cardBgStart = Color(0xFAFFFFFF),
    cardBgEnd = Color(0xF5F8FAFC),
    cardHighlightStart = Color(0xFAEEF2FF),
    cardHighlightEnd = Color(0xFAF5F3FF),
    accentBlue = Color(0xFF0284C7),
    accentIndigo = Color(0xFF4F46E5),
    accentPurple = Color(0xFF9333EA),
    accentCyan = Color(0xFF0891B2),
    profitGreen = Color(0xFF059669),
    warningAmber = Color(0xFFD97706),
    dangerRose = Color(0xFFE11D48),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    glassBorder = Color(0x284F46E5),
    glassBorderBright = Color(0x660284C7),
    divider = Color(0x140F172A),
    track = Color(0x140F172A),
    onAccent = Color(0xFFFFFFFF),
    shadowColor = Color(0x140F172A)
)

val LocalFlowColors = staticCompositionLocalOf { DarkFlowColors }

val BgDeep: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgDeep
val BgSurface: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgSurface
val BgCard: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgCard
val BgCardHighlight: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgCardHighlight

val AccentBlue: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.accentBlue
val AccentIndigo: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.accentIndigo
val AccentPurple: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.accentPurple
val AccentCyan: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.accentCyan

val ProfitGreen: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.profitGreen
val WarningAmber: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.warningAmber
val DangerRose: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.dangerRose

val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.textPrimary
val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.textSecondary
val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.textMuted

val GlassBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.glassBorder
val GlassBorderBright: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.glassBorderBright

val FlowDivider: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.divider
val FlowTrack: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.track
val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.onAccent
val IsDarkTheme: Boolean @Composable @ReadOnlyComposable get() = LocalFlowColors.current.isDark
