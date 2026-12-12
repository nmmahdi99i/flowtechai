package com.flowtechai.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/**
 * مدل تاریخ شمسی با متدهای کمکی برای نمایش خوانا و عددی با ارقام فارسی
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun formatNumeric(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return JalaliCalendar.toPersianDigits("$year/$m/$d")
    }

    fun formatReadable(): String {
        val monthName = JalaliCalendar.MONTH_NAMES.getOrElse(month - 1) { "" }
        return JalaliCalendar.toPersianDigits("$day $monthName $year")
    }

    fun formatShort(): String {
        val monthName = JalaliCalendar.MONTH_NAMES.getOrElse(month - 1) { "" }
        return JalaliCalendar.toPersianDigits("$day $monthName")
    }
}

/**
 * موتور کامل تقویم شمسی، تبدیل دقیق به EpochDay و فرمت‌دهی مبالغ به تومان
 */
object JalaliCalendar {

    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun todayJalali(): JalaliDate = epochDayToJalali(todayEpochDay())

    fun epochDayToJalali(epochDay: Long): JalaliDate {
        val g = LocalDate.ofEpochDay(epochDay)
        return gregorianToJalali(g.year, g.monthValue, g.dayOfMonth)
    }

    fun jalaliToEpochDay(jy: Int, jm: Int, jd: Int): Long {
        val safeMonth = jm.coerceIn(1, 12)
        val safeDay = jd.coerceIn(1, daysInJalaliMonth(jy, safeMonth))
        val (gy, gm, gd) = jalaliToGregorian(jy, safeMonth, safeDay)
        return LocalDate.of(gy, gm, gd).toEpochDay()
    }

    fun jalaliToEpochDay(date: JalaliDate): Long =
        jalaliToEpochDay(date.year, date.month, date.day)

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jyInput: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jy = jyInput + 1595
        var days = -355668 + (365 * jy) + ((jy / 33) * 8) + (((jy % 33) + 3) / 4) + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val monthDays = intArrayOf(
            0, 31,
            if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 1
        while (gm <= 12 && gd > monthDays[gm]) {
            gd -= monthDays[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    fun isJalaliLeapYear(jy: Int): Boolean {
        val (gy1, gm1, gd1) = jalaliToGregorian(jy, 1, 1)
        val (gy2, gm2, gd2) = jalaliToGregorian(jy + 1, 1, 1)
        val start = LocalDate.of(gy1, gm1, gd1).toEpochDay()
        val nextStart = LocalDate.of(gy2, gm2, gd2).toEpochDay()
        return (nextStart - start) == 366L
    }

    fun daysInJalaliMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        jm == 12 -> if (isJalaliLeapYear(jy)) 30 else 29
        else -> 30
    }

    fun startOfCurrentJalaliMonthEpochDay(referenceEpochDay: Long = todayEpochDay()): Long {
        val j = epochDayToJalali(referenceEpochDay)
        return jalaliToEpochDay(j.year, j.month, 1)
    }

    fun weekdayName(epochDay: Long): String = when (LocalDate.ofEpochDay(epochDay).dayOfWeek) {
        DayOfWeek.SATURDAY -> "شنبه"
        DayOfWeek.SUNDAY -> "یکشنبه"
        DayOfWeek.MONDAY -> "دوشنبه"
        DayOfWeek.TUESDAY -> "سه‌شنبه"
        DayOfWeek.WEDNESDAY -> "چهارشنبه"
        DayOfWeek.THURSDAY -> "پنجشنبه"
        DayOfWeek.FRIDAY -> "جمعه"
    }

    fun generateInvoiceCode(prefix: String = "FT", epochDay: Long = todayEpochDay()): String {
        val j = epochDayToJalali(epochDay)
        val datePart = "${j.year % 100}${j.month.toString().padStart(2, '0')}${j.day.toString().padStart(2, '0')}"
        val suffix = (System.currentTimeMillis() % 10000).toString().padStart(4, '0')
        return "$prefix-$datePart-$suffix"
    }

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * تبدیل ورودی متنی کاربر (با ارقام فارسی/انگلیسی و جداکننده) به Long امن با سقف ۱۲ رقم (جلوگیری از سرریز)
     */
    fun parseAmountOrZero(raw: String): Long {
        val cleaned = toEnglishDigits(raw).filter { it.isDigit() }.take(12)
        return cleaned.toLongOrNull() ?: 0L
    }

    fun formatNumber(amount: Long): String {
        val formatter = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))
        return toPersianDigits(formatter.format(amount))
    }

    fun formatToman(amount: Long, showPlus: Boolean = false): String {
        val sign = when {
            amount < 0 -> "-"
            showPlus && amount > 0 -> "+"
            else -> ""
        }
        val absFormatted = formatNumber(abs(amount))
        return "$sign$absFormatted تومان"
    }
}
