package com.northfield.saponilab.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.saponilab.domain.codec.ExportedBatchRecord
import com.northfield.saponilab.domain.model.BatchMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BatchPdfExporter(private val context: Context) {
    suspend fun generateBatchSheetPdf(
        studioName: String,
        record: ExportedBatchRecord,
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = record.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "batch" }
        val outFile = File(exportDir, "saponilab_${safeName}_${System.currentTimeMillis()}.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawBatchSheet(page.canvas, studioName, record)
        doc.finishPage(page)

        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        outFile
    }

    private fun drawBatchSheet(
        canvas: Canvas,
        studioName: String,
        record: ExportedBatchRecord,
    ) {
        canvas.drawRect(0f, 0f, 595f, 842f, Paint().apply { color = Color.rgb(250, 247, 240) })

        val headerPaint = pdfPaint(Color.rgb(74, 95, 65), 12f, Typeface.SANS_SERIF, Typeface.BOLD)
        val titlePaint = pdfPaint(Color.rgb(28, 27, 23), 22f, Typeface.SERIF, Typeface.BOLD)
        val bodyPaint = pdfPaint(Color.rgb(45, 43, 38), 12f, Typeface.SANS_SERIF, Typeface.NORMAL)
        val monoPaint = pdfPaint(Color.rgb(28, 27, 23), 12f, Typeface.MONOSPACE, Typeface.NORMAL)
        val rulePaint = Paint().apply {
            color = Color.rgb(206, 199, 182)
            strokeWidth = 1.5f
        }

        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        var y = 52f
        canvas.drawText("${studioName.uppercase(Locale.US)} · SAPONILAB STUDIO SHEET", 42f, y, headerPaint)
        y += 28f
        canvas.drawText(record.title.take(48), 42f, y, titlePaint)
        y += 18f
        val modeLabel = if (record.mode == BatchMode.SOAP) "Cold/Hot-Process Soap" else "Artisan Candle Pour"
        canvas.drawText("Lot ID: ${record.id.take(12)}   |   Mode: $modeLabel   |   Date: $dateStr", 42f, y, bodyPaint)
        y += 14f
        canvas.drawLine(42f, y, 553f, y, rulePaint)

        y = drawMetricsAndInci(canvas, y + 28f, record, headerPaint, monoPaint, bodyPaint, rulePaint)
        if (record.notes.isNotBlank()) {
            y += 12f
            canvas.drawLine(42f, y, 553f, y, rulePaint)
            y += 26f
            canvas.drawText("STUDIO BENCH NOTES", 42f, y, headerPaint)
            y += 20f
            wrapLines(record.notes, 76).take(8).forEach { chunk ->
                canvas.drawText(chunk, 48f, y, bodyPaint)
                y += 17f
            }
        }
        canvas.drawText("Generated offline by SaponiLab · Northfield Software LTD", 42f, 806f, bodyPaint)
    }

    private fun drawMetricsAndInci(
        canvas: Canvas,
        startY: Float,
        record: ExportedBatchRecord,
        headerPaint: Paint,
        monoPaint: Paint,
        bodyPaint: Paint,
        rulePaint: Paint,
    ): Float {
        var y = startY
        canvas.drawText("FORMULATION WEIGHTS & METRICS", 42f, y, headerPaint)
        y += 20f
        val lyeOrWax = if (record.mode == BatchMode.SOAP) "Lye (NaOH/KOH)" else "Net Wax"
        val waterOrFo = if (record.mode == BatchMode.SOAP) "Water / Liquid" else "Fragrance Oil"
        val pctLabel = if (record.mode == BatchMode.SOAP) "Superfat Buffer" else "Fragrance Load"
        listOf(
            "Total Batch Mass : ${record.totalBatchGrams} g (${record.unitCount} units)",
            "$lyeOrWax : ${record.lyeOrWaxGrams} g",
            "$waterOrFo : ${record.waterOrFragranceGrams} g",
            "$pctLabel : ${record.superfatOrLoadPct}%",
            "Unit COGS        : $${record.unitCogs}",
            "Recommended Cure : ${record.cureDays} days",
        ).forEach { line ->
            canvas.drawText(line, 48f, y, monoPaint)
            y += 20f
        }
        y += 10f
        canvas.drawLine(42f, y, 553f, y, rulePaint)
        y += 26f
        canvas.drawText("INCI / DESCENDING INGREDIENT LABEL", 42f, y, headerPaint)
        y += 20f
        val inciText = if (record.inciIngredients.isEmpty()) {
            record.primarySummary
        } else {
            record.inciIngredients.joinToString(", ")
        }
        wrapLines(inciText, 76).take(8).forEach { chunk ->
            canvas.drawText(chunk, 48f, y, bodyPaint)
            y += 17f
        }
        return y
    }

    private fun pdfPaint(colorInt: Int, size: Float, family: Typeface, style: Int): Paint =
        Paint().apply {
            color = colorInt
            textSize = size
            typeface = Typeface.create(family, style)
            isAntiAlias = true
        }

    private fun wrapLines(text: String, maxChars: Int): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = mutableListOf<String>()
        var current = StringBuilder()
        words.forEach { w ->
            if (current.isEmpty()) {
                current.append(w)
            } else if (current.length + 1 + w.length <= maxChars) {
                current.append(' ').append(w)
            } else {
                result += current.toString()
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) result += current.toString()
        return result
    }
}
