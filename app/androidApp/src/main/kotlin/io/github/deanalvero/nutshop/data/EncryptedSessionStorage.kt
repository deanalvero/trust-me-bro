package io.github.deanalvero.nutshop.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.tink.AeadSerializer
import io.github.deanalvero.nutshop.data.auth.SessionStorage
import io.github.deanalvero.nutshop.model.Session
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class StoredSession(
    val username: String = "",
    val token: String = ""
) {
    override fun toString(): String = "StoredSession(username=$username)"
}

internal object StoredSessionSerializer : Serializer<StoredSession> {
    override val defaultValue: StoredSession = StoredSession()

    override suspend fun readFrom(input: InputStream): StoredSession =
        Json.decodeFromString(StoredSession.serializer(), input.readBytes().decodeToString())

    override suspend fun writeTo(t: StoredSession, output: OutputStream) {
        output.write(Json.encodeToString(StoredSession.serializer(), t).encodeToByteArray())
    }
}

class EncryptedSessionStorage(context: Context) : SessionStorage {
    private val dataStore: DataStore<StoredSession> = DataStoreFactory.create(
        serializer = AeadSerializer(
            aead = SessionAead.create(context),
            wrappedSerializer = StoredSessionSerializer,
            associatedData = ASSOCIATED_DATA.encodeToByteArray()
        ),
        corruptionHandler = ReplaceFileCorruptionHandler { StoredSession() },
        produceFile = { context.dataStoreFile(FILE_NAME) }
    )

    override val session: Flow<Session?> = dataStore.data.map { stored ->
        if (stored.token.isEmpty()) null else Session(stored.username, stored.token)
    }

    override suspend fun save(session: Session) {
        dataStore.updateData { StoredSession(session.username, session.token) }
    }

    override suspend fun clear() {
        dataStore.updateData { StoredSession() }
    }

    private companion object {
        const val FILE_NAME = "session.pb"
        const val ASSOCIATED_DATA = "io.github.deanalvero.nutshop.session"
    }
}
