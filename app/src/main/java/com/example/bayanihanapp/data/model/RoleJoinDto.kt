package com.example.bayanihanapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RoleDto(
    @SerialName("role-name") val roleName: String
)

@Serializable
data class RoleUserAccountResponseDto(
    @SerialName("id") val id: String,
    @SerialName("role_id") val roleId: Int,
)
