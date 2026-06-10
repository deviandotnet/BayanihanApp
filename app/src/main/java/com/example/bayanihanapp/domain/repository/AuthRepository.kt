package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto

/**
 * Repository contract for authentication operations.
 */
interface AuthRepository {
    suspend fun registerUser(request: RegisterRequestDto): Result<Unit>

    /**
     * Authenticates a user by email.
     * Returns the stored password hash on success, or failure if user not found.
     */
    suspend fun getStoredPasswordHash(email: String): Result<String>
}
