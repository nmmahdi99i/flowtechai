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
    val surfaceInset: Color,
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
    val onGradient: Color,
    val switchUncheckedTrack: Color,
    val switchUncheckedThumb: Color,
    val shadowColor: Color,
    val limitBadgeBg: Color,
    val limitBadgeBorder: Color,
    val limitBadgeText: Color,
    val retestBadgeBg: Color,
    val retestBadgeBorder: Color,
    val retestBadgeText: Color,
    val successChipBg: Color,
    val successChipBorder: Color,
    val successChipText: Color,
    val restBadgeBg: Color,
    val restBadgeBorder: Color,
    val restBadgeText: Color,
    val scoreSafeBg: Color,
    val scoreSafeBorder: Color,
    val scoreSafeText: Color,
    val scoreWarnBg: Color,
    val scoreWarnBorder: Color,
    val scoreWarnText: Color,
    val cooldownChipBg: Color,
    val cooldownChipBorder: Color,
    val cooldownChipText: Color,
    val snackbarBg: Color,
    val snackbarBorder: Color,
    val snackbarText: Color
)

val DarkFlowColors = FlowColorPalette(
    isDark = true,
    bgDeep = Color(0xFF070B19),
    bgSurface = Color(0xFF0F162D),
    bgCard = Color(0xFF151E3C),
    bgCardHighlight = Color(0xFF1E2952),
    surfaceInset = Color(0x99070B19),
    bgGradientTop = Color(0xFF070B19),
    bgGradientMid = Color(0xFF0E1330),
    bgGradientBottom = Color(0xFF090D1F),
    cardBgStart = Color(0xCC141D3B),
    cardBgEnd = Color(0xCC111630),
    cardHighlightStart = Color(0xD91E2654),
    cardHighlightEnd = Color(0xD9261B4D),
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
    divider = Color(0x1AFFFFFF),
    track = Color(0x1AFFFFFF),
    onAccent = Color(0xFF070B19),
    onGradient = Color(0xFFFFFFFF),
    switchUncheckedTrack = Color(0xFF1E293B),
    switchUncheckedThumb = Color(0xFF94A3B8),
    shadowColor = Color.Transparent,
    limitBadgeBg = Color(0x2EF59E0B),
    limitBadgeBorder = Color(0x70F59E0B),
    limitBadgeText = Color(0xFFFBBF24),
    retestBadgeBg = Color(0x2E22D3EE),
    retestBadgeBorder = Color(0x7522D3EE),
    retestBadgeText = Color(0xFF67E8F9),
    successChipBg = Color(0x2E10B981),
    successChipBorder = Color(0x6B10B981),
    successChipText = Color(0xFF34D399),
    restBadgeBg = Color(0x2E818CF8),
    restBadgeBorder = Color(0x80818CF8),
    restBadgeText = Color(0xFFC4B5FD),
    scoreSafeBg = Color(0x2410B981),
    scoreSafeBorder = Color(0x5510B981),
    scoreSafeText = Color(0xFF34D399),
    scoreWarnBg = Color(0x2EF97316),
    scoreWarnBorder = Color(0x75F97316),
    scoreWarnText = Color(0xFFFB923C),
    cooldownChipBg = Color(0x2638BDF8),
    cooldownChipBorder = Color(0x6638BDF8),
    cooldownChipText = Color(0xFF7DD3FC),
    snackbarBg = Color(0xFF1A2547),
    snackbarBorder = Color(0x7538BDF8),
    snackbarText = Color(0xFFF8FAFC)
)

