package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.CategoryResponseDto

/**
 * Repository contract for food category operations.
 * Separates the domain layer from the data/infrastructure layer.
 */
interface CategoryRepository {
    /**
     * Fetches all active food categories from the data source.
     * Only retrieves the minimal columns needed for display (id, category_name, icon).
     */
    suspend fun getActiveCategories(): Result<List<CategoryResponseDto>>
}
