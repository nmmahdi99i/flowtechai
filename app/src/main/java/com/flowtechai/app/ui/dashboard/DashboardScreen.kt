package com.flowtechai.app.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.flowtechai.app.BuildConfig
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.domain.DailyLedgerEntry
import com.flowtechai.app.domain.DailyLedgerSummary
import com.flowtechai.app.domain.LedgerItemCategory
import com.flowtechai.app.domain.PeriodFinancialSummary
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.ui.components.CategoryDonutChart
import com.flowtechai.app.ui.components.ConfirmDeleteDialog
import com.flowtechai.app.ui.components.DailyTrendLineChart
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.FlowTrack
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.IsDarkTheme
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.SurfaceInset
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onShowMessage: (String) -> Unit,
    onNavigateToGemini: () -> Unit,
    onNavigateToVpn: () -> Unit,
    onNavigateToProducts: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showQuickProfitDialog by remember { mutableStateOf(false) }
    var deletingQuickProfit by remember { mutableStateOf<QuickProfitEntity?>(null) }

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

    if (showQuickProfitDialog) {
        AddQuickProfitDialog(
            onDismiss = { showQuickProfitDialog = false },
            onConfirm = { amount ->
                viewModel.addQuickProfit(amount)
                showQuickProfitDialog = false
                onShowMessage("سود ${JalaliCalendar.formatToman(amount, showPlus = true)} به درآمد کل اضافه شد")
            }
        )
    }

    deletingQuickProfit?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف سود سریع",
            message = "آیا از حذف مبلغ ${JalaliCalendar.formatToman(target.amount)} از درآمد کل مطمئن هستید؟",
            onDismiss = { deletingQuickProfit = null },
            onConfirm = {
                viewModel.deleteQuickProfit(target)
                deletingQuickProfit = null
                onShowMessage("سود سریع حذف شد و درآمد کل به‌روزرسانی گردید")
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ۱. هدر برند Flowtechai و تاریخ شمسی امروز + دکمه تغییر تم دارک/لایت
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Flowtechai",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentBlue.copy(alpha = 0.14f))
                                .border(1.dp, AccentBlue.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
                            )
                        }
                    }
                    Text(
                        text = "$todayWeekday، ${todayJalali.formatReadable()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentBlue
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BgSurface.copy(alpha = 0.85f))
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkMode) "تغییر به لایت مود" else "تغییر به دارک مود",
                            tint = if (isDarkMode) WarningAmber else AccentPurple,
                            modifier = Modifier.size(19.dp)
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
                            color = OnGradient,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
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

                if (summary.quickProfitTotal > 0L || summary.quickProfitCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarningAmber.copy(alpha = 0.12f))
                            .border(1.dp, WarningAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable { viewModel.selectOrderCategory(OrderCategory.QUICK_PROFIT) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "سود سریع دستی (${JalaliCalendar.toPersianDigits(summary.quickProfitCount.toString())} مورد)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = JalaliCalendar.formatToman(summary.quickProfitTotal, showPlus = true),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarningAmber
                        )
                    }
                }
            }
        }

        // ۶. بخش سفارش‌ها (مرتب‌سازی نزولی بر اساس تاریخ + صفحه‌بندی + دکمه افزودن سود)
        item {
            OrdersSectionCard(
                state = state,
                onAddQuickProfitClick = { showQuickProfitDialog = true },
                onSearchChange = { viewModel.updateOrderSearchQuery(it) },
                onCategorySelect = { viewModel.selectOrderCategory(it) },
                onPageChange = { viewModel.setOrdersPage(it) },
                onDeleteQuickProfit = { deletingQuickProfit = it }
            )
        }

        // ۷. دفتر روزانه شمسی (Daily Ledger) با قابلیت انتخاب روزهای گذشته و صفحه‌بندی (۷ مورد در صفحه)
        item {
            DailyLedgerCard(
                ledger = state.dailyLedger,
                paginatedEntries = state.paginatedLedgerEntries,
                currentPage = state.ledgerCurrentPage,
                totalPages = state.ledgerTotalPages,
                totalEntries = state.ledgerTotalEntries,
                todayEpochDay = state.todayEpochDay,
                onPreviousDay = { viewModel.stepLedgerDay(-1L) },
                onNextDay = { viewModel.stepLedgerDay(1L) },
                onPickDate = { showDatePicker = true },
                onJumpToday = { viewModel.resetLedgerToToday() },
                onPageChange = { viewModel.setLedgerPage(it) }
            )
        }

        // ۸. نمودار خطی روند ۱۴ روز اخیر
        item {
            FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                DailyTrendLineChart(points = state.trendPoints)
            }
        }

        // ۹. نمودار دایره‌ای سهم محصولات
        item {
            FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                CategoryDonutChart(
                    geminiAmount = summary.geminiRealized,
                    vpnAmount = summary.vpnRealized,
                    customAmount = summary.customRealized,
                    quickProfitAmount = summary.quickProfitTotal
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
                    color = if (isSelected) OnGradient else TextSecondary,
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
                        tint = OnGradient,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            RevenueFillProgressBar(
                percent = summary.realizationPercent,
                realizedTotal = summary.cumulativeRealizedTotal,
                potentialTotal = summary.cumulativePotentialTotal
            )

            HorizontalDivider(color = FlowDivider)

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
                .background(FlowTrack)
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
                            .background(FlowTrack)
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

/**
 * بخش سفارش‌های داشبورد:
 * - مرتب‌سازی نزولی بر اساس تاریخ (و زمان ثبت/ID)
 * - جستجو و فیلتر دسته‌بندی
 * - صفحه‌بندی (۱۰ سفارش در هر صفحه)
 * - دکمه سریع «افزودن سود» + حذف سودهای سریع اشتباهی
 */
@Composable
private fun OrdersSectionCard(
    state: DashboardUiState,
    onAddQuickProfitClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (OrderCategory) -> Unit,
    onPageChange: (Int) -> Unit,
    onDeleteQuickProfit: (QuickProfitEntity) -> Unit
) {
    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // سربرگ بخش سفارش‌ها + دکمه افزودن سود
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = AccentPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "سفارش‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentBlue.copy(alpha = 0.15f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = JalaliCalendar.toPersianDigits(state.totalFilteredOrders.toString()),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
                            )
                        }
                    }
                    Text(
                        text = "مرتب‌شده از جدیدترین به قدیمی‌ترین",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                Button(
                    onClick = onAddQuickProfitClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfitGreen,
                        contentColor = OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "افزودن سود",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // نوار جستجو در سفارش‌ها
            OutlinedTextField(
                value = state.orderSearchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "جستجو در سفارش‌ها (محصول، ایمیل، آیدی، کد فاکتور)...",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(19.dp))
                },
                trailingIcon = if (state.orderSearchQuery.isNotBlank()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AccentBlue,
                    focusedContainerColor = SurfaceInset,
                    unfocusedContainerColor = SurfaceInset
                )
            )

            // چیپ‌های فیلتر دسته‌بندی
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OrderCategory.entries.forEach { cat ->
                    val isSelected = state.selectedOrderCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (isSelected) Modifier.background(FlowAccentBrush)
                                else Modifier
                                    .background(BgDeep.copy(alpha = 0.6f))
                                    .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                            )
                            .clickable { onCategorySelect(cat) }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) OnGradient else TextSecondary
                        )
                    }
                }
            }

            // لیست سفارش‌های صفحه فعلی
            if (state.paginatedOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgDeep.copy(alpha = 0.45f))
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "هیچ سفارشی با این فیلتر یافت نشد.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.paginatedOrders.forEach { order ->
                        OrderRowItem(
                            order = order,
                            onDeleteQuickProfit = {
                                order.quickProfitEntity?.let(onDeleteQuickProfit)
                            }
                        )
                    }
                }

                // صفحه‌بندی (قبلی / شماره صفحات / بعدی + نمایش بازه و تعداد کل)
                OrdersPaginationBar(
                    currentPage = state.currentPage,
                    totalPages = state.totalPages,
                    totalItems = state.totalFilteredOrders,
                    pageSize = state.pageSize,
                    onPageSelected = onPageChange
                )
            }
        }
    }
}

