package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for registering a new user account.
 * Maps to the "user-accounts" table columns in Supabase.
 * Note: "id" is auto-generated (uuid), "created_at/updated_at" are handled server-side.
 */
@Serializable
data class RegisterRequestDto(
    @SerialName("full_name")
    val fullName: String,

    @SerialName("email_address")
    val emailAddress: String,

    @SerialName("password_hash")
    val passwordHash: String,

    @SerialName("phone_number")
    val phoneNumber: Long,

    @SerialName("is_active")
    val isActive: Boolean = true,

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("created_by")
    val createdBy: String? = null,

    @SerialName("updated_by")
    val updatedBy: String? = null
)
