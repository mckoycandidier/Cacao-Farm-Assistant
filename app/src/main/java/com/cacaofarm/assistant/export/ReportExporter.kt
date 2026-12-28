package com.cacaofarm.assistant.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ReportExporter {

    fun writePdfToUri(
        context: Context,
        uri: Uri,
        title: String,
        subtitle: String,
        rows: List<Pair<String, String>>
    ): Result<Unit> = runCatching {
        val doc = buildPdf(title, subtitle, rows)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            doc.writeTo(out)
        } ?: error("Could not open destination PDF file")
        doc.close()
    }

    fun writeCsvToUri(
        context: Context,
        uri: Uri,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<Unit> = runCatching {
        val csv = buildCsv(headers, rows)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(csv.toByteArray(Charsets.UTF_8))
        } ?: error("Could not open destination CSV file")
    }

    fun sharePdf(
        context: Context,
        fileName: String,
        title: String,
        subtitle: String,
        rows: List<Pair<String, String>>
    ): Result<Unit> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName.ifBlank { "cacao_report.pdf" })
        val doc = buildPdf(title, subtitle, rows)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share PDF Report"))
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    private fun buildPdf(title: String, subtitle: String, rows: List<Pair<String, String>>): PdfDocument {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas

        val headerPaint = Paint().apply { color = Color.parseColor("#214E34") }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f; isFakeBoldText = true }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5E9E2"); textSize = 11f }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2B2B2B"); textSize = 11f }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#214E34"); textSize = 11f; isFakeBoldText = true }
        val linePaint = Paint().apply { color = Color.parseColor("#DFDBD0"); strokeWidth = 1f }

        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 84f, headerPaint)
        canvas.drawText("Cacao Farm Assistant", 32f, 34f, subPaint)
        canvas.drawText(title.take(48), 32f, 58f, titlePaint)

        var y = 112f
        val bodySubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#666666"); textSize = 10f }
        canvas.drawText(subtitle.take(90), 32f, y, bodySubPaint)
        y += 24f

        rows.forEach { (k, v) ->
            if (y > pageHeight - 54f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            canvas.drawText(k.take(46), 32f, y, labelPaint)
            val displayVal = v.take(38)
            val vWidth = valPaint.measureText(displayVal)
            canvas.drawText(displayVal, (pageWidth - 32f - vWidth).coerceAtLeast(250f), y, valPaint)
            y += 8f
            canvas.drawLine(32f, y, pageWidth - 32f, y, linePaint)
            y += 18f
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.GRAY; textSize = 9f }
        canvas.drawText("Generated offline by Cacao Farm Assistant • Page $pageNum", 32f, pageHeight - 24f, footPaint)
        doc.finishPage(page)
        return doc
    }

    private fun buildCsv(headers: List<String>, rows: List<List<String>>): String {
        fun esc(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
        return buildString {
            appendLine(headers.joinToString(",") { esc(it) })
            rows.forEach { row -> appendLine(row.joinToString(",") { esc(it) }) }
        }
    }
}
