
package com.example.mobile_encore.screens.search

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.ui.theme.*

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    onEventClick: (String) -> Unit = {},
    viewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.provideFactory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadEvents()
    }

    val filteredEvents = remember(uiState.events, searchQuery) {
        uiState.events.filter { event ->
            val query = searchQuery.trim()
            query.isBlank() ||
                    event.title.contains(query, ignoreCase = true) ||
                    event.artist?.name.orEmpty().contains(query, ignoreCase = true) ||
                    event.venue?.name.orEmpty().contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoreBackground)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 20.dp)
        ) {
            Text(
                text = "DISCOVER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = EncoreSecondary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Temukan Event",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = EncoreTextPrimary,
                fontFamily = JakartaSans
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Temukan pengalaman musik berikutnya.",
                fontSize = 13.sp,
                color = EncoreTextSecondary,
                fontFamily = JakartaSans
            )

            Spacer(Modifier.height(22.dp))

            // Search Field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(EncorePurple.copy(alpha = 0.20f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = EncoreTextSecondary,
                    modifier = Modifier.size(21.dp)
                )

                Spacer(Modifier.width(12.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Cari event, artis, venue...",
                            color = EncoreTextSecondary.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }

                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = EncoreTextPrimary,
                            fontSize = 13.sp,
                            fontFamily = JakartaSans
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = EncoreTextSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }
        }

        // Section title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (searchQuery.isBlank()) "Explore Events" else "Hasil Pencarian",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = EncoreTextPrimary
            )

            Text(
                text = if (uiState.isLoading) "Memuat..." else "${filteredEvents.size} event",
                fontSize = 11.sp,
                color = EncoreTextSecondary
            )
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = EncoreSecondary,
                        strokeWidth = 3.dp
                    )
                }
            }

            filteredEvents.isEmpty() -> {
                EmptySearchState(
                    isSearching = searchQuery.isNotBlank()
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = filteredEvents,
                        key = { it.id }
                    ) { event ->
                        SearchEventCard(
                            event = event,
                            onClick = { onEventClick(event.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchEventCard(
    event: Event,
    onClick: () -> Unit
) {
    val artistName = event.artist?.name?.trim().orEmpty()
    val venueName = event.venue?.name?.ifBlank { null } ?: "Venue TBA"
    val bannerUrl = event.bannerUrl?.trim().orEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = EncorePurple.copy(alpha = 0.16f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column {
            // Event Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .background(EncorePurple.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                // Integrasikan Coil AsyncImage di sini
                // jika dependency Coil sudah tersedia.
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = null,
                    tint = EncoreTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )

                // Event status
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = EncoreSecondary
                ) {
                    Text(
                        text = event.statusBadge,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                if (artistName.isNotBlank()) {
                    Text(
                        text = artistName.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = EncoreSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(6.dp))
                }

                Text(
                    text = event.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = EncoreTextPrimary,
                    fontFamily = JakartaSans,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(14.dp))

                HorizontalDivider(
                    color = EncoreTextSecondary.copy(alpha = 0.12f)
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = EncoreSecondary,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(7.dp))

                    Text(
                        text = venueName,
                        fontSize = 12.sp,
                        color = EncoreTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(9.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = EncoreSecondary,
                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = event.formattedDate.ifBlank { "Jadwal TBA" },
                        fontSize = 12.sp,
                        color = EncoreTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySearchState(
    isSearching: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isSearching)
                    Icons.Outlined.Search
                else
                    Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = EncoreTextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(52.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (isSearching)
                    "Event tidak ditemukan"
                else
                    "Belum ada event",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = EncoreTextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isSearching)
                    "Coba kata kunci lain atau periksa ejaan pencarian."
                else
                    "Event terbaru akan muncul di sini.",
                fontSize = 12.sp,
                color = EncoreTextSecondary
            )
        }
    }
}
