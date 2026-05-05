package com.example.namma_shale.utils

import com.example.namma_shale.data.local.dao.AssetDao
import com.example.namma_shale.data.local.dao.HealthCheckDao
import com.example.namma_shale.data.local.dao.IssueLogDao
import com.example.namma_shale.data.local.dao.RepairRequestDao
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import com.example.namma_shale.domain.model.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val assetDao: AssetDao,
    private val healthCheckDao: HealthCheckDao,
    private val issueLogDao: IssueLogDao,
    private val repairRequestDao: RepairRequestDao
) {
    suspend fun seedIfEmpty() {
        if (assetDao.getAssetCount().first() > 0) return

        val assets = listOf(
            AssetEntity(name = "Science Lab Microscope", category = Category.LAB.name, serialNumber = "LAB-MIC-001", source = Source.GOVERNMENT.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "HP Learning Tablet", category = Category.TECHNOLOGY.name, serialNumber = "TAB-HP-552", source = Source.GOVERNMENT.name, currentCondition = Condition.NEEDS_REPAIR.name),
            AssetEntity(name = "Football Kit (Set of 10)", category = Category.SPORTS.name, serialNumber = "SPT-FB-01", source = Source.SDMC.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Projector Screen", category = Category.TECHNOLOGY.name, serialNumber = "PROJ-SCR-12", source = Source.DONATION.name, currentCondition = Condition.BROKEN.name),
            AssetEntity(name = "Wooden Teacher Table", category = Category.FURNITURE.name, serialNumber = "FUR-TBL-04", source = Source.SCHOOL_FUND.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Chemical Balance", category = Category.LAB.name, serialNumber = "LAB-BAL-88", source = Source.GOVERNMENT.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Cricket Bat (SS Custom)", category = Category.SPORTS.name, serialNumber = "SPT-CRI-02", source = Source.DONATION.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Desktop PC - Dell", category = Category.TECHNOLOGY.name, serialNumber = "PC-DELL-991", source = Source.GOVERNMENT.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Student Bench (Dual)", category = Category.FURNITURE.name, serialNumber = "FUR-BNCH-44", source = Source.SCHOOL_FUND.name, currentCondition = Condition.NEEDS_REPAIR.name),
            AssetEntity(name = "Skeleton Model", category = Category.LAB.name, serialNumber = "LAB-SKL-01", source = Source.GOVERNMENT.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "First Aid Kit", category = Category.OTHER.name, serialNumber = "OTH-FA-09", source = Source.SDMC.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Volleyball Net", category = Category.SPORTS.name, serialNumber = "SPT-VB-05", source = Source.DONATION.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Bluetooth Speaker", category = Category.TECHNOLOGY.name, serialNumber = "TECH-SPK-33", source = Source.DONATION.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Plastic Chair (Red)", category = Category.FURNITURE.name, serialNumber = "FUR-CHR-112", source = Source.SCHOOL_FUND.name, currentCondition = Condition.WORKING.name),
            AssetEntity(name = "Maps of India (Set)", category = Category.OTHER.name, serialNumber = "OTH-MAP-01", source = Source.GOVERNMENT.name, currentCondition = Condition.WORKING.name)
        )

        assets.forEach { asset ->
            val id = assetDao.insertAsset(asset).toInt()
            
            // Seed health checks
            healthCheckDao.insertHealthCheck(
                HealthCheckEntity(assetId = id, condition = asset.currentCondition, notes = "Initial verification", checkedBy = "Admin")
            )

            // Seed repair requests if needed
            if (asset.currentCondition == Condition.NEEDS_REPAIR.name) {
                repairRequestDao.insertRepairRequest(
                    RepairRequestEntity(assetId = id, priority = RepairPriority.MEDIUM.name, sdmcNotes = "Lens calibration needed")
                )
            } else if (asset.currentCondition == Condition.BROKEN.name) {
                repairRequestDao.insertRepairRequest(
                    RepairRequestEntity(assetId = id, priority = RepairPriority.HIGH.name, sdmcNotes = "Replacement requested")
                )
            }
        }

        // Seed some issue logs
        issueLogDao.insertIssueLog(
            IssueLogEntity(assetId = 2, issueType = IssueType.DAMAGED.name, description = "Screen flickering heavily", incidentDate = "2024-05-01", reportedBy = "Teacher A")
        )
        issueLogDao.insertIssueLog(
            IssueLogEntity(assetId = 4, issueType = IssueType.MISPLACED.name, description = "Remote control missing", incidentDate = "2024-04-28", reportedBy = "Teacher B")
        )
    }
}
