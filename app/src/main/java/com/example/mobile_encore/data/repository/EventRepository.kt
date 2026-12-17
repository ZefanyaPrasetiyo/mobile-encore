package com.example.mobile_encore.data.repository

import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.core.model.EventDetailResponse
import com.example.mobile_encore.core.model.EventsResponse
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.model.Venue
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.json.Json

class EventRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    suspend fun getPublishedEvents(): Result<List<Event>> = runCatching {
        val raw = api(
            path = "events",
            method = "GET"
        )
        val parsed = json.decodeFromString<EventsResponse>(raw)
        parsed.data.filter { event ->
            event.status.equals("published", ignoreCase = true)
        }
    }

    suspend fun getAllEvents(): Result<List<Event>> = runCatching {
        val raw = api(
            path = "events",
            method = "GET"
        )
        val parsed = json.decodeFromString<EventsResponse>(raw)
        parsed.data
    }

    suspend fun getEventById(eventId: String): Result<Event> = runCatching {
        android.util.Log.d("EventRepository", "getEventById called: events/$eventId")
        val raw = api(
            path = "events/$eventId",
            method = "GET"
        )
        android.util.Log.d("EventRepository", "API raw response length: ${raw.length}")
        val event = json.decodeFromString<EventDetailResponse>(raw).data
        android.util.Log.d("EventRepository", "Decoded event: ${event.title}, categories: ${event.ticketCategories.size}")

        // Jika venue_category belum ikut terkirim di /events/{id}, lengkapi dari /venue/{id}
        if (event.venueId.isNotBlank() && event.venue?.venueCategory.isNullOrBlank()) {
            val venueDetail = runCatching {
                val venueRaw = api(path = "venue/${event.venueId}", method = "GET")
                json.decodeFromString<Venue>(venueRaw)
            }.getOrNull()

            if (venueDetail != null) {
                return@runCatching event.copy(venue = venueDetail)
            }
        }

        event
    }

    suspend fun getTicketCategoriesByEvent(eventId: String): Result<List<TicketCategory>> = runCatching {
        val raw = api(
            path = "ticket-categories",
            method = "GET"
        )
        json.decodeFromString<List<TicketCategory>>(raw)
            .filter { it.eventId == eventId }
    }
}