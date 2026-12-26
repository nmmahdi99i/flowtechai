package com.flowtechai.app.data.db

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Keep
object AccountStatus {
    const val ACTIVE = "ACTIVE"
    const val REFUNDED = "REFUNDED"
    const val CANCELLED = "CANCELLED"
}

@Keep
object RevenueModel {
    const val INSTANT = "INSTANT"
    const val DAILY_ACCRUAL = "DAILY_ACCRUAL"
}

@Keep
@Entity(tableName = "family_owners")
data class FamilyOwnerEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("ownerEmail")
    val ownerEmail: String,
    @SerializedName("label")
    val label: String = "",
    @SerializedName("ownerCost")
    val ownerCost: Long = 0L,
    @SerializedName("maxSlots")
    val maxSlots: Int = 5,
    @SerializedName("createdEpochDay")
    val createdEpochDay: Long,
    @SerializedName("isActive")
    val isActive: Boolean = true,
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("isLimited")
    val isLimited: Boolean = false,
    @SerializedName("limitDurationDays")
    val limitDurationDays: Int = 30,
    @SerializedName("limitEndTimestamp")
    val limitEndTimestamp: Long? = null,
    @SerializedName("healthScore")
    val healthScore: Int = 0,
    @SerializedName("isResting")
    val isResting: Boolean = false,
    @SerializedName("lastInviteEpochDay")
    val lastInviteEpochDay: Long? = null,
    @SerializedName("lastRemoveEpochDay")
    val lastRemoveEpochDay: Long? = null,
    @SerializedName("lastFailedInviteEpochDay")
    val lastFailedInviteEpochDay: Long? = null,
    @SerializedName("scoreEventsJson")
    val scoreEventsJson: String = "[]",
    @SerializedName("isManualRest")
    val isManualRest: Boolean = false
) {
    fun remainingLimitDays(todayEpochDay: Long): Long? {
        if (!isLimited) return null
        val endTs = limitEndTimestamp ?: return 0L
        return runCatching {
            val endEpochDay = Instant.ofEpochMilli(endTs)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .toEpochDay()
            endEpochDay - todayEpochDay
        }.getOrDefault(0L)
    }

    companion object {
        const val DEFAULT_LIMIT_DAYS = 30
        const val MAX_LIMIT_DAYS = 3650

        fun computeLimitEndTimestamp(todayEpochDay: Long, durationDays: Int): Long {
            val safeDays = durationDays.coerceIn(1, MAX_LIMIT_DAYS)
            val safeEpochDay = (todayEpochDay + safeDays.toLong()).coerceIn(-365_000_000L, 365_000_000L)
            val targetDate = LocalDate.ofEpochDay(safeEpochDay)
            return targetDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
    }
}

@Keep
@Entity(
    tableName = "family_members",
    indices = [Index(value = ["ownerId"]), Index(value = ["memberEmail"])]
)
data class FamilyMemberEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("ownerId")
    val ownerId: Long,
    @SerializedName("memberEmail")
    val memberEmail: String,
    @SerializedName("customerTelegramId")
    val customerTelegramId: String = "",
    @SerializedName("customerName")
    val customerName: String = "",
    @SerializedName("salePrice")
    val salePrice: Long,
    @SerializedName("costPrice")
    val costPrice: Long = 0L,
    @SerializedName("durationDays")
    val durationDays: Int = 30,
    @SerializedName("startEpochDay")
    val startEpochDay: Long,
    @SerializedName("status")
    val status: String = AccountStatus.ACTIVE,
    @SerializedName("stoppedEpochDay")
    val stoppedEpochDay: Long? = null,
    @SerializedName("refundAmount")
    val refundAmount: Long = 0L,
    @SerializedName("invoiceCode")
    val invoiceCode: String,
    @SerializedName("isWithoutWarranty")
    val isWithoutWarranty: Boolean = false,
    @SerializedName("warrantyDays")
    val warrantyDays: Int = 0,
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = startEpochDay + durationDays.coerceAtLeast(1) - 1
    val dailyRate: Double get() = salePrice.toDouble() / durationDays.coerceAtLeast(1)
    val effectiveWarrantyDays: Int
        get() = if (isWithoutWarranty) 0 else if (warrantyDays > 0) warrantyDays else durationDays.coerceAtLeast(1)
}

@Keep
@Entity(
    tableName = "replacement_logs",
    indices = [Index(value = ["memberId"])]
)
data class ReplacementLogEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("memberId")
    val memberId: Long,
    @SerializedName("memberEmail")
    val memberEmail: String,
    @SerializedName("oldOwnerId")
    val oldOwnerId: Long,
    @SerializedName("oldOwnerEmail")
    val oldOwnerEmail: String,
    @SerializedName("newOwnerId")
    val newOwnerId: Long,
    @SerializedName("newOwnerEmail")
    val newOwnerEmail: String,
    @SerializedName("replacedEpochDay")
    val replacedEpochDay: Long,
    @SerializedName("replacementCost")
    val replacementCost: Long = 0L,
    @SerializedName("reason")
    val reason: String = "",
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Keep
@Entity(tableName = "vpn_plans")
data class VpnPlanEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("name")
    val name: String,
    @SerializedName("volumeGb")
    val volumeGb: Int,
    @SerializedName("defaultSalePrice")
    val defaultSalePrice: Long,
    @SerializedName("defaultProfit")
    val defaultProfit: Long,
    @SerializedName("defaultDurationDays")
    val defaultDurationDays: Int = 30,
    @SerializedName("isActive")
    val isActive: Boolean = true,
    @SerializedName("isWithoutWarranty")
    val isWithoutWarranty: Boolean = false,
    @SerializedName("defaultWarrantyDays")
    val defaultWarrantyDays: Int = 0
) {
    val effectiveDefaultWarrantyDays: Int
        get() = if (isWithoutWarranty) 0 else if (defaultWarrantyDays > 0) defaultWarrantyDays else defaultDurationDays.coerceAtLeast(1)
}

