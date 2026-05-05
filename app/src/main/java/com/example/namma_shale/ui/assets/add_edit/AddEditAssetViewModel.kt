package com.example.namma_shale.ui.assets.add_edit

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shale.data.local.entity.AssetEntity
import com.example.namma_shale.data.repository.InventoryRepository
import com.example.namma_shale.domain.model.Category
import com.example.namma_shale.domain.model.Condition
import com.example.namma_shale.domain.model.Source
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditAssetUiState(
    val id: Int? = null,
    val name: String = "",
    val category: Category = Category.OTHER,
    val serialNumber: String = "",
    val source: Source = Source.GOVERNMENT,
    val purchaseDate: String = "",
    val condition: Condition = Condition.WORKING,
    val notes: String = "",
    val photos: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AddEditAssetViewModel @Inject constructor(
    private val repository: InventoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = mutableStateOf(AddEditAssetUiState())
    val uiState: State<AddEditAssetUiState> = _uiState

    init {
        val assetId: Int? = savedStateHandle["assetId"]
        if (assetId != null && assetId != -1) {
            viewModelScope.launch {
                repository.getAssetById(assetId)?.let { asset ->
                    _uiState.value = _uiState.value.copy(
                        id = asset.id,
                        name = asset.name,
                        category = Category.valueOf(asset.category),
                        serialNumber = asset.serialNumber,
                        source = Source.valueOf(asset.source),
                        purchaseDate = asset.purchaseDate,
                        condition = Condition.valueOf(asset.currentCondition),
                        notes = asset.notes,
                        photos = asset.photos
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) { _uiState.value = _uiState.value.copy(name = name) }
    fun onCategoryChange(category: Category) { _uiState.value = _uiState.value.copy(category = category) }
    fun onSerialNumberChange(sn: String) { _uiState.value = _uiState.value.copy(serialNumber = sn) }
    fun onSourceChange(source: Source) { _uiState.value = _uiState.value.copy(source = source) }
    fun onPurchaseDateChange(date: String) { _uiState.value = _uiState.value.copy(purchaseDate = date) }
    fun onConditionChange(condition: Condition) { _uiState.value = _uiState.value.copy(condition = condition) }
    fun onNotesChange(notes: String) { _uiState.value = _uiState.value.copy(notes = notes) }
    
    fun onAddPhoto(uri: String) {
        if (_uiState.value.photos.size < 5) {
            _uiState.value = _uiState.value.copy(photos = _uiState.value.photos + uri)
        }
    }

    fun onRemovePhoto(uri: String) {
        _uiState.value = _uiState.value.copy(photos = _uiState.value.photos - uri)
    }

    fun saveAsset() {
        if (_uiState.value.name.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            val asset = AssetEntity(
                id = _uiState.value.id ?: 0,
                name = _uiState.value.name,
                category = _uiState.value.category.name,
                serialNumber = _uiState.value.serialNumber,
                source = _uiState.value.source.name,
                purchaseDate = _uiState.value.purchaseDate,
                currentCondition = _uiState.value.condition.name,
                notes = _uiState.value.notes,
                photos = _uiState.value.photos
            )
            repository.insertAsset(asset)
            _uiState.value = _uiState.value.copy(isSaving = false, isSuccess = true)
        }
    }
}
