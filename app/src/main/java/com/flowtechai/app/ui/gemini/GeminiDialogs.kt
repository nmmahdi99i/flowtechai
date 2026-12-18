package com.flowtechai.app.ui.gemini

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.flowtechai.app.ui.components.FlowDateSelectorField
import com.flowtechai.app.ui.components.FlowTextField
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.ProfitGreen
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
    onSave: (
        email: String,
        label: String,
        cost: Long,
        maxSlots: Int,
        createdEpochDay: Long,
        isActive: Boolean,
        notes: String
    ) -> Unit
) {
    var email by remember { mutableStateOf(existing?.ownerEmail ?: "") }
    var label by remember { mutableStateOf(existing?.label ?: "") }
    var costText by remember { mutableStateOf(if ((existing?.ownerCost ?: 0L) > 0L) existing?.ownerCost.toString() else "") }
    var maxSlotsText by remember { mutableStateOf((existing?.maxSlots ?: 5).toString()) }
    var createdEpochDay by remember { mutableLongStateOf(existing?.createdEpochDay ?: JalaliCalendar.todayEpochDay()) }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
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
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AccentBlue
                    )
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
                enabled = email.trim().isNotEmpty(),
                onClick = {
                    val cost = JalaliCalendar.parseAmountOrZero(costText)
                    val slots = JalaliCalendar.toEnglishDigits(maxSlotsText).filter { it.isDigit() }.toIntOrNull() ?: 5
                    onSave(email, label, cost, slots.coerceIn(1, 10), createdEpochDay, isActive, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existing == null) "ثبت فمیلی" else "ذخیره تغییرات", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AddOrEditMemberDialog(
    title: String,
    owners: List<FamilyOwnerEntity>,
    initialOwnerId: Long?,
    existingForEdit: FamilyMemberEntity? = null,
    prefillForRenew: FamilyMemberEntity? = null,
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
        warrantyDays: Int
    ) -> Unit
) {
    val source = existingForEdit ?: prefillForRenew
    val today = remember { JalaliCalendar.todayEpochDay() }
    val defaultStart = when {
        existingForEdit != null -> existingForEdit.startEpochDay
        prefillForRenew != null -> maxOf(today, prefillForRenew.endEpochDay + 1L)
        else -> today
    }

    var selectedOwnerId by remember {
        mutableLongStateOf(
            initialOwnerId ?: source?.ownerId ?: owners.firstOrNull()?.id ?: 0L
        )
    }
    var memberEmail by remember { mutableStateOf(source?.memberEmail ?: "") }
    var telegramId by remember { mutableStateOf(source?.customerTelegramId ?: "") }
    var customerName by remember { mutableStateOf(source?.customerName ?: "") }
    var priceText by remember {
        mutableStateOf(
            if (existingForEdit != null) existingForEdit.salePrice.toString()
            else if ((source?.salePrice ?: 0L) > 0L) source?.salePrice.toString()
            else "290000"
        )
    }
    var costText by remember { mutableStateOf(if ((source?.costPrice ?: 0L) > 0L) source?.costPrice.toString() else "") }
    var durationText by remember { mutableStateOf((source?.durationDays ?: 30).toString()) }
    var startEpochDay by remember { mutableLongStateOf(defaultStart) }
    var hasWarranty by remember { mutableStateOf(!(source?.isWithoutWarranty ?: false)) }
    var warrantyDaysText by remember {
        mutableStateOf(
            when {
                source != null && !source.isWithoutWarranty -> source.effectiveWarrantyDays.toString()
                source != null -> source.durationDays.toString()
                else -> "30"
            }
        )
    }
    var notes by remember { mutableStateOf(existingForEdit?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(priceText)
    val parsedDuration = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
    val parsedWarrantyDays = if (hasWarranty) {
        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: parsedDuration).coerceAtLeast(1)
    } else 0
    val dailyPreview = if (parsedPrice > 0L) (parsedPrice.toDouble() / parsedDuration).roundToLong() else 0L
    val endEpochPreview = startEpochDay + parsedDuration - 1L
    val warrantyEndPreview = startEpochDay + parsedWarrantyDays.coerceAtLeast(1) - 1L
    val elapsedDaysPreview = if (today >= startEpochDay) {
        (minOf(today, endEpochPreview) - startEpochDay + 1L).coerceAtLeast(0L)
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

    FlowDialogContainer(
        title = title,
        subtitle = "درآمد به صورت روزشمار از همان تاریخ شروع تا امروز و پایان اشتراک محاسبه می‌شود.",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("انتخاب Family Owner *", fontSize = 12.sp, color = TextSecondary)
            owners.forEach { owner ->
                val isSelected = owner.id == selectedOwnerId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AccentBlue.copy(alpha = 0.16f) else BgDeep.copy(alpha = 0.5f))
                        .border(
                            1.dp,
                            if (isSelected) AccentBlue else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedOwnerId = owner.id }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = owner.ownerEmail,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) AccentBlue else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (owner.label.isNotBlank()) {
                            Text(text = owner.label, fontSize = 10.sp, color = TextMuted)
                        }
                    }
                    if (isSelected) {
                        Text("انتخاب‌شده", fontSize = 10.sp, color = AccentBlue, fontWeight = FontWeight.Bold)
                    }
                }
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
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AccentBlue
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
                enabled = selectedOwnerId > 0L && memberEmail.trim().isNotEmpty(),
                onClick = {
                    val cost = JalaliCalendar.parseAmountOrZero(costText)
                    onSave(
                        selectedOwnerId,
                        memberEmail,
                        telegramId,
                        customerName,
                        parsedPrice,
                        cost,
                        parsedDuration,
                        startEpochDay,
                        notes,
                        hasWarranty,
                        parsedWarrantyDays
                    )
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
    availableOwners: List<FamilyOwnerEntity>,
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
    val otherOwners = remember(availableOwners, currentOwnerId) {
        availableOwners.filter { it.id != currentOwnerId && it.isActive }
    }
    var mode by remember { mutableIntStateOf(if (otherOwners.isNotEmpty()) 0 else 1) }
    var selectedTargetId by remember { mutableLongStateOf(otherOwners.firstOrNull()?.id ?: 0L) }
    var newOwnerEmail by remember { mutableStateOf("") }
    var newOwnerLabel by remember { mutableStateOf("") }
    var newOwnerCostText by remember { mutableStateOf("") }
    var replacementCostText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("پریدن اکانت Owner - گارانتی") }
    var replacedEpochDay by remember { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var deactivateOld by remember { mutableStateOf(showDeactivateOldOption) }
    var showDatePicker by remember { mutableStateOf(false) }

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
                val enabled = idx == 1 || otherOwners.isNotEmpty()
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
                            selected -> Color.White
                            enabled -> TextSecondary
                            else -> TextMuted
                        }
                    )
                }
            }
        }

        if (mode == 0 && otherOwners.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("انتخاب Owner مقصد:", fontSize = 12.sp, color = TextSecondary)
                otherOwners.forEach { owner ->
                    val isSel = owner.id == selectedTargetId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) AccentBlue.copy(alpha = 0.16f) else BgDeep.copy(alpha = 0.5f))
                            .border(1.dp, if (isSel) AccentBlue else GlassBorder, RoundedCornerShape(12.dp))
                            .clickable { selectedTargetId = owner.id }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = owner.ownerEmail,
                            fontSize = 12.sp,
                            color = if (isSel) AccentBlue else TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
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

        val canSubmit = if (mode == 0) selectedTargetId > 0L else newOwnerEmail.trim().isNotEmpty()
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
                        if (mode == 0) selectedTargetId else null,
                        newOwnerEmail,
                        newOwnerLabel,
                        JalaliCalendar.parseAmountOrZero(newOwnerCostText),
                        JalaliCalendar.parseAmountOrZero(replacementCostText),
                        replacedEpochDay,
                        reason,
                        deactivateOld
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("انجام جایگزینی", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RefundMemberDialog(
    item: MemberUiModel,
    onDismiss: () -> Unit,
    onConfirm: (refundAmount: Long, stoppedEpochDay: Long, note: String) -> Unit
) {
    val remainingValue = (item.member.salePrice - item.accruedSoFar).coerceAtLeast(0L)
    var refundText by remember { mutableStateOf(remainingValue.toString()) }
    var stoppedEpochDay by remember { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var note by remember { mutableStateOf("") }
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
                    onConfirm(JalaliCalendar.parseAmountOrZero(refundText), stoppedEpochDay, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ثبت عودت وجه", fontWeight = FontWeight.Bold)
            }
        }
    }
}
