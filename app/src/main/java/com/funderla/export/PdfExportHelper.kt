package com.funderla.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.funderla.data.models.Transaction
import com.funderla.data.models.formattedDate
import com.funderla.data.models.formattedTime
import com.funderla.data.models.formatRupiah
import com.funderla.data.models.occurredAtMillis
import com.funderla.ui.theme.stringsForLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportHelper {

    fun writeTransactionsPdf(
        context: Context,
        outputUri: Uri,
        userName: String,
        balance: Long,
        selectedMonth: String,
        monthlySpending: Long,
        transactions: List<Transaction>,
        language: String
    ): Boolean {
        val strings = stringsForLanguage(language)
        val isEnglish = strings.isEnglish
        val pdfDocument = PdfDocument()
        // Always keep the exported history ordered from the newest day to the oldest.
        val sortedTransactions = transactions.sortedByDescending { it.occurredAtMillis() }

        return try {
            val pageWidth = 595
            val pageHeight = 842
            val margin = 36f
            val dateColumnX = margin + 10f
            val descriptionColumnX = margin + 126f
            val categoryColumnX = margin + 342f
            val amountRightX = pageWidth - margin - 10f

            val headerBgPaint = Paint().apply {
                color = Color.parseColor("#3B1A6E")
                style = Paint.Style.FILL
            }
            val headerTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val headerSubPaint = Paint().apply {
                color = Color.parseColor("#E8DEFF")
                textSize = 11f
                isAntiAlias = true
            }
            val sectionPaint = Paint().apply {
                color = Color.parseColor("#1E1233")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E1233")
                textSize = 10.5f
                isAntiAlias = true
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#6F6785")
                textSize = 10f
                isAntiAlias = true
            }
            val timePaint = Paint().apply {
                color = Color.parseColor("#8A829C")
                textSize = 8.5f
                isAntiAlias = true
            }
            val cardBgPaint = Paint().apply {
                color = Color.parseColor("#F1E9FF")
                style = Paint.Style.FILL
            }
            val rowAltPaint = Paint().apply {
                color = Color.parseColor("#F8F5FF")
                style = Paint.Style.FILL
            }
            val tableHeaderPaint = Paint().apply {
                color = Color.parseColor("#6A3BB8")
                style = Paint.Style.FILL
            }
            val tableHeaderTextPaint = Paint().apply {
                color = Color.WHITE
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val expensePaint = Paint().apply {
                color = Color.parseColor("#B3261E")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
                textAlign = Paint.Align.RIGHT
            }
            val incomePaint = Paint().apply {
                color = Color.parseColor("#1F9D55")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
                textAlign = Paint.Align.RIGHT
            }
            val headerAmountPaint = Paint(tableHeaderTextPaint).apply {
                textAlign = Paint.Align.RIGHT
            }

            var pageNumber = 1
            var page = pdfDocument.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            var canvas = page.canvas

            // Top Banner
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerBgPaint)
            canvas.drawText("Funderla", margin, 42f, headerTitlePaint)
            canvas.drawText(
                if (isEnglish) "Transaction History & Financial Statement"
                else "Laporan Riwayat & Pencatatan Transaksi",
                margin,
                64f,
                headerSubPaint
            )
            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText(
                if (isEnglish) "Exported: $dateStr" else "Dicetak: $dateStr",
                margin,
                82f,
                headerSubPaint
            )

            // Summary Card
            var y = 116f
            canvas.drawRoundRect(margin, y, pageWidth - margin, y + 84f, 12f, 12f, cardBgPaint)
            canvas.drawText(
                if (isEnglish) "Account: ${userName.ifBlank { "User" }}" else "Pemilik Akun: ${userName.ifBlank { "Pengguna" }}",
                margin + 14f,
                y + 24f,
                sectionPaint
            )
            canvas.drawText(
                if (isEnglish) "Current Balance: ${formatRupiah(balance)}" else "Saldo Saat Ini: ${formatRupiah(balance)}",
                margin + 14f,
                y + 46f,
                bodyPaint
            )
            canvas.drawText(
                if (isEnglish) {
                    "Spending (${strings.monthDisplay(selectedMonth)}): ${formatRupiah(monthlySpending)} · Total Records: ${sortedTransactions.size}"
                } else {
                    "Pengeluaran (${strings.monthDisplay(selectedMonth)}): ${formatRupiah(monthlySpending)} · Total Catatan: ${sortedTransactions.size}"
                },
                margin + 14f,
                y + 66f,
                mutedPaint
            )

            y += 108f

            canvas.drawText(
                if (isEnglish) "Transaction History" else "Riwayat Transaksi",
                margin,
                y + 12f,
                sectionPaint
            )
            y += 24f

            fun drawTableHeader(startY: Float): Float {
                canvas.drawRoundRect(margin, startY, pageWidth - margin, startY + 26f, 6f, 6f, tableHeaderPaint)
                canvas.drawText(if (isEnglish) "Date" else "Tanggal", dateColumnX, startY + 17f, tableHeaderTextPaint)
                canvas.drawText(if (isEnglish) "Description" else "Keterangan", descriptionColumnX, startY + 17f, tableHeaderTextPaint)
                canvas.drawText(if (isEnglish) "Category" else "Kategori", categoryColumnX, startY + 17f, tableHeaderTextPaint)
                canvas.drawText(if (isEnglish) "Amount" else "Nominal", amountRightX, startY + 17f, headerAmountPaint)
                return startY + 32f
            }

            y = drawTableHeader(y)

            if (sortedTransactions.isEmpty()) {
                canvas.drawText(strings.emptyTransactions, margin + 10f, y + 18f, mutedPaint)
            } else {
                sortedTransactions.forEachIndexed { idx, tx ->
                    if (y > pageHeight - 70f) {
                        pdfDocument.finishPage(page)
                        pageNumber++
                        page = pdfDocument.startPage(
                            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        )
                        canvas = page.canvas
                        y = 40f
                        y = drawTableHeader(y)
                    }

                    if (idx % 2 == 1) {
                        canvas.drawRect(margin, y, pageWidth - margin, y + 30f, rowAltPaint)
                    }

                    val titleClipped = if (tx.title.length > 32) tx.title.take(29) + "..." else tx.title
                    val dateText = tx.formattedDate(isEnglish, withYear = true)
                    val timeText = tx.formattedTime()
                    val catText = strings.categoryLabel(tx.category)
                    val amountText = if (tx.isExpense) "-${formatRupiah(tx.amount)}" else "+${formatRupiah(tx.amount)}"

                    canvas.drawText(dateText, dateColumnX, y + 13f, mutedPaint)
                    if (timeText.isNotBlank()) {
                        canvas.drawText(timeText, dateColumnX, y + 24f, timePaint)
                    }
                    canvas.drawText(titleClipped, descriptionColumnX, y + 19f, bodyPaint)
                    canvas.drawText(catText, categoryColumnX, y + 19f, mutedPaint)
                    canvas.drawText(
                        amountText,
                        amountRightX,
                        y + 19f,
                        if (tx.isExpense) expensePaint else incomePaint
                    )
                    y += 32f
                }
            }

            pdfDocument.finishPage(page)

            context.contentResolver.openOutputStream(outputUri)?.use { out ->
                pdfDocument.writeTo(out)
                true
            } ?: false
        } catch (_: Exception) {
            false
        } finally {
            pdfDocument.close()
        }
    }
}
