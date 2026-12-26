package com.flowtechai.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.Keep
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.flowtechai.app.data.db.AccountStatus
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.CustomProductEntity
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.RevenueModel
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.domain.GmailHealthEngine
import com.flowtechai.app.domain.OwnerScoreEvent
import com.flowtechai.app.domain.ScoreEventReason
import com.flowtechai.app.util.JalaliCalendar
import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import java.io.File
import java.util.UUID

@Keep
data class FlowtechBackupPayload(
    @SerializedName("version")
    val version: Int = 1,
    @SerializedName("appName")
    val appName: String? = "Flowtechai",
    @SerializedName("exportedAtMillis")
    val exportedAtMillis: Long = System.currentTimeMillis(),
    @SerializedName("exportedJalaliDate")
    val exportedJalaliDate: String? = JalaliCalendar.todayJalali().formatNumeric(),
    @SerializedName("familyOwners")
    val familyOwners: List<FamilyOwnerEntity?>? = emptyList(),
    @SerializedName("familyMembers")
    val familyMembers: List<FamilyMemberEntity?>? = emptyList(),
    @SerializedName("replacementLogs")
    val replacementLogs: List<ReplacementLogEntity?>? = emptyList(),
    @SerializedName("vpnPlans")
    val vpnPlans: List<VpnPlanEntity?>? = emptyList(),
    @SerializedName("vpnSales")
    val vpnSales: List<VpnSaleEntity?>? = emptyList(),
    @SerializedName("customProducts")
    val customProducts: List<CustomProductEntity?>? = emptyList(),
    @SerializedName("customSales")
    val customSales: List<CustomSaleEntity?>? = emptyList(),
    @SerializedName("expenses")
    val expenses: List<ExpenseEntity?>? = emptyList(),
    @SerializedName("quickProfits")
    val quickProfits: List<QuickProfitEntity?>? = emptyList()
)

@Keep
data class RestoreSummary(
    @SerializedName("ownersCount")
    val ownersCount: Int,
    @SerializedName("membersCount")
    val membersCount: Int,
    @SerializedName("vpnSalesCount")
    val vpnSalesCount: Int,
    @SerializedName("customSalesCount")
    val customSalesCount: Int,
    @SerializedName("expensesCount")
    val expensesCount: Int,
    @SerializedName("quickProfitsCount")
    val quickProfitsCount: Int = 0,
    @SerializedName("exportedDate")
    val exportedDate: String
)

@Keep
object BackupManager {

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .serializeNulls()
        .create()

    fun suggestedBackupFileName(): String {
        val j = JalaliCalendar.todayJalali()
        val m = j.month.toString().padStart(2, '0')
        val d = j.day.toString().padStart(2, '0')
        return "Flowtechai_Backup_${j.year}-$m-$d.json"
    }

    suspend fun createJsonSnapshot(db: AppDatabase): String {
        val payload = FlowtechBackupPayload(
            version = 1,
            appName = "Flowtechai",
            exportedAtMillis = System.currentTimeMillis(),
            exportedJalaliDate = JalaliCalendar.todayJalali().formatNumeric(),
            familyOwners = db.familyDao().getAllOwnersOnce(),
            familyMembers = db.familyDao().getAllMembersOnce(),
            replacementLogs = db.familyDao().getAllReplacementLogsOnce(),
            vpnPlans = db.vpnDao().getAllPlansOnce(),
            vpnSales = db.vpnDao().getAllSalesOnce(),
            customProducts = db.customProductDao().getAllProductsOnce(),
            customSales = db.customProductDao().getAllSalesOnce(),
            expenses = db.expenseDao().getAllExpensesOnce(),
            quickProfits = db.quickProfitDao().getAllQuickProfitsOnce()
        )
        return gson.toJson(payload)
    }

    /**
     * ذخیره فایل بکاپ JSON در مسیر انتخابی کاربر (SAF - بدون نیاز به پرمیژن حافظه)
     */
    suspend fun exportToUri(context: Context, db: AppDatabase, destinationUri: Uri): Result<String> {
        return runCatching {
            val json = createJsonSnapshot(db)
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("امکان نوشتن در فایل انتخابی وجود ندارد")
            "بکاپ کامل JSON با موفقیت ذخیره شد"
        }
    }

