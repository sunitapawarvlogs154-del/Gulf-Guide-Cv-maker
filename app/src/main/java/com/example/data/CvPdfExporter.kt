package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import com.example.model.WorkerCv
import java.io.File
import java.io.FileOutputStream

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object CvPdfExporter {

    private const val PAGE_WIDTH = 595 // A4 in points
    private const val PAGE_HEIGHT = 842

    fun generateCvPdfFile(context: Context, cv: WorkerCv): File {
        val exportDir = File(context.cacheDir, "cv_exports").apply { mkdirs() }
        val safeName = cv.fullName.ifBlank { "gulf_cv" }
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .ifBlank { "gulf_cv" }
            .take(32)
        val outFile = File(exportDir, "${safeName}_CV.pdf")

        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawCvPage(page.canvas, cv)
            document.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
        } finally {
            document.close()
        }
        return outFile
    }

    fun shareCvPdf(context: Context, cv: WorkerCv): Result<Unit> = runCatching {
        val pdfFile = generateCvPdfFile(context, cv)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${cv.fullName.ifBlank { "Candidate" }} - ${cv.jobRole.ifBlank { "Gulf" }} CV")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Gulf CV PDF").apply {
            if (context.findActivity() == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        (context.findActivity() ?: context).startActivity(chooser)
    }

    fun printOrSaveCvPdf(context: Context, cv: WorkerCv): Result<Unit> = runCatching {
        val activity = context.findActivity()
            ?: throw IllegalStateException("Printing requires an active screen.")
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: throw IllegalStateException("Print service is unavailable on this device.")
        val pdfFile = generateCvPdfFile(activity, cv)
        val jobName = "${cv.fullName.ifBlank { "Candidate" }}_Gulf_CV"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        pdfFile.inputStream().use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            },
            PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
        )
    }

    private fun drawCvPage(canvas: Canvas, cv: WorkerCv) {
        val margin = 42f
        val contentWidth = (PAGE_WIDTH - margin * 2).toInt()

        val navyPaint = Paint().apply { color = Color.parseColor("#0F2942") }
        val accentPaint = Paint().apply { color = Color.parseColor("#0D9488") }
        val lightBoxPaint = Paint().apply { color = Color.parseColor("#F1F5F9") }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1.5f
        }

        val namePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val rolePaint = TextPaint().apply {
            color = Color.parseColor("#CFE6FF")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val contactPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 11f
            isAntiAlias = true
        }

        val fullNameText = cv.fullName.ifBlank { "Candidate Name" }.uppercase()
        val nameLayout = StaticLayout.Builder.obtain(fullNameText, 0, fullNameText.length, namePaint, contentWidth)
            .setMaxLines(2)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()

        val roleText = cv.jobRole.ifBlank { "Skilled Gulf Applicant" }
        val roleLayout = StaticLayout.Builder.obtain(roleText, 0, roleText.length, rolePaint, contentWidth)
            .setMaxLines(1)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()

        val contactLine = buildString {
            append("Phone/WhatsApp: ${cv.phone.ifBlank { "N/A" }}")
            if (cv.email.isNotBlank()) append("   |   Email: ${cv.email}")
        }
        val contactLayout = StaticLayout.Builder.obtain(contactLine, 0, contactLine.length, contactPaint, contentWidth)
            .setMaxLines(2)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()

        val passportLine = "Passport Status: ${if (cv.passportReady) "Valid Passport Ready" else "In Process"}   |   Target: ${cv.preferredCountry.ifBlank { "GCC Countries" }}"
        val passportLayout = StaticLayout.Builder.obtain(passportLine, 0, passportLine.length, contactPaint, contentWidth)
            .setMaxLines(1)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()

        val headerHeight = 32f + nameLayout.height + 6f + roleLayout.height + 12f + contactLayout.height + 4f + passportLayout.height + 22f

        // Top Navy Header Banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight, navyPaint)
        canvas.drawRect(0f, headerHeight - 5f, PAGE_WIDTH.toFloat(), headerHeight, accentPaint)

        var headerY = 28f
        canvas.save()
        canvas.translate(margin, headerY)
        nameLayout.draw(canvas)
        canvas.restore()
        headerY += nameLayout.height + 6f

        canvas.save()
        canvas.translate(margin, headerY)
        roleLayout.draw(canvas)
        canvas.restore()
        headerY += roleLayout.height + 12f

        canvas.save()
        canvas.translate(margin, headerY)
        contactLayout.draw(canvas)
        canvas.restore()
        headerY += contactLayout.height + 4f

        canvas.save()
        canvas.translate(margin, headerY)
        passportLayout.draw(canvas)
        canvas.restore()

        var y = headerHeight + 28f
        val maxBodyY = PAGE_HEIGHT - 56f

        val sectionPaint = TextPaint().apply {
            color = Color.parseColor("#0F2942")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            isAntiAlias = true
        }
        val labelPaint = TextPaint().apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }

        fun drawWrappedSection(title: String, text: String) {
            if (text.isBlank() || y > maxBodyY - 40f) return
            canvas.drawText(title, margin, y, sectionPaint)
            y += 8f
            canvas.drawLine(margin, y, PAGE_WIDTH - margin, y, dividerPaint)
            y += 14f
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.15f)
                .build()
            if (y + layout.height <= maxBodyY) {
                canvas.save()
                canvas.translate(margin, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 20f
            } else {
                val availableLines = ((maxBodyY - y) / 18f).toInt().coerceAtLeast(1)
                val trimmedLayout = StaticLayout.Builder.obtain(text, 0, text.length, bodyPaint, contentWidth)
                    .setMaxLines(availableLines)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .build()
                canvas.save()
                canvas.translate(margin, y)
                trimmedLayout.draw(canvas)
                canvas.restore()
                y += trimmedLayout.height + 16f
            }
        }

        // Career Summary
        val summaryText = cv.summary.ifBlank {
            "Dedicated and safety-conscious ${cv.jobRole.ifBlank { "worker" }} with ${cv.experienceYears.ifBlank { "proven" }} experience, ready to work in ${cv.preferredCountry.ifBlank { "the Gulf region" }}."
        }
        drawWrappedSection("CAREER SUMMARY", summaryText)

        // Key Highlights Box
        if (y + 104f <= maxBodyY) {
            canvas.drawRoundRect(margin, y, PAGE_WIDTH - margin, y + 96f, 10f, 10f, lightBoxPaint)
            val colWidth = (contentWidth / 2 - 20).coerceAtLeast(120)
            val col1X = margin + 16f
            val col2X = margin + contentWidth / 2f + 10f

            fun drawEllipsizedValue(value: String, x: Float, yPos: Float) {
                val ellipsized = TextUtils.ellipsize(value, bodyPaint, colWidth.toFloat(), TextUtils.TruncateAt.END).toString()
                canvas.drawText(ellipsized, x, yPos, bodyPaint)
            }

            canvas.drawText("EXPERIENCE", col1X, y + 24f, labelPaint)
            drawEllipsizedValue(cv.experienceYears.ifBlank { "Fresher / Skilled" }, col1X, y + 40f)
            canvas.drawText("EDUCATION / TRADE CERT", col2X, y + 24f, labelPaint)
            drawEllipsizedValue(cv.education.ifBlank { "High School / Trade" }, col2X, y + 40f)

            canvas.drawText("LANGUAGES KNOWN", col1X, y + 66f, labelPaint)
            drawEllipsizedValue(cv.languagesSpoken.ifBlank { "Hindi, Basic English" }, col1X, y + 82f)
            canvas.drawText("PASSPORT AVAILABILITY", col2X, y + 66f, labelPaint)
            drawEllipsizedValue(if (cv.passportReady) "Available & Ready" else "Applying Soon", col2X, y + 82f)
            y += 120f
        }

        // Skills & Competencies
        drawWrappedSection("KEY TRADE SKILLS & SAFETY", cv.skills.ifBlank { "Equipment handling, workplace PPE safety, teamwork, discipline" })

        // Declaration
        drawWrappedSection(
            "DECLARATION",
            "I hereby declare that the information provided above is true and accurate to the best of my knowledge."
        )

        // Footer
        val footerPaint = TextPaint().apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
            isAntiAlias = true
        }
        canvas.drawText("Generated with ZERO TO GULF – JOB SUCCESS", margin, PAGE_HEIGHT - 28f, footerPaint)
    }
}
