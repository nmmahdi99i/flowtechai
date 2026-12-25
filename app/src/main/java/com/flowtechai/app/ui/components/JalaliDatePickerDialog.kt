package com.flowtechai.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.util.JalaliCalendar
import com.flowtechai.app.util.JalaliDate
import java.time.LocalDate

/**
 * دیالوگ انتخاب تاریخ شمسی با نمای کامل ماهانه (شنبه تا جمعه)
 * امکان انتخاب هر تاریخ گذشته یا امروز را برای ثبت فروش و بررسی دفتر روزانه می‌دهد.
 */
@Composable
fun JalaliDatePickerDialog(
    initialEpochDay: Long,
    title: String = "انتخاب تاریخ شمسی",
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val initialJalali = remember(initialEpochDay) { JalaliCalendar.epochDayToJalali(initialEpochDay) }
    val todayEpoch = remember { JalaliCalendar.todayEpochDay() }
    val todayJalali = remember { JalaliCalendar.epochDayToJalali(todayEpoch) }

    var viewYear by remember { mutableIntStateOf(initialJalali.year) }
    var viewMonth by remember { mutableIntStateOf(initialJalali.month) }
    var selectedYear by remember { mutableIntStateOf(initialJalali.year) }
    var selectedMonth by remember { mutableIntStateOf(initialJalali.month) }
    var selectedDay by remember { mutableIntStateOf(initialJalali.day) }

    val selectedDateObj = JalaliDate(selectedYear, selectedMonth, selectedDay)
    val selectedEpoch = JalaliCalendar.jalaliToEpochDay(selectedDateObj)
    val daysInMonth = JalaliCalendar.daysInJalaliMonth(viewYear, viewMonth)

    // محاسبه روز هفته اول ماه شمسی (شنبه=0 ... جمعه=6)
    val firstDayEpoch = JalaliCalendar.jalaliToEpochDay(viewYear, viewMonth, 1)
    val firstDayDow = LocalDate.ofEpochDay(firstDayEpoch).dayOfWeek
    val leadingEmptyCells = (firstDayDow.value + 1) % 7

    val weekdayHeaders = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // سربرگ و تاریخ انتخاب‌شده فعلی
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "${JalaliCalendar.weekdayName(selectedEpoch)}، ${selectedDateObj.formatReadable()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = AccentBlue
                )
            }

            // دکمه‌های سریع امروز و دیروز
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickDateChip(
                    label = "امروز",
                    onClick = {
                        val t = JalaliCalendar.epochDayToJalali(todayEpoch)
                        viewYear = t.year; viewMonth = t.month
                        selectedYear = t.year; selectedMonth = t.month; selectedDay = t.day
                    }
                )
                QuickDateChip(
                    label = "دیروز",
                    onClick = {
                        val y = JalaliCalendar.epochDayToJalali(todayEpoch - 1L)
                        viewYear = y.year; viewMonth = y.month
                        selectedYear = y.year; selectedMonth = y.month; selectedDay = y.day
                    }
                )
                QuickDateChip(
                    label = "هفته پیش",
                    onClick = {
                        val w = JalaliCalendar.epochDayToJalali(todayEpoch - 7L)
                        viewYear = w.year; viewMonth = w.month
                        selectedYear = w.year; selectedMonth = w.month; selectedDay = w.day
                    }
                )
            }

            // کنترل جابه‌جایی ماه و سال
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgDeep.copy(alpha = 0.7f))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (viewMonth == 1) {
                        viewMonth = 12
                        viewYear -= 1
                    } else {
                        viewMonth -= 1
                    }
                }) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "ماه قبل",
                        tint = AccentBlue
                    )
                }

                Text(
                    text = "${JalaliCalendar.MONTH_NAMES[viewMonth - 1]} ${JalaliCalendar.toPersianDigits(viewYear.toString())}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                IconButton(onClick = {
                    if (viewMonth == 12) {
                        viewMonth = 1
                        viewYear += 1
                    } else {
                        viewMonth += 1
                    }
                }) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "ماه بعد",
                        tint = AccentBlue
                    )
                }
            }

            // ردیف حروف روزهای هفته
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayHeaders.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }
            }

            // گرید روزهای ماه شمسی
            val totalCells = leadingEmptyCells + daysInMonth
            val rows = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - leadingEmptyCells + 1
                            if (dayNum in 1..daysInMonth) {
                                val isSelected = (viewYear == selectedYear && viewMonth == selectedMonth && dayNum == selectedDay)
                                val isToday = (viewYear == todayJalali.year && viewMonth == todayJalali.month && dayNum == todayJalali.day)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .then(
                                            when {
                                                isSelected -> Modifier.background(FlowAccentBrush)
                                                isToday -> Modifier.border(1.dp, AccentBlue, CircleShape)
                                                else -> Modifier
                                            }
                                        )
                                        .clickable {
                                            selectedYear = viewYear
                                            selectedMonth = viewMonth
                                            selectedDay = dayNum
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = JalaliCalendar.toPersianDigits(dayNum.toString()),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnGradient else TextPrimary
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // دکمه‌های تأیید و انصراف
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("انصراف", color = TextSecondary)
                }
                Button(
                    onClick = { onDateSelected(selectedEpoch) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPurple,
                        contentColor = OnGradient
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تأیید تاریخ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AccentBlue.copy(alpha = 0.14f))
            .border(1.dp, AccentBlue.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = AccentBlue
        )
    }
}
