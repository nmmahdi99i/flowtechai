package com.flowtechai.app.data.db

import androidx.annotation.Keep
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Keep
@Dao
interface FamilyDao {
    @Query("SELECT * FROM family_owners ORDER BY isActive DESC, id DESC")
    fun observeAllOwners(): Flow<List<FamilyOwnerEntity>>

    @Query("SELECT * FROM family_owners")
    suspend fun getAllOwnersOnce(): List<FamilyOwnerEntity>

    @Query("SELECT * FROM family_owners WHERE id = :ownerId LIMIT 1")
    suspend fun getOwnerById(ownerId: Long): FamilyOwnerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwner(owner: FamilyOwnerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwners(owners: List<FamilyOwnerEntity>)

    @Update
    suspend fun updateOwner(owner: FamilyOwnerEntity)

    @Delete
    suspend fun deleteOwner(owner: FamilyOwnerEntity)

    @Query("SELECT * FROM family_members ORDER BY startEpochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members")
    suspend fun getAllMembersOnce(): List<FamilyMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<FamilyMemberEntity>)

    @Update
    suspend fun updateMember(member: FamilyMemberEntity)

    @Delete
    suspend fun deleteMember(member: FamilyMemberEntity)

    @Query("SELECT * FROM replacement_logs ORDER BY replacedEpochDay DESC, id DESC")
    fun observeAllReplacementLogs(): Flow<List<ReplacementLogEntity>>

    @Query("SELECT * FROM replacement_logs")
    suspend fun getAllReplacementLogsOnce(): List<ReplacementLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReplacementLog(log: ReplacementLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReplacementLogs(logs: List<ReplacementLogEntity>)

    @Query("DELETE FROM replacement_logs")
    suspend fun clearReplacementLogs()

    @Query("DELETE FROM family_members")
    suspend fun clearMembers()

    @Query("DELETE FROM family_owners")
    suspend fun clearOwners()
}

@Keep
@Dao
interface VpnDao {
    @Query("SELECT * FROM vpn_plans WHERE isActive = 1 ORDER BY volumeGb ASC")
    fun observeActivePlans(): Flow<List<VpnPlanEntity>>

    @Query("SELECT * FROM vpn_plans ORDER BY volumeGb ASC")
    fun observeAllPlans(): Flow<List<VpnPlanEntity>>

    @Query("SELECT * FROM vpn_plans")
    suspend fun getAllPlansOnce(): List<VpnPlanEntity>

    @Query("SELECT COUNT(*) FROM vpn_plans")
    suspend fun getPlanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: VpnPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<VpnPlanEntity>)

    @Update
    suspend fun updatePlan(plan: VpnPlanEntity)

    @Delete
    suspend fun deletePlan(plan: VpnPlanEntity)

    @Query("SELECT * FROM vpn_sales ORDER BY saleEpochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllSales(): Flow<List<VpnSaleEntity>>

    @Query("SELECT * FROM vpn_sales")
    suspend fun getAllSalesOnce(): List<VpnSaleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: VpnSaleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSales(sales: List<VpnSaleEntity>)

    @Update
    suspend fun updateSale(sale: VpnSaleEntity)

    @Delete
    suspend fun deleteSale(sale: VpnSaleEntity)

    @Query("DELETE FROM vpn_sales")
    suspend fun clearSales()

    @Query("DELETE FROM vpn_plans")
    suspend fun clearPlans()
}

@Keep
@Dao
interface CustomProductDao {
    @Query("SELECT * FROM custom_products WHERE isActive = 1 ORDER BY id DESC")
    fun observeActiveProducts(): Flow<List<CustomProductEntity>>

    @Query("SELECT * FROM custom_products ORDER BY id DESC")
    fun observeAllProducts(): Flow<List<CustomProductEntity>>

    @Query("SELECT * FROM custom_products")
    suspend fun getAllProductsOnce(): List<CustomProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CustomProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<CustomProductEntity>)

    @Update
    suspend fun updateProduct(product: CustomProductEntity)

    @Delete
    suspend fun deleteProduct(product: CustomProductEntity)

    @Query("SELECT * FROM custom_sales ORDER BY saleEpochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllSales(): Flow<List<CustomSaleEntity>>

    @Query("SELECT * FROM custom_sales")
    suspend fun getAllSalesOnce(): List<CustomSaleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: CustomSaleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSales(sales: List<CustomSaleEntity>)

    @Update
    suspend fun updateSale(sale: CustomSaleEntity)

    @Delete
    suspend fun deleteSale(sale: CustomSaleEntity)

    @Query("DELETE FROM custom_sales")
    suspend fun clearSales()

    @Query("DELETE FROM custom_products")
    suspend fun clearProducts()
}

@Keep
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY epochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()
}

@Keep
@Dao
interface QuickProfitDao {
    @Query("SELECT * FROM quick_profits ORDER BY epochDay DESC, createdAtMillis DESC, id DESC")
    fun observeAllQuickProfits(): Flow<List<QuickProfitEntity>>

    @Query("SELECT * FROM quick_profits")
    suspend fun getAllQuickProfitsOnce(): List<QuickProfitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickProfit(entry: QuickProfitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickProfits(entries: List<QuickProfitEntity>)

    @Delete
    suspend fun deleteQuickProfit(entry: QuickProfitEntity)

    @Query("DELETE FROM quick_profits")
    suspend fun clearQuickProfits()
}
