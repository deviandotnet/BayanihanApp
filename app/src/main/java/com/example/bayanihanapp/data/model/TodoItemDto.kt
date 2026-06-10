package com.example.bayanihanapp.data.model

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for the "todos" table in Supabase.
 * Maps directly to the database schema.
 */
@Serializable
data class TodoItemDto(
    val id: Int,
    val name: String
)
