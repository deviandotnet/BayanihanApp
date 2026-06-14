package com.example.bayanihanapp.presentation.basket

import com.example.bayanihanapp.domain.model.BasketItem

data class BasketState(
    val items: List<BasketItem> = emptyList(),
    val subtotal: Double = 0.0,
    val platformFee: Double = 15.0,
    val isCheckingOut: Boolean = false,
    val showCheckoutDialog: Boolean = false
) {
    val total: Double get() = subtotal + platformFee
}

sealed interface BasketAction {
    data class OnIncreaseQuantity(val id: String) : BasketAction
    data class OnDecreaseQuantity(val id: String) : BasketAction
    data class OnRemoveItem(val id: String) : BasketAction
    object OnCheckoutClicked : BasketAction
    object OnConfirmCheckout : BasketAction
    object OnCancelCheckout : BasketAction
    object OnBackClicked : BasketAction
}

sealed interface BasketEvent {
    object NavigateBack : BasketEvent
    object CheckoutSuccess : BasketEvent
    data class ShowSnackbar(val message: String) : BasketEvent
}
