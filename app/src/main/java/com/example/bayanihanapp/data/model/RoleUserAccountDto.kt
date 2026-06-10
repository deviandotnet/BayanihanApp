package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for inserting a role assignment into the `roles-user-accounts` table.
 */
@Serializable
data class RoleUserAccountDto(
    @SerialName("role_id")
    val roleId: Int,

    @SerialName("account_id")
    val accountId: String,

    @SerialName("is_active")
    val isActive: Boolean = true,

    @SerialName("created_by")
    val createdBy: String? = null
)
