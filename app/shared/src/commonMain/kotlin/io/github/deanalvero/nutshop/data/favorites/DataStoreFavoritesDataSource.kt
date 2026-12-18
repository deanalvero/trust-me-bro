package io.github.deanalvero.nutshop.data.favorites

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.deanalvero.nutshop.core.model.NutId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.ByteString.Companion.encodeUtf8
import okio.IOException

class DataStoreFavoritesDataSource(private val dataStore: DataStore<Preferences>) : FavoritesDataSource {
    override fun favorites(username: String): Flow<Set<NutId>> {
        val key = keyFor(username)
        return dataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .map { preferences -> preferences[key].orEmpty().mapNotNull(NutId::fromKey).toSet() }
            .distinctUntilChanged()
    }

    override suspend fun setFavorite(
        username: String,
        id: NutId,
        favorite: Boolean
    ) {
        val key = keyFor(username)
        dataStore.edit { preferences ->
            val current = preferences[key].orEmpty()
            preferences[key] = if (favorite) current + id.key else current - id.key
        }
    }

    override suspend fun clear(username: String) {
        val key = keyFor(username)
        dataStore.edit { preferences -> preferences.remove(key) }
    }

    private fun keyFor(username: String): Preferences.Key<Set<String>> =
        stringSetPreferencesKey("favorites_" + username.lowercase().encodeUtf8().sha256().hex())
}
