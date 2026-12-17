package com.example.mobile_encore.screens.payment_callback

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.EncoreTextPrimary
import com.example.mobile_encore.ui.theme.EncoreTextSecondary
import com.example.mobile_encore.ui.theme.JakartaSans
import androidx.compose.runtime.getValue
import com.example.mobile_encore.ui.theme.EncoreOutline

@Composable
fun PaymentCallbackScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    navController: NavController = rememberNavController(),
    viewModel: PaymentCallbackViewModel = viewModel(
        factory = PaymentCallbackViewModel.provideFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val orderId = navController.currentBackStackEntry?.arguments?.getString("orderId")
        if (orderId != null) {
            viewModel.loadPaymentStatus(orderId)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoreMain)
            .verticalScroll(rememberScrollState())
    ) {
        // Back button
        Row (
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = EncoreTextPrimary
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (uiState.isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = EncoreSecondary, modifier = Modifier.size(64.dp))
                    Text(
                        text = "Memproses pembayaran...",
                        fontFamily = JakartaSans,
                        fontSize = 16.sp,
                        color = EncoreTextPrimary
                    )
                }
            }

            when (val status = uiState.paymentStatus) {
                PaymentStatus.SUCCESS -> {
                    SuccessContent(
                        onHomeClick = onHomeClick,
                        onDetailClick = uiState.ticketId?.let { ticketId ->
                            { navController.navigate("ticket_qr/$ticketId") }
                        }
                    )
                }

                PaymentStatus.FAILED -> {
                    FailedContent(onRetryClick = uiState.orderId?.let { orderId ->
                        { viewModel.retryPayment(orderId) }
                    })
                }

                PaymentStatus.PENDING -> {
                    PendingContent(onHomeClick = onHomeClick)
                }

                PaymentStatus.UNKNOWN -> {

                }

                null -> {
                    UnknownContent(onHomeClick = onHomeClick)
                }
            }
        }
    }
}

@Composable
private fun SuccessContent(
    onHomeClick: () -> Unit,
    onDetailClick: (() -> Unit)?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(EncoreSecondary.copy(alpha = 0.1f))
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Success",
                tint = EncoreSecondary,
                modifier = Modifier.size(56.dp)
            )
        }

        Text(
            text = "Pembayaran Berhasil!",
            fontFamily = JakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = EncoreTextPrimary
        )

        Text(
            text = "Transaksi Anda telah berhasil diproses. Tiket akan dikirimkan melalui email.",
            fontFamily = JakartaSans,
            fontSize = 14.sp,
            color = EncoreTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Button(
            onClick = onHomeClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = EncoreSecondary)
        ) {
            Text(
                text = "Kembali ke Beranda",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        onDetailClick?.let { callback ->
            Button(
                onClick = callback,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                border = BorderStroke(
                    width = 1.dp,
                    color = EncoreOutline
                )

            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = EncoreSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Lihat Detail Tiket",
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = EncoreSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun FailedContent(onRetryClick: (() -> Unit)?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFFE53935).copy(alpha = 0.1f))
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Error,
                contentDescription = "Failed",
                tint = Color(0xFFE53935),
                modifier = Modifier.size(56.dp)
            )
        }

        Text(
            text = "Pembayaran Gagal",
            fontFamily = JakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = Color(0xFFE53935)
        )

        Text(
            text = "Terjadi masalah saat memproses pembayaran Anda. Silakan coba lagi.",
            fontFamily = JakartaSans,
            fontSize = 14.sp,
            color = EncoreTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Button(
            onClick = onRetryClick ?: {},
            modifier = Modifier.fillMaxWidth(),
            enabled = onRetryClick != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
        ) {
            Text(
                text = "Coba Lagi",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Text(
            text = "Jika masalah berlanjut, hubungi customer support.",
            fontFamily = JakartaSans,
            fontSize = 12.sp,
            color = Color(0xFFE53935).copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun PendingContent(onHomeClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(EncorePurple.copy(alpha = 0.1f))
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Pending",
                tint = EncorePurple,
                modifier = Modifier.size(56.dp)
            )
        }

        Text(
            text = "Pembayaran Sedang Diproses",
            fontFamily = JakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = EncoreTextPrimary
        )

        Text(
            text = "Pembayaran Anda sedang diproses. Silakan tunggu beberapa saat.",
            fontFamily = JakartaSans,
            fontSize = 14.sp,
            color = EncoreTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Button(
            onClick = onHomeClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = EncorePurple)
        ) {
            Text(
                text = "Kembali ke Beranda",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun UnknownContent(onHomeClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Status Pembayaran Tidak Diketahui",
            fontFamily = JakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = EncoreTextPrimary
        )

        Text(
            text = "Maaf, kami tidak dapat memverifikasi status pembayaran Anda saat ini.",
            fontFamily = JakartaSans,
            fontSize = 14.sp,
            color = EncoreTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Button(
            onClick = onHomeClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = EncoreSecondary)
        ) {
            Text(
                text = "Kembali ke Beranda",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
