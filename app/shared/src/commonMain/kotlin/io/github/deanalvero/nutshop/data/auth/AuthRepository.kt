package io.github.deanalvero.nutshop.data.auth

import io.github.deanalvero.nutshop.model.LoginResult
import io.github.deanalvero.nutshop.model.SessionState
import io.github.deanalvero.nutshop.model.User
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

interface AuthRepository {
    val sessionState: StateFlow<SessionState>

    suspend fun login(username: String, password: CharSequence): LoginResult

    suspend fun logout()
}

class DefaultAuthRepository(
    private val dataSource: AuthDataSource,
    private val sessionStorage: SessionStorage,
    scope: CoroutineScope
) : AuthRepository {
    override val sessionState: StateFlow<SessionState> = sessionStorage.session
        .map { session -> if (session == null) SessionState.SignedOut else SessionState.SignedIn(User(session.username)) }
        .catch { emit(SessionState.SignedOut) }
        .stateIn(scope, SharingStarted.Eagerly, SessionState.Unknown)

    override suspend fun login(username: String, password: CharSequence): LoginResult {
        val result = try {
            dataSource.login(username, password)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            LoginResult.Unavailable
        }
        if (result is LoginResult.Success) {
            sessionStorage.save(result.session)
        }
        return result
    }

    override suspend fun logout() {
        sessionStorage.clear()
    }
}
