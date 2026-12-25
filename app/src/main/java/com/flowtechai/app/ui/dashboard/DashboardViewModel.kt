package com.flowtechai.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.DailyLedgerEntry
import com.flowtechai.app.domain.DailyLedgerSummary
import com.flowtechai.app.domain.DailyTrendPoint
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.PeriodFinancialSummary
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.util.DateClock
import com.flowtechai.app.util.JalaliCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class OrderCategory(val label: String) {
    ALL("همه"),
    GEMINI("جمنای"),
    VPN("فیلترشکن"),
    CUSTOM("محصولات"),
    QUICK_PROFIT("سود سریع")
}

data class DashboardOrderItem(
    val id: String,
    val entityId: Long,
    val category: OrderCategory,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val epochDay: Long,
    val createdAtMillis: Long,
    val isRefunded: Boolean = false,
    val invoiceCode: String = "",
    val quickProfitEntity: QuickProfitEntity? = null
)

data class PaginatedLedgerSlice(
    val items: List<DailyLedgerEntry>,
    val currentPage: Int,
    val totalPages: Int,
    val totalEntries: Int
)

data class DashboardUiState(
    val todayEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val selectedFilter: TimeRangeFilter = TimeRangeFilter.ALL_TIME,
    val selectedLedgerEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val periodSummary: PeriodFinancialSummary = PeriodFinancialSummary(
        range = TimeRangeFilter.ALL_TIME,
        realizedTotal = 0L,
        potentialTotal = 0L,
        remainingUnrealized = 0L,
        netProfit = 0L,
        totalCostsAndExpenses = 0L,
        geminiRealized = 0L,
        geminiPotential = 0L,
        geminiDailyRunRateToday = 0L,
        activeGeminiMembersCount = 0,
        expiringSoonMembersCount = 0,
        vpnRealized = 0L,
        vpnSalesCount = 0,
        customRealized = 0L,
        customPotential = 0L,
        customSalesCount = 0,
        quickProfitTotal = 0L,
        quickProfitCount = 0,
        cumulativeRealizedTotal = 0L,
        cumulativePotentialTotal = 0L,
        realizationPercent = 0f,
        geminiRealizationPercent = 0f
    ),
    val dailyLedger: DailyLedgerSummary = DailyLedgerSummary(
        epochDay = JalaliCalendar.todayEpochDay(),
        geminiIncome = 0L,
        vpnIncome = 0L,
        customIncome = 0L,
        quickProfitIncome = 0L,
        totalIncome = 0L,
        totalExpensesAndRefunds = 0L,
        netDayIncome = 0L,
        entries = emptyList()
    ),
    val paginatedLedgerEntries: List<DailyLedgerEntry> = emptyList(),
    val ledgerCurrentPage: Int = 1,
    val ledgerTotalPages: Int = 1,
    val ledgerPageSize: Int = DashboardViewModel.LEDGER_PAGE_SIZE,
    val ledgerTotalEntries: Int = 0,
    val trendPoints: List<DailyTrendPoint> = emptyList(),
    // بخش سفارش‌ها (مرتب‌سازی نزولی + فیلتر + صفحه‌بندی)
    val orderSearchQuery: String = "",
    val selectedOrderCategory: OrderCategory = OrderCategory.ALL,
    val paginatedOrders: List<DashboardOrderItem> = emptyList(),
    val totalFilteredOrders: Int = 0,
    val totalAllOrders: Int = 0,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val pageSize: Int = DashboardViewModel.ORDERS_PAGE_SIZE,
    val quickProfitsCount: Int = 0,
    val quickProfitsTotal: Long = 0L,
    val latestOrderKey: String? = null
)

private data class FamilySnapshot(
    val owners: List<FamilyOwnerEntity>,
    val members: List<FamilyMemberEntity>,
    val replacementLogs: List<ReplacementLogEntity>
)

private data class SalesAndExpensesSnapshot(
    val vpnSales: List<VpnSaleEntity>,
    val customSales: List<CustomSaleEntity>,
    val expenses: List<ExpenseEntity>,
    val quickProfits: List<QuickProfitEntity>
)

private data class DashboardControls(
    val filter: TimeRangeFilter,
    val ledgerDay: Long,
    val today: Long,
    val ledgerPage: Int
)

