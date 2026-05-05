package com.example.namma_shale.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.prefs.UserPreferencesRepository
import com.example.namma_shale.data.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val totalAssets: Int = 0,
    val workingAssets: Int = 0,
    val repairNeededAssets: Int = 0,
    val brokenAssets: Int = 0,
    val teacherName: String = "Teacher",
    val schoolName: String = "Namma Shaale",
    val daysUntilNextAudit: Int = 0,
    val needsHealthCheck: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: InventoryRepository,
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.getAssetCount(),
        repository.getWorkingAssetCount(),
        repository.getRepairNeededAssetCount(),
        repository.getBrokenAssetCount(),
        userPrefs.userFlow
    ) { total, working, repair, broken, userData ->
        val lastAudit = userData?.lastAuditTime ?: 0L
        val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000
        val nextAuditTime = lastAudit + thirtyDaysMillis
        val currentTime = System.currentTimeMillis()
        
        val daysLeft = if (currentTime < nextAuditTime) {
            ((nextAuditTime - currentTime) / (24 * 60 * 60 * 1000)).toInt() + 1
        } else 0

        DashboardUiState(
            totalAssets = total,
            workingAssets = working,
            repairNeededAssets = repair,
            brokenAssets = broken,
            teacherName = userData?.name ?: "Teacher",
            daysUntilNextAudit = daysLeft,
            needsHealthCheck = daysLeft == 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun logout() {
        viewModelScope.launch {
            userPrefs.clearUser()
        }
    }
}
