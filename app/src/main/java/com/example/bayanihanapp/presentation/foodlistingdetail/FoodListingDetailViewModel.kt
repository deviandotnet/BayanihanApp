package com.example.bayanihanapp.presentation.foodlistingdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.bayanihanapp.presentation.navigation.FoodListingDetailRoute
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FoodListingDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val routeData = savedStateHandle.toRoute<FoodListingDetailRoute>()

    private val _state = MutableStateFlow<FoodListingDetailState>(
        FoodListingDetailState.Content(
            listing = routeData,
            quantity = 1,
            calculatedPrice = getBasePrice(routeData)
        )
    )
    val state: StateFlow<FoodListingDetailState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<FoodListingDetailEvent>()
    val events = _events.asSharedFlow()

    private fun getBasePrice(route: FoodListingDetailRoute): Double {
        return if (route.isDiscounted) {
            route.originalPrice * (1.0 - (route.discountPercentage / 100.0))
        } else {
            route.originalPrice
        }
    }

    fun onAction(action: FoodListingDetailAction) {
        val currentState = _state.value as? FoodListingDetailState.Content ?: return
        
        when (action) {
            FoodListingDetailAction.OnDecreaseQuantity -> {
                if (currentState.quantity > 1) {
                    val newQty = currentState.quantity - 1
                    _state.update {
                        currentState.copy(
                            quantity = newQty,
                            calculatedPrice = getBasePrice(currentState.listing) * newQty
                        )
                    }
                }
            }
            FoodListingDetailAction.OnIncreaseQuantity -> {
                val newQty = currentState.quantity + 1
                _state.update {
                    currentState.copy(
                        quantity = newQty,
                        calculatedPrice = getBasePrice(currentState.listing) * newQty
                    )
                }
            }
            FoodListingDetailAction.OnAddToBasketClicked -> {
                viewModelScope.launch {
                    _state.update { currentState.copy(isAddingToBasket = true) }
                    kotlinx.coroutines.delay(1000)
                    _state.update { currentState.copy(isAddingToBasket = false) }
                    _events.emit(FoodListingDetailEvent.ShowBasketSuccess)
                }
            }
            FoodListingDetailAction.OnBackClicked -> {
                viewModelScope.launch {
                    _events.emit(FoodListingDetailEvent.NavigateBack)
                }
            }
        }
    }
}
