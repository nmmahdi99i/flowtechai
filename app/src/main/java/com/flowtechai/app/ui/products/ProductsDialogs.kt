package com.flowtechai.app.ui.products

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
import com.flowtechai.app.data.db.CustomProductEntity
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.RevenueModel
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
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar
import kotlin.math.roundToLong

@Composable
private fun ProductDialogShell(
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
 * دیالوگ تعریف یا ویرایش محصول دلخواه (با انتخاب مدل درآمد + گارانتی و مهلت گارانتی پیش‌فرض)
 */
@Composable
fun AddOrEditCustomProductDialog(
    existing: CustomProductEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        defaultSalePrice: Long,
        defaultProfit: Long,
        revenueModel: String,
        defaultDurationDays: Int,
        hasWarranty: Boolean,
        defaultWarrantyDays: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var priceText by remember { mutableStateOf(existing?.defaultSalePrice?.let { if (it > 0L) it.toString() else "" } ?: "") }
    var profitText by remember { mutableStateOf(existing?.defaultProfit?.let { if (it > 0L) it.toString() else "" } ?: "") }
    var revenueModel by remember { mutableStateOf(existing?.revenueModel ?: RevenueModel.INSTANT) }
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

    ProductDialogShell(
        title = if (existing == null) "افزودن محصول جدید" else "ویرایش محصول",
        subtitle = "محصولاتی مثل ChatGPT، Spotify، تلگرام پرمیوم یا هر سرویس دیگر را با تنظیمات گارانتی تعریف کنید.",
        onDismiss = onDismiss
    ) {
        FlowTextField(
            value = name,
            onValueChange = { name = it },
            label = "نام محصول *",
            placeholder = "مثلاً اکانت ChatGPT Plus"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "قیمت فروش (تومان) *",
                placeholder = "500000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = profitText,
                onValueChange = { profitText = it },
                label = "سود شما (تومان) *",
                placeholder = "150000",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("مدل محاسبه درآمد:", fontSize = 12.sp, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgDeep.copy(alpha = 0.7f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "سود آنی (همان روز)" to RevenueModel.INSTANT,
                    "درآمد روزشمار (دوره‌ای)" to RevenueModel.DAILY_ACCRUAL
                ).forEach { (label, model) ->
                    val isSel = revenueModel == model
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) AccentPurple else Color.Transparent)
                            .clickable { revenueModel = model }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) OnGradient else TextSecondary
                        )
                    }
                }
            }
        }

        FlowTextField(
            value = durationText,
            onValueChange = { durationText = it },
            label = "مدت اعتبار پیش‌فرض (روز)",
            placeholder = "30",
            keyboardType = KeyboardType.Number
        )

        // تنظیم گارانتی پیش‌فرض محصول آماده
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
                text = if (hasWarranty) "دارای گارانتی (پیش‌فرض محصول)" else "بدون گارانتی (پیش‌فرض محصول)",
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                enabled = name.trim().isNotEmpty() && parsedPrice > 0L,
                onClick = {
                    val dur = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
                    val warDays = if (hasWarranty) {
                        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: dur).coerceAtLeast(1)
                    } else 0
                    onSave(name, parsedPrice, parsedProfit, revenueModel, dur, hasWarranty, warDays)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existing == null) "ذخیره محصول" else "به‌روزرسانی", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * دیالوگ ثبت یا ویرایش فروش یک محصول دلخواه (با وراثت خودکار گارانتی از محصول و امکان تغییر دستی)
 */
