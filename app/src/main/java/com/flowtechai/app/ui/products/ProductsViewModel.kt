package com.flowtechai.app.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.CustomProductEntity
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.domain.formatWarrantyNote
import com.flowtechai.app.util.DateClock
import com.flowtechai.app.util.JalaliCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CustomSaleUiModel(
    val sale: CustomSaleEntity,
    val accruedSoFar: Long,
    val dailyRateToday: Long,
    val remainingDays: Long
) {
    fun toInvoicePayload(): InvoicePayload {
        val modelNote = formatWarrantyNote(
            isWithoutWarranty = sale.isWithoutWarranty,
            warrantyDays = sale.warrantyDays,
            durationDays = sale.durationDays,
            startEpochDay = sale.saleEpochDay
        )
        return InvoicePayload(
            invoiceCode = sale.invoiceCode,
            productTitle = sale.productName,
            productCategory = "محصولات Flowtechai",
            accountIdentifier = sale.accountIdentifier.ifBlank { sale.productName },
            customerName = sale.customerName,
            customerTelegramId = sale.customerTelegramId,
            salePrice = sale.salePrice,
            startEpochDay = sale.saleEpochDay,
            endEpochDay = sale.endEpochDay,
            durationDays = sale.durationDays,
            warrantyNote = modelNote,
            notes = sale.notes
        )
    }
}

data class ProductsUiState(
    val todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val searchQuery: String = "",
    val products: List<CustomProductEntity> = emptyList(),
    val sales: List<CustomSaleUiModel> = emptyList(),
    val filteredSales: List<CustomSaleUiModel> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val totalCustomRealized: Long = 0L,
    val totalCustomPotential: Long = 0L,
    val totalExpenses: Long = 0L
)

