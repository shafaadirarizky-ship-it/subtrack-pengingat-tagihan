package com.example.langganandigitaldanpengingattagihan.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptPdfHelper {

    data class PdfSaveResult(
        val fileName: String,
        val contentUri: Uri?
    )

    fun saveSubscriptionReceiptPdf(
        context: Context,
        subscription: Subscription
    ): Result<PdfSaveResult> {
        return try {
            val pageWidth = 595
            val pageHeight = 842

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)

            drawReceiptPage(page.canvas, pageWidth, pageHeight, subscription)
            document.finishPage(page)

            val pdfBytes = ByteArrayOutputStream().use { baos ->
                document.writeTo(baos)
                baos.toByteArray()
            }
            document.close()

            val safeName = subscription.serviceName
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(24)
                .ifEmpty { "Langganan" }
            val dateStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
            val fileName = "SubTrack_Bukti_${safeName}_$dateStamp.pdf"

            val savedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: throw IllegalStateException("Gagal membuat file di folder Downloads.")

                resolver.openOutputStream(uri)?.use { out ->
                    out.write(pdfBytes)
                    out.flush()
                } ?: throw IllegalStateException("Gagal menulis file PDF.")

                contentValues.clear()
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
                uri
            } else {
                val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: context.filesDir
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)
                FileOutputStream(file).use { out ->
                    out.write(pdfBytes)
                    out.flush()
                }
                null
            }

            Result.success(PdfSaveResult(fileName, savedUri))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawReceiptPage(
        canvas: android.graphics.Canvas,
        width: Int,
        height: Int,
        sub: Subscription
    ) {
        val margin = 42f
        val cardLeft = margin
        val cardRight = width - margin

        // 1. Background Canvas (Warm Cream) - gunakan drawRect solid
        val bgPaint = Paint().apply {
            color = Color.rgb(250, 247, 238) // #FAF7EE
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Main Receipt Card (White + Border)
        val cardRect = RectF(cardLeft, 44f, cardRight, height - 64f)
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(226, 232, 240) // #E2E8F0
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(cardRect, 24f, 24f, cardBgPaint)
        canvas.drawRoundRect(cardRect, 24f, 24f, cardBorderPaint)

        // 3. Solid Royal Blue Header Banner (tanpa LinearGradient shader agar aman di semua PDF viewer)
        val headerHeight = 144f
        val headerRect = RectF(cardLeft, 44f, cardRight, 44f + headerHeight)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(37, 99, 235) // #2563EB
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(headerRect, 24f, 24f, headerPaint)
        canvas.drawRect(cardLeft, 44f + headerHeight - 24f, cardRight, 44f + headerHeight, headerPaint)

        // Accent strip di bawah header
        val accentPaint = Paint().apply {
            color = Color.rgb(30, 58, 138) // #1E3A8A
            style = Paint.Style.FILL
        }
        canvas.drawRect(cardLeft, 44f + headerHeight - 8f, cardRight, 44f + headerHeight, accentPaint)

        // Header Text
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(219, 234, 254) // #DBEAFE
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("SubTrack", cardLeft + 32f, 100f, brandPaint)
        canvas.drawText("KARTU RINGKASAN & BUKTI TAGIHAN", cardLeft + 32f, 128f, subtitlePaint)

        val printDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        val printPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(219, 234, 254)
            textSize = 11f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Dicetak: $printDate", cardRight - 32f, 100f, printPaint)

        // 4. Service Name & Cost Section
        var y = 44f + headerHeight + 52f
        val servicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 19, 43) // #0B132B
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(sub.serviceName, cardLeft + 32f, y, servicePaint)

        y += 42f
        val costPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(37, 99, 235) // #2563EB
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(CurrencyUtil.formatRupiah(sub.cost), cardLeft + 32f, y, costPaint)

        y += 24f
        val cyclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(82, 91, 118) // #525B76
            textSize = 14f
        }
        canvas.drawText("Siklus: Per ${sub.billingCycle}", cardLeft + 32f, y, cyclePaint)

        // Status Pill
        y += 20f
        val statusText = if (sub.isActive) "STATUS: AKTIF" else "STATUS: NONAKTIF"
        val statusBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (sub.isActive) Color.rgb(219, 234, 254) else Color.rgb(241, 245, 249)
            style = Paint.Style.FILL
        }
        val statusTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (sub.isActive) Color.rgb(29, 78, 216) else Color.rgb(82, 91, 118)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val pillWidth = statusTextPaint.measureText(statusText) + 32f
        val pillRect = RectF(cardLeft + 32f, y, cardLeft + 32f + pillWidth, y + 30f)
        canvas.drawRoundRect(pillRect, 15f, 15f, statusBgPaint)
        canvas.drawText(statusText, cardLeft + 48f, y + 20f, statusTextPaint)

        // Divider
        y += 56f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1.5f
        }
        canvas.drawLine(cardLeft + 32f, y, cardRight - 32f, y, dividerPaint)

        // 5. Detail Rows
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(82, 91, 118)
            textSize = 12f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 19, 43)
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val rows = listOf(
            "Tanggal Tagihan Berikutnya" to DateUtil.formatDateIndonesian(sub.nextBillingDate),
            "Kategori" to sub.category,
            "Metode Pembayaran" to sub.paymentMethod,
            "Catatan" to (sub.notes?.ifBlank { "-" } ?: "-")
        )

        y += 32f
        for ((label, value) in rows) {
            canvas.drawText(label, cardLeft + 32f, y, labelPaint)
            y += 22f
            canvas.drawText(value, cardLeft + 32f, y, valuePaint)
            y += 22f
            canvas.drawLine(cardLeft + 32f, y, cardRight - 32f, y, dividerPaint)
            y += 30f
        }

        // 6. Footer Note
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(82, 91, 118)
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Dokumen ringkasan ini dibuat otomatis oleh aplikasi SubTrack.",
            width / 2f,
            height - 96f,
            footerPaint
        )
    }
}
