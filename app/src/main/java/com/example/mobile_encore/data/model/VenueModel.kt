package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Venue(
    @SerialName("id")
    val id: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("address")
    val address: String = "",
    @SerialName("city")
    val city: String = "",
    @SerialName("capacity")
    val capacity: Int = 0,
    @SerialName("venue_category")
    val venueCategory: String = "",
    @SerialName("venue_category_id")
    val venueCategoryId: String = "",
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
) {
    val locationLabel: String
        get() = listOfNotNull(
            name.takeIf { it.isNotBlank() },
            city.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { "Venue TBA" }
}

@Serializable
data class VenuesResponse(
    @SerialName("data")
    val data: List<Venue> = emptyList(),
    @SerialName("message")
    val message: String = ""
)