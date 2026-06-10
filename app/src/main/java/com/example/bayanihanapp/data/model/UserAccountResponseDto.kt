package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Minimal DTO used to capture the auto-generated UUID after inserting
 * a new row into the `user-accounts` table.
 */
@Serializable
data class UserAccountResponseDto(
    @SerialName("id") val id: String
)
