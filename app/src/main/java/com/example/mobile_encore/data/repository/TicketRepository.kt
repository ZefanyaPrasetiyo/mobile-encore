package com.example.mobile_encore.data.repository

import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.core.model.EventDetailResponse
import com.example.mobile_encore.data.model.Ticket
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.model.TicketResponse
import com.example.mobile_encore.data.model.TicketListResponse
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.json.Json

class TicketRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    suspend fun getTicketById(ticketId: String, token: String? = null): Result<Ticket> = runCatching {
        val raw = api(
            path = "tickets/$ticketId",
            method = "GET",
            token = token
        )
        val response = json.decodeFromString<TicketResponse>(raw)
        response.data
    }

    suspend fun getTicketsByOrderId(orderId: String, token: String? = null): Result<List<Ticket>> = runCatching {
        val raw = api(
            path = "orders/$orderId/tickets",
            method = "GET",
            token = token
        )
        val response = json.decodeFromString<TicketListResponse>(raw)
        response.data
    }

    suspend fun getEventById(eventId: String, token: String? = null): Result<Event> = runCatching {
        val raw = api(
            path = "events/$eventId",
            method = "GET",
            token = token
        )
        val response = json.decodeFromString<EventDetailResponse>(raw)
        response.data
    }

    suspend fun getCategoryById(categoryId: String, token: String? = null): Result<TicketCategory> = runCatching {
        val raw = api(
            path = "ticket-categories/$categoryId",
            method = "GET",
            token = token
        )
        json.decodeFromString<TicketCategory>(raw)
    }
}
