package com.example.mobile_encore.screens.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobile_encore.R
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.MobileencoreTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
   onFinished: () -> Unit,
   modifier: Modifier = Modifier
)  {
    LaunchedEffect(Unit) {
        delay(1200L)
        onFinished()
    }

    Box (
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Image (
            painter = painterResource(id = R.drawable.logo_encore),
            contentDescription = "Logo Encore",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(220.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    MobileencoreTheme() {
        SplashScreen(onFinished = {})
    }
}
