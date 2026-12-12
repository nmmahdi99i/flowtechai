package com.flowtechai.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.DailyLedgerSummary
import com.flowtechai.app.domain.DailyTrendPoint
import com.flowtechai.app.domain.FinanceEngine
import com.flowtechai.app.domain.PeriodFinancialSummary
import com.flowtechai.app.domain.TimeRangeFilter
import com.flowtechai.app.util.DateClock
import com.flowtechai.app.util.JalaliCalendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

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
        totalIncome = 0L,
        totalExpensesAndRefunds = 0L,
        netDayIncome = 0L,
        entries = emptyList()
    ),
    val trendPoints: List<DailyTrendPoint> = emptyList()
)

private data class FamilySnapshot(
    val owners: List<FamilyOwnerEntity>,
    val members: List<FamilyMemberEntity>,
    val replacementLogs: List<ReplacementLogEntity>
)

private data class SalesAndExpensesSnapshot(
    val vpnSales: List<VpnSaleEntity>,
    val customSales: List<CustomSaleEntity>,
    val expenses: List<ExpenseEntity>
)

private data class DashboardControls(
    val filter: TimeRangeFilter,
    val ledgerDay: Long,
    val today: Long
)

class DashboardViewModel(private val db: AppDatabase) : ViewModel() {

    private val selectedFilter = MutableStateFlow(TimeRangeFilter.ALL_TIME)
    private val selectedLedgerEpochDay = MutableStateFlow<Long?>(null)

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
        db.expenseDao().observeAllExpenses()
    ) { vpnSales, customSales, expenses ->
        SalesAndExpensesSnapshot(vpnSales, customSales, expenses)
    }

    private val controlsFlow = combine(
        selectedFilter,
        selectedLedgerEpochDay,
        DateClock.todayEpochDay
    ) { filter, customLedgerDay, today ->
        DashboardControls(
            filter = filter,
            ledgerDay = customLedgerDay ?: today,
            today = today
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        familyFlow,
        salesAndExpensesFlow,
        controlsFlow
    ) { family, salesExp, controls ->
        val today = controls.today

        val summary = FinanceEngine.computePeriodSummary(
            filter = controls.filter,
            todayEpochDay = today,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses
        )

        val ledger = FinanceEngine.computeDailyLedger(
            targetEpochDay = controls.ledgerDay,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses
        )

        val trend = FinanceEngine.computeDailyTrend(
            endEpochDay = today,
            daysCount = 14,
            owners = family.owners,
            members = family.members,
            replacementLogs = family.replacementLogs,
            vpnSales = salesExp.vpnSales,
            customSales = salesExp.customSales,
            expenses = salesExp.expenses
        )

        DashboardUiState(
            todayEpochDay = today,
            selectedFilter = controls.filter,
            selectedLedgerEpochDay = controls.ledgerDay,
            periodSummary = summary,
            dailyLedger = ledger,
            trendPoints = trend
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DashboardUiState()
    )

    fun selectTimeRange(filter: TimeRangeFilter) {
        selectedFilter.value = filter
    }

    fun selectLedgerDay(epochDay: Long) {
        val today = DateClock.todayEpochDay.value
        selectedLedgerEpochDay.value = if (epochDay == today) null else epochDay
    }

    fun stepLedgerDay(deltaDays: Long) {
        val current = selectedLedgerEpochDay.value ?: DateClock.todayEpochDay.value
        selectLedgerDay(current + deltaDays)
    }

    fun resetLedgerToToday() {
        selectedLedgerEpochDay.value = null
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(db) as T
        }
    }
}
