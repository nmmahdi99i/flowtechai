package com.flowtechai.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.CustomProductEntity
import com.flowtechai.app.data.db.CustomSaleEntity
import com.flowtechai.app.data.db.ExpenseEntity
import com.flowtechai.app.data.db.FamilyMemberEntity
import com.flowtechai.app.data.db.FamilyOwnerEntity
import com.flowtechai.app.data.db.QuickProfitEntity
import com.flowtechai.app.data.db.ReplacementLogEntity
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.data.db.VpnSaleEntity
import com.flowtechai.app.util.JalaliCalendar
import com.google.gson.GsonBuilder
import java.io.File

data class FlowtechBackupPayload(
    val version: Int = 1,
    val appName: String = "Flowtechai",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val exportedJalaliDate: String = JalaliCalendar.todayJalali().formatNumeric(),
    val familyOwners: List<FamilyOwnerEntity>? = emptyList(),
    val familyMembers: List<FamilyMemberEntity>? = emptyList(),
    val replacementLogs: List<ReplacementLogEntity>? = emptyList(),
    val vpnPlans: List<VpnPlanEntity>? = emptyList(),
    val vpnSales: List<VpnSaleEntity>? = emptyList(),
    val customProducts: List<CustomProductEntity>? = emptyList(),
    val customSales: List<CustomSaleEntity>? = emptyList(),
    val expenses: List<ExpenseEntity>? = emptyList(),
    val quickProfits: List<QuickProfitEntity>? = emptyList()
)

data class RestoreSummary(
    val ownersCount: Int,
    val membersCount: Int,
    val vpnSalesCount: Int,
    val customSalesCount: Int,
    val expensesCount: Int,
    val quickProfitsCount: Int = 0,
    val exportedDate: String
)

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

            val owners = payload.familyOwners.orEmpty()
            val members = payload.familyMembers.orEmpty()
            val logs = payload.replacementLogs.orEmpty()
            val vpnPlans = payload.vpnPlans.orEmpty()
            val vpnSales = payload.vpnSales.orEmpty()
            val customProducts = payload.customProducts.orEmpty()
            val customSales = payload.customSales.orEmpty()
            val expenses = payload.expenses.orEmpty()
            val quickProfits = payload.quickProfits.orEmpty()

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

            RestoreSummary(
                ownersCount = owners.size,
                membersCount = members.size,
                vpnSalesCount = vpnSales.size,
                customSalesCount = customSales.size,
                expensesCount = expenses.size,
                quickProfitsCount = quickProfits.size,
                exportedDate = payload.exportedJalaliDate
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
