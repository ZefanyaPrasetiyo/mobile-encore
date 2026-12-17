package com.example.mobile_encore.data.repository

import com.example.mobile_encore.data.model.PaymentData
import com.example.mobile_encore.data.model.PaymentResponse
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.json.Json

class PaymentRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    suspend fun getPaymentByOrderId(orderId: String): Result<PaymentData> = runCatching {
        val raw = api(
            path = "orders/$orderId/payments",
            method = "GET"
        )
        val response = json.decodeFromString<PaymentResponse>(raw)
        response.data
    }

    suspend fun getPaymentByOrderIdAuth(orderId: String, token: String): Result<PaymentData> = runCatching {
        val raw = api(
            path = "orders/$orderId/payments",
            method = "GET",
            token = token
        )
        val response = json.decodeFromString<PaymentResponse>(raw)
        response.data
    }
}