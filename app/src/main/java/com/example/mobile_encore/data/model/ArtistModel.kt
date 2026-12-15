package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ArtistUserRef(
    @SerialName("id")
    val id: String = "",
    @SerialName("email")
    val email: String = "",
    @SerialName("full_name")
    val fullName: String = ""
)

@Serializable
data class Artist(
    @SerialName("id")
    val id: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("description")
    val description: String = "",
    @SerialName("admin_id")
    val adminId: String = "",
    @SerialName("created_by_id")
    val createdById: String = "",
    @SerialName("admin")
    val admin: ArtistUserRef? = null,
    @SerialName("created_by")
    val createdBy: ArtistUserRef? = null,
    @SerialName("staff")
    val staff: List<ArtistUserRef> = emptyList(),
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
)

@Serializable
data class ArtistsResponse(
    @SerialName("data")
    val data: List<Artist> = emptyList(),
    @SerialName("message")
    val message: String = ""
)