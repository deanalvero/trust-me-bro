package io.github.deanalvero.nutshop.ui.nuts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.deanalvero.nutshop.core.model.Nut
import io.github.deanalvero.nutshop.data.favorites.FavoritesRepository
import io.github.deanalvero.nutshop.data.nuts.NutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NutItem(
    val nut: Nut,
    val isFavorite: Boolean
)

data class NutsUiState(
    val items: List<NutItem> = emptyList(),
    val isLoading: Boolean = true
)

class NutsViewModel(
    nutRepository: NutRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    val uiState: StateFlow<NutsUiState> = combine(nutRepository.nuts, favoritesRepository.favoriteIds) { nuts, favoriteIds ->
        NutsUiState(items = nuts.map { NutItem(it, it.id in favoriteIds) }, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutsUiState())

    fun onFavoriteClick(item: NutItem) {
        viewModelScope.launch {
            if (item.isFavorite) {
                favoritesRepository.remove(item.nut.id)
            } else {
                favoritesRepository.add(item.nut.id)
            }
        }
    }
}
