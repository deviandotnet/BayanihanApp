package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Lightweight response DTO for the "food-categories" Supabase table.
 * Only includes the columns needed for display to minimize query payload.
 */
@Serializable
data class CategoryResponseDto(
    @SerialName("id") val id: Int,
    @SerialName("category_name") val categoryName: String,
    @SerialName("icon") val icon: String? = null
)
