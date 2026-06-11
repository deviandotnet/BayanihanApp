package com.example.bayanihanapp.presentation.discover

import com.example.bayanihanapp.presentation.model.CategoryInfo
import com.example.bayanihanapp.presentation.model.FoodDeal

data class DiscoverState(
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val categories: List<CategoryInfo> = emptyList(),
    val listings: List<FoodDeal> = emptyList(),
    val isLoading: Boolean = true,
    val isPaginating: Boolean = false,
    val endReached: Boolean = false,
    val errorMessage: String? = null,
    val page: Int = 0
)

sealed interface DiscoverAction {
    data class UpdateSearchQuery(val query: String) : DiscoverAction
    data object PerformSearch : DiscoverAction
    data class SelectCategory(val categoryId: Int?) : DiscoverAction
    data object LoadNextPage : DiscoverAction
}

sealed interface DiscoverEvent {
    // Left empty since navigation is typically handled by callbacks, but we can add one-shot events here if needed.
}
