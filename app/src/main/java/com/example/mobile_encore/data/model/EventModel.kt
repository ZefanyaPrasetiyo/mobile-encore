package com.example.mobile_encore.core.model

import com.example.mobile_encore.data.model.Artist
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.model.Venue
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventsResponse(
    @SerialName("data")
    val data: List<Event> = emptyList(),
    @SerialName("message")
    val message: String = ""
)

@Serializable
data class EventDetailResponse(
    @SerialName("data")
    val data: Event,
    @SerialName("message")
    val message: String = ""
)

@Serializable
data class Event(
    @SerialName("id")
    val id: String = "",
    @SerialName("artist_id")
    val artistId: String = "",
    @SerialName("venue_id")
    val venueId: String = "",
    @SerialName("title")
    val title: String = "",
    @SerialName("description")
    val description: String = "",
    @SerialName("banner_url")
    val bannerUrl: String? = null,
    @SerialName("start_date")
    val startDate: String = "",
    @SerialName("end_date")
    val endDate: String? = null,
    @SerialName("status")
    val status: String = "",
    @SerialName("artist")
    val artist: Artist? = null,
    @SerialName("venue")
    val venue: Venue? = null,
    @SerialName("ticket_categories")
    val ticketCategories: List<TicketCategory> = emptyList(),
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
) {
    val isAvailableForBooking: Boolean
        get() = status.equals("published", ignoreCase = true)

    val formattedDate: String
        get() = try {
            OffsetDateTime.parse(startDate)
                .format(DateTimeFormatter.ofPattern("MMM dd • HH:mm", Locale.ENGLISH))
        } catch (e: Exception) {
            startDate.take(10)
        }

    val dateAndLocation: String
        get() = listOfNotNull(
            formattedDate.takeIf { it.isNotBlank() },
            venue?.name?.takeIf { it.isNotBlank() } ?: venue?.city?.takeIf { it.isNotBlank() }
        ).joinToString(" • ")

    val statusBadge: String
        get() {
            if (status.equals("ended", ignoreCase = true)) return "SELESAI"
            if (status.equals("cancelled", ignoreCase = true)) return "DIBATALKAN"

            val cap = venue?.capacity ?: 0
            return when {
                cap in 1..500 -> "INTIMATE • $cap SEATS"
                cap > 500 -> "LIVE CONCERT"
                else -> status.uppercase().ifBlank { "UPCOMING" }
            }
        }

    val attendeeBadge: String
        get() {
            val cap = venue?.capacity ?: 0
            return when {
                cap >= 1000 -> "+${cap / 1000}k"
                cap > 0 -> "+$cap"
                else -> "Live"
            }
        }
}
