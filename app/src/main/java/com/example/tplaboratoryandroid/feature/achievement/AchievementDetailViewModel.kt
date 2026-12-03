package com.example.tplaboratoryandroid.feature.achievement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AchievementDetailUiState(
    val achievement: Achievement? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class AchievementDetailViewModel(
    private val achievementId: Int,
    private val achievementRepository: AchievementRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AchievementDetailUiState> = combine(
        achievementRepository.observeAchievement(achievementId),
        isRefreshing,
        errorMessage
    ) { item, loading, error ->
        AchievementDetailUiState(
            achievement = item,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AchievementDetailUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val result = achievementRepository.fetchAchievementDetail(achievementId)) {
                is Resource.Error -> errorMessage.value = result.message
                is Resource.Success, Resource.Loading -> Unit
            }
            isRefreshing.value = false
        }
    }
}
