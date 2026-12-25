package com.flowtechai.app.ui.products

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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.CustomProductEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.RevenueModel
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
import com.flowtechai.app.ui.theme.WarningAmber
import com.flowtechai.app.util.JalaliCalendar

@Composable
fun ProductsScreen(
    viewModel: ProductsViewModel,
    onIssueInvoice: (InvoicePayload) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<CustomProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<CustomProductEntity?>(null) }

    var showSaleDialog by remember { mutableStateOf(false) }
    var preselectedProductForSale by remember { mutableStateOf<CustomProductEntity?>(null) }
    var editingSale by remember { mutableStateOf<CustomSaleUiModel?>(null) }
    var refundingSale by remember { mutableStateOf<CustomSaleUiModel?>(null) }
    var deletingSale by remember { mutableStateOf<CustomSaleUiModel?>(null) }

    var showExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    if (showProductDialog || editingProduct != null) {
        AddOrEditCustomProductDialog(
            existing = editingProduct,
            onDismiss = {
                showProductDialog = false
                editingProduct = null
            },
            onSave = { name, price, profit, model, dur, hasWarranty, defaultWarrantyDays ->
                viewModel.saveProduct(
                    existing = editingProduct,
                    name = name,
                    defaultSalePrice = price,
                    defaultProfit = profit,
                    revenueModel = model,
                    defaultDurationDays = dur,
                    hasWarranty = hasWarranty,
                    defaultWarrantyDays = defaultWarrantyDays
                )
                onShowMessage(if (editingProduct == null) "محصول «$name» اضافه شد" else "محصول ویرایش شد")
                showProductDialog = false
                editingProduct = null
            }
        )
    }

    if (showSaleDialog || editingSale != null) {
        AddOrEditCustomSaleDialog(
            products = state.products,
            preselectedProduct = preselectedProductForSale,
            existingSale = editingSale?.sale,
            onDismiss = {
                showSaleDialog = false
                preselectedProductForSale = null
                editingSale = null
            },
            onSave = { prodId, prodName, model, price, profit, dur, day, accId, tgId, custName, notes, hasWarranty, warrantyDays ->
                viewModel.saveCustomSale(
                    existing = editingSale?.sale,
                    productId = prodId,
                    productName = prodName,
                    revenueModel = model,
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
                onShowMessage(if (editingSale == null) "فروش «$prodName» ثبت شد" else "فروش ویرایش شد")
                showSaleDialog = false
                preselectedProductForSale = null
                editingSale = null
            }
        )
    }

    refundingSale?.let { item ->
        RefundCustomSaleDialog(
            item = item,
            onDismiss = { refundingSale = null },
            onConfirm = { amt, stopDay, note ->
                viewModel.refundCustomSale(item.sale, amt, stopDay, note)
                refundingSale = null
                onShowMessage("عودت وجه ثبت شد")
            }
        )
    }

    if (showExpenseDialog || editingExpense != null) {
        AddOrEditExpenseDialog(
            existing = editingExpense,
            onDismiss = {
                showExpenseDialog = false
                editingExpense = null
            },
            onSave = { title, cat, amt, day, notes ->
                viewModel.saveExpense(editingExpense, title, cat, amt, day, notes)
                onShowMessage(if (editingExpense == null) "هزینه ثبت شد و از سود خالص کسر گردید" else "هزینه ویرایش شد")
                showExpenseDialog = false
                editingExpense = null
            }
        )
    }

    deletingProduct?.let { prod ->
        ConfirmDeleteDialog(
            title = "حذف محصول",
            message = "آیا از حذف محصول «${prod.name}» مطمئن هستید؟ فروش‌های قبلی آن حفظ می‌شوند.",
            onDismiss = { deletingProduct = null },
            onConfirm = {
                viewModel.deleteProduct(prod)
                deletingProduct = null
                onShowMessage("محصول حذف شد")
            }
        )
    }

    deletingSale?.let { item ->
        ConfirmDeleteDialog(
            title = "حذف فروش",
            message = "آیا از حذف فروش «${item.sale.productName}» مطمئن هستید؟",
            onDismiss = { deletingSale = null },
            onConfirm = {
                viewModel.deleteCustomSale(item.sale)
                deletingSale = null
                onShowMessage("فروش حذف شد")
            }
        )
    }

    deletingExpense?.let { exp ->
        ConfirmDeleteDialog(
            title = "حذف هزینه",
            message = "آیا از حذف هزینه «${exp.title}» (${JalaliCalendar.formatToman(exp.amount)}) مطمئن هستید؟",
            onDismiss = { deletingExpense = null },
            onConfirm = {
                viewModel.deleteExpense(exp)
                deletingExpense = null
                onShowMessage("هزینه حذف شد")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "محصولات و هزینه‌ها",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "محصولات دلخواه (آنی/روزشمار) + ثبت هزینه‌های جانبی",
                        style = MaterialTheme.typography.labelMedium,
                        color = ProfitGreen
                    )
                }

                when (subTab) {
                    2 -> Button(
                        onClick = { showExpenseDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = OnGradient),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("هزینه", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    1 -> Button(
                        onClick = { showProductDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = OnAccent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("محصول", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    else -> Button(
                        onClick = {
                            preselectedProductForSale = state.products.firstOrNull()
                            showSaleDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = OnAccent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("فروش", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProductStatPill(
                    modifier = Modifier.weight(1.1f),
                    label = "درآمد محصولات",
                    value = JalaliCalendar.formatToman(state.totalCustomRealized),
                    color = ProfitGreen
                )
                ProductStatPill(
                    modifier = Modifier.weight(1.1f),
                    label = "هزینه‌های جانبی",
                    value = JalaliCalendar.formatToman(state.totalExpenses),
                    color = DangerRose
                )
                ProductStatPill(
                    modifier = Modifier.weight(0.8f),
                    label = "محصولات",
                    value = JalaliCalendar.toPersianDigits(state.products.size.toString()),
                    color = AccentBlue
                )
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
                    "فروش‌ها (${JalaliCalendar.toPersianDigits(state.sales.size.toString())})",
                    "تعریف محصول",
                    "هزینه‌ها (${JalaliCalendar.toPersianDigits(state.expenses.size.toString())})"
                ).forEachIndexed { idx, label ->
                    val isSel = subTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .then(if (isSel) Modifier.background(FlowAccentBrush) else Modifier)
                            .clickable { subTab = idx }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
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

        when (subTab) {
            0 -> {
                if (state.products.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.products.forEach { prod ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ProfitGreen.copy(alpha = 0.14f))
                                        .border(1.dp, ProfitGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            preselectedProductForSale = prod
                                            showSaleDialog = true
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "+ فروش ${prod.name}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ProfitGreen
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("جستجو در فروش محصولات...", fontSize = 12.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProfitGreen) },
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
                            focusedBorderColor = ProfitGreen,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = ProfitGreen,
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
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("هنوز فروش محصول دلخواهی ثبت نشده", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "ابتدا از بخش «تعریف محصول» محصولات جدیدتان را اضافه کنید یا مستقیم دکمه «+ فروش» بالا را بزنید.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.filteredSales, key = { "cus_sale_${it.sale.id}" }) { item ->
                        CustomSaleCard(
                            item = item,
                            onIssueInvoice = { onIssueInvoice(item.toInvoicePayload()) },
                            onRefund = { refundingSale = item },
                            onReactivate = {
                                viewModel.reactivateCustomSale(item.sale)
                                onShowMessage("فروش مجدداً فعال شد")
                            },
                            onEdit = { editingSale = item },
                            onDelete = { deletingSale = item }
                        )
                    }
                }
            }

            1 -> {
                item {
                    Button(
                        onClick = { showProductDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = OnAccent),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعریف محصول جدید (آنی یا روزشمار)", fontWeight = FontWeight.Bold)
                    }
                }

                if (state.products.isEmpty()) {
                    item {
                        FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("لیست محصولات خالی است", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "محصولاتی مثل ChatGPT، تلگرام پرمیوم، اسپاتیفای و... را با قیمت فروش، سود و گارانتی تعریف کنید.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.products, key = { "cus_prod_${it.id}" }) { prod ->
                        CustomProductDefinitionCard(
                            product = prod,
                            onQuickSell = {
                                preselectedProductForSale = prod
                                showSaleDialog = true
                            },
                            onEdit = { editingProduct = prod },
                            onDelete = { deletingProduct = prod }
                        )
                    }
                }
            }

            else -> {
                item {
                    Button(
                        onClick = { showExpenseDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = OnGradient),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت هزینه جدید (سرور، تبلیغات، شماره مجازی...)", fontWeight = FontWeight.Bold)
                    }
                }

                if (state.expenses.isEmpty()) {
                    item {
                        FlowGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("هزینه‌ای ثبت نشده است", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "با ثبت هزینه‌های جانبی، داشبورد به صورت خودکار سود خالص واقعی شما را محاسبه می‌کند.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.expenses, key = { "exp_${it.id}" }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onEdit = { editingExpense = expense },
                            onDelete = { deletingExpense = expense }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun ProductStatPill(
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
private fun CustomProductDefinitionCard(
    product: CustomProductEntity,
    onQuickSell: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isDaily = product.revenueModel == RevenueModel.DAILY_ACCRUAL
    val warrantyLabel = if (product.isWithoutWarranty) {
        "بدون گارانتی"
    } else {
        "گارانتی پیش‌فرض: ${JalaliCalendar.toPersianDigits(product.effectiveDefaultWarrantyDays.toString())} روزه"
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
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "فروش: ${JalaliCalendar.formatToman(product.defaultSalePrice)}  •  سود: ${JalaliCalendar.formatToman(product.defaultProfit)}",
                        fontSize = 11.sp,
                        color = ProfitGreen
                    )
                    Text(
                        text = warrantyLabel,
                        fontSize = 10.sp,
                        color = if (product.isWithoutWarranty) DangerRose else AccentCyan
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDaily) AccentBlue.copy(alpha = 0.16f) else AccentPurple.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isDaily) "روزشمار (${JalaliCalendar.toPersianDigits(product.defaultDurationDays.toString())} روز)" else "سود آنی",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDaily) AccentBlue else AccentPurple
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onQuickSell,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue.copy(alpha = 0.18f), contentColor = AccentBlue),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("ثبت فروش این محصول", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row {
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
private fun CustomSaleCard(
    item: CustomSaleUiModel,
    onIssueInvoice: () -> Unit,
    onRefund: () -> Unit,
    onReactivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val s = item.sale
    val isDaily = s.revenueModel == RevenueModel.DAILY_ACCRUAL
    val isRefunded = s.status == AccountStatus.REFUNDED
    val warrantyBadge = if (s.isWithoutWarranty) {
        "بدون گارانتی"
    } else {
        "گارانتی ${JalaliCalendar.toPersianDigits(s.effectiveWarrantyDays.toString())} روزه"
    }

    FlowGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.productName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildList {
                        if (s.accountIdentifier.isNotBlank()) add(s.accountIdentifier)
                        if (s.customerTelegramId.isNotBlank()) add(s.customerTelegramId)
                        if (s.customerName.isNotBlank()) add(s.customerName)
                    }.joinToString(" • ")
                    if (meta.isNotBlank()) {
                        Text(text = meta, fontSize = 11.sp, color = AccentCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isRefunded) {
                            "عودت ${JalaliCalendar.formatToman(s.refundAmount)}"
                        } else if (isDaily) {
                            "محقق: ${JalaliCalendar.formatToman(item.accruedSoFar)}"
                        } else {
                            JalaliCalendar.formatToman(s.profit, showPlus = true)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRefunded) DangerRose else ProfitGreen
                    )
                    Text(
                        text = if (isDaily) "کل سود: ${JalaliCalendar.formatToman(s.profit)}" else "فروش: ${JalaliCalendar.formatToman(s.salePrice)}",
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
                val dateRange = "${JalaliCalendar.epochDayToJalali(s.saleEpochDay).formatNumeric()} تا ${JalaliCalendar.epochDayToJalali(s.endEpochDay).formatNumeric()}"
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = (if (isDaily) "روزشمار • " else "آنی • ") + dateRange,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                    Text(
                        text = warrantyBadge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (s.isWithoutWarranty) DangerRose else AccentCyan
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onIssueInvoice, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = "فاکتور", tint = AccentBlue, modifier = Modifier.size(17.dp))
                    }
                    if (!isRefunded) {
                        IconButton(onClick = onRefund, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.MoneyOff, contentDescription = "عودت وجه", tint = WarningAmber, modifier = Modifier.size(17.dp))
                        }
                    } else {
                        IconButton(onClick = onReactivate, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "فعال‌سازی مجدد", tint = ProfitGreen, modifier = Modifier.size(17.dp))
                        }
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
private fun ExpenseCard(
    expense: ExpenseEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                    text = expense.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${expense.category} • ${JalaliCalendar.epochDayToJalali(expense.epochDay).formatReadable()}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                if (expense.notes.isNotBlank()) {
                    Text(text = expense.notes, fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = JalaliCalendar.formatToman(-expense.amount),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DangerRose
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DangerRose.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
