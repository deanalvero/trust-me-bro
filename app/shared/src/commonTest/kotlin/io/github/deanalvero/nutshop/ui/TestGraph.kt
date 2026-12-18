package io.github.deanalvero.nutshop.ui

import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.data.favorites.FavoritesRepository
import io.github.deanalvero.nutshop.domain.DeleteMyDataUseCase
import io.github.deanalvero.nutshop.fakes.InMemoryFavoritesDataSource

data class TestGraph(
    val auth: AuthRepository,
    val favorites: FavoritesRepository,
    val favoritesDataSource: InMemoryFavoritesDataSource
) {
    val deleteMyData: DeleteMyDataUseCase = DeleteMyDataUseCase(favorites, auth)
}
