package io.github.deanalvero.nutshop.core.auth

object CredentialPolicy {
    const val MAX_USERNAME_LENGTH = 32
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 128
    private val usernamePattern = Regex("^[A-Za-z0-9._-]{3,$MAX_USERNAME_LENGTH}$")

    fun isValidUsername(username: String): Boolean = usernamePattern.matches(username)

    fun isValidPassword(password: CharSequence): Boolean = password.length in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH
}
