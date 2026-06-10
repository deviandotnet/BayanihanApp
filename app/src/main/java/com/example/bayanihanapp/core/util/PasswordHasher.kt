package com.example.bayanihanapp.core.util

import at.favre.lib.crypto.bcrypt.BCrypt

/**
 * Utility object for password verification using Bcrypt.
 * Since the Supabase Postgres trigger handles hashing on the backend
 * using the pgcrypto crypt() function (which generates bcrypt hashes),
 * the Android app only needs to verify the plain input against the
 * stored hash during login.
 */
object PasswordHasher {

    /**
     * Verifies a plain-text password against a stored bcrypt hash.
     * @param plainPassword The raw password typed by the user.
     * @param storedHash The bcrypt hash stored in the database.
     * @return true if the password matches the hash.
     */
    fun verify(plainPassword: String, storedHash: String): Boolean {
        // Handle edge cases where stored hash might be null or improperly formatted
        if (storedHash.isBlank() || plainPassword.isBlank()) return false
        
        return try {
            val result = BCrypt.verifyer().verify(plainPassword.toCharArray(), storedHash.toByteArray())
            result.verified
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
