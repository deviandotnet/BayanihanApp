package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto

/**
 * Repository contract for authentication operations.
 */
interface AuthRepository {
    suspend fun registerUser(request: RegisterRequestDto, roleId: Int): Result<Unit>

    /**
     * Authenticates a user by email.
     * Returns the stored password hash and the role ID on success, or failure if user not found.
     */
    suspend fun getStoredPasswordHash(email: String): Result<Pair<String, Int?>>

    /**
     * Retrieves the minimal user profile data required for the Home Screen.
     */
    suspend fun getUserProfile(email: String): Result<com.example.bayanihanapp.data.model.UserProfileDto>
}
