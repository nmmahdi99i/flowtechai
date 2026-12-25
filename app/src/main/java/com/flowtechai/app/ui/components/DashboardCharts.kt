package com.flowtechai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowtechai.app.domain.DailyTrendPoint
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentIndigo
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgCard
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar

/**
 * نمودار خطی-مساحتی روند درآمد روزانه در ۱۴ روز اخیر (بدون کتابخانه جانبی)
 */
@Composable
fun DailyTrendLineChart(
    points: List<DailyTrendPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val maxValue = (points.maxOfOrNull { it.totalIncome } ?: 0L).coerceAtLeast(1L)
    val hasData = points.any { it.totalIncome > 0L }
    val gridColor = FlowDivider
    val accentBlue = AccentBlue
    val accentIndigo = AccentIndigo
    val accentPurple = AccentPurple

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "روند درآمد روزانه (۱۴ روز اخیر)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = if (hasData) "سقف: ${JalaliCalendar.formatToman(maxValue)}" else "بدون داده",
                style = MaterialTheme.typography.labelMedium,
                color = AccentBlue
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 14.dp.toPx()
            val padBottom = 10.dp.toPx()
            val usableH = (h - padTop - padBottom).coerceAtLeast(10f)

            // خطوط راهنمای افقی ملایم
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = padTop + (usableH * i / gridSteps)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val stepX = if (points.size > 1) w / (points.size - 1) else w
            val coords = points.mapIndexed { idx, pt ->
                val x = idx * stepX
                val ratio = if (hasData) (pt.totalIncome.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f) else 0f
                val y = padTop + usableH * (1f - ratio)
                Offset(x, y)
            }

            val firstCoord = coords.firstOrNull() ?: return@Canvas
            val lastCoord = coords.lastOrNull() ?: return@Canvas

            // مسیر منحنی نرم (Cubic Bezier)
            val linePath = Path().apply {
                moveTo(firstCoord.x, firstCoord.y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            // پر کردن گرادینت زیر نمودار
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(lastCoord.x, padTop + usableH)
                lineTo(firstCoord.x, padTop + usableH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentBlue.copy(alpha = 0.35f),
                        accentPurple.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    startY = padTop,
                    endY = padTop + usableH
                )
            )

            // خط اصلی نئونی آبی-بنفش
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(accentPurple, accentIndigo, accentBlue)
                ),
                style = Stroke(
                    width = 2.8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // نقاط شاخص روی نمودار
            coords.forEachIndexed { index, pt ->
                val isLast = index == coords.lastIndex
                if (isLast || points[index].totalIncome > 0L) {
                    drawCircle(
                        color = if (isLast) accentBlue else accentPurple,
                        radius = if (isLast) 4.5.dp.toPx() else 2.5.dp.toPx(),
                        center = pt
                    )
                    if (isLast) {
                        drawCircle(
                            color = accentBlue.copy(alpha = 0.28f),
                            radius = 9.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }

        // برچسب تاریخ‌های اول، وسط و آخر (امروز)
        val firstLabel = points.firstOrNull()?.shortLabel ?: ""
        val midLabel = points.getOrNull(points.size / 2)?.shortLabel ?: ""
        val lastLabel = points.lastOrNull()?.shortLabel ?: ""
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = lastLabel, fontSize = 11.sp, color = AccentBlue, fontWeight = FontWeight.SemiBold)
            Text(text = midLabel, fontSize = 11.sp, color = TextMuted)
            Text(text = firstLabel, fontSize = 11.sp, color = TextMuted)
        }
    }
}

data class DonutSlice(
    val label: String,
    val amount: Long,
    val color: Color
)

/**
 * نمودار دایره‌ای (Donut Chart) نمایش سهم هر دسته محصول از درآمد محقق‌شده
 */
@Composable
fun CategoryDonutChart(
    geminiAmount: Long,
    vpnAmount: Long,
    customAmount: Long,
    quickProfitAmount: Long = 0L,
    modifier: Modifier = Modifier
) {
    val trackColor = BgCard
    val slices = buildList {
        add(DonutSlice("جمنای فمیلی", geminiAmount.coerceAtLeast(0L), AccentBlue))
        add(DonutSlice("فیلترشکن", vpnAmount.coerceAtLeast(0L), AccentPurple))
        add(DonutSlice("سایر محصولات", customAmount.coerceAtLeast(0L), ProfitGreen))
        if (quickProfitAmount > 0L) {
            add(DonutSlice("سود سریع", quickProfitAmount.coerceAtLeast(0L), WarningAmber))
        }
    }
    val total = slices.sumOf { it.amount }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "سهم محصولات از درآمد",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(110.dp)) {
                    val strokePx = 15.dp.toPx()
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(strokePx / 2f, strokePx / 2f)

                    // حلقه پس‌زمینه
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )

                    if (total > 0L) {
                        var startAngle = -90f
                        slices.forEach { slice ->
                            if (slice.amount > 0L) {
                                val sweep = (slice.amount.toFloat() / total.toFloat()) * 360f
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "کل درآمد",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                    Text(
                        text = if (total > 0L) JalaliCalendar.formatNumber(total) else "۰",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                slices.forEach { slice ->
                    val pct = if (total > 0L) ((slice.amount * 100L) / total).toInt() else 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = slice.label,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "${JalaliCalendar.toPersianDigits(pct.toString())}٪",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