class ProductsViewModel(private val db: AppDatabase) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")

    val uiState: StateFlow<ProductsUiState> = combine(
        db.customProductDao().observeAllProducts(),
        db.customProductDao().observeAllSales(),
        db.expenseDao().observeAllExpenses(),
        searchQueryFlow,
        DateClock.todayEpochDay
    ) { products, sales, expenses, query, today ->
        val uiSales = sales.map { s ->
            CustomSaleUiModel(
                sale = s,
                accruedSoFar = FinanceEngine.customSaleAccruedUpTo(s, today),
                dailyRateToday = FinanceEngine.customSaleEarningOnDay(s, today),
                remainingDays = s.endEpochDay - today
            )
        }

        val trimmed = query.trim()
        val filtered = if (trimmed.isBlank()) {
            uiSales
        } else {
            uiSales.filter { item ->
                item.sale.productName.contains(trimmed, ignoreCase = true) ||
                    item.sale.accountIdentifier.contains(trimmed, ignoreCase = true) ||
                    item.sale.customerTelegramId.contains(trimmed, ignoreCase = true) ||
                    item.sale.customerName.contains(trimmed, ignoreCase = true) ||
                    item.sale.invoiceCode.contains(trimmed, ignoreCase = true)
            }
        }

        val totalRealized = uiSales.sumOf {
            val clawback = FinanceEngine.customSaleRefundClawback(it.sale)
            (it.accruedSoFar - clawback).coerceAtLeast(0L)
        }
        val totalPotential = uiSales.sumOf { (it.sale.profit - it.sale.refundAmount).coerceAtLeast(0L) }
        val totalExpenses = expenses.sumOf { it.amount }

        ProductsUiState(
            todayEpochDay = today,
            searchQuery = query,
            products = products,
            sales = uiSales,
            filteredSales = filtered,
            expenses = expenses,
            totalCustomRealized = totalRealized,
            totalCustomPotential = totalPotential,
            totalExpenses = totalExpenses
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ProductsUiState()
    )

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun saveProduct(
        existing: CustomProductEntity?,
        name: String,
        defaultSalePrice: Long,
        defaultProfit: Long,
        revenueModel: String,
        defaultDurationDays: Int,
        hasWarranty: Boolean = true,
        defaultWarrantyDays: Int = defaultDurationDays
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val safeDur = defaultDurationDays.coerceAtLeast(1)
        val safeWarrantyDays = if (hasWarranty) defaultWarrantyDays.coerceAtLeast(1) else 0
        viewModelScope.launch(Dispatchers.IO) {
            val entity = if (existing == null) {
                CustomProductEntity(
                    name = cleanName,
                    defaultSalePrice = defaultSalePrice.coerceAtLeast(0L),
                    defaultProfit = defaultProfit.coerceAtLeast(0L),
                    revenueModel = revenueModel,
                    defaultDurationDays = safeDur,
                    isActive = true,
                    isWithoutWarranty = !hasWarranty,
                    defaultWarrantyDays = safeWarrantyDays
                )
            } else {
                existing.copy(
                    name = cleanName,
                    defaultSalePrice = defaultSalePrice.coerceAtLeast(0L),
                    defaultProfit = defaultProfit.coerceAtLeast(0L),
                    revenueModel = revenueModel,
                    defaultDurationDays = safeDur,
                    isWithoutWarranty = !hasWarranty,
                    defaultWarrantyDays = safeWarrantyDays
                )
            }
            if (existing == null) {
                db.customProductDao().insertProduct(entity)
            } else {
                db.customProductDao().updateProduct(entity)
            }
        }
    }

    fun deleteProduct(product: CustomProductEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.customProductDao().deleteProduct(product)
        }
    }

    fun saveCustomSale(
        existing: CustomSaleEntity?,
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
        hasWarranty: Boolean = true,
        warrantyDays: Int = durationDays
    ) {
        val cleanName = productName.trim()
        if (cleanName.isBlank()) return
        val safeDur = durationDays.coerceAtLeast(1)
        val safeWarrantyDays = if (hasWarranty) warrantyDays.coerceAtLeast(1) else 0

        viewModelScope.launch(Dispatchers.IO) {
            if (existing == null) {
                val invoice = JalaliCalendar.generateInvoiceCode("PR", saleEpochDay)
                db.customProductDao().insertSale(
                    CustomSaleEntity(
                        productId = productId,
                        productName = cleanName,
                        revenueModel = revenueModel,
                        salePrice = salePrice.coerceAtLeast(0L),
                        profit = profit.coerceAtLeast(0L),
                        durationDays = safeDur,
                        saleEpochDay = saleEpochDay,
                        status = AccountStatus.ACTIVE,
                        accountIdentifier = accountIdentifier.trim(),
                        customerTelegramId = customerTelegramId.trim(),
                        customerName = customerName.trim(),
                        invoiceCode = invoice,
                        isWithoutWarranty = !hasWarranty,
                        warrantyDays = safeWarrantyDays,
                        notes = notes.trim()
                    )
                )
            } else {
                db.customProductDao().updateSale(
                    existing.copy(
                        productId = productId,
                        productName = cleanName,
                        revenueModel = revenueModel,
                        salePrice = salePrice.coerceAtLeast(0L),
                        profit = profit.coerceAtLeast(0L),
                        durationDays = safeDur,
                        saleEpochDay = saleEpochDay,
                        accountIdentifier = accountIdentifier.trim(),
                        customerTelegramId = customerTelegramId.trim(),
                        customerName = customerName.trim(),
                        isWithoutWarranty = !hasWarranty,
                        warrantyDays = safeWarrantyDays,
                        notes = notes.trim()
                    )
                )
            }
        }
    }

    fun refundCustomSale(
        sale: CustomSaleEntity,
        refundAmount: Long,
        stoppedEpochDay: Long,
        note: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedNotes = if (note.isBlank()) sale.notes else {
                if (sale.notes.isBlank()) "عودت وجه: ${note.trim()}" else "${sale.notes}\nعودت وجه: ${note.trim()}"
            }
            db.customProductDao().updateSale(
                sale.copy(
                    status = AccountStatus.REFUNDED,
                    stoppedEpochDay = stoppedEpochDay,
                    refundAmount = refundAmount.coerceAtLeast(0L),
                    notes = updatedNotes
                )
            )
        }
    }

    fun reactivateCustomSale(sale: CustomSaleEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.customProductDao().updateSale(
                sale.copy(
                    status = AccountStatus.ACTIVE,
                    stoppedEpochDay = null,
                    refundAmount = 0L
                )
            )
        }
    }

    fun deleteCustomSale(sale: CustomSaleEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.customProductDao().deleteSale(sale)
        }
    }

    fun saveExpense(
        existing: ExpenseEntity?,
        title: String,
        category: String,
        amount: Long,
        epochDay: Long,
        notes: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || amount <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            val entity = if (existing == null) {
                ExpenseEntity(
                    title = cleanTitle,
                    category = category.trim().ifBlank { "سایر" },
                    amount = amount.coerceAtLeast(0L),
                    epochDay = epochDay,
                    notes = notes.trim()
                )
            } else {
                existing.copy(
                    title = cleanTitle,
                    category = category.trim().ifBlank { "سایر" },
                    amount = amount.coerceAtLeast(0L),
                    epochDay = epochDay,
                    notes = notes.trim()
                )
            }
            if (existing == null) {
                db.expenseDao().insertExpense(entity)
            } else {
                db.expenseDao().updateExpense(entity)
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.expenseDao().deleteExpense(expense)
        }
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductsViewModel(db) as T
        }
    }
}
