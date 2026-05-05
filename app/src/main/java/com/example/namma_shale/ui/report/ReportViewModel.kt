package com.example.namma_shale.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import com.example.namma_shale.data.local.prefs.UserPreferencesRepository
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.utils.ReportGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ReportUiState(
    val assets: List<AssetEntity> = emptyList(),
    val repairRequests: List<RepairRequestEntity> = emptyList(),
    val schoolName: String = "Namma Shaale",
    val teacherName: String = "Teacher"
) {
    val reportText: String
        get() = ReportGenerator.generateTextReport(schoolName, teacherName, assets, repairRequests)
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: InventoryRepository,
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<ReportUiState> = combine(
        repository.getAllAssets(),
        repository.getAllRepairRequests(),
        userPrefs.userFlow
    ) { assets, repairs, userData ->
        ReportUiState(
            assets = assets,
            repairRequests = repairs,
            teacherName = userData?.name ?: "Teacher"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportUiState()
    )
}
