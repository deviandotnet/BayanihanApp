package com.example.bayanihanapp.presentation.discover

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.data.model.FoodListingResponseDto
import com.example.bayanihanapp.domain.repository.CategoryRepository
import com.example.bayanihanapp.domain.repository.FoodListingRepository
import com.example.bayanihanapp.presentation.model.CategoryInfo
import com.example.bayanihanapp.presentation.model.FoodDeal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DiscoverViewModel(
    private val categoryRepository: CategoryRepository,
    private val foodListingRepository: FoodListingRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DiscoverState())
    val state: StateFlow<DiscoverState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<DiscoverEvent>()
    val events = _events.asSharedFlow()

    private var searchJob: Job? = null
    private val PAGE_SIZE = 20

    init {
        fetchCategories()
        loadListings(reset = true)
    }

    fun onAction(action: DiscoverAction) {
        when (action) {
            is DiscoverAction.UpdateSearchQuery -> {
                _state.update { it.copy(searchQuery = action.query) }
            }
            is DiscoverAction.PerformSearch -> {
                loadListings(reset = true)
            }
            is DiscoverAction.SelectCategory -> {
                _state.update { it.copy(selectedCategoryId = action.categoryId) }
                loadListings(reset = true)
            }
            is DiscoverAction.LoadNextPage -> {
                loadListings(reset = false)
            }
        }
    }

    private fun loadListings(reset: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (reset) {
                _state.update { 
                    it.copy(
                        isLoading = true, 
                        errorMessage = null, 
                        page = 0, 
                        endReached = false,
                        listings = emptyList()
                    ) 
                }
            } else {
                if (_state.value.endReached || _state.value.isPaginating) return@launch
                _state.update { it.copy(isPaginating = true, errorMessage = null) }
            }

            val currentState = _state.value
            val offset = currentState.page * PAGE_SIZE

            foodListingRepository.searchFoodListings(
                query = currentState.searchQuery.ifBlank { null },
                categoryId = currentState.selectedCategoryId,
                limit = PAGE_SIZE,
                offset = offset
            ).onSuccess { results ->
                val newDeals = results.map { mapDtoToFoodDeal(it) }
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPaginating = false,
                        listings = if (reset) newDeals else it.listings + newDeals,
                        page = it.page + 1,
                        endReached = results.isEmpty() || results.size < PAGE_SIZE
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPaginating = false,
                        errorMessage = "Failed to load listings: ${error.message}"
                    )
                }
            }
        }
    }

    private fun fetchCategories() {
        viewModelScope.launch {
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
                        it.copy(categories = categoryInfoList)
                    }
                }
        }
    }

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
}
