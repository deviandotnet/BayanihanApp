package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.data.model.RegisterRequestDto
import com.example.bayanihanapp.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [AuthRepository].
 * Inserts a new user record into the "user-accounts" table via Supabase Postgrest.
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
}
