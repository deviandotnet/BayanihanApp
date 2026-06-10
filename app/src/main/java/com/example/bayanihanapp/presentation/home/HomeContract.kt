package com.example.bayanihanapp.presentation.home

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * UI model representing a food category for display in the Home screen.
 * Maps from [com.example.bayanihanapp.data.model.CategoryResponseDto].
 * Uses [ImageVector] for Material Icons instead of drawable resource IDs
 * to ensure preview compatibility and modern icon rendering.
 */
data class CategoryInfo(
    val id: Int,
    val name: String,
    val icon: ImageVector
)

/**
 * UI model representing a food deal for display in the Nearby Deals section.
 * Maps from [com.example.bayanihanapp.data.model.FoodListingResponseDto].
 */
data class FoodDeal(
    val id: String,
    val title: String,
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val discountPercentage: Double,
    val stockCount: Int,
    val isExpiringSoon: Boolean,
    val imageUrl: String? = null
)

// --- MVI Components ---

data class HomeState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val userLocation: String = "Metro Manila, Philippines",
    val avatarUrl: String? = null,
    val greeting: String = "Hello",

    // Categories section state
    val categories: List<CategoryInfo> = emptyList(),
    val isCategoriesLoading: Boolean = false,
    val categoriesError: String? = null,

    // Nearby Deals section state
    val nearbyDeals: List<FoodDeal> = emptyList(),
    val isDealsLoading: Boolean = false,
    val dealsError: String? = null,

    // Expiring Soon section state (future Supabase integration)
    val expiringSoon: List<FoodDeal> = emptyList(),
    val isExpiringSoonLoading: Boolean = false,
    val expiringSoonError: String? = null,

    val errorMessage: String? = null
)

sealed interface HomeAction {
    data class FetchProfile(val email: String) : HomeAction
    data object FetchCategories : HomeAction
    data object FetchNearbyDeals : HomeAction
    data object FetchExpiringSoonDeals : HomeAction
}

sealed interface HomeEvent {
    // e.g., NavigateToSearch, NavigateToDeal
}
