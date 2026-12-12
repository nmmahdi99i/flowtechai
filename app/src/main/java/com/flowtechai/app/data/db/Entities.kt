package com.flowtechai.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object AccountStatus {
    const val ACTIVE = "ACTIVE"
    const val REFUNDED = "REFUNDED"
    const val CANCELLED = "CANCELLED"
}

object RevenueModel {
    const val INSTANT = "INSTANT"
    const val DAILY_ACCRUAL = "DAILY_ACCRUAL"
}

/**
 * جدول اکانت‌های Family Owner جمنای (دارای ظرفیت ۵ اسلات پیش‌فرض)
 */
@Entity(tableName = "family_owners")
data class FamilyOwnerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerEmail: String,
    val label: String = "",
    val ownerCost: Long = 0L,
    val maxSlots: Int = 5,
    val createdEpochDay: Long,
    val isActive: Boolean = true,
    val notes: String = ""
)

/**
 * جدول اعضای فمیلی جمنای (درآمد روزشمار/تعهدی + گارانتی و ریفاند)
 */
@Entity(
    tableName = "family_members",
    indices = [Index(value = ["ownerId"]), Index(value = ["memberEmail"])]
)
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerId: Long,
    val memberEmail: String,
    val customerTelegramId: String = "",
    val customerName: String = "",
    val salePrice: Long,
    val costPrice: Long = 0L,
    val durationDays: Int = 30,
    val startEpochDay: Long,
    val status: String = AccountStatus.ACTIVE,
    val stoppedEpochDay: Long? = null,
    val refundAmount: Long = 0L,
    val invoiceCode: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = startEpochDay + durationDays.coerceAtLeast(1) - 1
    val dailyRate: Double get() = salePrice.toDouble() / durationDays.coerceAtLeast(1)
}

/**
 * تاریخچه جایگزینی گارانتی (تکی یا انتقال گروهی) بدون ریست کردن تاریخ شروع مشتری
 */
@Entity(
    tableName = "replacement_logs",
    indices = [Index(value = ["memberId"])]
)
data class ReplacementLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memberId: Long,
    val memberEmail: String,
    val oldOwnerId: Long,
    val oldOwnerEmail: String,
    val newOwnerId: Long,
    val newOwnerEmail: String,
    val replacedEpochDay: Long,
    val replacementCost: Long = 0L,
    val reason: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * پلن‌های آماده فیلترشکن (۱۵، ۳۰، ۵۰، ۸۰، ۱۰۰ گیگ و پلن‌های دلخواه)
 */
@Entity(tableName = "vpn_plans")
data class VpnPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val volumeGb: Int,
    val defaultSalePrice: Long,
    val defaultProfit: Long,
    val defaultDurationDays: Int = 30,
    val isActive: Boolean = true
)

/**
 * ثبت فروش فیلترشکن (محاسبه آنی کل سود در همان روز فروش)
 */
@Entity(
    tableName = "vpn_sales",
    indices = [Index(value = ["saleEpochDay"])]
)
data class VpnSaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long? = null,
    val planName: String,
    val volumeGb: Int,
    val salePrice: Long,
    val profit: Long,
    val durationDays: Int = 30,
    val saleEpochDay: Long,
    val accountIdentifier: String = "",
    val customerTelegramId: String = "",
    val customerName: String = "",
    val invoiceCode: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = saleEpochDay + durationDays.coerceAtLeast(1) - 1
}

/**
 * تعریف محصولات دلخواه (با انتخاب مدل درآمد آنی یا روزشمار)
 */
@Entity(tableName = "custom_products")
data class CustomProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val defaultSalePrice: Long,
    val defaultProfit: Long,
    val revenueModel: String = RevenueModel.INSTANT,
    val defaultDurationDays: Int = 30,
    val isActive: Boolean = true
)

/**
 * ثبت فروش محصولات دلخواه
 */
@Entity(
    tableName = "custom_sales",
    indices = [Index(value = ["productId"]), Index(value = ["saleEpochDay"])]
)
data class CustomSaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val productName: String,
    val revenueModel: String = RevenueModel.INSTANT,
    val salePrice: Long,
    val profit: Long,
    val durationDays: Int = 30,
    val saleEpochDay: Long,
    val stoppedEpochDay: Long? = null,
    val refundAmount: Long = 0L,
    val status: String = AccountStatus.ACTIVE,
    val accountIdentifier: String = "",
    val customerTelegramId: String = "",
    val customerName: String = "",
    val invoiceCode: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val endEpochDay: Long get() = saleEpochDay + durationDays.coerceAtLeast(1) - 1
}

/**
 * ثبت هزینه‌های جانبی (سرور، تبلیغات، شماره مجازی و...) برای محاسبه سود خالص واقعی
 */
@Entity(
    tableName = "expenses",
    indices = [Index(value = ["epochDay"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String,
    val amount: Long,
    val epochDay: Long,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
