package com.flowtechai.app.ui.gemini

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.domain.ActiveScoreEventView
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.MemberRemovalReason
import com.flowtechai.app.domain.OwnerScoreEvent
import com.flowtechai.app.domain.ScoreEventReason
import java.util.UUID
import com.flowtechai.app.ui.components.FlowDateSelectorField
import com.flowtechai.app.ui.components.FlowTextField
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.CooldownChipBg
import com.flowtechai.app.ui.theme.CooldownChipBorder
import com.flowtechai.app.ui.theme.CooldownChipText
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.IsDarkTheme
import com.flowtechai.app.ui.theme.LimitBadgeBg
import com.flowtechai.app.ui.theme.LimitBadgeBorder
import com.flowtechai.app.ui.theme.LimitBadgeText
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.RestBadgeBg
import com.flowtechai.app.ui.theme.RestBadgeBorder
import com.flowtechai.app.ui.theme.RestBadgeText
import com.flowtechai.app.ui.theme.RetestBadgeBg
import com.flowtechai.app.ui.theme.RetestBadgeBorder
import com.flowtechai.app.ui.theme.RetestBadgeText
import com.flowtechai.app.ui.theme.ScoreSafeBg
import com.flowtechai.app.ui.theme.ScoreSafeBorder
import com.flowtechai.app.ui.theme.ScoreSafeText
import com.flowtechai.app.ui.theme.ScoreWarnBg
import com.flowtechai.app.ui.theme.ScoreWarnBorder
import com.flowtechai.app.ui.theme.ScoreWarnText
import com.flowtechai.app.ui.theme.SuccessChipBg
import com.flowtechai.app.ui.theme.SuccessChipText
import com.flowtechai.app.ui.theme.SurfaceInset
import com.flowtechai.app.ui.theme.SwitchUncheckedThumb
import com.flowtechai.app.ui.theme.SwitchUncheckedTrack
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar
import java.util.Locale
import kotlin.math.roundToLong

@Composable
private fun FlowDialogContainer(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(24.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
            content()
        }
    }
}

