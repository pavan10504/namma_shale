package com.example.namma_shale.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.namma_shale.data.local.dao.AssetDao
import com.example.namma_shale.data.local.dao.HealthCheckDao
import com.example.namma_shale.data.local.dao.IssueLogDao
import com.example.namma_shale.data.local.dao.RepairRequestDao
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity

@Database(
    entities = [
        AssetEntity::class,
        HealthCheckEntity::class,
        IssueLogEntity::class,
        RepairRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun assetDao(): AssetDao
    abstract fun healthCheckDao(): HealthCheckDao
    abstract fun issueLogDao(): IssueLogDao
    abstract fun repairRequestDao(): RepairRequestDao
}