@Composable
private fun OrderRowItem(
    order: DashboardOrderItem,
    onDeleteQuickProfit: () -> Unit
) {
    val badgeColor = when (order.category) {
        OrderCategory.GEMINI -> AccentBlue
        OrderCategory.VPN -> AccentPurple
        OrderCategory.CUSTOM -> ProfitGreen
        OrderCategory.QUICK_PROFIT -> WarningAmber
        OrderCategory.ALL -> TextSecondary
    }
    val jalaliNumeric = JalaliCalendar.epochDayToJalali(order.epochDay).formatNumeric()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgDeep.copy(alpha = 0.55f))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(if (order.isRefunded) DangerRose else badgeColor)
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = order.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = order.category.label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }
            Text(
                text = "$jalaliNumeric • ${order.subtitle}",
                fontSize = 10.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = JalaliCalendar.formatToman(order.amount, showPlus = order.category != OrderCategory.GEMINI),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    order.isRefunded -> DangerRose
                    order.category == OrderCategory.QUICK_PROFIT -> WarningAmber
                    else -> ProfitGreen
                }
            )
        }

        if (order.quickProfitEntity != null) {
            IconButton(
                onClick = onDeleteQuickProfit,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف سود سریع",
                    tint = DangerRose.copy(alpha = 0.88f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun OrdersPaginationBar(
    currentPage: Int,
    totalPages: Int,
    totalItems: Int,
    pageSize: Int,
    onPageSelected: (Int) -> Unit
) {
    val startIndex = if (totalItems == 0) 0 else ((currentPage - 1) * pageSize) + 1
    val endIndex = (currentPage * pageSize).coerceAtMost(totalItems)
    val startFa = JalaliCalendar.toPersianDigits(startIndex.toString())
    val endFa = JalaliCalendar.toPersianDigits(endIndex.toString())
    val totalFa = JalaliCalendar.toPersianDigits(totalItems.toString())

    val visiblePages = remember(currentPage, totalPages) {
        buildPaginationWindow(currentPage, totalPages)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = FlowDivider)

        Text(
            text = "نمایش $startFa تا $endFa از $totalFa سفارش (صفحه ${JalaliCalendar.toPersianDigits(currentPage.toString())} از ${JalaliCalendar.toPersianDigits(totalPages.toString())})",
            fontSize = 11.sp,
            color = TextSecondary
        )

        if (totalPages > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // دکمه قبلی
                val hasPrev = currentPage > 1
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (hasPrev) AccentBlue.copy(alpha = 0.14f) else BgDeep.copy(alpha = 0.4f))
                        .border(1.dp, if (hasPrev) AccentBlue.copy(alpha = 0.35f) else GlassBorder, RoundedCornerShape(10.dp))
                        .clickable(enabled = hasPrev) { onPageSelected(currentPage - 1) }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "صفحه قبلی",
                        tint = if (hasPrev) AccentBlue else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "قبلی",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasPrev) AccentBlue else TextMuted
                    )
                }

                // شماره صفحات
                visiblePages.forEach { pageItem ->
                    if (pageItem == -1) {
                        Text(
                            text = "…",
                            fontSize = 12.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 3.dp)
                        )
                    } else {
                        val isCurrent = pageItem == currentPage
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .then(
                                    if (isCurrent) Modifier.background(FlowAccentBrush)
                                    else Modifier
                                        .background(BgDeep.copy(alpha = 0.6f))
                                        .border(1.dp, GlassBorder, RoundedCornerShape(9.dp))
                                )
                                .clickable(enabled = !isCurrent) { onPageSelected(pageItem) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = JalaliCalendar.toPersianDigits(pageItem.toString()),
                                fontSize = 12.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrent) OnGradient else TextPrimary
                            )
                        }
                    }
                }

                // دکمه بعدی
                val hasNext = currentPage < totalPages
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (hasNext) AccentBlue.copy(alpha = 0.14f) else BgDeep.copy(alpha = 0.4f))
                        .border(1.dp, if (hasNext) AccentBlue.copy(alpha = 0.35f) else GlassBorder, RoundedCornerShape(10.dp))
                        .clickable(enabled = hasNext) { onPageSelected(currentPage + 1) }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بعدی",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasNext) AccentBlue else TextMuted
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "صفحه بعدی",
                        tint = if (hasNext) AccentBlue else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * بازگرداندن لیست شماره صفحات به صورت فشرده (مثلاً 1, -1, 4, 5, 6, -1, 12 که -1 نشان‌دهنده سه نقطه است)
 */