    /**
     * ساخت فایل بکاپ و باز کردن منوی اشتراک‌گذاری (بسیار مناسب برای ارسال به Saved Messages تلگرام)
     */
    suspend fun shareBackupFile(context: Context, db: AppDatabase): Result<Unit> {
        return runCatching {
            val json = createJsonSnapshot(db)
            val dir = File(context.filesDir, "backups").apply { mkdirs() }
            val file = File(dir, suggestedBackupFileName())
            file.writeText(json, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "بکاپ دیتابیس Flowtechai")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "نسخه پشتیبان کامل Flowtechai • تاریخ: ${JalaliCalendar.todayJalali().formatReadable()}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(intent, "ارسال فایل بکاپ Flowtechai")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    /**
     * بازیابی کامل و اتمیک از فایل JSON بکاپ (در صورت بروز خطا هیچ داده‌ای پاک نمی‌شود)
     */
    suspend fun restoreFromUri(context: Context, db: AppDatabase, sourceUri: Uri): Result<RestoreSummary> {
        return runCatching {
            val jsonText = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("امکان خواندن فایل انتخاب‌شده وجود ندارد")

            if (jsonText.isBlank()) {
                error("فایل انتخاب‌شده خالی است")
            }

            val payload = gson.fromJson(jsonText, FlowtechBackupPayload::class.java)
                ?: error("ساختار فایل بکاپ معتبر نیست")

            if (payload.appName != "Flowtechai") {
                error("این فایل متعلق به بکاپ اپلیکیشن Flowtechai نیست")
            }

            val fallbackDay = JalaliCalendar.todayEpochDay()
            val owners = sanitizeRestoredOwners(payload.familyOwners, fallbackDay)
            val members = sanitizeRestoredMembers(payload.familyMembers, fallbackDay)
            val logs = sanitizeRestoredReplacementLogs(payload.replacementLogs, fallbackDay)
            val vpnPlans = sanitizeRestoredVpnPlans(payload.vpnPlans)
            val vpnSales = sanitizeRestoredVpnSales(payload.vpnSales, fallbackDay)
            val customProducts = sanitizeRestoredCustomProducts(payload.customProducts)
            val customSales = sanitizeRestoredCustomSales(payload.customSales, fallbackDay)
            val expenses = sanitizeRestoredExpenses(payload.expenses, fallbackDay)
            val quickProfits = sanitizeRestoredQuickProfits(payload.quickProfits, fallbackDay)

            db.withTransaction {
                db.familyDao().clearReplacementLogs()
                db.familyDao().clearMembers()
                db.familyDao().clearOwners()
                db.vpnDao().clearSales()
                db.vpnDao().clearPlans()
                db.customProductDao().clearSales()
                db.customProductDao().clearProducts()
                db.expenseDao().clearExpenses()
                db.quickProfitDao().clearQuickProfits()

                if (owners.isNotEmpty()) db.familyDao().insertOwners(owners)
                if (members.isNotEmpty()) db.familyDao().insertMembers(members)
                if (logs.isNotEmpty()) db.familyDao().insertReplacementLogs(logs)
                if (vpnPlans.isNotEmpty()) db.vpnDao().insertPlans(vpnPlans)
                if (vpnSales.isNotEmpty()) db.vpnDao().insertSales(vpnSales)
                if (customProducts.isNotEmpty()) db.customProductDao().insertProducts(customProducts)
                if (customSales.isNotEmpty()) db.customProductDao().insertSales(customSales)
                if (expenses.isNotEmpty()) db.expenseDao().insertExpenses(expenses)
                if (quickProfits.isNotEmpty()) db.quickProfitDao().insertQuickProfits(quickProfits)
            }

            val safeExportDate = payload.exportedJalaliDate
                ?.takeIf { it.isNotBlank() }
                ?: JalaliCalendar.todayJalali().formatNumeric()

            RestoreSummary(
                ownersCount = owners.size,
                membersCount = members.size,
                vpnSalesCount = vpnSales.size,
                customSalesCount = customSales.size,
                expensesCount = expenses.size,
                quickProfitsCount = quickProfits.size,
                exportedDate = safeExportDate
            )
        }
    }

    @Suppress("USELESS_CAST")
    private fun safeStr(value: String?, fallback: String = ""): String =
        (value as String?)?.trim() ?: fallback

    /**
     * ایمن‌سازی رکوردهای FamilyOwner بازیابی‌شده از JSON (مقابله با مقدار null یا 0 ناشی از Gson در بکاپ‌های قدیمی)
     */
    internal fun sanitizeRestoredOwners(
        rawOwners: List<FamilyOwnerEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<FamilyOwnerEntity> {
        return rawOwners.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val email = safeStr(raw.ownerEmail)
            if (email.isBlank()) return@mapNotNull null
            val safeDuration = if (raw.limitDurationDays > 0) {
                raw.limitDurationDays.coerceAtMost(FamilyOwnerEntity.MAX_LIMIT_DAYS)
            } else {
                FamilyOwnerEntity.DEFAULT_LIMIT_DAYS
            }
            val safeSlots = if (raw.maxSlots > 0) raw.maxSlots.coerceIn(1, 10) else 5
            val safeCreatedDay = if (raw.createdEpochDay > 0L) raw.createdEpochDay else fallbackDay

            val safeScore = raw.healthScore.coerceIn(0, GmailHealthEngine.MAX_HEALTH_SCORE)
            val parsedEvents = GmailHealthEngine.parseScoreEvents(safeStr(raw.scoreEventsJson))
            val resolvedEvents = if (parsedEvents.isEmpty() && safeScore > 0) {
                listOf(
                    OwnerScoreEvent(
                        id = UUID.randomUUID().toString(),
                        epochDay = fallbackDay,
                        points = safeScore,
                        reason = ScoreEventReason.MANUAL
                    )
                )
            } else {
                parsedEvents
            }
            val activeScoreNow = resolvedEvents
                .filter { GmailHealthEngine.isEventActive(it, fallbackDay) }
                .sumOf { it.points }
                .coerceIn(0, GmailHealthEngine.MAX_HEALTH_SCORE)
            val safeManualRest = raw.isManualRest ||
                (raw.isResting && safeScore < GmailHealthEngine.REST_MODE_THRESHOLD && parsedEvents.isEmpty())
            val effectiveRestNow = activeScoreNow >= GmailHealthEngine.REST_MODE_THRESHOLD || safeManualRest

            FamilyOwnerEntity(
                id = raw.id.coerceAtLeast(0L),
                ownerEmail = email,
                label = safeStr(raw.label),
                ownerCost = raw.ownerCost.coerceAtLeast(0L),
                maxSlots = safeSlots,
                createdEpochDay = safeCreatedDay,
                isActive = raw.isActive,
                notes = safeStr(raw.notes),
                isLimited = raw.isLimited,
                limitDurationDays = safeDuration,
                limitEndTimestamp = if (raw.isLimited) raw.limitEndTimestamp else null,
                healthScore = activeScoreNow,
                isResting = effectiveRestNow,
                lastInviteEpochDay = raw.lastInviteEpochDay?.takeIf { it > 0L },
                lastRemoveEpochDay = raw.lastRemoveEpochDay?.takeIf { it > 0L },
                lastFailedInviteEpochDay = raw.lastFailedInviteEpochDay?.takeIf { it > 0L },
                scoreEventsJson = GmailHealthEngine.serializeScoreEvents(resolvedEvents),
                isManualRest = safeManualRest
            )
        }
    }

    internal fun sanitizeRestoredMembers(
        rawMembers: List<FamilyMemberEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<FamilyMemberEntity> {
        val now = System.currentTimeMillis()
        return rawMembers.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val email = safeStr(raw.memberEmail)
            if (email.isBlank()) return@mapNotNull null
            val safeStart = if (raw.startEpochDay > 0L) raw.startEpochDay else fallbackDay
            val safeDuration = if (raw.durationDays > 0) raw.durationDays else 30
            val rawStatus = safeStr(raw.status, AccountStatus.ACTIVE)
            val safeStatus = when (rawStatus) {
                AccountStatus.ACTIVE, AccountStatus.REFUNDED, AccountStatus.CANCELLED -> rawStatus
                else -> AccountStatus.ACTIVE
            }
            val safeInvoice = safeStr(raw.invoiceCode).ifBlank {
                JalaliCalendar.generateInvoiceCode("GM", safeStart)
            }

            FamilyMemberEntity(
                id = raw.id.coerceAtLeast(0L),
                ownerId = raw.ownerId.coerceAtLeast(0L),
                memberEmail = email,
                customerTelegramId = safeStr(raw.customerTelegramId),
                customerName = safeStr(raw.customerName),
                salePrice = raw.salePrice.coerceAtLeast(0L),
                costPrice = raw.costPrice.coerceAtLeast(0L),
                durationDays = safeDuration,
                startEpochDay = safeStart,
                status = safeStatus,
                stoppedEpochDay = raw.stoppedEpochDay,
                refundAmount = raw.refundAmount.coerceAtLeast(0L),
                invoiceCode = safeInvoice,
                isWithoutWarranty = raw.isWithoutWarranty,
                warrantyDays = raw.warrantyDays.coerceAtLeast(0),
                notes = safeStr(raw.notes),
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    internal fun sanitizeRestoredReplacementLogs(
        rawLogs: List<ReplacementLogEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<ReplacementLogEntity> {
        val now = System.currentTimeMillis()
        return rawLogs.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val memberEmail = safeStr(raw.memberEmail)
            if (memberEmail.isBlank()) return@mapNotNull null
            ReplacementLogEntity(
                id = raw.id.coerceAtLeast(0L),
                memberId = raw.memberId.coerceAtLeast(0L),
                memberEmail = memberEmail,
                oldOwnerId = raw.oldOwnerId.coerceAtLeast(0L),
                oldOwnerEmail = safeStr(raw.oldOwnerEmail),
                newOwnerId = raw.newOwnerId.coerceAtLeast(0L),
                newOwnerEmail = safeStr(raw.newOwnerEmail),
                replacedEpochDay = if (raw.replacedEpochDay > 0L) raw.replacedEpochDay else fallbackDay,
                replacementCost = raw.replacementCost.coerceAtLeast(0L),
                reason = safeStr(raw.reason),
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    internal fun sanitizeRestoredVpnPlans(rawPlans: List<VpnPlanEntity?>?): List<VpnPlanEntity> {
        return rawPlans.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val safeVolume = if (raw.volumeGb > 0) raw.volumeGb else 30
            val safeName = safeStr(raw.name).ifBlank {
                "فیلترشکن ${JalaliCalendar.toPersianDigits(safeVolume.toString())} گیگ"
            }
            VpnPlanEntity(
                id = raw.id.coerceAtLeast(0L),
                name = safeName,
                volumeGb = safeVolume,
                defaultSalePrice = raw.defaultSalePrice.coerceAtLeast(0L),
                defaultProfit = raw.defaultProfit.coerceAtLeast(0L),
                defaultDurationDays = if (raw.defaultDurationDays > 0) raw.defaultDurationDays else 30,
                isActive = raw.isActive,
                isWithoutWarranty = raw.isWithoutWarranty,
                defaultWarrantyDays = raw.defaultWarrantyDays.coerceAtLeast(0)
            )
        }
    }

    internal fun sanitizeRestoredVpnSales(
        rawSales: List<VpnSaleEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<VpnSaleEntity> {
        val now = System.currentTimeMillis()
        return rawSales.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val safeDay = if (raw.saleEpochDay > 0L) raw.saleEpochDay else fallbackDay
            val safeVolume = if (raw.volumeGb > 0) raw.volumeGb else 30
            val safePlanName = safeStr(raw.planName).ifBlank {
                "فیلترشکن ${JalaliCalendar.toPersianDigits(safeVolume.toString())} گیگ"
            }
            val safeInvoice = safeStr(raw.invoiceCode).ifBlank {
                JalaliCalendar.generateInvoiceCode("VP", safeDay)
            }
            VpnSaleEntity(
                id = raw.id.coerceAtLeast(0L),
                planId = raw.planId,
                planName = safePlanName,
                volumeGb = safeVolume,
                salePrice = raw.salePrice.coerceAtLeast(0L),
                profit = raw.profit.coerceAtLeast(0L),
                durationDays = if (raw.durationDays > 0) raw.durationDays else 30,
                saleEpochDay = safeDay,
                accountIdentifier = safeStr(raw.accountIdentifier),
                customerTelegramId = safeStr(raw.customerTelegramId),
                customerName = safeStr(raw.customerName),
                invoiceCode = safeInvoice,
                isWithoutWarranty = raw.isWithoutWarranty,
                warrantyDays = raw.warrantyDays.coerceAtLeast(0),
                notes = safeStr(raw.notes),
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    internal fun sanitizeRestoredCustomProducts(rawProducts: List<CustomProductEntity?>?): List<CustomProductEntity> {
        return rawProducts.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val name = safeStr(raw.name)
            if (name.isBlank()) return@mapNotNull null
            val model = safeStr(raw.revenueModel, RevenueModel.INSTANT).let {
                if (it == RevenueModel.DAILY_ACCRUAL) RevenueModel.DAILY_ACCRUAL else RevenueModel.INSTANT
            }
            CustomProductEntity(
                id = raw.id.coerceAtLeast(0L),
                name = name,
                defaultSalePrice = raw.defaultSalePrice.coerceAtLeast(0L),
                defaultProfit = raw.defaultProfit.coerceAtLeast(0L),
                revenueModel = model,
                defaultDurationDays = if (raw.defaultDurationDays > 0) raw.defaultDurationDays else 30,
                isActive = raw.isActive,
                isWithoutWarranty = raw.isWithoutWarranty,
                defaultWarrantyDays = raw.defaultWarrantyDays.coerceAtLeast(0)
            )
        }
    }

    internal fun sanitizeRestoredCustomSales(
        rawSales: List<CustomSaleEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<CustomSaleEntity> {
        val now = System.currentTimeMillis()
        return rawSales.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val productName = safeStr(raw.productName)
            if (productName.isBlank()) return@mapNotNull null
            val safeDay = if (raw.saleEpochDay > 0L) raw.saleEpochDay else fallbackDay
            val model = safeStr(raw.revenueModel, RevenueModel.INSTANT).let {
                if (it == RevenueModel.DAILY_ACCRUAL) RevenueModel.DAILY_ACCRUAL else RevenueModel.INSTANT
            }
            val rawStatus = safeStr(raw.status, AccountStatus.ACTIVE)
            val safeStatus = when (rawStatus) {
                AccountStatus.ACTIVE, AccountStatus.REFUNDED, AccountStatus.CANCELLED -> rawStatus
                else -> AccountStatus.ACTIVE
            }
            val safeInvoice = safeStr(raw.invoiceCode).ifBlank {
                JalaliCalendar.generateInvoiceCode("PR", safeDay)
            }
            CustomSaleEntity(
                id = raw.id.coerceAtLeast(0L),
                productId = raw.productId.coerceAtLeast(0L),
                productName = productName,
                revenueModel = model,
                salePrice = raw.salePrice.coerceAtLeast(0L),
                profit = raw.profit.coerceAtLeast(0L),
                durationDays = if (raw.durationDays > 0) raw.durationDays else 30,
                saleEpochDay = safeDay,
                stoppedEpochDay = raw.stoppedEpochDay,
                refundAmount = raw.refundAmount.coerceAtLeast(0L),
                status = safeStatus,
                accountIdentifier = safeStr(raw.accountIdentifier),
                customerTelegramId = safeStr(raw.customerTelegramId),
                customerName = safeStr(raw.customerName),
                invoiceCode = safeInvoice,
                isWithoutWarranty = raw.isWithoutWarranty,
                warrantyDays = raw.warrantyDays.coerceAtLeast(0),
                notes = safeStr(raw.notes),
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    internal fun sanitizeRestoredExpenses(
        rawExpenses: List<ExpenseEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<ExpenseEntity> {
        val now = System.currentTimeMillis()
        return rawExpenses.orEmpty().mapNotNull { raw ->
            if (raw == null) return@mapNotNull null
            val title = safeStr(raw.title)
            if (title.isBlank() || raw.amount <= 0L) return@mapNotNull null
            ExpenseEntity(
                id = raw.id.coerceAtLeast(0L),
                title = title,
                category = safeStr(raw.category, "سایر").ifBlank { "سایر" },
                amount = raw.amount.coerceAtLeast(0L),
                epochDay = if (raw.epochDay > 0L) raw.epochDay else fallbackDay,
                notes = safeStr(raw.notes),
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    internal fun sanitizeRestoredQuickProfits(
        rawQuickProfits: List<QuickProfitEntity?>?,
        fallbackDay: Long = JalaliCalendar.todayEpochDay()
    ): List<QuickProfitEntity> {
        val now = System.currentTimeMillis()
        return rawQuickProfits.orEmpty().mapNotNull { raw ->
            if (raw == null || raw.amount <= 0L) return@mapNotNull null
            QuickProfitEntity(
                id = raw.id.coerceAtLeast(0L),
                amount = raw.amount.coerceAtLeast(0L),
                epochDay = if (raw.epochDay > 0L) raw.epochDay else fallbackDay,
                createdAtMillis = if (raw.createdAtMillis > 0L) raw.createdAtMillis else now
            )
        }
    }

    /**
     * پاک‌سازی کامل داده‌های کاربر (بازنشانی کارخانه‌ای دیتابیس همراه با حفظ پلن‌های پیش‌فرض VPN)
     */
    suspend fun resetAllData(db: AppDatabase) {
        db.withTransaction {
            db.familyDao().clearReplacementLogs()
            db.familyDao().clearMembers()
            db.familyDao().clearOwners()
            db.vpnDao().clearSales()
            db.customProductDao().clearSales()
            db.customProductDao().clearProducts()
            db.expenseDao().clearExpenses()
            db.quickProfitDao().clearQuickProfits()
        }
    }
}
