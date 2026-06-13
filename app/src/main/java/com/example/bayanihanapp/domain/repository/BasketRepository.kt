package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.domain.model.BasketItem
import kotlinx.coroutines.flow.StateFlow

interface BasketRepository {
    fun getItems(): StateFlow<List<BasketItem>>
    fun getSubtotal(): Double
    fun getTotalItemCount(): Int
    fun addItem(item: BasketItem)
    fun removeItem(id: String)
    fun updateQuantity(id: String, newQuantity: Int)
    fun clearBasket()
}
