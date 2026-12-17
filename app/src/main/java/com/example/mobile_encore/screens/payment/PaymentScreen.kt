package com.example.mobile_encore.screens.payment

import android.app.Application
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mobile_encore.ui.theme.EncoreSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    navController: NavController = rememberNavController(),
    viewModel: PaymentViewModel = viewModel(
        factory = PaymentViewModel.provideFactory(LocalContext.current.applicationContext as Application)
    ),
    paymentUrl: String
) {
    val context = LocalContext.current
    val encodedUrl = navController.getBackStackEntry("payment").arguments?.getString("url") ?: ""
    val paymentUrl = Uri.decode(encodedUrl)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Payment", color = EncoreSecondary) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = EncoreSecondary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                            val url = request?.url?.toString() ?: return false
                            // Cek jika Midtrans return ke callback URL
                            if (url.contains("midtrans") || url.contains("callback")) {
                                // TODO: Handle midtrans callback
                            }
                            return false
                        }
                    }

                    webChromeClient = WebChromeClient()

                    loadUrl(paymentUrl)
                }
            },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        )
    }
}
