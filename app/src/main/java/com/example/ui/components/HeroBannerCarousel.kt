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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BannerItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HeroBannerCarousel(
    banners: List<BannerItem>,
    promoFallbackUrl: String = "",
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sortedBanners = banners.sortedBy { it.order }
    val slideCount = sortedBanners.size.coerceAtLeast(1)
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
        val banner = sortedBanners.getOrNull(page)
        val clickHandler: () -> Unit = {
            val rawLink = banner?.linkUrl?.trim().orEmpty()
                .ifBlank { if (banner?.isPromoWhatsapp == true) promoFallbackUrl.trim() else "" }
            val link = if (rawLink.isNotBlank() && !rawLink.startsWith("http://") && !rawLink.startsWith("https://")) {
                "https://$rawLink"
            } else rawLink
            if (link.startsWith("https://") || link.startsWith("http://")) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                } catch (_: Exception) {
                    onBannerClick()
                }
            } else {
                onBannerClick()
            }
        }

        if (banner != null && banner.imageUrl.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF1F5F9))
                    .clickable(onClick = clickHandler)
            ) {
                AsyncImage(
                    model = banner.imageUrl,
                    contentDescription = banner.title.ifBlank { banner.highlight },
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val isFirst = page % 2 == 0
            RedWelcomeBanner(
                gameLabel = banner?.badgeText?.ifBlank { if (isFirst) "FREE FIRE" else "LIVE ARENA" } ?: "FREE FIRE",
                topTitle = banner?.title?.ifBlank { if (isFirst) "WELCOME TO" else "PLAY & WIN" } ?: "WELCOME TO",
                brandTitle = banner?.highlight?.ifBlank { if (isFirst) "FIREx24" else "DAILY PRIZES" } ?: "FIREx24",
                artworkRes = if (isFirst) R.drawable.img_mode_lw_1797776553213 else R.drawable.img_hero_banner_1797776551117,
                onClick = clickHandler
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
