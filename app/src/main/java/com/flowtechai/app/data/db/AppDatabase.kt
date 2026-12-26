package com.flowtechai.app.data.db

import android.content.Context
import androidx.annotation.Keep
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Keep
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
    version = 5,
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

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String
        ) {
            val existing = mutableSetOf<String>()
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                if (nameIdx >= 0) {
                    while (cursor.moveToNext()) {
                        existing.add(cursor.getString(nameIdx))
                    }
                }
            }
            if (column !in existing) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $definition")
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "family_members", "isWithoutWarranty", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "family_members", "warrantyDays", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "vpn_plans", "isWithoutWarranty", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "vpn_plans", "defaultWarrantyDays", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "vpn_sales", "isWithoutWarranty", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "vpn_sales", "warrantyDays", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "custom_products", "isWithoutWarranty", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "custom_products", "defaultWarrantyDays", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "custom_sales", "isWithoutWarranty", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "custom_sales", "warrantyDays", "INTEGER NOT NULL DEFAULT 0")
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

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val existingColumns = mutableSetOf<String>()
                db.query("PRAGMA table_info(`family_owners`)").use { cursor ->
                    val nameIdx = cursor.getColumnIndex("name")
                    if (nameIdx >= 0) {
                        while (cursor.moveToNext()) {
                            existingColumns.add(cursor.getString(nameIdx))
                        }
                    }
                }
                if ("isLimited" !in existingColumns) {
                    db.execSQL("ALTER TABLE `family_owners` ADD COLUMN `isLimited` INTEGER NOT NULL DEFAULT 0")
                }
                if ("limitDurationDays" !in existingColumns) {
                    db.execSQL("ALTER TABLE `family_owners` ADD COLUMN `limitDurationDays` INTEGER NOT NULL DEFAULT 30")
                }
                if ("limitEndTimestamp" !in existingColumns) {
                    db.execSQL("ALTER TABLE `family_owners` ADD COLUMN `limitEndTimestamp` INTEGER")
                }
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "family_owners", "healthScore", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "family_owners", "isResting", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "family_owners", "lastInviteEpochDay", "INTEGER")
                addColumnIfMissing(db, "family_owners", "lastRemoveEpochDay", "INTEGER")
                addColumnIfMissing(db, "family_owners", "lastFailedInviteEpochDay", "INTEGER")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtechai_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
