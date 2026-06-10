package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for retrieving the minimal user profile information needed for the Home Screen.
 * Minimizes query load by explicitly selecting only these columns.
 */
@Serializable
data class UserProfileDto(
    @SerialName("full_name") val fullName: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
)
