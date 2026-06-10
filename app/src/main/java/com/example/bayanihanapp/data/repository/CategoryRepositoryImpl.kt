package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.data.model.CategoryResponseDto
import com.example.bayanihanapp.domain.repository.CategoryRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [CategoryRepository].
 * Fetches active food categories from the Supabase "food-categories" table
 * with explicit column selection to minimize network payload.
 */
class CategoryRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : CategoryRepository {

    override suspend fun getActiveCategories(): Result<List<CategoryResponseDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val categories = supabaseClient.from("food-categories")
                    .select {
                        filter {
                            eq("is_active", true)
                        }
                    }
                    .decodeList<CategoryResponseDto>()

                Result.success(categories)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
