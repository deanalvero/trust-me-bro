package io.github.deanalvero.nutshop.data.favorites

import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.model.SessionState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

interface FavoritesRepository {
    val favoriteIds: Flow<Set<NutId>>

    suspend fun add(id: NutId)

    suspend fun remove(id: NutId)

    suspend fun clear()
}

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultFavoritesRepository(
    private val dataSource: FavoritesDataSource,
    private val authRepository: AuthRepository
) : FavoritesRepository {
    override val favoriteIds: Flow<Set<NutId>> = authRepository.sessionState.flatMapLatest { state ->
        if (state is SessionState.SignedIn) dataSource.favorites(state.user.username) else flowOf(emptySet())
    }

    override suspend fun add(id: NutId) = update(id, true)

    override suspend fun remove(id: NutId) = update(id, false)

    override suspend fun clear() {
        currentUsername()?.let { dataSource.clear(it) }
    }

    private suspend fun update(id: NutId, favorite: Boolean) {
        currentUsername()?.let { dataSource.setFavorite(it, id, favorite) }
    }

    private fun currentUsername(): String? = (authRepository.sessionState.value as? SessionState.SignedIn)?.user?.username
}
