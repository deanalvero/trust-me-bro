package io.github.deanalvero.nutshop.domain

import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.data.favorites.FavoritesRepository

class DeleteMyDataUseCase(
    private val favoritesRepository: FavoritesRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        favoritesRepository.clear()
        authRepository.logout()
    }
}
