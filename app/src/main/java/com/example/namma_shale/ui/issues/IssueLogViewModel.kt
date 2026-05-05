package com.example.namma_shale.ui.issues

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.local.entity.IssueLogEntity
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.IssueStatus
import com.example.namma_shale.domain.model.IssueType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IssueLogUiState(
    val issues: List<IssueLogEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class IssueLogViewModel @Inject constructor(
    private val repository: InventoryRepository
) : ViewModel() {

    val uiState: StateFlow<IssueLogUiState> = combine(
        repository.getAllIssueLogs(),
        repository.getAllAssets()
    ) { issues, assets ->
        IssueLogUiState(
            issues = issues.filter { it.status != IssueStatus.RESOLVED.name },
            assets = assets
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IssueLogUiState()
    )

    fun resolveIssue(issue: IssueLogEntity) {
        viewModelScope.launch {
            repository.updateIssueLog(issue.copy(status = IssueStatus.RESOLVED.name))
        }
    }

    fun logIssue(
        assetId: Int,
        issueType: IssueType,
        description: String,
        incidentDate: String,
        reportedBy: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            repository.insertIssueLog(
                IssueLogEntity(
                    assetId = assetId,
                    issueType = issueType.name,
                    description = description,
                    incidentDate = incidentDate,
                    reportedBy = reportedBy,
                    photoUri = photoUri,
                    status = IssueStatus.OPEN.name
                )
            )
        }
    }
}