private data class OrderControls(
    val query: String,
    val category: OrderCategory,
    val page: Int
)

class DashboardViewModel(private val db: AppDatabase) : ViewModel() {

    private val selectedFilter = MutableStateFlow(TimeRangeFilter.ALL_TIME)
    private val selectedLedgerEpochDay = MutableStateFlow<Long?>(null)
    private val ledgerPage = MutableStateFlow(1)

    private val orderSearchQuery = MutableStateFlow("")
    private val selectedOrderCategory = MutableStateFlow(OrderCategory.ALL)
    private val ordersPage = MutableStateFlow(1)

    private var lastKnownTotalOrders = -1
    private var lastKnownLatestOrderId: String? = null
    private var lastLedgerEpochDay: Long? = null

    private val familyFlow = combine(
        db.familyDao().observeAllOwners(),
        db.familyDao().observeAllMembers(),
        db.familyDao().observeAllReplacementLogs()
    ) { owners, members, logs ->
        FamilySnapshot(owners, members, logs)
    }

    private val salesAndExpensesFlow = combine(
        db.vpnDao().observeAllSales(),
        db.customProductDao().observeAllSales(),
        db.expenseDao().observeAllExpenses(),
        db.quickProfitDao().observeAllQuickProfits()
    ) { vpnSales, customSales, expenses, quickProfits ->
        SalesAndExpensesSnapshot(vpnSales, customSales, expenses, quickProfits)
    }

    private val controlsFlow = combine(
        selectedFilter,
        selectedLedgerEpochDay,
        DateClock.todayEpochDay,
        ledgerPage
    ) { filter, customLedgerDay, today, currentLedgerPage ->
        DashboardControls(
            filter = filter,
            ledgerDay = customLedgerDay ?: today,
            today = today,
            ledgerPage = currentLedgerPage
        )
    }

