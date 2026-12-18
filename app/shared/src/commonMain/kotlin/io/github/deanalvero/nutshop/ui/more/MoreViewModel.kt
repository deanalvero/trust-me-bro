package io.github.deanalvero.nutshop.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.domain.DeleteMyDataUseCase
import io.github.deanalvero.nutshop.model.SessionState
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DeleteDataState {
    IDLE,
    CONFIRMING,
    DELETING,
    FAILED
}

data class MoreUiState(
    val username: String? = null,
    val deleteDataState: DeleteDataState = DeleteDataState.IDLE
)

class MoreViewModel(
    private val authRepository: AuthRepository,
    private val deleteMyData: DeleteMyDataUseCase
) : ViewModel() {
    private val deleteDataState = MutableStateFlow(DeleteDataState.IDLE)

    val uiState: StateFlow<MoreUiState> = combine(authRepository.sessionState, deleteDataState) { session, deleteState ->
        MoreUiState(
            username = (session as? SessionState.SignedIn)?.user?.username,
            deleteDataState = deleteState
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MoreUiState())

    fun onLogoutClick() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun onDeleteDataClick() {
        deleteDataState.value = DeleteDataState.CONFIRMING
    }

    fun onDeleteDataDismiss() {
        if (deleteDataState.value != DeleteDataState.DELETING) {
            deleteDataState.value = DeleteDataState.IDLE
        }
    }

    fun onDeleteDataConfirm() {
        if (deleteDataState.value == DeleteDataState.DELETING) return
        deleteDataState.value = DeleteDataState.DELETING
        viewModelScope.launch {
            try {
                deleteMyData()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (failure: Exception) {
                deleteDataState.value = DeleteDataState.FAILED
            }
        }
    }
}
