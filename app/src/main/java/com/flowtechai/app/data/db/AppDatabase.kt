package com.flowtechai.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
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

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE family_members ADD COLUMN isWithoutWarranty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE family_members ADD COLUMN warrantyDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vpn_plans ADD COLUMN isWithoutWarranty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vpn_plans ADD COLUMN defaultWarrantyDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vpn_sales ADD COLUMN isWithoutWarranty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vpn_sales ADD COLUMN warrantyDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_products ADD COLUMN isWithoutWarranty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_products ADD COLUMN defaultWarrantyDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_sales ADD COLUMN isWithoutWarranty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_sales ADD COLUMN warrantyDays INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtechai_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
