package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import com.example.R
import com.example.model.BannerItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HeroBannerCarousel(
    banners: List<BannerItem>,
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slideCount = if (banners.isEmpty()) 1 else banners.size
    val pagerState = rememberPagerState(pageCount = { slideCount })

    LaunchedEffect(slideCount) {
        if (slideCount > 1) {
            while (true) {
                delay(5500)
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % slideCount)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.98f)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = KgRedPrimary.copy(alpha = 0.35f),
                spotColor = KgRedPrimary.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(KgRedDarkGlow)
            .testTag("hero_banner_carousel")
    ) { page ->
        if (page == 0) {
            RedWelcomeBanner(
                gameLabel = "FREE FIRE",
                topTitle = "WELCOME TO",
                brandTitle = "KHEL GALLI",
                artworkRes = R.drawable.img_mode_lw_1797776553213,
                onClick = onBannerClick
            )
        } else {
            RedWelcomeBanner(
                gameLabel = "LIVE ARENA",
                topTitle = "PLAY & WIN",
                brandTitle = "DAILY PRIZES",
                artworkRes = R.drawable.img_hero_banner_1797776551117,
                onClick = onBannerClick
            )
        }
    }
}

@Composable
private fun RedWelcomeBanner(
    gameLabel: String,
    topTitle: String,
    brandTitle: String,
    artworkRes: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(artworkRes),
            contentDescription = "$brandTitle banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // High-contrast crimson & black esports lighting wash matching reference
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            KgRedPrimary.copy(alpha = 0.38f),
                            Color(0xFF280205).copy(alpha = 0.68f),
                            Color(0xFF140102).copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            KgRedBright.copy(alpha = 0.38f),
                            Color.Transparent
                        ),
                        center = Offset(780f, 320f),
                        radius = 480f
                    )
                )
        )
        // Subtle red border frame glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, KgRedBright.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
        )

        // Top-left game label
        Text(
            text = gameLabel,
            color = KgRedBright,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 0.6.sp,
            style = TextStyle(
                shadow = Shadow(color = Color.Black, offset = Offset(1f, 2f), blurRadius = 4f)
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )

        // Right-aligned dramatic WELCOME TO / KHEL GALLI typography
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .fillMaxWidth(0.60f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = KgRedBright,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = topTitle,
                color = KgWhite,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.4.sp,
                style = TextStyle(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.85f), offset = Offset(0f, 3f), blurRadius = 6f)
                )
            )
            Text(
                text = brandTitle,
                color = KgRedBright,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 27.sp,
                lineHeight = 29.sp,
                letterSpacing = 0.5.sp,
                style = TextStyle(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.95f), offset = Offset(0f, 4f), blurRadius = 10f)
                )
            )
        }
    }
}