val LightFlowColors = FlowColorPalette(
    isDark = false,
    bgDeep = Color(0xFFEAF0F7),
    bgSurface = Color(0xFFFFFFFF),
    bgCard = Color(0xFFDCE4EE),
    bgCardHighlight = Color(0xFFE0E7FF),
    surfaceInset = Color(0xFFF1F5F9),
    bgGradientTop = Color(0xFFF8FAFC),
    bgGradientMid = Color(0xFFEEF2FF),
    bgGradientBottom = Color(0xFFE2E8F0),
    cardBgStart = Color(0xFFFFFFFF),
    cardBgEnd = Color(0xFFF8FAFC),
    cardHighlightStart = Color(0xFFF3F6FF),
    cardHighlightEnd = Color(0xFFF5F3FF),
    accentBlue = Color(0xFF0284C7),
    accentIndigo = Color(0xFF4F46E5),
    accentPurple = Color(0xFF9333EA),
    accentCyan = Color(0xFF0E7490),
    profitGreen = Color(0xFF059669),
    warningAmber = Color(0xFFD97706),
    dangerRose = Color(0xFFE11D48),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF64748B),
    glassBorder = Color(0x384F46E5),
    glassBorderBright = Color(0x700284C7),
    divider = Color(0x1F0F172A),
    track = Color(0x1F0F172A),
    onAccent = Color(0xFFFFFFFF),
    onGradient = Color(0xFFFFFFFF),
    switchUncheckedTrack = Color(0xFFCBD5E1),
    switchUncheckedThumb = Color(0xFFFFFFFF),
    shadowColor = Color(0x1A0F172A),
    limitBadgeBg = Color(0xFFFEF3C7),
    limitBadgeBorder = Color(0xFFF59E0B),
    limitBadgeText = Color(0xFF92400E),
    retestBadgeBg = Color(0xFFCFFAFE),
    retestBadgeBorder = Color(0xFF06B6D4),
    retestBadgeText = Color(0xFF155E75),
    successChipBg = Color(0xFFD1FAE5),
    successChipBorder = Color(0xFF10B981),
    successChipText = Color(0xFF065F46),
    restBadgeBg = Color(0xFFEDE9FE),
    restBadgeBorder = Color(0xFF7C3AED),
    restBadgeText = Color(0xFF5B21B6),
    scoreSafeBg = Color(0xFFD1FAE5),
    scoreSafeBorder = Color(0xFF10B981),
    scoreSafeText = Color(0xFF065F46),
    scoreWarnBg = Color(0xFFFFEDD5),
    scoreWarnBorder = Color(0xFFEA580C),
    scoreWarnText = Color(0xFF9A3412),
    cooldownChipBg = Color(0xFFE0F2FE),
    cooldownChipBorder = Color(0xFF0284C7),
    cooldownChipText = Color(0xFF075985),
    snackbarBg = Color(0xFFFFFFFF),
    snackbarBorder = Color(0xFF94A3B8),
    snackbarText = Color(0xFF0F172A)
)

val LocalFlowColors = staticCompositionLocalOf { DarkFlowColors }
val LocalIsDarkTheme = staticCompositionLocalOf { true }

val BgDeep: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgDeep
val BgSurface: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgSurface
val BgCard: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgCard
val BgCardHighlight: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.bgCardHighlight
val SurfaceInset: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.surfaceInset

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
val OnGradient: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.onGradient
val SwitchUncheckedTrack: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.switchUncheckedTrack
val SwitchUncheckedThumb: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.switchUncheckedThumb
val IsDarkTheme: Boolean @Composable @ReadOnlyComposable get() = LocalIsDarkTheme.current

val LimitBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.limitBadgeBg
val LimitBadgeBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.limitBadgeBorder
val LimitBadgeText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.limitBadgeText

val RetestBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.retestBadgeBg
val RetestBadgeBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.retestBadgeBorder
val RetestBadgeText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.retestBadgeText

val SuccessChipBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.successChipBg
val SuccessChipBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.successChipBorder
val SuccessChipText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.successChipText

val RestBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.restBadgeBg
val RestBadgeBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.restBadgeBorder
val RestBadgeText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.restBadgeText

val ScoreSafeBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreSafeBg
val ScoreSafeBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreSafeBorder
val ScoreSafeText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreSafeText

val ScoreWarnBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreWarnBg
val ScoreWarnBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreWarnBorder
val ScoreWarnText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.scoreWarnText

val CooldownChipBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.cooldownChipBg
val CooldownChipBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.cooldownChipBorder
val CooldownChipText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.cooldownChipText

val SnackbarBg: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.snackbarBg
val SnackbarBorder: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.snackbarBorder
val SnackbarText: Color @Composable @ReadOnlyComposable get() = LocalFlowColors.current.snackbarText
