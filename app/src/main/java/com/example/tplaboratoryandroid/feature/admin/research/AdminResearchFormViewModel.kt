package com.example.tplaboratoryandroid.feature.admin.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.ResearchUpsertInput
import com.example.tplaboratoryandroid.domain.model.UploadFilePart
import com.example.tplaboratoryandroid.domain.repository.ResearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminResearchFormUiState(
    val isEditMode: Boolean = false,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val title: String = "",
    val author: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "Sedang Berjalan",
    val description: String = "",
    val existingMainImageUrl: String? = null,
    val existingSupportingImage1Url: String? = null,
    val existingSupportingImage2Url: String? = null,
    val selectedMainImage: UploadFilePart? = null,
    val selectedSupportingImage1: UploadFilePart? = null,
    val selectedSupportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false,
    val titleError: String? = null,
    val startDateError: String? = null,
    val statusError: String? = null,
    val descriptionError: String? = null,
    val mainImageError: String? = null,
    val supportingImagesError: String? = null,
    val generalError: String? = null,
    val isFinished: Boolean = false
)

class AdminResearchFormViewModel(
    private val researchId: Int?,
    private val researchRepository: ResearchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminResearchFormUiState(
            isEditMode = researchId != null,
            isLoadingInitial = researchId != null
        )
    )
    val uiState: StateFlow<AdminResearchFormUiState> = _uiState.asStateFlow()

    init {
        if (researchId != null) {
            loadExisting(researchId)
        }
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, generalError = null) }
            val cached = researchRepository.observeResearchProject(id).firstOrNull()
            if (cached != null) {
                populateFromDomain(cached)
            }
            when (val result = researchRepository.fetchResearchProjectDetail(id)) {
                is Resource.Success -> populateFromDomain(result.data)
                is Resource.Error -> {
                    if (cached == null) {
                        _uiState.update {
                            it.copy(isLoadingInitial = false, generalError = result.message)
                        }
                    } else {
                        _uiState.update { it.copy(isLoadingInitial = false) }
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun populateFromDomain(project: com.example.tplaboratoryandroid.domain.model.ResearchProject) {
        _uiState.update {
            it.copy(
                isLoadingInitial = false,
                title = project.title,
                author = project.author.orEmpty(),
                startDate = project.startDate?.take(10).orEmpty(),
                endDate = project.endDate?.take(10).orEmpty(),
                status = project.status.ifBlank { "Sedang Berjalan" },
                description = project.description,
                existingMainImageUrl = project.mainImageUrl,
                existingSupportingImage1Url = project.supportingImage1Url,
                existingSupportingImage2Url = project.supportingImage2Url,
                removeSupportingImages = false
            )
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null, generalError = null) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value, generalError = null) }
    fun onStartDateChange(value: String) = _uiState.update { it.copy(startDate = value, startDateError = null, generalError = null) }
    fun onEndDateChange(value: String) = _uiState.update { it.copy(endDate = value, generalError = null) }
    fun onStatusChange(value: String) = _uiState.update { it.copy(status = value, statusError = null, generalError = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, descriptionError = null, generalError = null) }

    fun insertSupportingImageMarker() {
        val marker = "[[RESEARCH_IMAGES]]"
        _uiState.update { current ->
            if (current.description.contains(marker)) {
                current
            } else {
                val updated = buildString {
                    append(current.description.trimEnd())
                    if (isNotEmpty()) append("\n\n")
                    append(marker)
                    append("\n\n")
                }
                current.copy(description = updated)
            }
        }
    }

    fun onMainImageSelected(part: UploadFilePart) {
        _uiState.update { it.copy(selectedMainImage = part, mainImageError = null, generalError = null) }
    }

    fun onMainImageError(message: String) {
        _uiState.update { it.copy(mainImageError = message) }
    }

    fun onSupportingImage1Selected(part: UploadFilePart) {
        _uiState.update {
            it.copy(
                selectedSupportingImage1 = part,
                removeSupportingImages = false,
                supportingImagesError = null,
                generalError = null
            )
        }
    }

    fun onSupportingImage2Selected(part: UploadFilePart) {
        _uiState.update {
            it.copy(
                selectedSupportingImage2 = part,
                removeSupportingImages = false,
                supportingImagesError = null,
                generalError = null
            )
        }
    }

    fun onSupportingImageError(message: String) {
        _uiState.update { it.copy(supportingImagesError = message) }
    }

    fun clearSupportingImages() {
        _uiState.update {
            it.copy(
                selectedSupportingImage1 = null,
                selectedSupportingImage2 = null,
                existingSupportingImage1Url = null,
                existingSupportingImage2Url = null,
                removeSupportingImages = it.isEditMode,
                supportingImagesError = null
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val titleError = if (state.title.trim().isEmpty()) "Judul riset wajib diisi." else null
        val startDateError = if (state.startDate.trim().isEmpty()) "Tanggal mulai wajib dipilih." else null
        val statusError = if (state.status.trim().isEmpty()) "Status proyek wajib dipilih." else null
        val descriptionError = if (state.description.trim().isEmpty()) "Deskripsi riset wajib diisi." else null
        val mainImageError = if (!state.isEditMode && state.selectedMainImage == null) {
            "Gambar utama wajib diunggah."
        } else {
            null
        }

        val hasSup1 = state.selectedSupportingImage1 != null ||
            (!state.removeSupportingImages && !state.existingSupportingImage1Url.isNullOrBlank())
        val hasSup2 = state.selectedSupportingImage2 != null ||
            (!state.removeSupportingImages && !state.existingSupportingImage2Url.isNullOrBlank())
        val supportingError = if (hasSup1 != hasSup2) {
            "Gambar pendukung 1 dan 2 harus diisi keduanya atau dikosongkan keduanya."
        } else {
            null
        }

        if (listOf(titleError, startDateError, statusError, descriptionError, mainImageError, supportingError).any { it != null }) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    startDateError = startDateError,
                    statusError = statusError,
                    descriptionError = descriptionError,
                    mainImageError = mainImageError,
                    supportingImagesError = supportingError
                )
            }
            return
        }

        val input = ResearchUpsertInput(
            title = state.title.trim(),
            author = state.author.trim(),
            description = state.description.trim(),
            startDate = state.startDate.trim(),
            endDate = state.endDate.trim().takeIf { it.isNotEmpty() },
            status = state.status.trim(),
            mainImage = state.selectedMainImage,
            supportingImage1 = state.selectedSupportingImage1,
            supportingImage2 = state.selectedSupportingImage2,
            removeSupportingImages = state.removeSupportingImages
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result = if (researchId == null) {
                researchRepository.createResearchProject(input)
            } else {
                researchRepository.updateResearchProject(researchId, input)
            }
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            titleError = result.fieldErrors["judul_penelitian_simulasi"]?.firstOrNull(),
                            startDateError = result.fieldErrors["tanggal_mulai"]?.firstOrNull(),
                            statusError = result.fieldErrors["status_proyek"]?.firstOrNull(),
                            descriptionError = result.fieldErrors["deskripsi_singkat"]?.firstOrNull(),
                            mainImageError = result.fieldErrors["image"]?.firstOrNull(),
                            supportingImagesError = result.fieldErrors["supporting_image_1"]?.firstOrNull()
                                ?: result.fieldErrors["supporting_image_2"]?.firstOrNull(),
                            generalError = result.message
                        )
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun delete() {
        val id = researchId ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            when (val result = researchRepository.deleteResearchProject(id)) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
