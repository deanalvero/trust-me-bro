package io.github.deanalvero.nutshop.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.deanalvero.nutshop.core.auth.CredentialPolicy
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.model.LoginResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginError {
    INVALID_INPUT,
    INVALID_CREDENTIALS,
    UNAVAILABLE
}

data class LoginUiState(
    val isSubmitting: Boolean = false,
    val error: LoginError? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onSubmit(username: String, password: CharSequence) {
        if (_uiState.value.isSubmitting) return
        val trimmed = username.trim()
        if (!CredentialPolicy.isValidUsername(trimmed) || !CredentialPolicy.isValidPassword(password)) {
            _uiState.update { it.copy(error = LoginError.INVALID_INPUT) }
            return
        }
        _uiState.value = LoginUiState(isSubmitting = true)
        viewModelScope.launch {
            val error = when (authRepository.login(trimmed, password)) {
                is LoginResult.Success -> null
                LoginResult.InvalidCredentials -> LoginError.INVALID_CREDENTIALS
                LoginResult.Unavailable -> LoginError.UNAVAILABLE
            }
            _uiState.value = LoginUiState(error = error)
        }
    }
}
