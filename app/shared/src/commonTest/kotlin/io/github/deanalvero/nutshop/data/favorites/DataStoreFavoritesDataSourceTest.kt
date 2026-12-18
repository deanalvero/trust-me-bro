package io.github.deanalvero.nutshop.data.favorites

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.deanalvero.nutshop.core.model.NutId
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.ByteString.Companion.encodeUtf8
import okio.FileSystem
import okio.Path

class DataStoreFavoritesDataSourceTest {
    private val directory: Path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "nutshop-test-${Uuid.random().toHexString()}"
    private val dataStore: DataStore<Preferences> = createFavoritesDataStore((directory / FAVORITES_DATASTORE_FILE).toString())
    private val dataSource = DataStoreFavoritesDataSource(dataStore)

    @AfterTest
    fun tearDown() {
        FileSystem.SYSTEM.deleteRecursively(directory)
    }

    @Test
    fun keepsFavoritesPerUser() = runTest {
        dataSource.setFavorite("hazel.lover", NutId.PECAN, true)
        dataSource.setFavorite("hazel.lover", NutId.CASHEW, true)
        dataSource.setFavorite("hazel.lover", NutId.CASHEW, false)
        dataSource.setFavorite("pecan.fan", NutId.WALNUT, true)
        assertEquals(setOf(NutId.PECAN), dataSource.favorites("hazel.lover").first())
        assertEquals(setOf(NutId.PECAN), dataSource.favorites("Hazel.Lover").first())
        assertEquals(setOf(NutId.WALNUT), dataSource.favorites("pecan.fan").first())
    }

    @Test
    fun clearRemovesOnlyThatUser() = runTest {
        dataSource.setFavorite("hazel.lover", NutId.PECAN, true)
        dataSource.setFavorite("pecan.fan", NutId.WALNUT, true)
        dataSource.clear("hazel.lover")
        assertEquals(emptySet(), dataSource.favorites("hazel.lover").first())
        assertEquals(setOf(NutId.WALNUT), dataSource.favorites("pecan.fan").first())
    }

    @Test
    fun ignoresUnknownNutKeys() = runTest {
        dataStore.edit { preferences -> preferences[keyFor("hazel.lover")] = setOf("pecan", "acorn") }
        assertEquals(setOf(NutId.PECAN), dataSource.favorites("hazel.lover").first())
    }

    @Test
    fun doesNotStoreUsernamesInClear() = runTest {
        dataSource.setFavorite("hazel.lover", NutId.PECAN, true)
        val names = dataStore.data.first().asMap().keys.map { key -> key.name }
        assertEquals(listOf(keyFor("hazel.lover").name), names)
        assertTrue(names.none { name -> "hazel" in name })
    }

    private fun keyFor(username: String): Preferences.Key<Set<String>> =
        stringSetPreferencesKey("favorites_" + username.encodeUtf8().sha256().hex())
}
