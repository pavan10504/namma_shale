package com.example.namma_shale.ui.repair

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.Condition
import com.example.namma_shale.domain.model.RepairStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RepairListUiState(
    val requests: List<RepairRequestEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList()
)

@HiltViewModel
class RepairListViewModel @Inject constructor(
    private val repository: InventoryRepository
) : ViewModel() {

    // Filter out REPAIRED requests from the active list as per user request
    val uiState: StateFlow<RepairListUiState> = combine(
        repository.getAllRepairRequests().map { list -> 
            list.filter { it.status != RepairStatus.REPAIRED.name } 
        },
        repository.getAllAssets()
    ) { requests, assets ->
        RepairListUiState(requests, assets)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RepairListUiState()
    )

    fun updateStatus(request: RepairRequestEntity, status: RepairStatus) {
        viewModelScope.launch {
            // Update the repair request status
            repository.updateRepairRequest(request.copy(status = status.name))
            
            // If marked as REPAIRED, update the Asset condition back to WORKING
            if (status == RepairStatus.REPAIRED) {
                val asset = repository.getAssetById(request.assetId)
                asset?.let {
                    repository.updateAsset(it.copy(currentCondition = Condition.WORKING.name))
                }
            }
        }
    }
}
