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
    @SerialName("reserved_quota")
    val reservedQuota: Int = 0,
    @SerialName("sold_quota")
    val soldQuota: Int = 0,
    @SerialName("remaining_quota")
    val remainingQuota: Int = 0,
    @SerialName("benefits")
    val benefits: List<TicketCategoryBenefit> = emptyList(),
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = "",
    @SerialName("is_active")
    val isActive: Boolean = true
) {
    val formattedPrice: String
        get() = if (price <= 0L) {
            "Gratis"
        } else {
            val formatted = price.toString().reversed().chunked(3).joinToString(".").reversed()
            "Rp $formatted"
        }

    val availableQuota: Int
        get() = if (remainingQuota > 0) remainingQuota else quota - reservedQuota - soldQuota

    val availabilityLabel: String
        get() = when {
            availableQuota <= 0 -> "Habis"
            availableQuota < quota / 2 -> "Sisa $availableQuota tiket"
            else -> "Tersedia $availableQuota tiket"
        }
}

@Serializable
data class TicketCategoriesResponse(
    @SerialName("data")
    val data: List<TicketCategory> = emptyList(),
    @SerialName("message")
    val message: String = ""
)