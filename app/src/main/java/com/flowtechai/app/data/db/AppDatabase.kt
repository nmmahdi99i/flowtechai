package com.flowtechai.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FamilyOwnerEntity::class,
        FamilyMemberEntity::class,
        ReplacementLogEntity::class,
        VpnPlanEntity::class,
        VpnSaleEntity::class,
        CustomProductEntity::class,
        CustomSaleEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
    abstract fun vpnDao(): VpnDao
    abstract fun customProductDao(): CustomProductDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtechai_ledger.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
