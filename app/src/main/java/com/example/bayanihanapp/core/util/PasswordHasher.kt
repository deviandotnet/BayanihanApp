package com.example.bayanihanapp.core.util

import java.security.MessageDigest

/**
 * Utility object for password hashing operations.
 * Uses SHA-256 to produce a consistent, deterministic hash.
 *
 * Usage:
 *   val hashed = PasswordHasher.hash("myPlainPassword")
 *   val matches = PasswordHasher.verify("myPlainPassword", storedHash)
 */
object PasswordHasher {

    private const val ALGORITHM = "SHA-256"

    /**
     * Hashes a plain-text password using SHA-256.
     * @param plainPassword The raw password string.
     * @return The hex-encoded SHA-256 hash.
     */
    fun hash(plainPassword: String): String {
        val digest = MessageDigest.getInstance(ALGORITHM)
        val hashBytes = digest.digest(plainPassword.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Verifies a plain-text password against a stored hash.
     * @param plainPassword The raw password to check.
     * @param storedHash The previously stored SHA-256 hash.
     * @return true if the hash of [plainPassword] matches [storedHash].
     */
    fun verify(plainPassword: String, storedHash: String): Boolean {
        return hash(plainPassword) == storedHash
    }
}
