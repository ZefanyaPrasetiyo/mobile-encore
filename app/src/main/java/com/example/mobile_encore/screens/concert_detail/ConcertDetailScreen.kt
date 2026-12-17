package com.example.mobile_encore.screens.concert_detail

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.mobile_encore.R
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.model.Artist
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.model.TicketCategoryBenefit
import com.example.mobile_encore.data.model.Venue
import com.example.mobile_encore.navigation.AppRoute
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreOutline
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun ConcertDetailScreen(
    eventId: String,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    viewModel: ConcertDetailViewModel = viewModel(
        key = "concert_detail_$eventId",
        factory = ConcertDetailViewModel.provideFactory(eventId)
    ),
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(EncoreMain),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EncoreSecondary)
            }
        }

        uiState.errorMessage != null || uiState.event == null -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(EncoreMain)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = uiState.errorMessage ?: "Data konser tidak ditemukan",
                    color = EncoreTextSecondary,
                    fontFamily = JakartaSans,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onBackClick,
                        colors = ButtonDefaults.buttonColors(containerColor = EncoreBackground)
                    ) {
                        Text("Kembali", color = EncoreTextPrimary, fontFamily = JakartaSans)
                    }
                    Button(
                        onClick = { viewModel.loadDetail() },
                        colors = ButtonDefaults.buttonColors(containerColor = EncoreSecondary)
                    ) {
                        Text("Coba Lagi", color = Color.White, fontFamily = JakartaSans)
                    }
                }
            }
        }

        else -> {
            ConcertDetailContent(
                event = uiState.event!!,
                ticketCategories = uiState.ticketCategories,
                selectedCategoryIndex = uiState.selectedCategoryIndex,
                onCategorySelected = { viewModel.onCategorySelected(it) },
                onBackClick = onBackClick,
                modifier = modifier,
                navController = navController
            )
        }
    }
}

