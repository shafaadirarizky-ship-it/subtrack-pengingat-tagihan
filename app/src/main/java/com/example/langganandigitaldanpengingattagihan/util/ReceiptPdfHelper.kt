package com.example.langganandigitaldanpengingattagihan.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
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
            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)

            drawReceiptPage(page.canvas, pageWidth, pageHeight, subscription)
            document.finishPage(page)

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
                    document.writeTo(out)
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
                    document.writeTo(out)
                }
                null
            }

            document.close()
            Result.success(PdfSaveResult(fileName, savedUri))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawReceiptPage(
        canvas: Canvas,
        width: Int,
        height: Int,
        sub: Subscription
    ) {
        val margin = 42f
        val cardLeft = margin
        val cardRight = width - margin

        // Background Canvas (Warm Cream)
        canvas.drawColor(Color.parseColor("#FAF7EE"))

        // Main Receipt Card
        val cardRect = RectF(cardLeft, 44f, cardRight, height - 64f)
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(cardRect, 28f, 28f, cardBgPaint)
        canvas.drawRoundRect(cardRect, 28f, 28f, cardBorderPaint)

        // Blue Gradient Header Banner
        val headerHeight = 148f
        val headerRect = RectF(cardLeft, 44f, cardRight, 44f + headerHeight)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardLeft, 44f, cardRight, 44f + headerHeight,
                intArrayOf(
                    Color.parseColor("#60A5FA"),
                    Color.parseColor("#2563EB"),
                    Color.parseColor("#1E3A8A")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 28f, 28f, headerPaint)
        // Square off bottom corners of header
        canvas.drawRect(cardLeft, 44f + headerHeight - 28f, cardRight, 44f + headerHeight, headerPaint)

        // Header Text
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("SubTrack", cardLeft + 32f, 102f, brandPaint)
        canvas.drawText("KARTU RINGKASAN & BUKTI TAGIHAN", cardLeft + 32f, 130f, subtitlePaint)

        val printDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        val printPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 11f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Dicetak: $printDate", cardRight - 32f, 102f, printPaint)

        // Service Name & Cost Section
        var y = 44f + headerHeight + 52f
        val servicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B132B")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(sub.serviceName, cardLeft + 32f, y, servicePaint)

        y += 42f
        val costPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2563EB")
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(CurrencyUtil.formatRupiah(sub.cost), cardLeft + 32f, y, costPaint)

        y += 24f
        val cyclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#525B76")
            textSize = 14f
        }
        canvas.drawText("Siklus: Per ${sub.billingCycle}", cardLeft + 32f, y, cyclePaint)

        // Status Pill
        y += 20f
        val statusText = if (sub.isActive) "STATUS: AKTIF" else "STATUS: NONAKTIF"
        val statusBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(if (sub.isActive) "#DBEAFE" else "#F1F5F9")
        }
        val statusTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(if (sub.isActive) "#1D4ED8" else "#525B76")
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
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1.5f
        }
        canvas.drawLine(cardLeft + 32f, y, cardRight - 32f, y, dividerPaint)

        // Detail Rows
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#525B76")
            textSize = 12f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B132B")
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

        // Footer Note
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#525B76")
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
