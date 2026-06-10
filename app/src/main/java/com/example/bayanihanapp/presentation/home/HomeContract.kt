package com.example.bayanihanapp.presentation.home

import com.example.bayanihanapp.R

// --- Temporary Domain Models (Hardcoded for now) ---
data class CategoryInfo(
    val id: Int,
    val name: String,
    val iconRes: Int // We'll use drawable resources or material icons
)

data class FoodDeal(
    val id: String,
    val title: String,
    val vendorName: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val stockCount: Int,
    val isExpiringSoon: Boolean,
    val imageUrl: String? = null // Dummy image URL
)

// --- MVI Components ---

data class HomeState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val userLocation: String = "Metro Manila, Philippines", // Hardcoded per user request
    val avatarUrl: String? = null,
    val greeting: String = "Hello",
    val categories: List<CategoryInfo> = emptyList(),
    val nearbyDeals: List<FoodDeal> = emptyList(),
    val expiringSoon: List<FoodDeal> = emptyList(),
    val errorMessage: String? = null
)

sealed interface HomeAction {
    data class FetchProfile(val email: String) : HomeAction
}

sealed interface HomeEvent {
    // e.g., NavigateToSearch, NavigateToDeal
}
