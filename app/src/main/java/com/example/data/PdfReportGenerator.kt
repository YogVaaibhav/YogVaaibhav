package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.engine.FullYogVaaibhavReport
import com.example.engine.VedicAstrologyEngine
import com.example.model.ProductOrder
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfReportGenerator {

    fun generatePersonalReportPdf(
        context: Context,
        report: FullYogVaaibhavReport
    ): Result<File> = runCatching {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        val headerBg = Paint().apply { color = Color.rgb(20, 16, 38) }
        val goldPaint = Paint().apply {
            color = Color.rgb(184, 129, 28)
            strokeWidth = 2f
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(235, 200, 120)
            textSize = 11f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(33, 26, 66)
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(34, 30, 44)
            textSize = 10.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(100, 95, 112)
            textSize = 9f
            isAntiAlias = true
        }

        val logoBitmap: Bitmap? = BitmapFactory.decodeResource(context.resources, R.drawable.img_yogvaaibhav_logo)

        // PAGE 1: Vedic Astrology & Numerology
        val page1 = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val c1 = page1.canvas
        c1.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerBg)
        val p1TextX = if (logoBitmap != null) {
            c1.drawBitmap(logoBitmap, null, Rect(36, 18, 86, 68), null)
            98f
        } else 36f
        c1.drawText("YOGVAAIBHAV", p1TextX, 42f, titlePaint)
        c1.drawText("Small Corrections Big Transformation  |  Personal Guidance Dossier", p1TextX, 62f, subtitlePaint)
        c1.drawLine(36f, 80f, pageWidth - 36f, 80f, goldPaint)

        var y = 124f
        c1.drawText("Customer Birth Profile", 36f, y, sectionPaint)
        y += 18f
        c1.drawText("Name: ${report.fullName}", 36f, y, bodyPaint); y += 15f
        c1.drawText("DOB: ${report.birthDate}   |   Time: ${report.birthTime}   |   City: ${report.birthCity}", 36f, y, bodyPaint); y += 15f
        c1.drawText(
            "Coordinates: %.4f°N, %.4f°E   |   Timezone: %s (%s)".format(
                report.latitude, report.longitude, report.timezoneId, report.utcOffsetFormatted
            ), 36f, y, mutedPaint
        )
        y += 26f

        c1.drawText("A. Vedic Astrology Summary (${report.vedic.ayanamsaName})", 36f, y, sectionPaint)
        y += 18f
        c1.drawText(
            "Lagna: ${report.vedic.lagnaRashi.sanskritName} (${VedicAstrologyEngine.formatDegree(report.vedic.lagnaDegree)})   |   Rashi: ${report.vedic.moonRashi.sanskritName}   |   Nakshatra: ${report.vedic.moonNakshatra} Pada ${report.vedic.moonNakshatraPada}",
            36f, y, bodyPaint
        )
        y += 16f
        c1.drawText(
            "Active Mahadasha: ${report.vedic.currentMahadasha.planet} (${report.vedic.currentMahadasha.startYear} - ${report.vedic.currentMahadasha.endYear})",
            36f, y, bodyPaint
        )
        y += 20f
        report.vedic.planets.forEach { p ->
            val line = "${p.name.padEnd(9)} | ${p.rashi.sanskritName.padEnd(11)} ${VedicAstrologyEngine.formatDegree(p.degreeInSign)} | House ${p.houseNumber.toString().padStart(2)} | ${p.nakshatra} (P${p.pada}) | ${p.dignity}"
            c1.drawText(line, 36f, y, bodyPaint)
            y += 14f
        }

        y += 18f
        c1.drawText("B. Numerology & Lo Shu Matrix (${report.numerology.systemUsed})", 36f, y, sectionPaint)
        y += 18f
        c1.drawText(
            "Birth No: ${report.numerology.birthNumber}   |   Destiny No: ${report.numerology.destinyNumber}   |   Name No: ${report.numerology.nameNumber} (Compound ${report.numerology.nameCompoundTotal})",
            36f, y, bodyPaint
        )
        y += 16f
        c1.drawText(
            "Missing Numbers: ${report.numerology.missingNumbers.joinToString(", ").ifEmpty { "None" }}   |   Kua: ${report.numerology.kuaNumber}",
            36f, y, bodyPaint
        )
        y += 16f
        y = drawWrappedText(c1, report.numerology.personalNumberSummary, 36f, y, pageWidth - 72f, bodyPaint)
        y += 10f
        y = drawWrappedText(c1, report.numerology.nameHarmonyNote, 36f, y, pageWidth - 72f, bodyPaint)

        c1.drawText("Page 1 of 2  |  YogVaaibhav Automatic Guidance Report", 36f, pageHeight - 28f, mutedPaint)
        doc.finishPage(page1)

        // PAGE 2: DNA Vastu, Career Guidance & Product Recommendations
        val page2 = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create())
        val c2 = page2.canvas
        c2.drawRect(0f, 0f, pageWidth.toFloat(), 62f, headerBg)
        val p2TextX = if (logoBitmap != null) {
            c2.drawBitmap(logoBitmap, null, Rect(36, 12, 74, 50), null)
            84f
        } else 36f
        c2.drawText("DNA Vastu, Career & Corrective Guidance", p2TextX, 38f, titlePaint)

        var y2 = 92f
        c2.drawText("C. DNA Vastu Profile: ${report.dnaVastu.archetypeTitle}", 36f, y2, sectionPaint)
        y2 += 18f
        c2.drawText("Favorable Direction: ${report.dnaVastu.favorableDirection}", 36f, y2, bodyPaint); y2 += 15f
        c2.drawText("Favorable Colors: ${report.dnaVastu.favorableColors.joinToString(", ")}", 36f, y2, bodyPaint); y2 += 16f
        y2 = drawWrappedText(c2, report.dnaVastu.personalGuidance, 36f, y2, pageWidth - 72f, bodyPaint)
        y2 += 10f
        report.dnaVastu.correctiveActions.take(4).forEach { action ->
            y2 = drawWrappedText(c2, "• $action", 42f, y2, pageWidth - 78f, bodyPaint)
        }

        y2 += 16f
        c2.drawText("D. Career & Business Guidance", 36f, y2, sectionPaint)
        y2 += 18f
        c2.drawText(
            "Primary Path: ${report.career.primaryPathLabel}   |   Job: ${report.career.jobSuitabilityPercent}%  |  Business: ${report.career.businessSuitabilityPercent}%  |  Self-Employment: ${report.career.selfEmploymentPercent}%",
            36f, y2, bodyPaint
        )
        y2 += 16f
        c2.drawText("Suggested Sectors: ${report.career.suggestedBusinessSectors.joinToString(", ")}", 36f, y2, bodyPaint)
        y2 += 16f
        y2 = drawWrappedText(c2, report.career.practicalGuidance, 36f, y2, pageWidth - 72f, bodyPaint)

        y2 += 16f
        c2.drawText("E. Personalized YogVaaibhav Product Recommendations", 36f, y2, sectionPaint)
        y2 += 18f
        report.recommendedProducts.forEach { rec ->
            y2 = drawWrappedText(c2, "• ${rec.productCode.replace('_', ' ')} (${rec.priorityLabel}): ${rec.personalizedReason}", 42f, y2, pageWidth - 78f, bodyPaint)
        }

        y2 += 18f
        c2.drawLine(36f, y2, pageWidth - 36f, y2, goldPaint)
        y2 += 14f
        drawWrappedText(
            c2,
            "Methodology Disclosure: Astrology, numerology and DNA Vastu interpretations are presented strictly as YogVaaibhav's defined traditional guidance methodologies without claiming scientifically proven genetic or medical outcomes.",
            36f, y2, pageWidth - 72f, mutedPaint
        )
        c2.drawText("Page 2 of 2  |  YogVaaibhav Consultancy", 36f, pageHeight - 28f, mutedPaint)
        doc.finishPage(page2)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = report.fullName.replace(Regex("[^a-zA-Z0-9]+"), "_").take(24).ifBlank { "Seeker" }
        val file = File(dir, "YogVaaibhav_Report_${safeName}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }

    fun generateInvoicePdf(context: Context, order: ProductOrder): Result<File> = runCatching {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val headerBg = Paint().apply { color = Color.rgb(20, 16, 38) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply { color = Color.rgb(30, 26, 40); textSize = 11f; isAntiAlias = true }
        val boldPaint = Paint().apply {
            color = Color.rgb(30, 26, 40)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val logoBitmap: Bitmap? = BitmapFactory.decodeResource(context.resources, R.drawable.img_yogvaaibhav_logo)
        canvas.drawRect(0f, 0f, 595f, 84f, headerBg)
        val invTextX = if (logoBitmap != null) {
            canvas.drawBitmap(logoBitmap, null, Rect(36, 17, 86, 67), null)
            98f
        } else 36f
        canvas.drawText("YOGVAAIBHAV  —  TAX INVOICE", invTextX, 48f, titlePaint)

        val inr = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        var y = 120f
        canvas.drawText("Invoice Number: ${order.invoiceNumber}", 36f, y, boldPaint); y += 18f
        canvas.drawText("Payment Reference: ${order.paymentReference} (${order.paymentMethod})", 36f, y, bodyPaint); y += 18f
        canvas.drawText("Order Status: ${order.status}", 36f, y, bodyPaint); y += 26f
        canvas.drawText("Billed To: ${order.customerName} (${order.customerMobile})", 36f, y, boldPaint); y += 18f
        y = drawWrappedText(canvas, "Delivery Address: ${order.shippingAddress}", 36f, y, 520f, bodyPaint)
        y += 20f
        canvas.drawText("Items Ordered (${order.itemCount}):", 36f, y, boldPaint); y += 18f
        y = drawWrappedText(canvas, order.itemsSummary, 36f, y, 520f, bodyPaint)
        y += 24f
        canvas.drawText("Subtotal: ${inr.format(order.subtotalInr)}", 36f, y, bodyPaint); y += 18f
        canvas.drawText("GST (Included / Applicable): ${inr.format(order.gstInr)}", 36f, y, bodyPaint); y += 20f
        canvas.drawText("Total Paid (INR): ${inr.format(order.totalInr)}", 36f, y, boldPaint)

        doc.finishPage(page)
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "YogVaaibhav_Invoice_${order.invoiceNumber}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }

    fun sharePdf(context: Context, file: File, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        val line = StringBuilder()
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint)
                y += 14f
                line.clear()
                line.append(word)
            } else {
                if (line.isNotEmpty()) line.append(" ")
                line.append(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += 15f
        }
        return y
    }
}
