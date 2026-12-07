package com.example.tplaboratoryandroid.feature.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewsDetailUiState(
    val article: NewsArticle? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class NewsDetailViewModel(
    private val newsId: Int,
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NewsDetailUiState> = combine(
        newsRepository.observeNewsArticle(newsId),
        isRefreshing,
        errorMessage
    ) { article, loading, error ->
        NewsDetailUiState(
            article = article,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NewsDetailUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val result = newsRepository.fetchNewsArticleDetail(newsId)) {
                is Resource.Error -> errorMessage.value = result.message
                is Resource.Success, Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }
}
