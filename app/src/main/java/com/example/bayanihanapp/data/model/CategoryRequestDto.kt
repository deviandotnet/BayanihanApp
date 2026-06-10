package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request DTO for creating or modifying a food category in the "food-categories" Supabase table.
 * Only includes the mutable fields needed for insert/update operations.
 */
@Serializable
data class CategoryRequestDto(
    @SerialName("category_name") val categoryName: String,
    @SerialName("description") val description: String? = null,
    @SerialName("icon") val icon: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)