@Composable
fun AddOrEditCustomSaleDialog(
    products: List<CustomProductEntity>,
    preselectedProduct: CustomProductEntity?,
    existingSale: CustomSaleEntity?,
    onDismiss: () -> Unit,
    onSave: (
        productId: Long,
        productName: String,
        revenueModel: String,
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
    val initialProduct = preselectedProduct
        ?: products.firstOrNull { it.id == existingSale?.productId }
        ?: products.firstOrNull()

    var selectedProductId by remember { mutableLongStateOf(existingSale?.productId ?: initialProduct?.id ?: 0L) }
    var productName by remember { mutableStateOf(existingSale?.productName ?: initialProduct?.name ?: "") }
    var revenueModel by remember { mutableStateOf(existingSale?.revenueModel ?: initialProduct?.revenueModel ?: RevenueModel.INSTANT) }
    var priceText by remember { mutableStateOf((existingSale?.salePrice ?: initialProduct?.defaultSalePrice ?: 0L).let { if (it > 0L) it.toString() else "" }) }
    var profitText by remember { mutableStateOf((existingSale?.profit ?: initialProduct?.defaultProfit ?: 0L).let { if (it > 0L) it.toString() else "" }) }
    var durationText by remember { mutableStateOf((existingSale?.durationDays ?: initialProduct?.defaultDurationDays ?: 30).toString()) }
    var saleEpochDay by remember { mutableLongStateOf(existingSale?.saleEpochDay ?: JalaliCalendar.todayEpochDay()) }
    var accountIdentifier by remember { mutableStateOf(existingSale?.accountIdentifier ?: "") }
    var customerTelegramId by remember { mutableStateOf(existingSale?.customerTelegramId ?: "") }
    var customerName by remember { mutableStateOf(existingSale?.customerName ?: "") }
    var hasWarranty by remember {
        mutableStateOf(!(existingSale?.isWithoutWarranty ?: initialProduct?.isWithoutWarranty ?: false))
    }
    var warrantyDaysText by remember {
        mutableStateOf(
            when {
                existingSale != null -> (if (existingSale.isWithoutWarranty) existingSale.durationDays else existingSale.effectiveWarrantyDays).toString()
                initialProduct != null -> (if (initialProduct.isWithoutWarranty) initialProduct.defaultDurationDays else initialProduct.effectiveDefaultWarrantyDays).toString()
                else -> "30"
            }
        )
    }
    var notes by remember { mutableStateOf(existingSale?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(priceText)
    val parsedProfit = JalaliCalendar.parseAmountOrZero(profitText)
    val parsedDuration = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)
    val parsedWarrantyDays = if (hasWarranty) {
        (JalaliCalendar.toEnglishDigits(warrantyDaysText).filter { it.isDigit() }.toIntOrNull() ?: parsedDuration).coerceAtLeast(1)
    } else 0
    val endEpochPreview = saleEpochDay + parsedDuration - 1L
    val warrantyEndPreview = saleEpochDay + parsedWarrantyDays.coerceAtLeast(1) - 1L
    val dailyProfitPreview = if (parsedProfit > 0L) (parsedProfit.toDouble() / parsedDuration).roundToLong() else 0L

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = saleEpochDay,
            title = "انتخاب تاریخ فروش محصول",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                saleEpochDay = it
                showDatePicker = false
            }
        )
    }

    ProductDialogShell(
        title = if (existingSale == null) "ثبت فروش محصول" else "ویرایش فروش محصول",
        subtitle = if (revenueModel == RevenueModel.INSTANT) {
            "مدل آنی: کل سود در تاریخ فروش ثبت می‌شود."
        } else {
            "مدل روزشمار: سود در طول دوره به صورت روزانه محقق می‌شود."
        },
        onDismiss = onDismiss
    ) {
        if (products.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("انتخاب محصول:", fontSize = 12.sp, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    products.forEach { prod ->
                        val isSel = prod.id == selectedProductId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) ProfitGreen else BgDeep.copy(alpha = 0.7f))
                                .border(1.dp, if (isSel) ProfitGreen else GlassBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedProductId = prod.id
                                    productName = prod.name
                                    revenueModel = prod.revenueModel
                                    priceText = prod.defaultSalePrice.toString()
                                    profitText = prod.defaultProfit.toString()
                                    durationText = prod.defaultDurationDays.toString()
                                    hasWarranty = !prod.isWithoutWarranty
                                    warrantyDaysText = (if (prod.isWithoutWarranty) prod.defaultDurationDays else prod.effectiveDefaultWarrantyDays).toString()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = prod.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) OnAccent else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        FlowTextField(
            value = productName,
            onValueChange = { productName = it },
            label = "نام محصول در فاکتور *",
            placeholder = "مثلاً ChatGPT Plus"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "قیمت فروش (تومان) *",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            FlowTextField(
                value = profitText,
                onValueChange = { profitText = it },
                label = "سود شما (تومان) *",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = "مدت (روز)",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.8f)
            )
            FlowTextField(
                value = accountIdentifier,
                onValueChange = { accountIdentifier = it },
                label = "جیمیل یا آیدی اکانت",
                placeholder = "user@mail.com",
                modifier = Modifier.weight(1.3f)
            )
        }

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
            label = "تاریخ فروش (امکان ثبت برای گذشته)",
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AccentBlue.copy(alpha = 0.1f))
                .border(1.dp, AccentBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (revenueModel == RevenueModel.INSTANT) "سود آنی ثبت‌شده:" else "سود روزشمار:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Text(
                    text = if (revenueModel == RevenueModel.INSTANT) {
                        JalaliCalendar.formatToman(parsedProfit, showPlus = true)
                    } else {
                        "${JalaliCalendar.formatToman(dailyProfitPreview)} / روز"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfitGreen
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("انقضا:", fontSize = 11.sp, color = TextSecondary)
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
                enabled = productName.trim().isNotEmpty() && parsedPrice > 0L,
                onClick = {
                    onSave(
                        selectedProductId,
                        productName,
                        revenueModel,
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

/**
 * دیالوگ عودت وجه (Refund) برای فروش‌های محصولات دلخواه
 */
@Composable
fun RefundCustomSaleDialog(
    item: CustomSaleUiModel,
    onDismiss: () -> Unit,
    onConfirm: (refundAmount: Long, stoppedEpochDay: Long, note: String) -> Unit
) {
    val suggested = (item.sale.profit - item.accruedSoFar).coerceAtLeast(0L)
    var refundText by remember { mutableStateOf((if (suggested > 0L) suggested else item.sale.profit).toString()) }
    var stoppedDay by remember { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = stoppedDay,
            title = "تاریخ عودت وجه",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                stoppedDay = it
                showDatePicker = false
            }
        )
    }

    ProductDialogShell(
        title = "عودت وجه • ${item.sale.productName}",
        subtitle = "مبلغ بازگشتی از سود شما کسر و در صورت روزشمار بودن، شمارش متوقف می‌شود.",
        onDismiss = onDismiss
    ) {
        FlowTextField(
            value = refundText,
            onValueChange = { refundText = it },
            label = "مبلغ عودت وجه (تومان)",
            keyboardType = KeyboardType.Number
        )
        FlowDateSelectorField(
            label = "تاریخ توقف / عودت",
            epochDay = stoppedDay,
            onClick = { showDatePicker = true }
        )
        FlowTextField(
            value = note,
            onValueChange = { note = it },
            label = "توضیحات (اختیاری)"
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) { Text("انصراف", color = TextSecondary) }
            Button(
                onClick = { onConfirm(JalaliCalendar.parseAmountOrZero(refundText), stoppedDay, note) },
                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = OnAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ثبت عودت", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * دیالوگ ثبت یا ویرایش هزینه جانبی (سرور، تبلیغات، شماره مجازی و...)
 */
@Composable
fun AddOrEditExpenseDialog(
    existing: ExpenseEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, amount: Long, epochDay: Long, notes: String) -> Unit
) {
    val presetCategories = listOf("سرور و پنل", "تبلیغات", "شماره مجازی", "خرید اکانت", "سایر")

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: presetCategories.first()) }
    var amountText by remember { mutableStateOf(existing?.amount?.let { if (it > 0L) it.toString() else "" } ?: "") }
    var epochDay by remember { mutableLongStateOf(existing?.epochDay ?: JalaliCalendar.todayEpochDay()) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = JalaliCalendar.parseAmountOrZero(amountText)

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = epochDay,
            title = "تاریخ هزینه",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                epochDay = it
                showDatePicker = false
            }
        )
    }

    ProductDialogShell(
        title = if (existing == null) "ثبت هزینه جانبی" else "ویرایش هزینه",
        subtitle = "این مبلغ برای محاسبه دقیق سود خالص واقعی از درآمد کسر می‌شود.",
        onDismiss = onDismiss
    ) {
        FlowTextField(
            value = title,
            onValueChange = { title = it },
            label = "عنوان هزینه *",
            placeholder = "مثلاً تمدید سرور آلمان"
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("دسته‌بندی:", fontSize = 12.sp, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presetCategories.forEach { cat ->
                    val isSel = category == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) DangerRose else BgDeep.copy(alpha = 0.7f))
                            .border(1.dp, if (isSel) DangerRose else GlassBorder, RoundedCornerShape(10.dp))
                            .clickable { category = cat }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) OnGradient else TextPrimary
                        )
                    }
                }
            }
        }

        FlowTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "مبلغ هزینه (تومان) *",
            placeholder = "250000",
            keyboardType = KeyboardType.Number
        )

        FlowDateSelectorField(
            label = "تاریخ ثبت هزینه",
            epochDay = epochDay,
            onClick = { showDatePicker = true }
        )

        FlowTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "توضیحات (اختیاری)",
            singleLine = false
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = TextSecondary)
            }
            Button(
                enabled = title.trim().isNotEmpty() && parsedAmount > 0L,
                onClick = { onSave(title, category, parsedAmount, epochDay, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = OnGradient),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (existing == null) "ثبت هزینه" else "ذخیره تغییرات", fontWeight = FontWeight.Bold)
            }
        }
    }
}
