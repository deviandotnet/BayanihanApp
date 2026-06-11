package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response DTO for the "food-listings" table.
 * Only includes columns needed for UI display in the Nearby Deals section
 * to minimize network payload.
 *
 * Maps to schema columns:
 * - id (uuid) → listing ID
 * - title (text) → food listing title
 * - description (varchar) → short description
 * - picture_ref (varchar) → URL to the food image
 * - original_price (float8) → original price
 * - is_discounted (bool) → whether a discount is applied
 * - discount_percentage (float8) → percentage discount
 * - quantity (int8) → available stock count
 * - vendor_id (uuid) → FK to user-accounts
 * - category_id (int8) → FK to food-categories
 * - is_active (bool) → listing active status
 */
@Serializable
data class FoodListingResponseDto(
    val id: String,
    val title: String? = null,
    val description: String? = null,

    @SerialName("picture_ref")
    val pictureRef: String? = null,

    @SerialName("original_price")
    val originalPrice: Double? = null,

    @SerialName("is_discounted")
    val isDiscounted: Boolean? = null,

    @SerialName("discount_percentage")
    val discountPercentage: Double? = null,

    val quantity: Long? = null,

    @SerialName("vendor_id")
    val vendorId: String? = null,

    @SerialName("category_id")
    val categoryId: Long? = null,

    @SerialName("expires_at")
    val expiresAt: String? = null,

    @SerialName("is_active")
    val isActive: Boolean? = null,

    @SerialName("roles-user-accounts")
    val roleUserAccount: FoodVendorJoinDto? = null
)

@Serializable
data class FoodVendorJoinDto(
    @SerialName("user-accounts")
    val userAccount: VendorDto? = null
)

@Serializable
data class VendorDto(
    @SerialName("full_name") val fullName: String? = null
)
