package com.example.namma_shale.ui.assets.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.Category
import com.example.namma_shale.domain.model.Condition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class AssetListUiState(
    val assets: List<AssetEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val selectedCondition: Condition? = null
)

@HiltViewModel
class AssetListViewModel @Inject constructor(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<Category?>(null)
    private val _selectedCondition = MutableStateFlow<Condition?>(null)

    val uiState: StateFlow<AssetListUiState> = combine(
        repository.getAllAssets(),
        _searchQuery,
        _selectedCategory,
        _selectedCondition
    ) { assets, query, category, condition ->
        val filteredAssets = assets.filter { asset ->
            val matchesQuery = asset.name.contains(query, ignoreCase = true) || 
                             asset.serialNumber.contains(query, ignoreCase = true)
            val matchesCategory = category == null || asset.category == category.name
            val matchesCondition = condition == null || asset.currentCondition == condition.name
            
            matchesQuery && matchesCategory && matchesCondition
        }
        AssetListUiState(
            assets = filteredAssets,
            searchQuery = query,
            selectedCategory = category,
            selectedCondition = condition
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AssetListUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: Category?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun onConditionSelected(condition: Condition?) {
        _selectedCondition.value = if (_selectedCondition.value == condition) null else condition
    }
}
