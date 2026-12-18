package io.github.deanalvero.nutshop.ui

import app.cash.turbine.test
import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.data.auth.DefaultAuthRepository
import io.github.deanalvero.nutshop.data.auth.FakeAuthDataSource
import io.github.deanalvero.nutshop.data.favorites.DefaultFavoritesRepository
import io.github.deanalvero.nutshop.data.nuts.CatalogNutRepository
import io.github.deanalvero.nutshop.fakes.FakeSessionStorage
import io.github.deanalvero.nutshop.fakes.InMemoryFavoritesDataSource
import io.github.deanalvero.nutshop.model.Session
import io.github.deanalvero.nutshop.model.SessionState
import io.github.deanalvero.nutshop.ui.favorites.FavoritesViewModel
import io.github.deanalvero.nutshop.ui.login.LoginError
import io.github.deanalvero.nutshop.ui.login.LoginViewModel
import io.github.deanalvero.nutshop.ui.more.DeleteDataState
import io.github.deanalvero.nutshop.ui.more.MoreViewModel
import io.github.deanalvero.nutshop.ui.nuts.NutsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class NutshopViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.graph(session: Session? = null): TestGraph {
        val storage = FakeSessionStorage(session)
        val auth = DefaultAuthRepository(
            FakeAuthDataSource(latencyMillis = 0),
            storage,
            backgroundScope + UnconfinedTestDispatcher(testScheduler)
        )
        val dataSource = InMemoryFavoritesDataSource()
        val favorites = DefaultFavoritesRepository(dataSource, auth)
        return TestGraph(auth, favorites, dataSource)
    }

    @Test
    fun rejectsMalformedInputWithoutCallingTheRepository() = runTest(dispatcher) {
        val graph = graph()
        val viewModel = LoginViewModel(graph.auth)
        viewModel.onSubmit("ab", "short")
        assertEquals(LoginError.INVALID_INPUT, viewModel.uiState.value.error)
        advanceUntilIdle()
        assertEquals(SessionState.SignedOut, graph.auth.sessionState.value)
    }

    @Test
    fun signsInWithWellFormedCredentials() = runTest(dispatcher) {
        val graph = graph()
        val viewModel = LoginViewModel(graph.auth)
        viewModel.onSubmit("  hazel.lover ", "correct horse")
        assertTrue(viewModel.uiState.value.isSubmitting)
        advanceUntilIdle()
        assertEquals(null, viewModel.uiState.value.error)
        assertEquals("hazel.lover", (graph.auth.sessionState.value as SessionState.SignedIn).user.username)
    }

    @Test
    fun togglesFavoritesFromTheCatalog() = runTest(dispatcher) {
        val graph = graph(Session("hazel.lover", "t"))
        val nuts = NutsViewModel(CatalogNutRepository(), graph.favorites)
        val favorites = FavoritesViewModel(CatalogNutRepository(), graph.favorites)
        nuts.uiState.test {
            assertTrue(awaitItem().isLoading)
            val loaded = awaitItem()
            assertEquals(10, loaded.items.size)
            nuts.onFavoriteClick(loaded.items.first { it.nut.id == NutId.PECAN })
            assertTrue(awaitItem().items.first { it.nut.id == NutId.PECAN }.isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
        favorites.uiState.test {
            skipItems(1)
            assertEquals(listOf(NutId.PECAN), awaitItem().items.map { it.id })
            favorites.onRemoveClick(NutId.PECAN)
            assertEquals(emptyList(), awaitItem().items)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun logoutSignsOutAndHidesFavorites() = runTest(dispatcher) {
        val graph = graph(Session("hazel.lover", "t"))
        graph.favorites.add(NutId.WALNUT)
        val more = MoreViewModel(graph.auth, graph.deleteMyData)
        more.uiState.test {
            skipItems(1)
            assertEquals("hazel.lover", awaitItem().username)
            more.onLogoutClick()
            assertEquals(null, awaitItem().username)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(SessionState.SignedOut, graph.auth.sessionState.value)
        graph.favorites.favoriteIds.test {
            assertEquals(emptySet(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteMyDataNeedsConfirmationAndCanBeCancelled() = runTest(dispatcher) {
        val graph = graph(Session("hazel.lover", "t"))
        graph.favorites.add(NutId.CASHEW)
        val more = MoreViewModel(graph.auth, graph.deleteMyData)
        more.uiState.test {
            skipItems(2)
            more.onDeleteDataClick()
            assertEquals(DeleteDataState.CONFIRMING, awaitItem().deleteDataState)
            more.onDeleteDataDismiss()
            assertEquals(DeleteDataState.IDLE, awaitItem().deleteDataState)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(setOf(NutId.CASHEW), graph.favoritesDataSource.favorites("hazel.lover").first())
        assertTrue(graph.auth.sessionState.value is SessionState.SignedIn)
    }

    @Test
    fun deleteMyDataClearsOnlyTheCurrentUserAndSignsOut() = runTest(dispatcher) {
        val graph = graph(Session("hazel.lover", "t"))
        graph.favoritesDataSource.setFavorite("pecan.fan", NutId.PECAN, true)
        graph.favorites.add(NutId.CASHEW)
        val more = MoreViewModel(graph.auth, graph.deleteMyData)
        more.uiState.test {
            skipItems(2)
            more.onDeleteDataClick()
            skipItems(1)
            more.onDeleteDataConfirm()
            assertEquals(DeleteDataState.DELETING, awaitItem().deleteDataState)
            assertEquals(null, awaitItem().username)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(SessionState.SignedOut, graph.auth.sessionState.value)
        assertEquals(emptySet(), graph.favoritesDataSource.favorites("hazel.lover").first())
        assertEquals(setOf(NutId.PECAN), graph.favoritesDataSource.favorites("pecan.fan").first())
    }

    @Test
    fun deleteMyDataFailureKeepsTheUserSignedIn() = runTest(dispatcher) {
        val graph = graph(Session("hazel.lover", "t"))
        graph.favorites.add(NutId.CASHEW)
        graph.favoritesDataSource.failOnClear = true
        val more = MoreViewModel(graph.auth, graph.deleteMyData)
        more.uiState.test {
            skipItems(2)
            more.onDeleteDataClick()
            skipItems(1)
            more.onDeleteDataConfirm()
            assertEquals(DeleteDataState.DELETING, awaitItem().deleteDataState)
            assertEquals(DeleteDataState.FAILED, awaitItem().deleteDataState)
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(graph.auth.sessionState.value is SessionState.SignedIn)
        assertEquals(setOf(NutId.CASHEW), graph.favoritesDataSource.favorites("hazel.lover").first())
    }
}
