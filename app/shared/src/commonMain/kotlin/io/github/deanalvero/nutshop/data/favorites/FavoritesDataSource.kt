package io.github.deanalvero.nutshop.data.favorites

import io.github.deanalvero.nutshop.core.model.NutId
import kotlinx.coroutines.flow.Flow

interface FavoritesDataSource {
    fun favorites(username: String): Flow<Set<NutId>>

    suspend fun setFavorite(
        username: String,
        id: NutId,
        favorite: Boolean
    )

    suspend fun clear(username: String)
}
