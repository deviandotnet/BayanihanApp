package com.example.bayanihanapp.presentation.pantrymap

import java.util.UUID

sealed class PantryMapEntity {
    abstract val id: UUID
    abstract val name: String
    abstract val organizerName: String
    abstract val latitude: Double
    abstract val longitude: Double
    abstract val distanceKm: Double

    data class Pantry(
        override val id: UUID,
        override val name: String,
        override val organizerName: String,
        override val latitude: Double,
        override val longitude: Double,
        override val distanceKm: Double,
        val inventoryStatus: String,
        val isVerified: Boolean
    ) : PantryMapEntity()

    data class Farm(
        override val id: UUID,
        override val name: String,
        override val organizerName: String, // Farmer name
        override val latitude: Double,
        override val longitude: Double,
        override val distanceKm: Double,
        val isVerified: Boolean
    ) : PantryMapEntity()
}
