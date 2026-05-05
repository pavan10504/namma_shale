package com.example.namma_shale.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfReportGenerator {

    fun generatePdfReport(
        context: Context,
        schoolName: String,
        teacherName: String,
        assets: List<AssetEntity>,
        repairs: List<RepairRequestEntity>
    ): File? {
        val pdfDocument = PdfDocument()
        
        // Define colors
        val primaryColor = Color.rgb(26, 35, 126) // Deep Indigo
        val accentColor = Color.rgb(0, 137, 123)  // Emerald
        val greyColor = Color.rgb(100, 100, 100)
        
        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 24f
            color = primaryColor
        }
        val subTitlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.BLACK
        }
        val headerPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 12f
            color = Color.WHITE
        }
        val bodyPaint = Paint().apply {
            typeface = Typeface.DEFAULT
            textSize = 10f
            color = Color.BLACK
        }
        val labelPaint = Paint().apply {
            typeface = Typeface.DEFAULT
            textSize = 10f
            color = greyColor
        }

        // Page 1: Executive Summary
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas: Canvas = page.canvas

        var y = 60f
        canvas.drawText("NAMMA SHALE", 50f, y, titlePaint)
        y += 10f
        val linePaint = Paint().apply { color = primaryColor; strokeWidth = 2f }
        canvas.drawLine(50f, y, 150f, y, linePaint)
        
        y += 40f
        canvas.drawText("Inventory Status Report", 50f, y, subTitlePaint)
        
        y += 30f
        canvas.drawText("School Name:", 50f, y, labelPaint)
        canvas.drawText(schoolName, 150f, y, bodyPaint)
        y += 20f
        canvas.drawText("Auditor:", 50f, y, labelPaint)
        canvas.drawText(teacherName, 150f, y, bodyPaint)
        y += 20f
        canvas.drawText("Generated On:", 50f, y, labelPaint)
        canvas.drawText(SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()).format(Date()), 150f, y, bodyPaint)

        y += 50f
        canvas.drawRect(50f, y, 545f, y + 40f, Paint().apply { color = Color.rgb(240, 240, 240) })
        canvas.drawText("OVERVIEW SUMMARY", 60f, y + 25f, subTitlePaint)
        y += 60f
        
        val working = assets.count { it.currentCondition == "WORKING" }
        val repair = assets.count { it.currentCondition == "NEEDS_REPAIR" }
        val broken = assets.count { it.currentCondition == "BROKEN" }
        
        canvas.drawText("Total Registered Assets:", 60f, y, bodyPaint)
        canvas.drawText(assets.size.toString(), 250f, y, subTitlePaint)
        y += 25f
        canvas.drawText("Functional Units:", 60f, y, bodyPaint)
        canvas.drawText(working.toString(), 250f, y, bodyPaint.apply { color = Color.rgb(46, 125, 50) })
        y += 25f
        canvas.drawText("Maintenance Needed:", 60f, y, bodyPaint)
        canvas.drawText(repair.toString(), 250f, y, bodyPaint.apply { color = Color.rgb(245, 127, 23) })
        y += 25f
        canvas.drawText("Broken/Lost:", 60f, y, bodyPaint)
        canvas.drawText(broken.toString(), 250f, y, bodyPaint.apply { color = Color.rgb(183, 28, 28) })
        
        bodyPaint.color = Color.BLACK // Reset

        y += 50f
        canvas.drawText("PENDING REPAIR REQUESTS", 50f, y, subTitlePaint)
        y += 20f
        
        // Table Header
        canvas.drawRect(50f, y, 545f, y + 20f, Paint().apply { color = primaryColor })
        canvas.drawText("Asset Name", 60f, y + 14f, headerPaint)
        canvas.drawText("Priority", 350f, y + 14f, headerPaint)
        canvas.drawText("Status", 450f, y + 14f, headerPaint)
        y += 35f
        
        repairs.filter { it.status != "REPAIRED" }.take(15).forEach { repair ->
            val name = assets.find { it.id == repair.assetId }?.name ?: "Unknown"
            canvas.drawText(name, 60f, y, bodyPaint)
            canvas.drawText(repair.priority, 350f, y, bodyPaint)
            canvas.drawText(repair.status, 450f, y, bodyPaint)
            y += 20f
            canvas.drawLine(50f, y - 5f, 545f, y - 5f, Paint().apply { color = Color.LTGRAY; strokeWidth = 0.5f })
        }

        pdfDocument.finishPage(page)

        // Page 2: Full Asset List
        pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
        page = pdfDocument.startPage(pageInfo)
        canvas = page.canvas
        y = 50f
        
        canvas.drawText("COMPLETE ASSET INVENTORY", 50f, y, subTitlePaint)
        y += 20f
        canvas.drawRect(50f, y, 545f, y + 20f, Paint().apply { color = accentColor })
        canvas.drawText("Item Name", 60f, y + 14f, headerPaint)
        canvas.drawText("Category", 300f, y + 14f, headerPaint)
        canvas.drawText("Condition", 450f, y + 14f, headerPaint)
        y += 35f
        
        assets.forEach { asset ->
            if (y > 780) {
                pdfDocument.finishPage(page)
                pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                y = 50f
                canvas.drawRect(50f, y, 545f, y + 20f, Paint().apply { color = accentColor })
                canvas.drawText("Item Name", 60f, y + 14f, headerPaint)
                canvas.drawText("Category", 300f, y + 14f, headerPaint)
                canvas.drawText("Condition", 450f, y + 14f, headerPaint)
                y += 35f
            }
            canvas.drawText(asset.name, 60f, y, bodyPaint)
            canvas.drawText(asset.category, 300f, y, bodyPaint)
            canvas.drawText(asset.currentCondition, 450f, y, bodyPaint)
            y += 20f
        }

        pdfDocument.finishPage(page)

        // Save to file
        val file = File(context.cacheDir, "Namma_Shale_Report_${System.currentTimeMillis()}.pdf")
        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            pdfDocument.close()
            null
        }
    }
}
