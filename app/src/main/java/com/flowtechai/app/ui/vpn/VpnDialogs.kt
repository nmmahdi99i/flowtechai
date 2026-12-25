package com.flowtechai.app.ui.vpn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.ui.components.FlowDateSelectorField
import com.flowtechai.app.ui.components.FlowTextField
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.SwitchUncheckedThumb
import com.flowtechai.app.ui.theme.SwitchUncheckedTrack
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.util.JalaliCalendar

@Composable
private fun VpnDialogShell(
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
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
                }
            }
            content()
        }
    }
}

/**
 * دیالوگ تعریف یا ویرایش پلن فیلترشکن (همراه با تنظیمات گارانتی و مهلت پیش‌فرض)
 */
@Composable
fun AddOrEditVpnPlanDialog(
    existing: VpnPlanEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        volumeGb: Int,
        defaultSalePrice: Long,
        defaultProfit: Long,
        defaultDurationDays: Int,
        hasWarranty: Boolean,
        defaultWarrantyDays: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var volumeText by remember { mutableStateOf(existing?.volumeGb?.toString() ?: "") }
    var priceText by remember { mutableStateOf(existing?.defaultSalePrice?.toString() ?: "") }
    var profitText by remember { mutableStateOf(existing?.defaultProfit?.toString() ?: "") }
    var durationText by remember { mutableStateOf((existing?.defaultDurationDays ?: 30).toString()) }
    var hasWarranty by remember { mutableStateOf(!(existing?.isWithoutWarranty ?: false)) }
    var warrantyDaysText by remember {
        mutableStateOf(
            when {
                existing != null && !existing.isWithoutWarranty -> existing.effectiveDefaultWarrantyDays.toString()
                existing != null -> existing.defaultDurationDays.toString()
                else -> "30"
            }
        )
    }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(priceText)
    val parsedProfit = JalaliCalendar.parseAmountOrZero(profitText)
    val parsedVolume = JalaliCalendar.toEnglishDigits(volumeText).filter { it.isDigit() }.toIntOrNull() ?: 0
    val impliedBuyCost = (parsedPrice - parsedProfit).coerceAtLeast(0L)

    VpnDialogShell(
        title = if (existing == null) "افزودن پلن فیلترشکن" else "ویرایش پلن فیلترشکن",
        subtitle = "قیمت فروش، سود و گارانتی پیش‌فرض پلن را تعیین کنید (موقع فروش قابل تغییر است).",
        onDismiss = onDismiss
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = volumeText,
                onValueChange = {
                    volumeText = it
                    if (existing == null) {
                        val v = JalaliCalendar.toEnglishDigits(it).filter { ch -> ch.isDigit() }.toIntOrNull()
                        if (v != null && v > 0) {
                            name = "فیلترشکن ${JalaliCalendar.toPersianDigits(v.toString())} گیگ"
                        }
                    }
                },
                label = "حجم (گیگ) *",
                placeholder = "50",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.85f)
            )
            FlowTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = "مدت (روز)",
                placeholder = "30",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.85f)
            )
        }

        FlowTextField(
            value = name,
            onValueChange = { name = it },
            label = "عنوان پلن *",
            placeholder = "مثلاً فیلترشکن ۵۰ گیگ"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "قیمت فروش (تومان) *",
                placeholder = "210000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = profitText,
                onValueChange = { profitText = it },
                label = "سود شما (تومان) *",
                placeholder = "105000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        // تنظیم گارانتی پیش‌فرض پلن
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
                text = if (hasWarranty) "دارای گارانتی (پیش‌فرض پلن)" else "بدون گارانتی (پیش‌فرض پلن)",
                fontSize = 13.sp,
                color = if (hasWarranty) ProfitGreen else DangerRose
            )
            Switch(
                checked = hasWarranty,
                onCheckedChange = { checked ->
                    hasWarranty = checked
                    if (checked && warrantyDaysText.isBlank()) {
                        warrantyDaysText = durationText.ifBlank { "30" }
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
                label = "مهلت گارانتی پیش‌فرض (روز)",
                placeholder = durationText.ifBlank { "30" },
                keyboardType = KeyboardType.Number,
                supportingText = "هنگام ثبت فروش به‌طور خودکار پر می‌شود و قابل ویرایش است."
            )
        }

        if (parsedPrice > 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentPurple.copy(alpha = 0.12f))
                    .border(1.dp, AccentPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("بهای خرید محاسبه‌شده:", fontSize = 11.sp, color = TextSecondary)
                Text(JalaliCalendar.formatToman(impliedBuyCost), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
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
                enabled = parsedVolume > 0 && parsedPrice > 0L,
                onClick = {
                    val dur = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
                    val warDays = if (hasWarranty) {
                        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: dur).coerceAtLeast(1)
                    } else 0
                    onSave(name, parsedVolume, parsedPrice, parsedProfit, dur, hasWarranty, warDays)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = OnGradient),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existing == null) "افزودن پلن" else "ذخیره پلن", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * دیالوگ ثبت یا ویرایش فروش فیلترشکن (سود آنی + وراثت گارانتی از پلن و امکان تغییر دستی)
 */
@Composable
fun AddOrEditVpnSaleDialog(
    plans: List<VpnPlanEntity>,
    preselectedPlan: VpnPlanEntity?,
    existingSale: VpnSaleEntity?,
    onDismiss: () -> Unit,
    onSave: (
        planId: Long?,
        planName: String,
        volumeGb: Int,
        salePrice: Long,
        profit: Long,
        durationDays: Int,
        saleEpochDay: Long,
        accountIdentifier: String,
        customerTelegramId: String,
        customerName: String,
        notes: String,
        hasWarranty: Boolean,
        warrantyDays: Int
    ) -> Unit
) {
    val initialPlan = preselectedPlan ?: plans.firstOrNull { it.id == existingSale?.planId } ?: plans.firstOrNull()

    var selectedPlanId by remember { mutableStateOf(existingSale?.planId ?: initialPlan?.id) }
    var planName by remember { mutableStateOf(existingSale?.planName ?: initialPlan?.name ?: "فیلترشکن") }
    var volumeText by remember { mutableStateOf((existingSale?.volumeGb ?: initialPlan?.volumeGb ?: 30).toString()) }
    var salePriceText by remember { mutableStateOf((existingSale?.salePrice ?: initialPlan?.defaultSalePrice ?: 0L).let { if (it > 0L) it.toString() else "" }) }
    var profitText by remember { mutableStateOf((existingSale?.profit ?: initialPlan?.defaultProfit ?: 0L).let { if (it > 0L) it.toString() else "" }) }
    var durationText by remember { mutableStateOf((existingSale?.durationDays ?: initialPlan?.defaultDurationDays ?: 30).toString()) }
    var saleEpochDay by remember { mutableLongStateOf(existingSale?.saleEpochDay ?: JalaliCalendar.todayEpochDay()) }
    var accountIdentifier by remember { mutableStateOf(existingSale?.accountIdentifier ?: "") }
    var customerTelegramId by remember { mutableStateOf(existingSale?.customerTelegramId ?: "") }
    var customerName by remember { mutableStateOf(existingSale?.customerName ?: "") }
    var hasWarranty by remember {
        mutableStateOf(!(existingSale?.isWithoutWarranty ?: initialPlan?.isWithoutWarranty ?: false))
    }
    var warrantyDaysText by remember {
        mutableStateOf(
            when {
                existingSale != null -> (if (existingSale.isWithoutWarranty) existingSale.durationDays else existingSale.effectiveWarrantyDays).toString()
                initialPlan != null -> (if (initialPlan.isWithoutWarranty) initialPlan.defaultDurationDays else initialPlan.effectiveDefaultWarrantyDays).toString()
                else -> "30"
            }
        )
    }
    var notes by remember { mutableStateOf(existingSale?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(salePriceText)
    val parsedProfit = JalaliCalendar.parseAmountOrZero(profitText)
    val parsedVolume = (JalaliCalendar.toEnglishDigits(volumeText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
    val parsedDuration = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
    val parsedWarrantyDays = if (hasWarranty) {
        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: parsedDuration).coerceAtLeast(1)
    } else 0
    val endEpochPreview = saleEpochDay + parsedDuration - 1L
    val warrantyEndPreview = saleEpochDay + parsedWarrantyDays.coerceAtLeast(1) - 1L

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = saleEpochDay,
            title = "تاریخ فروش فیلترشکن (امکان تاریخ گذشته)",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                saleEpochDay = it
                showDatePicker = false
            }
        )
    }

    VpnDialogShell(
        title = if (existingSale == null) "ثبت فروش فیلترشکن" else "ویرایش فروش فیلترشکن",
        subtitle = "سود این فروش به صورت آنی و کامل در همان تاریخ ثبت می‌شود.",
        onDismiss = onDismiss
    ) {
        if (plans.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("انتخاب سریع پلن:", fontSize = 12.sp, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    plans.forEach { plan ->
                        val isSel = plan.id == selectedPlanId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) AccentPurple else BgDeep.copy(alpha = 0.7f))
                                .border(
                                    1.dp,
                                    if (isSel) AccentBlue else GlassBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedPlanId = plan.id
                                    planName = plan.name
                                    volumeText = plan.volumeGb.toString()
                                    salePriceText = plan.defaultSalePrice.toString()
                                    profitText = plan.defaultProfit.toString()
                                    durationText = plan.defaultDurationDays.toString()
                                    hasWarranty = !plan.isWithoutWarranty
                                    warrantyDaysText = (if (plan.isWithoutWarranty) plan.defaultDurationDays else plan.effectiveDefaultWarrantyDays).toString()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "${JalaliCalendar.toPersianDigits(plan.volumeGb.toString())} گیگ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) OnGradient else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = salePriceText,
                onValueChange = { salePriceText = it },
                label = "قیمت فروش (تومان) *",
                placeholder = "140000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = profitText,
                onValueChange = { profitText = it },
                label = "سود خالص شما *",
                placeholder = "70000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = volumeText,
                onValueChange = { volumeText = it },
                label = "حجم (گیگ)",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = "مدت اعتبار (روز)",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        FlowTextField(
            value = accountIdentifier,
            onValueChange = { accountIdentifier = it },
            label = "نام کانفیگ / آیدی اکانت (برای فاکتور)",
            placeholder = "مثلاً flow_user_30g"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = customerTelegramId,
                onValueChange = { customerTelegramId = it },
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

        FlowDateSelectorField(
            label = "تاریخ فروش (قابل تنظیم برای روزهای گذشته)",
            epochDay = saleEpochDay,
            onClick = { showDatePicker = true }
        )

        // وضعیت و مهلت گارانتی این فروش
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
                label = "مهلت گارانتی این فروش (روز)",
                placeholder = parsedDuration.toString(),
                keyboardType = KeyboardType.Number
            )
        }

        // کارت پیش‌نمایش سود آنی، انقضا و گارانتی
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AccentPurple.copy(alpha = 0.12f))
                .border(1.dp, AccentPurple.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("سود آنی ثبت‌شده:", fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = JalaliCalendar.formatToman(parsedProfit, showPlus = true),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfitGreen
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("تاریخ انقضا:", fontSize = 11.sp, color = TextSecondary)
                Text(JalaliCalendar.epochDayToJalali(endEpochPreview).formatReadable(), fontSize = 11.sp, color = AccentCyan)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("گارانتی فاکتور:", fontSize = 11.sp, color = TextSecondary)
                Text(
                    text = if (hasWarranty) {
                        "${JalaliCalendar.toPersianDigits(parsedWarrantyDays.toString())} روزه (تا ${JalaliCalendar.epochDayToJalali(warrantyEndPreview).formatNumeric()})"
                    } else {
                        "بدون گارانتی"
                    },
                    fontSize = 11.sp,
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
                enabled = parsedPrice > 0L,
                onClick = {
                    onSave(
                        selectedPlanId,
                        planName,
                        parsedVolume,
                        parsedPrice,
                        parsedProfit,
                        parsedDuration,
                        saleEpochDay,
                        accountIdentifier,
                        customerTelegramId,
                        customerName,
                        notes,
                        hasWarranty,
                        parsedWarrantyDays
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existingSale == null) "ثبت فروش" else "ذخیره تغییرات", fontWeight = FontWeight.Bold)
            }
        }
    }
}
