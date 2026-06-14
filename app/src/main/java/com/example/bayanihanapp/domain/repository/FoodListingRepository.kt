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
    /**
     * Searches and paginates through active food listings based on query and category.
     * @param query Optional search term to filter by title.
     * @param categoryId Optional category ID to filter by category.
     * @param limit Number of items to fetch.
     * @param offset Starting index for pagination.
     */
    suspend fun searchFoodListings(query: String?, categoryId: Int?, limit: Int, offset: Int): Result<List<FoodListingResponseDto>>

    /**
     * Decreases the stock count of a given food listing by the specified quantity.
     * @param id The ID of the food listing.
     * @param quantity The quantity to decrease the stock by.
     * @return true if successful, false otherwise.
     */
    suspend fun decreaseStock(id: String, quantity: Int): Boolean

    /**
     * Fetches the real-time available stock for a listing.
     * @param id The ID of the food listing.
     * @return Result containing the available stock quantity.
     */
    suspend fun getAvailableStock(id: String): Result<Long>
}
