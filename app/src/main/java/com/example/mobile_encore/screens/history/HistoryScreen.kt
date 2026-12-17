package com.example.mobile_encore.screens.history

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mobile_encore.data.model.OrderItem
import com.example.mobile_encore.data.model.Ticket
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans
import com.example.mobile_encore.data.repository.OrderRepository
import com.example.mobile_encore.data.repository.AuthRepository
import com.example.mobile_encore.data.repository.TicketRepository

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    navController: NavController = rememberNavController(),
    viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.provideFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Refresh when screen becomes visible
    LaunchedEffect(backStackEntry?.destination?.route) {
        viewModel.loadHistory()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoreMain)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = "History",
                tint = EncoreTextPrimary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "Riwayat Pembelian",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = EncoreTextPrimary,
                modifier = Modifier.padding(start = 12.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { viewModel.loadHistory() }) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh",
                    tint = EncoreTextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EncoreSecondary)
                    }
                }
            }

            if (uiState.orders.isEmpty() && !uiState.isLoading) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "No history",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Belum ada riwayat pembelian",
                            fontFamily = JakartaSans,
                            fontSize = 16.sp,
                            color = EncoreTextSecondary
                        )
                    }
                }
            }

            uiState.orders.forEach { order ->
                item {
                    OrderCard(
                        order = order,
                        tickets = uiState.ticketsByOrder[order.id] ?: emptyList(),
                        categories = uiState.categories
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: OrderItem,
    tickets: List<Ticket>,
    categories: Map<String, TicketCategory>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(EncoreBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Order header with status badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.title.ifBlank { order.eventTitle.ifBlank { "Event" } },
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EncoreTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = EncoreTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = order.formattedDate,
                        fontFamily = JakartaSans,
                        fontSize = 12.sp,
                        color = EncoreTextSecondary
                    )
                }
            }

            // Status badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(getStatusColor(order.status))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = getStatusText(order.status),
                    fontFamily = JakartaSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(EncoreTextSecondary.copy(alpha = 0.2f))
        )

        // Ticket list
        if (tickets.isNotEmpty()) {
            Text(
                text = "Tiket Anda (${tickets.size})",
                fontFamily = JakartaSans,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = EncoreTextSecondary
            )

            tickets.forEach { ticket ->
                val category = categories[ticket.categoryId]
                TicketItem(
                    ticket = ticket,
                    category = category,
                    onQrClick = {}
                )
            }
        } else {
            Text(
                text = if (order.status == "paid") "Dibayar pada: ${formatTimestamp(order.createdAt)}" else "Menunggu pembayaran",
                fontFamily = JakartaSans,
                fontSize = 13.sp,
                color = if (order.status == "paid") EncoreTextSecondary else Color.Gray
            )
        }
    }
}

@Composable
private fun TicketItem(
    ticket: Ticket,
    category: TicketCategory?,
    onQrClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EncoreMain.copy(alpha = 0.1f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category?.name ?: "Tiket",
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = EncoreTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ticket.ticketCode,
                    fontFamily = JakartaSans,
                    fontSize = 12.sp,
                    color = EncoreTextSecondary
                )
            }

            // Status badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (ticket.status == "used") Color(0xFF9E9E9E) else Color(0xFF4CAF50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (ticket.status == "used") "TERPAKAI" else "AKTIF",
                    fontFamily = JakartaSans,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Timestamp info
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = EncoreTextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Dibayar pada: ${formatTimestamp(ticket.createdAt)}",
                    fontFamily = JakartaSans,
                    fontSize = 11.sp,
                    color = EncoreTextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = if (ticket.status == "used") EncoreSecondary else EncoreTextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (ticket.scannedAt != null) {
                        "Digunakan pada: ${formatTimestamp(ticket.scannedAt!!)}"
                    } else {
                        "Belum digunakan"
                    },
                    fontFamily = JakartaSans,
                    fontSize = 11.sp,
                    color = if (ticket.status == "used") EncoreSecondary else EncoreTextSecondary
                )
            }
        }
    }
}

private fun formatTimestamp(timestamp: String): String {
    return try {
        val instant = java.time.Instant.parse(timestamp)
        val zoneId = java.time.ZoneId.of("Asia/Jakarta")
        val dateTime = java.time.LocalDateTime.ofInstant(instant, zoneId)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", java.util.Locale("id", "ID"))
        dateTime.format(formatter)
    } catch (e: Exception) {
        timestamp
    }
}

private fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "paid" -> Color(0xFF4CAF50)
        "pending" -> Color(0xFFFFC107)
        "cancelled" -> Color(0xFFF44336)
        else -> Color(0xFF9E9E9E)
    }
}

private fun getStatusText(status: String): String {
    return when (status.lowercase()) {
        "paid" -> "LUNAS"
        "pending" -> "MENUNGGU"
        "cancelled" -> "DIBATALKAN"
        else -> status.uppercase()
    }
}
