package com.example.mobile_encore.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.MobileencoreTheme

private val OnboardingGradientEnd = Color(0xFF20082B)
private val OnboardingPrimaryRed = Color(0xFFC8142E)

@Composable
fun OnboardingScreen(
    onContinueToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EncoreMain, OnboardingGradientEnd)
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        TextButton(
            onClick = onContinueToAuth,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text(
                text = "Lewati",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Rasakan Serunya Konser Favoritmu",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Cari jadwal konser, pilih tiket, dan amankan kursimu lebih cepat di mobile-encore.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onContinueToAuth,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnboardingPrimaryRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Mulai Sekarang",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnBoardingScreenPreview(
){
    MobileencoreTheme() {
        OnboardingScreen(onContinueToAuth = {})
    }
}