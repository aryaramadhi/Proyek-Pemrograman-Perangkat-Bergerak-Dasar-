package com.example.tplaboratoryandroid.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.ResearchProject
import com.example.tplaboratoryandroid.domain.repository.AchievementRepository
import com.example.tplaboratoryandroid.domain.repository.NewsRepository
import com.example.tplaboratoryandroid.domain.repository.ResearchRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val researchItems: List<ResearchProject> = emptyList(),
    val newsItems: List<NewsArticle> = emptyList(),
    val achievementItems: List<Achievement> = emptyList(),
    val heroImageUrls: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val hasAnyContent: Boolean
        get() = researchItems.isNotEmpty() || newsItems.isNotEmpty() || achievementItems.isNotEmpty()
}

class HomeViewModel(
    private val researchRepository: ResearchRepository,
    private val newsRepository: NewsRepository,
    private val achievementRepository: AchievementRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        researchRepository.observeResearchProjects(),
        newsRepository.observeNewsArticles(),
        achievementRepository.observeAchievements(),
        isRefreshing,
        errorMessage
    ) { research, news, achievements, loading, error ->
        val heroUrls = buildList {
            research.mapNotNull { it.mainImageUrl?.takeIf(String::isNotBlank) }.take(2).forEach(::add)
            news.mapNotNull { it.mainImageUrl?.takeIf(String::isNotBlank) }.take(2).forEach(::add)
            achievements.mapNotNull { it.mainImageUrl?.takeIf(String::isNotBlank) }.take(1).forEach(::add)
        }.distinct()

        HomeUiState(
            researchItems = research.take(2),
            newsItems = news.take(2),
            achievementItems = achievements.take(5),
            heroImageUrls = heroUrls,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null

            val researchResult = async { researchRepository.refreshResearchProjects() }
            val newsResult = async { newsRepository.refreshNewsArticles() }
            val achievementResult = async { achievementRepository.refreshAchievements() }

            val errors = listOf(
                researchResult.await(),
                newsResult.await(),
                achievementResult.await()
            ).filterIsInstance<Resource.Error>()

            if (errors.size == 3) {
                errorMessage.value = errors.first().message
            } else if (errors.isNotEmpty()) {
                errorMessage.value = errors.first().message
            }
            isRefreshing.value = false
        }
    }
}
