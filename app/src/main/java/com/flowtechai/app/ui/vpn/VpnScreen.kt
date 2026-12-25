package com.flowtechai.app.ui.vpn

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.ui.components.ConfirmDeleteDialog
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentCyan
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.FlowAccentBrush
import com.flowtechai.app.ui.theme.FlowGlassCard
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.OnGradient
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.SurfaceInset
import com.flowtechai.app.ui.theme.TextMuted
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.util.JalaliCalendar

@Composable
fun VpnScreen(
    viewModel: VpnViewModel,
    onIssueInvoice: (InvoicePayload) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    var showSaleDialog by remember { mutableStateOf(false) }
    var preselectedPlanForSale by remember { mutableStateOf<VpnPlanEntity?>(null) }
    var editingSale by remember { mutableStateOf<VpnSaleEntity?>(null) }
    var deletingSale by remember { mutableStateOf<VpnSaleEntity?>(null) }

    var showPlanDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<VpnPlanEntity?>(null) }
    var deletingPlan by remember { mutableStateOf<VpnPlanEntity?>(null) }

    if (showSaleDialog || editingSale != null) {
        AddOrEditVpnSaleDialog(
            plans = state.plans,
            preselectedPlan = preselectedPlanForSale,
            existingSale = editingSale,
            onDismiss = {
                showSaleDialog = false
                preselectedPlanForSale = null
                editingSale = null
            },
            onSave = { planId, planName, vol, price, profit, dur, day, accId, tgId, custName, notes, hasWarranty, warrantyDays ->
                viewModel.saveSale(
                    existing = editingSale,
                    planId = planId,
                    planName = planName,
                    volumeGb = vol,
                    salePrice = price,
                    profit = profit,
                    durationDays = dur,
                    saleEpochDay = day,
                    accountIdentifier = accId,
                    customerTelegramId = tgId,
                    customerName = custName,
                    notes = notes,
                    hasWarranty = hasWarranty,
                    warrantyDays = warrantyDays
                )
                onShowMessage(if (editingSale == null) "فروش فیلترشکن با سود آنی ثبت شد" else "فروش ویرایش شد")
                showSaleDialog = false
                preselectedPlanForSale = null
                editingSale = null
            }
        )
    }

    if (showPlanDialog || editingPlan != null) {
        AddOrEditVpnPlanDialog(
            existing = editingPlan,
            onDismiss = {
                showPlanDialog = false
                editingPlan = null
            },
            onSave = { name, vol, price, profit, dur, hasWarranty, defaultWarrantyDays ->
                viewModel.savePlan(
                    existing = editingPlan,
                    name = name,
                    volumeGb = vol,
                    defaultSalePrice = price,
                    defaultProfit = profit,
                    defaultDurationDays = dur,
                    hasWarranty = hasWarranty,
                    defaultWarrantyDays = defaultWarrantyDays
                )
                onShowMessage(if (editingPlan == null) "پلن جدید فیلترشکن اضافه شد" else "پلن فیلترشکن به‌روزرسانی شد")
                showPlanDialog = false
                editingPlan = null
            }
        )
    }

    deletingSale?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف فروش فیلترشکن",
            message = "آیا از حذف فروش «${target.planName}» به مبلغ ${JalaliCalendar.formatToman(target.salePrice)} مطمئن هستید؟",
            onDismiss = { deletingSale = null },
            onConfirm = {
                viewModel.deleteSale(target)
                deletingSale = null
                onShowMessage("فروش حذف شد")
            }
        )
    }

    deletingPlan?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف پلن فیلترشکن",
            message = "آیا از حذف پلن «${target.name}» مطمئن هستید؟ فروش‌های قبلی ثبت‌شده حفظ خواهند شد.",
            onDismiss = { deletingPlan = null },
            onConfirm = {
                viewModel.deletePlan(target)
                deletingPlan = null
                onShowMessage("پلن حذف شد")
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "فیلترشکن",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "پلن‌های ۱۵ تا ۱۰۰ گیگ • محاسبه آنی کل سود",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentPurple
                    )
                }

                Button(
                    onClick = {
                        preselectedPlanForSale = state.plans.firstOrNull()
                        showSaleDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ثبت فروش", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VpnStatPill(
                    modifier = Modifier.weight(1.2f),
                    label = "سود کل فیلترشکن",
                    value = JalaliCalendar.formatToman(state.totalProfit),
                    color = ProfitGreen
                )
                VpnStatPill(
                    modifier = Modifier.weight(1.1f),
                    label = "سود امروز",
                    value = JalaliCalendar.formatToman(state.todayProfit),
                    color = AccentPurple
                )
                VpnStatPill(
                    modifier = Modifier.weight(0.75f),
                    label = "تعداد",
                    value = JalaliCalendar.toPersianDigits(state.totalSalesCount.toString()),
                    color = AccentBlue
                )
            }
        }

        if (state.plans.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "فروش سریع پلن‌ها (لمس برای ثبت آنی)",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.plans.forEach { plan ->
                            QuickVpnPlanTile(
                                plan = plan,
                                onQuickSell = {
                                    preselectedPlanForSale = plan
                                    showSaleDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgDeep.copy(alpha = 0.72f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "فروش‌های ثبت‌شده (${JalaliCalendar.toPersianDigits(state.sales.size.toString())})",
                    "تنظیم قیمت و سود پلن‌ها"
                ).forEachIndexed { idx, label ->
                    val isSel = subTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .then(if (isSel) Modifier.background(FlowAccentBrush) else Modifier)
                            .clickable { subTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) OnGradient else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (subTab == 0) {
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("جستجو با آیدی تلگرام، نام کانفیگ، پلن یا کد فاکتور...", fontSize = 12.sp, color = TextMuted)
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentPurple) },
                    trailingIcon = if (state.searchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = TextSecondary)
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = AccentPurple,
                        focusedContainerColor = SurfaceInset,
                        unfocusedContainerColor = SurfaceInset
                    )
                )
            }

            if (state.filteredSales.isEmpty()) {
                item {
                    FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("فروشی ثبت نشده است", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "روی یکی از کارت‌های ۱۵ تا ۱۰۰ گیگ بالا بزنید تا فروش با سود آنی ثبت شود.",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(state.filteredSales, key = { "vpn_sale_${it.id}" }) { sale ->
                    VpnSaleCard(
                        sale = sale,
                        onIssueInvoice = { onIssueInvoice(sale.toInvoicePayload()) },
                        onEdit = { editingSale = sale },
                        onDelete = { deletingSale = sale }
                    )
                }
            }
        } else {
            item {
                Button(
                    onClick = { showPlanDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = OnGradient),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("افزودن پلن حجمی جدید", fontWeight = FontWeight.Bold)
                }
            }

            items(state.plans, key = { "vpn_plan_${it.id}" }) { plan ->
                VpnPlanManageCard(
                    plan = plan,
                    onEdit = { editingPlan = plan },
                    onDelete = { deletingPlan = plan }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun VpnStatPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgDeep.copy(alpha = 0.6f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickVpnPlanTile(
    plan: VpnPlanEntity,
    onQuickSell: () -> Unit
) {
    FlowGlassCard(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onQuickSell),
        highlight = true,
        cornerRadius = 18.dp,
        contentPadding = 12.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${JalaliCalendar.toPersianDigits(plan.volumeGb.toString())} گیگ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentBlue
                )
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(18.dp))
            }
            Text(
                text = "فروش: ${JalaliCalendar.formatToman(plan.defaultSalePrice)}",
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ProfitGreen.copy(alpha = 0.16f))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "سود: ${JalaliCalendar.formatToman(plan.defaultProfit)}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfitGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VpnSaleCard(
    sale: VpnSaleEntity,
    onIssueInvoice: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val saleDate = JalaliCalendar.epochDayToJalali(sale.saleEpochDay).formatNumeric()
    val endDate = JalaliCalendar.epochDayToJalali(sale.endEpochDay).formatNumeric()
    val warrantyBadge = if (sale.isWithoutWarranty) {
        "بدون گارانتی"
    } else {
        "گارانتی ${JalaliCalendar.toPersianDigits(sale.effectiveWarrantyDays.toString())} روزه"
    }

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sale.planName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildList {
                        if (sale.accountIdentifier.isNotBlank()) add(sale.accountIdentifier)
                        if (sale.customerTelegramId.isNotBlank()) add(sale.customerTelegramId)
                        if (sale.customerName.isNotBlank()) add(sale.customerName)
                    }.joinToString(" • ")
                    if (meta.isNotBlank()) {
                        Text(text = meta, fontSize = 11.sp, color = AccentCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = JalaliCalendar.formatToman(sale.profit, showPlus = true),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ProfitGreen
                    )
                    Text(
                        text = "فروش ${JalaliCalendar.formatToman(sale.salePrice)}",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "خرید: $saleDate  •  انقضا: $endDate",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = warrantyBadge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (sale.isWithoutWarranty) DangerRose else AccentCyan
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onIssueInvoice, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = "فاکتور", tint = AccentBlue, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = TextSecondary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DangerRose.copy(alpha = 0.85f), modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VpnPlanManageCard(
    plan: VpnPlanEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val warrantyLabel = if (plan.isWithoutWarranty) {
        "بدون گارانتی"
    } else {
        "گارانتی پیش‌فرض: ${JalaliCalendar.toPersianDigits(plan.effectiveDefaultWarrantyDays.toString())} روزه"
    }

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = 13.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${plan.name} (${JalaliCalendar.toPersianDigits(plan.defaultDurationDays.toString())} روزه)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "فروش: ${JalaliCalendar.formatToman(plan.defaultSalePrice)}  •  سود: ${JalaliCalendar.formatToman(plan.defaultProfit)}",
                    fontSize = 11.sp,
                    color = ProfitGreen
                )
                Text(
                    text = warrantyLabel,
                    fontSize = 10.sp,
                    color = if (plan.isWithoutWarranty) DangerRose else AccentCyan
                )
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = AccentBlue, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DangerRose.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