private fun buildPaginationWindow(currentPage: Int, totalPages: Int): List<Int> {
    if (totalPages <= 5) {
        return (1..totalPages).toList()
    }
    val pages = mutableListOf<Int>()
    pages.add(1)
    val windowStart = (currentPage - 1).coerceAtLeast(2)
    val windowEnd = (currentPage + 1).coerceAtMost(totalPages - 1)
    if (windowStart > 2) pages.add(-1)
    for (p in windowStart..windowEnd) {
        pages.add(p)
    }
    if (windowEnd < totalPages - 1) pages.add(-1)
    pages.add(totalPages)
    return pages
}

/**
 * دیالوگ سریع و سبک «افزودن سود»: فقط مبلغ سود وارد می‌شود
 */
@Composable
private fun AddQuickProfitDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    val parsedAmount = JalaliCalendar.parseAmountOrZero(amountText)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "افزودن سود سریع",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "فقط عدد سود (تومان) را وارد کنید؛ بلافاصله به درآمد کل اضافه می‌شود.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    // پذیرش ارقام فارسی و انگلیسی و جداکننده‌های کاما
                    amountText = raw.filter { ch ->
                        ch.isDigit() || ch in '۰'..'۹' || ch in '٠'..'٩' || ch == ',' || ch == '،' || ch == ' '
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("عدد سود (تومان)", fontSize = 12.sp) },
                placeholder = { Text("مثلاً 150,000 یا ۱۵۰۰۰۰", fontSize = 12.sp, color = TextMuted) },
                supportingText = if (parsedAmount > 0L) {
                    {
                        Text(
                            text = "مبلغ ثبت‌شده: ${JalaliCalendar.formatToman(parsedAmount, showPlus = true)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfitGreen
                        )
                    }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ProfitGreen,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = ProfitGreen,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = ProfitGreen,
                    focusedContainerColor = SurfaceInset,
                    unfocusedContainerColor = SurfaceInset
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("انصراف", color = TextSecondary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Button(
                    enabled = parsedAmount > 0L,
                    onClick = { onConfirm(parsedAmount) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfitGreen,
                        contentColor = OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ثبت سود", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DailyLedgerCard(
    ledger: DailyLedgerSummary,
    paginatedEntries: List<DailyLedgerEntry>,
    currentPage: Int,
    totalPages: Int,
    totalEntries: Int,
    todayEpochDay: Long,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onPickDate: () -> Unit,
    onJumpToday: () -> Unit,
    onPageChange: (Int) -> Unit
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
                    if (totalEntries > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentBlue.copy(alpha = 0.15f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = JalaliCalendar.toPersianDigits(totalEntries.toString()),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
                            )
                        }
                    }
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

            // جمع درآمد و خالص این روز (محاسبه‌شده روی تمام تراکنش‌های روز)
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

            // لیست ریز تراکنش‌های روز انتخاب‌شده (صفحه‌بندی‌شده: ۷ مورد در هر صفحه)
            if (totalEntries == 0) {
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
                    paginatedEntries.forEach { entry ->
                        LedgerRowItem(entry = entry)
                    }
                }

                DailyLedgerPaginationBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPageSelected = onPageChange
                )
            }
        }
    }
}

