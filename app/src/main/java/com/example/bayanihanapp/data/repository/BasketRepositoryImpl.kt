package com.example.bayanihanapp.data.repository

import com.example.bayanihanapp.domain.model.BasketItem
import com.example.bayanihanapp.domain.repository.BasketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BasketRepositoryImpl : BasketRepository {
    private val _items = MutableStateFlow<List<BasketItem>>(emptyList())
    private val itemsFlow = _items.asStateFlow()

    override fun getItems(): StateFlow<List<BasketItem>> = itemsFlow

    override fun getSubtotal(): Double {
        return _items.value.sumOf { it.unitPrice * it.quantity }
    }

    override fun getTotalItemCount(): Int {
        return _items.value.sumOf { it.quantity }
    }

    override fun addItem(item: BasketItem) {
        _items.update { currentItems ->
            val existingItemIndex = currentItems.indexOfFirst { it.id == item.id }
            if (existingItemIndex != -1) {
                // Item exists, update quantity
                val existingItem = currentItems[existingItemIndex]
                val updatedItem = existingItem.copy(quantity = existingItem.quantity + item.quantity)
                val newItems = currentItems.toMutableList()
                newItems[existingItemIndex] = updatedItem
                newItems
            } else {
                // Item does not exist, add to list
                currentItems + item
            }
        }
    }

    override fun removeItem(id: String) {
        _items.update { currentItems ->
            currentItems.filter { it.id != id }
        }
    }

    override fun updateQuantity(id: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(id)
            return
        }
        
        _items.update { currentItems ->
            val existingItemIndex = currentItems.indexOfFirst { it.id == id }
            if (existingItemIndex != -1) {
                val updatedItem = currentItems[existingItemIndex].copy(quantity = newQuantity)
                val newItems = currentItems.toMutableList()
                newItems[existingItemIndex] = updatedItem
                newItems
            } else {
                currentItems
            }
        }
    }

    override fun clearBasket() {
        _items.update { emptyList() }
    }
}
