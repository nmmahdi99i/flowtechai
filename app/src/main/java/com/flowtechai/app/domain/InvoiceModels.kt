package com.flowtechai.app.domain

import com.flowtechai.app.util.JalaliCalendar

data class InvoicePayload(
    val invoiceCode: String,
    val productTitle: String,
    val productCategory: String,
    val accountIdentifier: String,
    val customerName: String = "",
    val customerTelegramId: String = "",
    val salePrice: Long,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val durationDays: Int,
    val warrantyNote: String = "شامل گارانتی کامل در طول دوره",
    val notes: String = ""
)

fun formatWarrantyNote(
    isWithoutWarranty: Boolean,
    warrantyDays: Int,
    durationDays: Int,
    startEpochDay: Long
): String {
    if (isWithoutWarranty) return "بدون گارانتی"
    val safeDuration = durationDays.coerceAtLeast(1)
    val effectiveDays = if (warrantyDays > 0) warrantyDays else safeDuration
    val warrantyEndDay = startEpochDay + effectiveDays - 1L
    val endJalali = JalaliCalendar.epochDayToJalali(warrantyEndDay).formatNumeric()
    val daysFa = JalaliCalendar.toPersianDigits(effectiveDays.toString())
    return if (effectiveDays == safeDuration) {
        "گارانتی کامل $daysFa روزه (تا $endJalali)"
    } else {
        "گارانتی $daysFa روزه (تا $endJalali)"
    }
}
