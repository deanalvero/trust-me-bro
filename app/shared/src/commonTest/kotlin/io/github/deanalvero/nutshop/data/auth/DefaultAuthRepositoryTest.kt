package io.github.deanalvero.nutshop.data.auth

import io.github.deanalvero.nutshop.fakes.FakeSessionStorage
import io.github.deanalvero.nutshop.model.LoginResult
import io.github.deanalvero.nutshop.model.Session
import io.github.deanalvero.nutshop.model.SessionState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAuthRepositoryTest {
    private fun TestScope.repository(dataSource: AuthDataSource, storage: SessionStorage): DefaultAuthRepository =
        DefaultAuthRepository(dataSource, storage, backgroundScope + UnconfinedTestDispatcher(testScheduler))

    @Test
    fun mapsDataSourceFailuresToUnavailable() = runTest {
        val storage = FakeSessionStorage()
        val repository = repository(FailingAuthDataSource(), storage)
        assertEquals(LoginResult.Unavailable, repository.login("hazel.lover", "correct horse"))
        assertNull(storage.session.first())
        assertEquals(SessionState.SignedOut, repository.sessionState.value)
    }

    @Test
    fun doesNotStoreASessionForRejectedCredentials() = runTest {
        val storage = FakeSessionStorage()
        val repository = repository(FakeAuthDataSource(latencyMillis = 0), storage)
        assertEquals(LoginResult.InvalidCredentials, repository.login("hazel lover", "correct horse"))
        assertNull(storage.session.first())
    }

    @Test
    fun unreadableSessionMeansSignedOut() = runTest {
        val repository = repository(FakeAuthDataSource(latencyMillis = 0), UnreadableSessionStorage())
        assertEquals(SessionState.SignedOut, repository.sessionState.value)
    }

    private class FailingAuthDataSource : AuthDataSource {
        override suspend fun login(username: String, password: CharSequence): LoginResult = throw IllegalStateException("Backend down")
    }

    private class UnreadableSessionStorage : SessionStorage {
        override val session: Flow<Session?> = flow { throw IllegalStateException("Keyset unavailable") }

        override suspend fun save(session: Session) = Unit

        override suspend fun clear() = Unit
    }
}