@Composable
private fun ConcertDetailContent(
    event: Event,
    ticketCategories: List<TicketCategory>,
    selectedCategoryIndex: Int,
    onCategorySelected: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    val selectedCategory = ticketCategories.getOrNull(selectedCategoryIndex)
    val totalQuota = ticketCategories.sumOf { it.quota }
    val selectedQuota = selectedCategory?.quota ?: 0
    val isPublished = event.status.equals("published", ignoreCase = true)
    val canBook = isPublished && selectedCategory != null && selectedQuota > 0

    var showAllBenefits by remember(selectedCategory?.id) { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = EncoreMain
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = innerPadding.calculateBottomPadding() + 28.dp
            )
        ) {
            // 1. Banner Konser Dinamis + Back & Share
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                ) {
                    DynamicEventBanner(
                        bannerUrl = event.bannerUrl,
                        contentDescription = event.title,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        EncoreMain.copy(alpha = 0.85f),
                                        EncoreMain
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    color = EncoreBackground.copy(alpha = 0.85f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = EncoreTextPrimary
                            )
                        }
                    }

                    // Badge info kategori tiket & status di kanan bawah banner
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isPublished) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = EncoreSecondary.copy(alpha = 0.9f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = event.status.uppercase(),
                                    fontFamily = JakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = EncorePurple.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${ticketCategories.size} Kategori Tiket",
                                fontFamily = JakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Konten Utama
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .navigationBarsPadding()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 2. Nama Konser, Artist, Lokasi, & Tipe Lokasi
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = event.title,
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = EncoreTextPrimary
                        )

                        val artistName = event.artist?.name?.takeIf { it.isNotBlank() }
                        if (artistName != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = EncoreSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = artistName,
                                    fontFamily = JakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = EncoreTextPrimary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = event.venue?.locationLabel ?: "Lokasi TBA",
                                fontFamily = JakartaSans,
                                fontSize = 13.sp,
                                color = EncoreTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )

                            val venueType = event.venue?.venueCategory?.takeIf { it.isNotBlank() }
                            if (venueType != null) {
                                Text(
                                    text = venueType,
                                    fontFamily = JakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(
                                            color = EncorePurple.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = EncorePurple.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // 3. Stat Ticket Dinamis
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(EncoreBackground)
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ConcertStatItem(
                            icon = Icons.Outlined.ConfirmationNumber,
                            value = "$totalQuota Tiket",
                            label = "Total Kuota",
                            modifier = Modifier.weight(1f)
                        )
                        ConcertStatItem(
                            icon = Icons.Outlined.Groups,
                            value = "${selectedCategory?.remainingQuota ?: 0} / ${selectedCategory?.quota ?: 0}",
                            label = "Sisa / Total ${selectedCategory?.name ?: "Kategori"}",
                            modifier = Modifier.weight(1f)
                        )
                        ConcertStatItem(
                            icon = Icons.Outlined.Apartment,
                            value = event.venue?.venueCategory?.ifBlank { "Venue" } ?: "Venue",
                            label = "Tipe Lokasi",
                            modifier = Modifier.weight(1f)
                        )
                        ConcertStatItem(
                            icon = Icons.Outlined.CalendarToday,
                            value = event.formattedDate,
                            label = "Tanggal",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 4. Baris Harga Ticket (kiri) + Button Sampingnya (kanan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = selectedCategory?.name ?: "Harga Tiket",
                                fontFamily = JakartaSans,
                                fontSize = 12.sp,
                                color = EncoreTextSecondary
                            )
                            Text(
                                text = selectedCategory?.formattedPrice ?: "TBA",
                                fontFamily = JakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = EncoreTextPrimary
                            )
                        }

                        Button(
                            onClick = {
                                selectedCategory?.id?.let { catId ->
                                    navController.navigate(AppRoute.Order.createRoute(event.id, catId))
                                }
                            },
                            enabled = canBook,
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EncoreSecondary,
                                contentColor = Color.White,
                                disabledContainerColor = EncoreBackground,
                                disabledContentColor = EncoreTextSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = when {
                                    !isPublished -> event.status.replaceFirstChar { it.uppercase() }
                                    selectedCategory == null -> "Belum Tersedia"
                                    selectedQuota <= 0 -> "Tiket Habis"
                                    else -> "Pesan Tiket"
                                },
                                fontFamily = JakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // 5. Benefit Dinamis dari Ticket Category yang Dipilih
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Benefit ${selectedCategory?.name ?: "Tiket"}",
                                fontFamily = JakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = EncoreTextPrimary
                            )

                            val allBenefits = selectedCategory?.benefits.orEmpty()
                            if (allBenefits.size > 3) {
                                Text(
                                    text = if (showAllBenefits) "Sembunyikan" else "Lihat Semua (${allBenefits.size})",
                                    fontFamily = JakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = EncoreSecondary,
                                    modifier = Modifier.clickable { showAllBenefits = !showAllBenefits }
                                )
                            }
                        }

                        val allBenefits = selectedCategory?.benefits.orEmpty()
                        val visibleBenefits = if (showAllBenefits) allBenefits else allBenefits.take(3)

                        if (visibleBenefits.isEmpty()) {
                            Text(
                                text = event.description.ifBlank {
                                    "Akses masuk reguler sesuai kategori tiket yang dipilih."
                                },
                                fontFamily = JakartaSans,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = EncoreTextSecondary
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(EncoreBackground)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                visibleBenefits.forEach { benefit ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircleOutline,
                                            contentDescription = null,
                                            tint = EncoreSecondary,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .padding(top = 2.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = benefit.name,
                                                fontFamily = JakartaSans,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = EncoreTextPrimary
                                            )
                                            if (benefit.description.isNotBlank()) {
                                                Text(
                                                    text = benefit.description,
                                                    fontFamily = JakartaSans,
                                                    fontSize = 12.sp,
                                                    color = EncoreTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Badge Pilihan Ticket Category di Bawah
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Pilih Kategori Tiket",
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EncoreTextPrimary
                        )

                        if (ticketCategories.isEmpty()) {
                            Text(
                                text = "Belum ada kategori tiket tersedia.",
                                fontFamily = JakartaSans,
                                fontSize = 13.sp,
                                color = EncoreTextSecondary
                            )
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                itemsIndexed(ticketCategories, key = { _, item -> item.id }) { index, category ->
                                    val isSelected = index == selectedCategoryIndex

                                    Surface(
                                        onClick = { onCategorySelected(index) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) EncoreSecondary else EncoreBackground,
                                        modifier = Modifier.border(
                                            width = 1.dp,
                                            color = if (isSelected) EncoreSecondary else EncoreOutline.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = category.name,
                                                fontFamily = JakartaSans,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isSelected) Color.White else EncoreTextPrimary
                                            )
                                            Text(
                                                text = if (category.remainingQuota > 0) {
                                                    "Sisa ${category.remainingQuota} / ${category.quota}"
                                                } else if (category.availableQuota > 0) {
                                                    "Sisa ${category.availableQuota} / ${category.quota}"
                                                } else {
                                                    "Habis"
                                                },
                                                fontFamily = JakartaSans,
                                                fontSize = 11.sp,
                                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else EncoreTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicEventBanner(
    bannerUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val cleanUrl = bannerUrl?.trim().orEmpty()
    if (cleanUrl.isNotBlank()) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(cleanUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EncoreBackground),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = EncoreSecondary,
                        modifier = Modifier.size(28.dp)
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

@Composable
private fun ConcertStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = EncoreTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = value,
            fontFamily = JakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = EncoreTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            fontFamily = JakartaSans,
            fontSize = 10.sp,
            color = EncoreTextSecondary,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConcertDetailScreenPreview() {
    val sampleEvent = Event(
        id = "1",
        title = "Konser Rock Jakarta 2026",
        description = "Konser rock terbesar di Jakarta.",
        startDate = "2027-01-08T09:54:22+07:00",
        status = "published",
        artist = Artist(name = "Encore Artist 1"),
        venue = Venue(
            name = "Jakarta International Expo",
            city = "Jakarta",
            venueCategory = "Indoor Hall",
            capacity = 5000
        )
    )

    val sampleCategories = listOf(
        TicketCategory(
            id = "cat-1",
            eventId = "1",
            name = "Festival GA",
            price = 450_000L,
            quota = 120,
            benefits = listOf(
                TicketCategoryBenefit("b1", "Akses Area Festival", "Berdiri bebas di area utama"),
                TicketCategoryBenefit("b2", "Wristband Resmi", "Souvenir gelang konser Encore")
            )
        ),
        TicketCategory(
            id = "cat-2",
            eventId = "1",
            name = "VIP Lounge",
            price = 950_000L,
            quota = 40,
            benefits = listOf(
                TicketCategoryBenefit("b3", "Fast Track Entry", "Jalur masuk khusus tanpa antre panjang"),
                TicketCategoryBenefit("b4", "VIP Viewing Deck", "Posisi pandang dekat panggung utama"),
                TicketCategoryBenefit("b5", "Free Drink & Merch", "1 minuman + totebag eksklusif")
            )
        )
    )

    ConcertDetailContent(
        event = sampleEvent,
        ticketCategories = sampleCategories,
        selectedCategoryIndex = 0,
        onCategorySelected = {},
        onBackClick = {},
        navController = rememberNavController()
    )
}