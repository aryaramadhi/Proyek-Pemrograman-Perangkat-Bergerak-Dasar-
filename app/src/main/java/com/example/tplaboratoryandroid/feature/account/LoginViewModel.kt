package com.example.tplaboratoryandroid.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isSubmitting: Boolean = false,
    val isLoginSuccess: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun submit() {
        val current = _uiState.value
        val trimmedEmail = current.email.trim()
        val emailValidationError = when {
            trimmedEmail.isEmpty() -> "Email wajib diisi."
            !emailRegex.matches(trimmedEmail) -> "Format email tidak valid."
            else -> null
        }
        val passwordValidationError = when {
            current.password.isEmpty() -> "Kata sandi wajib diisi."
            else -> null
        }

        if (emailValidationError != null || passwordValidationError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailValidationError,
                    passwordError = passwordValidationError,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    emailError = null,
                    passwordError = null,
                    generalError = null
                )
            }

            when (val result = authRepository.login(trimmedEmail, current.password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            password = "",
                            isSubmitting = false,
                            isLoginSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            emailError = result.fieldErrors["email"]?.firstOrNull(),
                            passwordError = result.fieldErrors["password"]?.firstOrNull(),
                            generalError = result.message
                        )
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun consumeLoginSuccess() {
        _uiState.update { it.copy(isLoginSuccess = false) }
    }
}
