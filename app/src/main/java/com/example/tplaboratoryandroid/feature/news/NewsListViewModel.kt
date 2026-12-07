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

data class NewsListUiState(
    val articles: List<NewsArticle> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class NewsListViewModel(
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NewsListUiState> = combine(
        newsRepository.observeNewsArticles(),
        isRefreshing,
        errorMessage
    ) { articles, loading, error ->
        NewsListUiState(
            articles = articles,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NewsListUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val result = newsRepository.refreshNewsArticles()) {
                is Resource.Error -> errorMessage.value = result.message
                is Resource.Success, Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }
}
