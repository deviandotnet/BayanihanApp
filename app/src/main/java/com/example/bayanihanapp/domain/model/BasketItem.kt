package com.example.bayanihanapp.domain.model

data class BasketItem(
    val id: String,
    val title: String,
    val vendorName: String,
    val imageUrl: String?,
    val unitPrice: Double,
    val originalPrice: Double,
    val isDiscounted: Boolean,
    val discountPercentage: Double,
    val quantity: Int
)
