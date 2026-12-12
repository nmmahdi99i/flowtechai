package com.flowtechai.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val FlowBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF070B19),
        Color(0xFF0E1330),
        Color(0xFF090D1F)
    )
)

val FlowAccentBrush = Brush.horizontalGradient(
    colors = listOf(AccentBlue, AccentIndigo, AccentPurple)
)

@Composable
fun FlowGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    highlight: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (highlight) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xCC1E2654),
                Color(0xCC261B4D)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xB8141D3B),
                Color(0xB8111630)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (highlight) GlassBorderBright else GlassBorder
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}
