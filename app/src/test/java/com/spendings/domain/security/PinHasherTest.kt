package com.spendings.domain.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    private val hasher = PinHasher(iterations = 1_000)
    private val salt = ByteArray(16) { it.toByte() }

    @Test
    fun samePinAndSaltMatch() {
        val hash = hasher.hash("1234", salt)
        assertTrue(hasher.matches("1234", salt, hash))
    }

    @Test
    fun differentPinDoesNotMatch() {
        val hash = hasher.hash("1234", salt)
        assertFalse(hasher.matches("1235", salt, hash))
    }

    @Test
    fun differentSaltDoesNotMatch() {
        val hash = hasher.hash("1234", salt)
        val other = salt.copyOf().also { it[0] = 99 }
        assertFalse(hasher.matches("1234", other, hash))
    }

    @Test
    fun invalidPinIsRejected() {
        val hash = hasher.hash("1234", salt)
        assertFalse(hasher.matches("123", salt, hash))
        assertFalse(hasher.matches("12345", salt, hash))
        assertFalse(hasher.matches("12a4", salt, hash))
        assertFalse(PinRules.isValid(""))
    }
}
