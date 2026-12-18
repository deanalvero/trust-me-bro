package io.github.deanalvero.nutshop.model

data class User(val username: String)

data class Session(
    val username: String,
    val token: String
) {
    override fun toString(): String = "Session(username=$username)"
}

sealed interface SessionState {
    data object Unknown : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val user: User) : SessionState
}

sealed interface LoginResult {
    data class Success(val session: Session) : LoginResult
    data object InvalidCredentials : LoginResult
    data object Unavailable : LoginResult
}
