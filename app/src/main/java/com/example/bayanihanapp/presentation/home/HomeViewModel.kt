package com.example.bayanihanapp.presentation.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Category
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.data.model.FoodListingResponseDto
import com.example.bayanihanapp.domain.repository.AuthRepository
import com.example.bayanihanapp.domain.repository.CategoryRepository
import com.example.bayanihanapp.domain.repository.FoodListingRepository
import com.example.bayanihanapp.presentation.model.CategoryInfo
import com.example.bayanihanapp.presentation.model.FoodDeal
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val categoryRepository: CategoryRepository,
    private val foodListingRepository: FoodListingRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    init {
        _state.update { it.copy(greeting = getDynamicGreeting()) }
        fetchCategories()
        fetchNearbyDeals()
        fetchExpiringSoonDeals()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.FetchProfile -> fetchUserProfile(action.email)
            is HomeAction.FetchCategories -> fetchCategories()
            is HomeAction.FetchNearbyDeals -> fetchNearbyDeals()
            is HomeAction.FetchExpiringSoonDeals -> fetchExpiringSoonDeals()
        }
    }

    private fun fetchUserProfile(email: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            authRepository.getUserProfile(email)
                .onSuccess { profile ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            userName = profile.fullName,
                            avatarUrl = profile.avatarUrl
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed to load profile: ${error.message}",
                            userName = "User" // Fallback
                        )
                    }
                }
        }
    }

    /**
     * Fetches active categories from Supabase and maps them to UI models.
     * Each category name is mapped to a relevant Material Icon.
     */
    private fun fetchCategories() {
        viewModelScope.launch {
            _state.update { it.copy(isCategoriesLoading = true, categoriesError = null) }

            categoryRepository.getActiveCategories()
                .onSuccess { dtoList ->
                    val categoryInfoList = dtoList.map { dto ->
                        CategoryInfo(
                            id = dto.id,
                            name = dto.categoryName,
                            icon = mapCategoryIcon(dto.categoryName)
                        )
                    }
                    _state.update {
                        it.copy(
                            isCategoriesLoading = false,
                            categories = categoryInfoList
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isCategoriesLoading = false,
                            categoriesError = "Failed to load categories: ${error.message}"
                        )
                    }
                }
        }
    }

    /**
     * Fetches 6 randomized active food listings from Supabase
     * and maps them to [FoodDeal] UI models for the Nearby Deals section.
     */
    private fun fetchNearbyDeals() {
        viewModelScope.launch {
            _state.update { it.copy(isDealsLoading = true, dealsError = null) }

            foodListingRepository.getRandomActiveListings(limit = 6)
                .onSuccess { dtoList ->
                    val deals = dtoList.map { dto -> mapDtoToFoodDeal(dto) }
                    _state.update {
                        it.copy(
                            isDealsLoading = false,
                            nearbyDeals = deals
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isDealsLoading = false,
                            dealsError = "Failed to load deals: ${error.message}"
                        )
                    }
                }
        }
    }

    /**
     * Fetches 6 randomized active food listings expiring within 25 days
     * and maps them to [FoodDeal] UI models for the Expiring Soon section.
     */
    private fun fetchExpiringSoonDeals() {
        viewModelScope.launch {
            _state.update { it.copy(isExpiringSoonLoading = true, expiringSoonError = null) }

            foodListingRepository.getExpiringSoonListings(limit = 6, withinDays = 25)
                .onSuccess { dtoList ->
                    val deals = dtoList.map { dto -> mapDtoToFoodDeal(dto) }
                    _state.update {
                        it.copy(
                            isExpiringSoonLoading = false,
                            expiringSoon = deals
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isExpiringSoonLoading = false,
                            expiringSoonError = "Failed to load expiring deals: ${error.message}"
                        )
                    }
                }
        }
    }

    /**
     * Maps a [FoodListingResponseDto] to a [FoodDeal] UI model.
     * Calculates the discounted price from original price and discount percentage.
     */
    private fun mapDtoToFoodDeal(dto: FoodListingResponseDto): FoodDeal {
        val originalPrice = dto.originalPrice ?: 0.0
        val discountPct = dto.discountPercentage ?: 0.0
        val isDiscounted = dto.isDiscounted == true
        val discountedPrice = if (isDiscounted) {
            originalPrice * (1 - discountPct / 100.0)
        } else {
            originalPrice
        }
        val stock = (dto.quantity ?: 0).toInt()
        
        var expiresInStr: String? = null
        var isExpiring = stock <= 2
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                if (!dto.expiresAt.isNullOrBlank()) {
                    val expiresInstant = java.time.Instant.parse(dto.expiresAt)
                    val now = java.time.Instant.now()
                    val duration = java.time.Duration.between(now, expiresInstant)
                    
                    if (duration.toMillis() > 0) {
                        if (duration.toHours() > 48) {
                            expiresInStr = "${duration.toDays()}d left"
                        } else if (duration.toHours() > 0) {
                            expiresInStr = "${duration.toHours()}h left"
                            isExpiring = true
                        } else {
                            expiresInStr = "${duration.toMinutes()}m left"
                            isExpiring = true
                        }
                    } else {
                        expiresInStr = "Expired"
                        isExpiring = true
                    }
                }
            } catch (e: Exception) {}
        }

        return FoodDeal(
            id = dto.id,
            title = dto.title ?: "Untitled Listing",
            description = dto.description ?: "",
            originalPrice = originalPrice,
            discountedPrice = discountedPrice,
            discountPercentage = discountPct,
            stockCount = stock,
            isExpiringSoon = isExpiring,
            imageUrl = dto.pictureRef,
            vendorName = dto.roleUserAccount?.userAccount?.fullName,
            expiresInString = expiresInStr
        )
    }

    /**
     * Maps a category name from the database to the appropriate Material Icon.
     * Falls back to a generic [Icons.Filled.Category] for unknown names.
     */
    private fun mapCategoryIcon(categoryName: String): ImageVector {
        return when (categoryName.lowercase().trim()) {
            "bakery" -> Icons.Filled.BreakfastDining
            "farms" -> Icons.Filled.Eco
            "meals" -> Icons.Filled.Restaurant
            "donation" -> Icons.Filled.Favorite
            "frozen" -> Icons.Filled.AcUnit
            else -> Icons.Filled.Category
        }
    }

    private fun getDynamicGreeting(): String {
        val calendar = Calendar.getInstance()
        val hourOfDay = calendar.get(Calendar.HOUR_OF_DAY)

        return when (hourOfDay) {
            in 0..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
