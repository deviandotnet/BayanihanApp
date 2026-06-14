package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto
import com.example.bayanihanapp.data.model.UserProfileDto

data class AuthResult(
    val roleId: Int?,
    val accountId: String,
    val roleUserAccountId: String?
)

/**
 * Repository contract for authentication operations.
 */
interface AuthRepository {
    suspend fun registerUser(request: RegisterRequestDto, roleId: Int): Result<Unit>

    /**
     * Authenticates the user by verifying the password hash, then retrieves their role details.
     * @return Result containing AuthResult on success, or an error if authentication fails.
     */
    suspend fun authenticateUser(email: String, rawPassword: String): Result<AuthResult>

    /**
     * Retrieves the minimal user profile data required for the Home Screen.
     */
    suspend fun getUserProfile(email: String): Result<UserProfileDto>
}
