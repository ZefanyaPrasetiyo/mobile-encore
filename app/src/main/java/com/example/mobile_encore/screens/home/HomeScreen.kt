package com.example.mobile_encore.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_encore.R
import com.example.mobile_encore.screens.home.components.BannerAndPromoSection
import com.example.mobile_encore.screens.home.components.EventFilterBadges
import com.example.mobile_encore.screens.home.components.ExploreEventRowCard
import com.example.mobile_encore.screens.home.components.FeaturedEventsSection
import com.example.mobile_encore.ui.components.FloatingNavBar
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    currentRoute: String = "home",
    onNavigate: (String) -> Unit = {},
    onEventClick: (String) -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        containerColor = EncoreMain,
        bottomBar = {
            FloatingNavBar(
                currentRoute = currentRoute,
                onNavigate = onNavigate,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            color = EncoreBackground,
                            shape = RoundedCornerShape(30)
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_search_24),
                            contentDescription = "Search",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )

                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = JakartaSans,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(EncoreSecondary),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (uiState.searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search Event, Artist, or Venue",
                                        color = EncoreTextSecondary,
                                        fontFamily = JakartaSans,
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }
            }


            item {
                BannerAndPromoSection(
                    onGetStartedClick = { onNavigate("events") },
                    onPromoClick = { onNavigate("events") },
                    onDiscountClick = { onNavigate("events") }
                )
            }

            item {
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EncoreSecondary)
                        }
                    }

                    uiState.errorMessage != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "Gagal memuat event",
                                color = EncoreTextSecondary,
                                fontFamily = JakartaSans,
                                fontSize = 13.sp
                            )
                            Button(
                                onClick = { viewModel.loadHomeEvents() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EncoreSecondary
                                )
                            ) {
                                Text(
                                    text = "Coba Lagi",
                                    color = Color.White,
                                    fontFamily = JakartaSans
                                )
                            }
                        }
                    }

                    else -> {
                        FeaturedEventsSection(
                            events = uiState.filteredEvents,
                            onSeeAllClick = { onNavigate("events") },
                            onEventClick = { event -> onEventClick(event.id) }
                        )
                    }
                }
            }
            if (!uiState.isLoading && uiState.errorMessage == null) {
                item {
                    Text(
                        text = "Discover Concerts",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = EncoreTextPrimary
                    )
                }

                item {
                    EventFilterBadges(
                        selectedFilter = uiState.selectedFilter,
                        onFilterSelected = { viewModel.onFilterSelected(it) }
                    )
                }

                if (uiState.displayedEvents.isEmpty()) {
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
                        ExploreEventRowCard(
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
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}