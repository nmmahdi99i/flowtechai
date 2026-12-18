package com.flowtechai.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.flowtechai.app.domain.InvoicePayload
import java.io.File
import java.io.FileOutputStream

/**
 * مولد تصویر فاکتور گرافیکی اختصاصی Flowtechai با کیفیت Full-HD
 * طراحی‌شده روی Canvas بومی اندروید برای سازگاری ۱۰۰٪ و بدون افت کیفیت در اشتراک‌گذاری
 */
object InvoiceImageGenerator {

    private const val WIDTH = 1080
    private const val CHANNEL_HANDLE = "@flowtechai"
    private const val BOT_HANDLE = "@flowtechaibot"

    fun renderInvoiceBitmap(payload: InvoicePayload): Bitmap {
        val hasNotes = payload.notes.isNotBlank()
        val height = if (hasNotes) 1660 else 1520

        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // ۱. پس‌زمینه گرادینت دارک آبی-بنفش عمیق
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, WIDTH.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#060A17"),
                    Color.parseColor("#0E1535"),
                    Color.parseColor("#18133D"),
                    Color.parseColor("#080D1F")
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), height.toFloat(), bgPaint)

        // ۲. هاله‌های نوری (Glow Orbs) آبی و بنفش برای حس گلس‌مورفیک مدرن
        val topBlueOrb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                940f, 150f, 440f,
                intArrayOf(Color.argb(95, 56, 189, 248), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(940f, 150f, 440f, topBlueOrb)

        val bottomPurpleOrb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                140f, height - 240f, 480f,
                intArrayOf(Color.argb(95, 168, 85, 247), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(140f, height - 240f, 480f, bottomPurpleOrb)

        // ۳. قاب شیشه‌ای اصلی فاکتور
        val cardLeft = 52f
        val cardTop = 52f
        val cardRight = WIDTH - 52f
        val cardBottom = height - 52f
        val mainCardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardLeft, cardTop, cardRight, cardBottom,
                Color.argb(228, 17, 25, 54),
                Color.argb(232, 13, 18, 40),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(mainCardRect, 46f, 46f, cardBgPaint)

        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            shader = LinearGradient(
                cardLeft, cardTop, cardRight, cardBottom,
                intArrayOf(
                    Color.argb(180, 56, 189, 248),
                    Color.argb(130, 99, 102, 241),
                    Color.argb(185, 168, 85, 247)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(mainCardRect, 46f, 46f, cardBorderPaint)

        // نوار نئونی بالای کارت
        val accentBarRect = RectF(cardLeft + 180f, cardTop, cardRight - 180f, cardTop + 8f)
        val accentBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                accentBarRect.left, 0f, accentBarRect.right, 0f,
                intArrayOf(
                    Color.parseColor("#38BDF8"),
                    Color.parseColor("#6366F1"),
                    Color.parseColor("#A855F7")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(accentBarRect, 8f, 8f, accentBarPaint)

        // ۴. هدر برند Flowtechai + لوگو و نشان کانال @flowtechai
        val innerLeft = cardLeft + 52f
        val innerRight = cardRight - 52f
        val headerTop = cardTop + 56f

        // لوگو مربعی گرادینت سمت راست
        val logoSize = 96f
        val logoRect = RectF(innerRight - logoSize, headerTop, innerRight, headerTop + logoSize)
        val logoBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                logoRect.left, logoRect.top, logoRect.right, logoRect.bottom,
                Color.parseColor("#38BDF8"),
                Color.parseColor("#A855F7"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(logoRect, 26f, 26f, logoBgPaint)

        // حرف F برداری روی لوگو
        val fPath = Path().apply {
            val ox = logoRect.left
            val oy = logoRect.top
            moveTo(ox + 28f, oy + 22f)
            lineTo(ox + 72f, oy + 22f)
            lineTo(ox + 72f, oy + 34f)
            lineTo(ox + 42f, oy + 34f)
            lineTo(ox + 42f, oy + 45f)
            lineTo(ox + 65f, oy + 45f)
            lineTo(ox + 65f, oy + 57f)
            lineTo(ox + 42f, oy + 57f)
            lineTo(ox + 42f, oy + 76f)
            lineTo(ox + 28f, oy + 76f)
            close()
        }
        val fPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawPath(fPath, fPaint)

        // عنوان برند کنار لوگو
        val brandTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 46f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Flowtechai", logoRect.left - 24f, headerTop + 44f, brandTitlePaint)

        val brandSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("فاکتور رسمی خرید و ضمانت سرویس", logoRect.left - 24f, headerTop + 84f, brandSubPaint)

        // بج کانال @flowtechai سمت چپ هدر
        val handlePillRect = RectF(innerLeft, headerTop + 14f, innerLeft + 265f, headerTop + 80f)
        val handleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 56, 189, 248)
        }
        val handleBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = Color.argb(165, 56, 189, 248)
        }
        canvas.drawRoundRect(handlePillRect, 22f, 22f, handleBgPaint)
        canvas.drawRoundRect(handlePillRect, 22f, 22f, handleBorderPaint)

        val handleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0F2FE")
            textSize = 29f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            CHANNEL_HANDLE,
            handlePillRect.centerX(),
            handlePillRect.centerY() + 10f,
            handleTextPaint
        )

        // ۵. خط جداکننده ظریف
        var cursorY = headerTop + 132f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(38, 255, 255, 255)
            strokeWidth = 2f
        }
        canvas.drawLine(innerLeft, cursorY, innerRight, cursorY, dividerPaint)

        // ۶. نوار شماره فاکتور و دسته‌بندی محصول
        cursorY += 34f
        val metaBarRect = RectF(innerLeft, cursorY, innerRight, cursorY + 86f)
        val subCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 9, 14, 34)
        }
        val subCardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = Color.argb(65, 99, 102, 241)
        }
        canvas.drawRoundRect(metaBarRect, 22f, 22f, subCardPaint)
        canvas.drawRoundRect(metaBarRect, 22f, 22f, subCardBorderPaint)

        val metaLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
            textAlign = Paint.Align.RIGHT
        }
        val metaValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("دسته سرویس: ${payload.productCategory}", innerRight - 26f, metaBarRect.centerY() + 9f, metaLabelPaint)
        canvas.drawText("#${payload.invoiceCode}", innerLeft + 26f, metaBarRect.centerY() + 9f, metaValuePaint)

        // ۷. کارت برجسته محصول خریداری‌شده
        cursorY += 116f
        val heroProductRect = RectF(innerLeft, cursorY, innerRight, cursorY + 148f)
        val heroBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                heroProductRect.left, heroProductRect.top,
                heroProductRect.right, heroProductRect.bottom,
                Color.argb(120, 37, 48, 108),
                Color.argb(125, 58, 30, 105),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(heroProductRect, 26f, 26f, heroBgPaint)
        canvas.drawRoundRect(heroProductRect, 26f, 26f, handleBorderPaint)

        val smallHintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 24f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("محصول خریداری‌شده", innerRight - 28f, heroProductRect.top + 44f, smallHintPaint)

        drawWrappedText(
            canvas = canvas,
            text = payload.productTitle,
            left = innerLeft + 28f,
            top = heroProductRect.top + 64f,
            width = (heroProductRect.width() - 56f).toInt(),
            textSize = 36f,
            color = Color.WHITE,
            bold = true,
            alignment = Layout.Alignment.ALIGN_NORMAL,
            rtl = true,
            maxLines = 2
        )

        // ۸. جدول مشخصات کامل سرویس و تاریخ انقضا
        cursorY += 178f
        val startDateStr = JalaliCalendar.epochDayToJalali(payload.startEpochDay).formatReadable()
        val endDateStr = JalaliCalendar.epochDayToJalali(payload.endEpochDay).formatReadable()
        val durationStr = "${JalaliCalendar.toPersianDigits(payload.durationDays.toString())} روز"
        val customerDisplay = buildList {
            if (payload.customerName.isNotBlank()) add(payload.customerName)
            if (payload.customerTelegramId.isNotBlank()) add(payload.customerTelegramId)
        }.joinToString("  |  ").ifBlank { "مشتری گرامی Flowtechai" }

        val rows = listOf(
            Triple("اکانت / جیمیل ثبت‌شده", payload.accountIdentifier.ifBlank { "ثبت‌شده در سیستم" }, Color.parseColor("#38BDF8")),
            Triple("خریدار / آیدی تلگرام", customerDisplay, Color.parseColor("#F8FAFC")),
            Triple("تاریخ شروع / خرید", startDateStr, Color.parseColor("#CBD5E1")),
            Triple("تاریخ انقضای سرویس", endDateStr, Color.parseColor("#F59E0B")),
            Triple("مدت اعتبار اشتراک", durationStr, Color.parseColor("#A5B4FC")),
            Triple("وضعیت گارانتی", payload.warrantyNote, Color.parseColor("#10B981"))
        )

        val rowHeight = 84f
        val tableHeight = rows.size * rowHeight + 24f
        val tableRect = RectF(innerLeft, cursorY, innerRight, cursorY + tableHeight)
        canvas.drawRoundRect(tableRect, 28f, 28f, subCardPaint)
        canvas.drawRoundRect(tableRect, 28f, 28f, subCardBorderPaint)

        val rowLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 25f
            textAlign = Paint.Align.RIGHT
        }

        var rowY = tableRect.top + 12f
        rows.forEachIndexed { index, (label, value, valueColor) ->
            val centerY = rowY + (rowHeight / 2f) + 9f
            canvas.drawText(label, innerRight - 28f, centerY, rowLabelPaint)

            val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = valueColor
                textSize = 25f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            val safeValue = ellipsizeToWidth(value, valuePaint, tableRect.width() * 0.56f)
            canvas.drawText(safeValue, innerLeft + 28f, centerY, valuePaint)

            if (index < rows.lastIndex) {
                canvas.drawLine(
                    innerLeft + 24f,
                    rowY + rowHeight,
                    innerRight - 24f,
                    rowY + rowHeight,
                    dividerPaint
                )
            }
            rowY += rowHeight
        }

        cursorY = tableRect.bottom + 28f

        // ۹. باکس یادداشت (در صورت وجود)
        if (hasNotes) {
            val noteRect = RectF(innerLeft, cursorY, innerRight, cursorY + 112f)
            canvas.drawRoundRect(noteRect, 22f, 22f, subCardPaint)
            canvas.drawRoundRect(noteRect, 22f, 22f, subCardBorderPaint)

            canvas.drawText("توضیحات فاکتور:", innerRight - 24f, noteRect.top + 38f, smallHintPaint)
            drawWrappedText(
                canvas = canvas,
                text = payload.notes,
                left = innerLeft + 24f,
                top = noteRect.top + 52f,
                width = (noteRect.width() - 48f).toInt(),
                textSize = 23f,
                color = Color.parseColor("#CBD5E1"),
                bold = false,
                alignment = Layout.Alignment.ALIGN_NORMAL,
                rtl = true,
                maxLines = 2
            )
            cursorY = noteRect.bottom + 28f
        }

        // ۱۰. کارت مبلغ پرداختی نهایی (تومان)
        val priceRect = RectF(innerLeft, cursorY, innerRight, cursorY + 132f)
        val priceBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                priceRect.left, priceRect.top, priceRect.right, priceRect.bottom,
                intArrayOf(
                    Color.argb(65, 16, 185, 129),
                    Color.argb(65, 56, 189, 248),
                    Color.argb(75, 168, 85, 247)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val priceBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.6f
            shader = LinearGradient(
                priceRect.left, 0f, priceRect.right, 0f,
                Color.parseColor("#10B981"),
                Color.parseColor("#38BDF8"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(priceRect, 26f, 26f, priceBgPaint)
        canvas.drawRoundRect(priceRect, 26f, 26f, priceBorderPaint)

        val priceLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("مبلغ کل پرداختی", innerRight - 30f, priceRect.centerY() + 10f, priceLabelPaint)

        val priceValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#34D399")
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(JalaliCalendar.formatToman(payload.salePrice), innerLeft + 30f, priceRect.centerY() + 14f, priceValPaint)

        // ۱۱. فوتر رسمی کانال @flowtechai و پیام پشتیبانی
        val footerTop = cardBottom - 134f
        canvas.drawLine(innerLeft, footerTop, innerRight, footerTop, dividerPaint)

        val footerMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "با تشکر از اعتماد و خرید شما  •  پشتیبانی و کانال رسمی $CHANNEL_HANDLE",
            WIDTH / 2f,
            footerTop + 56f,
            footerMainPaint
        )

        val footerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 21f
            textAlign = Paint.Align.CENTER
        }
        val issueDate = JalaliCalendar.todayJalali().formatReadable()
        canvas.drawText(
            "لطفاً جهت استفاده از گارانتی، این فاکتور را تا پایان اعتبار سرویس نزد خود نگه دارید  |  صدور: $issueDate",
            WIDTH / 2f,
            footerTop + 98f,
            footerSubPaint
        )

        return bitmap
    }

    private fun ellipsizeToWidth(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 3 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end.coerceAtLeast(1)) + "…"
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Int,
        textSize: Float,
        color: Int,
        bold: Boolean,
        alignment: Layout.Alignment,
        rtl: Boolean,
        maxLines: Int
    ) {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = Typeface.create(
                Typeface.SANS_SERIF,
                if (bold) Typeface.BOLD else Typeface.NORMAL
            )
        }
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, tp, width.coerceAtLeast(10))
            .setAlignment(alignment)
            .setTextDirection(if (rtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }

    /**
     * تولید متن آماده فاکتور برای ارسال سریع در تلگرام یا کپی در کلیپ‌بورد
     */
    fun buildShareCaption(payload: InvoicePayload): String {
        val startStr = JalaliCalendar.epochDayToJalali(payload.startEpochDay).formatReadable()
        val endStr = JalaliCalendar.epochDayToJalali(payload.endEpochDay).formatReadable()
        return buildString {
            appendLine("🧾 فاکتور رسمی Flowtechai")
            appendLine("━━━━━━━━━━━━━━━")
            appendLine("📦 محصول: ${payload.productTitle}")
            if (payload.accountIdentifier.isNotBlank()) {
                appendLine("🔑 اکانت ثبت‌شده: ${payload.accountIdentifier}")
            }
            if (payload.customerTelegramId.isNotBlank() || payload.customerName.isNotBlank()) {
                val cust = listOf(payload.customerName, payload.customerTelegramId)
                    .filter { it.isNotBlank() }.joinToString(" • ")
                appendLine("👤 مشتری: $cust")
            }
            appendLine("📅 تاریخ خرید: $startStr")
            appendLine("⏳ تاریخ انقضا: $endStr (${JalaliCalendar.toPersianDigits(payload.durationDays.toString())} روزه)")
            appendLine("🛡 گارانتی: ${payload.warrantyNote}")
            appendLine("💳 مبلغ: ${JalaliCalendar.formatToman(payload.salePrice)}")
            appendLine("🔢 شماره فاکتور: ${payload.invoiceCode}")
            appendLine("━━━━━━━━━━━━━━━")
            appendLine("کانال رسمی ما: $CHANNEL_HANDLE")
            append("🤖 ربات: $BOT_HANDLE")
        }
    }

    fun copyInvoiceTextToClipboard(context: Context, payload: InvoicePayload) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText("Flowtechai Invoice", buildShareCaption(payload))
        cm.setPrimaryClip(clip)
    }

    /**
     * ذخیره موقت در کش FileProvider و باز کردن منوی اشتراک‌گذاری مستقیم (تلگرام، واتساپ و...)
     */
    fun shareInvoiceImage(context: Context, bitmap: Bitmap, payload: InvoicePayload): Result<Unit> {
        return runCatching {
            val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
            val safeCode = payload.invoiceCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val imageFile = File(dir, "Flowtechai_$safeCode.png")

            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, buildShareCaption(payload))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "ارسال فاکتور @flowtechai")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    /**
     * ذخیره دائم تصویر فاکتور در گالری گوشی (پوشه Pictures/Flowtechai)
     */
    fun saveInvoiceToGallery(context: Context, bitmap: Bitmap, payload: InvoicePayload): Result<String> {
        return runCatching {
            val safeCode = payload.invoiceCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "Flowtechai_${safeCode}_${System.currentTimeMillis() % 10000}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Flowtechai")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("امکان ایجاد فایل در گالری وجود ندارد")

                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: error("خطا در نوشتن تصویر فاکتور")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "در گالری (Pictures/Flowtechai) ذخیره شد"
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                    ?: File(context.filesDir, "invoices")
                dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                "در پوشه تصاویر برنامه ذخیره شد: ${file.name}"
            }
        }
    }
}
