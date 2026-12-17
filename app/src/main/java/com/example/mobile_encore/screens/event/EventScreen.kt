package com.example.mobile_encore.screens.event

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.mobile_encore.R
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.screens.home.EventFilter
import com.example.mobile_encore.ui.components.FloatingNavBar
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreOutline
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventScreen(
    modifier: Modifier = Modifier,
    currentRoute: String = "events",
    onNavigate: (String) -> Unit = {},
    onEventClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    viewModel: EventViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        containerColor = EncoreMain,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Events",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = EncoreTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = EncoreTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EncoreMain
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Featured Event Card (Large)
            item {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EncoreSecondary)
                        }
                    }

                    uiState.featuredEvent != null -> {
                        LargeFeaturedEventCard(
                            event = uiState.featuredEvent!!,
                            onClick = { onEventClick(uiState.featuredEvent!!.id) }
                        )
                    }
                }
            }

            // Discover Concerts Section
            item {
                Text(
                    text = "Discover Concerts",
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = EncoreTextPrimary
                )
            }

            // Filter Chips
            item {
                EventFilterChips(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = { viewModel.onFilterSelected(it) }
                )
            }

            // Event List
            if (uiState.displayedEvents.isEmpty() && !uiState.isLoading) {
                item {
                    Text(
                        text = "Tidak ada event untuk filter \"${uiState.selectedFilter.label}\".",
                        fontFamily = JakartaSans,
                        fontSize = 13.sp,
                        color = EncoreTextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(
                    count = uiState.displayedEvents.size,
                    key = { index ->
                        val id = uiState.displayedEvents[index].id
                        id.ifBlank { "event_row_$index" }
                    }
                ) { index ->
                    val event = uiState.displayedEvents[index]
                    EventRowCard(
                        event = event,
                        onClick = {
                            if (event.id.isNotBlank()) {
                                onEventClick(event.id)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LargeFeaturedEventCard(
    event: Event,
    onClick: () -> Unit
) {
    val bannerUrl = event.bannerUrl?.trim().orEmpty()

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = EncoreBackground
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Poster Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                if (bannerUrl.isNotBlank()) {
                    val context = LocalContext.current
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(bannerUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(EncorePurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = EncoreSecondary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        error = {
                            Image(
                                painter = painterResource(id = R.drawable.abel_weeknd),
                                contentDescription = event.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.abel_weeknd),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Badge & Artist Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.statusBadge,
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .background(
                            color = EncorePurple.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = EncorePurple.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = event.artist?.name?.ifBlank { null } ?: "Encore Live",
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = EncoreTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                // Attendee Avatars
                AttendeeAvatarStack(countText = event.attendeeBadge)
            }

            // Title
            Text(
                text = event.title,
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = EncoreTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Date & Location
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = EncoreTextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = event.dateAndLocation,
                    fontFamily = JakartaSans,
                    fontSize = 12.sp,
                    color = EncoreTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EventFilterChips(
    selectedFilter: EventFilter,
    onFilterSelected: (EventFilter) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(EventFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selectedFilter

            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) EncoreSecondary else EncoreBackground,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = if (isSelected) EncoreSecondary else EncoreOutline.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = filter.label,
                    fontFamily = JakartaSans,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White else EncoreTextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun EventRowCard(
    event: Event,
    onClick: () -> Unit
) {
    val artistName = event.artist?.name?.trim().orEmpty()
    val bannerUrl = event.bannerUrl?.trim().orEmpty()

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = EncoreBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                if (bannerUrl.isNotBlank()) {
                    val context = LocalContext.current
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(bannerUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(EncorePurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = EncoreSecondary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        error = {
                            Image(
                                painter = painterResource(id = R.drawable.abel_weeknd),
                                contentDescription = event.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.abel_weeknd),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Badge & Artist
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.statusBadge,
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .background(
                                color = EncorePurple.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = EncorePurple.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )

                    if (artistName.isNotBlank()) {
                        Text(
                            text = artistName,
                            fontFamily = JakartaSans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EncoreSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                // Title
                Text(
                    text = event.title,
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = EncoreTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Venue
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = EncoreTextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = event.venue?.name?.ifBlank { null } ?: "Venue TBA",
                        fontFamily = JakartaSans,
                        fontSize = 11.sp,
                        color = EncoreTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Date
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = EncoreTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = event.formattedDate.ifBlank { "Jadwal TBA" },
                        fontFamily = JakartaSans,
                        fontSize = 11.sp,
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
private fun AttendeeAvatarStack(countText: String) {
    val avatarColors = listOf(
        Color(0xFF4A4A4A),
        Color(0xFF6B21A8),
        Color(0xFF9F1239)
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        avatarColors.forEachIndexed { index, bgColor ->
            Box(
                modifier = Modifier
                    .offset(x = (index * -6).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(1.5.dp, EncoreBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = listOf("A", "R", "K")[index],
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .offset(x = (-18).dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(EncoreSecondary)
                .border(1.5.dp, EncoreBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = countText,
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                color = Color.White
            )
        }
    }
}
