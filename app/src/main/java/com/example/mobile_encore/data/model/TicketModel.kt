package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Ticket(
    @SerialName("id") val id: String = "",
    @SerialName("order_id") val orderId: String = "",
    @SerialName("category_id") val categoryId: String = "",
    @SerialName("ticket_code") val ticketCode: String = "",
    @SerialName("qr_code") val qrCode: String? = null,
    val status: String = "",
    @SerialName("price_snapshot") val priceSnapshot: Long = 0L,
    @SerialName("event_id") val eventId: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("scanned_at") val scannedAt: String? = null
)

@Serializable
data class TicketResponse(
    val message: String = "",
    val data: Ticket
)

@Serializable
data class TicketListResponse(
    val message: String = "",
    val data: List<Ticket>
)
