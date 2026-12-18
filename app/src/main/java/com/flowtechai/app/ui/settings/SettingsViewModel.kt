package com.flowtechai.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowtechai.app.data.backup.BackupManager
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.util.JalaliCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val ownersCount: Int = 0,
    val membersCount: Int = 0,
    val vpnSalesCount: Int = 0,
    val customProductsCount: Int = 0,
    val customSalesCount: Int = 0,
    val expensesCount: Int = 0,
    val quickProfitsCount: Int = 0,
    val isBusy: Boolean = false
)

private data class FamilyCounts(val owners: Int, val members: Int)
private data class OtherCounts(val vpnSales: Int, val customProducts: Int, val customSales: Int, val expenses: Int, val quickProfits: Int)

class SettingsViewModel(private val db: AppDatabase) : ViewModel() {

    private val busyFlow = MutableStateFlow(false)

    private val familyCountsFlow = combine(
        db.familyDao().observeAllOwners(),
        db.familyDao().observeAllMembers()
    ) { owners, members ->
        FamilyCounts(owners.size, members.size)
    }

    private val otherCountsFlow = combine(
        db.vpnDao().observeAllSales(),
        db.customProductDao().observeAllProducts(),
        db.customProductDao().observeAllSales(),
        db.expenseDao().observeAllExpenses(),
        db.quickProfitDao().observeAllQuickProfits()
    ) { vpnSales, products, customSales, expenses, quickProfits ->
        OtherCounts(vpnSales.size, products.size, customSales.size, expenses.size, quickProfits.size)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        familyCountsFlow,
        otherCountsFlow,
        busyFlow
    ) { fam, other, busy ->
        SettingsUiState(
            ownersCount = fam.owners,
            membersCount = fam.members,
            vpnSalesCount = other.vpnSales,
            customProductsCount = other.customProducts,
            customSalesCount = other.customSales,
            expensesCount = other.expenses,
            quickProfitsCount = other.quickProfits,
            isBusy = busy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun exportBackupToUri(context: Context, uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            busyFlow.value = true
            val res = withContext(Dispatchers.IO) {
                BackupManager.exportToUri(context, db, uri)
            }
            busyFlow.value = false
            res.onSuccess { onResult(it) }
                .onFailure { onResult("خطا در بکاپ‌گیری: ${it.localizedMessage ?: ""}") }
        }
    }

    fun shareBackup(context: Context, onResult: (String) -> Unit) {
        viewModelScope.launch {
            busyFlow.value = true
            val res = withContext(Dispatchers.IO) {
                BackupManager.shareBackupFile(context, db)
            }
            busyFlow.value = false
            res.onFailure { onResult("خطا در اشتراک بکاپ: ${it.localizedMessage ?: ""}") }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            busyFlow.value = true
            val res = withContext(Dispatchers.IO) {
                BackupManager.restoreFromUri(context, db, uri)
            }
            busyFlow.value = false
            res.onSuccess { s ->
                val totalRecords = s.ownersCount + s.membersCount + s.vpnSalesCount + s.customSalesCount + s.expensesCount + s.quickProfitsCount
                val faCount = JalaliCalendar.toPersianDigits(totalRecords.toString())
                onResult("بازیابی کامل انجام شد! ($faCount رکورد از بکاپ ${s.exportedDate})")
            }.onFailure {
                onResult("خطا در بازیابی بکاپ: ${it.localizedMessage ?: "فایل نامعتبر"}")
            }
        }
    }

    fun resetAllData(onResult: (String) -> Unit) {
        viewModelScope.launch {
            busyFlow.value = true
            withContext(Dispatchers.IO) {
                BackupManager.resetAllData(db)
            }
            busyFlow.value = false
            onResult("تمامی فروش‌ها و هزینه‌ها پاک‌سازی شد")
        }
    }

    class Factory(private val db: AppDatabase) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(db) as T
        }
    }
}
