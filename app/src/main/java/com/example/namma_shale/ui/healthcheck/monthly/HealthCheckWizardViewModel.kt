package com.example.namma_shale.ui.healthcheck.monthly

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.HealthCheckEntity
import com.example.namma_shale.data.local.prefs.UserPreferencesRepository
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.Condition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HealthCheckListUiState(
    val assetsToReview: List<AssetReviewState> = emptyList(),
    val isCompleted: Boolean = false,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val summary: HealthCheckSummary = HealthCheckSummary()
)

data class AssetReviewState(
    val asset: AssetEntity,
    val selectedCondition: Condition? = null
)

data class HealthCheckSummary(
    val workingCount: Int = 0,
    val repairCount: Int = 0,
    val brokenCount: Int = 0
)

@HiltViewModel
class HealthCheckWizardViewModel @Inject constructor(
    private val repository: InventoryRepository,
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(HealthCheckListUiState())
    val uiState: State<HealthCheckListUiState> = _uiState

    init {
        loadAssets()
    }

    private fun loadAssets() {
        viewModelScope.launch {
            val allAssets = repository.getAllAssets().first()
            _uiState.value = _uiState.value.copy(
                assetsToReview = allAssets.map { AssetReviewState(it) },
                isLoading = false
            )
        }
    }

    fun onConditionSelected(assetId: Int, condition: Condition) {
        val updatedList = _uiState.value.assetsToReview.map { state ->
            if (state.asset.id == assetId) {
                state.copy(selectedCondition = condition)
            } else state
        }
        _uiState.value = _uiState.value.copy(assetsToReview = updatedList)
    }

    fun submitAll() {
        val reviewer = viewModelScope.launch {
            val user = userPrefs.userFlow.first()
            val reviewerName = user?.name ?: "Teacher"
            
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            
            var working = 0
            var repair = 0
            var broken = 0

            _uiState.value.assetsToReview.forEach { state ->
                val condition = state.selectedCondition ?: Condition.valueOf(state.asset.currentCondition)
                
                // Only save if it's explicitly checked or we want a full audit trail
                repository.insertHealthCheck(
                    HealthCheckEntity(
                        assetId = state.asset.id,
                        condition = condition.name,
                        notes = "Monthly Audit",
                        checkedBy = reviewerName
                    )
                )

                repository.updateAsset(state.asset.copy(currentCondition = condition.name))

                when (condition) {
                    Condition.WORKING -> working++
                    Condition.NEEDS_REPAIR -> repair++
                    Condition.BROKEN -> broken++
                }
            }

            userPrefs.updateLastAuditTime(System.currentTimeMillis())

            _uiState.value = _uiState.value.copy(
                isSubmitting = false,
                isCompleted = true,
                summary = HealthCheckSummary(working, repair, broken)
            )
        }
    }
}
