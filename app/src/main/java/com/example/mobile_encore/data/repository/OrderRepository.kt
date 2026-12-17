package com.example.mobile_encore.data.repository

import com.example.mobile_encore.data.model.CreateOrderRequest
import com.example.mobile_encore.data.model.CreatePaymentRequest
import com.example.mobile_encore.data.model.OrderResponse
import com.example.mobile_encore.data.model.PaymentData
import com.example.mobile_encore.data.model.CreatePaymentResponse
import com.example.mobile_encore.data.model.OrderItem
import com.example.mobile_encore.data.model.OrderItemRequest
import com.example.mobile_encore.data.model.OrdersResponse
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class OrderRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    suspend fun createOrder(eventId: String, items: List<OrderItemRequest>): Result<PaymentData> = runCatching {
        android.util.Log.d("OrderRepository", "createOrder (guest) - eventId: $eventId, items: ${items.size}")

        val request = CreateOrderRequest(
            eventId = eventId,
            items = items
        )

        val bodyJson = json.encodeToString(request)
        android.util.Log.d("OrderRepository", "Request body: $bodyJson")

        val response = api(
            path = "guest/orders",
            method = "POST",
            bodyJson = bodyJson
        )

        android.util.Log.d("OrderRepository", "Response: $response")

        val parsed = json.decodeFromString<OrderResponse>(response)
        android.util.Log.d("OrderRepository", "Order created: ${parsed.data.id}")

        // Create payment after order created
        val paymentResponse = api(
            path = "payments",
            method = "POST",
            bodyJson = json.encodeToString(CreatePaymentRequest(orderId = parsed.data.id)),
            token = null // Guest payment
        )

        android.util.Log.d("OrderRepository", "Payment response: $paymentResponse")

        val payment = json.decodeFromString<CreatePaymentResponse>(paymentResponse)
        android.util.Log.d("OrderRepository", "Payment URL: ${payment.data.checkoutUrl}")
        payment.data
    }

    suspend fun createOrderWithAuth(eventId: String, items: List<OrderItemRequest>, token: String): Result<PaymentData> = runCatching {
        android.util.Log.d("OrderRepository", "createOrderWithAuth - eventId: $eventId, items: ${items.size}, token: ${token.take(20)}...")

        val request = CreateOrderRequest(
            eventId = eventId,
            items = items
        )

        val bodyJson = json.encodeToString(request)
        android.util.Log.d("OrderRepository", "Request body: $bodyJson")

        val response = api(
            path = "orders",
            method = "POST",
            bodyJson = bodyJson,
            token = token
        )

        android.util.Log.d("OrderRepository", "Order response: $response")

        val parsed = json.decodeFromString<OrderResponse>(response)
        android.util.Log.d("OrderRepository", "Order created: ${parsed.data.id}")

        // Create payment after order created
        android.util.Log.d("OrderRepository", "Creating payment for order: ${parsed.data.id}")
        val paymentResponse = api(
            path = "payments",
            method = "POST",
            bodyJson = json.encodeToString(CreatePaymentRequest(orderId = parsed.data.id)),
            token = token
        )

        android.util.Log.d("OrderRepository", "Payment response: $paymentResponse")

        val payment = json.decodeFromString<CreatePaymentResponse>(paymentResponse)
        android.util.Log.d("OrderRepository", "Payment created: ${payment.data.id}, URL: ${payment.data.checkoutUrl}")
        payment.data
    }

    suspend fun getOrdersWithAuth(token: String): Result<List<OrderItem>> = runCatching {
        val raw = api(
            path = "orders",
            method = "GET",
            token = token
        )
        val response = json.decodeFromString<OrdersResponse>(raw)
        response.data
    }
}
