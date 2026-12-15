package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketCategoryBenefit(
    @SerialName("id")
    val id: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("description")
    val description: String = ""
)

@Serializable
data class TicketCategory(
    @SerialName("id")
    val id: String = "",
    @SerialName("event_id")
    val eventId: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("price")
    val price: Long = 0L,
    @SerialName("quota")
    val quota: Int = 0,
    @SerialName("benefits")
    val benefits: List<TicketCategoryBenefit> = emptyList(),
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
) {
    val formattedPrice: String
        get() = if (price <= 0L) {
            "Gratis"
        } else {
            val formatted = price.toString().reversed().chunked(3).joinToString(".").reversed()
            "Rp $formatted"
        }

    val availabilityLabel: String
        get() = if (quota > 0) "Tersedia ($quota)" else "Habis"
}

@Serializable
data class TicketCategoriesResponse(
    @SerialName("data")
    val data: List<TicketCategory> = emptyList(),
    @SerialName("message")
    val message: String = ""
)