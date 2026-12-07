package com.example.tplaboratoryandroid.feature.admin.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.NewsUpsertInput
import com.example.tplaboratoryandroid.domain.model.UploadFilePart
import com.example.tplaboratoryandroid.domain.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminNewsFormUiState(
    val isEditMode: Boolean = false,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val title: String = "",
    val author: String = "",
    val releaseDate: String = "",
    val topic: String = "",
    val content: String = "",
    val existingMainImageUrl: String? = null,
    val existingSupportingImage1Url: String? = null,
    val existingSupportingImage2Url: String? = null,
    val selectedMainImage: UploadFilePart? = null,
    val selectedSupportingImage1: UploadFilePart? = null,
    val selectedSupportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false,
    val titleError: String? = null,
    val releaseDateError: String? = null,
    val mainImageError: String? = null,
    val supportingImagesError: String? = null,
    val generalError: String? = null,
    val isFinished: Boolean = false
)

class AdminNewsFormViewModel(
    private val newsId: Int?,
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminNewsFormUiState(
            isEditMode = newsId != null,
            isLoadingInitial = newsId != null
        )
    )
    val uiState: StateFlow<AdminNewsFormUiState> = _uiState.asStateFlow()

    init {
        if (newsId != null) {
            loadExisting(newsId)
        }
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, generalError = null) }
            val cached = newsRepository.observeNewsArticle(id).firstOrNull()
            if (cached != null) {
                populateFromDomain(cached)
            }
            when (val result = newsRepository.fetchNewsArticleDetail(id)) {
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

    private fun populateFromDomain(article: NewsArticle) {
        _uiState.update {
            it.copy(
                isLoadingInitial = false,
                title = article.title,
                author = article.author.orEmpty(),
                releaseDate = article.releaseDate?.take(10).orEmpty(),
                topic = article.topic.orEmpty(),
                content = article.content.orEmpty(),
                existingMainImageUrl = article.mainImageUrl,
                existingSupportingImage1Url = article.supportingImage1Url,
                existingSupportingImage2Url = article.supportingImage2Url,
                removeSupportingImages = false
            )
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null, generalError = null) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value, generalError = null) }
    fun onReleaseDateChange(value: String) = _uiState.update { it.copy(releaseDate = value, releaseDateError = null, generalError = null) }
    fun onTopicChange(value: String) = _uiState.update { it.copy(topic = value, generalError = null) }
    fun onContentChange(value: String) = _uiState.update { it.copy(content = value, generalError = null) }

    fun insertSupportingImageMarker() {
        val marker = "[[NEWS_IMAGES]]"
        _uiState.update { current ->
            if (current.content.contains(marker)) {
                current
            } else {
                val updated = buildString {
                    append(current.content.trimEnd())
                    if (isNotEmpty()) append("\n\n")
                    append(marker)
                    append("\n\n")
                }
                current.copy(content = updated)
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

        val titleError = if (state.title.trim().isEmpty()) "Judul berita wajib diisi." else null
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

        if (listOf(titleError, mainImageError, supportingError).any { it != null }) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    mainImageError = mainImageError,
                    supportingImagesError = supportingError
                )
            }
            return
        }

        val input = NewsUpsertInput(
            title = state.title.trim(),
            author = state.author.trim().takeIf { it.isNotEmpty() },
            releaseDate = state.releaseDate.trim().takeIf { it.isNotEmpty() },
            content = state.content.trim().takeIf { it.isNotEmpty() },
            topic = state.topic.trim().takeIf { it.isNotEmpty() },
            mainImage = state.selectedMainImage,
            supportingImage1 = state.selectedSupportingImage1,
            supportingImage2 = state.selectedSupportingImage2,
            removeSupportingImages = state.removeSupportingImages
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result = if (newsId == null) {
                newsRepository.createNewsArticle(input)
            } else {
                newsRepository.updateNewsArticle(newsId, input)
            }
            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            titleError = result.fieldErrors["judul_berita"]?.firstOrNull(),
                            releaseDateError = result.fieldErrors["tanggal_rilis"]?.firstOrNull(),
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
        val id = newsId ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            when (val result = newsRepository.deleteNewsArticle(id)) {
                is Resource.Success -> _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
                is Resource.Error -> _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
