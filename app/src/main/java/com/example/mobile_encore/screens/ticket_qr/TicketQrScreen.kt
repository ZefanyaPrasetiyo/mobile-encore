package com.example.mobile_encore.screens.ticket_qr

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mobile_encore.data.model.Ticket
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

@Composable
fun TicketQrScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    navController: NavController = rememberNavController(),
    viewModel: TicketQrViewModel = viewModel(
        factory = TicketQrViewModel.provideFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val ticketId = backStackEntry?.arguments?.getString("ticketId") ?: ""
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(ticketId) {
        if (ticketId.isNotBlank()) {
            viewModel.loadTicketData(ticketId)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoreMain)
    ) {
        // Top bar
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
                text = "Tiket Saya",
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

            uiState.ticket?.let { ticket ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(EncoreBackground)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // QR Code - use ticketCode as QR data since qrCode field may be null
                    val qrData = ticket.qrCode?.takeIf { it.isNotBlank() } ?: ticket.ticketCode
                    QrCodeImage(qrData, Modifier.size(200.dp))

                    // Ticket Code
                    Text(
                        text = "Kode Tiket: ${ticket.ticketCode}",
                        fontFamily = JakartaSans,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EncoreTextPrimary
                    )

                    // Event Info
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = uiState.event?.title ?: "Event",
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EncoreTextPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                tint = EncoreSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.category?.name ?: "Kategori",
                                fontFamily = JakartaSans,
                                fontSize = 14.sp,
                                color = EncoreTextPrimary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = null,
                                tint = if (ticket.status == "used") ComposeColor.Green else ComposeColor.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (ticket.status) {
                                    "paid" -> "Siap Digunakan"
                                    "used" -> "Sudah Digunakan"
                                    else -> "Menunggu Konfirmasi"
                                },
                                fontFamily = JakartaSans,
                                fontSize = 14.sp,
                                color = when (ticket.status) {
                                    "paid" -> ComposeColor.Green
                                    "used" -> ComposeColor.Gray
                                    else -> ComposeColor.White
                                }
                            )
                        }
                    }

                    // Info Text
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EncoreBackground.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Informasi Tiket",
                            fontFamily = JakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EncoreTextPrimary
                        )
                        Text(
                            text = "1. Tunjukkan QR Code ini saat masuk venue",
                            fontFamily = JakartaSans,
                            fontSize = 12.sp,
                            color = EncoreTextSecondary
                        )
                        Text(
                            text = "2. Tiket hanya berlaku untuk kategori yang dipesan",
                            fontFamily = JakartaSans,
                            fontSize = 12.sp,
                            color = EncoreTextSecondary
                        )
                        Text(
                            text = "3. Tunjukkan Kode Tiket ini saat diminta",
                            fontFamily = JakartaSans,
                            fontSize = 12.sp,
                            color = EncoreTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QrCodeImage(qrData: String, modifier: Modifier = Modifier) {
    val qrBitmap = remember(qrData) {
        generateQrCode(qrData)
    }

    if (qrBitmap != null) {
        Image(
            bitmap = qrBitmap.asImageBitmap(),
            contentDescription = "QR Code",
            modifier = modifier
                .background(ComposeColor.White)
                .border(2.dp, ComposeColor.Gray, RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            modifier = modifier
                .background(ComposeColor.Gray.copy(alpha = 0.3f))
                .clip(RoundedCornerShape(8.dp))
        ) {
            Text(
                text = "QR Error",
                color = ComposeColor.Gray
            )
        }
    }
}

private fun generateQrCode(data: String): android.graphics.Bitmap? {
    return try {
        val qrCodeWriter = com.google.zxing.qrcode.QRCodeWriter()
        val bitMatrix = qrCodeWriter.encode(data, com.google.zxing.BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}
