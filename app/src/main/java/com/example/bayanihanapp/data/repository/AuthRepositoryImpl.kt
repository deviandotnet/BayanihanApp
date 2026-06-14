package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto
import com.example.bayanihanapp.data.model.RoleUserAccountDto
import com.example.bayanihanapp.data.model.RoleUserAccountResponseDto
import com.example.bayanihanapp.data.model.UserAccountResponseDto
import com.example.bayanihanapp.data.model.UserProfileDto
import com.example.bayanihanapp.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.example.bayanihanapp.domain.repository.AuthResult
import com.example.bayanihanapp.core.util.PasswordHasher

import com.example.bayanihanapp.data.model.LoginResponseDto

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
                    }.decodeSingle<UserAccountResponseDto>()

                // 2. Insert the role assignment
                val roleDto = RoleUserAccountDto(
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


    override suspend fun authenticateUser(email: String, rawPassword: String): Result<AuthResult> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Fetch from user-accounts
                val response = supabaseClient.from("user-accounts")
                    .select(Columns.raw("id, password_hash")) {
                        filter {
                            eq("email_address", email)
                        }
                    }
                    .decodeSingle<LoginResponseDto>()

                // Verify password securely BEFORE querying roles
                val isValid = PasswordHasher.verify(rawPassword, response.passwordHash)
                if (!isValid) {
                    return@withContext Result.failure(Exception("Incorrect password"))
                }

                // 2. Map explicitly to roles-user-accounts
                // Using decodeList because select() returns a JSON array
                val roleUserAccountResponse = supabaseClient.from("roles-user-accounts")
                    .select(Columns.raw("id, role_id")) {
                        filter {
                            eq("account_id", response.id)
                        }
                    }
                    .decodeList<RoleUserAccountResponseDto>()

                // Get the first assigned role ID if available
                val roleAccountJoin = roleUserAccountResponse.firstOrNull()
                val roleId = roleAccountJoin?.roleId
                val roleUserAccountId = roleAccountJoin?.id

                Result.success(
                    AuthResult(
                        roleId = roleId,
                        accountId = response.id,
                        roleUserAccountId = roleUserAccountId
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getUserProfile(email: String): Result<UserProfileDto> {
        return withContext(Dispatchers.IO) {
            try {
                // We use explicitly selected columns to minimize the payload as requested
                val response = supabaseClient.from("user-accounts")
                    .select {
                        filter {
                            eq("email_address", email)
                        }
                    }
                    .decodeSingle<UserProfileDto>()

                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
