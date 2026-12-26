package com.flowtechai.app.data.db

import android.content.Context
import androidx.annotation.Keep
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.OwnerScoreEvent
import com.flowtechai.app.domain.ScoreEventReason
import com.flowtechai.app.util.JalaliCalendar
import java.util.UUID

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
    version = 6,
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

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "family_owners", "scoreEventsJson", "TEXT NOT NULL DEFAULT '[]'")
                addColumnIfMissing(db, "family_owners", "isManualRest", "INTEGER NOT NULL DEFAULT 0")

                // حفظ حالت استراحت دستی کاربر برای رکوردهایی که با امتیاز زیر ۱۰ دستی روی استراحت بودند
                db.execSQL(
                    "UPDATE `family_owners` SET `isManualRest` = 1 WHERE `isResting` = 1 AND `healthScore` < ${GmailHealthEngine.REST_MODE_THRESHOLD}"
                )

                // انتقال بدون از دست رفتن امتیازهای قبلی به یک رویداد دستی به تاریخ امروز (پنجره ۳۰ روزه)
                val todayEpochDay = JalaliCalendar.todayEpochDay()
                val legacyRows = mutableListOf<Pair<Long, Int>>()
                db.query(
                    "SELECT `id`, `healthScore` FROM `family_owners` WHERE `healthScore` > 0 AND (`scoreEventsJson` IS NULL OR `scoreEventsJson` = '' OR `scoreEventsJson` = '[]')"
                ).use { cursor ->
                    val idIdx = cursor.getColumnIndex("id")
                    val scoreIdx = cursor.getColumnIndex("healthScore")
                    if (idIdx >= 0 && scoreIdx >= 0) {
                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(idIdx)
                            val score = cursor.getInt(scoreIdx).coerceIn(1, GmailHealthEngine.MAX_HEALTH_SCORE)
                            legacyRows.add(id to score)
                        }
                    }
                }
                for ((ownerId, legacyScore) in legacyRows) {
                    val json = GmailHealthEngine.serializeScoreEvents(
                        listOf(
                            OwnerScoreEvent(
                                id = UUID.randomUUID().toString(),
                                epochDay = todayEpochDay,
                                points = legacyScore,
                                reason = ScoreEventReason.MANUAL
                            )
                        )
                    )
                    db.execSQL(
                        "UPDATE `family_owners` SET `scoreEventsJson` = ? WHERE `id` = ?",
                        arrayOf<Any>(json, ownerId)
                    )
                }
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowtechai_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
