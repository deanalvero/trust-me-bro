package io.github.deanalvero.nutshop.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.deanalvero.nutshop.core.model.Nut
import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.data.favorites.FavoritesRepository
import io.github.deanalvero.nutshop.data.nuts.NutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val items: List<Nut> = emptyList(),
    val isLoading: Boolean = true
)

class FavoritesViewModel(
    nutRepository: NutRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    val uiState: StateFlow<FavoritesUiState> = combine(nutRepository.nuts, favoritesRepository.favoriteIds) { nuts, favoriteIds ->
        FavoritesUiState(items = nuts.filter { it.id in favoriteIds }, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun onRemoveClick(id: NutId) {
        viewModelScope.launch {
            favoritesRepository.remove(id)
        }
    }
}
