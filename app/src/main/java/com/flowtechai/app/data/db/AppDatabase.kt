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
        ExpenseEntity::class,
        QuickProfitEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
    abstract fun vpnDao(): VpnDao
    abstract fun customProductDao(): CustomProductDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun quickProfitDao(): QuickProfitDao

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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quick_profits` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `epochDay` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quick_profits_epochDay` ON `quick_profits` (`epochDay`)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtechai_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
