package io.github.deanalvero.nutshop.fakes

import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.data.favorites.FavoritesDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryFavoritesDataSource : FavoritesDataSource {
    private val state = MutableStateFlow<Map<String, Set<NutId>>>(emptyMap())
    var failOnClear: Boolean = false

    override fun favorites(username: String): Flow<Set<NutId>> = state.map { it[username].orEmpty() }

    override suspend fun setFavorite(
        username: String,
        id: NutId,
        favorite: Boolean
    ) {
        state.update { all ->
            val current = all[username].orEmpty()
            all + (username to if (favorite) current + id else current - id)
        }
    }

    override suspend fun clear(username: String) {
        check(!failOnClear) { "Favorites storage unavailable" }
        state.update { it - username }
    }
}