@Composable
fun AddOrEditOwnerDialog(
    existing: FamilyOwnerEntity?,
    onDismiss: () -> Unit,
    onOpenHealthSetup: (() -> Unit)? = null,
    onSave: (
        email: String,
        label: String,
        cost: Long,
        maxSlots: Int,
        createdEpochDay: Long,
        isActive: Boolean,
        notes: String,
        isLimited: Boolean,
        limitDurationDays: Int
    ) -> Unit
) {
    val ownerKey = existing?.id ?: -1L
    var email by remember(ownerKey) { mutableStateOf(existing?.ownerEmail ?: "") }
    var label by remember(ownerKey) { mutableStateOf(existing?.label ?: "") }
    var costText by remember(ownerKey) { mutableStateOf(if ((existing?.ownerCost ?: 0L) > 0L) existing?.ownerCost.toString() else "") }
    var maxSlotsText by remember(ownerKey) { mutableStateOf((existing?.maxSlots ?: 5).toString()) }
    var createdEpochDay by remember(ownerKey) { mutableLongStateOf(existing?.createdEpochDay ?: JalaliCalendar.todayEpochDay()) }
    var isActive by remember(ownerKey) { mutableStateOf(existing?.isActive ?: true) }
    var isLimited by remember(ownerKey) { mutableStateOf(existing?.isLimited ?: false) }
    var limitDaysText by remember(ownerKey) {
        mutableStateOf((existing?.limitDurationDays?.takeIf { it > 0 } ?: 30).toString())
    }
    var notes by remember(ownerKey) { mutableStateOf(existing?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = createdEpochDay,
            title = "تاریخ ایجاد Family Owner",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                createdEpochDay = it
                showDatePicker = false
            }
        )
    }

    FlowDialogContainer(
        title = if (existing == null) "افزودن Family Owner جدید" else "ویرایش Family Owner",
        subtitle = "هر اکانت مادر به صورت پیش‌فرض ۵ اسلات عضو دارد.",
        onDismiss = onDismiss
    ) {
        FlowTextField(
            value = email,
            onValueChange = { email = it },
            label = "جیمیل Family Owner *",
            placeholder = "owner@gmail.com",
            keyboardType = KeyboardType.Email
        )
        FlowTextField(
            value = label,
            onValueChange = { label = it },
            label = "عنوان دلخواه (اختیاری)",
            placeholder = "مثلاً فمیلی ۱ - آمریکا"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = costText,
                onValueChange = { costText = it },
                label = "هزینه خرید (تومان)",
                placeholder = "۰",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1.4f)
            )
            FlowTextField(
                value = maxSlotsText,
                onValueChange = { maxSlotsText = it },
                label = "ظرفیت اسلات",
                placeholder = "5",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.8f)
            )
        }

        FlowDateSelectorField(
            label = "تاریخ ثبت / خرید اکانت",
            epochDay = createdEpochDay,
            onClick = { showDatePicker = true }
        )

        if (existing != null && onOpenHealthSetup != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RestBadgeBg)
                    .border(1.dp, RestBadgeBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenHealthSetup)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = RestBadgeText,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "تنظیم امتیاز سلامت و فاصله‌های اطمینان",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RestBadgeText
                        )
                        val liveHealth = remember(existing) {
                            GmailHealthEngine.evaluate(existing, JalaliCalendar.todayEpochDay())
                        }
                        val scoreFa = JalaliCalendar.toPersianDigits(liveHealth.score.toString())
                        val restSuffix = if (liveHealth.isResting) " • حالت استراحت" else ""
                        Text(
                            text = "امتیاز فعال ۳۰ روزه: $scoreFa/۱۰$restSuffix",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
                Text(
                    text = "تنظیم",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RestBadgeText
                )
            }
        }

        if (existing != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgDeep.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("وضعیت فعال بودن فمیلی", fontSize = 13.sp, color = TextPrimary)
                Switch(
                    checked = isActive,
                    onCheckedChange = { isActive = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnGradient,
                        checkedTrackColor = AccentBlue,
                        uncheckedThumbColor = SwitchUncheckedThumb,
                        uncheckedTrackColor = SwitchUncheckedTrack,
                        uncheckedBorderColor = GlassBorder
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isLimited) LimitBadgeBg else BgDeep.copy(alpha = 0.55f))
                .border(
                    1.dp,
                    if (isLimited) LimitBadgeBorder else GlassBorder,
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "لیمیت / فلگ شده (عدم امکان دعوت جدید)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isLimited) LimitBadgeText else TextPrimary
                )
                Text(
                    text = "اسلات‌های خالی به معلق می‌روند • تاثیری بر درآمد ندارد",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
            Switch(
                checked = isLimited,
                onCheckedChange = { checked ->
                    isLimited = checked
                    if (checked && limitDaysText.isBlank()) {
                        limitDaysText = FamilyOwnerEntity.DEFAULT_LIMIT_DAYS.toString()
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnGradient,
                    checkedTrackColor = WarningAmber,
                    uncheckedThumbColor = SwitchUncheckedThumb,
                    uncheckedTrackColor = SwitchUncheckedTrack,
                    uncheckedBorderColor = GlassBorder
                )
            )
        }

        if (isLimited) {
            val parsedLimitDays = JalaliCalendar.toEnglishDigits(limitDaysText)
                .filter { it.isDigit() }
                .take(4)
                .toIntOrNull()
                ?.takeIf { it in 1..FamilyOwnerEntity.MAX_LIMIT_DAYS }
            val previewEndText = parsedLimitDays?.let { days ->
                runCatching {
                    JalaliCalendar.epochDayToJalali(JalaliCalendar.todayEpochDay() + days.toLong()).formatReadable()
                }.getOrNull()
            }
            FlowTextField(
                value = limitDaysText,
                onValueChange = { raw ->
                    limitDaysText = raw
                        .filter { ch -> ch.isDigit() || ch in '۰'..'۹' || ch in '٠'..'٩' }
                        .take(4)
                },
                label = "مدت لیمیت (روز)",
                placeholder = "30",
                keyboardType = KeyboardType.Number,
                supportingText = previewEndText?.let { "تاریخ پایان شمارش: $it" }
            )
        }

        FlowTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "یادداشت (اختیاری)",
            singleLine = false
        )

        val validLimitDays = JalaliCalendar.toEnglishDigits(limitDaysText)
            .filter { it.isDigit() }
            .take(4)
            .toIntOrNull()
            ?.takeIf { it in 1..FamilyOwnerEntity.MAX_LIMIT_DAYS }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                enabled = email.trim().isNotEmpty() && (!isLimited || validLimitDays != null),
                onClick = {
                    val cost = JalaliCalendar.parseAmountOrZero(costText)
                    val slots = JalaliCalendar.toEnglishDigits(maxSlotsText).filter { it.isDigit() }.toIntOrNull() ?: 5
                    onSave(
                        email,
                        label,
                        cost,
                        slots.coerceIn(1, 10),
                        createdEpochDay,
                        isActive,
                        notes,
                        isLimited,
                        validLimitDays ?: FamilyOwnerEntity.DEFAULT_LIMIT_DAYS
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentPurple,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existing == null) "ثبت فمیلی" else "ذخیره تغییرات", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OwnerLimitDialog(
    ownerSlot: OwnerWithSlots,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSetOrResetLimit: (durationDays: Int) -> Unit,
    onClearLimit: () -> Unit
) {
    val owner = ownerSlot.owner
    val isCurrentlyLimited = owner.isLimited
    val remainingDays = ownerSlot.limitRemainingDays ?: 0L
    val isReadyToRetest = ownerSlot.isLimitReadyToRetest

    var daysText by remember(owner.id, owner.limitDurationDays) {
        mutableStateOf((owner.limitDurationDays.takeIf { it in 1..FamilyOwnerEntity.MAX_LIMIT_DAYS } ?: FamilyOwnerEntity.DEFAULT_LIMIT_DAYS).toString())
    }
    val parsedDays = JalaliCalendar.toEnglishDigits(daysText)
        .filter { it.isDigit() }
        .take(4)
        .toIntOrNull()
        ?.takeIf { it in 1..FamilyOwnerEntity.MAX_LIMIT_DAYS }
    val previewEndText = parsedDays?.let { days ->
        runCatching {
            JalaliCalendar.epochDayToJalali(todayEpochDay + days.toLong()).formatReadable()
        }.getOrNull()
    }

    val dialogTitle = when {
        !isCurrentlyLimited -> "ثبت حالت لیمیت / فلگ"
        isReadyToRetest -> "فلگ شده • آماده تست مجدد"
        else -> "مدیریت وضعیت لیمیت / فلگ"
    }

    FlowDialogContainer(
        title = dialogTitle,
        subtitle = "${owner.ownerEmail} • تاثیری بر درآمد، سود یا اعضای فعلی ندارد.",
        onDismiss = onDismiss
    ) {
        if (isCurrentlyLimited) {
            val statusBg = if (isReadyToRetest) RetestBadgeBg else LimitBadgeBg
            val statusBorder = if (isReadyToRetest) RetestBadgeBorder else LimitBadgeBorder
            val statusAccent = if (isReadyToRetest) RetestBadgeText else LimitBadgeText
            val statusText = if (isReadyToRetest) {
                "دوره شمارش لیمیت تمام شده، اما این فمیلی همچنان در حالت فلگ/معلق باقی می‌ماند تا زمانی که «رفع لیمیت» را بزنید."
            } else {
                val remFa = JalaliCalendar.toPersianDigits(remainingDays.toString())
                val endDateStr = runCatching {
                    JalaliCalendar.epochDayToJalali(todayEpochDay + remainingDays).formatReadable()
                }.getOrNull()
                if (endDateStr != null) {
                    "این فمیلی در حالت لیمیت است ($remFa روز مانده • تا $endDateStr)."
                } else {
                    "این فمیلی در حالت لیمیت است ($remFa روز مانده)."
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusBg)
                    .border(1.dp, statusBorder, RoundedCornerShape(12.dp))
                    .padding(11.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isReadyToRetest) Icons.Rounded.Refresh else Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = statusAccent,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    color = statusAccent,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            }
        }

        FlowTextField(
            value = daysText,
            onValueChange = { raw ->
                daysText = raw
                    .filter { ch -> ch.isDigit() || ch in '۰'..'۹' || ch in '٠'..'٩' }
                    .take(4)
            },
            label = if (isCurrentlyLimited) "مدت جدید برای تمدید / ریست (روز)" else "تعداد روز لیمیت",
            placeholder = "30",
            keyboardType = KeyboardType.Number,
            supportingText = previewEndText?.let { "پایان شمارش معکوس: $it" }
        )

        val unselectedPresetBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (IsDarkTheme) 0.55f else 0.72f)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(7, 15, 30, 60).forEach { preset ->
                val isSelected = parsedDays == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) LimitBadgeBg else unselectedPresetBg)
                        .border(
                            1.dp,
                            if (isSelected) LimitBadgeBorder else GlassBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { daysText = preset.toString() }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${JalaliCalendar.toPersianDigits(preset.toString())} روز",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) LimitBadgeText else TextSecondary
                    )
                }
            }
        }

        if (isCurrentlyLimited) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onClearLimit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessChipBg,
                        contentColor = SuccessChipText
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("رفع لیمیت", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    enabled = parsedDays != null,
                    onClick = { parsedDays?.let(onSetOrResetLimit) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarningAmber,
                        contentColor = OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تمدید / ریست", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("بستن", color = TextSecondary)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("انصراف", color = TextSecondary)
                }
                Button(
                    enabled = parsedDays != null,
                    onClick = { parsedDays?.let(onSetOrResetLimit) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarningAmber,
                        contentColor = OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("فعال‌سازی لیمیت", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * دیالوگ کالیبراسیون دستی و تاریخچه پنجره متحرک ۳۰ روزه امتیاز سلامت و فاصله‌های اطمینان جیمیل
 */
@Composable
fun OwnerHealthDialog(
    ownerSlot: OwnerWithSlots,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSaveCalibration: (
        scoreEvents: List<OwnerScoreEvent>,
        isManualRest: Boolean,
        inviteRemainingDays: Int,
        removeToAddRemainingDays: Int,
        removeRemainingDays: Int,
        failedInviteRemainingDays: Int
    ) -> Unit
) {
    val owner = ownerSlot.owner
    val snap = ownerSlot.health

    var draftEvents by remember(owner.id) { mutableStateOf(snap.activeEvents.map { it.event }) }
    var isManualRest by remember(owner.id) { mutableStateOf(owner.isManualRest) }
    var manualPointsText by remember(owner.id) { mutableStateOf("1") }
    var manualDaysAgoText by remember(owner.id) { mutableStateOf("0") }
    var inviteGapText by remember(owner.id) { mutableStateOf(snap.inviteGapDays.toString()) }
    var removeToAddGapText by remember(owner.id) { mutableStateOf(snap.removeToAddGapDays.toString()) }
    var removeGapText by remember(owner.id) { mutableStateOf(snap.removeGapDays.toString()) }
    var failedInviteGapText by remember(owner.id) { mutableStateOf(snap.failedInviteGapDays.toString()) }

    fun parseIntClamped(raw: String, max: Int): Int =
        JalaliCalendar.toEnglishDigits(raw)
            .filter { it.isDigit() }
            .take(2)
            .toIntOrNull()
            ?.coerceIn(0, max) ?: 0

    fun cleanDigits(raw: String): String =
        raw.filter { ch -> ch.isDigit() || ch in '۰'..'۹' || ch in '٠'..'٩' }.take(2)

    val activeViews = remember(draftEvents, todayEpochDay) {
        draftEvents
            .mapNotNull { event ->
                val rem = GmailHealthEngine.daysUntilExpiry(event.epochDay, todayEpochDay)
                if (rem > 0L && event.points > 0) {
                    ActiveScoreEventView(
                        event = event,
                        daysUntilExpiry = rem.toInt()
                    )
                } else null
            }
            .sortedWith(compareBy<ActiveScoreEventView> { it.daysUntilExpiry }.thenByDescending { it.event.points })
    }
    val activeScore = activeViews.sumOf { it.event.points }.coerceIn(0, GmailHealthEngine.MAX_HEALTH_SCORE)
    val isAutoResting = activeScore >= GmailHealthEngine.REST_MODE_THRESHOLD
    val isEffectivelyResting = isAutoResting || isManualRest
    val nextDrop = remember(activeViews) { GmailHealthEngine.nextScoreDropFromViews(activeViews) }

    val parsedManualPoints = parseIntClamped(manualPointsText, 20)
    val parsedManualDaysAgo = parseIntClamped(manualDaysAgoText, GmailHealthEngine.MAX_PAST_EVENT_DAYS_AGO)
    val manualExpiryDaysPreview = (GmailHealthEngine.SCORE_EXPIRY_DAYS - parsedManualDaysAgo.toLong()).toInt()

    val scoreBg = when {
        isEffectivelyResting -> RestBadgeBg
        activeScore >= GmailHealthEngine.WARN_SCORE_THRESHOLD -> ScoreWarnBg
        else -> ScoreSafeBg
    }
    val scoreBorder = when {
        isEffectivelyResting -> RestBadgeBorder
        activeScore >= GmailHealthEngine.WARN_SCORE_THRESHOLD -> ScoreWarnBorder
        else -> ScoreSafeBorder
    }
    val scoreColor = when {
        isEffectivelyResting -> RestBadgeText
        activeScore >= GmailHealthEngine.WARN_SCORE_THRESHOLD -> ScoreWarnText
        else -> ScoreSafeText
    }

    FlowDialogContainer(
        title = "سلامت، امتیاز ۳۰ روزه و فاصله‌ها",
        subtitle = "${owner.ownerEmail} • هر امتیاز دقیقاً ۳۰ روز پس از تاریخ ثبت منقضی می‌شود",
        onDismiss = onDismiss
    ) {
        // خلاصه زنده امتیاز فعال ۳۰ روزه و کاهش بعدی
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(scoreBg)
                .border(1.dp, scoreBorder, RoundedCornerShape(13.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "امتیاز فعال: ${JalaliCalendar.toPersianDigits(activeScore.toString())}/۱۰",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scoreColor
                )
                val statusLabel = when {
                    isAutoResting -> "استراحت خودکار (۱۰+)"
                    isManualRest -> "استراحت دستی"
                    activeScore >= GmailHealthEngine.WARN_SCORE_THRESHOLD -> "نزدیک سقف"
                    else -> "وضعیت سالم"
                }
                Text(
                    text = statusLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
            }
            if (nextDrop != null) {
                Text(
                    text = nextDrop.fullHintText(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "بدون امتیاز فعال در پنجره ۳۰ روزه",
                    fontSize = 10.5.sp,
                    color = TextMuted
                )
            }
        }

        // بخش ۱: دکمه‌های سریع ثبت رویداد امروز
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "ثبت سریع رویداد امروز (انقضا پس از ۳۰ روز)",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickHealthEventButton(
                    modifier = Modifier.weight(1f),
                    title = "+۲ اد موفق",
                    subtitle = "فاصله ۳ روزه",
                    bg = ScoreSafeBg,
                    border = ScoreSafeBorder,
                    textColor = ScoreSafeText,
                    onClick = {
                        draftEvents = draftEvents + OwnerScoreEvent(
                            id = UUID.randomUUID().toString(),
                            epochDay = todayEpochDay,
                            points = 2,
                            reason = ScoreEventReason.ADD_SUCCESS
                        )
                        val cur = parseIntClamped(inviteGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        inviteGapText = maxOf(cur, GmailHealthEngine.INVITE_GAP_DAYS).toString()
                    }
                )
                QuickHealthEventButton(
                    modifier = Modifier.weight(1f),
                    title = "+۳ دعوت ناموفق",
                    subtitle = "فاصله ۵ روزه",
                    bg = LimitBadgeBg,
                    border = LimitBadgeBorder,
                    textColor = LimitBadgeText,
                    onClick = {
                        draftEvents = draftEvents + OwnerScoreEvent(
                            id = UUID.randomUUID().toString(),
                            epochDay = todayEpochDay,
                            points = 3,
                            reason = ScoreEventReason.FAILED_INVITE
                        )
                        val cur = parseIntClamped(failedInviteGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        failedInviteGapText = maxOf(cur, GmailHealthEngine.FAILED_INVITE_GAP_DAYS).toString()
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickHealthEventButton(
                    modifier = Modifier.weight(1f),
                    title = "+۴ ریموو عضو",
                    subtitle = "۷ روز اد / ۱۰ روز حذف",
                    bg = DangerRose.copy(alpha = if (IsDarkTheme) 0.18f else 0.12f),
                    border = DangerRose.copy(alpha = 0.55f),
                    textColor = DangerRose,
                    onClick = {
                        draftEvents = draftEvents + OwnerScoreEvent(
                            id = UUID.randomUUID().toString(),
                            epochDay = todayEpochDay,
                            points = 4,
                            reason = ScoreEventReason.ADMIN_REMOVE
                        )
                        val curAdd = parseIntClamped(removeToAddGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        val curRem = parseIntClamped(removeGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        removeToAddGapText = maxOf(curAdd, GmailHealthEngine.REMOVE_TO_ADD_GAP_DAYS).toString()
                        removeGapText = maxOf(curRem, GmailHealthEngine.REMOVE_GAP_DAYS).toString()
                    }
                )
                QuickHealthEventButton(
                    modifier = Modifier.weight(1f),
                    title = "+۲ لفت ممبر",
                    subtitle = "بدون فاصله حذف",
                    bg = CooldownChipBg,
                    border = CooldownChipBorder,
                    textColor = CooldownChipText,
                    onClick = {
                        draftEvents = draftEvents + OwnerScoreEvent(
                            id = UUID.randomUUID().toString(),
                            epochDay = todayEpochDay,
                            points = 2,
                            reason = ScoreEventReason.SELF_LEAVE
                        )
                    }
                )
            }
        }

        HorizontalDivider(color = FlowDivider)

        // بخش ۲: افزودن رویداد امتیاز دستی / گذشته (کالیبراسیون اولیه دقیق)
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                text = "افزودن امتیاز دستی / کالیبراسیون رویداد گذشته",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowTextField(
                    value = manualPointsText,
                    onValueChange = { manualPointsText = cleanDigits(it) },
                    label = "امتیاز (۱ تا ۲۰)",
                    placeholder = "1",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                FlowTextField(
                    value = manualDaysAgoText,
                    onValueChange = { manualDaysAgoText = cleanDigits(it) },
                    label = "چند روز پیش ثبت شده؟",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1.25f)
                )
            }
            val whenLabel = when (parsedManualDaysAgo) {
                0 -> "امروز"
                1 -> "دیروز"
                else -> "${JalaliCalendar.toPersianDigits(parsedManualDaysAgo.toString())} روز پیش"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$whenLabel • انقضا پس از ${JalaliCalendar.toPersianDigits(manualExpiryDaysPreview.toString())} روز",
                    fontSize = 10.5.sp,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = parsedManualPoints in 1..20,
                    onClick = {
                        draftEvents = draftEvents + OwnerScoreEvent(
                            id = UUID.randomUUID().toString(),
                            epochDay = todayEpochDay - parsedManualDaysAgo.toLong(),
                            points = parsedManualPoints,
                            reason = ScoreEventReason.MANUAL
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPurple,
                        contentColor = OnGradient
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("ثبت امتیاز", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        HorizontalDivider(color = FlowDivider)

        // بخش ۳: تاریخچه امتیازهای فعال ۳۰ روزه با امکان حذف تکی یا ریست کلی
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "امتیازهای فعال (${JalaliCalendar.toPersianDigits(activeViews.size.toString())} مورد)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                if (activeViews.isNotEmpty() || isManualRest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DangerRose.copy(alpha = if (IsDarkTheme) 0.16f else 0.1f))
                            .border(1.dp, DangerRose.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable {
                                draftEvents = emptyList()
                                isManualRest = false
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ریست همه امتیازها",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerRose
                        )
                    }
                }
            }

            if (activeViews.isEmpty()) {
                Text(
                    text = "هیچ امتیاز فعالی در ۳۰ روز اخیر وجود ندارد.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    activeViews.forEach { view ->
                        val ptsFa = JalaliCalendar.toPersianDigits(view.event.points.toString())
                        val remFa = JalaliCalendar.toPersianDigits(view.daysUntilExpiry.toString())
                        val reasonLabel = ScoreEventReason.persianLabel(view.event.reason)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceInset)
                                .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                                .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+$ptsFa $reasonLabel • $remFa روز تا کاهش",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    draftEvents = draftEvents.filterNot { it.id == view.event.id }
                                },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "حذف این امتیاز",
                                    tint = DangerRose,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // بخش ۴: سوییچ حالت استراحت دستی (جدا از استراحت خودکار امتیاز ۱۰+)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isEffectivelyResting) RestBadgeBg else SurfaceInset)
                .border(
                    1.dp,
                    if (isEffectivelyResting) RestBadgeBorder else GlassBorder,
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = if (isEffectivelyResting) RestBadgeText else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "قفل دستی حالت استراحت",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEffectivelyResting) RestBadgeText else TextPrimary
                    )
                    Text(
                        text = if (isAutoResting) {
                            "استراحت خودکار فعال است (با انقضای امتیاز زیر ۱۰ خودکار خارج می‌شود)"
                        } else {
                            "جدا از فلگ/معلق • با امتیاز ۱۰+ خودکار روشن می‌شود"
                        },
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }
            Switch(
                checked = isManualRest,
                onCheckedChange = { isManualRest = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnGradient,
                    checkedTrackColor = AccentPurple,
                    uncheckedThumbColor = SwitchUncheckedThumb,
                    uncheckedTrackColor = SwitchUncheckedTrack,
                    uncheckedBorderColor = GlassBorder
                )
            )
        }

        HorizontalDivider(color = FlowDivider)

        // بخش ۵: کالیبراسیون دستی فاصله‌های اطمینان (۰ تا ۳۰ روز)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "فاصله‌های اطمینان باقی‌مانده (روز • ۰ = آماده)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "هر روز تقویمی به‌طور خودکار ۱ روز از اعداد زیر کم می‌شود.",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowTextField(
                    value = inviteGapText,
                    onValueChange = { inviteGapText = cleanDigits(it) },
                    label = "بین دو دعوت (۳ روز)",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                FlowTextField(
                    value = failedInviteGapText,
                    onValueChange = { failedInviteGapText = cleanDigits(it) },
                    label = "دعوت ناموفق (۵ روز)",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowTextField(
                    value = removeToAddGapText,
                    onValueChange = { raw ->
                        val cleaned = cleanDigits(raw)
                        removeToAddGapText = cleaned
                        val v = parseIntClamped(cleaned, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        if (v > 0) {
                            removeGapText = (v + (GmailHealthEngine.REMOVE_GAP_DAYS - GmailHealthEngine.REMOVE_TO_ADD_GAP_DAYS))
                                .coerceAtMost(GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                                .toString()
                        } else {
                            val curRem = parseIntClamped(removeGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                            if (curRem > (GmailHealthEngine.REMOVE_GAP_DAYS - GmailHealthEngine.REMOVE_TO_ADD_GAP_DAYS)) {
                                removeGapText = "0"
                            }
                        }
                    },
                    label = "حذف تا افزودن (۷ روز)",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                FlowTextField(
                    value = removeGapText,
                    onValueChange = { raw ->
                        val cleaned = cleanDigits(raw)
                        removeGapText = cleaned
                        val v = parseIntClamped(cleaned, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                        val syncedAdd = (v - (GmailHealthEngine.REMOVE_GAP_DAYS - GmailHealthEngine.REMOVE_TO_ADD_GAP_DAYS))
                            .coerceAtLeast(0)
                        removeToAddGapText = syncedAdd.toString()
                    },
                    label = "بین دو حذف (۱۰ روز)",
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                onClick = {
                    onSaveCalibration(
                        activeViews.map { it.event },
                        isManualRest,
                        parseIntClamped(inviteGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS),
                        parseIntClamped(removeToAddGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS),
                        parseIntClamped(removeGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS),
                        parseIntClamped(failedInviteGapText, GmailHealthEngine.MAX_MANUAL_COOLDOWN_DAYS)
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = OnAccent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ذخیره تنظیمات سلامت", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuickHealthEventButton(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    bg: Color,
    border: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            fontSize = 9.5.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * دیالوگ هشدار ترکیبی پیش از افزودن عضو جدید (لیمیت/فلگ، حالت استراحت و فاصله‌های اطمینان)
 */
@Composable
fun OwnerAddWarningDialog(
    ownerSlot: OwnerWithSlots,
    onDismiss: () -> Unit,
    onProceed: () -> Unit
) {
    val owner = ownerSlot.owner
    val health = ownerSlot.health

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        iconContentColor = WarningAmber,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = WarningAmber
            )
        },
        title = {
            Text(
                text = "هشدار سلامت / محدودیت جیمیل",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "برای فمیلی ${owner.ownerEmail} هشدارهای زیر فعال است. آیا همچنان می‌خواهید عضو جدید اضافه کنید؟",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                if (owner.isLimited) {
                    val rem = ownerSlot.limitRemainingDays ?: 0L
                    val limitLine = if (rem > 0L) {
                        "فمیلی در حالت لیمیت / فلگ است (${JalaliCalendar.toPersianDigits(rem.toString())} روز مانده)"
                    } else {
                        "فمیلی همچنان فلگ / لیمیت است (آماده تست مجدد)"
                    }
                    WarningAlertPill(
                        text = limitLine,
                        bg = LimitBadgeBg,
                        border = LimitBadgeBorder,
                        textColor = LimitBadgeText
                    )
                }

                if (health.isResting) {
                    val scoreFa = JalaliCalendar.toPersianDigits(health.score.toString())
                    WarningAlertPill(
                        text = "حالت استراحت فعال است (امتیاز $scoreFa/۱۰)",
                        bg = RestBadgeBg,
                        border = RestBadgeBorder,
                        textColor = RestBadgeText
                    )
                }

                health.activeAddCooldownDetails.forEach { detail ->
                    WarningAlertPill(
                        text = detail.fullLabel,
                        bg = CooldownChipBg,
                        border = CooldownChipBorder,
                        textColor = CooldownChipText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onProceed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarningAmber,
                    contentColor = OnAccent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ادامه به هر حال", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun WarningAlertPill(
    text: String,
    bg: Color,
    border: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            lineHeight = 16.sp
        )
    }
}

/**
 * پیکر مودال جستجوپذیر برای انتخاب Family Owner بدون اسکرول طولانی ۲۰+ کارت داخل فرم
 */
@Composable
fun OwnerPickerModalDialog(
    title: String,
    ownerSlots: List<OwnerWithSlots>,
    selectedOwnerId: Long,
    onDismiss: () -> Unit,
    onSelect: (OwnerWithSlots) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(ownerSlots, search) {
        val q = search.trim()
        if (q.isBlank()) ownerSlots
        else ownerSlots.filter {
            it.owner.ownerEmail.contains(q, ignoreCase = true) ||
                it.owner.label.contains(q, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("جستجوی جیمیل یا عنوان فمیلی...", fontSize = 12.sp, color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (search.isNotBlank()) {
                    {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = TextSecondary, modifier = Modifier.size(16.dp))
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

            if (filtered.isEmpty()) {
                Text(
                    text = "فمیلی مطابقی پیدا نشد.",
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(filtered, key = { "pick_${it.owner.id}" }) { slot ->
                        val isSelected = slot.owner.id == selectedOwnerId
                        OwnerCompactSummaryCard(
                            ownerSlot = slot,
                            isSelected = isSelected,
                            showChevron = false,
                            onClick = { onSelect(slot) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerCompactSummaryCard(
    ownerSlot: OwnerWithSlots,
    isSelected: Boolean,
    showChevron: Boolean,
    onClick: (() -> Unit)? = null
) {
    val owner = ownerSlot.owner
    val health = ownerSlot.health
    val usedFa = JalaliCalendar.toPersianDigits(ownerSlot.usedSlots.toString())
    val maxFa = JalaliCalendar.toPersianDigits(owner.maxSlots.toString())
    val scoreFa = JalaliCalendar.toPersianDigits(health.score.toString())

    val borderCol = when {
        isSelected -> AccentBlue
        owner.isLimited -> LimitBadgeBorder
        health.isResting -> RestBadgeBorder
        else -> GlassBorder
    }
    val bgCol = when {
        isSelected -> AccentBlue.copy(alpha = if (IsDarkTheme) 0.16f else 0.1f)
        else -> SurfaceInset
    }
    val dotColor = when {
        !owner.isActive -> DangerRose
        owner.isLimited -> LimitBadgeText
        health.isResting -> RestBadgeText
        else -> ProfitGreen
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(bgCol)
            .border(1.dp, borderCol, RoundedCornerShape(13.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = owner.ownerEmail,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) AccentBlue else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (owner.label.isNotBlank()) {
                        Text(
                            text = owner.label,
                            fontSize = 10.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(BgDeep.copy(alpha = 0.65f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$usedFa/$maxFa",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (ownerSlot.isFull) WarningAmber else ProfitGreen
                    )
                }

                if (showChevron) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "تغییر فمیلی",
                        tint = AccentBlue,
                        modifier = Modifier.size(19.dp)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AccentBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // بج‌های وضعیت فعال (لیمیت، استراحت، امتیاز، فاصله اطمینان)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val scoreBg = when {
                health.isResting -> RestBadgeBg
                health.isWarningScore -> ScoreWarnBg
                else -> ScoreSafeBg
            }
            val scoreTextColor = when {
                health.isResting -> RestBadgeText
                health.isWarningScore -> ScoreWarnText
                else -> ScoreSafeText
            }
            MiniStatusChip(
                text = if (health.isResting) "استراحت • $scoreFa/۱۰" else "امتیاز $scoreFa/۱۰",
                bg = scoreBg,
                textColor = scoreTextColor
            )

            if (owner.isLimited) {
                val rem = ownerSlot.limitRemainingDays ?: 0L
                val limLabel = if (rem > 0L) {
                    "فلگ • ${JalaliCalendar.toPersianDigits(rem.toString())} روز"
                } else {
                    "فلگ • آماده تست"
                }
                MiniStatusChip(
                    text = limLabel,
                    bg = if (rem > 0L) LimitBadgeBg else RetestBadgeBg,
                    textColor = if (rem > 0L) LimitBadgeText else RetestBadgeText
                )
            }

            if (health.hasAddCooldown) {
                val dFa = JalaliCalendar.toPersianDigits(health.effectiveAddCooldownDays.toString())
                MiniStatusChip(
                    text = "فاصله افزودن: $dFa روز",
                    bg = CooldownChipBg,
                    textColor = CooldownChipText
                )
            }
        }
    }
}

@Composable
private fun MiniStatusChip(
    text: String,
    bg: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AddOrEditMemberDialog(
    title: String,
    ownerSlots: List<OwnerWithSlots>,
    preselectedOwner: OwnerWithSlots? = null,
    initialOwnerId: Long? = null,
    confirmedWarningOwnerId: Long? = null,
    existingForEdit: FamilyMemberEntity? = null,
    prefillForRenew: FamilyMemberEntity? = null,
    todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    onDismiss: () -> Unit,
    onSave: (
        ownerId: Long,
        memberEmail: String,
        telegramId: String,
        customerName: String,
        salePrice: Long,
        costPrice: Long,
        durationDays: Int,
        startEpochDay: Long,
        notes: String,
        hasWarranty: Boolean,
        warrantyDays: Int,
        recordHealthInvite: Boolean
    ) -> Unit
) {
    val source = existingForEdit ?: prefillForRenew
    val isNewMemberCreation = existingForEdit == null
    val defaultStart = when {
        existingForEdit != null -> existingForEdit.startEpochDay
        prefillForRenew != null -> maxOf(todayEpochDay, prefillForRenew.endEpochDay + 1L)
        else -> todayEpochDay
    }

    var selectedOwnerId by remember(preselectedOwner?.owner?.id, initialOwnerId, existingForEdit?.id, prefillForRenew?.id) {
        mutableLongStateOf(
            preselectedOwner?.owner?.id
                ?: initialOwnerId
                ?: source?.ownerId
                ?: ownerSlots.firstOrNull()?.owner?.id
                ?: 0L
        )
    }
    var memberEmail by remember(existingForEdit?.id, prefillForRenew?.id) { mutableStateOf(source?.memberEmail ?: "") }
    var telegramId by remember(existingForEdit?.id, prefillForRenew?.id) { mutableStateOf(source?.customerTelegramId ?: "") }
    var customerName by remember(existingForEdit?.id, prefillForRenew?.id) { mutableStateOf(source?.customerName ?: "") }
    var priceText by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf(
            if (existingForEdit != null) existingForEdit.salePrice.toString()
            else if ((source?.salePrice ?: 0L) > 0L) source?.salePrice.toString()
            else "290000"
        )
    }
    var costText by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf(if ((source?.costPrice ?: 0L) > 0L) source?.costPrice.toString() else "")
    }
    var durationText by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf((source?.durationDays ?: 30).toString())
    }
    var startEpochDay by remember(existingForEdit?.id, prefillForRenew?.id) { mutableLongStateOf(defaultStart) }
    var hasWarranty by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf(!(source?.isWithoutWarranty ?: false))
    }
    var warrantyDaysText by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf(
            when {
                source != null && !source.isWithoutWarranty -> source.effectiveWarrantyDays.toString()
                source != null -> source.durationDays.toString()
                else -> "30"
            }
        )
    }
    var notes by remember(existingForEdit?.id, prefillForRenew?.id) { mutableStateOf(existingForEdit?.notes ?: "") }
    // پیش‌فرض تیک خورده برای عضو جدید؛ برای تمدید اکانت موجود پیش‌فرض خاموش تا امتیاز اضافه نشود مگر کاربر بخواهد
    var recordHealthInvite by remember(existingForEdit?.id, prefillForRenew?.id) {
        mutableStateOf(existingForEdit == null && prefillForRenew == null)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showOwnerPicker by remember { mutableStateOf(false) }
    var showWarningConfirmDialog by remember { mutableStateOf(false) }

    val selectedOwnerSlot = remember(preselectedOwner, ownerSlots, selectedOwnerId) {
        preselectedOwner
            ?: ownerSlots.firstOrNull { it.owner.id == selectedOwnerId }
            ?: ownerSlots.firstOrNull()
    }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(priceText)
    val parsedDuration = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
    val parsedWarrantyDays = if (hasWarranty) {
        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: parsedDuration).coerceAtLeast(1)
    } else 0
    val dailyPreview = if (parsedPrice > 0L) (parsedPrice.toDouble() / parsedDuration).roundToLong() else 0L
    val endEpochPreview = startEpochDay + parsedDuration - 1L
    val warrantyEndPreview = startEpochDay + parsedWarrantyDays.coerceAtLeast(1) - 1L
    val elapsedDaysPreview = if (todayEpochDay >= startEpochDay) {
        (minOf(todayEpochDay, endEpochPreview) - startEpochDay + 1L).coerceAtLeast(0L)
    } else 0L
    val accruedToTodayPreview = if (elapsedDaysPreview >= parsedDuration.toLong()) {
        parsedPrice
    } else {
        ((parsedPrice.toDouble() * elapsedDaysPreview) / parsedDuration.toDouble()).roundToLong()
    }
    val fillPercentPreview = if (parsedPrice > 0L) {
        ((accruedToTodayPreview.toDouble() / parsedPrice.toDouble()) * 100.0).coerceIn(0.0, 100.0)
    } else 0.0

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = startEpochDay,
            title = "انتخاب تاریخ شروع اشتراک (حتی گذشته)",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                startEpochDay = it
                showDatePicker = false
            }
        )
    }

    if (showOwnerPicker && preselectedOwner == null) {
        OwnerPickerModalDialog(
            title = "انتخاب Family Owner",
            ownerSlots = ownerSlots,
            selectedOwnerId = selectedOwnerId,
            onDismiss = { showOwnerPicker = false },
            onSelect = { chosen ->
                selectedOwnerId = chosen.owner.id
                showOwnerPicker = false
            }
        )
    }

    if (showWarningConfirmDialog && selectedOwnerSlot != null) {
        OwnerAddWarningDialog(
            ownerSlot = selectedOwnerSlot,
            onDismiss = { showWarningConfirmDialog = false },
            onProceed = {
                showWarningConfirmDialog = false
                val cost = JalaliCalendar.parseAmountOrZero(costText)
                onSave(
                    selectedOwnerSlot.owner.id,
                    memberEmail,
                    telegramId,
                    customerName,
                    parsedPrice,
                    cost,
                    parsedDuration,
                    startEpochDay,
                    notes,
                    hasWarranty,
                    parsedWarrantyDays,
                    isNewMemberCreation && recordHealthInvite
                )
            }
        )
    }

    FlowDialogContainer(
        title = title,
        subtitle = "درآمد به صورت روزشمار از همان تاریخ شروع تا امروز و پایان اشتراک محاسبه می‌شود.",
        onDismiss = onDismiss
    ) {
        // Fix 1 & Fix 2 (Bug C):
        // اگر از کارت/شیت یک Owner خاص باز شده -> فقط هدر فشرده همان یک Owner
        // در غیر این صورت -> یک فیلد دراپ‌داون تک‌ردیفه که پیکر جستجوپذیر را باز می‌کند (بدون لیست طولانی ۲۰+ فمیلی!)
        if (selectedOwnerSlot != null) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = if (preselectedOwner != null) "فمیلی انتخاب‌شده" else "انتخاب Family Owner *",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                OwnerCompactSummaryCard(
                    ownerSlot = selectedOwnerSlot,
                    isSelected = true,
                    showChevron = preselectedOwner == null,
                    onClick = if (preselectedOwner == null) {
                        { showOwnerPicker = true }
                    } else null
                )
            }
        }

        FlowTextField(
            value = memberEmail,
            onValueChange = { memberEmail = it },
            label = "جیمیل Family Member *",
            placeholder = "member@gmail.com",
            keyboardType = KeyboardType.Email
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = telegramId,
                onValueChange = { telegramId = it },
                label = "آیدی تلگرام مشتری",
                placeholder = "@username",
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = "نام مشتری",
                placeholder = "اختیاری",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "قیمت فروش (تومان) *",
                placeholder = "290000 (یا 0 برای شخصی)",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1.3f)
            )
            FlowTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = "مدت (روز) *",
                placeholder = "30",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.75f)
            )
        }

        if (isNewMemberCreation) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (recordHealthInvite) ScoreSafeBg else SurfaceInset)
                    .border(
                        1.dp,
                        if (recordHealthInvite) ScoreSafeBorder else GlassBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { recordHealthInvite = !recordHealthInvite }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = recordHealthInvite,
                    onCheckedChange = { recordHealthInvite = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ProfitGreen,
                        checkmarkColor = OnGradient
                    )
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ثبت در امتیاز و فاصله اطمینان جیمیل (+۲)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (recordHealthInvite) ScoreSafeText else TextPrimary
                    )
                    Text(
                        text = "برای ثبت دستی اعضای قدیمی، تیک را بردارید",
                        fontSize = 9.5.sp,
                        color = TextMuted
                    )
                }
            }
        }

        FlowTextField(
            value = costText,
            onValueChange = { costText = it },
            label = "بهای تمام‌شده این اکانت (اختیاری - تومان)",
            placeholder = "۰",
            keyboardType = KeyboardType.Number
        )

        FlowDateSelectorField(
            label = "تاریخ شروع اشتراک (امکان ثبت تاریخ گذشته)",
            epochDay = startEpochDay,
            onClick = { showDatePicker = true }
        )

        // تنظیم گارانتی و مهلت گارانتی
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BgDeep.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hasWarranty) "دارای گارانتی (در فاکتور درج شود)" else "بدون گارانتی",
                fontSize = 13.sp,
                color = if (hasWarranty) ProfitGreen else DangerRose
            )
            Switch(
                checked = hasWarranty,
                onCheckedChange = { checked ->
                    hasWarranty = checked
                    if (checked && warrantyDaysText.isBlank()) {
                        warrantyDaysText = parsedDuration.toString()
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnGradient,
                    checkedTrackColor = AccentBlue,
                    uncheckedThumbColor = SwitchUncheckedThumb,
                    uncheckedTrackColor = SwitchUncheckedTrack,
                    uncheckedBorderColor = GlassBorder
                )
            )
        }

        if (hasWarranty) {
            FlowTextField(
                value = warrantyDaysText,
                onValueChange = { warrantyDaysText = it },
                label = "مهلت گارانتی (روز)",
                placeholder = parsedDuration.toString(),
                keyboardType = KeyboardType.Number
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AccentBlue.copy(alpha = 0.1f))
                .border(1.dp, AccentBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("درآمد بالقوه کل:", fontSize = 12.sp, color = TextSecondary)
                Text(JalaliCalendar.formatToman(parsedPrice), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("درآمد روزشمار:", fontSize = 12.sp, color = TextSecondary)
                Text("${JalaliCalendar.formatToman(dailyPreview)} / روز", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProfitGreen)
            }
            if (elapsedDaysPreview > 0L) {
                val daysFa = JalaliCalendar.toPersianDigits(elapsedDaysPreview.toString())
                val pctFa = JalaliCalendar.toPersianDigits(String.format(Locale.US, "%.1f", fillPercentPreview))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("محقق‌شده تا امروز ($daysFa روز):", fontSize = 12.sp, color = TextSecondary)
                    Text(
                        "${JalaliCalendar.formatToman(accruedToTodayPreview)} ($pctFa٪)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentBlue
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تاریخ انقضا:", fontSize = 12.sp, color = TextSecondary)
                Text(JalaliCalendar.epochDayToJalali(endEpochPreview).formatReadable(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentCyan)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("گارانتی فاکتور:", fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = if (hasWarranty) {
                        "${JalaliCalendar.toPersianDigits(parsedWarrantyDays.toString())} روزه (تا ${JalaliCalendar.epochDayToJalali(warrantyEndPreview).formatNumeric()})"
                    } else {
                        "بدون گارانتی"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasWarranty) ProfitGreen else DangerRose
                )
            }
        }

        FlowTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "یادداشت (اختیاری)",
            singleLine = false
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                enabled = selectedOwnerSlot != null && memberEmail.trim().isNotEmpty(),
                onClick = {
                    val targetSlot = selectedOwnerSlot ?: return@Button
                    val needsWarningConfirm = existingForEdit == null &&
                        prefillForRenew == null &&
                        targetSlot.hasAddWarnings &&
                        targetSlot.owner.id != confirmedWarningOwnerId
                    if (needsWarningConfirm) {
                        showWarningConfirmDialog = true
                    } else {
                        val cost = JalaliCalendar.parseAmountOrZero(costText)
                        onSave(
                            targetSlot.owner.id,
                            memberEmail,
                            telegramId,
                            customerName,
                            parsedPrice,
                            cost,
                            parsedDuration,
                            startEpochDay,
                            notes,
                            hasWarranty,
                            parsedWarrantyDays,
                            isNewMemberCreation && recordHealthInvite
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ذخیره اکانت", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MemberActionsDialog(
    item: MemberUiModel,
    onDismiss: () -> Unit,
    onIssueInvoice: () -> Unit,
    onReplaceSingle: () -> Unit,
    onRenew: () -> Unit,
    onRefund: () -> Unit,
    onReactivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val m = item.member
    val startJalali = JalaliCalendar.epochDayToJalali(m.startEpochDay).formatReadable()
    val endJalali = JalaliCalendar.epochDayToJalali(m.endEpochDay).formatReadable()
    val memberFillPercent = if (m.salePrice > 0L) {
        ((item.accruedSoFar.toDouble() / m.salePrice.toDouble()) * 100.0).coerceIn(0.0, 100.0)
    } else 0.0
    val memberFillFa = JalaliCalendar.toPersianDigits(String.format(Locale.US, "%.1f", memberFillPercent))
    val warrantyLabel = if (m.isWithoutWarranty) {
        "بدون گارانتی"
    } else {
        val wDays = m.effectiveWarrantyDays
        val wEnd = JalaliCalendar.epochDayToJalali(m.startEpochDay + wDays - 1L).formatNumeric()
        "${JalaliCalendar.toPersianDigits(wDays.toString())} روزه (تا $wEnd)"
    }

    FlowDialogContainer(
        title = m.memberEmail,
        subtitle = "فمیلی: ${item.ownerEmail}" + if (item.ownerLabel.isNotBlank()) " (${item.ownerLabel})" else "",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BgDeep.copy(alpha = 0.6f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DetailPair("شماره فاکتور", m.invoiceCode, AccentCyan)
            if (m.customerTelegramId.isNotBlank() || m.customerName.isNotBlank()) {
                val cust = listOf(m.customerName, m.customerTelegramId).filter { it.isNotBlank() }.joinToString(" • ")
                DetailPair("مشتری", cust, TextPrimary)
            }
            DetailPair("شروع تا انقضا", "$startJalali ← $endJalali", TextPrimary)
            DetailPair(
                "وضعیت گارانتی",
                warrantyLabel,
                if (m.isWithoutWarranty) DangerRose else ProfitGreen
            )
            DetailPair("درآمد بالقوه", JalaliCalendar.formatToman(m.salePrice), AccentPurple)
            DetailPair("محقق‌شده تا امروز", "${JalaliCalendar.formatToman(item.accruedSoFar)} ($memberFillFa٪)", ProfitGreen)
            if (item.replacementCount > 0) {
                DetailPair(
                    "تعداد جایگزینی گارانتی",
                    "${JalaliCalendar.toPersianDigits(item.replacementCount.toString())} مرتبه",
                    WarningAmber
                )
            }
            if (m.status == AccountStatus.REFUNDED) {
                DetailPair("وضعیت", "عودت وجه (${JalaliCalendar.formatToman(m.refundAmount)})", DangerRose)
            }
        }

        HorizontalDivider(color = FlowDivider)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionMenuRow(
                icon = Icons.Rounded.ReceiptLong,
                title = "صدور فاکتور @flowtechai",
                subtitle = "مشاهده و اشتراک‌گذاری فاکتور گرافیکی برای مشتری",
                accent = AccentBlue,
                onClick = onIssueInvoice
            )
            if (m.status == AccountStatus.ACTIVE) {
                ActionMenuRow(
                    icon = Icons.Rounded.SwapHoriz,
                    title = "جایگزینی گارانتی (انتقال به فمیلی دیگر)",
                    subtitle = "تاریخ شروع و درآمد روزشمار بدون تغییر حفظ می‌شود",
                    accent = AccentPurple,
                    onClick = onReplaceSingle
                )
                ActionMenuRow(
                    icon = Icons.Rounded.Refresh,
                    title = "تمدید سریع اشتراک",
                    subtitle = "ثبت دوره جدید بدون وارد کردن مجدد جیمیل",
                    accent = ProfitGreen,
                    onClick = onRenew
                )
                ActionMenuRow(
                    icon = Icons.Rounded.MoneyOff,
                    title = "عودت وجه (Refund) و توقف روزشمار",
                    subtitle = "توقف درآمد روزانه از تاریخ دلخواه و کسر مبلغ بازگشتی",
                    accent = WarningAmber,
                    onClick = onRefund
                )
            } else {
                ActionMenuRow(
                    icon = Icons.Rounded.Refresh,
                    title = "بازگردانی به حالت فعال",
                    subtitle = "لغو وضعیت عودت وجه و ادامه شمارش روزانه",
                    accent = ProfitGreen,
                    onClick = onReactivate
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BgDeep,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ویرایش", fontSize = 12.sp)
                }
                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRose.copy(alpha = 0.16f),
                        contentColor = DangerRose
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حذف", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailPair(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.11f))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
fun WarrantyMigrationDialog(
    title: String,
    subtitle: String,
    currentOwnerId: Long,
    availableOwnerSlots: List<OwnerWithSlots>,
    showDeactivateOldOption: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        targetOwnerId: Long?,
        newOwnerEmail: String,
        newOwnerLabel: String,
        newOwnerCost: Long,
        replacementCost: Long,
        replacedEpochDay: Long,
        reason: String,
        deactivateOld: Boolean
    ) -> Unit
) {
    val otherOwnerSlots = remember(availableOwnerSlots, currentOwnerId) {
        availableOwnerSlots.filter { it.owner.id != currentOwnerId && it.owner.isActive }
    }
    var mode by remember { mutableIntStateOf(if (otherOwnerSlots.isNotEmpty()) 0 else 1) }
    var selectedTargetId by remember { mutableLongStateOf(otherOwnerSlots.firstOrNull()?.owner?.id ?: 0L) }
    var showTargetPicker by remember { mutableStateOf(false) }
    var newOwnerEmail by remember { mutableStateOf("") }
    var newOwnerLabel by remember { mutableStateOf("") }
    var newOwnerCostText by remember { mutableStateOf("") }
    var replacementCostText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("پریدن اکانت Owner - گارانتی") }
    var replacedEpochDay by remember { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var deactivateOld by remember { mutableStateOf(showDeactivateOldOption) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedTargetSlot = remember(otherOwnerSlots, selectedTargetId) {
        otherOwnerSlots.firstOrNull { it.owner.id == selectedTargetId } ?: otherOwnerSlots.firstOrNull()
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = replacedEpochDay,
            title = "تاریخ انجام جایگزینی",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                replacedEpochDay = it
                showDatePicker = false
            }
        )
    }

    if (showTargetPicker && otherOwnerSlots.isNotEmpty()) {
        OwnerPickerModalDialog(
            title = "انتخاب Owner مقصد",
            ownerSlots = otherOwnerSlots,
            selectedOwnerId = selectedTargetId,
            onDismiss = { showTargetPicker = false },
            onSelect = { chosen ->
                selectedTargetId = chosen.owner.id
                showTargetPicker = false
            }
        )
    }

    FlowDialogContainer(
        title = title,
        subtitle = subtitle,
        onDismiss = onDismiss
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BgDeep.copy(alpha = 0.7f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("فمیلی موجود" to 0, "ساخت Owner جدید" to 1).forEach { (label, idx) ->
                val enabled = idx == 1 || otherOwnerSlots.isNotEmpty()
                val selected = mode == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) AccentPurple else Color.Transparent)
                        .clickable(enabled = enabled) { mode = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            selected -> OnGradient
                            enabled -> TextSecondary
                            else -> TextMuted
                        }
                    )
                }
            }
        }

        if (mode == 0 && selectedTargetSlot != null) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("انتخاب Owner مقصد:", fontSize = 12.sp, color = TextSecondary)
                OwnerCompactSummaryCard(
                    ownerSlot = selectedTargetSlot,
                    isSelected = true,
                    showChevron = true,
                    onClick = { showTargetPicker = true }
                )
            }
        } else {
            FlowTextField(
                value = newOwnerEmail,
                onValueChange = { newOwnerEmail = it },
                label = "جیمیل Family Owner جدید *",
                placeholder = "new.owner@gmail.com",
                keyboardType = KeyboardType.Email
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowTextField(
                    value = newOwnerLabel,
                    onValueChange = { newOwnerLabel = it },
                    label = "عنوان فمیلی جدید",
                    modifier = Modifier.weight(1f)
                )
                FlowTextField(
                    value = newOwnerCostText,
                    onValueChange = { newOwnerCostText = it },
                    label = "هزینه خرید Owner",
                    placeholder = "۰",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        FlowTextField(
            value = replacementCostText,
            onValueChange = { replacementCostText = it },
            label = "هزینه جانبی گارانتی (اختیاری - تومان)",
            placeholder = "۰ (از سود خالص کسر می‌شود)",
            keyboardType = KeyboardType.Number
        )

        FlowTextField(
            value = reason,
            onValueChange = { reason = it },
            label = "علت جایگزینی",
            placeholder = "مثلاً پریدن فمیلی"
        )

        FlowDateSelectorField(
            label = "تاریخ جایگزینی",
            epochDay = replacedEpochDay,
            onClick = { showDatePicker = true }
        )

        if (showDeactivateOldOption) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { deactivateOld = !deactivateOld },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = deactivateOld,
                    onCheckedChange = { deactivateOld = it },
                    colors = CheckboxDefaults.colors(checkedColor = WarningAmber)
                )
                Text(
                    text = "غیرفعال کردن Owner قبلی پس از انتقال",
                    fontSize = 12.sp,
                    color = TextPrimary
                )
            }
        }

        val canSubmit = if (mode == 0) selectedTargetSlot != null else newOwnerEmail.trim().isNotEmpty()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                enabled = canSubmit,
                onClick = {
                    onConfirm(
                        if (mode == 0) selectedTargetSlot?.owner?.id else null,
                        newOwnerEmail,
                        newOwnerLabel,
                        JalaliCalendar.parseAmountOrZero(newOwnerCostText),
                        JalaliCalendar.parseAmountOrZero(replacementCostText),
                        replacedEpochDay,
                        reason,
                        deactivateOld
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = OnGradient),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("انجام جایگزینی", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RemovalReasonSelector(
    ownerSlot: OwnerWithSlots?,
    selectedReason: MemberRemovalReason,
    noImpactLabel: String,
    onSelect: (MemberRemovalReason) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        val removeGap = ownerSlot?.health?.removeGapDays ?: 0
        if (removeGap > 0) {
            val daysFa = JalaliCalendar.toPersianDigits(removeGap.toString())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(LimitBadgeBg)
                    .border(1.dp, LimitBadgeBorder, RoundedCornerShape(11.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = LimitBadgeText,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "هشدار فاصله اطمینان بین دو حذف: $daysFa روز مانده (امکان ادامه در صورت نیاز وجود دارد)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LimitBadgeText,
                    lineHeight = 16.sp
                )
            }
        }

        Text(
            text = "تاثیر روی امتیاز و فاصله اطمینان فمیلی:",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        RemovalReasonOptionRow(
            selected = selectedReason == MemberRemovalReason.ADMIN_REMOVAL,
            title = "ریموو توسط ما (+۴ امتیاز)",
            subtitle = "فعال‌سازی ۷ روز فاصله افزودن / ۱۰ روز فاصله حذف",
            accent = DangerRose,
            onClick = { onSelect(MemberRemovalReason.ADMIN_REMOVAL) }
        )

        RemovalReasonOptionRow(
            selected = selectedReason == MemberRemovalReason.MEMBER_SELF_LEAVE,
            title = "لفت دادن خود ممبر (+۲ امتیاز)",
            subtitle = "بدون اعمال فاصله ۷ یا ۱۰ روزه حذف",
            accent = AccentBlue,
            onClick = { onSelect(MemberRemovalReason.MEMBER_SELF_LEAVE) }
        )

        RemovalReasonOptionRow(
            selected = selectedReason == MemberRemovalReason.NO_HEALTH_IMPACT,
            title = noImpactLabel,
            subtitle = "مناسب اصلاح اشتباه تایپی یا ثبت نادرست",
            accent = TextSecondary,
            onClick = { onSelect(MemberRemovalReason.NO_HEALTH_IMPACT) }
        )
    }
}

@Composable
private fun RemovalReasonOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) accent.copy(alpha = if (IsDarkTheme) 0.16f else 0.1f) else SurfaceInset)
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.6f) else GlassBorder,
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = accent,
                unselectedColor = TextMuted
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun RemoveMemberDialog(
    item: MemberUiModel,
    ownerSlot: OwnerWithSlots?,
    onDismiss: () -> Unit,
    onConfirm: (reason: MemberRemovalReason) -> Unit
) {
    var selectedReason by remember(item.member.id) {
        mutableStateOf(
            if (item.isActiveToday) MemberRemovalReason.ADMIN_REMOVAL
            else MemberRemovalReason.NO_HEALTH_IMPACT
        )
    }

    FlowDialogContainer(
        title = "حذف اکانت ممبر",
        subtitle = "${item.member.memberEmail} • درآمد ثبت‌شده این اکانت از گزارش‌ها حذف خواهد شد.",
        onDismiss = onDismiss
    ) {
        RemovalReasonSelector(
            ownerSlot = ownerSlot,
            selectedReason = selectedReason,
            noImpactLabel = "حذف بدون اثر روی امتیاز",
            onSelect = { selectedReason = it }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                onClick = { onConfirm(selectedReason) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRose,
                    contentColor = OnGradient
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("حذف قطعی", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RefundMemberDialog(
    item: MemberUiModel,
    ownerSlot: OwnerWithSlots?,
    onDismiss: () -> Unit,
    onConfirm: (
        refundAmount: Long,
        stoppedEpochDay: Long,
        note: String,
        removalReason: MemberRemovalReason
    ) -> Unit
) {
    val remainingValue = (item.member.salePrice - item.accruedSoFar).coerceAtLeast(0L)
    var refundText by remember(item.member.id) { mutableStateOf(remainingValue.toString()) }
    var stoppedEpochDay by remember(item.member.id) { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var note by remember(item.member.id) { mutableStateOf("") }
    var selectedReason by remember(item.member.id) {
        mutableStateOf(
            if (item.isActiveToday) MemberRemovalReason.ADMIN_REMOVAL
            else MemberRemovalReason.NO_HEALTH_IMPACT
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = stoppedEpochDay,
            title = "تاریخ توقف و عودت وجه",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                stoppedEpochDay = it
                showDatePicker = false
            }
        )
    }

    FlowDialogContainer(
        title = "عودت وجه و توقف اکانت",
        subtitle = "${item.member.memberEmail} • کل مبلغ: ${JalaliCalendar.formatToman(item.member.salePrice)}",
        onDismiss = onDismiss
    ) {
        FlowTextField(
            value = refundText,
            onValueChange = { refundText = it },
            label = "مبلغ بازگشتی به مشتری (تومان)",
            placeholder = remainingValue.toString(),
            keyboardType = KeyboardType.Number,
            supportingText = "پیشنهاد بر اساس روزهای باقی‌مانده: ${JalaliCalendar.formatToman(remainingValue)}"
        )

        FlowDateSelectorField(
            label = "تاریخ توقف شمارش روزانه",
            epochDay = stoppedEpochDay,
            onClick = { showDatePicker = true }
        )

        RemovalReasonSelector(
            ownerSlot = ownerSlot,
            selectedReason = selectedReason,
            noImpactLabel = "توقف بدون اثر روی امتیاز",
            onSelect = { selectedReason = it }
        )

        FlowTextField(
            value = note,
            onValueChange = { note = it },
            label = "توضیحات (اختیاری)"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                onClick = {
                    onConfirm(
                        JalaliCalendar.parseAmountOrZero(refundText),
                        stoppedEpochDay,
                        note,
                        selectedReason
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ثبت عودت وجه", fontWeight = FontWeight.Bold)
            }
        }
    }
}
