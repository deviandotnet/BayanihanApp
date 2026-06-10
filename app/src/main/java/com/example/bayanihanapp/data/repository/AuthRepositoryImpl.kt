package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto
import com.example.bayanihanapp.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Internal DTO used only for fetching the password_hash column during login.
 */
@Serializable
private data class PasswordHashResponse(
    @SerialName("password_hash")
    val passwordHash: String
)

/**
 * Concrete implementation of [AuthRepository].
 * Handles registration (insert) and login (select password_hash) via Supabase Postgrest.
 */
class AuthRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override suspend fun registerUser(request: RegisterRequestDto): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                supabaseClient.from("user-accounts")
                    .insert(request)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getStoredPasswordHash(email: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = supabaseClient.from("user-accounts")
                    .select {
                        filter {
                            eq("email_address", email)
                        }
                    }
                    .decodeSingle<PasswordHashResponse>()

                Result.success(response.passwordHash)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
