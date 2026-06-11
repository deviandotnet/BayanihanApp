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
 * Internal DTO used only for fetching the password_hash column and role during login.
 */
@Serializable
private data class LoginResponseDto(
    @SerialName("password_hash")
    val passwordHash: String,
    @SerialName("roles-user-accounts")
    val rolesJoin: List<com.example.bayanihanapp.data.model.RoleUserAccountJoinDto> = emptyList()
)

/**
 * Concrete implementation of [AuthRepository].
 * Handles registration (insert) and login (select password_hash) via Supabase Postgrest.
 */
class AuthRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override suspend fun registerUser(request: RegisterRequestDto, roleId: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Insert user and retrieve the generated UUID
                val userResponse = supabaseClient.from("user-accounts")
                    .insert(request) {
                        select() // Instructs Supabase to return the inserted row
                    }.decodeSingle<com.example.bayanihanapp.data.model.UserAccountResponseDto>()

                // 2. Insert the role assignment
                val roleDto = com.example.bayanihanapp.data.model.RoleUserAccountDto(
                    roleId = roleId,
                    accountId = userResponse.id,
                    createdBy = request.emailAddress // Optional: logging who assigned it
                )

                supabaseClient.from("roles-user-accounts")
                    .insert(roleDto)

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getStoredPasswordHash(email: String): Result<Pair<String, Int?>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = supabaseClient.from("user-accounts")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("password_hash, roles-user-accounts(role_id, roles(role-name))")) {
                        filter {
                            eq("email_address", email)
                        }
                    }
                    .decodeSingle<LoginResponseDto>()

                // Get the first assigned role ID if available
                val roleId = response.rolesJoin.firstOrNull()?.roleId

                Result.success(Pair(response.passwordHash, roleId))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getUserProfile(email: String): Result<com.example.bayanihanapp.data.model.UserProfileDto> {
        return withContext(Dispatchers.IO) {
            try {
                // We use explicitly selected columns to minimize the payload as requested
                val response = supabaseClient.from("user-accounts")
                    .select {
                        filter {
                            eq("email_address", email)
                        }
                    }
                    .decodeSingle<com.example.bayanihanapp.data.model.UserProfileDto>()

                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
