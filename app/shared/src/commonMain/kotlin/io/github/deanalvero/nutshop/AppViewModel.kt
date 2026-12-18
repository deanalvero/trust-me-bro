package io.github.deanalvero.nutshop

import androidx.lifecycle.ViewModel
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.model.SessionState
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(authRepository: AuthRepository) : ViewModel() {
    val sessionState: StateFlow<SessionState> = authRepository.sessionState
}
