package io.github.deanalvero.nutshop.core

import io.github.deanalvero.nutshop.core.auth.CredentialPolicy
import io.github.deanalvero.nutshop.core.catalog.NutCatalog
import io.github.deanalvero.nutshop.core.model.NutId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreTest {
    @Test
    fun usernameRulesMatchTheLoginScreen() {
        assertTrue(CredentialPolicy.isValidUsername("hazel.lover"))
        assertTrue(CredentialPolicy.isValidUsername("a".repeat(32)))
        assertFalse(CredentialPolicy.isValidUsername("ab"))
        assertFalse(CredentialPolicy.isValidUsername("a".repeat(33)))
        assertFalse(CredentialPolicy.isValidUsername("hazel lover"))
    }

    @Test
    fun passwordLengthIsBounded() {
        assertFalse(CredentialPolicy.isValidPassword("1234567"))
        assertTrue(CredentialPolicy.isValidPassword("12345678"))
        assertTrue(CredentialPolicy.isValidPassword("x".repeat(128)))
        assertFalse(CredentialPolicy.isValidPassword("x".repeat(129)))
    }

    @Test
    fun catalogHasEveryNutOnceAndKeysRoundTrip() {
        assertEquals(NutId.entries.toSet(), NutCatalog.all.map { it.id }.toSet())
        assertEquals(NutId.entries.size, NutCatalog.all.size)
        NutId.entries.forEach { assertEquals(it, NutId.fromKey(it.key)) }
    }
}