@Keep
@Entity(
    tableName = "vpn_sales",
    indices = [Index(value = ["saleEpochDay"])]
)
data class VpnSaleEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("planId")
    val planId: Long? = null,
    @SerializedName("planName")
    val planName: String,
    @SerializedName("volumeGb")
    val volumeGb: Int,
    @SerializedName("salePrice")
    val salePrice: Long,
    @SerializedName("profit")
    val profit: Long,
    @SerializedName("durationDays")
    val durationDays: Int = 30,
    @SerializedName("saleEpochDay")
    val saleEpochDay: Long,
    @SerializedName("accountIdentifier")
    val accountIdentifier: String = "",
    @SerializedName("customerTelegramId")
    val customerTelegramId: String = "",
    @SerializedName("customerName")
    val customerName: String = "",
    @SerializedName("invoiceCode")
    val invoiceCode: String,
    @SerializedName("isWithoutWarranty")
    val isWithoutWarranty: Boolean = false,
    @SerializedName("warrantyDays")
    val warrantyDays: Int = 0,
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = saleEpochDay + durationDays.coerceAtLeast(1) - 1
    val effectiveWarrantyDays: Int
        get() = if (isWithoutWarranty) 0 else if (warrantyDays > 0) warrantyDays else durationDays.coerceAtLeast(1)
}

@Keep
@Entity(tableName = "custom_products")
data class CustomProductEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("name")
    val name: String,
    @SerializedName("defaultSalePrice")
    val defaultSalePrice: Long,
    @SerializedName("defaultProfit")
    val defaultProfit: Long,
    @SerializedName("revenueModel")
    val revenueModel: String = RevenueModel.INSTANT,
    @SerializedName("defaultDurationDays")
    val defaultDurationDays: Int = 30,
    @SerializedName("isActive")
    val isActive: Boolean = true,
    @SerializedName("isWithoutWarranty")
    val isWithoutWarranty: Boolean = false,
    @SerializedName("defaultWarrantyDays")
    val defaultWarrantyDays: Int = 0
) {
    val effectiveDefaultWarrantyDays: Int
        get() = if (isWithoutWarranty) 0 else if (defaultWarrantyDays > 0) defaultWarrantyDays else defaultDurationDays.coerceAtLeast(1)
}

@Keep
@Entity(
    tableName = "custom_sales",
    indices = [Index(value = ["productId"]), Index(value = ["saleEpochDay"])]
)
data class CustomSaleEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("productId")
    val productId: Long,
    @SerializedName("productName")
    val productName: String,
    @SerializedName("revenueModel")
    val revenueModel: String = RevenueModel.INSTANT,
    @SerializedName("salePrice")
    val salePrice: Long,
    @SerializedName("profit")
    val profit: Long,
    @SerializedName("durationDays")
    val durationDays: Int = 30,
    @SerializedName("saleEpochDay")
    val saleEpochDay: Long,
    @SerializedName("stoppedEpochDay")
    val stoppedEpochDay: Long? = null,
    @SerializedName("refundAmount")
    val refundAmount: Long = 0L,
    @SerializedName("status")
    val status: String = AccountStatus.ACTIVE,
    @SerializedName("accountIdentifier")
    val accountIdentifier: String = "",
    @SerializedName("customerTelegramId")
    val customerTelegramId: String = "",
    @SerializedName("customerName")
    val customerName: String = "",
    @SerializedName("invoiceCode")
    val invoiceCode: String,
    @SerializedName("isWithoutWarranty")
    val isWithoutWarranty: Boolean = false,
    @SerializedName("warrantyDays")
    val warrantyDays: Int = 0,
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = saleEpochDay + durationDays.coerceAtLeast(1) - 1
    val effectiveWarrantyDays: Int
        get() = if (isWithoutWarranty) 0 else if (warrantyDays > 0) warrantyDays else durationDays.coerceAtLeast(1)
}

@Keep
@Entity(
    tableName = "expenses",
    indices = [Index(value = ["epochDay"])]
)
data class ExpenseEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("title")
    val title: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("amount")
    val amount: Long,
    @SerializedName("epochDay")
    val epochDay: Long,
    @SerializedName("notes")
    val notes: String = "",
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Keep
@Entity(
    tableName = "quick_profits",
    indices = [Index(value = ["epochDay"])]
)
data class QuickProfitEntity(
    @SerializedName("id")
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @SerializedName("amount")
    val amount: Long,
    @SerializedName("epochDay")
    val epochDay: Long,
    @SerializedName("createdAtMillis")
    val createdAtMillis: Long = System.currentTimeMillis()
)
