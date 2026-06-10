package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.domain.model.TodoItem

/**
 * Repository contract for Todo operations.
 * Defined in the domain layer so the data layer can be swapped without affecting business logic.
 */
interface TodoRepository {
    suspend fun getTodos(): Result<List<TodoItem>>
}
