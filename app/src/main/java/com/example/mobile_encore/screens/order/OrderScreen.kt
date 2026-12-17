package com.example.mobile_encore.screens.order

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Money
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.mobile_encore.R
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreOutline
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun OrderScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    navController: NavController = rememberNavController(),
    viewModel: OrderViewModel = viewModel(
        factory = OrderViewModel.provideFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val eventId = backStackEntry?.arguments?.getString("eventId") ?: ""
    val preselectedCategoryId = backStackEntry?.arguments?.getString("ticketCategoryId") ?: ""
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Debug log
    android.util.Log.d("OrderScreen", "Route: ${backStackEntry?.destination?.route}")
    android.util.Log.d("OrderScreen", "eventId from args: $eventId")
    android.util.Log.d("OrderScreen", "ticketCategoryId from args: $preselectedCategoryId")

    // Load event data from nav args - only once
    LaunchedEffect(eventId, preselectedCategoryId) {
        android.util.Log.d("OrderScreen", "LaunchedEffect triggered with eventId: $eventId, preselectedCategoryId: $preselectedCategoryId")
        if (eventId.isNotBlank() && !uiState.isLoading && uiState.event == null) {
            viewModel.loadOrderData(eventId, preselectedCategoryId)
        }
    }

    // Handle success
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            uiState.paymentData?.checkoutUrl?.let { url ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.applicationContext.startActivity(intent)
                } catch (e: Exception) {
                    // Handle error
                }
            }
        }
    }

    // Main container
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoreMain)
    ) {
        // Top bar with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(42.dp)
                    .background(EncoreBackground, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = EncoreTextPrimary
                )
            }

            Text(
                text = "Pesan Tiket",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = EncoreTextPrimary,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Loading state
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EncoreSecondary)
                }
            }

            // Event info card
            uiState.event?.let { event ->
                // Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(event.bannerUrl ?: "")
                            .build(),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = event.title,
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = event.formattedDate,
                                fontFamily = JakartaSans,
                                fontSize = 12.sp,
                                color = EncoreTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = event.venue?.locationLabel ?: "TBA",
                                fontFamily = JakartaSans,
                                fontSize = 12.sp,
                                color = EncoreTextSecondary
                            )
                        }
                    }
                }
            }

            // Ticket categories section
            Text(
                text = "Pilih Kategori Tiket",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = EncoreTextPrimary
            )

            if (uiState.ticketCategories.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EncoreBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada kategori tersedia",
                        fontFamily = JakartaSans,
                        fontSize = 14.sp,
                        color = EncoreTextSecondary
                    )
                }
            } else {
                uiState.ticketCategories.forEach { category ->
                    TicketCategoryCard(
                        category = category,
                        selectedQuantity = viewModel.getSelectedQuantity(category.id),
                        onQuantityChange = { quantity ->
                            viewModel.updateSelectedCategory(category.id, quantity)
                        }
                    )
                }
            }

            // Order summary
            if (uiState.ticketCategories.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(EncoreBackground)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ringkasan Pesanan",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EncoreTextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Total Tiket",
                                fontFamily = JakartaSans,
                                fontSize = 13.sp,
                                color = EncoreTextSecondary
                            )
                        }
                        Text(
                            text = "${viewModel.totalItems} tiket",
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = EncoreTextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Money,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Subtotal",
                                fontFamily = JakartaSans,
                                fontSize = 13.sp,
                                color = EncoreTextSecondary
                            )
                        }
                        Text(
                            text = viewModel.totalAmountFormatted,
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EncoreSecondary
                        )
                    }

                    // Disclaimer for auto discounts
                    Text(
                        text = "* Harga final dapat berubah jika ada diskon otomatis yang berlaku",
                        fontFamily = JakartaSans,
                        fontSize = 11.sp,
                        color = EncoreTextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bottom checkout button
        if (uiState.ticketCategories.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EncoreMain)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        val items = viewModel.selectedItems
                        android.util.Log.d("OrderScreen", "Checkout clicked - items: ${items.size}")
                        items.forEach { item ->
                            android.util.Log.d("OrderScreen", "Item: categoryId=${item.categoryId}, quantity=${item.quantity}")
                        }

                        if (items.isNotEmpty()) {
                            android.util.Log.d("OrderScreen", "Calling createOrder...")
                            viewModel.createOrder { url ->
                                android.util.Log.d("OrderScreen", "Payment URL received: $url")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        } else {
                            android.util.Log.d("OrderScreen", "No items selected!")
                        }
                    },
                    enabled = !uiState.isLoading && viewModel.selectedItems.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EncoreSecondary,
                        disabledContainerColor = EncoreBackground
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Checkout",
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketCategoryCard(
    category: TicketCategory,
    selectedQuantity: Int,
    onQuantityChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(EncoreBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category name and price
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = category.name,
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EncoreTextPrimary
                )
                Text(
                    text = category.formattedPrice,
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = EncoreSecondary
                )
            }

            // Quantity selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Minus button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedQuantity > 0) EncoreSecondary else EncoreOutline.copy(alpha = 0.3f))
                        .clickable(enabled = selectedQuantity > 0) { onQuantityChange(selectedQuantity - 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = if (selectedQuantity > 0) Color.White else EncoreTextSecondary
                    )
                }

                // Quantity display
                Text(
                    text = selectedQuantity.toString(),
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = EncoreTextPrimary,
                    modifier = Modifier.width(30.dp)
                )

                // Plus button
                val canAdd = selectedQuantity < category.availableQuota
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (canAdd) EncorePurple else EncoreOutline.copy(alpha = 0.3f))
                        .clickable(enabled = canAdd) { onQuantityChange(selectedQuantity + 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = if (canAdd) Color.White else EncoreTextSecondary
                    )
                }
            }
        }

        // Quota info
        Text(
            text = category.availabilityLabel,
            fontFamily = JakartaSans,
            fontSize = 12.sp,
            color = if (category.availableQuota > 0) EncoreTextSecondary else EncoreSecondary
        )

        // Discount info
        if (category.price > 1000000 && category.quota > 100) {
            Text(
                text = "Diskon berlaku untuk pembelian online sebelum H-5",
                fontFamily = JakartaSans,
                fontSize = 11.sp,
                color = EncoreSecondary.copy(alpha = 0.7f)
            )
        }
    }
}
