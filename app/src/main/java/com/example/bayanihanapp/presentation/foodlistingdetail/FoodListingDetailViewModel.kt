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
import com.example.bayanihanapp.domain.repository.BasketRepository
import com.example.bayanihanapp.domain.model.BasketItem
import com.example.bayanihanapp.data.local.SessionManager

class FoodListingDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val basketRepository: BasketRepository,
    private val sessionManager: SessionManager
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
                if (sessionManager.isGuest()) {
                    viewModelScope.launch {
                        _events.emit(FoodListingDetailEvent.NavigateToProfileForAuth)
                    }
                    return
                }

                viewModelScope.launch {
                    _state.update { currentState.copy(isAddingToBasket = true) }
                    
                    val item = BasketItem(
                        id = currentState.listing.id,
                        title = currentState.listing.title,
                        vendorName = currentState.listing.vendorName,
                        imageUrl = currentState.listing.pictureRef,
                        unitPrice = getBasePrice(currentState.listing),
                        originalPrice = currentState.listing.originalPrice,
                        isDiscounted = currentState.listing.isDiscounted,
                        discountPercentage = currentState.listing.discountPercentage,
                        quantity = currentState.quantity
                    )
                    basketRepository.addItem(item)
                    
                    kotlinx.coroutines.delay(500) // slight delay for visual feedback
                    _state.update { currentState.copy(isAddingToBasket = false) }
                    _events.emit(FoodListingDetailEvent.ShowBasketSuccess)
                }
            }
            FoodListingDetailAction.OnViewBasketClicked -> {
                if (sessionManager.isGuest()) {
                    viewModelScope.launch {
                        _events.emit(FoodListingDetailEvent.NavigateToProfileForAuth)
                    }
                    return
                }

                viewModelScope.launch {
                    _events.emit(FoodListingDetailEvent.NavigateToBasket)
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
