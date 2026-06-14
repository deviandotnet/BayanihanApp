package com.example.bayanihanapp.presentation.basket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.domain.repository.BasketRepository
import com.example.bayanihanapp.domain.repository.FoodListingRepository
import com.example.bayanihanapp.domain.repository.OrderRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BasketViewModel(
    private val basketRepository: BasketRepository,
    private val foodListingRepository: FoodListingRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BasketState())
    
    val state: StateFlow<BasketState> = combine(
        _uiState,
        basketRepository.getItems()
    ) { uiState, items ->
        uiState.copy(
            items = items,
            subtotal = basketRepository.getSubtotal()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BasketState()
    )

    private val _events = MutableSharedFlow<BasketEvent>()
    val events = _events.asSharedFlow()

    fun onAction(action: BasketAction) {
        when (action) {
            is BasketAction.OnIncreaseQuantity -> {
                val item = state.value.items.find { it.id == action.id }
                if (item != null) {
                    viewModelScope.launch {
                        val stockResult = foodListingRepository.getAvailableStock(action.id)
                        val liveStock = stockResult.getOrNull() ?: 0L
                        if (item.quantity < liveStock) {
                            basketRepository.updateQuantity(action.id, item.quantity + 1)
                        } else {
                            _events.emit(BasketEvent.ShowSnackbar("Cannot add more. Only $liveStock items left in stock."))
                        }
                    }
                }
            }
            is BasketAction.OnDecreaseQuantity -> {
                val item = state.value.items.find { it.id == action.id }
                if (item != null && item.quantity > 1) {
                    basketRepository.updateQuantity(action.id, item.quantity - 1)
                } else if (item != null && item.quantity == 1) {
                    basketRepository.removeItem(action.id)
                }
            }
            is BasketAction.OnRemoveItem -> {
                basketRepository.removeItem(action.id)
            }
            BasketAction.OnCheckoutClicked -> {
                _uiState.update { it.copy(showCheckoutDialog = true) }
            }
            BasketAction.OnCancelCheckout -> {
                _uiState.update { it.copy(showCheckoutDialog = false) }
            }
            BasketAction.OnConfirmCheckout -> {
                performCheckout()
            }
            BasketAction.OnBackClicked -> {
                viewModelScope.launch {
                    _events.emit(BasketEvent.NavigateBack)
                }
            }
        }
    }

    private fun performCheckout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingOut = true) }
            
            try {
                // Here we decrease quantity in Supabase for each item
                val items = state.value.items
                var successCount = 0
                
                for (item in items) {
                    val stockResult = foodListingRepository.getAvailableStock(item.id)
                    val liveStock = stockResult.getOrNull() ?: 0L
                    if (item.quantity > liveStock) {
                        _events.emit(BasketEvent.ShowSnackbar("Sorry, ${item.title} only has $liveStock left. Please adjust your quantity."))
                        _uiState.update { 
                            it.copy(
                                isCheckingOut = false, 
                                showCheckoutDialog = false
                            ) 
                        }
                        return@launch
                    }

                    val success = foodListingRepository.decreaseStock(item.id, item.quantity)
                    if (success) {
                        // Also create the order in Supabase
                        val orderResult = orderRepository.createOrder(
                            listingId = item.id,
                            quantity = item.quantity,
                            totalPrice = item.unitPrice * item.quantity
                        )
                        if (orderResult.isSuccess) {
                            successCount++
                        } else {
                            // Order creation failed, we might want to log this or rollback
                            // For now, if order creation fails, we won't count it as complete success
                        }
                    } else {
                        // In a real app we'd probably try to rollback or handle partial failure
                    }
                }
                
                if (successCount == items.size && items.isNotEmpty()) {
                    // Success
                    basketRepository.clearBasket()
                    _uiState.update { it.copy(isCheckingOut = false, showCheckoutDialog = false) }
                    _events.emit(BasketEvent.CheckoutSuccess)
                } else {
                    // Fail
                    _events.emit(BasketEvent.ShowSnackbar("Checkout failed for some items. Please try again."))
                    _uiState.update { 
                        it.copy(
                            isCheckingOut = false, 
                            showCheckoutDialog = false
                        ) 
                    }
                }
            } catch (e: Exception) {
                _events.emit(BasketEvent.ShowSnackbar(e.message ?: "An unexpected error occurred"))
                _uiState.update { 
                    it.copy(
                        isCheckingOut = false, 
                        showCheckoutDialog = false
                    ) 
                }
            }
        }
    }
}
