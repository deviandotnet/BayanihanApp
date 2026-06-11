package com.example.bayanihanapp.presentation.model

data class FoodDeal(
    val id: String,
    val title: String,
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val discountPercentage: Double,
    val stockCount: Int,
    val isExpiringSoon: Boolean,
    val imageUrl: String? = null,
    val vendorName: String? = null,
    val location: String? = null,
    val expiresInString: String? = null
)
