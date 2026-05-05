package com.example.namma_shale.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ReportGenerator {

    fun generateTextReport(
        schoolName: String,
        teacherName: String,
        assets: List<AssetEntity>,
        repairRequests: List<RepairRequestEntity>
    ): String {
        val date = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val working = assets.count { it.currentCondition == "WORKING" }
        val repair = assets.count { it.currentCondition == "NEEDS_REPAIR" }
        val broken = assets.count { it.currentCondition == "BROKEN" }

        val sb = StringBuilder()
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("       NAMMA SHAALE INVENTORY REPORT        \n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n")
        
        sb.append("🏫 SCHOOL: $schoolName\n")
        sb.append("📅 DATE  : $date\n")
        sb.append("👤 SIGNED: $teacherName\n\n")

        sb.append("📊 INVENTORY SUMMARY\n")
        sb.append("────────────────────────────────────────────\n")
        sb.append("📦 Total Registered Assets : ${assets.size}\n")
        sb.append("✅ Fully Functional        : $working\n")
        sb.append("⚠️ Maintenance Required    : $repair\n")
        sb.append("❌ Non-Functional/Lost     : $broken\n\n")

        if (repairRequests.any { it.status != "REPAIRED" }) {
            sb.append("🛠️ PENDING REPAIR REQUESTS (SDMC)\n")
            sb.append("────────────────────────────────────────────\n")
            repairRequests.filter { it.status != "REPAIRED" }.forEach { req ->
                val asset = assets.find { it.id == req.assetId }
                val priorityIcon = when (req.priority) {
                    "HIGH" -> "🔴"
                    "MEDIUM" -> "🟡"
                    else -> "⚪"
                }
                sb.append("$priorityIcon ${asset?.name ?: "Unknown"}\n")
                sb.append("   S/N: ${asset?.serialNumber ?: "N/A"}\n")
                sb.append("   Status: ${req.status}\n\n")
            }
        }

        sb.append("📜 ASSET LIST HIGHLIGHTS\n")
        sb.append("────────────────────────────────────────────\n")
        assets.take(15).forEach { asset ->
            val statusIcon = when (asset.currentCondition) {
                "WORKING" -> "ok"
                "NEEDS_REPAIR" -> "!!"
                else -> "xx"
            }
            sb.append("[$statusIcon] ${asset.name} (${asset.category})\n")
        }
        if (assets.size > 15) {
            sb.append("... and ${assets.size - 15} more items.\n")
        }

        sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Generated via Namma Shaale Inventory App\n")
        sb.append("Education Department, Karnataka\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")

        return sb.toString()
    }

    fun generateCsvFile(context: Context, assets: List<AssetEntity>): Uri? {
        val fileName = "Inventory_Report_${System.currentTimeMillis()}.csv"
        val file = File(context.getExternalFilesDir("Reports"), fileName)
        
        try {
            file.bufferedWriter().use { out ->
                out.write("ID,Name,Category,SerialNumber,Condition,Source,PurchaseDate\n")
                assets.forEach { asset ->
                    out.write("${asset.id},${asset.name},${asset.category},${asset.serialNumber},${asset.currentCondition},${asset.source},${asset.purchaseDate}\n")
                }
            }
            return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun saveTextFile(context: Context, reportText: String): Uri? {
        val fileName = "Summary_Report_${System.currentTimeMillis()}.txt"
        val file = File(context.getExternalFilesDir("Reports"), fileName)
        
        try {
            file.writeText(reportText)
            return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
