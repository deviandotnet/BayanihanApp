package com.example.bayanihanapp.presentation.home

import com.example.bayanihanapp.presentation.model.CategoryInfo
import com.example.bayanihanapp.presentation.model.FoodDeal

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
