package com.example.namma_shale.data.repository

import com.example.namma_shale.data.local.dao.AssetDao
import com.example.namma_shale.data.local.dao.HealthCheckDao
import com.example.namma_shale.data.local.dao.IssueLogDao
import com.example.namma_shale.data.local.dao.RepairRequestDao
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepository @Inject constructor(
    private val assetDao: AssetDao,
    private val healthCheckDao: HealthCheckDao,
    private val issueLogDao: IssueLogDao,
    private val repairRequestDao: RepairRequestDao
) {
    // Assets
    fun getAllAssets(): Flow<List<AssetEntity>> = assetDao.getAllAssets()
    suspend fun getAssetById(id: Int): AssetEntity? = assetDao.getAssetById(id)
    fun getAssetByIdFlow(id: Int): Flow<AssetEntity?> = assetDao.getAssetByIdFlow(id)
    suspend fun insertAsset(asset: AssetEntity): Long = assetDao.insertAsset(asset)
    suspend fun updateAsset(asset: AssetEntity) = assetDao.updateAsset(asset)
    suspend fun deleteAsset(asset: AssetEntity) = assetDao.deleteAsset(asset)
    
    fun getAssetCount(): Flow<Int> = assetDao.getAssetCount()
    fun getWorkingAssetCount(): Flow<Int> = assetDao.getWorkingAssetCount()
    fun getRepairNeededAssetCount(): Flow<Int> = assetDao.getRepairNeededAssetCount()
    fun getBrokenAssetCount(): Flow<Int> = assetDao.getBrokenAssetCount()

    // Health Checks
    fun getHealthChecksForAsset(assetId: Int): Flow<List<HealthCheckEntity>> = 
        healthCheckDao.getHealthChecksForAsset(assetId)
    suspend fun insertHealthCheck(healthCheck: HealthCheckEntity) = 
        healthCheckDao.insertHealthCheck(healthCheck)
    fun getRecentHealthChecks(): Flow<List<HealthCheckEntity>> = 
        healthCheckDao.getRecentHealthChecks()

    // Issue Logs
    fun getAllIssueLogs(): Flow<List<IssueLogEntity>> = issueLogDao.getAllIssueLogs()
    fun getIssueLogsForAsset(assetId: Int): Flow<List<IssueLogEntity>> = 
        issueLogDao.getIssueLogsForAsset(assetId)
    suspend fun insertIssueLog(issueLog: IssueLogEntity) = 
        issueLogDao.insertIssueLog(issueLog)
    suspend fun updateIssueLog(issueLog: IssueLogEntity) = 
        issueLogDao.updateIssueLog(issueLog)

    // Repair Requests
    fun getAllRepairRequests(): Flow<List<RepairRequestEntity>> = 
        repairRequestDao.getAllRepairRequests()
    fun getRepairRequestsForAsset(assetId: Int): Flow<List<RepairRequestEntity>> = 
        repairRequestDao.getRepairRequestsForAsset(assetId)
    suspend fun insertRepairRequest(repairRequest: RepairRequestEntity) = 
        repairRequestDao.insertRepairRequest(repairRequest)
    suspend fun updateRepairRequest(repairRequest: RepairRequestEntity) = 
        repairRequestDao.updateRepairRequest(repairRequest)
}
