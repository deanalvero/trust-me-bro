package io.github.deanalvero.nutshop.data.auth

import io.github.deanalvero.nutshop.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionStorage {
    val session: Flow<Session?>

    suspend fun save(session: Session)

    suspend fun clear()
}
