package com.example.namma_shale.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val nameKannada: String = "",
    val category: String,           // Category enum name
    val serialNumber: String = "",
    val source: String,             // Source enum name
    val purchaseDate: String = "",
    val currentCondition: String,   // Condition enum name
    val notes: String = "",
    val photos: List<String> = emptyList(), // local file URIs
    val addedBy: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_checks")
data class HealthCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val condition: String,          // Condition enum name
    val notes: String = "",
    val checkedBy: String = "",
    val checkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "issue_logs")
data class IssueLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val issueType: String,          // IssueType enum name
    val description: String,
    val incidentDate: String,
    val reportedBy: String,
    val photoUri: String? = null,
    val status: String = "OPEN",    // IssueStatus enum name
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "repair_requests")
data class RepairRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val priority: String,           // RepairPriority enum name
    val sdmcNotes: String = "",
    val status: String = "PENDING", // RepairStatus enum name
    val flaggedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)
