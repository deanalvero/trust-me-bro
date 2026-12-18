package io.github.deanalvero.nutshop.data.auth

import io.github.deanalvero.nutshop.core.auth.CredentialPolicy
import io.github.deanalvero.nutshop.model.LoginResult
import io.github.deanalvero.nutshop.model.Session
import kotlin.uuid.Uuid
import kotlinx.coroutines.delay

class FakeAuthDataSource(private val latencyMillis: Long = 600) : AuthDataSource {
    override suspend fun login(username: String, password: CharSequence): LoginResult {
        delay(latencyMillis)
        if (!CredentialPolicy.isValidUsername(username) || !CredentialPolicy.isValidPassword(password)) {
            return LoginResult.InvalidCredentials
        }
        return LoginResult.Success(Session(username = username, token = Uuid.random().toHexString()))
    }
}
