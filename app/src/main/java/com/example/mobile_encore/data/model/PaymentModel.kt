package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Payment response
@Serializable
data class PaymentResponse(
    val message: String = "",
    val data: PaymentData
)

@Serializable
data class PaymentData(
    val id: String = "",
    @SerialName("order_id") val orderId: String = "",
    @SerialName("external_id") val externalId: String = "",
    val amount: Long = 0,
    val status: String = "",
    @SerialName("payment_method") val paymentMethod: String? = null,
    val provider: String = "",
    @SerialName("checkout_url") val checkoutUrl: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

// Create payment request
@Serializable
data class CreatePaymentRequest(
    @SerialName("order_id") val orderId: String
)

// Create payment response
@Serializable
data class CreatePaymentResponse(
    val message: String = "",
    val data: PaymentData
)
