package com.example.tplaboratoryandroid.feature.admin.publication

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

data class AdminPublicationListUiState(
    val items: List<PublicationGrant> = emptyList(),
    val isLoading: Boolean = true,
    val deletingId: Int? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminPublicationListViewModel(
    private val publicationRepository: PublicationRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)
    private val deletingId = MutableStateFlow<Int?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val successMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AdminPublicationListUiState> = combine(
        publicationRepository.observePublications(),
        isRefreshing,
        deletingId,
        errorMessage,
        successMessage
    ) { items, loading, deleting, error, success ->
        AdminPublicationListUiState(
            items = items,
            isLoading = loading,
            deletingId = deleting,
            errorMessage = error,
            successMessage = success
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminPublicationListUiState()
    )

    init {
        refresh()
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

    fun deletePublication(id: Int) {
        if (deletingId.value != null) return
        viewModelScope.launch {
            deletingId.value = id
            errorMessage.value = null
            successMessage.value = null
            when (val result = publicationRepository.deletePublication(id)) {
                is Resource.Success -> successMessage.value = "Publikasi berhasil dihapus."
                is Resource.Error -> errorMessage.value = result.message
                Resource.Loading -> Unit
            }
            deletingId.value = null
        }
    }
}
