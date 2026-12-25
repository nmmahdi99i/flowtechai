package com.flowtechai.app.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.flowtechai.app.BuildConfig
import com.flowtechai.app.data.backup.BackupManager
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.ui.components.ConfirmDeleteDialog
import com.flowtechai.app.ui.components.FlowDateSelectorField
import com.flowtechai.app.ui.components.FlowTextField
import com.flowtechai.app.ui.components.JalaliDatePickerDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.SwitchUncheckedThumb
import com.flowtechai.app.ui.theme.SwitchUncheckedTrack
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onIssueInvoice: (InvoicePayload) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showManualInvoiceDialog by remember { mutableStateOf(false) }

    // لانچر انتخاب مسیر ذخیره فایل بکاپ JSON
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(context, uri, onShowMessage)
        }
    }

    // لانچر انتخاب فایل بکاپ JSON برای ریستور
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    // دیالوگ تأیید پیش از ریستور (برای جلوگیری از بازنویسی ناخواسته)
    pendingRestoreUri?.let { uri ->
        ConfirmDeleteDialog(
            title = "بازیابی اطلاعات از فایل بکاپ",
            message = "با تأیید این عملیات، اطلاعات فعلی با داده‌های داخل فایل بکاپ انتخابی جایگزین می‌شوند. آیا ادامه می‌دهید؟",
            confirmLabel = "تأیید و بازیابی",
            onDismiss = { pendingRestoreUri = null },
            onConfirm = {
                pendingRestoreUri = null
                viewModel.restoreBackupFromUri(context, uri, onShowMessage)
            }
        )
    }

    if (showResetConfirm) {
        ConfirmDeleteDialog(
            title = "پاک‌سازی کامل اطلاعات",
            message = "تمامی فمیلی‌ها، ممبرها، فروش فیلترشکن، محصولات و هزینه‌ها پاک خواهند شد. پیشنهاد می‌شود قبل از این کار حتماً بکاپ بگیرید!",
            confirmLabel = "پاک‌سازی کامل",
            onDismiss = { showResetConfirm = false },
            onConfirm = {
                showResetConfirm = false
                viewModel.resetAllData(onShowMessage)
            }
        )
    }

    if (showManualInvoiceDialog) {
        ManualInvoiceDialog(
            onDismiss = { showManualInvoiceDialog = false },
            onGenerate = { payload ->
                showManualInvoiceDialog = false
                onIssueInvoice(payload)
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ۱. سربرگ
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "تنظیمات و بکاپ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "پشتیبان‌گیری JSON و صدور فاکتور گرافیکی",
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
                        color = OnGradient,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (state.isBusy) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = AccentBlue,
                    trackColor = BgDeep
                )
            }
        }

        // ۱.۵ کارت تغییر تم ظاهری (دارک / لایت)
        item {
            FlowGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "حالت ظاهری (دارک / لایت)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isDarkMode) "تم تاریک فعال است" else "تم روشن (لایت مود) فعال است",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = !isDarkMode,
                        onCheckedChange = { onToggleTheme() },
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
        }

        // ۲. کارت بکاپ و ریستور کامل JSON
        item {
            FlowGlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlight = true,
                cornerRadius = 22.dp,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(24.dp))
                        Column {
                            Text("بکاپ و ریستور کامل (JSON)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "شامل تمام فمیلی‌ها، ممبرها، لاگ گارانتی، فیلترشکن، محصولات و هزینه‌ها",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // آمار رکوردهای فعلی دیتابیس
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DbStatChip(
                            modifier = Modifier.weight(1f),
                            label = "جمنای",
                            value = "${JalaliCalendar.toPersianDigits(state.ownersCount.toString())} / ${JalaliCalendar.toPersianDigits(state.membersCount.toString())}"
                        )
                        DbStatChip(
                            modifier = Modifier.weight(1f),
                            label = "فیلترشکن",
                            value = JalaliCalendar.toPersianDigits(state.vpnSalesCount.toString())
                        )
                        DbStatChip(
                            modifier = Modifier.weight(1f),
                            label = "سایر/هزینه",
                            value = "${JalaliCalendar.toPersianDigits(state.customSalesCount.toString())} / ${JalaliCalendar.toPersianDigits(state.expensesCount.toString())}"
                        )
                    }

                    Button(
                        enabled = !state.isBusy,
                        onClick = { exportLauncher.launch(BackupManager.suggestedBackupFileName()) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ذخیره فایل بکاپ در گوشی (JSON)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            enabled = !state.isBusy,
                            onClick = { viewModel.shareBackup(context, onShowMessage) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple.copy(alpha = 0.22f), contentColor = TextPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ارسال به تلگرام", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            enabled = !state.isBusy,
                            onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen.copy(alpha = 0.2f), contentColor = ProfitGreen),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بازیابی بکاپ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ۳. ابزار صدور فاکتور گرافیکی دستی @flowtechai
        item {
            FlowGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(24.dp))
                        Column {
                            Text("صدور فاکتور گرافیکی سریع", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "علاوه بر دکمه فاکتور روی هر فروش، می‌توانید فاکتور دلخواه با برند @flowtechai بسازید.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { showManualInvoiceDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = OnGradient),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ساخت فاکتور دستی @flowtechai", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ۴. منطقه خطر (پاک‌سازی کامل)
        item {
            FlowGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مدیریت دیتابیس", style = MaterialTheme.typography.titleMedium, color = WarningAmber)
                    Text(
                        "در صورت نیاز به شروع مجدد حساب‌وکتاب، می‌توانید تمام رکوردها را پاک کنید (پلن‌های آماده فیلترشکن حفظ می‌شوند).",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Button(
                        enabled = !state.isBusy,
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DangerRose.copy(alpha = 0.16f),
                            contentColor = DangerRose
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("پاک‌سازی کامل داده‌ها", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ۵. درباره اپ
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Flowtechai Ledger v${BuildConfig.VERSION_NAME} • واحد پول: تومان • @flowtechai",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun DbStatChip(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BgDeep.copy(alpha = 0.65f))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = TextSecondary)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
    }
}

/**
 * فرم ساخت فاکتور گرافیکی دستی @flowtechai
 */
@Composable
private fun ManualInvoiceDialog(
    onDismiss: () -> Unit,
    onGenerate: (InvoicePayload) -> Unit
) {
    var productTitle by remember { mutableStateOf("اشتراک جمنای فمیلی ۳۰ روزه") }
    var productCategory by remember { mutableStateOf("جمنای فمیلی") }
    var accountIdentifier by remember { mutableStateOf("") }
    var customerTelegramId by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("300000") }
    var durationText by remember { mutableStateOf("30") }
    var startEpochDay by remember { mutableLongStateOf(JalaliCalendar.todayEpochDay()) }
    var warrantyNote by remember { mutableStateOf("گارانتی کامل تعویض در طول دوره") }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedPrice = JalaliCalendar.parseAmountOrZero(priceText)
    val parsedDur = (JalaliCalendar.toEnglishDigits(durationText).filter { it.isDigit() }.toIntOrNull() ?: 30).coerceAtLeast(1)

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = startEpochDay,
            title = "تاریخ شروع فاکتور",
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                startEpochDay = it
                showDatePicker = false
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(24.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ساخت فاکتور دستی @flowtechai", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

            FlowTextField(value = productTitle, onValueChange = { productTitle = it }, label = "نام محصول خریداری‌شده *")
            FlowTextField(value = productCategory, onValueChange = { productCategory = it }, label = "دسته‌بندی")
            FlowTextField(
                value = accountIdentifier,
                onValueChange = { accountIdentifier = it },
                label = "جیمیل یا آیدی اکانت ثبت‌شده",
                placeholder = "user@gmail.com"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = "مبلغ (تومان) *",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1.3f)
                )
                FlowTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = "مدت (روز)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(0.75f)
                )
            }
            FlowDateSelectorField(
                label = "تاریخ خرید / شروع",
                epochDay = startEpochDay,
                onClick = { showDatePicker = true }
            )
            FlowTextField(value = warrantyNote, onValueChange = { warrantyNote = it }, label = "متن گارانتی")
            FlowTextField(value = notes, onValueChange = { notes = it }, label = "توضیحات اضافه (اختیاری)", singleLine = false)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("انصراف", color = TextSecondary) }
                Button(
                    enabled = productTitle.trim().isNotEmpty() && parsedPrice > 0L,
                    onClick = {
                        onGenerate(
                            InvoicePayload(
                                invoiceCode = JalaliCalendar.generateInvoiceCode("FT", startEpochDay),
                                productTitle = productTitle.trim(),
                                productCategory = productCategory.trim().ifBlank { "Flowtechai" },
                                accountIdentifier = accountIdentifier.trim(),
                                customerName = customerName.trim(),
                                customerTelegramId = customerTelegramId.trim(),
                                salePrice = parsedPrice,
                                startEpochDay = startEpochDay,
                                endEpochDay = startEpochDay + parsedDur - 1L,
                                durationDays = parsedDur,
                                warrantyNote = warrantyNote.trim().ifBlank { "پشتیبانی کامل @flowtechai" },
                                notes = notes.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تولید فاکتور", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
