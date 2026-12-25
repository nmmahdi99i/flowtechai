package com.flowtechai.app

import android.app.Application
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.data.db.VpnPlanEntity
import com.flowtechai.app.ui.theme.ThemePreferences
import com.flowtechai.app.util.CrashLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FlowtechApp : Application() {

    lateinit var database: AppDatabase
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(this)
        ThemePreferences.init(this)
        database = AppDatabase.getInstance(this)
        seedDefaultVpnPlansIfEmpty()
    }

    /**
     * درج خودکار پلن‌های آماده ۱۵، ۳۰، ۵۰، ۸۰ و ۱۰۰ گیگ در اولین اجرای برنامه
     */
    private fun seedDefaultVpnPlansIfEmpty() {
        appScope.launch {
            try {
                val vpnDao = database.vpnDao()
                if (vpnDao.getPlanCount() == 0) {
                    val defaults = listOf(
                        VpnPlanEntity(name = "فیلترشکن ۱۵ گیگ", volumeGb = 15, defaultSalePrice = 80_000, defaultProfit = 40_000),
                        VpnPlanEntity(name = "فیلترشکن ۳۰ گیگ", volumeGb = 30, defaultSalePrice = 140_000, defaultProfit = 70_000),
                        VpnPlanEntity(name = "فیلترشکن ۵۰ گیگ", volumeGb = 50, defaultSalePrice = 210_000, defaultProfit = 105_000),
                        VpnPlanEntity(name = "فیلترشکن ۸۰ گیگ", volumeGb = 80, defaultSalePrice = 310_000, defaultProfit = 155_000),
                        VpnPlanEntity(name = "فیلترشکن ۱۰۰ گیگ", volumeGb = 100, defaultSalePrice = 380_000, defaultProfit = 190_000)
                    )
                    vpnDao.insertPlans(defaults)
                }
            } catch (_: Exception) {
                // جلوگیری از کرش در صورت بروز خطای اولیه دیتابیس
            }
        }
    }
}
