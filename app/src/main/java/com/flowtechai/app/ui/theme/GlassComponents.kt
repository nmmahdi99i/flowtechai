package com.flowtechai.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val FlowBackgroundBrush: Brush
    @Composable
    @ReadOnlyComposable
    get() {
        val c = LocalFlowColors.current
        return Brush.verticalGradient(
            colors = listOf(c.bgGradientTop, c.bgGradientMid, c.bgGradientBottom)
        )
    }

val FlowAccentBrush: Brush
    @Composable
    @ReadOnlyComposable
    get() {
        val c = LocalFlowColors.current
        return Brush.horizontalGradient(
            colors = listOf(c.accentBlue, c.accentIndigo, c.accentPurple)
        )
    }

@Composable
fun FlowGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    highlight: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFlowColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (highlight) {
        Brush.linearGradient(colors = listOf(c.cardHighlightStart, c.cardHighlightEnd))
    } else {
        Brush.linearGradient(colors = listOf(c.cardBgStart, c.cardBgEnd))
    }

    val shadowModifier = if (!c.isDark) {
        Modifier.shadow(
            elevation = if (highlight) 4.dp else 2.dp,
            shape = shape,
            ambientColor = c.shadowColor,
            spotColor = c.shadowColor
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(shadowModifier)
            .clip(shape)
            .background(bgBrush)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (highlight) c.glassBorderBright else c.glassBorder
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}
