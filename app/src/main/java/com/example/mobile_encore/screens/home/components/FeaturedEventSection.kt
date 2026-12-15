package com.example.mobile_encore.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.mobile_encore.R
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun FeaturedEventsSection(
    events: List<Event>,
    modifier: Modifier = Modifier,
    onSeeAllClick: () -> Unit = {},
    onEventClick: (Event) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Featured Events",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = EncoreTextPrimary
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSeeAllClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "See All",
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = EncoreSecondary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "See All",
                    tint = EncoreSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (events.isEmpty()) {
            Text(
                text = "Belum ada konser tersedia saat ini.",
                fontFamily = JakartaSans,
                fontSize = 13.sp,
                color = EncoreTextSecondary
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                itemsIndexed(
                    items = events,
                    key = { index, event -> event.id.ifBlank { "featured_event_$index" } }
                ) { _, event ->
                    FeaturedEventCard(
                        event = event,
                        onClick = {
                            if (event.id.isNotBlank()) {
                                onEventClick(event)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedEventCard(
    event: Event,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val bannerUrl = event.bannerUrl?.trim().orEmpty()

    Surface(
        onClick = onClick,
        modifier = modifier.width(275.dp),
        shape = RoundedCornerShape(20.dp),
        color = EncoreBackground
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Poster Gambar Dinamis (fallback ke drawable jika banner_url kosong/gagal)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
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
                                    modifier = Modifier.size(22.dp)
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

            // 2. Baris Badge & Nama Artist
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
                        .padding(horizontal = 8.dp, vertical = 4.dp)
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
            }

            // 3. Judul Event
            Text(
                text = event.title,
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = EncoreTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 4. Tanggal & Lokasi + Badge Kapasitas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = EncoreTextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = event.dateAndLocation,
                        fontFamily = JakartaSans,
                        fontSize = 11.sp,
                        color = EncoreTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
                AttendeeAvatarStack(countText = event.attendeeBadge)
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