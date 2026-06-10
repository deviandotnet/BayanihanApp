package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.data.model.TodoItemDto
import com.example.bayanihanapp.domain.model.TodoItem
import com.example.bayanihanapp.domain.repository.TodoRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [TodoRepository].
 * Fetches data from the Supabase "todos" table and maps DTOs to domain models.
 */
class TodoRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : TodoRepository {

    override suspend fun getTodos(): Result<List<TodoItem>> {
        return withContext(Dispatchers.IO) {
            try {
                val dtos = supabaseClient.from("todos")
                    .select()
                    .decodeList<TodoItemDto>()

                val items = dtos.map { dto ->
                    TodoItem(id = dto.id, name = dto.name)
                }
                Result.success(items)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
