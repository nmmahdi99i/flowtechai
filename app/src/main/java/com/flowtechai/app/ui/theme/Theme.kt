package com.flowtechai.app.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

private val FlowtechDarkColorScheme = darkColorScheme(
    primary = DarkFlowColors.accentBlue,
    onPrimary = DarkFlowColors.onAccent,
    primaryContainer = DarkFlowColors.bgCardHighlight,
    onPrimaryContainer = DarkFlowColors.textPrimary,
    secondary = DarkFlowColors.accentPurple,
    onSecondary = DarkFlowColors.onGradient,
    secondaryContainer = DarkFlowColors.bgCard,
    onSecondaryContainer = DarkFlowColors.textPrimary,
    tertiary = DarkFlowColors.accentIndigo,
    onTertiary = DarkFlowColors.onGradient,
    background = DarkFlowColors.bgDeep,
    onBackground = DarkFlowColors.textPrimary,
    surface = DarkFlowColors.bgSurface,
    onSurface = DarkFlowColors.textPrimary,
    surfaceVariant = DarkFlowColors.bgCard,
    onSurfaceVariant = DarkFlowColors.textSecondary,
    surfaceContainerLowest = DarkFlowColors.bgDeep,
    surfaceContainerLow = DarkFlowColors.bgSurface,
    surfaceContainer = DarkFlowColors.bgSurface,
    surfaceContainerHigh = DarkFlowColors.bgCard,
    surfaceContainerHighest = DarkFlowColors.bgCardHighlight,
    outline = DarkFlowColors.glassBorderBright,
    outlineVariant = DarkFlowColors.glassBorder,
    inverseSurface = Color(0xFFF8FAFC),
    inverseOnSurface = Color(0xFF0F172A),
    scrim = Color(0xFF000000),
    error = DarkFlowColors.dangerRose,
    onError = DarkFlowColors.onGradient
)

private val FlowtechLightColorScheme = lightColorScheme(
    primary = LightFlowColors.accentBlue,
    onPrimary = LightFlowColors.onAccent,
    primaryContainer = LightFlowColors.bgCardHighlight,
    onPrimaryContainer = LightFlowColors.textPrimary,
    secondary = LightFlowColors.accentPurple,
    onSecondary = LightFlowColors.onGradient,
    secondaryContainer = LightFlowColors.bgCard,
    onSecondaryContainer = LightFlowColors.textPrimary,
    tertiary = LightFlowColors.accentIndigo,
    onTertiary = LightFlowColors.onGradient,
    background = LightFlowColors.bgDeep,
    onBackground = LightFlowColors.textPrimary,
    surface = LightFlowColors.bgSurface,
    onSurface = LightFlowColors.textPrimary,
    surfaceVariant = LightFlowColors.bgCard,
    onSurfaceVariant = LightFlowColors.textSecondary,
    surfaceContainerLowest = LightFlowColors.bgSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = LightFlowColors.bgSurface,
    surfaceContainerHigh = LightFlowColors.surfaceInset,
    surfaceContainerHighest = LightFlowColors.bgCard,
    outline = LightFlowColors.glassBorderBright,
    outlineVariant = LightFlowColors.glassBorder,
    inverseSurface = Color(0xFF0F172A),
    inverseOnSurface = Color(0xFFF8FAFC),
    scrim = Color(0xFF0F172A),
    error = LightFlowColors.dangerRose,
    onError = LightFlowColors.onGradient
)

val FlowFontFamily: FontFamily = FontFamily.SansSerif

private fun buildFlowtechTypography(colors: FlowColorPalette): Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FlowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        color = colors.textPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FlowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp,
        color = colors.textPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FlowFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = colors.textPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FlowFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = colors.textPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = FlowFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = colors.textSecondary
    )
)

@Composable
fun FlowtechaiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val flowColors = if (darkTheme) DarkFlowColors else LightFlowColors
    val colorScheme = if (darkTheme) FlowtechDarkColorScheme else FlowtechLightColorScheme
    val typography = remember(flowColors) { buildFlowtechTypography(flowColors) }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFlowColors provides flowColors,
        LocalIsDarkTheme provides darkTheme,
        LocalContentColor provides flowColors.textPrimary
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
