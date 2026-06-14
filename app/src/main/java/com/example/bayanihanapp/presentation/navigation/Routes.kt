package com.example.bayanihanapp.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation route objects following the android-navigation skill.
 * Uses @Serializable route objects instead of raw string routes.
 *
 * Routes without parameters use `data object`.
 * Routes with parameters use `data class`.
 */

// --- Auth Flow ---
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

// --- Main App Flow (Bottom Navigation Destinations) ---
@Serializable data object HomeRoute
@Serializable data object DiscoverRoute
@Serializable data object PantryMapRoute
@Serializable data object OrdersRoute
@Serializable data object ProfileRoute

// --- Inner Flows ---
@Serializable data class DealDetailRoute(val dealId: String)
@Serializable data class FoodListingDetailRoute(
    val id: String,
    val title: String,
    val description: String,
    val originalPrice: Double,
    val isDiscounted: Boolean,
    val discountPercentage: Double,
    val vendorName: String,
    val distanceKm: Double,
    val pictureRef: String,
    val stockCount: Long
)
@Serializable data object SettingsRoute
@Serializable data object PaymentMethodsRoute
@Serializable data object PersonalInfoRoute
@Serializable data object SavedVendorsRoute
@Serializable data object NotificationsRoute
@Serializable
object HelpAndSupportRoute

@Serializable
object QrCodeRoute

@Serializable
data class OrderDetailRoute(val orderId: String)
@Serializable data object BasketRoute
