package com.spendings.domain.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject

/**
 * Stores only a slow hash of the PIN. The PIN itself is never written to disk.
 */
class PinHasher @Inject constructor() {
    private var iterations: Int = DEFAULT_ITERATIONS

    constructor(iterations: Int) : this() {
        this.iterations = iterations
    }
    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }

    fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, HASH_BITS)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun matches(pin: String, salt: ByteArray, expected: ByteArray): Boolean {
        if (!PinRules.isValid(pin) || salt.isEmpty() || expected.isEmpty()) return false
        return MessageDigest.isEqual(hash(pin, salt), expected)
    }

    companion object {
        const val DEFAULT_ITERATIONS = 100_000
        private const val SALT_BYTES = 16
        private const val HASH_BITS = 256
    }
}
