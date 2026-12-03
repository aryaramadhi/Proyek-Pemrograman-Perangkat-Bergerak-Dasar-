package com.example.tplaboratoryandroid.feature.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.ResearchProject
import com.example.tplaboratoryandroid.domain.repository.ResearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ResearchFilter(val label: String) {
    ALL("Semua"),
    COMPLETED("Selesai"),
    ONGOING("Sedang Berjalan")
}

data class ResearchCatalogUiState(
    val selectedFilter: ResearchFilter = ResearchFilter.ALL,
    val allItems: List<ResearchProject> = emptyList(),
    val filteredItems: List<ResearchProject> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ResearchListViewModel(
    private val researchRepository: ResearchRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(ResearchFilter.ALL)
    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ResearchCatalogUiState> = combine(
        researchRepository.observeResearchProjects(),
        selectedFilter,
        isRefreshing,
        errorMessage
    ) { items, filter, loading, error ->
        val filtered = when (filter) {
            ResearchFilter.ALL -> items
            ResearchFilter.COMPLETED -> items.filter { it.status.equals("Selesai", ignoreCase = true) }
            ResearchFilter.ONGOING -> items.filter {
                it.status.contains("Berjalan", ignoreCase = true) ||
                    it.status.equals("Aktif", ignoreCase = true) ||
                    it.status.equals("Ongoing", ignoreCase = true)
            }
        }
        ResearchCatalogUiState(
            selectedFilter = filter,
            allItems = items,
            filteredItems = filtered,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ResearchCatalogUiState()
    )

    init {
        refresh()
    }

    fun selectFilter(filter: ResearchFilter) {
        selectedFilter.value = filter
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val result = researchRepository.refreshResearchProjects()) {
                is Resource.Error -> errorMessage.value = result.message
                is Resource.Success, Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }
}
