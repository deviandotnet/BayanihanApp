package com.example.bayanihanapp.domain.repository

import com.example.bayanihanapp.data.model.FoodListingResponseDto

/**
 * Domain repository interface for food listing operations.
 * Implementations fetch data from Supabase "food-listings" table.
 */
interface FoodListingRepository {

    /**
     * Fetches a randomized list of active food listings.
     * @param limit The maximum number of listings to return.
     * @return [Result] wrapping the list of [FoodListingResponseDto], or an error.
     */
    suspend fun getRandomActiveListings(limit: Int): Result<List<FoodListingResponseDto>>

    /**
     * Fetches a randomized list of active food listings expiring within the specified number of days.
     * @param limit The maximum number of listings to return.
     * @param withinDays The number of days from now to check for expiration.
     * @return [Result] wrapping the list of [FoodListingResponseDto], or an error.
     */
    suspend fun getExpiringSoonListings(limit: Int, withinDays: Int): Result<List<FoodListingResponseDto>>
}
