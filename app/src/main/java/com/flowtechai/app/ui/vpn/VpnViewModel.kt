package com.flowtechai.app.ui.vpn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.data.db.VpnSaleEntity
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

data class VpnUiState(
    val todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val searchQuery: String = "",
    val plans: List<VpnPlanEntity> = emptyList(),
    val sales: List<VpnSaleEntity> = emptyList(),
    val filteredSales: List<VpnSaleEntity> = emptyList(),
    val todayProfit: Long = 0L,
    val totalProfit: Long = 0L,
    val totalRevenue: Long = 0L,
    val totalSalesCount: Int = 0
)

fun VpnSaleEntity.toInvoicePayload(): InvoicePayload {
    val volumeLabel = if (volumeGb > 0) {
        "${JalaliCalendar.toPersianDigits(volumeGb.toString())} گیگ"
    } else ""
    val title = if (planName.isNotBlank()) planName else "اشتراک فیلترشکن $volumeLabel".trim()
    return InvoicePayload(
        invoiceCode = invoiceCode,
        productTitle = title,
        productCategory = "فیلترشکن",
        accountIdentifier = accountIdentifier.ifBlank { "اکانت اختصاصی $volumeLabel".trim() },
        customerName = customerName,
        customerTelegramId = customerTelegramId,
        salePrice = salePrice,
        startEpochDay = saleEpochDay,
        endEpochDay = endEpochDay,
        durationDays = durationDays,
        warrantyNote = formatWarrantyNote(
            isWithoutWarranty = isWithoutWarranty,
            warrantyDays = warrantyDays,
            durationDays = durationDays,
            startEpochDay = saleEpochDay
        ),
        notes = notes
    )
}

class VpnViewModel(private val db: AppDatabase) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")

    val uiState: StateFlow<VpnUiState> = combine(
        db.vpnDao().observeAllPlans(),
        db.vpnDao().observeAllSales(),
        searchQueryFlow,
        DateClock.todayEpochDay
    ) { plans, sales, query, today ->
        val trimmed = query.trim()

        val filtered = if (trimmed.isBlank()) {
            sales
        } else {
            sales.filter { s ->
                s.planName.contains(trimmed, ignoreCase = true) ||
                    s.accountIdentifier.contains(trimmed, ignoreCase = true) ||
                    s.customerTelegramId.contains(trimmed, ignoreCase = true) ||
                    s.customerName.contains(trimmed, ignoreCase = true) ||
                    s.invoiceCode.contains(trimmed, ignoreCase = true)
            }
        }

        val todayProfit = sales.filter { it.saleEpochDay == today }.sumOf { it.profit }
        val totalProfit = sales.sumOf { it.profit }
        val totalRevenue = sales.sumOf { it.salePrice }

        VpnUiState(
            todayEpochDay = today,
            searchQuery = query,
            plans = plans,
            sales = sales,
            filteredSales = filtered,
            todayProfit = todayProfit,
            totalProfit = totalProfit,
            totalRevenue = totalRevenue,
            totalSalesCount = sales.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VpnUiState()
    )

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun savePlan(
        existing: VpnPlanEntity?,
        name: String,
        volumeGb: Int,
        defaultSalePrice: Long,
        defaultProfit: Long,
        defaultDurationDays: Int,
        hasWarranty: Boolean = true,
        defaultWarrantyDays: Int = defaultDurationDays
    ) {
        val cleanName = name.trim().ifBlank { "فیلترشکن ${JalaliCalendar.toPersianDigits(volumeGb.toString())} گیگ" }
        val safeDur = defaultDurationDays.coerceAtLeast(1)
        val safeWarrantyDays = if (hasWarranty) defaultWarrantyDays.coerceAtLeast(1) else 0
        viewModelScope.launch(Dispatchers.IO) {
            val entity = if (existing == null) {
                VpnPlanEntity(
                    name = cleanName,
                    volumeGb = volumeGb.coerceAtLeast(1),
                    defaultSalePrice = defaultSalePrice.coerceAtLeast(0L),
                    defaultProfit = defaultProfit.coerceAtLeast(0L),
                    defaultDurationDays = safeDur,
                    isActive = true,
                    isWithoutWarranty = !hasWarranty,
                    defaultWarrantyDays = safeWarrantyDays
                )
            } else {
                existing.copy(
                    name = cleanName,
                    volumeGb = volumeGb.coerceAtLeast(1),
                    defaultSalePrice = defaultSalePrice.coerceAtLeast(0L),
                    defaultProfit = defaultProfit.coerceAtLeast(0L),
                    defaultDurationDays = safeDur,
                    isWithoutWarranty = !hasWarranty,
                    defaultWarrantyDays = safeWarrantyDays
                )
            }
            if (existing == null) {
                db.vpnDao().insertPlan(entity)
            } else {
                db.vpnDao().updatePlan(entity)
            }
        }
    }

    fun deletePlan(plan: VpnPlanEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.vpnDao().deletePlan(plan)
        }
    }

    fun saveSale(
        existing: VpnSaleEntity?,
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
        hasWarranty: Boolean = true,
        warrantyDays: Int = durationDays
    ) {
        val safeDuration = durationDays.coerceAtLeast(1)
        val safeWarrantyDays = if (hasWarranty) warrantyDays.coerceAtLeast(1) else 0
        val cleanPlanName = planName.trim().ifBlank {
            "فیلترشکن ${JalaliCalendar.toPersianDigits(volumeGb.toString())} گیگ"
        }

        viewModelScope.launch(Dispatchers.IO) {
            if (existing == null) {
                val invoice = JalaliCalendar.generateInvoiceCode("VP", saleEpochDay)
                db.vpnDao().insertSale(
                    VpnSaleEntity(
                        planId = planId,
                        planName = cleanPlanName,
                        volumeGb = volumeGb.coerceAtLeast(1),
                        salePrice = salePrice.coerceAtLeast(0L),
                        profit = profit.coerceAtLeast(0L),
                        durationDays = safeDuration,
                        saleEpochDay = saleEpochDay,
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
                db.vpnDao().updateSale(
                    existing.copy(
                        planId = planId,
                        planName = cleanPlanName,
                        volumeGb = volumeGb.coerceAtLeast(1),
                        salePrice = salePrice.coerceAtLeast(0L),
                        profit = profit.coerceAtLeast(0L),
                        durationDays = safeDuration,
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

    fun deleteSale(sale: VpnSaleEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.vpnDao().deleteSale(sale)
        }
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VpnViewModel(db) as T
        }
    }
}
