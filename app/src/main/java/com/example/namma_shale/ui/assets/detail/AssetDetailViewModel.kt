package com.example.namma_shale.ui.assets.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import com.example.namma_shale.data.local.prefs.UserPreferencesRepository
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.Condition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AssetDetailUiState(
    val asset: AssetEntity? = null,
    val healthChecks: List<HealthCheckEntity> = emptyList(),
    val issueLogs: List<IssueLogEntity> = emptyList(),
    val repairRequests: List<RepairRequestEntity> = emptyList(),
    val teacherName: String = ""
)

@HiltViewModel
class AssetDetailViewModel @Inject constructor(
    private val repository: InventoryRepository,
    private val userPrefs: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val assetId: Int = checkNotNull(savedStateHandle["assetId"])

    val uiState: StateFlow<AssetDetailUiState> = combine(
        repository.getAssetByIdFlow(assetId),
        repository.getHealthChecksForAsset(assetId),
        repository.getIssueLogsForAsset(assetId),
        repository.getRepairRequestsForAsset(assetId),
        userPrefs.userFlow
    ) { asset, healthChecks, issueLogs, repairRequests, userData ->
        AssetDetailUiState(asset, healthChecks, issueLogs, repairRequests, userData?.name ?: "Teacher")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AssetDetailUiState()
    )

    fun requestRepair(priority: String, notes: String) {
        viewModelScope.launch {
            repository.insertRepairRequest(
                RepairRequestEntity(
                    assetId = assetId,
                    priority = priority,
                    sdmcNotes = notes,
                    status = "PENDING",
                    flaggedAt = System.currentTimeMillis()
                )
            )
            // Also update asset status to Needs Repair
            uiState.value.asset?.let {
                repository.updateAsset(it.copy(currentCondition = Condition.NEEDS_REPAIR.name))
            }
        }
    }
}
