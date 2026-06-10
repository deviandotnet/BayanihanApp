package com.example.bayanihanapp.domain.model

/**
 * Represents the available roles in the Bayanihan app.
 * Values match the `id` column in the `roles` database table.
 */
enum class UserRole(val id: Int, val displayName: String) {
    VENDOR(id = 1, displayName = "Vendor"),
    CONSUMER(id = 3, displayName = "Consumer"),
    GUEST(id = 4, displayName = "Guest"),
    ORGANIZER(id = 6, displayName = "Organizer")
}
