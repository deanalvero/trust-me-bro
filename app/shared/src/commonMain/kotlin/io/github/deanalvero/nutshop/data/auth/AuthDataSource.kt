package io.github.deanalvero.nutshop.data.auth

import io.github.deanalvero.nutshop.model.LoginResult

interface AuthDataSource {
    suspend fun login(username: String, password: CharSequence): LoginResult
}