@Composable
private fun DailyLedgerPaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPageSelected: (Int) -> Unit
) {
    val safeTotalPages = totalPages.coerceAtLeast(1)
    val safeCurrentPage = currentPage.coerceIn(1, safeTotalPages)
    val hasPrev = safeCurrentPage > 1
    val hasNext = safeCurrentPage < safeTotalPages
    val currentFa = JalaliCalendar.toPersianDigits(safeCurrentPage.toString())
    val totalFa = JalaliCalendar.toPersianDigits(safeTotalPages.toString())

    val enabledBg = AccentBlue.copy(alpha = if (IsDarkTheme) 0.16f else 0.12f)
    val enabledBorder = AccentBlue.copy(alpha = if (IsDarkTheme) 0.42f else 0.36f)
    val disabledBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (IsDarkTheme) 0.45f else 0.65f)
    val indicatorBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (IsDarkTheme) 0.65f else 0.78f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(color = FlowDivider)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // دکمه صفحه قبلی
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasPrev) enabledBg else disabledBg)
                    .border(
                        1.dp,
                        if (hasPrev) enabledBorder else FlowDivider,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = hasPrev) { onPageSelected(safeCurrentPage - 1) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "صفحه قبلی",
                    tint = if (hasPrev) AccentBlue else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "قبلی",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasPrev) AccentBlue else TextMuted
                )
            }

            // نشانگر صفحه فعلی به فارسی
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(indicatorBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "صفحه $currentFa از $totalFa",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            // دکمه صفحه بعدی
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasNext) enabledBg else disabledBg)
                    .border(
                        1.dp,
                        if (hasNext) enabledBorder else FlowDivider,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = hasNext) { onPageSelected(safeCurrentPage + 1) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "بعدی",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasNext) AccentBlue else TextMuted
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "صفحه بعدی",
                    tint = if (hasNext) AccentBlue else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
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
        LedgerItemCategory.QUICK_PROFIT -> WarningAmber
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
