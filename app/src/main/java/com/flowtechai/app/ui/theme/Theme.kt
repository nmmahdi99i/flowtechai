package com.flowtechai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

private val FlowtechDarkColorScheme = darkColorScheme(
    primary = DarkFlowColors.accentBlue,
    secondary = DarkFlowColors.accentPurple,
    tertiary = DarkFlowColors.accentIndigo,
    background = DarkFlowColors.bgDeep,
    surface = DarkFlowColors.bgSurface,
    surfaceVariant = DarkFlowColors.bgCard,
    onPrimary = DarkFlowColors.bgDeep,
    onSecondary = DarkFlowColors.textPrimary,
    onBackground = DarkFlowColors.textPrimary,
    onSurface = DarkFlowColors.textPrimary,
    onSurfaceVariant = DarkFlowColors.textSecondary,
    error = DarkFlowColors.dangerRose
)

private val FlowtechLightColorScheme = lightColorScheme(
    primary = LightFlowColors.accentBlue,
    secondary = LightFlowColors.accentPurple,
    tertiary = LightFlowColors.accentIndigo,
    background = LightFlowColors.bgDeep,
    surface = LightFlowColors.bgSurface,
    surfaceVariant = LightFlowColors.bgCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LightFlowColors.textPrimary,
    onSurface = LightFlowColors.textPrimary,
    onSurfaceVariant = LightFlowColors.textSecondary,
    error = LightFlowColors.dangerRose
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
    val typography = buildFlowtechTypography(flowColors)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFlowColors provides flowColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
