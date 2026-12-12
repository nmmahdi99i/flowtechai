package com.flowtechai.app.domain

/**
 * مدل یکپارچه اطلاعات فاکتور برای ارسال به موتور تولید تصویر فاکتور (@flowtechai) در فاز ۵
 */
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
