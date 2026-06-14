package com.example.bayanihanapp.presentation.foodlistingdetail

import com.example.bayanihanapp.presentation.navigation.FoodListingDetailRoute

sealed interface FoodListingDetailState {
    object Loading : FoodListingDetailState
    
    data class Content(
        val listing: FoodListingDetailRoute,
        val quantity: Int = 1,
        val calculatedPrice: Double = 0.0,
        val availableStock: Long = 0,
        val isAddingToBasket: Boolean = false
    ) : FoodListingDetailState
    
    data class Error(val message: String) : FoodListingDetailState
}

sealed interface FoodListingDetailAction {
    object OnIncreaseQuantity : FoodListingDetailAction
    object OnDecreaseQuantity : FoodListingDetailAction
    object OnAddToBasketClicked : FoodListingDetailAction
    object OnViewBasketClicked : FoodListingDetailAction
    object OnBackClicked : FoodListingDetailAction
}

sealed interface FoodListingDetailEvent {
    object NavigateBack : FoodListingDetailEvent
    object ShowBasketSuccess : FoodListingDetailEvent
    object NavigateToBasket : FoodListingDetailEvent
    object NavigateToProfileForAuth : FoodListingDetailEvent
    data class ShowSnackbar(val message: String) : FoodListingDetailEvent
}
