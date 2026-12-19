package com.abizar.wolfy.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.abizar.wolfy.data.local.MoneyEngine
import com.abizar.wolfy.data.local.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportPeriod {
    THIS_WEEK,
    THIS_MONTH,
    THIS_YEAR,
    CUSTOM
}

enum class ExportFormat {
    CSV,
    PDF
}

object ReportExporter {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    private val dayFmt = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    fun filterTransactionsByRange(
        transactions: List<TransactionEntity>,
        startMillis: Long,
        endMillis: Long
    ): List<TransactionEntity> = transactions
        .filter { !it.isDeleted && it.timestampMillis in startMillis..endMillis }
        .sortedByDescending { it.timestampMillis }

    fun buildCsvContent(
        transactions: List<TransactionEntity>,
        currency: String
    ): String {
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Excel
        sb.appendLine("Date,Type,Description,Category,Card,DestinationCard,Amount,AdminFee,Currency,Status,Source,Notes")
        transactions.forEach { tx ->
            val dateStr = dateFmt.format(Date(tx.timestampMillis))
            val txTypeLabel = if (tx.effectiveIsTransfer) "TRANSFER" else tx.type
            val status = if (tx.isPending) "PENDING" else "SETTLED"
            sb.appendLine(
                listOf(
                    csvEscape(dateStr),
                    csvEscape(txTypeLabel),
                    csvEscape(tx.description),
                    csvEscape(tx.category),
                    csvEscape(tx.cardName),
                    csvEscape(tx.destinationCardName),
                    tx.amount.toString(),
                    tx.adminFee.toString(),
                    csvEscape(tx.currency.ifBlank { currency }),
                    csvEscape(status),
                    csvEscape(tx.source),
                    csvEscape(tx.tags)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun exportCsvFile(
        context: Context,
        transactions: List<TransactionEntity>,
        currency: String,
        periodLabel: String
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = periodLabel.lowercase(Locale.ROOT).replace(Regex("""[^a-z0-9]+"""), "_")
        val file = File(dir, "wolfy_laporan_${safeName}.csv")
        file.writeText(buildCsvContent(transactions, currency), Charsets.UTF_8)
        return file
    }

    fun exportPdfFile(
        context: Context,
        transactions: List<TransactionEntity>,
        currency: String,
        periodLabel: String,
        startMillis: Long,
        endMillis: Long
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = periodLabel.lowercase(Locale.ROOT).replace(Regex("""[^a-z0-9]+"""), "_")
        val file = File(dir, "wolfy_laporan_${safeName}.pdf")

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f

        val totalExpense = transactions.sumOf { MoneyEngine.expenseContribution(it) }
        val totalIncome = transactions.sumOf { MoneyEngine.incomeContribution(it) }
        val netFlow = totalIncome - totalExpense

        val titlePaint = Paint().apply {
            color = Color.parseColor("#111111")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#6B6B70")
            textSize = 11f
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#111111")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#222222")
            textSize = 10f
            isAntiAlias = true
        }
        val accentPaint = Paint().apply {
            color = Color.parseColor("#FF441A")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#E2E2DE")
            strokeWidth = 1f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 48f

        // Header
        canvas.drawText("Wolfy · Laporan Keuangan", margin, y, titlePaint)
        y += 18f
        canvas.drawText(
            "$periodLabel (${dayFmt.format(Date(startMillis))} - ${dayFmt.format(Date(endMillis))})",
            margin,
            y,
            subtitlePaint
        )
        y += 20f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 22f

        // KPI Summary
        canvas.drawText("Total Pemasukan: ${formatIdr(totalIncome, currency)}", margin, y, headerPaint)
        canvas.drawText("Total Pengeluaran: ${formatIdr(totalExpense, currency)}", margin + 260f, y, accentPaint)
        y += 18f
        canvas.drawText("Arus Kas Bersih: ${formatIdr(netFlow, currency)}   (${transactions.size} transaksi)", margin, y, bodyPaint)
        y += 16f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 22f

        // Table Header
        canvas.drawText("Tanggal", margin, y, headerPaint)
        canvas.drawText("Deskripsi", margin + 95f, y, headerPaint)
        canvas.drawText("Kategori", margin + 285f, y, headerPaint)
        canvas.drawText("Nominal", margin + 405f, y, headerPaint)
        y += 8f
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
        y += 16f

        transactions.forEach { tx ->
            if (y > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            val dateStr = SimpleDateFormat("dd/MM/yy HH:mm", Locale.US).format(Date(tx.timestampMillis))
            val desc = tx.description.ifBlank { tx.category }.take(30)
            val cat = tx.category.take(16)
            val sign = when {
                tx.effectiveIsTransfer -> "↔ "
                tx.type == "INCOME" -> "+ "
                else -> "- "
            }
            val amtText = "$sign${formatIdr(tx.amount, tx.currency)}"

            canvas.drawText(dateStr, margin, y, bodyPaint)
            canvas.drawText(desc, margin + 95f, y, bodyPaint)
            canvas.drawText(cat, margin + 285f, y, bodyPaint)
            canvas.drawText(amtText, margin + 405f, y, bodyPaint)
            y += 16f
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun csvEscape(value: String): String {
        val safe = value.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ")
        return "\"$safe\""
    }

    private fun formatIdr(amount: Long, currency: String): String {
        val syms = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
        val formatted = DecimalFormat("#,###", syms).format(amount)
        return "$currency $formatted"
    }
}
