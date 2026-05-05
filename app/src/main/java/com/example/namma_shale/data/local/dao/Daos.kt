package com.example.namma_shale.data.local.dao

import androidx.room.*
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets ORDER BY addedAt DESC")
    fun getAllAssets(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun getAssetById(id: Int): AssetEntity?

    @Query("SELECT * FROM assets WHERE id = :id")
    fun getAssetByIdFlow(id: Int): Flow<AssetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity): Long

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Delete
    suspend fun deleteAsset(asset: AssetEntity)

    @Query("SELECT COUNT(*) FROM assets")
    fun getAssetCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assets WHERE currentCondition = 'WORKING'")
    fun getWorkingAssetCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assets WHERE currentCondition = 'NEEDS_REPAIR'")
    fun getRepairNeededAssetCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assets WHERE currentCondition = 'BROKEN'")
    fun getBrokenAssetCount(): Flow<Int>
}

@Dao
interface HealthCheckDao {
    @Query("SELECT * FROM health_checks WHERE assetId = :assetId ORDER BY checkedAt DESC")
    fun getHealthChecksForAsset(assetId: Int): Flow<List<HealthCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthCheck(healthCheck: HealthCheckEntity)

    @Query("SELECT * FROM health_checks ORDER BY checkedAt DESC LIMIT 5")
    fun getRecentHealthChecks(): Flow<List<HealthCheckEntity>>
}

@Dao
interface IssueLogDao {
    @Query("SELECT * FROM issue_logs ORDER BY loggedAt DESC")
    fun getAllIssueLogs(): Flow<List<IssueLogEntity>>

    @Query("SELECT * FROM issue_logs WHERE assetId = :assetId ORDER BY loggedAt DESC")
    fun getIssueLogsForAsset(assetId: Int): Flow<List<IssueLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssueLog(issueLog: IssueLogEntity)

    @Update
    suspend fun updateIssueLog(issueLog: IssueLogEntity)
}

@Dao
interface RepairRequestDao {
    @Query("SELECT * FROM repair_requests ORDER BY flaggedAt DESC")
    fun getAllRepairRequests(): Flow<List<RepairRequestEntity>>

    @Query("SELECT * FROM repair_requests WHERE assetId = :assetId ORDER BY flaggedAt DESC")
    fun getRepairRequestsForAsset(assetId: Int): Flow<List<RepairRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairRequest(repairRequest: RepairRequestEntity)

    @Update
    suspend fun updateRepairRequest(repairRequest: RepairRequestEntity)
}
