package io.github.deanalvero.nutshop.fakes

import io.github.deanalvero.nutshop.data.auth.SessionStorage
import io.github.deanalvero.nutshop.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSessionStorage(initial: Session? = null) : SessionStorage {
    private val state = MutableStateFlow(initial)
    override val session: StateFlow<Session?> = state

    override suspend fun save(session: Session) {
        state.value = session
    }

    override suspend fun clear() {
        state.value = null
    }
}
