package com.example.tplaboratoryandroid.feature.publication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.PublicationGrant
import com.example.tplaboratoryandroid.domain.repository.PublicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PublicationYearGroup(
    val yearLabel: String,
    val items: List<PublicationGrant>
)

data class PublicationUiState(
    val groups: List<PublicationYearGroup> = emptyList(),
    val expandedYears: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PublicationViewModel(
    private val publicationRepository: PublicationRepository
) : ViewModel() {

    private val expandedYears = MutableStateFlow<Set<String>>(emptySet())
    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PublicationUiState> = combine(
        publicationRepository.observePublications(),
        expandedYears,
        isRefreshing,
        errorMessage
    ) { items, expanded, loading, error ->
        val grouped = items
            .groupBy { it.year }
            .entries
            .sortedWith(compareByDescending<Map.Entry<Int?, List<PublicationGrant>>> { it.key ?: Int.MIN_VALUE })
            .map { (year, groupItems) ->
                PublicationYearGroup(
                    yearLabel = year?.toString() ?: "Lainnya",
                    items = groupItems
                )
            }

        PublicationUiState(
            groups = grouped,
            expandedYears = expanded,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PublicationUiState()
    )

    init {
        refresh()
    }

    fun toggleYear(yearLabel: String) {
        expandedYears.value = if (yearLabel in expandedYears.value) {
            expandedYears.value - yearLabel
        } else {
            expandedYears.value + yearLabel
        }
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val result = publicationRepository.refreshPublications()) {
                is Resource.Error -> errorMessage.value = result.message
                is Resource.Success, Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }
}
