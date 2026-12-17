package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Order request
@Serializable
data class CreateOrderRequest(
    @SerialName("event_id") val eventId: String,
    val items: List<OrderItemRequest>,
    @SerialName("guest_email") val guestEmail: String? = null,
    @SerialName("guest_phone") val guestPhone: String? = null
)

@Serializable
data class OrderItemRequest(
    @SerialName("category_id") val categoryId: String,
    val quantity: Int
)

// Order response
@Serializable
data class OrderResponse(
    val message: String = "",
    val data: OrderItem
)

@Serializable
data class OrderItem(
    val id: String = "",
    @SerialName("event_id") val eventId: String = "",
    val title: String = "",
    val status: String = "",
    @SerialName("start_date") val startDate: String = "",
    @SerialName("created_at") val createdAt: String = "",
    val totalAmount: Long = 0L,
    @SerialName("buyer_id") val buyerId: String = "",
    @SerialName("event_title") val eventTitle: String = "",
    val items: List<OrderItemDetail> = emptyList(),
    @SerialName("formatted_date") val formattedDate: String = ""
)

@Serializable
data class OrderItemDetail(
    val id: String = "",
    @SerialName("order_id") val orderId: String = "",
    @SerialName("category_id") val categoryId: String = "",
    val quantity: Int = 0,
    @SerialName("unit_price") val unitPrice: Long = 0,
    val subtotal: Long = 0
)

// Orders list response
@Serializable
data class OrdersResponse(
    val message: String = "",
    val data: List<OrderItem>
)
