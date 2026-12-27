package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.domain.AccountingSummary
import com.example.domain.AppStrings
import com.example.domain.BackupEidBundle
import com.example.domain.BackupRecordItem
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import com.example.domain.FundCategory
import com.example.domain.ValidatedBackup
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportManager {
    private const val BACKUP_SCHEMA_VERSION = 1

    private fun currentIsoTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())

    private fun currentDisplayDate(): String =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

    fun buildBackupJson(bundles: List<BackupEidBundle>): String {
        val root = JSONObject().apply {
            put("app", "Eid Fund Manager Pro")
            put("version", BACKUP_SCHEMA_VERSION)
            put("exportedAt", currentIsoTimestamp())
            val eidsArray = JSONArray()
            for (bundle in bundles) {
                val eidObj = JSONObject().apply {
                    put("name", bundle.name)
                    val recordsArray = JSONArray()
                    for (rec in bundle.records) {
                        val exactTotal = CurrencyMath.safeAdd(
                            CurrencyMath.safeAdd(rec.masjidPaisa, rec.qariPaisa),
                            CurrencyMath.safeAdd(rec.sufiRafiqPaisa, rec.niamatPaisa)
                        )
                        recordsArray.put(
                            JSONObject().apply {
                                put("personName", rec.personName)
                                put("masjidPaisa", rec.masjidPaisa)
                                put("qariPaisa", rec.qariPaisa)
                                put("sufiRafiqPaisa", rec.sufiRafiqPaisa)
                                put("niamatPaisa", rec.niamatPaisa)
                                put("totalPaisa", exactTotal)
                            }
                        )
                    }
                    put("records", recordsArray)
                }
                eidsArray.put(eidObj)
            }
            put("eids", eidsArray)
        }
        return root.toString(2)
    }

    /**
     * Strictly validates backup JSON schema, name lengths, non-negative integer amounts,
     * and exact sum arithmetic before any restore confirmation is shown.
     */
    fun parseAndValidateBackup(rawJson: String): Result<ValidatedBackup> = runCatching {
        val root = JSONObject(rawJson)
        val version = root.optInt("version", 0)
        require(version == BACKUP_SCHEMA_VERSION) { "Unsupported backup version" }
        val exportedAt = root.optString("exportedAt", "")
        val eidsArray = root.getJSONArray("eids")
        require(eidsArray.length() in 1..100) { "Backup contains invalid Eid count" }

        val bundles = mutableListOf<BackupEidBundle>()
        for (i in 0 until eidsArray.length()) {
            val eidObj = eidsArray.getJSONObject(i)
            val name = eidObj.getString("name").trim()
            require(name.length in 1..80) { "Invalid Eid name at index $i" }
            val recordsArray = eidObj.getJSONArray("records")
            require(recordsArray.length() <= 10_000) { "Too many records in Eid '$name'" }

            val records = mutableListOf<BackupRecordItem>()
            for (j in 0 until recordsArray.length()) {
                val recObj = recordsArray.getJSONObject(j)
                val personName = recObj.getString("personName").trim()
                require(personName.length in 1..100) { "Invalid personName at $i/$j" }
                val masjid = recObj.getLong("masjidPaisa")
                val qari = recObj.getLong("qariPaisa")
                val sufi = recObj.getLong("sufiRafiqPaisa")
                val niamat = recObj.getLong("niamatPaisa")
                require(
                    masjid in 0L..CurrencyMath.MAX_SINGLE_AMOUNT_PAISA &&
                        qari in 0L..CurrencyMath.MAX_SINGLE_AMOUNT_PAISA &&
                        sufi in 0L..CurrencyMath.MAX_SINGLE_AMOUNT_PAISA &&
                        niamat in 0L..CurrencyMath.MAX_SINGLE_AMOUNT_PAISA
                ) { "Amount out of bounds at $i/$j" }
                val expectedTotal = CurrencyMath.safeAdd(
                    CurrencyMath.safeAdd(masjid, qari),
                    CurrencyMath.safeAdd(sufi, niamat)
                )
                val statedTotal = recObj.optLong("totalPaisa", expectedTotal)
                require(statedTotal == expectedTotal) { "Total mismatch at $i/$j" }

                records.add(
                    BackupRecordItem(
                        personName = personName,
                        masjidPaisa = masjid,
                        qariPaisa = qari,
                        sufiRafiqPaisa = sufi,
                        niamatPaisa = niamat,
                        totalPaisa = expectedTotal
                    )
                )
            }
            bundles.add(BackupEidBundle(name = name, records = records))
        }

        ValidatedBackup(
            version = version,
            exportedAt = exportedAt,
            eids = bundles
        )
    }

    /** Generates UTF-8 CSV (with BOM so Excel displays Urdu properly). */
    fun buildCsv(eidName: String, records: List<ContributionRecord>, summary: AccountingSummary): String {
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Urdu support in Excel/Sheets
        sb.append("Eid,Name,Masjid (PKR),Qari Sahib (PKR),Sufi Rafiq (PKR),Niamat Dhol (PKR),Total (PKR)\n")
        for (rec in records) {
            sb.append(csvEscape(eidName)).append(',')
            sb.append(csvEscape(rec.personName)).append(',')
            sb.append(CurrencyMath.formatPlainDecimal(rec.masjidPaisa)).append(',')
            sb.append(CurrencyMath.formatPlainDecimal(rec.qariPaisa)).append(',')
            sb.append(CurrencyMath.formatPlainDecimal(rec.sufiRafiqPaisa)).append(',')
            sb.append(CurrencyMath.formatPlainDecimal(rec.niamatPaisa)).append(',')
            sb.append(CurrencyMath.formatPlainDecimal(rec.computedTotalPaisa())).append('\n')
        }
        sb.append(csvEscape(eidName)).append(',')
        sb.append(csvEscape("GRAND TOTAL (${summary.totalPeople} people)")).append(',')
        sb.append(CurrencyMath.formatPlainDecimal(summary.masjidTotalPaisa)).append(',')
        sb.append(CurrencyMath.formatPlainDecimal(summary.qariTotalPaisa)).append(',')
        sb.append(CurrencyMath.formatPlainDecimal(summary.sufiRafiqTotalPaisa)).append(',')
        sb.append(CurrencyMath.formatPlainDecimal(summary.niamatTotalPaisa)).append(',')
        sb.append(CurrencyMath.formatPlainDecimal(summary.grandTotalPaisa)).append('\n')
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        // Prevent CSV formula injection while preserving plain names
        val safe = if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            "'$value"
        } else {
            value
        }
        return "\"${safe.replace("\"", "\"\"")}\""
    }

    fun writeTextToUri(context: Context, uri: Uri, content: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: error("Unable to open output stream")
    }

    fun readTextFromUri(context: Context, uri: Uri): Result<String> = runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
            val text = reader.readText()
            require(text.length <= 5_000_000) { "Backup file too large" }
            text
        } ?: error("Unable to open input stream")
    }

    /** Generates a styled multi-page A4 PDF Accounting Report using Android PdfDocument. */
    fun generatePdfBytes(
        context: Context,
        eidName: String,
        records: List<ContributionRecord>,
        summary: AccountingSummary,
        strings: AppStrings
    ): Result<File> = runCatching {
        val pageWidth = 595 // A4 at 72 dpi
        val pageHeight = 842
        val margin = 32f
        val contentWidth = pageWidth - margin * 2

        val deepGreen = Color.parseColor("#064E3B")
        val emerald = Color.parseColor("#168665")
        val gold = Color.parseColor("#F5B51B")
        val softMint = Color.parseColor("#EAF5EF")
        val darkText = Color.parseColor("#152820")
        val mutedText = Color.parseColor("#4F695E")
        val lineColor = Color.parseColor("#CDE5D8")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6F4EF")
            textSize = 11f
        }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 9.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val smallMuted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 8.5f
        }

        val doc = PdfDocument()
        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas

        fun drawFooter(c: Canvas, num: Int) {
            c.drawLine(margin, pageHeight - 36f, pageWidth - margin, pageHeight - 36f, strokePaint.apply {
                color = lineColor
                strokeWidth = 0.8f
            })
            c.drawText("Eid Fund Manager Pro  •  By Abu Baker Mughal", margin, pageHeight - 22f, smallMuted)
            val pageText = "Page $num"
            c.drawText(pageText, pageWidth - margin - smallMuted.measureText(pageText), pageHeight - 22f, smallMuted)
        }

        // Header banner
        fillPaint.color = deepGreen
        canvas.drawRoundRect(RectF(margin, 28f, pageWidth - margin, 112f), 14f, 14f, fillPaint)
        strokePaint.color = gold
        strokePaint.strokeWidth = 1.6f
        canvas.drawRoundRect(RectF(margin, 28f, pageWidth - margin, 112f), 14f, 14f, strokePaint)

        canvas.drawText("Eid Fund Manager Pro", margin + 18f, 56f, titlePaint)
        drawWrappedText(canvas, eidName, margin + 18f, 64f, contentWidth - 180f, Paint(subtitlePaint).apply {
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText("${strings.dateLabel}: ${currentDisplayDate()}", margin + 18f, 99f, goldPaint)

        // Grand Total Pill on top-right of banner
        val gtLabel = "GRAND TOTAL"
        val gtVal = CurrencyMath.formatPkr(summary.grandTotalPaisa)
        val gtValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(gtLabel, pageWidth - margin - 18f - smallMuted.measureText(gtLabel), 54f, subtitlePaint.apply {
            textSize = 8.5f
            textAlign = Paint.Align.RIGHT
            set(subtitlePaint)
        }.also { it.textAlign = Paint.Align.LEFT; it.textSize = 9f })
        canvas.drawText(gtVal, pageWidth - margin - 18f - gtValPaint.measureText(gtVal), 76f, gtValPaint)
        val pplText = "${summary.totalPeople} Contributors"
        canvas.drawText(pplText, pageWidth - margin - 18f - subtitlePaint.measureText(pplText), 96f, subtitlePaint)

        // Category Summary Cards (2x2 grid)
        var y = 128f
        val gap = 10f
        val cardW = (contentWidth - gap) / 2f
        val cardH = 54f
        val catMeta = listOf(
            Triple("Masjid / مسجد", summary.masjidTotalPaisa, "#064E3B"),
            Triple("Qari Sahib / قاری صاحب", summary.qariTotalPaisa, "#0F766E"),
            Triple("Sufi Rafiq / صوفی رفیق", summary.sufiRafiqTotalPaisa, "#B45309"),
            Triple("Niamat (Doga) / نیامت", summary.niamatTotalPaisa, "#15803D")
        )
        catMeta.forEachIndexed { idx, (label, amount, hex) ->
            val col = idx % 2
            val row = idx / 2
            val left = margin + col * (cardW + gap)
            val top = y + row * (cardH + gap)
            val accent = Color.parseColor(hex)

            fillPaint.color = softMint
            canvas.drawRoundRect(RectF(left, top, left + cardW, top + cardH), 10f, 10f, fillPaint)
            fillPaint.color = accent
            canvas.drawRoundRect(RectF(left, top, left + 5f, top + cardH), 4f, 4f, fillPaint)

            canvas.drawText(label, left + 14f, top + 18f, boldPaint.apply { textSize = 10f })
            val amtText = CurrencyMath.formatPkr(amount)
            canvas.drawText(amtText, left + 14f, top + 36f, Paint(boldPaint).apply {
                color = accent
                textSize = 13f
            })
            val pct = CurrencyMath.formatPercent(CurrencyMath.percentage(amount, summary.grandTotalPaisa))
            val pctPaint = Paint(smallMuted).apply { color = accent; textSize = 9.5f; typeface = Typeface.DEFAULT_BOLD }
            canvas.drawText(pct, left + cardW - 12f - pctPaint.measureText(pct), top + 36f, pctPaint)

            // Progress bar
            val barLeft = left + 14f
            val barRight = left + cardW - 12f
            val barTop = top + 43f
            fillPaint.color = Color.parseColor("#D5E9DE")
            canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barTop + 5f), 3f, 3f, fillPaint)
            val ratio = if (summary.grandTotalPaisa > 0L) (amount.toFloat() / summary.grandTotalPaisa.toFloat()).coerceIn(0f, 1f) else 0f
            if (ratio > 0f) {
                fillPaint.color = accent
                canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + (barRight - barLeft) * ratio, barTop + 5f), 3f, 3f, fillPaint)
            }
        }

        y += (cardH + gap) * 2 + 12f

        // Table Header helper
        val colX = floatArrayOf(margin + 6f, margin + 166f, margin + 244f, margin + 322f, margin + 400f, margin + 474f)
        fun drawTableHeader(c: Canvas, topY: Float) {
            fillPaint.color = emerald
            c.drawRoundRect(RectF(margin, topY, pageWidth - margin, topY + 24f), 6f, 6f, fillPaint)
            val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText("#  Name", colX[0], topY + 15.5f, hp)
            c.drawText("Masjid", colX[1], topY + 15.5f, hp)
            c.drawText("Qari Sahib", colX[2], topY + 15.5f, hp)
            c.drawText("Sufi Rafiq", colX[3], topY + 15.5f, hp)
            c.drawText("Niamat", colX[4], topY + 15.5f, hp)
            c.drawText("Total", colX[5], topY + 15.5f, hp)
        }

        drawTableHeader(canvas, y)
        y += 28f

        records.forEachIndexed { idx, rec ->
            if (y > pageHeight - 62f) {
                drawFooter(canvas, pageNumber)
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 36f
                drawTableHeader(canvas, y)
                y += 28f
            }

            if (idx % 2 == 1) {
                fillPaint.color = Color.parseColor("#F5FAF7")
                canvas.drawRect(margin, y - 3f, pageWidth - margin, y + 17f, fillPaint)
            }

            val nameTruncated = if (rec.personName.length > 26) rec.personName.take(25) + "…" else rec.personName
            canvas.drawText("${idx + 1}. $nameTruncated", colX[0], y + 10.5f, textPaint)
            canvas.drawText(CurrencyMath.formatPlainDecimal(rec.masjidPaisa), colX[1], y + 10.5f, textPaint)
            canvas.drawText(CurrencyMath.formatPlainDecimal(rec.qariPaisa), colX[2], y + 10.5f, textPaint)
            canvas.drawText(CurrencyMath.formatPlainDecimal(rec.sufiRafiqPaisa), colX[3], y + 10.5f, textPaint)
            canvas.drawText(CurrencyMath.formatPlainDecimal(rec.niamatPaisa), colX[4], y + 10.5f, textPaint)
            canvas.drawText(CurrencyMath.formatPlainDecimal(rec.computedTotalPaisa()), colX[5], y + 10.5f, boldPaint.apply {
                textSize = 9f
                color = deepGreen
            })
            y += 20f
        }

        // Totals Row
        if (y > pageHeight - 64f) {
            drawFooter(canvas, pageNumber)
            doc.finishPage(page)
            pageNumber++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            y = 40f
        }
        fillPaint.color = softMint
        canvas.drawRoundRect(RectF(margin, y + 2f, pageWidth - margin, y + 28f), 6f, 6f, fillPaint)
        strokePaint.color = gold
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(RectF(margin, y + 2f, pageWidth - margin, y + 28f), 6f, 6f, strokePaint)
        val tp = Paint(boldPaint).apply { color = deepGreen; textSize = 9f }
        canvas.drawText("TOTAL (${summary.totalPeople})", colX[0], y + 18f, tp)
        canvas.drawText(CurrencyMath.formatPlainDecimal(summary.masjidTotalPaisa), colX[1], y + 18f, tp)
        canvas.drawText(CurrencyMath.formatPlainDecimal(summary.qariTotalPaisa), colX[2], y + 18f, tp)
        canvas.drawText(CurrencyMath.formatPlainDecimal(summary.sufiRafiqTotalPaisa), colX[3], y + 18f, tp)
        canvas.drawText(CurrencyMath.formatPlainDecimal(summary.niamatTotalPaisa), colX[4], y + 18f, tp)
        canvas.drawText(CurrencyMath.formatPkr(summary.grandTotalPaisa), colX[5] - 12f, y + 18f, tp)

        drawFooter(canvas, pageNumber)
        doc.finishPage(page)

        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeFileName = eidName.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "eid_report" }
        val outFile = File(exportsDir, "${safeFileName}_report.pdf")
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()
        outFile
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        paint: Paint
    ) {
        val tp = TextPaint(paint)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.toInt().coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(1)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun copyFileToUri(context: Context, sourceFile: File, destUri: Uri): Result<Unit> = runCatching {
        sourceFile.inputStream().use { input ->
            context.contentResolver.openOutputStream(destUri)?.use { output ->
                input.copyTo(output)
                output.flush()
            } ?: error("Unable to write to selected destination")
        }
    }

    /**
     * Shares PDF via WhatsApp directly if installed; falls back to Android Share Sheet.
     * Returns true if opened WhatsApp directly, false if fell back to generic chooser.
     */
    fun sharePdfViaWhatsApp(
        context: Context,
        pdfFile: File,
        eidName: String,
        summary: AccountingSummary
    ): Boolean {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val caption = buildString {
            append("*Eid Fund Manager Pro*\n")
            append("$eidName\n")
            append("Masjid: ${CurrencyMath.formatPkr(summary.masjidTotalPaisa)}\n")
            append("Qari Sahib: ${CurrencyMath.formatPkr(summary.qariTotalPaisa)}\n")
            append("Sufi Rafiq: ${CurrencyMath.formatPkr(summary.sufiRafiqTotalPaisa)}\n")
            append("Niamat (Doga): ${CurrencyMath.formatPkr(summary.niamatTotalPaisa)}\n")
            append("*Grand Total: ${CurrencyMath.formatPkr(summary.grandTotalPaisa)}*\n")
            append("Contributors: ${summary.totalPeople}\n")
            append("By 👑Abu Baker Mughal🥰")
        }

        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(whatsappIntent)
            true
        } catch (_: ActivityNotFoundException) {
            val businessIntent = Intent(whatsappIntent).apply { setPackage("com.whatsapp.w4b") }
            try {
                context.startActivity(businessIntent)
                true
            } catch (_: ActivityNotFoundException) {
                val chooser = Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, caption)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    },
                    eidName
                )
                context.startActivity(chooser)
                false
            }
        }
    }

    fun categoryFileSlug(category: FundCategory): String = category.name.lowercase(Locale.US)
}
