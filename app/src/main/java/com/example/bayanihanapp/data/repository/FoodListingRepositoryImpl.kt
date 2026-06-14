package com.example.bayanihanapp.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.bayanihanapp.data.model.FoodListingResponseDto
import com.example.bayanihanapp.domain.repository.FoodListingRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * Concrete implementation of [FoodListingRepository].
 * Fetches active food listings from the Supabase "food-listings" table
 * with explicit column selection to minimize network payload.
 *
 * Uses selective columns: id, title, description, picture_ref,
 * original_price, is_discounted, discount_percentage, quantity, vendor_id, category_id.
 *
 * Supabase PostgREST does not natively support `ORDER BY random()`,
 * so we fetch all active listings and shuffle client-side, then take the limit.
 */
class FoodListingRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : FoodListingRepository {

    override suspend fun getRandomActiveListings(limit: Int): Result<List<FoodListingResponseDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val listings = supabaseClient.from("food-listings")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("*, roles-user-accounts(user-accounts(full_name))")) {
                        filter {
                            eq("is_active", true)
                        }
                    }
                    .decodeList<FoodListingResponseDto>()

                // Shuffle on the client side and take the requested limit
                val randomized = listings.shuffled().take(limit)

                Result.success(randomized)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getExpiringSoonListings(limit: Int, withinDays: Int): Result<List<FoodListingResponseDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val now = java.time.Instant.now()
                val futureDate = now.plus(withinDays.toLong(), java.time.temporal.ChronoUnit.DAYS)

                val listings = supabaseClient.from("food-listings")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("*, roles-user-accounts(user-accounts(full_name))")) {
                        filter {
                            eq("is_active", true)
                            gte("expires_at", now.toString())
                            lte("expires_at", futureDate.toString())
                        }
                    }
                    .decodeList<FoodListingResponseDto>()

                // Shuffle on the client side and take the requested limit
                val randomized = listings.shuffled().take(limit)

                Result.success(randomized)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    override suspend fun searchFoodListings(query: String?, categoryId: Int?, limit: Int, offset: Int): Result<List<FoodListingResponseDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val listings = supabaseClient.from("food-listings")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("*, roles-user-accounts(user-accounts(full_name))")) {
                        filter {
                            eq("is_active", true)
                            if (!query.isNullOrBlank()) {
                                ilike("title", "%$query%")
                            }
                            if (categoryId != null) {
                                eq("category_id", categoryId)
                            }
                        }
                        range(offset.toLong(), (offset + limit - 1).toLong())
                    }
                    .decodeList<FoodListingResponseDto>()

                Result.success(listings)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    @Serializable
    private data class StockUpdate(val quantity: Long?)

    @Serializable
    private data class StockFetch(val quantity: Long?)

    override suspend fun decreaseStock(id: String, quantity: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Fetch current quantity
                val listing = supabaseClient.from("food-listings")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("quantity")) { filter { eq("id", id) } }
                    .decodeSingle<StockFetch>()
                
                val newQuantity = listing.quantity?.minus(quantity)
                newQuantity?.let {
                    if (it < 0) {
                        return@withContext false
                    }
                }
                
                // Update with new quantity
                supabaseClient.from("food-listings")
                    .update(StockUpdate(newQuantity)) {
                        filter { eq("id", id) }
                    }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    override suspend fun getAvailableStock(id: String): Result<Long> {
        return withContext(Dispatchers.IO) {
            try {
                val listing = supabaseClient.from("food-listings")
                    .select(io.github.jan.supabase.postgrest.query.Columns.raw("quantity")) { filter { eq("id", id) } }
                    .decodeSingle<StockFetch>()
                
                Result.success(listing.quantity ?: 0L)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
