package com.example.tplaboratoryandroid.feature.admin.achievement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.AchievementUpsertInput
import com.example.tplaboratoryandroid.domain.model.UploadFilePart
import com.example.tplaboratoryandroid.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminAchievementFormUiState(
    val isEditMode: Boolean = false,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val title: String = "",
    val author: String = "",
    val year: String = "",
    val organizer: String = "",
    val level: String = "",
    val description: String = "",
    val existingMainImageUrl: String? = null,
    val existingProofDocumentUrl: String? = null,
    val existingSupportingImage1Url: String? = null,
    val existingSupportingImage2Url: String? = null,
    val selectedMainImage: UploadFilePart? = null,
    val selectedProofDocument: UploadFilePart? = null,
    val selectedSupportingImage1: UploadFilePart? = null,
    val selectedSupportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false,
    val titleError: String? = null,
    val yearError: String? = null,
    val mainImageError: String? = null,
    val proofDocumentError: String? = null,
    val supportingImagesError: String? = null,
    val generalError: String? = null,
    val isFinished: Boolean = false
)

class AdminAchievementFormViewModel(
    private val achievementId: Int?,
    private val achievementRepository: AchievementRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminAchievementFormUiState(
            isEditMode = achievementId != null,
            isLoadingInitial = achievementId != null
        )
    )
    val uiState: StateFlow<AdminAchievementFormUiState> = _uiState.asStateFlow()

    init {
        if (achievementId != null) {
            loadExisting(achievementId)
        }
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, generalError = null) }
            val cached = achievementRepository.observeAchievement(id).firstOrNull()
            if (cached != null) {
                populateFromDomain(cached)
            }
            when (val result = achievementRepository.fetchAchievementDetail(id)) {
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

    private fun populateFromDomain(achievement: Achievement) {
        _uiState.update {
            it.copy(
                isLoadingInitial = false,
                title = achievement.title,
                author = achievement.author.orEmpty(),
                year = achievement.year?.toString().orEmpty(),
                organizer = achievement.organizer.orEmpty(),
                level = achievement.level.orEmpty(),
                description = achievement.description.orEmpty(),
                existingMainImageUrl = achievement.mainImageUrl,
                existingProofDocumentUrl = achievement.proofDocumentUrl,
                existingSupportingImage1Url = achievement.supportingImage1Url,
                existingSupportingImage2Url = achievement.supportingImage2Url,
                removeSupportingImages = false
            )
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null, generalError = null) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value, generalError = null) }
    fun onYearChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(year = digitsOnly, yearError = null, generalError = null) }
    }
    fun onOrganizerChange(value: String) = _uiState.update { it.copy(organizer = value, generalError = null) }
    fun onLevelChange(value: String) = _uiState.update { it.copy(level = value, generalError = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, generalError = null) }

    fun insertSupportingImageMarker() {
        val marker = "[[ACHIEVEMENT_IMAGES]]"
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

    fun onProofDocumentSelected(part: UploadFilePart) {
        _uiState.update { it.copy(selectedProofDocument = part, proofDocumentError = null, generalError = null) }
    }

    fun onProofDocumentError(message: String) {
        _uiState.update { it.copy(proofDocumentError = message) }
    }

    fun clearSelectedProofDocument() {
        _uiState.update { it.copy(selectedProofDocument = null, proofDocumentError = null) }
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

        val titleError = if (state.title.trim().isEmpty()) "Judul prestasi wajib diisi." else null
        val parsedYear = state.year.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val yearError = if (state.year.trim().isNotEmpty() && (parsedYear == null || parsedYear !in 1900..2100)) {
            "Masukkan tahun yang valid (4 digit)."
        } else {
            null
        }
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

        if (listOf(titleError, yearError, mainImageError, supportingError).any { it != null }) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    yearError = yearError,
                    mainImageError = mainImageError,
                    supportingImagesError = supportingError
                )
            }
            return
        }

        val input = AchievementUpsertInput(
            title = state.title.trim(),
            author = state.author.trim().takeIf { it.isNotEmpty() },
            organizer = state.organizer.trim().takeIf { it.isNotEmpty() },
            level = state.level.trim().takeIf { it.isNotEmpty() },
            year = parsedYear,
            description = state.description.trim().takeIf { it.isNotEmpty() },
            mainImage = state.selectedMainImage,
            proofDocument = state.selectedProofDocument,
            supportingImage1 = state.selectedSupportingImage1,
            supportingImage2 = state.selectedSupportingImage2,
            removeSupportingImages = state.removeSupportingImages
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result = if (achievementId == null) {
                achievementRepository.createAchievement(input)
            } else {
                achievementRepository.updateAchievement(achievementId, input)
            }
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            titleError = result.fieldErrors["nama_prestasi"]?.firstOrNull(),
                            yearError = result.fieldErrors["tahun_diperoleh"]?.firstOrNull(),
                            mainImageError = result.fieldErrors["image"]?.firstOrNull(),
                            proofDocumentError = result.fieldErrors["document"]?.firstOrNull()
                                ?: result.fieldErrors["dokumentasi_bukti"]?.firstOrNull(),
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
        val id = achievementId ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            when (val result = achievementRepository.deleteAchievement(id)) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
