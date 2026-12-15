package com.example.mobile_encore.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_encore.R
import com.example.mobile_encore.ui.theme.EncoreBackground
import com.example.mobile_encore.ui.theme.EncoreMain
import com.example.mobile_encore.ui.theme.EncorePurple
import com.example.mobile_encore.ui.theme.EncorePurpleDark
import com.example.mobile_encore.ui.theme.EncoreSecondary
import com.example.mobile_encore.ui.theme.JakartaSans

@Composable
fun BannerAndPromoSection(
    modifier: Modifier = Modifier,
    onGetStartedClick: () -> Unit = {},
    onPromoClick: () -> Unit = {},
    onDiscountClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PromoBannerSection(onGetStartedClick = onGetStartedClick)
        PromoAndDiscountRow(
            onPromoClick = onPromoClick,
            onDiscountClick = onDiscountClick
        )
    }
}

@Composable
fun PromoBannerSection(
    onGetStartedClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(EncoreMain)
    ) {
        // 1. Background foto konser
        Image(
            painter = painterResource(id = R.drawable.abel_weeknd), // sesuaikan nama drawable-mu
            contentDescription = "Promo Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Overlay gradien gelap ala Spotify supaya teks tajam
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF121212).copy(alpha = 0.92f),
                            Color(0xFF121212).copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )

        // 3. Teks & Tombol CTA Merah Encore
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(20.dp)
                .fillMaxWidth(0.75f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Live Music, Zero Hassle",
                fontFamily = JakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = "Book your favorite concert tickets or join waitlist in seconds.",
                fontFamily = JakartaSans,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xFFB3B3B3) // abu-abu teks sekunder ala Spotify
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onGetStartedClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EncoreSecondary // Merah Encore (#C8142E)
                ),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontFamily = JakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        }

        // 4. Indikator slide (dots) di pojok kanan bawah
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color.White.copy(alpha = 0.4f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(6.dp)
                    .background(EncoreSecondary, RoundedCornerShape(50))
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color.White.copy(alpha = 0.4f), CircleShape)
            )
        }
    }
}

@Composable
fun PromoAndDiscountRow(
    onPromoClick: () -> Unit = {},
    onDiscountClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        HighlightOfferCard(
            badge = "PROMO",
            title = "Flash Deals",
            subtitle = "Cashback up to 25%",
            gradientColors = listOf(EncoreSecondary, Color(0xFF6B0B19)),
            iconRes = R.drawable.baseline_flash_on_24, // ganti ke icon tiket/promo kamu
            onClick = onPromoClick,
            modifier = Modifier.weight(1f)
        )

        HighlightOfferCard(
            badge = "DISKON",
            title = "Early Bird",
            subtitle = "Save Rp 150K off",
            gradientColors = listOf(EncorePurple, EncorePurpleDark),
            iconRes = R.drawable.baseline_discount_24, // ganti ke icon diskon/tag kamu
            onClick = onDiscountClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun HighlightOfferCard(
    badge: String,
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(104.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = gradientColors))
                .padding(14.dp)
        ) {
            // Ornamen lingkaran dekoratif transparan di pojok kanan bawah
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 16.dp, y = 16.dp)
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = badge,
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )

                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        fontFamily = JakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun BannerAndPromoSectionPreview() {
    Box(
        modifier = Modifier
            .background(EncoreBackground)
            .padding(16.dp)
    ) {
        BannerAndPromoSection()
    }
}