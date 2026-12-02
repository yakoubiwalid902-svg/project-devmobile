package com.example.project.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.ItemType
import com.example.project.data.repository.ItemRepository
import com.example.project.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DashboardStats(
    val totalCount: Int = 0,
    val pendingCount: Int = 0,
    val completedCount: Int = 0,
    val todayItems: List<AssistantItem> = emptyList(),
    val typeDistribution: Map<ItemType, Int> = emptyMap()
)

class DashboardViewModel(
    private val itemRepository: ItemRepository = ItemRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DashboardStats>>(UiState.Loading)
    val uiState: StateFlow<UiState<DashboardStats>> = _uiState.asStateFlow()

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            itemRepository.getItems().collect { result ->
                result.fold(
                    onSuccess = { items ->
                        val todayStr = sdf.format(Date())
                        val pending = items.filter { it.status.equals("pending", ignoreCase = true) }
                        val completed = items.filter { it.status.equals("completed", ignoreCase = true) }
                        val todayAgenda = pending.filter { it.dueDate == todayStr || it.dueDate == null }

                        val distribution = ItemType.entries
                            .filter { it != ItemType.ALL }
                            .associateWith { type ->
                                items.count { it.type.equals(type.routeKey, ignoreCase = true) }
                            }

                        val stats = DashboardStats(
                            totalCount = items.size,
                            pendingCount = pending.size,
                            completedCount = completed.size,
                            todayItems = todayAgenda,
                            typeDistribution = distribution
                        )
                        _uiState.value = UiState.Success(stats)
                    },
                    onFailure = { error ->
                        _uiState.value = UiState.Error(error.localizedMessage ?: "Erreur de chargement des données")
                    }
                )
            }
        }
    }

    fun toggleItemStatus(item: AssistantItem) {
        viewModelScope.launch {
            itemRepository.toggleItemStatus(item).collect { result ->
                if (result.isSuccess) {
                    loadDashboardData()
                }
            }
        }
    }
}
