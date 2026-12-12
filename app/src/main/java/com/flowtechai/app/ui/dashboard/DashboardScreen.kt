package com.flowtechai.app.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowtechai.app.domain.DailyLedgerEntry
import com.flowtechai.app.domain.LedgerItemCategory
import com.flowtechai.app.domain.PeriodFinancialSummary
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.ui.components.CategoryDonutChart
import com.flowtechai.app.ui.components.DailyTrendLineChart
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToGemini: () -> Unit,
    onNavigateToVpn: () -> Unit,
    onNavigateToProducts: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    val todayJalali = JalaliCalendar.epochDayToJalali(state.todayEpochDay)
    val todayWeekday = JalaliCalendar.weekdayName(state.todayEpochDay)
    val summary = state.periodSummary

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = state.selectedLedgerEpochDay,
            title = "مشاهده دفتر درآمد روزانه",
            onDismiss = { showDatePicker = false },
            onDateSelected = { chosenDay ->
                viewModel.selectLedgerDay(chosenDay)
                showDatePicker = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ۱. هدر برند Flowtechai و تاریخ شمسی امروز
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Flowtechai",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "$todayWeekday، ${todayJalali.formatReadable()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(FlowAccentBrush)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "@flowtechai",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ۲. بنر هشدار اکانت‌های نزدیک به تمدید (در صورت وجود)
        if (summary.expiringSoonMembersCount > 0) {
            item {
                FlowGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToGemini() },
                    cornerRadius = 16.dp,
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(WarningAmber.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${JalaliCalendar.toPersianDigits(summary.expiringSoonMembersCount.toString())} اکانت جمنای نزدیک به تمدید!",
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 14.sp,
                                color = WarningAmber
                            )
                            Text(
                                text = "۳ روز یا کمتر باقی مانده — برای تمدید سریع لمس کنید",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // ۳. فیلتر بازه زمانی (امروز / ۷ روز اخیر / این ماه / کل)
        item {
            TimeRangeSelector(
                selected = state.selectedFilter,
                onSelect = { viewModel.selectTimeRange(it) }
            )
        }

        // ۴. کارت اصلی درآمد کل محقق‌شده، بالقوه، سود خالص و درصد پر شدن درآمد
        item {
            HeroSummaryCard(summary = summary)
        }

        // ۵. بخش تفکیک درآمد به تفکیک هر محصول
        item {
            Text(
                text = "تفکیک درآمد محصولات",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProductRevenueCard(
                    title = "درآمد جمنای فمیلی",
                    subtitle = "${JalaliCalendar.toPersianDigits(summary.activeGeminiMembersCount.toString())} اکانت فعال • روزشمار امروز: ${JalaliCalendar.formatToman(summary.geminiDailyRunRateToday)}",
                    realizedAmount = summary.geminiRealized,
                    secondaryLabel = "بالقوه: ${JalaliCalendar.formatToman(summary.geminiPotential)}",
                    progressPercent = summary.geminiRealizationPercent,
                    accentColor = AccentBlue,
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onNavigateToGemini
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactProductCard(
                        modifier = Modifier.weight(1f),
                        title = "درآمد فیلترشکن",
                        badge = "${JalaliCalendar.toPersianDigits(summary.vpnSalesCount.toString())} فروش آنی",
                        amount = summary.vpnRealized,
                        accentColor = AccentPurple,
                        icon = Icons.Rounded.Shield,
                        onClick = onNavigateToVpn
                    )
                    CompactProductCard(
                        modifier = Modifier.weight(1f),
                        title = "محصولات اضافه‌شده",
                        badge = "${JalaliCalendar.toPersianDigits(summary.customSalesCount.toString())} فروش ثبت‌شده",
                        amount = summary.customRealized,
                        accentColor = ProfitGreen,
                        icon = Icons.Rounded.Inventory2,
                        onClick = onNavigateToProducts
                    )
                }
            }
        }

        // ۶. دفتر روزانه شمسی (Daily Ledger) با قابلیت انتخاب روزهای گذشته
        item {
            DailyLedgerCard(
                ledger = state.dailyLedger,
                todayEpochDay = state.todayEpochDay,
                onPreviousDay = { viewModel.stepLedgerDay(-1L) },
                onNextDay = { viewModel.stepLedgerDay(1L) },
                onPickDate = { showDatePicker = true },
                onJumpToday = { viewModel.resetLedgerToToday() }
            )
        }

        // ۷. نمودار خطی روند ۱۴ روز اخیر
        item {
            FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                DailyTrendLineChart(points = state.trendPoints)
            }
        }

        // ۸. نمودار دایره‌ای سهم محصولات
        item {
            FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                CategoryDonutChart(
                    geminiAmount = summary.geminiRealized,
                    vpnAmount = summary.vpnRealized,
                    customAmount = summary.customRealized
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun TimeRangeSelector(
    selected: TimeRangeFilter,
    onSelect: (TimeRangeFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgDeep.copy(alpha = 0.72f))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TimeRangeFilter.entries.forEach { range ->
            val isSelected = range == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isSelected) Modifier.background(FlowAccentBrush) else Modifier
                    )
                    .clickable { onSelect(range) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = range.label,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HeroSummaryCard(summary: PeriodFinancialSummary) {
    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        highlight = true,
        cornerRadius = 22.dp,
        contentPadding = 18.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "درآمد کل محقق‌شده (${summary.range.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = JalaliCalendar.formatToman(summary.realizedTotal),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(FlowAccentBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // نوار گرافیکی درصد پر شدن درآمد (رسیدن درآمد اصلی به بالقوه)
            RevenueFillProgressBar(
                percent = summary.realizationPercent,
                realizedTotal = summary.cumulativeRealizedTotal,
                potentialTotal = summary.cumulativePotentialTotal
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMiniStat(
                    modifier = Modifier.weight(1f),
                    label = "درآمد بالقوه",
                    value = JalaliCalendar.formatToman(summary.potentialTotal),
                    subNote = "در جریان: ${JalaliCalendar.formatToman(summary.remainingUnrealized)}",
                    accent = AccentPurple
                )
                HeroMiniStat(
                    modifier = Modifier.weight(1f),
                    label = "سود خالص واقعی",
                    value = JalaliCalendar.formatToman(summary.netProfit),
                    subNote = "هزینه‌ها: ${JalaliCalendar.formatToman(summary.totalCostsAndExpenses)}",
                    accent = if (summary.netProfit >= 0L) ProfitGreen else DangerRose
                )
            }
        }
    }
}

@Composable
private fun RevenueFillProgressBar(
    percent: Float,
    realizedTotal: Long,
    potentialTotal: Long
) {
    val clamped = percent.coerceIn(0f, 100f)
    val targetFraction = if (clamped > 0f) (clamped / 100f).coerceAtLeast(0.02f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        label = "revenueFillProgress"
    )
    val percentFa = JalaliCalendar.toPersianDigits(String.format(Locale.US, "%.1f", clamped))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BgDeep.copy(alpha = 0.58f))
            .border(1.dp, AccentBlue.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "درصد پر شدن درآمد (محقق‌شده به بالقوه)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AccentBlue.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$percentFa٪",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentCyan
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(FlowAccentBrush)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "محقق‌شده: ${JalaliCalendar.formatToman(realizedTotal)}",
                fontSize = 10.sp,
                color = ProfitGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "بالقوه: ${JalaliCalendar.formatToman(potentialTotal)}",
                fontSize = 10.sp,
                color = AccentPurple,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroMiniStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    subNote: String,
    accent: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgDeep.copy(alpha = 0.55f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subNote,
            fontSize = 10.sp,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProductRevenueCard(
    title: String,
    subtitle: String,
    realizedAmount: Long,
    secondaryLabel: String,
    progressPercent: Float? = null,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    FlowGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = JalaliCalendar.formatToman(realizedAmount),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = secondaryLabel,
                        fontSize = 11.sp,
                        color = AccentCyan
                    )
                }
            }

            if (progressPercent != null) {
                val clamped = progressPercent.coerceIn(0f, 100f)
                val targetFraction = if (clamped > 0f) (clamped / 100f).coerceAtLeast(0.02f) else 0f
                val animatedFraction by animateFloatAsState(
                    targetValue = targetFraction,
                    label = "productFillProgress"
                )
                val pctFa = JalaliCalendar.toPersianDigits(String.format(Locale.US, "%.1f", clamped))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "درصد پر شدن جمنای",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "$pctFa٪",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        if (animatedFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(FlowAccentBrush)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactProductCard(
    modifier: Modifier = Modifier,
    title: String,
    badge: String,
    amount: Long,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    FlowGlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = JalaliCalendar.formatToman(amount),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyLedgerCard(
    ledger: com.flowtechai.app.domain.DailyLedgerSummary,
    todayEpochDay: Long,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onPickDate: () -> Unit,
    onJumpToday: () -> Unit
) {
    val jalaliDate = JalaliCalendar.epochDayToJalali(ledger.epochDay)
    val weekday = JalaliCalendar.weekdayName(ledger.epochDay)
    val isToday = ledger.epochDay == todayEpochDay

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = AccentBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "دفتر روزانه شمسی",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                if (!isToday) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentBlue.copy(alpha = 0.16f))
                            .clickable(onClick = onJumpToday)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "بازگشت به امروز",
                            fontSize = 11.sp,
                            color = AccentBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // نوار انتخاب روز (قبلی / تقویم / بعدی)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgDeep.copy(alpha = 0.65f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousDay) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "روز قبل",
                        tint = AccentBlue
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPickDate)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "انتخاب از تقویم",
                        tint = AccentPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$weekday، ${jalaliDate.formatReadable()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                IconButton(onClick = onNextDay) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "روز بعد",
                        tint = AccentBlue
                    )
                }
            }

            // جمع درآمد و خالص این روز
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerMiniPill(
                    modifier = Modifier.weight(1f),
                    label = "درآمد روز",
                    value = JalaliCalendar.formatToman(ledger.totalIncome),
                    color = AccentBlue
                )
                LedgerMiniPill(
                    modifier = Modifier.weight(1f),
                    label = "خالص روز",
                    value = JalaliCalendar.formatToman(ledger.netDayIncome),
                    color = if (ledger.netDayIncome >= 0L) ProfitGreen else DangerRose
                )
            }

            // لیست ریز تراکنش‌های روز انتخاب‌شده
            if (ledger.entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgDeep.copy(alpha = 0.45f))
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "برای این تاریخ درآمد یا هزینه‌ای ثبت نشده است.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ledger.entries.forEach { entry ->
                        LedgerRowItem(entry = entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerMiniPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.11f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LedgerRowItem(entry: DailyLedgerEntry) {
    val dotColor = when (entry.category) {
        LedgerItemCategory.GEMINI -> AccentBlue
        LedgerItemCategory.VPN -> AccentPurple
        LedgerItemCategory.CUSTOM -> ProfitGreen
        LedgerItemCategory.EXPENSE -> DangerRose
        LedgerItemCategory.REFUND -> WarningAmber
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgDeep.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.subtitle,
                fontSize = 11.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (entry.isPositive) {
                JalaliCalendar.formatToman(entry.amount, showPlus = true)
            } else {
                JalaliCalendar.formatToman(-entry.amount)
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (entry.isPositive) ProfitGreen else DangerRose
        )
    }
}
