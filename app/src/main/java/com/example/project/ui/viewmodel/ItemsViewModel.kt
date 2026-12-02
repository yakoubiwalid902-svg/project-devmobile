package com.example.project.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.AssistantItemRequest
import com.example.project.data.model.ItemType
import com.example.project.data.repository.ItemRepository
import com.example.project.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ItemsViewModel(
    private val itemRepository: ItemRepository = ItemRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<AssistantItem>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<AssistantItem>>> = _uiState.asStateFlow()

    private val _currentType = MutableStateFlow<ItemType>(ItemType.ALL)
    val currentType: StateFlow<ItemType> = _currentType.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow("all") // "all", "pending", "completed"
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    fun setCategoryType(type: ItemType) {
        _currentType.value = type
        loadItems()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadItems()
    }

    fun setStatusFilter(filter: String) {
        _statusFilter.value = filter
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val typeKey = if (_currentType.value == ItemType.ALL) null else _currentType.value.routeKey
            val statusKey = if (_statusFilter.value == "all") null else _statusFilter.value
            val searchKey = if (_searchQuery.value.isBlank()) null else _searchQuery.value.trim()

            itemRepository.getItems(type = typeKey, status = statusKey, search = searchKey).collect { result ->
                result.fold(
                    onSuccess = { items ->
                        _uiState.value = UiState.Success(items)
                    },
                    onFailure = { error ->
                        _uiState.value = UiState.Error(error.localizedMessage ?: "Erreur de chargement")
                    }
                )
            }
        }
    }

    fun createItem(request: AssistantItemRequest, onComplete: () -> Unit) {
        viewModelScope.launch {
            itemRepository.createItem(request).collect { result ->
                if (result.isSuccess) {
                    loadItems()
                    onComplete()
                }
            }
        }
    }

    fun updateItem(id: String, request: AssistantItemRequest, onComplete: () -> Unit) {
        viewModelScope.launch {
            itemRepository.updateItem(id, request).collect { result ->
                if (result.isSuccess) {
                    loadItems()
                    onComplete()
                }
            }
        }
    }

    fun toggleItemStatus(item: AssistantItem) {
        viewModelScope.launch {
            itemRepository.toggleItemStatus(item).collect { result ->
                if (result.isSuccess) {
                    loadItems()
                }
            }
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            itemRepository.deleteItem(id).collect { result ->
                if (result.isSuccess) {
                    loadItems()
                }
            }
        }
    }
}
