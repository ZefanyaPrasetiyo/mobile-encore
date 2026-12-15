package com.example.mobile_encore.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.mobile_encore.R
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.model.Artist
import com.example.mobile_encore.data.model.Venue
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun ExploreEventRowCard(
    event: Event,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val artistName = event.artist?.name?.trim().orEmpty()
    val bannerUrl = event.bannerUrl?.trim().orEmpty()

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = EncoreBackground,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExploreEventThumbnail(
                bannerUrl = bannerUrl,
                contentDescription = event.title,
                modifier = Modifier
                    .width(84.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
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

                Text(
                    text = event.title,
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = EncoreTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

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
private fun ExploreEventThumbnail(
    bannerUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (bannerUrl.isNotBlank()) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(bannerUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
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
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.abel_weeknd),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun ExploreEventRowCardPreview() {
    ExploreEventRowCard(
        event = Event(
            id = "1",
            title = "Festival Musik Nusantara",
            startDate = "2027-02-08T09:54:22.600351+07:00",
            status = "published",
            artist = Artist(name = "Encore Artist 2"),
            venue = Venue(
                name = "Gelora Bung Karno Stadium",
                city = "Jakarta",
                capacity = 80000
            )
        )
    )
}