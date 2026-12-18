package io.github.deanalvero.nutshop.data

import androidx.datastore.dataStoreFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.deanalvero.nutshop.data.auth.SessionStorage
import io.github.deanalvero.nutshop.model.Session
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class EncryptedSessionStorageTest {
    private val storage: SessionStorage = GlobalContext.get().get()

    @Test
    fun storesTheSessionEncryptedAndClearsIt() = runBlocking {
        val token = Uuid.random().toHexString()
        val session = Session(username = "vault.tester", token = token)
        storage.save(session)
        assertEquals(session, storage.session.first())
        val raw = InstrumentationRegistry.getInstrumentation().targetContext.dataStoreFile("session.pb").readBytes().decodeToString()
        assertFalse(raw.contains(token))
        assertFalse(raw.contains("vault.tester"))
        storage.clear()
        assertNull(storage.session.first())
    }
}
