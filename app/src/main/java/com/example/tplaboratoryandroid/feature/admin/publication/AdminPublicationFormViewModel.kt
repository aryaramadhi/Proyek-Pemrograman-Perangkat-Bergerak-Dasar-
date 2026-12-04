package com.example.tplaboratoryandroid.feature.admin.publication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.PublicationGrant
import com.example.tplaboratoryandroid.domain.model.PublicationUpsertInput
import com.example.tplaboratoryandroid.domain.repository.PublicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminPublicationFormUiState(
    val isEditMode: Boolean = false,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val title: String = "",
    val type: String = "Publikasi Jurnal",
    val author: String = "",
    val journalOrScheme: String = "",
    val year: String = "",
    val externalLink: String = "",
    val description: String = "",
    val titleError: String? = null,
    val yearError: String? = null,
    val externalLinkError: String? = null,
    val generalError: String? = null,
    val isFinished: Boolean = false
)

class AdminPublicationFormViewModel(
    private val publicationId: Int?,
    private val publicationRepository: PublicationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminPublicationFormUiState(
            isEditMode = publicationId != null,
            isLoadingInitial = publicationId != null
        )
    )
    val uiState: StateFlow<AdminPublicationFormUiState> = _uiState.asStateFlow()

    init {
        if (publicationId != null) {
            loadExisting(publicationId)
        }
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, generalError = null) }
            val cached = publicationRepository.observePublication(id).firstOrNull()
            if (cached != null) {
                populateFromDomain(cached)
            }
            when (val result = publicationRepository.fetchPublicationDetail(id)) {
                is Resource.Success -> populateFromDomain(result.data)
                is Resource.Error -> {
                    if (cached == null) {
                        _uiState.update { it.copy(isLoadingInitial = false, generalError = result.message) }
                    } else {
                        _uiState.update { it.copy(isLoadingInitial = false) }
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun populateFromDomain(item: PublicationGrant) {
        _uiState.update {
            it.copy(
                isLoadingInitial = false,
                title = item.title,
                type = item.type?.takeIf { t -> t.isNotBlank() } ?: "Publikasi Jurnal",
                author = item.author.orEmpty(),
                journalOrScheme = item.journalOrScheme.orEmpty(),
                year = item.year?.toString().orEmpty(),
                externalLink = item.externalLink.orEmpty(),
                description = item.description.orEmpty()
            )
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null, generalError = null) }
    fun onTypeChange(value: String) = _uiState.update { it.copy(type = value, generalError = null) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value, generalError = null) }
    fun onJournalChange(value: String) = _uiState.update { it.copy(journalOrScheme = value, generalError = null) }
    fun onYearChange(value: String) = _uiState.update { it.copy(year = value.filter(Char::isDigit).take(4), yearError = null, generalError = null) }
    fun onExternalLinkChange(value: String) = _uiState.update { it.copy(externalLink = value, externalLinkError = null, generalError = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, generalError = null) }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val titleError = if (state.title.trim().isEmpty()) "Judul publikasi wajib diisi." else null
        val parsedYear = state.year.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val yearError = when {
            state.year.trim().isNotEmpty() && (parsedYear == null || parsedYear !in 1900..2100) ->
                "Masukkan tahun yang valid (misalnya 2026)."
            else -> null
        }
        val trimmedLink = state.externalLink.trim()
        val linkError = if (trimmedLink.isNotEmpty() &&
            !trimmedLink.startsWith("http://", ignoreCase = true) &&
            !trimmedLink.startsWith("https://", ignoreCase = true) &&
            !Regex("^10\\.\\d{4,9}/.+").matches(trimmedLink)
        ) {
            "Masukkan URL http(s):// atau format DOI (10.xxxx/...)."
        } else {
            null
        }

        if (titleError != null || yearError != null || linkError != null) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    yearError = yearError,
                    externalLinkError = linkError
                )
            }
            return
        }

        val input = PublicationUpsertInput(
            type = state.type.trim().takeIf { it.isNotEmpty() },
            title = state.title.trim(),
            author = state.author.trim().takeIf { it.isNotEmpty() },
            journalOrScheme = state.journalOrScheme.trim().takeIf { it.isNotEmpty() },
            year = parsedYear,
            description = state.description.trim().takeIf { it.isNotEmpty() },
            externalLink = trimmedLink.takeIf { it.isNotEmpty() }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result = if (publicationId == null) {
                publicationRepository.createPublication(input)
            } else {
                publicationRepository.updatePublication(publicationId, input)
            }
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            titleError = result.fieldErrors["judul_karya_hibah"]?.firstOrNull(),
                            yearError = result.fieldErrors["tahun"]?.firstOrNull(),
                            externalLinkError = result.fieldErrors["tautan_eksternal"]?.firstOrNull(),
                            generalError = result.message
                        )
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun delete() {
        val id = publicationId ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            when (val result = publicationRepository.deletePublication(id)) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
