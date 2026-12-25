package com.flowtechai.app.util

import android.content.Context
import android.os.Build
import androidx.annotation.Keep
import java.io.PrintWriter
import java.io.StringWriter
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * ثبت‌کننده خودکار خطاهای پیش‌بینی‌نشده (Global UncaughtExceptionHandler)
 * آخرین StackTrace کرش را به‌صورت همزمان (commit) در SharedPreferences ذخیره می‌کند
 * تا در اجرای بعدی درون یک دیالوگ قابل کپی به کاربر نمایش داده شود.
 */
@Keep
object CrashLogger {

    private const val PREFS_NAME = "flowtechai_crash_logs"
    private const val KEY_LAST_CRASH = "last_uncaught_crash"
    private const val MAX_STACK_LENGTH = 16_000

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appContext = context.applicationContext
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    saveCrashReport(appContext, thread, throwable)
                } catch (_: Throwable) {
                    // هرگز نباید درون CrashHandler خطای جدیدی پرتاب شود
                } finally {
                    previousHandler?.uncaughtException(thread, throwable)
                }
            }
            installed = true
        }
    }

    private fun saveCrashReport(context: Context, thread: Thread, throwable: Throwable) {
        val sw = StringWriter()
        val pw = PrintWriter(sw)
        val timestamp = runCatching {
            ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        }.getOrDefault("unknown")
        val versionInfo = runCatching {
            val pm = context.packageManager
            val pInfo = pm.getPackageInfo(context.packageName, 0)
            "${pInfo.versionName} (${pInfo.longVersionCode})"
        }.getOrDefault("unknown")

        pw.println("Flowtechai Crash Report")
        pw.println("Time: $timestamp")
        pw.println("App: $versionInfo")
        pw.println("Device: ${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})")
        pw.println("Thread: ${thread.name}")
        pw.println("----------------------------------------")
        throwable.printStackTrace(pw)
        pw.flush()

        val report = sw.toString().take(MAX_STACK_LENGTH)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_CRASH, report)
            .commit()
    }

    fun getLastCrashReport(context: Context): String? {
        return runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LAST_CRASH, null)
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun clearLastCrashReport(context: Context) {
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_CRASH)
                .apply()
        }
    }
}