    private val orderControlsFlow = combine(
        orderSearchQuery,
        selectedOrderCategory,
        ordersPage
    ) { query, category, page ->
        OrderControls(query = query, category = category, page = page)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        familyFlow,
        salesAndExpensesFlow,
        controlsFlow,
        orderControlsFlow
    ) { family, salesExp, controls, orderControls ->
        val today = controls.today

        val summary = FinanceEngine.computePeriodSummary(
            filter = controls.filter,
            todayEpochDay = today,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses,
            quickProfits = salesExp.quickProfits
        )

        val ledger = FinanceEngine.computeDailyLedger(
            targetEpochDay = controls.ledgerDay,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses,
            quickProfits = salesExp.quickProfits
        )

        val ledgerDayChanged = lastLedgerEpochDay != null && lastLedgerEpochDay != controls.ledgerDay
        lastLedgerEpochDay = controls.ledgerDay
        val targetLedgerPage = if (ledgerDayChanged) 1 else controls.ledgerPage
        val ledgerSlice = paginateLedgerEntries(
            entries = ledger.entries,
            requestedPage = targetLedgerPage,
            pageSize = LEDGER_PAGE_SIZE
        )

        val trend = FinanceEngine.computeDailyTrend(
            endEpochDay = today,
            daysCount = 14,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses,
            quickProfits = salesExp.quickProfits
        )

        // تجمیع و مرتب‌سازی نزولی تمام سفارش‌ها (تاریخ نزولی، سپس زمان ثبت و ID نزولی)
        val allOrders = buildList {
            for (m in family.members) {
                val custMeta = listOf(m.customerTelegramId, m.customerName)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                val subtitle = buildString {
                    if (custMeta.isNotBlank()) append("$custMeta • ")
                    append("${JalaliCalendar.toPersianDigits(m.durationDays.toString())} روزه")
                    if (m.status == AccountStatus.REFUNDED) append(" • عودت وجه")
                }
                add(
                    DashboardOrderItem(
                        id = "gm_${m.id}",
                        entityId = m.id,
                        category = OrderCategory.GEMINI,
                        title = m.memberEmail,
                        subtitle = subtitle,
                        amount = m.salePrice,
                        epochDay = m.startEpochDay,
                        createdAtMillis = m.createdAtMillis,
                        isRefunded = m.status == AccountStatus.REFUNDED,
                        invoiceCode = m.invoiceCode
                    )
                )
            }
            for (v in salesExp.vpnSales) {
                val custMeta = v.customerTelegramId.ifBlank { v.accountIdentifier.ifBlank { v.customerName } }
                val subtitle = buildString {
                    if (custMeta.isNotBlank()) append("$custMeta • ")
                    append("فروش ${JalaliCalendar.formatToman(v.salePrice)}")
                }
                add(
                    DashboardOrderItem(
                        id = "vpn_${v.id}",
                        entityId = v.id,
                        category = OrderCategory.VPN,
                        title = v.planName,
                        subtitle = subtitle,
                        amount = v.profit,
                        epochDay = v.saleEpochDay,
                        createdAtMillis = v.createdAtMillis,
                        invoiceCode = v.invoiceCode
                    )
                )
            }
            for (c in salesExp.customSales) {
                val custMeta = c.customerTelegramId.ifBlank { c.accountIdentifier.ifBlank { c.customerName } }
                val subtitle = buildString {
                    if (custMeta.isNotBlank()) append("$custMeta • ")
                    append("فروش ${JalaliCalendar.formatToman(c.salePrice)}")
                    if (c.status == AccountStatus.REFUNDED) append(" • عودت وجه")
                }
                add(
                    DashboardOrderItem(
                        id = "cus_${c.id}",
                        entityId = c.id,
                        category = OrderCategory.CUSTOM,
                        title = c.productName,
                        subtitle = subtitle,
                        amount = c.profit,
                        epochDay = c.saleEpochDay,
                        createdAtMillis = c.createdAtMillis,
                        isRefunded = c.status == AccountStatus.REFUNDED,
                        invoiceCode = c.invoiceCode
                    )
                )
            }
            for (qp in salesExp.quickProfits) {
                add(
                    DashboardOrderItem(
                        id = "qp_${qp.id}",
                        entityId = qp.id,
                        category = OrderCategory.QUICK_PROFIT,
                        title = "سود سریع (افزوده‌شده دستی)",
                        subtitle = "ثبت مستقیم در درآمد کل",
                        amount = qp.amount,
                        epochDay = qp.epochDay,
                        createdAtMillis = qp.createdAtMillis,
                        quickProfitEntity = qp
                    )
                )
            }
        }.sortedWith(
            compareByDescending<DashboardOrderItem> { it.epochDay }
                .thenByDescending { it.createdAtMillis }
                .thenByDescending { it.entityId }
        )

        val latestOrderId = allOrders.firstOrNull()?.id
        val isNewOrderAdded = lastKnownTotalOrders != -1 &&
            (allOrders.size > lastKnownTotalOrders || (latestOrderId != null && latestOrderId != lastKnownLatestOrderId))
        lastKnownTotalOrders = allOrders.size
        lastKnownLatestOrderId = latestOrderId

        val (rangeStart, rangeEnd) = FinanceEngine.resolveRangeBounds(controls.filter, today)
        val trimmedQuery = orderControls.query.trim()
        val normalizedQueryDigits = JalaliCalendar.toEnglishDigits(trimmedQuery).filter { it.isDigit() }

        val filteredOrders = allOrders.filter { item ->
            val inRange = (controls.filter == TimeRangeFilter.ALL_TIME) || (item.epochDay in rangeStart..rangeEnd)
            val matchCat = (orderControls.category == OrderCategory.ALL) || (item.category == orderControls.category)
            val matchQuery = if (trimmedQuery.isBlank()) {
                true
            } else {
                item.title.contains(trimmedQuery, ignoreCase = true) ||
                    item.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                    item.invoiceCode.contains(trimmedQuery, ignoreCase = true) ||
                    item.category.label.contains(trimmedQuery, ignoreCase = true) ||
                    (normalizedQueryDigits.isNotEmpty() && item.amount.toString().contains(normalizedQueryDigits))
            }
            inRange && matchCat && matchQuery
        }

        val totalFiltered = filteredOrders.size
        val totalPages = ((totalFiltered + ORDERS_PAGE_SIZE - 1) / ORDERS_PAGE_SIZE).coerceAtLeast(1)
        val resolvedPage = if (isNewOrderAdded) {
            1
        } else {
            orderControls.page.coerceIn(1, totalPages)
        }
        val paginated = filteredOrders
            .drop((resolvedPage - 1) * ORDERS_PAGE_SIZE)
            .take(ORDERS_PAGE_SIZE)

        DashboardUiState(
            todayEpochDay = today,
            selectedFilter = controls.filter,
            selectedLedgerEpochDay = controls.ledgerDay,
            periodSummary = summary,
            dailyLedger = ledger,
            paginatedLedgerEntries = ledgerSlice.items,
            ledgerCurrentPage = ledgerSlice.currentPage,
            ledgerTotalPages = ledgerSlice.totalPages,
            ledgerPageSize = LEDGER_PAGE_SIZE,
            ledgerTotalEntries = ledgerSlice.totalEntries,
            trendPoints = trend,
            orderSearchQuery = orderControls.query,
            selectedOrderCategory = orderControls.category,
            paginatedOrders = paginated,
            totalFilteredOrders = totalFiltered,
            totalAllOrders = allOrders.size,
            currentPage = resolvedPage,
            totalPages = totalPages,
            pageSize = ORDERS_PAGE_SIZE,
            quickProfitsCount = salesExp.quickProfits.size,
            quickProfitsTotal = salesExp.quickProfits.sumOf { it.amount },
            latestOrderKey = latestOrderId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DashboardUiState()
    )

    fun selectTimeRange(filter: TimeRangeFilter) {
        selectedFilter.value = filter
        ordersPage.value = 1
        ledgerPage.value = 1
    }

    fun selectLedgerDay(epochDay: Long) {
        val today = DateClock.todayEpochDay.value
        selectedLedgerEpochDay.value = if (epochDay == today) null else epochDay
        ledgerPage.value = 1
    }

    fun stepLedgerDay(deltaDays: Long) {
        val current = selectedLedgerEpochDay.value ?: DateClock.todayEpochDay.value
        selectLedgerDay(current + deltaDays)
    }

    fun resetLedgerToToday() {
        selectedLedgerEpochDay.value = null
        ledgerPage.value = 1
    }

    fun setLedgerPage(page: Int) {
        ledgerPage.value = page.coerceAtLeast(1)
    }

    fun updateOrderSearchQuery(query: String) {
        orderSearchQuery.value = query
        ordersPage.value = 1
        ledgerPage.value = 1
    }

    fun selectOrderCategory(category: OrderCategory) {
        selectedOrderCategory.value = category
        ordersPage.value = 1
        ledgerPage.value = 1
    }

    fun setOrdersPage(page: Int) {
        ordersPage.value = page.coerceAtLeast(1)
    }

    fun addQuickProfit(amount: Long) {
        if (amount <= 0L) return
        val today = DateClock.todayEpochDay.value
        ordersPage.value = 1
        viewModelScope.launch(Dispatchers.IO) {
            db.quickProfitDao().insertQuickProfit(
                QuickProfitEntity(
                    amount = amount,
                    epochDay = today,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteQuickProfit(entry: QuickProfitEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.quickProfitDao().deleteQuickProfit(entry)
        }
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(db) as T
        }
    }

    companion object {
        const val ORDERS_PAGE_SIZE = 10
        const val LEDGER_PAGE_SIZE = 7

        fun paginateLedgerEntries(
            entries: List<DailyLedgerEntry>,
            requestedPage: Int,
            pageSize: Int = LEDGER_PAGE_SIZE
        ): PaginatedLedgerSlice {
            val safePageSize = pageSize.coerceAtLeast(1)
            val totalEntries = entries.size
            val totalPages = if (totalEntries == 0) 1 else ((totalEntries + safePageSize - 1) / safePageSize)
            val safePage = requestedPage.coerceIn(1, totalPages)
            val startIndex = ((safePage - 1) * safePageSize).coerceIn(0, totalEntries)
            val endIndex = (startIndex + safePageSize).coerceAtMost(totalEntries)
            val slice = if (startIndex < endIndex) entries.subList(startIndex, endIndex) else emptyList()
            return PaginatedLedgerSlice(
                items = slice,
                currentPage = safePage,
                totalPages = totalPages,
                totalEntries = totalEntries
            )
        }
    }
}
