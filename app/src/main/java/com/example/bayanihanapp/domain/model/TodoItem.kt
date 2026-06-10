package com.example.bayanihanapp.domain.model

/**
 * Domain model for a Todo item.
 * This is the clean, UI-agnostic representation used across the domain and presentation layers.
 */
data class TodoItem(
    val id: Int,
    val name: String
)
