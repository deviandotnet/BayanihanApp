package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto

/**
 * Repository contract for authentication operations.
 */
interface AuthRepository {
    suspend fun registerUser(request: RegisterRequestDto): Result<Unit>
}
