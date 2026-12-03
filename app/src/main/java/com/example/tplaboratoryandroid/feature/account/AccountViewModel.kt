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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val session: AdminSession? = null,
    val isLoggingOut: Boolean = false,
    val statusMessage: String? = null
)

class AccountViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val isLoggingOut = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AccountUiState> = combine(
        authRepository.sessionFlow,
        isLoggingOut,
        statusMessage
    ) { session, loggingOut, message ->
        AccountUiState(
            session = session,
            isLoggingOut = loggingOut,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountUiState()
    )

    fun logout() {
        viewModelScope.launch {
            isLoggingOut.value = true
            statusMessage.value = null
            when (val result = authRepository.logout()) {
                is Resource.Success -> Unit
                is Resource.Error -> {
                    // Clear local session if token is invalid or user explicitly logged out offline.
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
