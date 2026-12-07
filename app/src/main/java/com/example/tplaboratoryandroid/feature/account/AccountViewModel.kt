package com.example.tplaboratoryandroid.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.AdminSession
import com.example.tplaboratoryandroid.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val session: AdminSession? = null,
    val isSyncingProfile: Boolean = false,
    val isLoggingOut: Boolean = false,
    val statusMessage: String? = null
)

class AccountViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val isSyncingProfile = MutableStateFlow(false)
    private val isLoggingOut = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AccountUiState> = combine(
        authRepository.sessionFlow,
        isSyncingProfile,
        isLoggingOut,
        statusMessage
    ) { session, syncing, loggingOut, message ->
        AccountUiState(
            session = session,
            isSyncingProfile = syncing,
            isLoggingOut = loggingOut,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountUiState()
    )

    init {
        viewModelScope.launch {
            authRepository.sessionFlow
                .map { it?.accessToken }
                .distinctUntilChanged()
                .collect { token ->
                    if (!token.isNullOrBlank()) {
                        refreshProfile()
                    }
                }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            isSyncingProfile.value = true
            statusMessage.value = null
            when (val result = authRepository.fetchCurrentAdmin()) {
                is Resource.Error -> {
                    // 401 already clears local session inside AuthRepositoryImpl.
                    if (result.httpCode != 401) {
                        statusMessage.value = result.message
                    }
                }
                is Resource.Success, Resource.Loading -> Unit
            }
            isSyncingProfile.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            isLoggingOut.value = true
            statusMessage.value = null
            when (val result = authRepository.logout()) {
                is Resource.Success -> Unit
                is Resource.Error -> {
                    if (result.httpCode == null) {
                        authRepository.clearLocalSession()
                    } else {
                        statusMessage.value = result.message
                    }
                }
                Resource.Loading -> Unit
            }
            isLoggingOut.value = false
        }
    }
}
